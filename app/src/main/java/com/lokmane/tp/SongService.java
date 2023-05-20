package com.lokmane.tp;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.Context;
import android.content.IntentFilter;
import android.media.MediaPlayer;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;


public class SongService extends Service {
    private MediaPlayer mediaPlayer;
    public static ArrayList<Song> Songs = new ArrayList<>();
    private ArrayList<Song> FavoriteSongs = new ArrayList<>();
    private SongDatabase db = null;
    private int index = 0;
    private int maxIndex;
    private boolean playFavorite = false;
    private String s;
    private String Name;
    private String Artist;
    private Notification.Builder notificationB;
    private PendingIntent pendingIntent;
    private MediaSession mySession;
    private Notification.Action play;
    private Notification.Action pause;
    private Notification.Action next;
    private Notification.Action previous;
    public SongService() {
        super();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        Songs = Song.search(getContentResolver());
        getFavoriteSongs();
        registerReceiver(MyReceiver, new IntentFilter("previous"));
        registerReceiver(MyReceiver, new IntentFilter("play/pause"));
        registerReceiver(MyReceiver, new IntentFilter("next"));
        registerReceiver(MyReceiver, new IntentFilter("play"));
        registerReceiver(MyReceiver, new IntentFilter("updateFavoriteSongs"));
    }
    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        pendingIntent =
            PendingIntent.getActivity(this, 0, notificationIntent,
                    PendingIntent.FLAG_MUTABLE);
        play= new Notification.Action(
                R.drawable.ic_baseline_play,"play/pause",
                PendingIntent.getBroadcast(this, 0, new
                        Intent("play/pause"), PendingIntent.FLAG_IMMUTABLE));
        pause= new Notification.Action(
                R.drawable.ic_baseline_pause,"play/pause",
                PendingIntent.getBroadcast(this, 0, new
                        Intent("play/pause"), PendingIntent.FLAG_IMMUTABLE));
        next = new Notification.Action(
                R.drawable.ic_baseline_next,"next",
                PendingIntent.getBroadcast(this, 0, new
                        Intent("next"), PendingIntent.FLAG_IMMUTABLE));
        previous = new Notification.Action(
                R.drawable.ic_baseline_previous,"previous",
                PendingIntent.getBroadcast(this, 0, new
                        Intent("previous"), PendingIntent.FLAG_IMMUTABLE));

        mySession = new MediaSession(this,"id11");
        index = intent.getIntExtra("index",-1);
        playFavorite = intent.getBooleanExtra("favorite",false);
        if(playFavorite && index<FavoriteSongs.size()){
            s = FavoriteSongs.get(index).getPath();
        }else if(index<Songs.size())
            s = Songs.get(index).getPath();
        if(index>-1){
            start(s);
            startForeground(11, createNotification());
        }
        return super.onStartCommand(intent, flags, startId);
    }
    public void start(String path){
        try {
            mediaPlayer.stop();
            mediaPlayer.reset();
            mediaPlayer.setDataSource(SongService.this,
                    Uri.parse(path));
            mediaPlayer.prepare();
            mediaPlayer.start();
        }catch (Exception e){
        }
    }
    public Notification createNotification(){
        if(playFavorite && index<=FavoriteSongs.size()-1){
            Name = FavoriteSongs.get(index).getName();
            Artist = FavoriteSongs.get(index).getArtist();
        }else if(!playFavorite && index<=Songs.size()-1){
            Name = Songs.get(index).getName();
            Artist = Songs.get(index).getArtist();
        }
        notificationB =
            new Notification.Builder(this, "id11")
                .setContentTitle(Name)
                .setContentText(Artist)
                .setSmallIcon(R.drawable.ic_baseline_play)
                .setContentIntent(pendingIntent)
                .setTicker("ticker")
                .setStyle(new Notification.MediaStyle()
                        .setMediaSession(mySession.getSessionToken()))
                .addAction(previous)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true);
        if(mediaPlayer.isPlaying())
            notificationB.addAction(pause);
        else{
            notificationB.addAction(play);
        }
        notificationB.addAction(next);
        return notificationB.build();
    }
    private void updateNotification() {
        NotificationManager mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        mNotificationManager.notify(11, createNotification());
    }
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    BroadcastReceiver MyReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            index = intent.getIntExtra("index",index);
            if(intent.hasExtra("favorite"))
                playFavorite = intent.getBooleanExtra("favorite",false);
            if(playFavorite)
                maxIndex = FavoriteSongs.size()-1;
            else
                maxIndex = Songs.size()-1;
            switch (action){
                case "previous":
                    if(index>0)
                        index--;
                    else
                        index = maxIndex;
                    if(playFavorite)
                        s = FavoriteSongs.get(index).getPath();
                    else
                            s = Songs.get(index).getPath();
                    mediaPlayer.stop();
                    start(s);
                    updateNotification();
                    break;
                case "play/pause":
                    if(mediaPlayer.isPlaying())
                        mediaPlayer.pause();
                    else {
                        Log.d("tp8", "onReceive: "+s);
                        mediaPlayer.start();
                    }
                    updateNotification();
                    break;
                case "next":
                    if(index<maxIndex)
                        index++;
                    else
                        index = 0;
                    if(playFavorite)
                        s = FavoriteSongs.get(index).getPath();
                    else
                        s = Songs.get(index).getPath();
                    mediaPlayer.stop();
                    start(s);
                    updateNotification();
                    break;
                case "play":
                    mediaPlayer.stop();
                    if(index<=maxIndex && index!=-1){
                        start(s);
                        updateNotification();
                    }
                    break;
                case "updateFavoriteSongs":
                    getFavoriteSongs();
                    break;
            }
        }
    };
    @SuppressLint("CheckResult")
    public void getFavoriteSongs(){
        //_Database
        if(db == null)
            db = Room.databaseBuilder(getApplicationContext(),
                SongDatabase.class, "SongDatabase").build();

        db.Interface().getAll().subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Consumer<List<Song>>() {
                    @Override
                    public void accept(List<Song> songs) throws Exception {
                        FavoriteSongs = new ArrayList<>(songs);
                        updateNotification();
                    }
                });
        //_
    }

    @Override
    public void onDestroy() {
        mediaPlayer.stop();
        unregisterReceiver(MyReceiver);
        super.onDestroy();
    }
}