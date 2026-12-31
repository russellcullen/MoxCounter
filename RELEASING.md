# Releasing

Two GitHub Actions workflows build the app from `main` and send it to testers:

- **Deploy Android** uploads to a testing track on Google Play: closed testing (`alpha`) unless you pick `internal`. Google may review a closed testing release before testers get it. Internal testing is quicker, for trying a build yourself first.
- **Deploy iOS** uploads to App Store Connect, where the build appears in TestFlight once Apple has processed it.

To start one, open the Actions tab, pick the workflow and choose **Run workflow**. Promoting a build beyond testers is done by hand in Play Console or App Store Connect.

## Version numbers

The build number is 1000 plus the workflow's run number, so it goes up by itself. Neither store accepts a number twice. To try again after an upload that worked, start a new run instead of re-running the old one.

A new repository starts counting from 1 again. If you ever move the workflows after using them, raise the 1000 in both.

The version people see is `versionName` in `app/build.gradle.kts` and `MARKETING_VERSION` in the Xcode project (set for both Debug and Release). Change them together.

## Secrets

Add these under Settings > Secrets and variables > Actions. Never commit them.

| Secret | Value |
|--------|-------|
| `ANDROID_KEYSTORE_BASE64` | The upload keystore file, encoded as base64 |
| `ANDROID_KEYSTORE_PASSWORD` | The keystore's password |
| `ANDROID_KEY_ALIAS` | The name of the key inside the keystore |
| `ANDROID_KEY_PASSWORD` | The key's password, often the same as the keystore's |
| `PLAY_SERVICE_ACCOUNT_JSON` | The whole JSON key file of a Google Cloud service account |
| `APP_STORE_CONNECT_KEY_ID` | The API key's ID |
| `APP_STORE_CONNECT_ISSUER_ID` | The issuer ID shown above the list of API keys |
| `APP_STORE_CONNECT_PRIVATE_KEY` | The whole `.p8` file, including its first and last lines |

The [GitHub CLI](https://cli.github.com) can set the files without copying and pasting:

```bash
base64 < upload.jks | gh secret set ANDROID_KEYSTORE_BASE64
gh secret set PLAY_SERVICE_ACCOUNT_JSON < service-account.json
gh secret set APP_STORE_CONNECT_PRIVATE_KEY < AuthKey_XXXXXXXXXX.p8
```

### Android upload key

Google holds the key that signs the app people install. The upload key only proves that a build comes from you. If you forget its alias, `keytool -list -keystore upload.jks` shows it. If the key is lost, you can [ask Google to reset it](https://support.google.com/googleplay/android-developer/answer/9842756).

### Google Play service account

1. In Google Cloud, enable the [Google Play Android Developer API](https://console.cloud.google.com/apis/library/androidpublisher.googleapis.com).
2. Create a service account there without any roles, then add a JSON key to it.
3. In Play Console, open **Users and permissions** and invite the service account's email address. Give it access to this app only, with permission to release to testing tracks.

### App Store Connect API key

In App Store Connect, open **Users and Access > Integrations > App Store Connect API** and create a team key with the **Admin** role. Apple keeps the distribution certificate and only lets Admin keys sign with it. The `.p8` file can be downloaded only once.
