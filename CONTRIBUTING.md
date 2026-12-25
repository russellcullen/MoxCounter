# Contributing

Bug reports, ideas and pull requests are welcome.

For anything bigger than a small fix, please open an issue first so we can agree on the approach. Mox Counter is meant to stay simple: one screen, no accounts, no ads and no network access.

## Making a change

1. Set up the project with the [Getting started](README.md#getting-started) steps. The [architecture notes](README.md#architecture) explain how the code fits together.
2. Keep each pull request to one change, and add or update tests when behavior changes.
3. Before you open the pull request, format the code and run the shared tests:

   ```bash
   ./gradlew formatKotlin lintKotlin
   ./gradlew :shared:jvmTest
   ```

4. In the description, say what changed and why. Include a screenshot if the change is visible, and say which devices you tried it on.

GitHub runs the same checks on every pull request. It also runs the Android tests on an emulator if the change can affect the Android app, and builds the iOS app if its own files or the build setup change. It never runs the iOS app, so if your change affects iOS and you have a Mac, please try it there.

If the change can affect the Android app, the checks also build an installable copy. For a pull request from a fork, download it from the workflow run's page.

## License

By contributing, you agree that your work is licensed under the [Apache License 2.0](LICENSE). Only submit code, icons and other assets that you made or have the right to share under it.
