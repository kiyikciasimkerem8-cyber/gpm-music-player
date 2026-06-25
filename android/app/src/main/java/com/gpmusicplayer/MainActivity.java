package com.gpmusicplayer;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.squareup.picasso.Picasso;

public class MainActivity extends AppCompatActivity {
    
    private SlidingUpPanelLayout mLayout;
    private ImageButton playButton, pauseButton, playMainButton, pauseMainButton;
    private TextView songTitle, artistName;
    private ImageView albumArt;
    private MediaPlayer mediaPlayer;
    private ApiInterface apiInterface;
    private Song currentSong;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        mediaPlayer = new MediaPlayer();
        
        loadTrendingSongs();
        setupListeners();
    }
    
    private void initializeViews() {
        mLayout = findViewById(R.id.activity_main);
        playButton = findViewById(R.id.play_button);
        pauseButton = findViewById(R.id.pause_button);
        playMainButton = findViewById(R.id.play_button_main);
        pauseMainButton = findViewById(R.id.pause_button_main);
        songTitle = findViewById(R.id.songs_title);
        artistName = findViewById(R.id.songs_artist_name);
        albumArt = findViewById(R.id.songs_cover_one);
    }
    
    private void setupListeners() {
        playButton.setOnClickListener(v -> playSong());
        pauseButton.setOnClickListener(v -> pauseSong());
        playMainButton.setOnClickListener(v -> playSong());
        pauseMainButton.setOnClickListener(v -> pauseSong());
    }
    
    private void loadTrendingSongs() {
        apiInterface.getTrendingSongs().enqueue(new Callback<TrendingResponse>() {
            @Override
            public void onResponse(Call<TrendingResponse> call, Response<TrendingResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().data.isEmpty()) {
                    currentSong = response.body().data.get(0);
                    updateUI(currentSong);
                }
            }
            
            @Override
            public void onFailure(Call<TrendingResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateUI(Song song) {
        songTitle.setText(song.title);
        artistName.setText(song.artist);
        if (song.thumbnail != null && !song.thumbnail.isEmpty()) {
            Picasso.get().load(song.thumbnail).into(albumArt);
        }
    }
    
    private void playSong() {
        if (currentSong == null) {
            Toast.makeText(this, "No song loaded", Toast.LENGTH_SHORT).show();
            return;
        }
        
        apiInterface.getSongStream(currentSong.videoId).enqueue(new Callback<SongResponse>() {
            @Override
            public void onResponse(Call<SongResponse> call, Response<SongResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    playStreamUrl(response.body().data.streamUrl);
                }
            }
            
            @Override
            public void onFailure(Call<SongResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Stream error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        
        playButton.setVisibility(View.GONE);
        pauseButton.setVisibility(View.VISIBLE);
        playMainButton.setVisibility(View.GONE);
        pauseMainButton.setVisibility(View.VISIBLE);
    }
    
    private void playStreamUrl(String streamUrl) {
        try {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(streamUrl);
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                Toast.makeText(MainActivity.this, "Now Playing: " + currentSong.title, Toast.LENGTH_SHORT).show();
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(MainActivity.this, "Playback error", Toast.LENGTH_SHORT).show();
                return true;
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void pauseSong() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            Toast.makeText(this, "Paused", Toast.LENGTH_SHORT).show();
        }
        playButton.setVisibility(View.VISIBLE);
        pauseButton.setVisibility(View.GONE);
        playMainButton.setVisibility(View.VISIBLE);
        pauseMainButton.setVisibility(View.GONE);
    }
    
    @Override
    public void onBackPressed() {
        if (mLayout != null && mLayout.getPanelState() != SlidingUpPanelLayout.PanelState.COLLAPSED) {
            mLayout.setPanelState(SlidingUpPanelLayout.PanelState.COLLAPSED);
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
    }
}
