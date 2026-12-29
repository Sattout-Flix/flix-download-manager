# Changelog

## Unreleased

### Added

### Changed

### Deprecated

### Removed

### Fixed

### Security

## 1.0.8

### Added

- An option to quit the app when its main window is closed (off by default)
- `Esc` closes the download progress and download finished windows
- The add window can remember to add a numbered file when the download already exists (can be turned off in the settings)
- The browser extension shows the progress of the running downloads, and has an Arabic translation and its own language option
- The release notes of the update window are shown in Arabic when the app is in Arabic

### Fixed

- With "track deleted files" on, unfinished downloads (videos, streams, and files with the `.part` extension) are no longer removed from the list together with their data
- The speed limit no longer makes downloads much slower than the chosen speed
- "Update existing download" updates the link of the download
- A file name with characters that are not allowed, sent by the server, no longer blocks adding the download
- File names are read correctly when the server puts a space after them
- Web pages that send their size can be downloaded
- Renaming a file in the add window keeps the folder you chose
- A new default download folder can be typed
- The maximum concurrent downloads field shows the value of the selected queue
- A temporary failure while saving the categories no longer stops them from being saved
- Uninstalling removes the "start on boot" entry

## 1.0.7

### Fixed

- The popup of the browser extension opens at its full width again

## 1.0.6

### Changed

- Flix has a website, and the website links of the app open it

## 1.0.5

### Changed

- The app uses about a third less memory
- The update window no longer uses the CPU while it is open

## 1.0.4

### Changed

- The name of a video is only its title, without a random code and the quality
- When the link of a video has only an id, its name is the title of the page

### Fixed

- The name was the title of the previous page when a video was opened inside a site
- The button wasn't above the video on sites with an isolated player, like ok.ru

## 1.0.3

### Changed

- Downloads use 16 connections instead of 8, so they get more of the line when other programs use it too
- Videos of YouTube are downloaded with more than one connection
- The name field of the add window is as wide as the window
- The link of the extension opens the page of this project

### Fixed

- After an update of the app, the browser kept running the old background script of the extension, so there was no download button on most sites
- Arabic letters were cut off in the text fields

## 1.0.2

### Added

- Download the streams of many more sites: HLS and DASH, also when the sound is separate from the video
- The extension finds the streams of a page by itself, and each video has a button with its own qualities
- When the source of a video isn't known, the button sends its page to the app

### Changed

- The download button is above the right corner of the video, on YouTube and all other sites
- The quality is shown as a tag in the list of the button
- The button is hidden in fullscreen

### Fixed

- The button of a video in a frame was far away from it

## 1.0.1

### Added

- An update is installed only when its checksum matches the release

## 1.0.0

First release of Flix Download Manager, based on AB Download Manager 1.12.0

### Added

- Download videos and audio from YouTube with quality selection
- Install the browser extension from `Tools > Install Browser Extension` (Chrome, Edge, Brave and Opera)
- Five glass colors, on the first page and in the settings
- The app looks for a new version when its window is opened

### Changed

- New name (FDM for short), logo and look
- Sizes and speeds are shown in the right order in right to left languages
- Updates are received from the repository that built the app
- The window's buttons are smaller and don't cover the logo
