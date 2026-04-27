# Oh My Closet Android MVP Design

Date: 2026-04-27
Status: Approved design, pending implementation plan
Target platform: Android

## Product Goal

Oh My Closet is a local-first Android clothing management app. The first MVP must let the user turn real clothing photos into structured wardrobe assets, organize those assets locally, receive rule-based outfit suggestions, record worn outfits, and inspect wardrobe data.

All wardrobe data stays on the device: clothing records, tags, generated white-background images, outfits, favorites, and wear logs. The only planned network call in the MVP is weather lookup for recommendation context.

## Approved Scope

In scope:

- Native Android app built with Kotlin, Jetpack Compose, Room, and local file storage.
- Bottom navigation with three primary destinations: Home, center Add, and Recommend.
- Home combines data overview on top and category closet below.
- Photo input from camera or gallery.
- Local garment segmentation with LiteRT/TensorFlow Lite and GPU delegate.
- CPU fallback when GPU delegate is unavailable.
- Flat-lay or hanging garment photos are the primary input target.
- A single source photo may contain one or more garments; each confirmed garment becomes a separate closet item.
- Generated white-background garment images are the stored garment assets.
- Manual crop fallback when segmentation misses or misidentifies a garment.
- Required garment fields: category, color, season, and formality.
- Optional garment fields: style, scene, material, custom tags, favorite status, and note.
- Structured tags plus custom user tags.
- Local rule-based outfit recommendations.
- Weather context from foreground location and QWeather, with manual weather override.
- Outfit favorites and garment favorites.
- Wear logging through a "record worn" action.
- Wardrobe data overview, category statistics, usage statistics, and organization suggestions.
- Direct deletion: deleting a garment means removing the garment and cleaning related outfits, favorites, generated image files, and wear logs.

Out of scope for the MVP:

- iOS, web, cloud sync, user accounts, community features, shopping recommendations, background location, remote AI outfit generation, local LLM outfit generation, and brush-based mask editing.

## Architecture

The app is split into five modules with clear responsibilities.

### Capture

Handles camera and gallery input. It returns source image handles to the segmentation flow and owns Android media permissions.

### Segmentation

Runs local image segmentation. The MVP uses a bundled TensorFlow Lite model through LiteRT/TensorFlow Lite. The runtime tries GPU delegate first and falls back to CPU. The module exposes a stable interface:

- input: source bitmap or image URI
- output: zero or more garment candidates
- candidate data: mask or crop bounds, preview bitmap, generated white-background bitmap, confidence when available

The implementation must keep the model replaceable. The app code should depend on a `SegmentationEngine` abstraction rather than a specific model class.

### Closet

Owns garment records, structured fields, custom tags, favorites, filtering, batch selection, and deletion.

### Recommendation

Owns weather context, user recommendation inputs, local scoring rules, generated outfit candidates, outfit favorites, and wear logging.

### Insights

Computes home overview data, category distributions, usage metrics, and organization suggestions from Room data.

## App Structure

The bottom navigation has three destinations:

- Home on the left.
- Add as a centered primary action.
- Recommend on the right.

### Home

The top area shows a data overview:

- garment count
- favorite garment count
- recent additions
- category distribution
- color distribution
- season distribution
- simple organization suggestions
- usage summaries after wear logs exist

The lower area is the category closet:

- garment grid using white-background images
- category chips
- filters for category, color, season, style, scene, custom tags, and favorite state
- batch select
- delete selected garments

### Add

Add starts the recording flow:

1. Choose photo from gallery or take a photo.
2. Run local segmentation.
3. Show candidate garment white-background previews.
4. Let the user remove wrong candidates.
5. Let the user manually crop missing garments.
6. Ask for required fields for each garment.
7. Save confirmed garments.

### Recommend

Recommend uses structured inputs plus an optional note:

- weather from current location, or manual weather
- temperature or temperature band
- scene
- style
- formality
- preference for favorite garments
- optional note

The MVP stores the note with the recommendation request but does not depend on complex natural language parsing.

## Recording and Segmentation Flow

The MVP recording flow is:

```mermaid
flowchart TD
    A["Camera or gallery photo"] --> B["Local TFLite segmentation"]
    B --> C{"Candidates found?"}
    C -- "Yes" --> D["Generate white-background candidates"]
    C -- "No" --> E["Manual crop fallback"]
    D --> F["Candidate confirmation"]
    E --> F
    F --> G["Required metadata"]
    G --> H["Save garments locally"]
```

The primary expected source photos are flat-lay or hanging garment photos. Photos of clothing worn by a person are not a quality target for the first MVP.

Error handling:

- If model loading fails, the user can continue with manual crop.
- If GPU delegate fails, inference retries on CPU.
- If no candidate is found, the user can retake the photo or manually crop.
- If saving fails, the confirmation state and entered metadata remain available for retry.

## Local Data Model

### Garment

Fields:

- `id`
- `imagePath`
- `category`
- `colors`
- `seasons`
- `formality`
- `styles`
- `scenes`
- `material`
- `customTags`
- `isFavorite`
- `note`
- `createdAt`
- `updatedAt`
- `lastWornAt`, derived from wear logs

Required at save time:

- `category`
- `colors`
- `seasons`
- `formality`

### Tag

There are two tag layers:

- structured tags: category, color, season, formality, style, scene, material
- custom tags created by the user

Structured tags drive recommendation and statistics. Custom tags support personal organization. Users can add custom tags in the MVP; system field families remain part of the app.

### Outfit

Fields:

- `id`
- `garmentIds`
- `recommendationSnapshot`
- `isFavorite`
- `createdAt`
- `lastWornAt`
- `wearCount`

The recommendation snapshot stores weather, temperature, scene, style, formality, favorite preference, and optional note at the time the outfit was generated or saved.

### WearLog

Fields:

- `id`
- `outfitId`
- `garmentIds`
- `wornAt`
- `weatherSnapshot`
- `scene`
- `note`

Wear logs are created when the user records an outfit as worn.

### Deletion

Deleting a garment means the garment has been removed from the real wardrobe. The app performs direct deletion:

- delete the garment record
- delete generated image files for that garment
- remove the garment from favorites
- delete outfits that contain the garment
- delete wear logs that contain the garment

No archive or soft-delete behavior is included in the MVP.

## Weather Integration

Weather supports recommendation, but wardrobe data remains local.

Primary provider: QWeather.

References:

- QWeather realtime weather: https://dev.qweather.com/docs/api/weather/weather-now/
- QWeather city lookup and coordinate lookup: https://dev.qweather.com/docs/api/geoapi/city-lookup/

Backup candidate for later: Caiyun Weather, especially if minute-level precipitation becomes important.

Reference:

- Caiyun Weather API: https://docs.caiyunapp.com/weather-api/

Behavior:

- The app requests foreground location only.
- The app should work with approximate location.
- No background location is requested.
- The user triggers weather lookup from Recommend.
- The app sends coordinates to the weather provider and receives weather context.
- Weather results are cached locally for 60 minutes.
- If permission is denied, location fails, network fails, or provider auth fails, the user can manually choose weather and temperature.

Weather fields used by recommendation:

- weather text
- temperature
- feels-like temperature when available
- wind
- humidity
- precipitation when available
- observation or update time

Credential boundary:

- Weather credentials must not be committed.
- For local development, credentials live in local build configuration.
- Before public distribution, weather provider authentication must be revisited. If provider credentials cannot be safely embedded in a client app, add a minimal weather-token/proxy service that stores no wardrobe data.

Android location behavior follows Android's foreground location model and approximate/precise permission behavior:

- https://developer.android.com/develop/sensors-and-location/location/permissions

## Recommendation Rules

Recommendation is local and deterministic in the MVP.

Inputs:

- weather
- temperature band
- scene
- style
- formality
- favorite preference
- optional note

The scoring system ranks garments by:

- season match
- temperature suitability
- weather suitability
- scene match
- style match
- formality match
- color compatibility
- favorite preference
- recent wear penalty when enough wear logs exist

The outfit builder tries to create complete combinations:

- top + bottom + shoes
- top + bottom + outerwear + shoes
- dress + shoes
- dress + outerwear + shoes

First-version color rules are conservative:

- neutral colors are easier to combine
- bright colors are limited to one main garment per outfit
- same-family outfits are allowed
- low-contrast monotone outfits should be avoided unless style calls for it

When the closet lacks a required category, the result should say which category is missing rather than forcing a weak recommendation.

## Data Presentation

Home data is computed in layers.

Immediately useful after garments exist:

- garment count
- favorite garment count
- category distribution
- color distribution
- season distribution
- recent additions
- organization suggestions based on category, color, and season balance

Useful after wear logs exist:

- frequently worn garments
- frequently worn outfits
- recently worn
- long-unworn garments
- outfit wear count

Organization suggestions:

- category imbalance, such as too few outerwear items
- seasonal imbalance, such as many summer garments but few winter garments
- color concentration, such as too many similar dark items
- unused favorites after wear logs exist

## Milestones

### M1: Local Closet Skeleton

Deliver:

- Compose app shell
- Home/Add/Recommend navigation
- Room schema
- local image storage abstraction
- create garment from a bundled sample image or user-selected local image before segmentation is integrated
- required metadata form
- favorite, filter, batch select, and delete
- first home statistics from stored garment data

Acceptance:

- The app can run on Android.
- A user can create, view, filter, favorite, and delete local garments without network access.

### M2: Recording and Segmentation Loop

Deliver:

- camera and gallery input
- TFLite model loading
- GPU delegate path
- CPU fallback path
- generated white-background candidates
- candidate confirmation
- manual crop fallback
- save confirmed garments

Acceptance:

- A flat-lay or hanging garment photo can become at least one confirmed white-background garment asset.
- If the model fails, manual crop still allows saving a garment.

### M3: Recommendation and Weather

Deliver:

- foreground location permission flow
- weather lookup through QWeather
- weather caching
- manual weather override
- local recommendation scoring
- outfit generation
- outfit favorite
- record worn

Acceptance:

- The user can get a recommendation from weather and structured preference inputs.
- The recommendation works when weather API fails by using manual weather.

### M4: Insights

Deliver:

- complete home overview
- category, color, and season charts or summaries
- usage metrics from wear logs
- organization suggestions
- long-unworn and frequent-wear summaries

Acceptance:

- Home reflects both wardrobe assets and wear behavior.
- Data updates after adding garments, deleting garments, favoriting, saving outfits, and recording wear.

## Testing Strategy

Unit tests:

- recommendation scoring
- outfit combination rules
- color compatibility rules
- tag filtering
- statistics and organization suggestions
- deletion cascade rules

Database tests:

- Garment, Outfit, and WearLog CRUD
- required field enforcement
- deletion cleanup

Segmentation tests:

- model unavailable
- GPU unavailable
- CPU fallback
- no candidate found
- multiple candidates found
- manual crop candidate creation

UI flow tests:

- add garment
- confirm segmentation candidates
- manual crop fallback
- edit required metadata
- filter closet
- batch delete
- recommend outfit
- favorite outfit
- record worn

Permission and network tests:

- camera permission denied
- gallery permission denied
- location permission denied
- approximate location only
- weather API failure
- offline recommendation with manual weather

## Implementation Notes

The app should be built in small runnable slices. The first implementation plan should start with M1 so that the project has a running Android app, a visible home screen, and local CRUD before integrating model inference.

The segmentation model is a replaceable app asset. The MVP requires a bundled TFLite-compatible segmentation model and a working adapter, but model training or model quality optimization is a separate effort from the Android app architecture.
