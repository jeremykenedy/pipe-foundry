<p align="center">
  <a href="https://github.com/jeremykenedy/pipe-foundry#gh-light-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-light.20f4bc25c140.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-light.8c4a6ec511cb.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-light.495aed1e68e4.svg"><img src="art/banner-light.87688e9aceb7.svg#gh-light-mode-only" alt="Pipe Foundry" width="800"></picture></a>
  <a href="https://github.com/jeremykenedy/pipe-foundry#gh-dark-mode-only"><picture><source media="(max-width: 600px) and (prefers-reduced-motion: reduce)" srcset="art/banner-mobile-still-dark.9881ca3b226c.svg"><source media="(prefers-reduced-motion: reduce)" srcset="art/banner-still-dark.6b50d2e466ae.svg"><source media="(max-width: 600px)" srcset="art/banner-mobile-dark.80be69ad95cd.svg"><img src="art/banner-dark.85dcee0b4d61.svg#gh-dark-mode-only" alt="Pipe Foundry" width="800"></picture></a>
</p>

<p align="center">Polished pipes in motion.</p>

<p align="center"><strong><a href="https://github.com/jeremykenedy/fire-tv-toolkit#desktop-app">Install with Fire TV Toolkit</a></strong><br>Download Toolkit for macOS, Windows or Linux, connect your TV and open <a href="https://github.com/jeremykenedy/fire-tv-toolkit/blob/main/docs/DESKTOP.md#install-all-screensavers">Screensavers</a>.</p>

<p align="center">
  <a href="https://github.com/jeremykenedy/pipe-foundry/actions/workflows/ci.yml"><img src="https://github.com/jeremykenedy/pipe-foundry/actions/workflows/ci.yml/badge.svg" alt="Build and coverage"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="Apache 2.0"></a>
</p>
<p align="center">
  <a href="https://github.com/jeremykenedy"><img src="https://img.shields.io/github/followers/jeremykenedy?label=Follow" alt="Follow on GitHub"></a>
  <a href="https://github.com/jeremykenedy/pipe-foundry/stargazers"><img src="https://img.shields.io/github/stars/jeremykenedy/pipe-foundry?label=Star" alt="Star on GitHub"></a>
  <a href="https://github.com/sponsors/jeremykenedy"><img src="https://img.shields.io/badge/Sponsor-GitHub-pink.svg" alt="Sponsor on GitHub"></a>
</p>

[Download Pipe Foundry 1.0.0](https://github.com/jeremykenedy/pipe-foundry/releases/tag/v1.0.0) and choose **Preview animation** to try it on your TV. If you enjoy it, please star this repository on GitHub.

[![Polished pipes in motion on Fire TV](art/screenshots/preview-firetv.png)](docs/CONFIGURATION.md)

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Fire TV Toolkit](#fire-tv-toolkit)
- [Documentation](#documentation)
- [License](#license)

## Features

| Feature | What you can do | Guide |
| --- | --- | --- |
| Pipe count | Choose any number from 1 to 12. | [Scene controls](docs/CONFIGURATION.md) |
| Finish | Switch between workshop, chrome and enamel. | [Colors](docs/CONFIGURATION.md) |
| Pipe details | Adjust the thickness, hide the couplings or lock the camera. | [Pipe controls](docs/CONFIGURATION.md) |
| Motion and lighting | Change the pace and brightness or randomize the next session. | [Settings](docs/CONFIGURATION.md) |

## Requirements

Android 6.0 (API 23) or newer with OpenGL ES 2.0. The installer needs Python 3 and ADB with an authorized TV connection. See the [device checks](docs/VERIFICATION.md) for measured results.

## Installation

Download [the APK and checksum](https://github.com/jeremykenedy/pipe-foundry/releases/tag/v1.0.0). From a checkout of this repository, the guided installer can also download and check the latest release.

```sh
python3 install.py --serial YOUR_TV_IP:5555
```

Open **Pipe Foundry** and choose **Preview animation**. Press Back to return. Use your TV's screensaver picker to make Pipe Foundry active. Installing it leaves the current screensaver and sleep timer in place.

Repeat the installer command to update without deleting preferences. Select another screensaver before uninstalling with `python3 install.py --serial YOUR_TV_IP:5555 --uninstall`. The installer does not change screensaver selection or TV timers. Uninstalling removes this app's preferences.

## Fire TV Toolkit

[Fire TV Toolkit](https://github.com/jeremykenedy/fire-tv-toolkit) provides guided ADB setup, screensaver installation, launcher choices, TV timers and supported settings protection.

```sh
git clone https://github.com/jeremykenedy/fire-tv-toolkit.git
cd fire-tv-toolkit
node setup.js
```

Use a Toolkit version that lists `pipe-foundry`. The install command also updates an existing copy. Select a different screensaver before removal.

```sh
firetv-screensavers --install=pipe-foundry --yes
firetv-set-screensaver --set=pipe-foundry --yes
firetv-screensavers --uninstall=pipe-foundry --yes --force
```

Fire TV UI discovers an installed protected DreamService and opens its app-owned settings. If your download catalog omits Pipe Foundry, use the standalone installer above.

## Documentation

- [Controls and screenshots](docs/CONFIGURATION.md)
- [Device checks](docs/VERIFICATION.md)
- [Build and tests](docs/BUILDING.md)
- [Integration guide](docs/INTEGRATION.md)
- [Release notes](docs/v1.0.0.md)

## License

Pipe Foundry is licensed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE).
