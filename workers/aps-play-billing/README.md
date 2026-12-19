# APS Tools Play subscription verifier

Run `node --test test.mjs` here. The fixtures use no real credentials.

## Release checklist

1. In Google Play, use package `com.a28technologies.apstools`, subscription `aps_tools_pro`, and two auto-renewing base plans. Use `monthly` (P1M, INR 99) and `yearly` (P1Y, INR 499). The Android UI shows Google Play's localized prices when both plans are available. Do not add introductory offers.
2. Give a dedicated service account access to subscription reads for this app in Play Console. Enable Google Play Android Developer API. The account is for the Worker only. Never store credentials in Android resources, source control, chat or build logs.
3. Deploy the Worker and bind the JSON credential to the encrypted Worker secret `PLAY_SERVICE_ACCOUNT_JSON`. Keep the PLAY_LIMIT binding enabled. It limits bursts to 60 attempts per minute per connecting IP at each location. Monitor for shared mobile network addresses before rollout. Missing bindings fail closed. Keep token-bearing request bodies and upstream URLs out of logs. Confirm that billing.akhisave.online is owned by the publisher before deploying.
4. The app posts purchase tokens to `/v1/play` and acknowledges verified purchases through BillingClient. It has no separate user account. The endpoint returns only the current subscription details for the supplied token. It does not provide a purchase ledger, server notifications or account binding. For server-delivered benefits, add authenticated token ownership and replay protection first.
5. Set `APS_PLAY_CHECKOUT=true` only in a release build environment after provisioning. Debug builds always have checkout disabled. Test via an internal Play track with a license tester, Google Play test payment instruments and an AdMob test device before production. Do not publish a test build as a public GitHub release.
6. Exercise purchase, pending payment, cancellation, renewal, grace period, hold, expiry, reinstall/restore, missing network and account changes. Check acknowledgement and absence of ads during paid access. A failed verification must not acknowledge or grant an unverified purchase. The client may need to be reopened to retry. Check Play Console acknowledgement status and resolve any pending verifications before rollout.
