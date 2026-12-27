# වතුර බොන්න (Water Reminder) - Android Kotlin App

Compose UI + flowing water animation + daily counter (SharedPreferences වලින් save වෙනවා).

## 1. Android Studio එකෙන් open කරන්න
1. Android Studio (Ladybug හෝ අලුත්) open කරලා **Open** -> මේ folder එක තෝරන්න.
2. Gradle sync ඉවර වෙනකන් ඉන්න (Internet ඕනි - dependencies download වෙනවා).
3. Phone එක USB debug වලින් connect කරලා **Run ▶** ඔබන්න.

## 2. Release APK එක හදන්න

### 0. GitHub Actions එකෙන් (APK එක cloud එකේ build වෙනවා)
1. මේ changes ඔක්කොම `main` branch එකට push කරන්න (GitHub repo එකකට).
2. GitHub -> **Actions** tab -> **Build Release APK** workflow එක automatic run වෙනවා (හෝ "Run workflow" ඔබන්න).
3. Build ඉවර වුණාම **Releases** page එකේ `app-release.apk` එක download කරන්න.

> ඔයාගේම key එකකින් sign කරන්න නම් repo **Settings > Secrets** වල `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD` දාන්න. නැත්නම් workflow එක temporary key එකකින් sign කරනවා (install වෙනවා, ඒත් update දෙන්න ඒ key එකම ඕනි).

### A. Android Studio එකෙන් (ලේසිම)
1. **Build > Generate Signed App Bundle / APK...**
2. **APK** තෝරන්න -> **Next**
3. **Create new...** ඔබලා keystore එකක් හදන්න (path, password, alias මතක තියාගන්න)
4. **release** build variant එක තෝරලා **Create**
5. APK එක ලැබෙන තැන: `app/release/app-release.apk`

### B. Terminal එකෙන් (command line)
```bash
# 1. keystore එකක් හදන්න (එක පාරක් පමණයි)
keytool -genkey -v -keystore water-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias water

# 2. project root එකේ key.properties ෆයිල් එකක් හදන්න
# storeFile=water-release.jks
# storePassword=YOUR_PASSWORD
# keyAlias=water
# keyPassword=YOUR_PASSWORD

# 3. Build
./gradlew assembleRelease
```
APK එක: `app/build/outputs/apk/release/app-release.apk`

> Note: `gradle/wrapper/gradle-wrapper.jar` binary ෆයිල් එක මෙතනින් හදන්න බැහැ. Android Studio එකෙන් project එක open කළාම ඒක auto generate වෙනවා. නැත්නම් `gradle wrapper` command එක run කරන්න.

## විශේෂාංග
- ජල තරංග animation එකක් සහිත circular progress ring
- මතුපිටට එන bubbles background animation
- කෝප්ප 8ක daily goal + බිව්ව කෝප්ප count එක දවස අනුව save වෙනවා
- Goal එක සම්පූර්ණ වුණාම celebration banner එකක්
- Undo / Reset buttons
