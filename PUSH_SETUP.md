# SPI IT Club v4.0 — Push Notification & FCM Setup Guide

Follow these 3 simple steps to enable true cross-phone background push notifications for SPI IT Club:

### Step 1: Get your Web Push VAPID Key from Firebase Console
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Open your SPI IT Club project.
3. Click the gear icon next to **Project Overview** → **Project settings**.
4. Navigate to the **Cloud Messaging** tab.
5. Scroll down to **Web configuration** and find **Web Push certificates**.
6. If no key pair exists, click **Generate key pair**. Copy the generated **Key pair** (VAPID Key).

### Step 2: Configure VAPID Key in Frontend Config
1. Open your app's configuration (`config.js` or `public/assets/aistudio/config.js`).
2. Set the VAPID key constant:
   ```javascript
   const FCM_VAPID_KEY = "PASTE_YOUR_VAPID_KEY_HERE";
   ```
3. When users click **"Enable Push Notifications"** inside the Notification Center drawer, the app will request browser permission, generate their FCM token, and securely store it under `members/{uid}/fcmTokens/` in Firestore.

### Step 3: Deploy Cloud Functions
1. Initialize Firebase Functions in your terminal if not already done:
   ```bash
   firebase init functions
   ```
2. Replace `functions/index.js` with the provided Cloud Functions v2 script.
3. Deploy functions to Firebase:
   ```bash
   firebase deploy --only functions
   ```

Now, whenever any member publishes a notice or sends a chat message, Firebase Cloud Functions will instantly deliver background push notifications to all other members' phones!
