# Android release builds and Firebase App Distribution

## 1. Create the release keystore (once)

```bash
keytool -genkeypair -v -keystore ~/moneylink-release.jks -alias moneylink -keyalg RSA -keysize 2048 -validity 10000
```

Back up the file and its password somewhere safe, outside Git.

## 2. Sign release builds on your machine

Create `keystore.properties` in the project root. Git ignores it.

```properties
storeFile=/Users/you/moneylink-release.jks
storePassword=your-store-password
keyAlias=moneylink
keyPassword=your-key-password
```

Use the full path: `~` is not expanded. Then build:

```bash
./gradlew :androidApp:assembleRelease
```

The APK is `androidApp/build/outputs/apk/release/androidApp-release.apk`. Without
`keystore.properties` it is built unsigned, as `androidApp-release-unsigned.apk`.

## 3. Set up Firebase (once)

1. In the [Firebase console](https://console.firebase.google.com), create or open a project.
2. Add an Android app with package name `org.mypayment.gh.app`. Copy its **App ID**
   (Project settings, Your apps), which looks like `1:1234567890:android:abc123`.
   App Distribution does not need `google-services.json` in the project.
3. Open **App Distribution**, select **Get started**, and create a tester group with the alias `testers`.
4. In [Google Cloud service accounts](https://console.cloud.google.com/iam-admin/serviceaccounts)
   for the same project, create a service account with the role **Firebase App Distribution Admin**,
   then add a JSON key and download it.

## 4. Add the GitHub secrets

In the repository: **Settings, Secrets and variables, Actions, New repository secret**.

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | the keystore as base64, see below |
| `KEYSTORE_PASSWORD` | store password |
| `KEY_ALIAS` | `moneylink` |
| `KEY_PASSWORD` | key password |
| `FIREBASE_APP_ID` | the App ID from step 3 |
| `FIREBASE_SERVICE_ACCOUNT` | the whole contents of the JSON key file |

To copy the keystore as base64:

```bash
base64 -i ~/moneylink-release.jks | pbcopy    # macOS
base64 -w0 ~/moneylink-release.jks            # Linux
```

## 5. Send a build

**Actions, Firebase App Distribution, Run workflow.** The button appears once the workflow is on
the `main` branch. The run number becomes the app's `versionCode`.

## Signing certificate fingerprint

```bash
./gradlew :androidApp:signingReport
```

Add the release SHA-256 to the app in Firebase project settings if you use other Firebase
services, and to `assetlinks.json` on the server for payment links to open the app.
