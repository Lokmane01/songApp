package com.lokmane.tp;

import android.app.Notification;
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

import java.util.ArrayList;


public class SongService extends Service {
    private MediaPlayer mediaPlayer;
    public static ArrayList<Song> Songs = new ArrayList<>();
    private int index = 2;

    private PendingIntent pendingIntent;
    private MediaSession mySession;
    Notification.Action play;
    Notification.Action pause;
    Notification.Action next;
    Notification.Action previous;
    public SongService() {
        super();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Songs = Song.search(getContentResolver());
        mediaPlayer = MediaPlayer.create(this,Uri.parse(Songs.get(index).getPath()));
        registerReceiver(MyReceiver, new IntentFilter("previous"));
        registerReceiver(MyReceiver, new IntentFilter("play/pause"));
        registerReceiver(MyReceiver, new IntentFilter("next"));
        registerReceiver(MyReceiver, new IntentFilter("play"));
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
        if(intent.getIntExtra("index",-1)>-1){
            index = intent.getIntExtra("index",0);
            mediaPlayer = MediaPlayer.create(SongService.this,
                    Uri.parse(Songs.get(index).getPath()));
            mediaPlayer.start();
        }
        createNotification();
        return super.onStartCommand(intent, flags, startId);
    }
    public void createNotification(){
        Notification.Builder notificationB =
            new Notification.Builder(this, "id11")
                .setContentTitle(Songs.get(index).getName())
                .setContentText(Songs.get(index).getArtist())
                .setSmallIcon(R.drawable.ic_baseline_play)
                .setContentIntent(pendingIntent)
                .setTicker("ticker")
                .setStyle(new Notification.MediaStyle()
                        .setMediaSession(mySession.getSessionToken()))
                .addAction(previous)
                .setAutoCancel(true);
        if(mediaPlayer.isPlaying())
            notificationB.addAction(pause);
        else
            notificationB.addAction(play);
        notificationB.addAction(next);
        Notification notification = notificationB.build();
        startForeground(11, notification);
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
            Log.d("loklk", "onReceive: "+action);
            switch (action){
                case "previous":
                    if(index>0)
                        index--;
                    else
                        index = Songs.size()-1;
                    mediaPlayer.stop();
                    mediaPlayer = MediaPlayer.create(SongService.this,
                            Uri.parse(Songs.get(index).getPath()));
                    mediaPlayer.start();
                    createNotification();
                    break;
                case "play/pause":
                    if(mediaPlayer.isPlaying())
                        mediaPlayer.pause();
                    else {
                        mediaPlayer.start();
                    }
                    createNotification();
                    break;
                case "next":
                    if(index<Songs.size()-1)
                        index++;
                    else
                        index = 0;
                    mediaPlayer.stop();
                    mediaPlayer = MediaPlayer.create(SongService.this,
                            Uri.parse(Songs.get(index).getPath()));
                    mediaPlayer.start();
                    createNotification();
                    break;
                case "play":
                    mediaPlayer.stop();
                    index = intent.getIntExtra("index",-1);
                    if(index<Songs.size() && index!=-1){
                        mediaPlayer = MediaPlayer.create(SongService.this,
                                Uri.parse(Songs.get(index).getPath()));
                        mediaPlayer.start();
                        createNotification();
                    }
                    break;
            }
        }
    };

}