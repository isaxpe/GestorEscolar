package com.gallegos.gestorescolar;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DashboardAdapter extends RecyclerView.Adapter<DashboardAdapter.DashHolder> {

    private List<Recurso> listaTareas = new ArrayList<>();

    @NonNull
    @Override
    public DashHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dashboard_tarea, parent, false);
        return new DashHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DashHolder holder, int position) {
        Recurso tareaActual = listaTareas.get(position);
        holder.tvTitulo.setText(tareaActual.titulo);

        // Si mantienes presionado, marcas la tarea como "Completada" (Se elimina de pendientes)
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("¿Completar Tarea?")
                    .setMessage("¡Excelente trabajo! La tarea se marcará como terminada.")
                    .setPositiveButton("¡Hecho!", (dialog, which) -> {
                        AppDatabase.escritorBD.execute(() -> {
                            AppDatabase.getDatabase(v.getContext()).recursoDao().eliminarRecurso(tareaActual);
                        });
                        Toast.makeText(v.getContext(), "¡Tarea Completada!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() { return listaTareas.size(); }

    public void setTareas(List<Recurso> tareas) {
        this.listaTareas = tareas;
        notifyDataSetChanged();
    }

    class DashHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo;
        public DashHolder(View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloTareaDash);
        }
    }
}