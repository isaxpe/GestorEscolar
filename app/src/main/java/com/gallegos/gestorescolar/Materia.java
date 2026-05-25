package com.gallegos.gestorescolar;

// DEJA TU LÍNEA DE PACKAGE ORIGINAL AQUÍ ARRIBA

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tabla_materias")
public class Materia {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombre;

    // Constructor
    public Materia(String nombre) {
        this.nombre = nombre;
    }
}