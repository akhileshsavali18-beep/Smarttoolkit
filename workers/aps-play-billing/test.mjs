import test from "node:test";
import assert from "node:assert/strict";
import worker, { entitlement } from "./index.mjs";
const line = {productId:"aps_tools_pro",offerDetails:{basePlanId:"yearly"},
  expiryTime:"2030-01-01T00:00:00Z",autoRenewingPlan:{autoRenewEnabled:true,
    recurringPrice:{currencyCode:"INR",units:"499"}}};
const check = (state, item=line) => entitlement({subscriptionState:"SUBSCRIPTION_STATE_"+state,
  lineItems:[item]},Date.parse("2026-12-19T00:00:00Z"));
for (const [input, expected] of Object.entries({ACTIVE:"ACTIVE", CANCELED:"ACTIVE",
  IN_GRACE_PERIOD:"GRACE",ON_HOLD:"HOLD",EXPIRED:"EXPIRED",PENDING:"PENDING"}))
  test(input,()=>assert.equal(check(input).state,expected));
test("canceled never auto renews",()=>assert.equal(check("CANCELED").renews,false));
test("monthly",()=>assert.equal(check("ACTIVE",{...line,offerDetails:{basePlanId:"monthly"}}).plan,"monthly"));
test("price",()=>assert.equal(check("ACTIVE").amount,499));
test("expiry required",()=>assert.equal(check("ACTIVE",{...line,expiryTime:null}),null));
test("expiry enforced",()=>assert.equal(check("CANCELED",{...line,expiryTime:"2026-01-01"}),null));
test("reject different product",()=>assert.equal(check("ACTIVE",{...line,productId:"other"}),null));
test("reject unknown plan",()=>assert.equal(check("ACTIVE",{...line,offerDetails:{basePlanId:"other"}}),null));
test("reject unknown state",()=>assert.equal(check("UNSPECIFIED"),null));
test("unconfigured endpoint cannot grant access",async()=>{
  const response=await worker.fetch(new Request("https://example.com/v1/play", {method:"POST",
    headers:{"Content-Type":"application/json","Content-Length":"31"},body:JSON.stringify({token:"test.purchase.sample"})}),{});
  assert.equal(response.status,503);
});


const sample = JSON.stringify({token:"test.purchase.sample"});
const post = (body=sample, type="application/json") => new Request("https://example.com/v1/play", {
  method:"POST",headers:{"content-type":type, "content-length":String(body.length),
    "CF-Connecting-IP":"192.0.2.1"},body});
for (const [name,request,status] of [
  ["wrong method",new Request("https://example.com/v1/play"),404],
  ["wrong path",new Request("https://example.com/test",{method:"POST"}),404],
  ["invalid media type",post(sample,"application/jsonx"),415],
  ["broken JSON",post("{"),400],
  ["bad token",post('{"token":"bad"}'),400],
  ["large payload",post("x".repeat(8193)),413]
]) test(name, async()=>{
  const res=await worker.fetch(request,{});
  assert.equal(res.status,status);
  assert.equal(res.headers.get("Cache-Control"),"no-store");
  assert.deepEqual(await res.json(),{});
});
test("rate limit runs before Google access",async()=>{
  let seen;
  const res=await worker.fetch(post(),{PLAY_SERVICE_ACCOUNT_JSON:"invalid",PLAY_LIMIT:{
    async limit({key}) { seen=key; return {success:false}; }
  }});
  assert.equal(seen,"192.0.2.1");
  assert.equal(res.status,429);
  assert.deepEqual(await res.json(),{});
});
test("missing limiter fails closed",async()=>{
  assert.equal((await worker.fetch(post(),{PLAY_SERVICE_ACCOUNT_JSON:"invalid"})).status,503);
});

test("Worker never follows redirects on OAuth or purchase verification",async t=>{
  const {generateKeyPairSync}=await import("node:crypto");
  const {privateKey}=generateKeyPairSync("rsa",{modulusLength:2048});
  const env={PLAY_LIMIT:{limit:async()=>({success:true})},PLAY_SERVICE_ACCOUNT_JSON:JSON.stringify({
    client_email:"mock@example.invalid",private_key_id:"test-only",
    private_key:privateKey.export({format:"pem",type:"pkcs8"})
  })};
  const modes=[];
  t.mock.method(globalThis,"fetch",async (url,opts)=>{
    modes.push(opts.redirect);
    if(modes.length===2)return Response.json({access_token:"fixture",expires_in:3600});
    return new Response(null,{status:302,headers:{Location:"https://example.invalid/"}});
  });
  for(let i=0;i<2;i++)assert.equal((await worker.fetch(post(),env)).status,503);
  assert.deepEqual(modes,["manual","manual","manual"]);
});
