#!/usr/bin/env python3
import sys, json
from ytmusicapi import YTMusic

try:
    ytmusic = YTMusic()
    query = sys.argv[1] if len(sys.argv) > 1 else 'popular'
    results = ytmusic.search(query, filter='songs')
    
    songs = []
    for r in results[:20]:
        try:
            songs.append({
                'videoId': r.get('videoId'),
                'title': r.get('title'),
                'artist': r.get('artists')[0]['name'] if r.get('artists') else 'Unknown',
                'album': r.get('album', {}).get('name', 'Unknown') if r.get('album') else 'Unknown',
                'duration': r.get('duration_seconds', 0),
                'thumbnail': r.get('thumbnail')[0]['url'] if r.get('thumbnail') else ''
            })
        except: pass
    print(json.dumps(songs))
except Exception as e:
    print(json.dumps({'error': str(e)}))
