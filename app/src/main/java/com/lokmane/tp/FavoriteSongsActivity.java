package com.lokmane.tp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;

public class FavoriteSongsActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CustomAdapter customAdapter;
    private SongDatabase db;
    private ArrayList<Song> FavoriteSongs = new ArrayList<>();
    @SuppressLint("CheckResult")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_songs);
        recyclerView = findViewById(R.id.recyclerView);
        customAdapter = new CustomAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //_Database
        db = Room.databaseBuilder(getApplicationContext(),
                SongDatabase.class, "SongDatabase").build();

        db.Interface().getAll().subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<List<Song>>() {
                    @Override
                    public void accept(List<Song> songs) throws Exception {
                        FavoriteSongs = new ArrayList<>(songs);
                        recyclerView.setAdapter(customAdapter);
                    }
                });
        //_
    }
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putParcelableArrayList("FavoriteSongs",FavoriteSongs);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        FavoriteSongs = savedInstanceState.getParcelableArrayList("FavoriteSongs");
        super.onRestoreInstanceState(savedInstanceState);
    }
    public static boolean isServiceRunningInForeground(Context context) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (SongService.class.getName().equals(service.service.getClassName())) {
                if (service.foreground) {
                    return true;
                }

            }
        }
        return false;
    }
    class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
        class CViewHolder extends RecyclerView.ViewHolder {
            private ConstraintLayout Layout;
            private TextView Title;
            private TextView Artist;
            private ImageView Favorite;

            public CViewHolder(@NonNull View itemView) {
                super(itemView);
                Layout = itemView.findViewById(R.id.layout);
                Title = itemView.findViewById(R.id.title);
                Artist = itemView.findViewById(R.id.artist);
                Favorite = itemView.findViewById(R.id.favorite);
            }

            public ConstraintLayout getLayout() {
                return Layout;
            }

            public TextView getTitle() {
                return Title;
            }

            public TextView getArtist() {
                return Artist;
            }

            public ImageView getFavorite() {
                return Favorite;
            }
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new CustomAdapter.CViewHolder(getLayoutInflater().inflate(R.layout.item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            CustomAdapter.CViewHolder cViewHolder = (CustomAdapter.CViewHolder) holder;
            cViewHolder.getTitle().setText(FavoriteSongs.get(position).getName());
            cViewHolder.getArtist().setText(FavoriteSongs.get(position).getArtist());
            cViewHolder.getLayout().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent;
                    if (!isServiceRunningInForeground(FavoriteSongsActivity.this)){
                        intent = new Intent(FavoriteSongsActivity.this,
                                SongService.class);
                        intent.putExtra("index", holder.getAdapterPosition());
                        intent.putExtra("favorite", true);
                        startForegroundService(intent);
                    }
                    else {
                        intent = new Intent("play");
                        intent.putExtra("index", holder.getAdapterPosition());
                        intent.putExtra("favorite",true);
                        sendBroadcast(intent);
                    }
                }
            });
            cViewHolder.getFavorite().setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() {
            return FavoriteSongs.size();
        }
    }
}