#!/usr/bin/env python3
import sys, json
from ytmusicapi import YTMusic

try:
    ytmusic = YTMusic()
    results = ytmusic.search('popular songs', filter='songs')
    
    songs = []
    for r in results[:15]:
        try:
            songs.append({
                'videoId': r.get('videoId'),
                'title': r.get('title'),
                'artist': r.get('artists')[0]['name'] if r.get('artists') else 'Unknown',
                'thumbnail': r.get('thumbnail')[0]['url'] if r.get('thumbnail') else ''
            })
        except: pass
    print(json.dumps(songs))
except Exception as e:
    print(json.dumps({'error': str(e)}))
