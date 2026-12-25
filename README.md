<img src="common/src/main/resources/assets/sound_dimmer/icon.png" width="72" align="right" alt="">

# Sound Dimmer

Adjust the volume of a single Minecraft sound, even if you don't know what it's called. Quiet a Nether portal without turning down footsteps or music.

[日本語](docs/ja.md) · [Português do Brasil](docs/pt-BR.md) · [Deutsch](docs/de.md) · [Español](docs/es.md) · [Français](docs/fr.md) · [简体中文](docs/zh-CN.md) · [한국어](docs/ko.md) · [Русский](docs/ru.md) · [Tiếng Việt](docs/vi.md)

![Searching for portal sounds and adjusting one volume in Minecraft](docs/demo.gif)

[View a still screenshot](docs/preview.png)

## Find the sound

1. Open **Options → Music & Sounds → Sound Dimmer** after you hear it.
2. Pick **Recent**. The list stays still while you read it. Preview a sound to check you have the right one.
3. Move its slider, mute it or choose **Reset**. Select **This session** for a temporary change.

Search **All sounds** by subtitle or resource ID, or open **Mods** to adjust an entire mod. The mixer keeps subtitles and vanilla category controls in place. Saved levels live in `config/sound-dimmer.cfg`. A resource pack may change how a sound is named or what you hear in a preview.

## Installation and development status

| Minecraft Java Edition | Build targets |
| --- | --- |
| 1.20.1 | Fabric, Forge |
| 1.21.1, 1.21.11 | Fabric, NeoForge |
| 26.1.2, 26.2, 26.3 | Fabric, NeoForge |
| 26.4, 26.4.1 | Fabric, NeoForge (beta loader) |

These are development builds. No public release is available yet. A green build confirms compilation and packaging. Check [the test notes](docs/testing.md) before trying a development JAR.

Use an isolated game instance with the matching loader. Place the matching JAR in its `mods` folder. Fabric also requires [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for the same game version. This client mod does not require a server installation. See [Quilt compatibility notes for 1.20.1](docs/testing.md#tested-combinations).

Run `./gradlew check` for unit tests. To build the 1.20.1 Fabric client, run `./gradlew -p loaders/fabric -Pmc=1.20.1 build` with Gradle running on JDK 25 and a JDK 17 toolchain available. On Windows use `gradlew.bat` in place of `./gradlew`. The JAR appears in `loaders/fabric/build/libs`.

## Feedback and license

[Report a problem](https://github.com/CommonMods/sound-dimmer/issues) with the game version and steps to reproduce it. [Contributions](https://github.com/CommonMods/.github/blob/main/CONTRIBUTING.md) are welcome.

[MIT](LICENSE) · [CommonMods](https://github.com/CommonMods) · Modpacks may include this mod with its license notice.

*Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.*
