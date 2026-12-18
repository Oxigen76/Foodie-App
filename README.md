![Foodie App – Restaurant and street food reviews on Android](docs/images/banner.svg)

Explore eight fictional places to eat, rate a dish and join a food discussion. **Foodie App** began as a 2021–22 group project for the Mobile App Design and Development module at the University of Roehampton.

This offline edition uses the original Android project and coursework reports as references. The [Java app](app/src/main/java/uk/demo/foodie/MainActivity.java) runs without accounts or a network connection. The [reconstruction notes](docs/reconstruction.md) explain which parts were rebuilt and why.

## How it works

1. Open **Restaurants** or **Street food**. Select **★ 4.5+** to filter the list.
2. Choose **Juniper Table**, tap **Add a review**, give it five stars and pick a sample comment.
3. Open **Forum** to start a topic or reply to an existing conversation.
4. Select **Reset** and confirm to restore the sample data.

A five-star review changes Juniper Table’s average from **4.5 to 4.7**. Editing the same review to three stars reduces it to **4.0**. The place then drops out of the filtered list. Editing replaces the previous rating, so each guest gets one vote per venue.

## App screens

<table width="100%">
  <thead>
    <tr>
      <th width="25%" align="center">Res&shy;tau&shy;rants</th>
      <th width="25%" align="center">Street food</th>
      <th width="25%" align="center">Guest review</th>
      <th width="25%" align="center">Forum</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="docs/images/restaurants.png"><img src="docs/images/restaurants.png" width="100%" alt="Restaurant list and rating filter"></a></td>
      <td align="center"><a href="docs/images/street.png"><img src="docs/images/street.png" width="100%" alt="Market stalls in the street food list"></a></td>
      <td align="center"><a href="docs/images/review.png"><img src="docs/images/review.png" width="100%" alt="Juniper Table after adding a five-star review"></a></td>
      <td align="center"><a href="docs/images/forum.png"><img src="docs/images/forum.png" width="100%" alt="Sample questions and replies"></a></td>
    </tr>
  </tbody>
</table>

*Captured on an Android 12 emulator running the offline edition. Select an image for the full-size screen.*

## Run the demo

Open the project root in Android Studio. Select **JDK 17** for Gradle, install Android SDK Platform 33 and choose an emulator with API 26 or later. Run the **app** configuration.

For a command-line build on macOS or Linux, set `ANDROID_HOME` to the Android SDK directory and start an emulator. From the project root, run the following commands.

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n uk.demo.foodie/.MainActivity
```

The first build may download Gradle and build dependencies. The app itself works offline.

## Verification

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
python3 tools/check_offline.py
```

All six [unit tests](app/src/test/java/uk/demo/foodie/FoodieSessionTest.java) passed locally. Android Lint reported no issues. The [offline check](tools/check_offline.py) verified that the debug APK requests **zero Android permissions**. It requires Python 3.8+ and Android SDK Build Tools. Set `AAPT2` to a compatible executable if needed.

The emulator checks covered filtering, rating edits, forum posts, replies and reset. Physical devices and other Android versions remain untested.

## Privacy and limitations

Venues, guests and messages are fictional. The [session model](app/src/main/java/uk/demo/foodie/FoodieSession.java) holds changes in memory. Use **Reset** to clear them immediately. The app offers preset comments and questions, with no free-text entry, sign-in, tracking, external bookings or uploads.

## Credits

The original *For Foodies By Foodies* app was a team assignment at the University of Roehampton. This offline edition pairs a rebuilt Java interface with a [new app icon](docs/images/foodie.svg) and two food images created for the demo. The screenshots show the rebuilt version.
