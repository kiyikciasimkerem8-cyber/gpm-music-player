package com.gpmusicplayer;

import java.util.List;

public class Models {}

class Song {
    public String videoId;
    public String title;
    public String artist;
    public String album;
    public int duration;
    public String thumbnail;
    public String streamUrl;
}

class SearchRequest {
    public String query;
    public SearchRequest(String query) {
        this.query = query;
    }
}

class SearchResponse {
    public boolean success;
    public List<Song> data;
}

class TrendingResponse {
    public boolean success;
    public List<Song> data;
}

class SongResponse {
    public boolean success;
    public Song data;
}
