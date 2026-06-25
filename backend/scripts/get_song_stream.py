#!/usr/bin/env python3
import sys, json, yt_dlp

try:
    video_id = sys.argv[1] if len(sys.argv) > 1 else ''
    if not video_id: raise ValueError('Video ID required')
    
    ydl_opts = {'format': 'bestaudio/best', 'quiet': True, 'no_warnings': True}
    with yt_dlp.YoutubeDL(ydl_opts) as ydl:
        info = ydl.extract_info(f'https://www.youtube.com/watch?v={video_id}', download=False)
    
    print(json.dumps({
        'videoId': video_id,
        'title': info.get('title', 'Unknown'),
        'duration': info.get('duration', 0),
        'thumbnail': info.get('thumbnail', ''),
        'streamUrl': info.get('url')
    }))
except Exception as e:
    print(json.dumps({'error': str(e)}))
