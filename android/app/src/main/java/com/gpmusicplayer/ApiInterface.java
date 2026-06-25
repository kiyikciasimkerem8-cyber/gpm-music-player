package com.gpmusicplayer;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiInterface {
    
    @POST("search")
    Call<SearchResponse> searchSongs(@Body SearchRequest request);
    
    @GET("trending")
    Call<TrendingResponse> getTrendingSongs();
    
    @GET("song/{videoId}")
    Call<SongResponse> getSongStream(@Path("videoId") String videoId);
}
