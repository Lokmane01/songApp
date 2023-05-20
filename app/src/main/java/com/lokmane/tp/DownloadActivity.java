package com.lokmane.tp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Calendar;
import java.util.Date;

public class DownloadActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_download);

        Download("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3");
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
    public void getPermission(){
        Uri uri = Uri.parse("package:" + BuildConfig.APPLICATION_ID);
        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uri);
        startActivity(intent);
    }
    private class DownloadFile extends AsyncTask<String, Integer, String> {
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
                Log.d("tp8", "doInBackground: " +url.getPath());
                // downlod the file
                InputStream input = new BufferedInputStream(url.openStream());
                OutputStream output = new FileOutputStream(
                        Environment.getExternalStorageDirectory()+"/tp-mp3/"+fileName);

                byte data[] = new byte[1024];

                long total = 0;

                while ((count = input.read(data)) != -1) {
                    total += count;
                    publishProgress((int) (total * 100 / lenghtOfFile));
                    Log.d("tp8", "doInBackground: " +total * 100 / lenghtOfFile);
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