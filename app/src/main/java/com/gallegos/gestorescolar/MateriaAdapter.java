package com.gallegos.gestorescolar;
// DEJA TU LÍNEA DE PACKAGE AQUÍ ARRIBA

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class MateriaAdapter extends RecyclerView.Adapter<MateriaAdapter.MateriaHolder> {

    private List<Materia> listaMaterias = new ArrayList<>();

    // Paleta Neo-brutalista (Colores vibrantes sacados de tu imagen)
    private String[] coloresBrutalistas = {
            "#F2C94C", // Amarillo mostaza
            "#219653", // Verde oscuro
            "#F2994A", // Naranja
            "#EB5757", // Rojo
            "#2D9CDB"  // Azul
    };

    @NonNull
    @Override
    public MateriaHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_materia, parent, false);
        return new MateriaHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MateriaHolder holder, int position) {
        Materia materiaActual = listaMaterias.get(position);
        holder.tvNombre.setText(materiaActual.nombre);

        // ASIGNACIÓN DE COLOR BENTO AUTOMÁTICO
        int indiceColor = materiaActual.id % coloresBrutalistas.length;
        holder.card.setCardBackgroundColor(Color.parseColor(coloresBrutalistas[indiceColor]));

        Context context = holder.itemView.getContext();

        // CLIC NORMAL: Entrar a la materia
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MateriaDetalleActivity.class);
            intent.putExtra("ID_MATERIA", materiaActual.id);
            intent.putExtra("NOMBRE_MATERIA", materiaActual.nombre);
            context.startActivity(intent);
        });

        // MANTENER PRESIONADO (LONG CLICK): Editar o Eliminar
        holder.itemView.setOnLongClickListener(v -> {
            String[] opciones = {"✏️ Editar Nombre", "🗑️ Eliminar Materia"};
            new AlertDialog.Builder(context).setTitle("Opciones").setItems(opciones, (dialog, which) -> {
                if (which == 0) {
                    EditText input = new EditText(context);
                    input.setText(materiaActual.nombre);
                    LinearLayout layout = new LinearLayout(context);
                    layout.setPadding(60, 40, 60, 0);
                    layout.addView(input);
                    new AlertDialog.Builder(context).setTitle("Renombrar Materia").setView(layout).setPositiveButton("Actualizar", (d, w) -> {
                        String nuevoNombre = input.getText().toString().trim();
                        if (!nuevoNombre.isEmpty()) {
                            materiaActual.nombre = nuevoNombre;
                            AppDatabase.escritorBD.execute(() -> AppDatabase.getDatabase(context).materiaDao().actualizarMateria(materiaActual));
                        }
                    }).setNegativeButton("Cancelar", null).show();
                } else if (which == 1) {
                    new AlertDialog.Builder(context).setTitle("¿Eliminar materia?").setMessage("Se borrarán todos sus apuntes. Esto no se puede deshacer.").setPositiveButton("Eliminar", (d, w) -> {
                        AppDatabase.escritorBD.execute(() -> AppDatabase.getDatabase(context).materiaDao().eliminarMateria(materiaActual));
                    }).setNegativeButton("Cancelar", null).show();
                }
            }).show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaMaterias.size();
    }

    public void setMaterias(List<Materia> materias) {
        this.listaMaterias = materias;
        notifyDataSetChanged();
    }

    class MateriaHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        MaterialCardView card; // Lo necesitamos para cambiar el color
        public MateriaHolder(View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreMateria);
            card = itemView.findViewById(R.id.cardMateria);
        }
    }
}