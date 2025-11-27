package com.luzpaez.growplant.vista.adaptadores;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Planta;

import java.util.List;

public class PlantAdapter2 extends RecyclerView.Adapter<PlantAdapter2.PlantViewHolder> {

    private final Context context;
    private final List<Planta> plantList;
    private final OnPlantClickListener listener;

    public interface OnPlantClickListener {
        void onPlantClick(Planta plant);
    }

    public PlantAdapter2(Context context, List<Planta> plantList, OnPlantClickListener listener) {
        this.context = context;
        this.plantList = plantList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_plant2, parent, false);
        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlantViewHolder holder, int position) {
        Planta plant = plantList.get(position);

        holder.tvPlantName.setText(plant.getDescription() != null ? plant.getDescription() : "Sin descripción");

        if (plant.getImage_url() != null && !plant.getImage_url().isEmpty()) {
            new Thread(() -> {
                try {
                    byte[] bytes = android.util.Base64.decode(plant.getImage_url(), android.util.Base64.DEFAULT);
                    android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    holder.ivPlantImage.post(() -> holder.ivPlantImage.setImageBitmap(bitmap));
                } catch (Exception e) {
                    holder.ivPlantImage.post(() -> holder.ivPlantImage.setImageResource(R.drawable.fotodefault));
                }
            }).start();
        } else {
            holder.ivPlantImage.setImageResource(R.drawable.fotodefault);
        }

        holder.itemView.setOnClickListener(v -> listener.onPlantClick(plant));
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    static class PlantViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlantImage;
        TextView tvPlantName;

        public PlantViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPlantImage = itemView.findViewById(R.id.imageViewPlant);
            tvPlantName = itemView.findViewById(R.id.textViewPlantName);
        }
    }
}
