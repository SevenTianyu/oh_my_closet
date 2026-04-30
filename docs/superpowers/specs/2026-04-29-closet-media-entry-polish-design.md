# Closet Media Entry Polish Design

## Goal

Make the M1 APK usable for real phone testing by replacing the sample-only add flow with real photo entry points, reducing Home filter screen usage, and making visible tags Chinese.

## Approved Approach

Use the recommended option selected by the user: support both system camera capture and system gallery/photo picker. Remove the sample-image primary flow from the Add screen. A garment can only be saved after the user has taken a photo or selected one from the gallery.

## UX Requirements

- Add screen shows two image-source actions: `拍照` and `从相册选择`.
- After a photo is captured or selected, Add screen shows that an image is ready.
- `保存衣物` is disabled until a local image path is available.
- Category, color, season, and formality options are shown in Chinese.
- Saved garment cards and filter chips also show Chinese labels.
- Home filter area is collapsed by default. It shows a compact summary plus an `展开筛选` / `收起筛选` control.
- When collapsed, the garment grid gets more vertical space.

## Technical Requirements

- Use Android system intents/contracts, not a custom camera implementation.
- Store captured or selected images inside app-private local storage.
- Keep Room and local file storage as the source of truth.
- Do not add segmentation, white-background extraction, weather, or recommendation logic in this iteration.
- Keep Android backup disabled.

## Testing Requirements

- Unit tests should cover that `ClosetViewModel.addGarment` saves the provided local image path directly.
- Instrumentation/Compose tests should compile and cover:
  - Chinese add-screen options.
  - Save disabled before image selection.
  - Chinese metadata shown after add.
  - Home filter collapsed/expanded behavior.
- Connected Android tests still require a physical device or emulator.
