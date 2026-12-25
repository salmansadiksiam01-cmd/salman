// Firebase Cloud Messaging Background Service Worker
importScripts('https://www.gstatic.com/firebasejs/10.12.2/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/10.12.2/firebase-messaging-compat.js');

try {
  firebase.initializeApp({
    apiKey: "AIzaSyDummyKeyForMessagingSW",
    projectId: "spi-it-club-v4",
    messagingSenderId: "1044246626215",
    appId: "1:1044246626215:web:dummy"
  });
  const messaging = firebase.messaging();
  messaging.onBackgroundMessage((payload) => {
    const notificationTitle = payload.notification?.title || 'SPI IT Club v4.0';
    const notificationOptions = {
      body: payload.notification?.body || 'New message received',
      icon: './assets/icon-192.png',
      badge: './assets/icon-192.png',
      data: payload.data || {}
    };
    self.registration.showNotification(notificationTitle, notificationOptions);
  });
} catch (e) {}

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  event.waitUntil(
    clients.matchAll({ type: 'window', includeUncontrolled: true }).then((windowClients) => {
      for (let client of windowClients) {
        if (client.url.includes('index.html') && 'focus' in client) {
          return client.focus();
        }
      }
      if (clients.openWindow) {
        return clients.openWindow('./index.html');
      }
    })
  );
});
