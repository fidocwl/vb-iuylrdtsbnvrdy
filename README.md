# Target Health (Fabric 1.21.11)

Client-side mod. Aim at another player and their health shows under your crosshair as `[heart] 12/20`.
If they have absorption the heart and number turn yellow, e.g. `12+4/20`.

Build:  ./gradlew build     (jar ends up in build/libs/, use the one WITHOUT "-sources")
Test:   ./gradlew runClient
(Building needs JDK 25 to run Gradle; the mod itself targets Java 21.)

## Build with GitHub Actions
Push this project to a GitHub repo, open the Actions tab, open the latest run and download the "targethealth-jar" artifact.
Use the jar that does NOT end in "-sources".

## Settings
Press **H** in game (change it under Options > Controls > Target Health) to open the settings screen:
sliders for the position and the colors, with a live preview. Settings are saved to config/targethealth.json.
