TBC
===

Link to playstore
https://play.google.com/store/apps/details?id=com.vanillax.televisionbingecalculator.app&hl=en

## Build the original Android app

Use JDK 17 and Android SDK platform 36. Run the offline regression suite with a local mock server after Gradle resolves dependencies.

```sh
./gradlew testDebugUnitTest
```

Set `TMDB_API_KEY` to a TMDB v3 API key in the environment or in `~/.gradle/gradle.properties`.
Keep credentials outside this repository. A packaged client key can be extracted from an APK.

```sh
./gradlew assembleDebug
./gradlew bundleRelease
```

The app sums regular episodes with known runtimes. Incomplete totals exclude missing episodes.
Tap an incomplete total to retry. US subscription data comes from JustWatch through TMDB.
Provider and cast failures leave the calculator available.

Before publishing, check the highest uploaded version code and the signing certificates for the existing Play listing.
The release bundle is unsigned. Keep the original package ID and sign with the registered upload key when using Play App Signing.

The MIT License (MIT)

Copyright (c) 2014 Mitch Ross

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
