[English](../README.md) · 日本語

# Sound Dimmer

設定の「サウンド設定」から Sound Dimmer を開きます。気になる音が聞こえたら「最近の音」から選び、試聴しながら個別に音量を下げられます。

![Sound Dimmer](./preview.png)

## 使い方

今回だけ変更したいときはセッション用の設定を選んでください。MOD ごとの音量も別に調整できます。

## ビルドと動作確認

開発版です。公開用ファイルはまだ配布していません。 クライアント側に導入します。Fabric では対象バージョンの Fabric API も必要です。

Minecraft Java Edition 1.20.1 (Fabric, Forge) · 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 (Fabric, NeoForge)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) · [Gradle](testing.md)

```sh
./gradlew check
./gradlew -p loaders/fabric -Pmc=1.20.1 build
```

[不具合を報告](https://github.com/CommonMods/sound-dimmer/issues) · [MIT](../LICENSE) · [CommonMods](https://github.com/CommonMods)
