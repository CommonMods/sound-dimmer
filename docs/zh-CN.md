[English](../README.md) · 简体中文

# Sound Dimmer

在“音乐和声音”中打开 Sound Dimmer。试听最近播放的声音，单独调低让你分心的音效。

![Sound Dimmer](./preview.png)

## 使用方法

可以仅在本次游戏中应用更改，也可以按模组分别调整音量。

## 构建与测试

开发中，暂未发布安装包。 在客户端安装。使用 Fabric 时，还需安装与游戏版本匹配的 Fabric API。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[报告问题](https://github.com/CommonMods/sound-dimmer/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
