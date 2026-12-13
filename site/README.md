# Landing page

Static page (pt-BR at `/`, English at `/en/`) for downloading and installing the demo.

- `python build.py` builds `dist/` with the download button switched off.
- `python build.py --apk <signed release APK>` builds it with the download on. The version comes from
  `app/build.gradle` and the size from the file.
- `run.bat deploy` builds the signed APK and the page, and publishes both on the A14 (port 8084, behind
  the Environment repository's tunnel). Raise `versionCode` and `versionName` first if the game changed.
- To look at it: `python -m http.server 8399 --bind 127.0.0.1 -d dist`

| Path | Contents |
| --- | --- |
| `src/`, `copy.json`, `site.json` | Page, styles and script; texts in both languages; public address |
| `tools/prepare_assets.py` | Makes `src/assets` and `src/fonts` from the game's art. Run it again if the address changes: the QR code holds it |
| `brief/`, `art-direction/` | The prompt given to ChatGPT and the package it returned |

The pilot portrait is generated art. The sprites, logo and screenshots come from the game.
