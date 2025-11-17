# Firebase Setup Guide for SPGM (Srila Prabhupada's Gita Marathon)

This guide provides step-by-step instructions to set up all Firebase features used in the app.

## 📋 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Create Firebase Project](#1-create-firebase-project)
3. [Add Android App to Firebase](#2-add-android-app-to-firebase)
4. [Download google-services.json](#3-download-google-servicesjson)
5. [Enable Firebase Authentication](#4-enable-firebase-authentication)
   - [Email/Password Authentication](#41-emailpassword-authentication)
   - [Google Sign-In](#42-google-sign-in)
   - [Phone Authentication](#43-phone-authentication)
6. [Set Up Cloud Firestore](#5-set-up-cloud-firestore)
7. [Configure Firestore Security Rules](#6-configure-firestore-security-rules)
8. [Set Up Google Sign-In (OAuth)](#7-set-up-google-sign-in-oauth)
9. [Configure SHA-1/SHA-256 Certificates](#8-configure-sha-1sha-256-certificates)
10. [Verify Setup](#9-verify-setup)
11. [Troubleshooting](#10-troubleshooting)

---

## Prerequisites

- Google account
- Android Studio installed
- Android device or emulator for testing
- Basic understanding of Firebase Console

---

## 1. Create Firebase Project

### Step 1.1: Go to Firebase Console
1. Open your browser and navigate to [Firebase Console](https://console.firebase.google.com/)
2. Sign in with your Google account

### Step 1.2: Create New Project
1. Click **"Add project"** or **"Create a project"**
2. Enter project name: `SPGM` or `Srila Prabhupada Gita Marathon`
3. Click **"Continue"**

### Step 1.3: Enable Google Analytics (Optional but Recommended)
1. Choose whether to enable Google Analytics
   - **Recommended**: Enable for better insights
2. Select or create a Google Analytics account
3. Click **"Create project"**

### Step 1.4: Wait for Project Creation
- Firebase will create your project (takes 30-60 seconds)
- Click **"Continue"** when ready

---

## 2. Add Android App to Firebase

### Step 2.1: Add Android App
1. In Firebase Console, click the **Android icon** (or **"Add app"** → **Android**)
2. You'll see the **"Register app"** screen

### Step 2.2: Enter App Details
1. **Android package name**: `spog.krsna.sp_gm`
   - ⚠️ **IMPORTANT**: This must match exactly with your `applicationId` in `app/build.gradle.kts`
2. **App nickname** (optional): `SPGM Android`
3. **Debug signing certificate SHA-1** (optional for now, we'll add this later)
   - Leave blank for now
4. Click **"Register app"**

### Step 2.3: Download google-services.json
1. Click **"Download google-services.json"**
2. **IMPORTANT**: Save this file - we'll configure it in the next step

---

## 3. Download google-services.json

### Step 3.1: Place google-services.json
1. Copy the downloaded `google-services.json` file
2. Place it in: `app/google-services.json`
   - Path: `/Users/ayushgupta/AndroidStudioProjects/SPGM/app/google-services.json`
3. **Replace** the existing placeholder file

### Step 3.2: Verify File Structure
Your `google-services.json` should look like this (with real values):
```json
{
  "project_info": {
    "project_number": "123456789012",
    "project_id": "your-project-id",
    "storage_bucket": "your-project-id.appspot.com"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:123456789012:android:abcdef123456",
        "android_client_info": {
          "package_name": "spog.krsna.sp_gm"
        }
      },
      "oauth_client": [
        {
          "client_id": "123456789-abcdefghijklmnop.apps.googleusercontent.com",
          "client_type": 3
        }
      ],
      "api_key": [
        {
          "current_key": "AIzaSyAbCdEfGhIjKlMnOpQrStUvWxYz"
        }
      ],
      "services": {
        "appinvite_service": {
          "other_platform_oauth_client": [
            {
              "client_id": "123456789-abcdefghijklmnop.apps.googleusercontent.com",
              "client_type": 3
            }
          ]
        }
      }
    }
  ],
  "configuration_version": "1"
}
```

### Step 3.3: Verify Gradle Configuration
Ensure your `app/build.gradle.kts` has the Google Services plugin:
```kotlin
plugins {
    // ... other plugins
    alias(libs.plugins.google.services)
}
```

And your root `build.gradle.kts` has:
```kotlin
plugins {
    // ... other plugins
    alias(libs.plugins.google.services) apply false
}
```

---

## 4. Enable Firebase Authentication

Navigate to **Authentication** in Firebase Console (left sidebar).

### 4.1. Email/Password Authentication

#### Step 4.1.1: Enable Email/Password
1. Click **"Get started"** (if first time)
2. Go to **"Sign-in method"** tab
3. Click on **"Email/Password"**
4. Toggle **"Enable"** to ON
5. **Enable** both:
   - ✅ Email/Password
   - ✅ Email link (optional, not used in app but can enable)
6. Click **"Save"**

#### Step 4.1.2: Configure Email Templates (Optional)
- Firebase will use default email templates
- You can customize them in **"Templates"** tab if needed

---

### 4.2. Google Sign-In

#### Step 4.2.1: Enable Google Sign-In
1. In **"Sign-in method"** tab, click on **"Google"**
2. Toggle **"Enable"** to ON
3. **Project support email**: Select your email
4. Click **"Save"**

#### Step 4.2.2: Note OAuth Client ID
1. After enabling, you'll see **"Web client ID"**
2. **Copy this value** - you'll need it for Google Sign-In setup
3. Format: `123456789-abcdefghijklmnop.apps.googleusercontent.com`

---

### 4.3. Phone Authentication

#### Step 4.3.1: Enable Phone Authentication
1. In **"Sign-in method"** tab, click on **"Phone"**
2. Toggle **"Enable"** to ON
3. **Phone number verification**: 
   - For production: Requires app verification (App Check)
   - For testing: Can use test phone numbers
4. Click **"Save"**

#### Step 4.3.2: Add Test Phone Numbers (For Development)
1. In **"Phone"** settings, scroll to **"Phone numbers for testing"**
2. Click **"Add phone number"**
3. Add test numbers in format: `+1234567890`
4. Add verification code: `123456` (or any 6-digit code)
5. Click **"Add"**

**Note**: Test phone numbers only work in development. For production, you need App Check setup.

#### Step 4.3.3: Configure reCAPTCHA (For Production)
1. Firebase uses reCAPTCHA for phone verification
2. Ensure your app's SHA-1/SHA-256 is configured (see Step 8)
3. For testing, test phone numbers bypass reCAPTCHA

---

## 5. Set Up Cloud Firestore

### Step 5.1: Create Firestore Database
1. In Firebase Console, go to **"Firestore Database"** (left sidebar)
2. Click **"Create database"**

### Step 5.2: Choose Security Rules Mode
1. Select **"Start in test mode"** (for development)
   - ⚠️ **IMPORTANT**: We'll configure proper security rules in Step 6
2. Click **"Next"**

### Step 5.3: Choose Location
1. Select a **Cloud Firestore location** closest to your users
   - Example: `us-central`, `asia-south1`, `europe-west`
2. Click **"Enable"**

### Step 5.4: Wait for Database Creation
- Firestore database creation takes 1-2 minutes
- Wait for the green checkmark

### Step 5.5: Verify Database Structure
Your app uses this Firestore structure:
```
users/
  {userId}/
    gita_counts/
      counts/
        - hindi: Long
        - english: Long
        - hindiRemoteTimestamp: Timestamp
        - englishRemoteTimestamp: Timestamp
```

**Note**: Documents will be created automatically when users first use the app.

---

## 6. Configure Firestore Security Rules

### Step 6.1: Navigate to Security Rules
1. In **Firestore Database**, go to **"Rules"** tab
2. You'll see the default test mode rules

### Step 6.2: Set Up Production Security Rules
Replace the default rules with these:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Helper function to check if user is authenticated
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Helper function to check if user owns the document
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }
    
    // Users collection - each user can only access their own data
    match /users/{userId} {
      // Allow read/write only if user is authenticated and owns the document
      allow read, write: if isOwner(userId);
      
      // Gita counts subcollection
      match /gita_counts/{document=**} {
        // Allow read/write only if user owns the parent user document
        allow read, write: if isOwner(userId);
      }
    }
    
    // Deny all other access
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

### Step 6.3: Publish Rules
1. Click **"Publish"** to save the rules
2. Rules take effect immediately

### Step 6.4: Test Rules (Optional)
1. Go to **"Rules Playground"** tab
2. Test your rules with different scenarios:
   - Authenticated user accessing their own data ✅
   - Authenticated user accessing another user's data ❌
   - Unauthenticated user accessing any data ❌

---

## 7. Set Up Google Sign-In (OAuth)

### Step 7.1: Go to Google Cloud Console
1. In Firebase Console, click on **⚙️ Project settings**
2. Scroll to **"Your apps"** section
3. Click on your Android app
4. Find **"SHA certificate fingerprints"** section
5. Click **"Add fingerprint"** (we'll add SHA-1/SHA-256 in Step 8)

### Step 7.2: Configure OAuth Consent Screen
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Select your Firebase project
3. Navigate to **"APIs & Services"** → **"OAuth consent screen"**

### Step 7.3: Configure OAuth Consent Screen
1. **User Type**: 
   - For testing: Select **"External"**
   - For production: Can use **"Internal"** if you have Google Workspace
2. Click **"Create"**

3. **App information**:
   - **App name**: `Srila Prabhupada's Gita Marathon`
   - **User support email**: Your email
   - **App logo**: (Optional) Upload app icon
   - **App domain**: Leave blank or add your domain
   - **Developer contact**: Your email
4. Click **"Save and Continue"**

5. **Scopes**:
   - Click **"Add or Remove Scopes"**
   - Add:
     - `.../auth/userinfo.email`
     - `.../auth/userinfo.profile`
   - Click **"Update"** → **"Save and Continue"**

6. **Test users** (if External):
   - Add test user emails (your email for testing)
   - Click **"Save and Continue"**

7. **Summary**: Review and click **"Back to Dashboard"**

### Step 7.4: Create OAuth 2.0 Client ID
1. Go to **"APIs & Services"** → **"Credentials"**
2. Click **"+ CREATE CREDENTIALS"** → **"OAuth client ID"**
3. **Application type**: Select **"Android"**
4. **Name**: `SPGM Android Client`
5. **Package name**: `spog.krsna.sp_gm`
6. **SHA-1 certificate fingerprint**: (We'll add this in Step 8)
   - For now, leave blank or add placeholder
7. Click **"Create"**
8. **Copy the Client ID** - this is your OAuth client ID

### Step 7.5: Add OAuth Client ID to App
1. In your Android project, create/update `app/src/main/res/values/strings.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">SPGM</string>
    <string name="default_web_client_id">YOUR_WEB_CLIENT_ID_HERE</string>
</resources>
```

2. Replace `YOUR_WEB_CLIENT_ID_HERE` with the **Web client ID** from Firebase Console:
   - Go to Firebase Console → Project Settings → Your apps → Android app
   - Find **"Web client ID"** in OAuth section
   - Copy and paste it

**Note**: The Web client ID is different from Android OAuth client ID. Use the Web client ID from Firebase.

---

## 8. Configure SHA-1/SHA-256 Certificates

### Step 8.1: Get Debug Keystore SHA-1
1. Open terminal/command prompt
2. Navigate to your project directory
3. Run this command:

**For macOS/Linux:**
```bash
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

**For Windows:**
```bash
keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android
```

4. Look for **"SHA1"** and **"SHA256"** values
5. Copy both values

### Step 8.2: Get Release Keystore SHA-1 (For Production)
If you have a release keystore:
```bash
keytool -list -v -keystore /path/to/your/release.keystore -alias your_alias
```

### Step 8.3: Add SHA Certificates to Firebase
1. Go to Firebase Console → **⚙️ Project settings**
2. Scroll to **"Your apps"** section
3. Click on your Android app
4. In **"SHA certificate fingerprints"** section:
   - Click **"Add fingerprint"**
   - Paste **SHA-1** value
   - Click **"Add"**
   - Repeat for **SHA-256**
   - Repeat for release keystore (if applicable)

### Step 8.4: Update OAuth Client ID (If Created Earlier)
1. Go to Google Cloud Console → **"APIs & Services"** → **"Credentials"**
2. Find your Android OAuth client ID
3. Click **"Edit"**
4. Add **SHA-1** certificate fingerprint
5. Click **"Save"**

---

## 9. Verify Setup

### Step 9.1: Verify google-services.json
1. Open `app/google-services.json`
2. Verify:
   - ✅ `package_name` matches: `spog.krsna.sp_gm`
   - ✅ `project_id` is set (not "YOUR_PROJECT_ID")
   - ✅ `api_key` is set (not "YOUR_API_KEY")
   - ✅ `mobilesdk_app_id` is set

### Step 9.2: Verify Authentication Methods
1. Go to Firebase Console → **Authentication** → **Sign-in method**
2. Verify all three are enabled:
   - ✅ Email/Password: **Enabled**
   - ✅ Google: **Enabled**
   - ✅ Phone: **Enabled**

### Step 9.3: Verify Firestore Database
1. Go to Firebase Console → **Firestore Database**
2. Verify:
   - ✅ Database is created
   - ✅ Location is set
   - ✅ Security rules are published

### Step 9.4: Build and Run App
1. Open Android Studio
2. Sync Gradle files: **File** → **Sync Project with Gradle Files**
3. Build project: **Build** → **Make Project**
4. Run app on device/emulator: **Run** → **Run 'app'**

### Step 9.5: Test Authentication
1. **Email/Password**:
   - Try signing up with email/password
   - Check Firebase Console → Authentication → Users (should see new user)

2. **Google Sign-In**:
   - Try signing in with Google
   - Should redirect to Google sign-in page

3. **Phone Authentication**:
   - Try signing in with phone number
   - Use test phone number if configured

### Step 9.6: Test Firestore
1. After signing in, increment a counter
2. Go to Firebase Console → **Firestore Database** → **Data**
3. Verify structure:
   ```
   users/
     {userId}/
       gita_counts/
         counts/
           hindi: 1
           english: 0
           hindiRemoteTimestamp: [timestamp]
           englishRemoteTimestamp: [timestamp]
   ```

---

## 10. Troubleshooting

### Issue: "google-services.json not found"
**Solution**:
- Ensure `google-services.json` is in `app/` directory
- File name must be exactly `google-services.json` (case-sensitive)
- Sync Gradle: **File** → **Sync Project with Gradle Files**

### Issue: "Google Sign-In not working"
**Solutions**:
1. Verify SHA-1/SHA-256 is added to Firebase
2. Verify `default_web_client_id` in `strings.xml` matches Firebase Web client ID
3. Check OAuth consent screen is configured
4. Ensure test users are added (if app is in testing mode)

### Issue: "Phone authentication not working"
**Solutions**:
1. For testing: Use test phone numbers configured in Firebase
2. Verify SHA-1/SHA-256 is added (required for reCAPTCHA)
3. Check app is using correct package name
4. For production: Set up App Check

### Issue: "Firestore permission denied"
**Solutions**:
1. Check security rules are published
2. Verify user is authenticated before accessing Firestore
3. Check rules allow user to access their own data
4. Verify `request.auth.uid == userId` in rules

### Issue: "Package name mismatch"
**Solution**:
- Ensure package name in Firebase matches `applicationId` in `app/build.gradle.kts`
- Current package name: `spog.krsna.sp_gm`

### Issue: "Build fails with Google Services plugin error"
**Solutions**:
1. Ensure Google Services plugin is in root `build.gradle.kts`:
   ```kotlin
   plugins {
       alias(libs.plugins.google.services) apply false
   }
   ```
2. Ensure plugin is applied in `app/build.gradle.kts`:
   ```kotlin
   plugins {
       alias(libs.plugins.google.services)
   }
   ```
3. Sync Gradle files

### Issue: "Authentication works but Firestore doesn't"
**Solutions**:
1. Check Firestore security rules
2. Verify user is authenticated: `request.auth != null`
3. Check Firestore is enabled in Firebase Console
4. Verify database location is set

---

## 📝 Quick Checklist

Use this checklist to ensure everything is set up:

- [ ] Firebase project created
- [ ] Android app added to Firebase
- [ ] `google-services.json` downloaded and placed in `app/` directory
- [ ] Email/Password authentication enabled
- [ ] Google Sign-In enabled
- [ ] Phone authentication enabled
- [ ] Firestore database created
- [ ] Firestore security rules configured and published
- [ ] OAuth consent screen configured
- [ ] SHA-1/SHA-256 certificates added to Firebase
- [ ] `default_web_client_id` added to `strings.xml`
- [ ] App builds successfully
- [ ] Authentication methods work
- [ ] Firestore read/write works

---

## 🔒 Security Best Practices

1. **Never commit `google-services.json` with real credentials to public repos**
   - Use `.gitignore` to exclude it
   - Use different Firebase projects for development/production

2. **Use proper Firestore security rules**
   - Never use test mode in production
   - Always verify `request.auth.uid` matches document owner

3. **Rotate API keys if compromised**
   - Go to Firebase Console → Project Settings → Your apps
   - Regenerate API keys if needed

4. **Use App Check for production**
   - Protects against abuse
   - Required for phone authentication in production

5. **Monitor usage in Firebase Console**
   - Check Authentication → Users
   - Check Firestore → Usage
   - Set up billing alerts

---

## 📚 Additional Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firebase Authentication Guide](https://firebase.google.com/docs/auth)
- [Cloud Firestore Documentation](https://firebase.google.com/docs/firestore)
- [Google Sign-In for Android](https://developers.google.com/identity/sign-in/android)
- [Firebase Security Rules](https://firebase.google.com/docs/firestore/security/get-started)

---

## 🆘 Need Help?

If you encounter issues not covered in this guide:
1. Check Firebase Console for error messages
2. Check Android Studio Logcat for app errors
3. Review Firebase documentation
4. Check Firebase status: [status.firebase.google.com](https://status.firebase.google.com)

---

**Last Updated**: Based on Firebase SDK version 33.7.0
**App Package**: `spog.krsna.sp_gm`
**Firebase Features Used**: Authentication (Email/Password, Google, Phone), Cloud Firestore

