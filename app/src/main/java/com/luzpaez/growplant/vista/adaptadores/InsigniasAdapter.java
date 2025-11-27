package com.luzpaez.growplant.vista.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Insignia;
import java.util.List;

public class InsigniasAdapter extends RecyclerView.Adapter<InsigniasAdapter.ViewHolder> {

    private List<Insignia> lista;

    public InsigniasAdapter(List<Insignia> lista) {
        this.lista = lista;
    }

    public void actualizarLista(List<Insignia> nuevaLista) {
        lista.clear();
        lista.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    public void agregarInsignia(Insignia insignia) {
        lista.add(insignia);
        notifyItemInserted(lista.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_insignia, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Insignia i = lista.get(position);
        holder.tvNombre.setText(i.getNombre());
        holder.tvDescripcion.setText(i.getDescripcion());

        String imagenRes = i.getImagenRes();
        if (imagenRes == null || imagenRes.isEmpty()) {
            imagenRes = "fotodefault"; // Nombre del drawable por defecto
        }

        int resId = holder.itemView.getContext()
                .getResources()
                .getIdentifier(imagenRes, "drawable", holder.itemView.getContext().getPackageName());

        holder.imgInsignia.setImageResource(resId != 0 ? resId : R.drawable.fotodefault);
    }


    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion;
        ImageView imgInsignia;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreInsignia);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionInsignia);
            imgInsignia = itemView.findViewById(R.id.imgInsignia);
        }
    }
}
