# GPM Music Player - Setup Guide

## Backend Setup

### 1. Install Dependencies
```bash
cd backend
npm install
pip install -r requirements.txt
```

### 2. Run Backend (Local)
```bash
node server.js
```

Backend will run on: `http://localhost:5000/api/`

### 3. Deploy to Render.com

1. Go to https://render.com
2. Create Web Service
3. Connect GitHub repo
4. Set:
   - **Build Command:** `pip install -r backend/requirements.txt && npm install --prefix backend`
   - **Start Command:** `npm start --prefix backend`
   - **Root Directory:** `backend`

## Android Setup

### 1. Update API URL

Edit `ApiClient.java`:
```java
private static final String BASE_URL = "http://192.168.1.100:5000/api/"; // Local IP
// OR
private static final String BASE_URL = "https://your-render-url/api/"; // Production
```

### 2. Build in Android Studio

1. Open project in Android Studio
2. File → Sync with Gradle Files
3. Build → Build Bundle(s)/APK(s) → Build APK(s)
4. APK will be in: `android/app/build/outputs/apk/debug/app-debug.apk`

### 3. Install APK

```bash
adb install android/app/build/outputs/apk/debug/app-debug.apk
```

## Testing

### Test Backend
```bash
curl http://localhost:5000/api/health
curl http://localhost:5000/api/trending
```

### Features
✅ Trending songs load automatically
✅ Play/Pause buttons
✅ Like/Dislike functionality
✅ Seek bar with time display
✅ Auto-play next song
✅ Sliding up panel UI (Google Play Music style)
✅ Album art loading

## Troubleshooting

### Can't connect to backend?
- Check if backend is running: `node server.js`
- Update IP address in `ApiClient.java`
- Make sure both devices are on same network

### No songs loading?
- Backend may need internet to fetch from YouTube Music
- Check logs: `node server.js` output
- Verify ytmusicapi is installed: `pip install ytmusicapi yt-dlp`

### Playback not working?
- Check INTERNET permission in `AndroidManifest.xml`
- YouTube Music streams may have regional restrictions
