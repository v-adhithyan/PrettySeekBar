<h1 align="center">PrettySeekBar</h1>
<h4 align="center">Android library</h4>

<p align="center">
<a target="_blank" href="https://jitpack.io/#v-adhithyan/PrettySeekBar"><img src="https://jitpack.io/v/v-adhithyan/PrettySeekBar.svg"/></a>
 </p>

PrettySeekBar is a circular Android seek bar for audio players and timers. Drag around the ring to seek, or let it track playback.

## 2016 vs. 2026

![The 2016 clock hand on the left and the 2026 breathing circles with a clockwise progress arc on the right](screen-capture/comparison.gif)

The idea came from Headspace’s meditation player. The [original 2016 demo](screen-capture/demo.gif) used a moving clock hand. Ten years later, the Java custom view still draws the dial on an Android Canvas, but the breathing animation and playback progress now run independently.

| Feature | 2016 | 2026 |
| --- | --- | --- |
| Breathing | Each redraw changed the radius by one pixel. Dragging triggered extra redraws and sped up the pulse. | A cosine curve uses elapsed time to expand for three seconds and contract for three seconds, easing into each turn. |
| Progress | A hand pointed from the center to the current position. | An arc fills clockwise from twelve o’clock. Its tip marks the current position. |
| Seeking | The view searched 360 points for one close to your finger. | The ring stays still as the circles breathe. The view uses `atan2` to turn a tap or drag into an angle. |
| Audio sync | The demo assumed a 60-second track and counted time separately from the player. | The arc and elapsed time follow the player’s actual position and track duration. |

## Run the sample

Open the repository root in Android Studio with Android SDK Platform 36 installed.
Use the Gradle wrapper with Android Studio’s bundled JDK 25 or JDK 21 and let Gradle sync.
Select `PrettySeekBar_sampleapp`, choose a device or emulator running API 19 or higher, and click **Run**.

To build from the command line, run `./gradlew :PrettySeekBar_sampleapp:assembleDebug`.

## Use the updated library

The original JitPack dependency (`com.github.v-adhithyan:PrettySeekBar:v1.0`) refers to the 2016 version. To use the 2026 animation, include the `PrettySeekBar_library` module from this checkout and add it to your app’s dependencies as the sample does.

```groovy
dependencies {
    implementation project(':PrettySeekBar_library')
}
```

### Add the view

```xml
<com.avtechlabs.prettyseekbar.PrettySeekBar
    xmlns:pretty="http://schemas.android.com/apk/res-auto"
    android:id="@+id/prettySeekBar"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    pretty:outerCircleFillColor="#009688"
    pretty:innerCircleFillColor="#FFFFFF" />
```

Circles are round by default. Add `pretty:distortCircles="true"` to the view for the sample’s slightly irregular outline. The breathing layers, progress arc, and touch target follow the same shape.

The sample also sets `pretty:fillProgressBand="true"`. The elapsed portion fills clockwise with the background color across the full band. Leave this off for the original thin arc and marker. Both styles support dragging. The sample places a separate play/pause button over the center and shows elapsed time below the dial.

### Drive the progress arc

For a standalone timer, set the duration in seconds (default 100). Pausing the arc leaves the breathing animation running.

```java
PrettySeekBar dial = findViewById(R.id.prettySeekBar);
dial.setMaxProgress(60);
dial.makeProgress();
// Call dial.pauseProgress() to pause and dial.makeProgress() to resume.
```

For audio, call `setProgressFraction()` on the UI thread as playback advances. Pass a value from 0 to 1. This disables the standalone timer.

```java
dial.setProgressFraction(player.getCurrentPosition() / (float) player.getDuration());
```

The [sample activity](PrettySeekBar_sampleapp/src/main/java/com/avtechlabs/prettyseekbardemo/MainActivity.java) uses `OnPrettySeekBarChangeListener` to pause playback when a drag starts, preview the time while dragging, and seek on release. Playback resumes only if it was playing before the gesture.

## Author
* Adhithyan V

## License

This project is released under MIT license. See [license file](LICENSE.md) for more info.
