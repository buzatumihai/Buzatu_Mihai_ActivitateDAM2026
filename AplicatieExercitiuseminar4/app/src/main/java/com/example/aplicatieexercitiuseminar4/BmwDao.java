package com.example.aplicatieexercitiuseminar4;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BmwDao {

    // Întoarce id-ul generat pentru rândul inserat
    @Insert
    long insert(BMW bmw);

    // Selectează toate înregistrările din tabela bmw
    @Query("SELECT * FROM bmw")
    List<BMW> getAll();

    // Selectează un singur obiect pe baza unui criteriu (numele modelului).
    // Întoarce null dacă nu există niciun rând cu acest nume.
    @Query("SELECT * FROM bmw WHERE nume = :nume LIMIT 1")
    BMW getByNume(String nume);

    // Modifică rândul cu același id ca obiectul primit
    @Update
    void update(BMW bmw);

    // Șterge rândul cu același id ca obiectul primit
    @Delete
    void delete(BMW bmw);

    // Numărul total de înregistrări din tabelă
    @Query("SELECT COUNT(*) FROM bmw")
    int count();
}
