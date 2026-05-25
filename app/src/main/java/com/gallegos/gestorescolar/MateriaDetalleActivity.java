package com.gallegos.gestorescolar;
// DEJA TU LÍNEA DE PACKAGE AQUÍ ARRIBA

// DEJA TU LÍNEA DE PACKAGE AQUÍ ARRIBA

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MateriaDetalleActivity extends AppCompatActivity {

    private AppDatabase bd;
    private RecursoAdapter adapter;
    private int idMateriaActual;
    private LinearLayout layoutEmptyState; // NUEVO
    private TextView tvEmptyState; // NUEVO

    private ActivityResultLauncher<Intent> exploradorArchivos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_materia_detalle);

        String nombreMateria = getIntent().getStringExtra("NOMBRE_MATERIA");
        idMateriaActual = getIntent().getIntExtra("ID_MATERIA", -1);

        TextView tvTitulo = findViewById(R.id.tvTituloMateriaDetalle);
        if (nombreMateria != null) tvTitulo.setText(nombreMateria);

        layoutEmptyState = findViewById(R.id.layoutEmptyStateDetalle); // NUEVO
        tvEmptyState = findViewById(R.id.tvEmptyStateDetalle); // NUEVO

        bd = AppDatabase.getDatabase(this);

        RecyclerView rv = findViewById(R.id.rvRecursos);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecursoAdapter();
        rv.setAdapter(adapter);

        bd.recursoDao().obtenerRecursosPorMateria(idMateriaActual).observe(this, recursos -> {
            adapter.setRecursos(recursos);

            // LÓGICA EMPTY STATE DE RECURSOS
            if (recursos == null || recursos.isEmpty()) {
                layoutEmptyState.setVisibility(View.VISIBLE);
                rv.setVisibility(View.GONE);
                tvEmptyState.setText("¡Nada por aquí en " + nombreMateria + "!\nAgrega PDFs, links o notas.");
            } else {
                layoutEmptyState.setVisibility(View.GONE);
                rv.setVisibility(View.VISIBLE);
            }
        });

        com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton fab = findViewById(R.id.fabAgregarRecurso);        fab.setOnClickListener(v -> mostrarMenuOpciones());

        exploradorArchivos = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uriArchivo = result.getData().getData();
                        if (uriArchivo != null) {
                            getContentResolver().takePersistableUriPermission(uriArchivo, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                            pedirTituloParaArchivo(uriArchivo.toString());
                        }
                    }
                }
        );
    }

    private void mostrarMenuOpciones() {
        // ¡Agregamos la opción 4: Tarea Pendiente!
        String[] opciones = {"📝 Agregar Nota", "🔗 Agregar Link", "📁 Subir Archivo", "📌 Asignar Tarea Pendiente"};

        new AlertDialog.Builder(this).setTitle("¿Qué deseas agregar?").setItems(opciones, (dialog, which) -> {
            if (which == 0) mostrarDialogoCrear("NOTA", "Escribe tu apunte aquí...");
            else if (which == 1) mostrarDialogoCrear("LINK", "Pega el enlace (https://...)");
            else if (which == 2) abrirExploradorDeArchivos();
            else if (which == 3) mostrarDialogoCrear("TAREA_PENDIENTE", "Detalle de la tarea...");
        }).show();
    }

    private void abrirExploradorDeArchivos() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        String[] tiposPermitidos = {"application/pdf", "image/jpeg", "image/png"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, tiposPermitidos);
        exploradorArchivos.launch(intent);
    }

    private void pedirTituloParaArchivo(String rutaArchivo) {
        EditText inputTitulo = new EditText(this);
        inputTitulo.setHint("Ej: Práctica 1 - Redes");
        LinearLayout layout = new LinearLayout(this);
        layout.setPadding(60, 40, 60, 0);
        layout.addView(inputTitulo);
        new AlertDialog.Builder(this).setTitle("Nombrar este archivo").setView(layout).setPositiveButton("Guardar", (dialog, which) -> {
            String titulo = inputTitulo.getText().toString().trim();
            if (!titulo.isEmpty()) {
                AppDatabase.escritorBD.execute(() -> bd.recursoDao().insertarRecurso(new Recurso(idMateriaActual, "ARCHIVO", titulo, rutaArchivo)));
            }
        }).setNegativeButton("Cancelar", null).show();
    }

    private void mostrarDialogoCrear(String tipo, String hintContenido) {
        View view = getLayoutInflater().inflate(R.layout.dialog_crear, null);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        com.google.android.material.textfield.TextInputEditText etTitulo = view.findViewById(R.id.etTituloCustom);
        com.google.android.material.textfield.TextInputEditText etContenido = view.findViewById(R.id.etContenidoCustom);
        tvTitle.setText("Nuevo " + tipo);
        etContenido.setHint(hintContenido);
        new AlertDialog.Builder(this).setView(view).setPositiveButton("Guardar", (dialog, which) -> {
            String titulo = etTitulo.getText().toString().trim();
            String contenido = etContenido.getText().toString().trim();
            if (!titulo.isEmpty() && !contenido.isEmpty()) {
                AppDatabase.escritorBD.execute(() -> bd.recursoDao().insertarRecurso(new Recurso(idMateriaActual, tipo, titulo, contenido)));
            }
        }).setNegativeButton("Cancelar", null).show();
    }
}