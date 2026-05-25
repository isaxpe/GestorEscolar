package com.gallegos.gestorescolar;

// DEJA TU LÍNEA DE PACKAGE AQUÍ ARRIBA

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class RecursoAdapter extends RecyclerView.Adapter<RecursoAdapter.RecursoHolder> {

    private List<Recurso> listaRecursos = new ArrayList<>();

    @NonNull
    @Override
    public RecursoHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recurso, parent, false);
        return new RecursoHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecursoHolder holder, int position) {
        Recurso actual = listaRecursos.get(position);

        holder.tvTitulo.setText(actual.titulo);
        holder.tvContenido.setText(actual.contenido);

        // Icono según el tipo de archivo
        if (actual.tipo.equals("LINK")) {
            holder.icono.setImageResource(android.R.drawable.ic_menu_search);
        } else if (actual.tipo.equals("ARCHIVO")) {
            holder.icono.setImageResource(android.R.drawable.ic_menu_gallery);
        } else {
            holder.icono.setImageResource(android.R.drawable.ic_menu_edit);
        }

        // ACCIÓN AL TOCAR LA TARJETA
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();

            if (actual.tipo.equals("NOTA")) {

                // Abre el panel deslizable moderno
                BottomSheetDialog bottomSheet = new BottomSheetDialog(context);
                View bottomSheetView = LayoutInflater.from(context).inflate(R.layout.dialog_ver_nota, null);
                bottomSheet.setContentView(bottomSheetView);

                TextView tvTit = bottomSheetView.findViewById(R.id.tvTituloBottomSheet);
                TextView tvCont = bottomSheetView.findViewById(R.id.tvContenidoBottomSheet);
                MaterialButton btnCompartir = bottomSheetView.findViewById(R.id.btnCompartirNota);

                tvTit.setText(actual.titulo);
                tvCont.setText(actual.contenido);

                // Acción de Compartir
                btnCompartir.setOnClickListener(btnView -> {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, actual.titulo);
                    String textoACompartir = "📖 *" + actual.titulo + "*\n\n" + actual.contenido + "\n\n_— Apunte gestionado en Gestor Escolar_";
                    shareIntent.putExtra(Intent.EXTRA_TEXT, textoACompartir);
                    context.startActivity(Intent.createChooser(shareIntent, "Enviar apunte vía..."));
                });

                bottomSheet.show();

            } else if (actual.tipo.equals("LINK")) {

                // Abre el navegador de internet
                try {
                    Uri uriUrl = Uri.parse(actual.contenido);
                    Intent navegadorIntent = new Intent(Intent.ACTION_VIEW, uriUrl);
                    context.startActivity(navegadorIntent);
                } catch (Exception e) {
                    Toast.makeText(context, "El enlace no es válido", Toast.LENGTH_SHORT).show();
                }

            } else if (actual.tipo.equals("ARCHIVO")) {

                // Abre el PDF o Foto
                try {
                    Uri uriArchivo = Uri.parse(actual.contenido);
                    Intent visorIntent = new Intent(Intent.ACTION_VIEW);
                    visorIntent.setData(uriArchivo);
                    visorIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    context.startActivity(visorIntent);
                } catch (Exception e) {
                    Toast.makeText(context, "No tienes una app para abrir este archivo", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaRecursos.size();
    }

    public void setRecursos(List<Recurso> recursos) {
        this.listaRecursos = recursos;
        notifyDataSetChanged();
    }

    class RecursoHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvContenido;
        ImageView icono;

        public RecursoHolder(View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvTituloRecurso);
            tvContenido = itemView.findViewById(R.id.tvContenidoRecurso);
            icono = itemView.findViewById(R.id.iconoRecurso);
        }
    }
}