# APS Tools preview configuration

Debug builds only. The Firebase Remote Config string parameter aps_preview_v1 defaults to an empty object. No console change is needed to run this build. Target only preview installations. Never include secrets.

```json
{"revision":1,"disabledTools":[],"disabledCategories":[],"proBanners":true,"bannerAds":true,"fullScreenAds":true,"autoCheckPreview":true,"maintenanceUntil":0}
```

Use AppScreen names such as IMAGE_RESIZER and ToolCategory names such as IMAGE_TOOLS. Only the local catalog is eligible. Filters leaving fewer than four tools are ignored. Unknown IDs have no effect. History remains readable. Maintenance uses UTC epoch milliseconds up to 24 hours ahead, blocks new tool launches only and leaves settings available.

The ad switches can suppress placements. They cannot bypass consent, subscriptions or frequency limits. The promotional banner switch leaves membership management available. Automatic preview checks use the existing updater and can be disabled independently of manual checks.

For a staged test, save a draft, review targeting and publish only with approval. Check Settings > Preview settings after at least 60 seconds and refresh. Verify a disabled tool, saved results and offline restart. Restore the previous Firebase template version or set this parameter to {} and refresh to recover defaults. Revision is informational so rollback works. Invalid payloads and connectivity failures retain the last valid local values. No Play update or release is triggered.
