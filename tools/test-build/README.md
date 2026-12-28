# Nyx ccNC test package

This workflow exists only on the Nyx-Asteria fork's default branch, not in the
upstream feature PR. Run **Actions → Nyx ccNC test package → Run workflow**.
Successful push-triggered CI runs on the widget branch also trigger packaging,
and `repository_dispatch` event `build-ccnc-test` is supported.

Add the four repository Actions secrets:
`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`,
`ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`. Use a dedicated PKCS12 **test** key,
with the same key and store password. Never use or ask for the official ccNC
release key. Do not commit the keystore. The workflow calculates the expected
public fingerprint from your key and runs the normal `mkgen5w.sh` with
`CCNC_CERT_SHA256`/keystore overrides. All apps are rebuilt and share that key.
Voice is excluded from this test USB package; resuming Voice tests would require
the separately signed matching Voice package.

The workflow downloads the exact **publicly distributed** upstream 2.1.2.1
NEMESIS release, verifies its SHA-256, and restores the already distributed
artwork, fonts, and videos into the normal ignored source paths. It never
uses placeholder art or publishes a private ccNC firmware dump. Home's
theme patcher and the rest of the APKs and patchers are built normally from
the selected feature sources. Revisit the pinned baseline when rebasing PR1
onto a different upstream version.

The first install must be a clean install after removing the official-signed
ccNC suite. Later builds with the same test key can update normally. Do not
silently uninstall a mismatched APK: that would erase its app data and break
reverse updates. NEMESIS keeps its existing package/rollback and certificate
checks.

Download the test NEMESIS package, USB ZIP, checksum and source SHA from the
workflow artifacts. These are public fork test artifacts, not official releases.
