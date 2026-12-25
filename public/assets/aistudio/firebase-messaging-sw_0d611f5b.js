/**
 * SPI IT Club — Firebase Cloud Messaging Background Worker (v3.0)
 * Enable after pasting your Firebase config values below & adding your VAPID key in config.js.
 */
importScripts("https://www.gstatic.com/firebasejs/10.12.2/firebase-app-compat.js");
importScripts("https://www.gstatic.com/firebasejs/10.12.2/firebase-messaging-compat.js");

const FIREBASE_CONFIG = {
  apiKey: "",
  authDomain: "",
  projectId: "",
  storageBucket: "",
  messagingSenderId: "",
  appId: ""
};

if (FIREBASE_CONFIG.apiKey && FIREBASE_CONFIG.projectId) {
  firebase.initializeApp(FIREBASE_CONFIG);
  const messaging = firebase.messaging();

  messaging.onBackgroundMessage((payload) => {
    const title = (payload.notification && payload.notification.title) || "SPI IT Club";
    const body = (payload.notification && payload.notification.body) || "New update available";
    self.registration.showNotification(title, {
      body,
      icon: "./assets/icon-192.png",
      badge: "./assets/favicon.png",
      data: { url: (payload.data && payload.data.url) || "./index.html" }
    });
  });
}
