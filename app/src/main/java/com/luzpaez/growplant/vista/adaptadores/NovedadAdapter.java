package com.luzpaez.growplant.vista.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import java.util.ArrayList;
import java.util.List;

public class NovedadAdapter extends RecyclerView.Adapter<NovedadAdapter.NovedadViewHolder> {

    private List<Novedad> novedades = new ArrayList<>();

    public void setNovedades(List<Novedad> novedades) {
        this.novedades = novedades;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NovedadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_novedad, parent, false);
        return new NovedadViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NovedadViewHolder holder, int position) {
        Novedad novedad = novedades.get(position);
        holder.tvMensaje.setText(novedad.getMensaje());
        holder.tvFecha.setText(novedad.getFecha());

        // Iconos según tipo
        switch (novedad.getTipo()) {
            case "planta": holder.ivIcono.setImageResource(R.drawable.ic_edit); break;
            case "tarea": holder.ivIcono.setImageResource(R.drawable.fotodefault); break;
            case "insignia": holder.ivIcono.setImageResource(R.drawable.logo); break;
            default: holder.ivIcono.setImageResource(R.drawable.ic_arrow_back); break;
        }

        // Indicador de nuevo
        //holder.ivNuevo.setVisibility(novedad.isVisto() ? View.GONE : View.VISIBLE);
    }

    @Override
    public int getItemCount() { return novedades.size(); }

    static class NovedadViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcono;
        TextView tvMensaje, tvFecha;

        public NovedadViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcono = itemView.findViewById(R.id.ivIcono);
            tvMensaje = itemView.findViewById(R.id.tvMensaje);
            tvFecha = itemView.findViewById(R.id.tvFecha);
        }
    }
}
