const CACHE_NAME = 'spi-it-club-web-v1';
const ASSETS = ['./', './index.html', './styles.css', './manifest.json', './assets/logo.png', './assets/icon-192.png', './assets/icon-512.png'];

self.addEventListener('install', (e) => {
  e.waitUntil(
    caches.open(CACHE_NAME).then((c) => c.addAll(ASSETS)).catch(() => {})
  );
  self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys().then((keys) => {
      return Promise.all(
        keys.map((key) => {
          if (key !== CACHE_NAME) return caches.delete(key);
        })
      );
    }).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  const url = new URL(e.request.url);
  // Network-first for html / api / firestore requests
  if (e.request.mode === 'navigate' || url.pathname.endsWith('.html') || url.hostname.includes('firebase') || url.hostname.includes('googleapis')) {
    e.respondWith(
      fetch(e.request)
        .then((res) => {
          return res;
        })
        .catch(() => caches.match(e.request).then((cached) => cached || caches.match('./index.html')))
    );
  } else {
    // Cache-first for static assets
    e.respondWith(
      caches.match(e.request).then((cached) => {
        return cached || fetch(e.request).then((res) => {
          return res;
        }).catch(() => caches.match('./index.html'));
      })
    );
  }
});
