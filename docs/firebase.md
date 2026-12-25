# Firebase setup

The Firebase SDK (Core and Analytics) is already added to both apps. Each needs its config file
from the [Firebase console](https://console.firebase.google.com). Use one Firebase project for both.
Until a file is added, that app builds and runs without Firebase.

| | Android | iOS |
|---|---|---|
| Register as | `org.mypayment.gh.app` | `org.mypayment.gh.app.PaymentApp` |
| Download | `google-services.json` | `GoogleService-Info.plist` |
| Put it in | `androidApp/` | `iosApp/iosApp/` |

Commit both files, so that CI builds include Firebase. They identify the project and are not
secret keys. Never commit the service account JSON used for App Distribution.

In the console's "Add Firebase SDK" and "Add initialisation code" steps there is nothing to copy:
press Next.

On the first iOS build, Xcode downloads the Firebase package. This can take several minutes.
