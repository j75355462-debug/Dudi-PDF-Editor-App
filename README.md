<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/2633baad-e978-4380-bbea-1ed81d59107b

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.

## GitHub Actions APK Build

A ready-to-run workflow is included at `.github/workflows/build-apk.yml`.

### Debug APK (Zero Secrets Needed)
1. Push your project to GitHub (`main` or `master` branch).
2. The workflow automatically decodes `debug.keystore.base64` into `debug.keystore`, builds `./gradlew assembleDebug`, and uploads `Dudi-PDF-Editor-Debug-APK` under **Actions → Artifacts**.

### Optional Signed Release APK & Play Store AAB
1. In your GitHub repo, go to **Settings → Secrets and variables → Actions** and add:
   - `RELEASE_KEYSTORE_BASE64`: Base64 string of your upload keystore (alias `upload`)
   - `STORE_PASSWORD`: Keystore password
   - `KEY_PASSWORD`: Key password
   - *(Optional)* `GOOGLE_SERVICES_JSON_BASE64`: Base64 of `app/google-services.json`
2. Open **Actions → Build Android APK → Run workflow**, choose `release` or `both`, and download the signed APK/AAB from **Artifacts**.

