package com.lokmane.tp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.room.Room;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Calendar;
import java.util.Date;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Action;
import io.reactivex.functions.Consumer;
import io.reactivex.schedulers.Schedulers;

public class DownloadActivity extends AppCompatActivity {
    private EditText FileLink;
    private Button Download;
    private ProgressBar Progress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_download);
        FileLink = findViewById(R.id.fileLink);
        Download = findViewById(R.id.download);
        Progress = findViewById(R.id.progressBar);
        Download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!FileLink.getText().toString().equals(""))
                    Download(FileLink.getText().toString());
            }
        });
    }
    public void Download(String url){
        if(Environment.isExternalStorageManager()) {
            File directory = new File(Environment.getExternalStorageDirectory()+"/tp-mp3");
            if (! directory.exists()){
                directory.mkdir();
            }
            new DownloadFile().execute(url);
        }else{
            getPermission();
        }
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
    public void getPermission(){
        Uri uri = Uri.parse("package:" + BuildConfig.APPLICATION_ID);
        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uri);
        startActivity(intent);
    }
    private class DownloadFile extends AsyncTask<String, Integer, String> {
        private Song song = new Song();
        @Override
        protected void onPreExecute() {
            Download.setEnabled(false);
            Progress.setVisibility(View.VISIBLE);
            super.onPreExecute();
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            Progress.setProgress(values[0]);
            super.onProgressUpdate(values);
        }

        @SuppressLint("CheckResult")
        @Override
        protected void onPostExecute(String s) {
            FileLink.setText("");
            Download.setEnabled(true);
            Progress.setVisibility(View.INVISIBLE);
            SongDatabase db = Room.databaseBuilder(getApplicationContext(),
                    SongDatabase.class, "SongDatabase").build();
            db.Interface().insert(song)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Action() {
                    @SuppressLint("CheckResult")
                    @Override
                    public void run() throws Exception {
                        if (isServiceRunningInForeground(DownloadActivity.this))
                            sendBroadcast(new Intent("updateFavoriteSongs"));
                    }
                }, new Consumer<Throwable>() {
                    @Override
                    public void accept(Throwable throwable) throws Exception {

                    }
                });
            super.onPostExecute(s);
        }

        @Override
        protected String doInBackground(String... urlParams) {
            int count;
            try {
                URL url = new URL(urlParams[0]);
                URLConnection conexion = url.openConnection();
                conexion.connect();
                int lenghtOfFile = conexion.getContentLength();
                //fileName
                String fileName = url.getPath().split("/")[url.getPath().split("/").length-1];

                // downlod the file
                InputStream input = new BufferedInputStream(url.openStream());
                song.setName(fileName);
                song.setPath(Environment.getExternalStorageDirectory()+"/tp-mp3/"+fileName);
                song.setArtist("");
                OutputStream output = new FileOutputStream(song.getPath());

                byte data[] = new byte[1024];

                long total = 0;

                while ((count = input.read(data)) != -1) {
                    total += count;
                    publishProgress((int) (total * 100 / lenghtOfFile));
                    output.write(data, 0, count);
                }

                output.flush();
                output.close();
                input.close();
            } catch (Exception e) {
                Log.d("tp8", "doInBackground: "+e.getMessage());
            }
            return null;
        }
    }
}