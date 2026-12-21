# Dial TV for Mac

This native SwiftUI controller installs the bundled Android launcher on an Android TV or Google TV running Android 8 or newer. The Mac build targets Apple Silicon and macOS 14 or later.

1. On a trusted local network, enable the TV's ADB debugging and use its network debugging address. If your TV requires wireless pairing, pair it first using Android platform tools. Use the connection port in Dial TV.
2. Enter the IPv4 address, optionally followed by the port, and choose Connect. The default port is 5555. Approve this Mac on the TV if prompted.
3. Check the model. Select a preview and choose Apply to TV. The images show example apps from an emulator.
4. Restore previous home returns the saved Home app and system animation scales. Dial TV stays installed. Turn off debugging on the TV when finished.

Faster transitions sets the three system animation scales to at most 0.5×. Lightweight effects skips launcher motion and cinematic artwork. Both are optional. Reapplying with Faster transitions off restores the speeds in the original backup.

The app keeps the previous Home component and animation settings per device and profile under ~/Library/Application Support/Dial TV. Keep that backup until you restore. If Dial TV is already Home without a backup, select another Home on the TV before applying to create one. Some firmware blocks Home changes. The Mac app never disables the stock launcher or debloats packages. The separate upstream tools remain available.

## Local build

Run `./macOS/build.sh` from the repository with Swift command line tools, JDK 17, Android SDK 34 and adb on PATH. The script packages local platform tools, notices, previews and the release APK. The resulting app uses ad hoc signing. The APK uses the local Android debug certificate, so Android may reject updates to another build with a different signing key.

## Visual review

| Difference | Concept | Native window | Adjustment |
|---|---|---|---|
| Device state | Example TV already connected | Real connection starts empty | Disable Apply until verified |
| Switch placement | Right-aligned pair | Labels initially positioned switches unevenly | Align both with flexible spacers |
| TV preview | Decorative TV frame | Actual emulator capture | Use the full 16:9 area for legibility |
| Theme picker | Wallpaper samples | Seven real layout thumbnails | Keep a blue selection border and names |
| Optimizations | Two switches on | Both initially off | Add brief explanations and require opt-in |
| Restore | Always available | Depends on saved Home | Enable only for the connected profile with backup |
