# Captain — commercial release checklist

## Current beta
- Local-only tournament data; no live ads, no payments, no user accounts.
- APK is debug-signed and intended for testing only. Do not distribute as production.
- Verify on actual Android phones: launch, persistence, photo picking, backup and restore, PNG saving, sharing, offline launch, layout, and upgrade migration.

## Monetization
- Owner must create or connect Google Play Console and AdMob accounts and complete identity/payment verification.
- Register the app package com.captain.football with the accounts; configure official ad unit IDs (no invented IDs).
- Add Google Mobile Ads SDK, test ads, consent/UMP as applicable, internet permission and appropriate privacy disclosures before enabling real ads.
- Create one-time product captain_pro in Play Console; proposed price SAR 19.99, owner to approve. Integrate Play Billing, verify purchases and restore entitlement; never grant paid entitlement using a local toggle.
- Define free/pro limits and frequency caps after beta feedback.
- Update privacy policy and Play Data safety for actual SDK behavior.

## Distribution
- Use a privately controlled upload key and Play App Signing. Never store a keystore or passwords in a public repo.
- Produce signed Android App Bundle, validate target API requirements at release time, prepare screenshots and listing, run required closed testing if applicable, then request review.
- Do not claim publication or earnings until verified.
