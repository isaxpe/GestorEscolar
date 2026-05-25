package com.gallegos.gestorescolar;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private AppDatabase bd;
    private MateriaAdapter adapterMaterias;
    private DashboardAdapter adapterDashboard; // NUEVO ADAPTADOR
    private LinearLayout layoutEmptyState;
    private LinearLayout layoutDashboard; // SECCIÓN DASHBOARD

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bd = AppDatabase.getDatabase(this);
        layoutEmptyState = findViewById(R.id.layoutEmptyStateMain);
        layoutDashboard = findViewById(R.id.layoutDashboard);

        // 1. CONFIGURAR LISTA DE MATERIAS
        RecyclerView rvMaterias = findViewById(R.id.rvMaterias);
        rvMaterias.setLayoutManager(new GridLayoutManager(this, 2));
        adapterMaterias = new MateriaAdapter();
        rvMaterias.setAdapter(adapterMaterias);

        // 2. CONFIGURAR DASHBOARD (En Horizontal)
        RecyclerView rvDashboard = findViewById(R.id.rvDashboardTareas);
        rvDashboard.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        adapterDashboard = new DashboardAdapter();
        rvDashboard.setAdapter(adapterDashboard);

        // 3. OBSERVAR MATERIAS
        bd.materiaDao().obtenerTodas().observe(this, materias -> {
            adapterMaterias.setMaterias(materias);
            if (materias == null || materias.isEmpty()) {
                layoutEmptyState.setVisibility(View.VISIBLE);
                rvMaterias.setVisibility(View.GONE);
            } else {
                layoutEmptyState.setVisibility(View.GONE);
                rvMaterias.setVisibility(View.VISIBLE);
            }
        });

        // 4. OBSERVAR TAREAS PENDIENTES
        bd.recursoDao().obtenerTareasPendientes().observe(this, tareas -> {
            adapterDashboard.setTareas(tareas);
            // Si hay tareas urgentes, muestra el Dashboard. Si no, lo oculta.
            if (tareas != null && !tareas.isEmpty()) {
                layoutDashboard.setVisibility(View.VISIBLE);
            } else {
                layoutDashboard.setVisibility(View.GONE);
            }
        });

        // 5. BOTÓN FLOTANTE
        com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton fab = findViewById(R.id.fabAgregarMateria);
        fab.setOnClickListener(v -> mostrarDialogoNuevaMateria());
    }

    private void mostrarDialogoNuevaMateria() {
        EditText input = new EditText(this);
        input.setHint("Ej: Sistemas Operativos");
        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(60, 40, 60, 0);
        layout.addView(input);
        new AlertDialog.Builder(this).setTitle("Nueva Materia").setView(layout).setPositiveButton("Crear", (dialog, which) -> {
            String nombreMateria = input.getText().toString().trim();
            if (!nombreMateria.isEmpty()) {
                AppDatabase.escritorBD.execute(() -> bd.materiaDao().insertarMateria(new Materia(nombreMateria)));
            }
        }).setNegativeButton("Cancelar", null).show();
    }
}