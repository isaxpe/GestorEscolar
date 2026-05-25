package com.gallegos.gestorescolar;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface RecursoDao {

    @Insert
    void insertarRecurso(Recurso recurso);

    @Update
    void actualizarRecurso(Recurso recurso);

    @Delete
    void eliminarRecurso(Recurso recurso);

    @Query("SELECT * FROM tabla_recursos WHERE materiaId = :idDeLaMateria ORDER BY id DESC")
    LiveData<List<Recurso>> obtenerRecursosPorMateria(int idDeLaMateria);

    // AQUÍ ESTÁ EL MÉTODO QUE FALTA:
    @Query("SELECT * FROM tabla_recursos WHERE tipo = 'TAREA_PENDIENTE' ORDER BY id DESC")
    LiveData<List<Recurso>> obtenerTareasPendientes();
}