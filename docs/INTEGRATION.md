# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `pipe-foundry` |
| Repository | `jeremykenedy/pipe-foundry` |
| Package | `com.jeremykenedy.pipefoundry` |
| Dream | `com.jeremykenedy.pipefoundry/.FoundryDreamService` |
| Settings | `com.jeremykenedy.pipefoundry/.SettingsActivity` |
| APK | `pipe-foundry.apk` |
| Checksum | `pipe-foundry.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.pipefoundry.settings/schema` |
| Values | `content://com.jeremykenedy.pipefoundry.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/pipe-foundry/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `39a35e9f519dfb3e93383357d9a480cb399dfc781dd2737bbf66dedc7f568c0e`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.pipefoundry.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.pipefoundry.settings/settings --bind key:s:palette --bind value:s:chrome
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.pipefoundry/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 58277 bytes. Its SHA-256 digest is `0956af89f11f8564da816f0cc0f3f266c85d19a0ce5306bbbf5f5fa500175919`.
