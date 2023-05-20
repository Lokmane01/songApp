package com.lokmane.tp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

import io.reactivex.Completable;
import io.reactivex.Single;

@Dao
public interface IDatabase {
    @Query("SELECT * FROM Songs")
    Single<List<Song>> getAll();
    @Insert
    Completable insert(Song song);
    @Delete
    Completable delete(Song song);
    @Query("DELETE  FROM Songs where Path = :path")
    Completable deleteByPath(String path);
}
