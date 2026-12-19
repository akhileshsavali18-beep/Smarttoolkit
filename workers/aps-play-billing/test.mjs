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
