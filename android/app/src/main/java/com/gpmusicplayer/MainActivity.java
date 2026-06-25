package com.gpmusicplayer;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.sothree.slidinguppanel.SlidingUpPanelLayout;
import com.squareup.picasso.Picasso;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    
    private SlidingUpPanelLayout mLayout;
    private ImageButton playButton, pauseButton, playMainButton, pauseMainButton;
    private ImageButton likeButton, dislikeButton, repeatBtn, shuffleBtn, prevBtn, nextBtn;
    private TextView songTitle, artistName, startTime, endTime;
    private ImageView albumArt;
    private SeekBar seekBar;
    private MediaPlayer mediaPlayer;
    private ApiInterface apiInterface;
    private Song currentSong;
    private Handler handler = new Handler();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        mediaPlayer = new MediaPlayer();
        
        loadTrendingSongs();
        setupListeners();
        setupMediaPlayerListeners();
    }
    
    private void initializeViews() {
        mLayout = findViewById(R.id.activity_main);
        playButton = findViewById(R.id.play_button);
        pauseButton = findViewById(R.id.pause_button);
        playMainButton = findViewById(R.id.play_button_main);
        pauseMainButton = findViewById(R.id.pause_button_main);
        likeButton = findViewById(R.id.imageButton2);
        dislikeButton = findViewById(R.id.button);
        songTitle = findViewById(R.id.songs_title);
        artistName = findViewById(R.id.songs_artist_name);
        albumArt = findViewById(R.id.songs_cover_one);
        startTime = findViewById(R.id.StartTime);
        endTime = findViewById(R.id.endTime);
        seekBar = findViewById(R.id.seekBar3);
    }
    
    private void setupListeners() {
        playButton.setOnClickListener(v -> playSong());
        pauseButton.setOnClickListener(v -> pauseSong());
        playMainButton.setOnClickListener(v -> playSong());
        pauseMainButton.setOnClickListener(v -> pauseSong());
        likeButton.setOnClickListener(v -> likeSong());
        dislikeButton.setOnClickListener(v -> dislikeSong());
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress * 1000);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
    
    private void setupMediaPlayerListeners() {
        mediaPlayer.setOnCompletionListener(mp -> {
            pauseSong();
            loadNextSong();
        });
    }
    
    private void loadTrendingSongs() {
        apiInterface.getTrendingSongs().enqueue(new Callback<TrendingResponse>() {
            @Override
            public void onResponse(Call<TrendingResponse> call, Response<TrendingResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().data.isEmpty()) {
                    currentSong = response.body().data.get(0);
                    updateUI(currentSong);
                    Toast.makeText(MainActivity.this, "🎵 " + currentSong.title, Toast.LENGTH_SHORT).show();
                }
            }
            
            @Override
            public void onFailure(Call<TrendingResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadNextSong() {
        apiInterface.getTrendingSongs().enqueue(new Callback<TrendingResponse>() {
            @Override
            public void onResponse(Call<TrendingResponse> call, Response<TrendingResponse> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().data.isEmpty()) {
                    currentSong = response.body().data.get((int)(Math.random() * response.body().data.size()));
                    updateUI(currentSong);
                    playSong();
                }
            }
            
            @Override
            public void onFailure(Call<TrendingResponse> call, Throwable t) {}
        });
    }
    
    private void updateUI(Song song) {
        songTitle.setText(song.title);
        artistName.setText(song.artist);
        endTime.setText(formatTime(song.duration));
        seekBar.setMax(song.duration);
        
        if (song.thumbnail != null && !song.thumbnail.isEmpty()) {
            Picasso.get()
                    .load(song.thumbnail)
                    .into(albumArt);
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
                startSeekBarUpdater();
            });
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(MainActivity.this, "Playback error: " + what, Toast.LENGTH_SHORT).show();
                return true;
            });
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void startSeekBarUpdater() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    int currentPosition = mediaPlayer.getCurrentPosition() / 1000;
                    seekBar.setProgress(currentPosition);
                    startTime.setText(formatTime(currentPosition));
                    handler.postDelayed(this, 1000);
                }
            }
        }, 0);
    }
    
    private void pauseSong() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        handler.removeCallbacksAndMessages(null);
        playButton.setVisibility(View.VISIBLE);
        pauseButton.setVisibility(View.GONE);
        playMainButton.setVisibility(View.VISIBLE);
        pauseMainButton.setVisibility(View.GONE);
    }
    
    private void likeSong() {
        likeButton.setVisibility(View.GONE);
        Toast.makeText(this, "❤️ Liked: " + currentSong.title, Toast.LENGTH_SHORT).show();
    }
    
    private void dislikeSong() {
        dislikeButton.setVisibility(View.GONE);
        Toast.makeText(this, "👎 Disliked: " + currentSong.title, Toast.LENGTH_SHORT).show();
    }
    
    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%d:%02d", minutes, secs);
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
