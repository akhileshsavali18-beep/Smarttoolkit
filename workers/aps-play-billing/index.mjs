// Google service-account JSON is a Worker secret. Never accept a package or endpoint from clients.
const app = "com.a28technologies.apstools";
const product = "aps_tools_pro";
const oauth = "https://oauth2.googleapis.com/token";
const encoder = new TextEncoder();
const base64url = bytes => btoa(String.fromCharCode(...bytes))
  .replaceAll("+", "-").replaceAll("/", "_").replace(/=+$/, "");
const segment = data => base64url(encoder.encode(JSON.stringify(data)));
let cached;

async function accessToken(json) {
  const sa = JSON.parse(json);
  const now = Math.floor(Date.now() / 1000);
  if (cached?.key === sa.private_key_id && cached?.until > now + 60) return cached.token;
  const pem = sa.private_key.replace(/-----[^-]+-----|\s/g, "");
  const key = await crypto.subtle.importKey("pkcs8", Uint8Array.from(atob(pem), c => c.charCodeAt(0)),
    {name:"RSASSA-PKCS1-v1_5", hash:"SHA-256"}, false, ["sign"]);
  const assertion = segment({alg:"RS256",typ:"JWT",kid:sa.private_key_id}) + "." +
    segment({iss:sa.client_email,scope:"https://www.googleapis.com/auth/androidpublisher",
      aud:oauth,iat:now,exp:now+600});
  const sig = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", key, encoder.encode(assertion));
  const result = await fetch(oauth, {method:"POST", redirect:"manual", body:new URLSearchParams({
    grant_type:"urn:ietf:params:oauth:grant-type:jwt-bearer",
    assertion:assertion+"."+base64url(new Uint8Array(sig))
  })});
  if (!result.ok) throw Error("OAuth unavailable");
  const data = await result.json();
  if (!data.access_token) throw Error("No credentials");
  cached = {key:sa.private_key_id,token:data.access_token,until:now+Number(data.expires_in)};
  return cached.token;
}

export function entitlement(data, now = Date.now()) {
  const item = data.lineItems?.filter(i => i.productId === product &&
    ["monthly","yearly"].includes(i.offerDetails?.basePlanId))
    .sort((a,b) => Date.parse(b.expiryTime) - Date.parse(a.expiryTime))[0];
  if (!item) return null;
  const state = new Map([
    ["SUBSCRIPTION_STATE_ACTIVE","ACTIVE"],
    ["SUBSCRIPTION_STATE_CANCELED","ACTIVE"],
    ["SUBSCRIPTION_STATE_IN_GRACE_PERIOD","GRACE"],
    ["SUBSCRIPTION_STATE_ON_HOLD","HOLD"],
    ["SUBSCRIPTION_STATE_PENDING","PENDING"],
    ["SUBSCRIPTION_STATE_EXPIRED","EXPIRED"]
  ]).get(data.subscriptionState);
  if (!state) return null;
  const until = Date.parse(item.expiryTime);
  if (["ACTIVE","GRACE"].includes(state) && (!Number.isFinite(until) || until <= now)) return null;
  const reply = {product, plan:item.offerDetails.basePlanId, state,
    renews:data.subscriptionState !== "SUBSCRIPTION_STATE_CANCELED" && item.autoRenewingPlan?.autoRenewEnabled === true};
  if (Number.isFinite(until)) reply.until = until;
  const price = item.autoRenewingPlan?.recurringPrice;
  if (price?.currencyCode) {
    reply.currency = price.currencyCode;
    reply.amount = Number(price.units ?? 0) + Number(price.nanos ?? 0)/1e9;
  }
  return reply;
}

const reply = (body, status=200) => Response.json(body, {status,headers:{"Cache-Control":"no-store"}});
export default {
  async fetch(request, env) {
    if (new URL(request.url).pathname !== "/v1/play" || request.method !== "POST") return reply({},404);
    if (request.headers.get("content-type")?.split(";")[0].trim().toLowerCase() !== "application/json") return reply({},415);
    if (Number(request.headers.get("content-length") ?? Infinity) > 8192) return reply({},413);
    const {token} = (await request.json().catch(()=>null)) ?? {};
    if (typeof token !== "string" || !/^[a-zA-Z0-9._~-]{12,4096}$/.test(token)) return reply({},400);
    if (!env.PLAY_SERVICE_ACCOUNT_JSON) return reply({},503);
    try {
      // Do not use purchase tokens as counter keys. Bound external API usage
      // even when callers send a different token on every request.
      const ip = request.headers.get("CF-Connecting-IP");
      if (!ip || !env.PLAY_LIMIT) return reply({},503);
      const decision = await env.PLAY_LIMIT.limit({key:ip});
      if (!decision.success) return reply({},429);
      const bearer = await accessToken(env.PLAY_SERVICE_ACCOUNT_JSON);
      const res = await fetch("https://androidpublisher.googleapis.com/androidpublisher/v3/applications/" +
        app + "/purchases/subscriptionsv2/tokens/" + encodeURIComponent(token),
        {headers:{Authorization:"Bearer "+bearer},redirect:"manual"});
      if (res.status === 401) cached = undefined;
      if (!res.ok) return reply({}, [404,410].includes(res.status) ? 404 : 503);
      const member = entitlement(await res.json());
      return member ? reply(member) : reply({},422);
    } catch { return reply({},503); }
  }
};

