package com.lokmane.tp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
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

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private CustomAdapter customAdapter;
    private SongDatabase db;
    private ArrayList<Song> Songs = new ArrayList<>();
    private ArrayList<Song> FavoriteSongs;

    private ImageView Previous;
    private TextView PlayPause;
    private ImageView Next;

    @SuppressLint("CheckResult")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        //_NotificationChannel
        NotificationChannel channel = new NotificationChannel(
                "id11",
                "SongService",
                NotificationManager.IMPORTANCE_DEFAULT);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
        //_

        recyclerView = findViewById(R.id.recyclerView);
        Previous = findViewById(R.id.previous);
        PlayPause = findViewById(R.id.playPause);
        Next = findViewById(R.id.next);

        customAdapter = new CustomAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Previous.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendBroadcast(new Intent("previous"));
            }
        });
        PlayPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendBroadcast(new Intent("play/pause"));
            }
        });
        Next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendBroadcast(new Intent("next"));
            }
        });
        //_Database
        db = Room.databaseBuilder(getApplicationContext(),
                SongDatabase.class, "SongDatabase").build();

        db.Interface().getAll().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(new Consumer<List<Song>>() {
                @Override
                public void accept(List<Song> songs) throws Exception {
                    FavoriteSongs = new ArrayList<>(songs);
                    CheckPermission();
                }
            }, new Consumer<Throwable>() {
                @Override
                public void accept(Throwable throwable) throws Exception {

                }
            });
        //_
    }
    public void CheckPermission(){
        int permissionCheck = ContextCompat.checkSelfPermission(this,android.Manifest.permission.READ_EXTERNAL_STORAGE);
        if(permissionCheck == PackageManager.PERMISSION_GRANTED) {
            Songs = Song.search(getContentResolver());
            recyclerView.setAdapter(customAdapter);
        }else{
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE},
                    PackageManager.PERMISSION_GRANTED);
        }
    }

    @SuppressLint("CheckResult")
    @Override
    protected void onResume() {
        super.onResume();
        db.Interface().getAll().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(songs -> {
                FavoriteSongs = new ArrayList<>(songs);
            });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putParcelableArrayList("songs",Songs);
        outState.putParcelableArrayList("FavoriteSongs",FavoriteSongs);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        Songs = savedInstanceState.getParcelableArrayList("songs");
        FavoriteSongs = savedInstanceState.getParcelableArrayList("FavoriteSongs");
        super.onRestoreInstanceState(savedInstanceState);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        CheckPermission();
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if(item.getItemId() == R.id.favorite){
            startActivity(new Intent(MainActivity.this
                    ,FavoriteSongsActivity.class));
            return true;
        }else if(item.getItemId() == R.id.download){
            startActivity(new Intent(MainActivity.this
                    ,DownloadActivity.class));
            return true;
        }else
            return super.onOptionsItemSelected(item);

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
    class CustomAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{
        class CViewHolder extends RecyclerView.ViewHolder{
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
            return new CViewHolder(getLayoutInflater().inflate(R.layout.item,parent,false));
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            CViewHolder cViewHolder = (CViewHolder) holder;
            cViewHolder.getTitle().setText(Songs.get(position).getName());
            cViewHolder.getArtist().setText(Songs.get(position).getArtist());
            cViewHolder.getLayout().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(!isServiceRunningInForeground(MainActivity.this))
                    startForegroundService(
                            new Intent(MainActivity.this,
                                SongService.class).putExtra("index",holder.getAdapterPosition())
                                .putExtra("favorite", false)
                    );
                    else {
                        Intent intent = new Intent("play");
                        intent.putExtra("index",holder.getAdapterPosition());
                        intent.putExtra("favorite", false);
                        sendBroadcast(intent);
                    }
                }
            });
            if(FavoriteSongs.contains(Songs.get(holder.getAdapterPosition())))
                cViewHolder.getFavorite().setImageResource(R.drawable.ic_baseline_favorite);

            cViewHolder.getFavorite().setOnClickListener(new View.OnClickListener() {
                @SuppressLint("CheckResult")
                @Override
                public void onClick(View view) {
                    if(!FavoriteSongs.contains(Songs.get(holder.getAdapterPosition()))) {
                        db.Interface().insert(Songs.get(holder.getAdapterPosition()))
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(new Action() {
                                @Override
                                public void run() throws Exception {
                                    FavoriteSongs.add(Songs.get(holder.getAdapterPosition()));
                                    cViewHolder.getFavorite().setImageResource(R.drawable.ic_baseline_favorite);
                                    sendBroadcast(new Intent("updateFavoriteSongs"));
                                }
                            }, new Consumer<Throwable>() {
                                @Override
                                public void accept(Throwable throwable) throws Exception {

                                }
                            });
                    }else{
                        db.Interface().deleteByPath(Songs.get(holder.getAdapterPosition()).getPath())
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(new Action() {
                                @Override
                                public void run() throws Exception {
                                    FavoriteSongs.remove(Songs.get(holder.getAdapterPosition()));
                                    cViewHolder.getFavorite().setImageResource(R.drawable.ic_baseline_favorite_border);
                                    sendBroadcast(new Intent("updateFavoriteSongs"));
                                }
                            }, new Consumer<Throwable>() {
                                @Override
                                public void accept(Throwable throwable) throws Exception {

                                }
                            });
                    }
                }
            });

        }

        @Override
        public int getItemCount() {
            return Songs.size();
        }
    }
}