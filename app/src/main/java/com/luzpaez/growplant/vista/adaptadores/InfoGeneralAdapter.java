package com.luzpaez.growplant.vista.adaptadores;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.PlantaGeneral;
import com.luzpaez.growplant.vista.actividades.DetallesPlantaGeneralActivity;

import java.util.List;

public class InfoGeneralAdapter extends RecyclerView.Adapter<InfoGeneralAdapter.ViewHolder> {

    private Context context;
    private List<PlantaGeneral> listaPlantas;

    public InfoGeneralAdapter(Context context, List<PlantaGeneral> listaPlantas) {
        this.context = context;
        this.listaPlantas = listaPlantas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_info_general, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlantaGeneral planta = listaPlantas.get(position);
        holder.tvNombreComun.setText(planta.getNombreComun());
        holder.tvNombreCientifico.setText(planta.getNombreCientifico());
        holder.tvFamilia.setText(planta.getFamilia());

        Glide.with(context)
                .load(planta.getUrlImagen())
                .placeholder(R.drawable.fotodefault)
                .into(holder.ivPlanta);

        holder.btnVerMas.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetallesPlantaGeneralActivity.class);
            intent.putExtra("planta", planta);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaPlantas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPlanta;
        TextView tvNombreComun, tvNombreCientifico, tvFamilia;
        Button btnVerMas;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPlanta = itemView.findViewById(R.id.iv_planta_general);
            tvNombreComun = itemView.findViewById(R.id.tv_nombre_comun);
            tvNombreCientifico = itemView.findViewById(R.id.tv_nombre_cientifico);
            tvFamilia = itemView.findViewById(R.id.tv_familia);
            btnVerMas = itemView.findViewById(R.id.btn_ver_mas);
        }
    }
}
