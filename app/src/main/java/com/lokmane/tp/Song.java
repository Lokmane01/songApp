package com.lokmane.tp;

import android.content.ContentResolver;
import android.database.Cursor;
import android.provider.MediaStore;
import android.util.Log;
import android.webkit.MimeTypeMap;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.File;
import java.util.ArrayList;
import java.util.Objects;

@Entity(tableName = "Songs",indices = {@Index(value = "Path",unique = true)})
public class Song {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "Id")
    int Id;
    @ColumnInfo(name = "Name")
    private String Name;
    @ColumnInfo(name = "Path")
    private String Path;
    @ColumnInfo(name = "Artist")
    private String Artist;

    public Song() {
    }

    public Song(String name, String path, String artist) {
        Name = name;
        Path = path;
        Artist = artist;
    }

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getPath() {
        return Path;
    }

    public void setPath(String path) {
        Path = path;
    }

    public String getArtist() {
        return Artist;
    }

    public void setArtist(String artist) {
        Artist = artist;
    }


    @Override
    public String toString() {
        return "Song{" +
                "Name='" + Name + '\'' +
                ", Path='" + Path + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return Objects.equals(Path, song.Path);
    }

    @Override
    public int hashCode() {
        return Objects.hash(Path);
    }

    public static ArrayList<Song> search(ContentResolver contentResolver){
        ArrayList<Song> list = new ArrayList<>();
        Cursor c = contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            new String[]{
                    MediaStore.Audio.Media.DISPLAY_NAME,
                    MediaStore.Audio.AudioColumns.DATA,
                    MediaStore.Audio.AudioColumns.ARTIST
            }, MediaStore.Files.FileColumns.MIME_TYPE + "=?",
            new String[]{MimeTypeMap.getSingleton().getMimeTypeFromExtension("mp3")}
            , MediaStore.Audio.Media.DISPLAY_NAME+" ASC");
        while (c.moveToNext()){
            Song song = new Song(c.getString(0).replace(".mp3",""),c.getString(1),c.getString(2));
            list.add(song);
        }
        c.close();
        return list;
    }
    //search in /storage/emulated/0/
    public static ArrayList<Song> search(String path){
        try {
            File rootFolder = new File(path);
            File[] files = rootFolder.listFiles();
            ArrayList<Song> s = new ArrayList<>();
            for (File file : files) {
                if (file.isDirectory()) {
                    ArrayList<Song> ss = search(file.getAbsolutePath());
                    if (ss != null) {
                        s.addAll(ss);
                    } else {
                        break;
                    }
                } else if (file.getName().endsWith(".mp3")) {
                    Song song = new Song(file.getName(),file.getAbsolutePath(),"");
                    s.add(song);
                }
            }
            return s;
        } catch (Exception e) {
        }
        return null;
    }
}
