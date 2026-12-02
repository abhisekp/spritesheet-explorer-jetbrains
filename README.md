# Spritesheet Explorer for JetBrains IDEs

[![Get from Marketplace](https://img.shields.io/badge/Get%20from-Marketplace-18181b?logo=jetbrains)](https://plugins.jetbrains.com/plugin/36664-spritesheet-explorer)

[Landing page](https://spritesheet-explorer.app.abhisekp.com/jetbrains/) · [Terms of Service](https://spritesheet-explorer.app.abhisekp.com/jetbrains/terms.html) · [Privacy Policy](https://spritesheet-explorer.app.abhisekp.com/jetbrains/privacy.html)

Browse local sprites directly in the Project view of IntelliJ Platform IDEs. A folder with a TextureAtlas XML file and its companion image gets an atlas icon. Right-click the folder, XML file, or adjacent sheet image and choose **Open Spritesheet Explorer**. If several atlases match, choose one. Select a sprite to see the packed pixels and coordinates.

The plugin targets IntelliJ Platform build 243 (2024.3) and newer and uses only the platform module. It reads TextureAtlas/SubTexture XML and PNG, JPEG or GIF images locally. Preview coordinates refer to the packed sheet. It does not reconstruct trimming or rotation.

## Build and install

Use JDK 21 and Gradle 8.13. Run `gradle buildPlugin`. In your IDE, open **Settings → Plugins → gear → Install Plugin from Disk** and select the ZIP from `build/distributions/`.

## Release

Pull requests and pushes to main build and test the plugin. A matching version tag also submits the verified ZIP to [Marketplace listing 36664](https://plugins.jetbrains.com/plugin/36664-spritesheet-explorer) for review. The listing uses XML ID `com.abhisekp.spritesheetexplorer`.

Create a JetBrains Marketplace permanent token and store it as the GitHub Actions environment secret `PUBLISH_TOKEN` in the `marketplace` environment. For each update, increment `pluginVersion` in `gradle.properties`, commit the change to main, and push the matching tag (for example, `v1.0.1`). The workflow uploads the exact ZIP from the successful build to the default Marketplace channel.
