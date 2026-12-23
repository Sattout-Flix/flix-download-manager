**English** · [العربية](README.ar.md)

<p align="center"><img src="docs/readme/en/cover.webp" alt="The window of Flix Download Manager with a running download" width="860"></p>

<h1 align="center">Flix Download Manager (FDM)</h1>
<p align="center"><b>Videos, music and files, in one place.</b><br>A fast download manager for Windows, with a download button on YouTube videos.</p>

<div align="center">

| Up to 4K | MP3 and M4A | 5 colors | 1 file to install |
|:---:|:---:|:---:|:---:|
| YouTube videos, in the quality you choose | only the sound, when that's all you need | one press, and the whole window follows | no administrator needed |

[![Version](https://img.shields.io/github/v/release/Sattout-Flix/flix-download-manager?style=for-the-badge&label=Version&color=ff7a00&labelColor=11141c)](https://github.com/Sattout-Flix/flix-download-manager/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Sattout-Flix/flix-download-manager/total?style=for-the-badge&label=Downloads&color=ff7a00&labelColor=11141c)](https://github.com/Sattout-Flix/flix-download-manager/releases)
![Windows 64-bit](https://img.shields.io/badge/Windows-64--bit-ff7a00?style=for-the-badge&labelColor=11141c)
[![License](https://img.shields.io/badge/License-Apache--2.0-ff7a00?style=for-the-badge&labelColor=11141c)](LICENSE)

### [⬇ Download the setup](https://github.com/Sattout-Flix/flix-download-manager/releases/latest)

</div>

> [!IMPORTANT]
> Download Flix only from this repository's [Releases](https://github.com/Sattout-Flix/flix-download-manager/releases). The setup is not signed with a paid certificate, so Windows SmartScreen may say it doesn't know it: *More info*, then *Run anyway*. Every release is built on GitHub from the code you see here.

## What it does

### YouTube

A download button sits in the corner of the video. Press it, choose a quality from 144p to 4K, or only the sound as MP3 or M4A, and the video goes to the app. Pasting the link into the app works too.

<p align="center"><img src="docs/readme/en/youtube.webp" alt="The download button on a YouTube video, with its list of qualities" width="860"></p>

### Files

Every file is downloaded in several parts at once. Pause it, close the app, and go on from the same place later. Put downloads in queues, let them start at a time you choose, limit their speed, and let each file go to the folder of its category.

### From your browser

The extension hands downloads from Chrome, Edge, Brave and Opera over to the app. It comes with the app, so there is nothing else to look for.

### Five colors

Press one of the five squares on the first page, and the whole window takes its color. The older themes are still there, in *Settings*.

<p align="center"><img src="docs/readme/en/colors.webp" alt="The window of Flix in its five colors" width="860"></p>

### Your language

English, Arabic (from right to left) and many more.

<p align="center"><img src="docs/readme/en/settings.webp" alt="The settings of Flix" width="860"></p>

## Install

1. Download the file that ends with `.exe` from the [latest release](https://github.com/Sattout-Flix/flix-download-manager/releases/latest) and open it.
2. For the browser: *Tools*, then *Install Browser Extension*, and choose your browser.
3. The app shows three steps: open the extensions page of your browser, turn on *Developer mode*, press *Load unpacked* and choose the folder whose path was copied for you. Keep that folder, the browser uses it from there.

You need 64-bit Windows 10 or 11.

> [!NOTE]
> The first YouTube download takes a little longer: the app fetches the tools it needs then, once. See [Privacy](#privacy).

## Updates

The app looks for a new version each time you open its window, and shows it to you if there is one. To look yourself: *Help*, then *Check for Update*. The new version comes from this repository's releases, and its checksum has to match what the release says. The browser extension is updated along with the app, and your browser picks it up on its next start.

Your downloads and settings live in `%USERPROFILE%\.flixdm`, away from the program.

## Privacy

No account, no ads, and nothing about you is collected. Besides the sites you download from, Flix only goes online for this:

| For | Goes to |
|---|---|
| New versions | github.com |
| [yt-dlp](https://github.com/yt-dlp/yt-dlp), [Deno](https://github.com/denoland/deno) and [FFmpeg](https://github.com/yt-dlp/FFmpeg-Builds), on the first video | github.com, and each file has to match its published SHA-256 |

The extension talks to the app on your own computer, and to nobody else.

## Build it yourself

You need a full JDK 25 (the [JetBrains Runtime](https://github.com/JetBrains/JetBrainsRuntime), not a headless one), [Node.js](https://nodejs.org) 22, and [NSIS](https://nsis.sourceforge.io) for the setup.

```bash
git clone https://github.com/Sattout-Flix/flix-download-manager.git
cd flix-download-manager
export SKIP_ANDROID_BUILD=true
./gradlew :desktop:app:run             # starts the app
./gradlew createReleaseFolderForCi     # makes the setup in build/ci-release
```

The extension has [its own repository](https://github.com/Sattout-Flix/flix-download-manager-browser-integration). To ship it with your build, put its `dist/chrome` into `desktop/app/resources/common/browser-extension`.

**A new release:** write what is new in `CHANGELOG.md` under the new version, for example `## 1.0.1`, commit, then push a tag:

```bash
git tag v1.0.1
git push origin v1.0.1
```

GitHub builds it and makes a **draft** release. Publish the draft, and the installed apps offer the update. If your copy of the extension has another name, set the repository variable `EXTENSION_REPOSITORY` to `owner/name`.

## Credits

Flix stands on the work of these people. Thank you.

| Who | What |
|---|---|
| [AmirHossein Abdolmotallebi](https://github.com/amir1376) | [AB Download Manager](https://github.com/amir1376/ab-download-manager), the app that Flix is a modified version of, and its [browser extension](https://github.com/amir1376/ab-download-manager-browser-integration) (Apache-2.0) |
| [yt-dlp](https://github.com/yt-dlp/yt-dlp), [Deno](https://deno.com) and [FFmpeg](https://ffmpeg.org) | Reading, downloading and joining videos. They are not part of Flix: they are fetched from their own releases |
| [Omnibus-Type](https://github.com/Omnibus-Type/Archivo) | The font Archivo (OFL-1.1) |
| [GlassBar](https://github.com/Sattout-Flix/GlassBar) | The look |
| [Blender Foundation](https://peach.blender.org) | *Big Buck Bunny*, the video in the picture (CC BY 3.0) |

## License

[Apache-2.0](LICENSE), as the app it is made from. What was changed is in [NOTICE](NOTICE).

Flix has no ties to AB Download Manager, YouTube or Google. Download only what you are allowed to.
