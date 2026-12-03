# Meowdoku Auto-Player — prototype 0.1

This is an Android Studio source project for a first-stage tap engine.

## What it does
- Uses an Android AccessibilityService with gesture permission.
- Accepts a 10-row solution (one column number per row).
- Taps the center of each selected cell in order.

## What it does NOT do yet
- It does not recognize the board from a screenshot.
- It does not infer the cat locations or solve a fresh puzzle automatically.
- Board coordinates and the solution must currently be entered manually.
- The recovered Level 23 / Level 26 solutions are reference test cases, not proof that every level uses identical layout coordinates.

## Build
1. Open this folder in Android Studio (recent version with Android SDK 35).
2. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the APK on the Samsung phone.
5. Open Android Settings > Accessibility > Downloaded apps / Installed apps > Meowdoku Auto-Player and enable it.
6. Open Meowdoku, then return to this app and enter the board's top-left screen pixel coordinates, cell size, and the 10 column numbers.
7. Press PLAY SOLUTION while Meowdoku is visible.

## Safety
The Accessibility permission is powerful. This prototype only sends the taps requested by its own Play button and does not read passwords, messages, or other app content. Disable the service in Android Settings when you are not testing it.

## Reference solutions recovered from the earlier Meowdoku session
- Level 23: 2,5,7,9,6,10,8,4,1,3
- Level 26: 9,7,4,6,8,2,5,1,3,10

## Next milestone
Add screen capture, board calibration, cat/clue recognition, constraint solving, and a preview/confirmation step before tapping.
