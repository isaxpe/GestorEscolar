package com.gallegos.gestorescolar;

// DEJA TU LÍNEA DE PACKAGE AQUÍ ARRIBA

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface MateriaDao {

    @Insert
    void insertarMateria(Materia materia);

    @Update
    void actualizarMateria(Materia materia); // ¡NUEVO!

    @Delete
    void eliminarMateria(Materia materia); // ¡NUEVO!

    @Query("SELECT * FROM tabla_materias ORDER BY id DESC")
    LiveData<List<Materia>> obtenerTodas();
}