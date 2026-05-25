package com.gallegos.gestorescolar;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "tabla_recursos",
        foreignKeys = @ForeignKey(entity = Materia.class,
                parentColumns = "id",
                childColumns = "materiaId",
                onDelete = ForeignKey.CASCADE))
public class Recurso {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int materiaId;
    public String tipo;
    public String titulo;
    public String contenido;

    public Recurso(int materiaId, String tipo, String titulo, String contenido) {
        this.materiaId = materiaId;
        this.tipo = tipo;
        this.titulo = titulo;
        this.contenido = contenido;
    }
}