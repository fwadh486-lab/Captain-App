# Captain 1.3 — commercial configuration

The 1.3 candidate uses Android API 36, Play Billing and AdMob/UMP integrations. Real services default to OFF. The CI build produces a validation APK and a release AAB; without signing credentials the AAB is unsigned. No public APK is automatically published from this candidate.

## Owner actions (required)
1. Create/verify Play Console and AdMob accounts under the legal owner, including payment and tax details where requested.
2. Create app com.captain.football and a one-time product captain_pro in Play Console. Proposed price SAR 19.99; confirm before activating. Configure license testing and retrieve the public licensing key.
3. Register the app in AdMob and create a banner ad unit, configure UMP privacy messages, app-ads.txt and app readiness verification. Do not use real ads for testing.
4. Generate an upload keystore privately (keytool or Android Studio); keep an encrypted offline backup. Never put the key/passwords in git or chat. In GitHub Actions secrets enter CAPTAIN_KEYSTORE_B64, CAPTAIN_KEYSTORE_PASSWORD, CAPTAIN_KEY_ALIAS, CAPTAIN_KEY_PASSWORD. Use the same upload key for all Play updates; Play App Signing manages distribution signing. A one-time switch from old debug APK to Play build may require uninstall/restore.
5. Set GitHub Actions variables CAPTAIN_ADMOB_APP_ID, CAPTAIN_ADMOB_BANNER_ID, CAPTAIN_PLAY_PUBLIC_KEY. Only use official account values. Initially keep ad banner variable empty or use official demo IDs in a separately configured internal test. Production use requires consent and actual account review.
6. Run CI, download signed AAB, upload to internal test. Verify purchase and restore, refund/revocation, privacy choices, ad loading, no ads for Pro, offline data and file import/export; verify signature and device upgrade. Client-side signature verification is implemented; stronger fraud protection using a secure server is recommended before broad paid rollout.
7. Finalize privacy policy with owner contact, data safety, listing and screenshots, verify app-ads.txt ownership, meet testing requirements and request production review.

Privacy draft: https://fwadh486-lab.github.io/Captain-App/privacy.html

Do not claim revenues or production readiness until verified.
