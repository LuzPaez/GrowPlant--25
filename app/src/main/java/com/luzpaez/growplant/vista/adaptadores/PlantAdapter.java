package com.luzpaez.growplant.vista.adaptadores;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.vista.actividades.DetallesPlantaActivity;

import java.util.ArrayList;
import java.util.List;

public class PlantAdapter extends RecyclerView.Adapter<PlantAdapter.ViewHolder> {

    private final Context context;
    private final List<Planta> originalList;
    private final List<Planta> filteredList;

    public PlantAdapter(Context context, List<Planta> listaPlantas) {
        this.context = context;
        this.originalList = new ArrayList<>(listaPlantas);
        this.filteredList = new ArrayList<>(listaPlantas);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_plant, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Planta planta = filteredList.get(position);

        // Texto seguro
        holder.tvNombre.setText(planta.getName() != null ? planta.getName() : "Sin nombre común");
        holder.tvDescripcion.setText(planta.getDescription() != null ? planta.getDescription() : "Sin descripción");
        holder.tvFecha.setText("Registrada el: " + (planta.getDate() != null ? planta.getDate() : "Sin fecha"));

        // Imagen desde Base64
        if (planta.getImage_url() != null && !planta.getImage_url().isEmpty()) {
            try {
                byte[] imageBytes = Base64.decode(planta.getImage_url(), Base64.DEFAULT);
                Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                holder.ivPlanta.setImageBitmap(decodedImage);
            } catch (Exception e) {
                holder.ivPlanta.setImageResource(R.drawable.fotodefault);
            }
        } else {
            holder.ivPlanta.setImageResource(R.drawable.fotodefault);
        }

        // Click → abrir detalles (solo pasa el ID para evitar crash)
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetallesPlantaActivity.class);
            intent.putExtra("plantaId", planta.getId());
            intent.putExtra("userId", planta.getUserId());
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    // Actualizar lista completa
    public void actualizarLista(List<Planta> nuevasPlantas) {
        originalList.clear();
        originalList.addAll(nuevasPlantas);
        filteredList.clear();
        filteredList.addAll(nuevasPlantas);
        notifyDataSetChanged();
    }

    // Filtrar por nombre o descripción
    public void filtrar(String texto) {
        filteredList.clear();
        if (texto == null || texto.isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String query = texto.toLowerCase();
            for (Planta planta : originalList) {
                if ((planta.getName() != null && planta.getName().toLowerCase().contains(query)) ||
                        (planta.getDescription() != null && planta.getDescription().toLowerCase().contains(query))) {
                    filteredList.add(planta);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlanta;
        TextView tvNombre, tvDescripcion, tvFecha;

        ViewHolder(View itemView) {
            super(itemView);
            ivPlanta = itemView.findViewById(R.id.iv_planta);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvDescripcion = itemView.findViewById(R.id.tv_descripcion);
            tvFecha = itemView.findViewById(R.id.tv_fecha);
        }
    }
}
