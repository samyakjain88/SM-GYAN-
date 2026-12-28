/**
 * SM GYAN Service Worker (PWA)
 * Strategy:
 *  - Live AI API routes (/api/*, /.netlify/functions/*) & non-GET: Network ONLY (never cached)
 *  - Study JSON data (./data/*.json): Network-first with cache fallback for offline reading
 *  - App Shell (HTML, CSS, JS, icons, manifest): Cache-first with background refresh
 *  - Navigation requests when offline: Fallback to cached ./index.html
 */

const SHELL_CACHE = "sm-gyan-shell-v3";
const DATA_CACHE = "sm-gyan-data-v3";
const ACTIVE_CACHES = [SHELL_CACHE, DATA_CACHE];

const SHELL_ASSETS = [
  "./",
  "./index.html",
  "./styles.css",
  "./app.js",
  "./manifest.json",
  "./icon.svg",
  "./icons/icon-192.png",
  "./icons/icon-512.png",
  "./icons/icon-maskable-192.png",
  "./icons/icon-maskable-512.png"
];

const DATA_ASSETS = [
  "./data/class10-notes.json",
  "./data/class10-quizzes.json",
  "./data/class10-pyqs.json"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    Promise.all([
      caches.open(SHELL_CACHE).then((cache) => cache.addAll(SHELL_ASSETS)),
      caches.open(DATA_CACHE).then((cache) =>
        Promise.allSettled(DATA_ASSETS.map((url) => cache.add(url)))
      )
    ]).then(() => self.skipWaiting())
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) =>
        Promise.all(
          keys
            .filter((key) => !ACTIVE_CACHES.includes(key))
            .map((key) => caches.delete(key))
        )
      )
      .then(() => self.clients.claim())
  );
});

self.addEventListener("message", (event) => {
  if (event.data && event.data.type === "SKIP_WAITING") {
    self.skipWaiting();
  }
});

function isBypassRequest(request, url) {
  if (request.method !== "GET") return true;
  if (url.origin !== self.location.origin) return true;
  if (url.pathname.startsWith("/api/")) return true;
  if (url.pathname.includes("/.netlify/functions/")) return true;
  return false;
}

function isDataRequest(url) {
  return url.pathname.includes("/data/") && url.pathname.endsWith(".json");
}

self.addEventListener("fetch", (event) => {
  const { request } = event;
  const url = new URL(request.url);

  if (isBypassRequest(request, url)) {
    return;
  }

  // Network-first for study JSON datasets so updates arrive promptly while keeping offline access
  if (isDataRequest(url)) {
    event.respondWith(
      fetch(request)
        .then((response) => {
          if (response && response.ok) {
            const copy = response.clone();
            caches.open(DATA_CACHE).then((cache) => cache.put(request, copy));
          }
          return response;
        })
        .catch(() => caches.match(request))
    );
    return;
  }

  // Cache-first for app shell assets, navigation & icons (with background revalidate)
  event.respondWith(
    caches.match(request).then((cached) => {
      const networkFetch = fetch(request)
        .then((response) => {
          if (response && response.ok) {
            const copy = response.clone();
            caches.open(SHELL_CACHE).then((cache) => cache.put(request, copy));
          }
          return response;
        })
        .catch(() => {
          if (request.mode === "navigate") {
            return caches.match("./index.html");
          }
          return cached;
        });

      return cached || networkFetch;
    })
  );
});
