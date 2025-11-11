# Release Build & Signing Guide

## ✅ Release APK Successfully Generated

**APK Location**: `app/build/outputs/apk/release/app-release.apk`  
**APK Size**: 13 MB  
**Build Date**: November 11, 2025

---

## 📋 What Was Done

### 1. Keystore Generation ✅
- **Keystore File**: `app/release.keystore`
- **Alias**: `spgm-release`
- **Algorithm**: RSA 2048-bit
- **Validity**: 10,000 days (until March 29, 2053)
- **Certificate Details**:
  - **Owner**: CN=SPGM, OU=Development, O=Srila Prabhupada Geeta Marathon
  - **SHA-1**: `59:67:0C:6D:DC:2E:7B:78:49:91:89:35:EE:00:25:B4:F4:F3:1E:22`
  - **SHA-256**: `A1:72:D1:DF:B4:03:4C:6B:AB:46:B7:D1:B1:22:94:65:69:C6:52:50:2B:7A:9A:12:4E:5B:27:28:6B:9B:B4:C9`

### 2. Signing Configuration ✅
- Created `keystore.properties` file with signing credentials
- Updated `app/build.gradle.kts` with signing configuration
- Configured release build type to use signing config

### 3. Security ✅
- Added keystore files to `.gitignore` to prevent accidental commits
- Keystore credentials stored in `keystore.properties` (also in `.gitignore`)

### 4. Release APK Build ✅
- Successfully built signed release APK
- APK is ready for distribution

---

## 🔐 Keystore Information

### Keystore Details
- **Location**: `app/release.keystore`
- **Alias**: `spgm-release`
- **Store Password**: `spgm2024release`
- **Key Password**: `spgm2024release`

### ⚠️ IMPORTANT SECURITY NOTES

1. **Backup the Keystore**: 
   - The keystore file (`app/release.keystore`) is **CRITICAL**
   - **LOSE IT = CANNOT UPDATE YOUR APP**
   - Store it in a secure location (encrypted backup, password manager, etc.)

2. **Never Commit to Git**:
   - Keystore files are in `.gitignore`
   - Never commit `release.keystore` or `keystore.properties` to version control

3. **Change Passwords for Production**:
   - The current passwords are for development
   - For production, use strong, unique passwords
   - Store passwords securely (password manager, encrypted vault)

4. **Document Keystore Info**:
   - Keep a secure record of:
     - Keystore location
     - Alias name
     - Passwords
     - SHA-1 and SHA-256 fingerprints (for Firebase/Google Play)

---

## 📱 Installing the Release APK

### On Android Device

1. **Enable Unknown Sources**:
   - Go to Settings → Security → Enable "Install from Unknown Sources"
   - Or Settings → Apps → Special Access → Install Unknown Apps

2. **Transfer APK to Device**:
   ```bash
   # Using ADB
   adb install app/build/outputs/apk/release/app-release.apk
   
   # Or copy to device and install manually
   ```

3. **Install**:
   - Open the APK file on your device
   - Tap "Install"
   - Follow the prompts

### Verify Installation
- App should install and run normally
- All features should work (Firebase, authentication, etc.)

---

## 🔄 Building Future Release APKs

### Command Line
```bash
# Clean and build release APK
./gradlew clean assembleRelease

# APK will be at:
# app/build/outputs/apk/release/app-release.apk
```

### Android Studio
1. **Build** → **Generate Signed Bundle / APK**
2. Select **APK**
3. Choose **release** keystore
4. Enter keystore password and key password
5. Select **release** build variant
6. Click **Finish**

---

## 📦 APK Information

### Current Build
- **Version Code**: 1
- **Version Name**: 1.0
- **Package Name**: `spog.krsna.sp_gm`
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Signed**: ✅ Yes (with release keystore)

### Updating Version for Next Release

Edit `app/build.gradle.kts`:
```kotlin
defaultConfig {
    versionCode = 2  // Increment for each release
    versionName = "1.1"  // Update version name
}
```

Then rebuild:
```bash
./gradlew clean assembleRelease
```

---

## 🔍 Verifying APK Signature

### Check if APK is Signed
```bash
# Using jarsigner
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk

# Using apksigner (Android SDK)
apksigner verify --verbose app/build/outputs/apk/release/app-release.apk
```

### Expected Output
- Should show: `jar verified.`
- Certificate information should match keystore details

---

## 🚀 Publishing to Google Play Store

### Prerequisites
1. **Google Play Console Account**: Create at [play.google.com/console](https://play.google.com/console)
2. **App Listing**: Prepare app description, screenshots, etc.
3. **Privacy Policy**: Required for apps with user data

### Steps
1. **Create App**:
   - Go to Google Play Console
   - Create new app
   - Fill in app details

2. **Upload APK/AAB**:
   - Go to **Release** → **Production**
   - Upload `app-release.apk` or generate AAB (recommended)
   - Fill in release notes

3. **Complete Store Listing**:
   - App name, description, screenshots
   - Privacy policy URL
   - Content rating questionnaire

4. **Submit for Review**:
   - Complete all required sections
   - Submit for review
   - Wait for approval (1-7 days typically)

### Generate AAB (Android App Bundle) - Recommended
```bash
# Build AAB instead of APK
./gradlew clean bundleRelease

# AAB will be at:
# app/build/outputs/bundle/release/app-release.aab
```

**Note**: AAB is smaller and optimized by Google Play, but APK works fine too.

---

## 🔧 Troubleshooting

### Issue: "Keystore file not found"
**Solution**:
- Verify `keystore.properties` has correct path: `storeFile=release.keystore`
- Ensure `app/release.keystore` exists
- Check file permissions

### Issue: "Wrong password"
**Solution**:
- Verify passwords in `keystore.properties` match keystore
- Check for typos or extra spaces

### Issue: "APK not installing"
**Solutions**:
1. Enable "Install from Unknown Sources"
2. Check if device supports minSdk (24)
3. Verify APK is not corrupted: `adb install -r app-release.apk`
4. Check device storage space

### Issue: "App crashes after installation"
**Solutions**:
1. Check Logcat for errors: `adb logcat`
2. Verify Firebase configuration (`google-services.json`)
3. Check if all permissions are granted
4. Test on different device/emulator

---

## 📝 Files Created/Modified

### New Files
- ✅ `app/release.keystore` - Signing keystore (DO NOT COMMIT)
- ✅ `keystore.properties` - Signing configuration (DO NOT COMMIT)

### Modified Files
- ✅ `app/build.gradle.kts` - Added signing configuration
- ✅ `.gitignore` - Added keystore files to ignore list

### Generated Files
- ✅ `app/build/outputs/apk/release/app-release.apk` - Signed release APK

---

## 🔐 Firebase Configuration for Release

### Important: Add Release SHA-1/SHA-256 to Firebase

1. **Get Release SHA Fingerprints**:
   ```bash
   keytool -list -v -keystore app/release.keystore -alias spgm-release -storepass spgm2024release -keypass spgm2024release
   ```

2. **Add to Firebase**:
   - Go to Firebase Console → Project Settings → Your apps
   - Click on Android app
   - Add SHA-1 and SHA-256 fingerprints
   - This is required for:
     - Google Sign-In to work
     - Phone authentication to work
     - App verification

3. **Update OAuth Client**:
   - Go to Google Cloud Console → APIs & Services → Credentials
   - Edit Android OAuth client
   - Add release SHA-1 fingerprint

---

## ✅ Checklist for Production Release

- [ ] Keystore backed up securely
- [ ] Passwords stored securely (password manager)
- [ ] Release SHA-1/SHA-256 added to Firebase
- [ ] Release SHA-1 added to Google Cloud OAuth client
- [ ] Version code and version name updated
- [ ] App tested on multiple devices
- [ ] Firebase configuration verified
- [ ] All features tested (auth, Firestore, etc.)
- [ ] Privacy policy prepared (if required)
- [ ] App icon and screenshots ready
- [ ] Release notes prepared

---

## 📚 Additional Resources

- [Android App Signing](https://developer.android.com/studio/publish/app-signing)
- [Google Play Console](https://play.google.com/console)
- [Firebase Setup Guide](./firebase_setup.md)
- [APK Analyzer](https://developer.android.com/studio/build/apk-analyzer)

---

## 🎉 Summary

✅ **Release APK successfully generated and signed!**

**Location**: `app/build/outputs/apk/release/app-release.apk`  
**Size**: 13 MB  
**Status**: Ready for distribution

**Next Steps**:
1. Test the APK on a device
2. Add release SHA fingerprints to Firebase
3. Prepare for Google Play Store submission (if publishing)

**Remember**: Keep your keystore safe! You'll need it for all future app updates.

---

**Generated**: November 11, 2025  
**Keystore Alias**: `spgm-release`  
**Valid Until**: March 29, 2053

