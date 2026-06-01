# Font Installation Required

This project uses Google Fonts:
- **Share Tech Mono** (monospace, data display)
- **Exo 2** (geometric sans, labels)

## Setup Steps

1. Download fonts from Google Fonts:
   - Share Tech Mono: https://fonts.google.com/specimen/Share+Tech+Mono
   - Exo 2: https://fonts.google.com/specimen/Exo+2

2. Extract TTF files:
   - `share_tech_mono_regular.ttf`
   - `exo2_regular.ttf`
   - `exo2_semibold.ttf`
   - `exo2_bold.ttf`

3. Place in font directories:
   ```
   app/src/main/res/font/
   wear/src/main/res/font/
   ```

4. Android Studio will automatically index these for use in `FontFamily`.

Both fonts are licensed under the SIL Open Font License (OFL) and are free to bundle.
