OxfordLearning — Android Vocabulary App

Overview

OxfordLearning is an Android app for learning IT-focused English vocabulary. It was originally built as a course project for the Technical English course at Kashmar Higher Education Institute (Fall 2017). The in‑app word list is based on the “Oxford English for Information Technology” textbook and was compiled collaboratively by all classmates under instructor guidance.

Features

- Browse and study an IT vocabulary collection
- Simple, offline‑first experience
- Built with Android Support libraries (API level 27 era)

Screenshots

Screenshots are located in docs/screenshots/.

![Home](docs/screenshots/home.png)
![Words](docs/screenshots/word.png)
![History](docs/screenshots/history.png)
![About](docs/screenshots/aboutus.png)

Download

- Latest APK (from source tree): app/release/OEIT.apk
- GitHub Release (recommended): see the Releases page for tagged builds.

Versioning

- Current app version: v1.1.0 (from app/build.gradle versionName '1.1')
- See CHANGELOG.md for history.

Build from Source

Prerequisites

- Android Studio (3.x or newer is fine)
- JDK 8

Open in Android Studio

1. File → Open… → select this folder (OxfordLearning)
2. Let Gradle sync complete
3. Run on a device/emulator

Command line builds

Windows (CMD/PowerShell):

gradlew.bat assembleRelease

macOS / Linux:

./gradlew assembleRelease

The release APK will be at app/release/OEIT.apk.

Android Config

- Package: attirant.oxfordlearning
- minSdkVersion: 15 (Android 4.0.3, ICS)
- targetSdkVersion: 27

Credits

- Vocabulary source: Oxford English for Information Technology (course material)
- Data: collaboratively compiled by class members, supervised by the instructor

License

Specify a license for this repository (e.g., MIT, Apache‑2.0). If unsure, add a LICENSE file or state “All rights reserved.”

Repository & Release Setup

Initialize Git (from the project root):

git init
git add .
git commit -m "Initial import: OxfordLearning (course project, Fall 2017)"

Create a tag for the current release (matching versionName 1.1):

git tag -a v1.1.0 -m "OxfordLearning v1.1.0"

Push to GitHub (replace YOUR_USER and repo name):

git remote add origin https://github.com/YOUR_USER/OxfordLearning.git
git push -u origin main
git push origin v1.1.0

Then draft a GitHub Release for v1.1.0 and attach app/release/OEIT.apk.


