# SPI IT Club v4.0 — Production Web App Deployment Guide

Lead Developer & Architect: **Salman Sadik Siam** (Vice President, 2026–27, Dept. of CST, Shariatpur Polytechnic Institute)

---

## 1. Firebase Hosting Deployment

1. **Install Firebase CLI** (if not already installed):
   ```bash
   npm install -g firebase-tools
   ```
2. **Login to Firebase**:
   ```bash
   firebase login
   ```
3. **Configure Authorized Domains**:
   - Open the [Firebase Console](https://console.firebase.google.com/).
   - Navigate to **Authentication** -> **Settings** -> **Authorized domains**.
   - Click **Add domain** and enter your production domain (e.g., `spi-it-club.web.app` or your custom domain).
4. **Deploy Hosting & Firestore Rules**:
   ```bash
   firebase deploy --only hosting,firestore
   ```

---

## 2. Netlify Deployment

1. Drag and drop the `public/` folder into your Netlify dashboard, or connect via GitHub.
2. Netlify will automatically detect the SPA `_redirects` file (`/*  /index.html  200`) so all deep links and routes (e.g., `/#/chat`, `/?verify=...`) route correctly without 404 errors.

---

## 3. Vercel Deployment

1. Install Vercel CLI: `npm i -g vercel`
2. Run `vercel` in the project root directory. Vercel will automatically read `vercel.json` for SPA rewrites.

---

## 4. Web Push Notification VAPID Key Setup

1. In Firebase Console, go to **Project Settings** -> **Cloud Messaging** -> **Web push certificates**.
2. Generate or copy your **VAPID Key**.
3. Open `public/config.js` and set:
   ```javascript
   const FCM_VAPID_KEY = "YOUR_GENERATED_VAPID_KEY";
   ```
