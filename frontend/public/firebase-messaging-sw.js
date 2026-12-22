importScripts('https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/10.14.1/firebase-messaging-compat.js');

self.addEventListener('install', event => self.skipWaiting());
self.addEventListener('activate', event => event.waitUntil(self.clients.claim()));

fetch('/api/v1/push-config')
  .then(response => response.json())
  .then(result => {
    if (!result.success || !result.data?.firebaseConfig) return;
    firebase.initializeApp(result.data.firebaseConfig);
    const messaging = firebase.messaging();
    messaging.onBackgroundMessage(payload => {
      const notification = payload.notification || {};
      const title = notification.title || 'Foodzie';
      self.registration.showNotification(title, {
        body: notification.body || 'You have a new update.',
        icon: '/favicon.ico',
        data: payload.data || {},
      });
    });
  })
  .catch(() => { /* Push is optional when Firebase is not configured. */ });

self.addEventListener('notificationclick', event => {
  event.notification.close();
  event.waitUntil(self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then(clients => {
    for (const client of clients) {
      if ('focus' in client) return client.focus();
    }
    if (self.clients.openWindow) return self.clients.openWindow('/app');
  }));
});
