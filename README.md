<h1 align="center"><img width="120" src="assets/logo/flix_logo.png" alt="Flix Download Manager Logo"><br>Flix Download Manager</h1>

A download manager for Windows with YouTube support and a browser extension.
It's a modified version of [AB Download Manager](https://github.com/amir1376/ab-download-manager), see [NOTICE](NOTICE).

## Release a new version

1. Add the changes to `CHANGELOG.md` under the new version, for example `## 1.0.1`
2. Push a tag: `git tag v1.0.1 && git push origin v1.0.1`
3. GitHub Actions builds the installer and creates a **draft** release. Publish it, then the installed apps offer the update.

The browser extension is taken from `<your account>/ab-download-manager-browser-integration`.
If your fork has another name, set the repository variable `EXTENSION_REPOSITORY` to `owner/name`.

## Get changes of the original project

Merge the `master` branch of the original repository into yours and resolve the conflicts.

## Third party tools

`yt-dlp`, `Deno` and `FFmpeg` are not included. They are downloaded from their official GitHub releases
on the first video download and verified with their published SHA-256.

## License

[Apache License 2.0](LICENSE)
