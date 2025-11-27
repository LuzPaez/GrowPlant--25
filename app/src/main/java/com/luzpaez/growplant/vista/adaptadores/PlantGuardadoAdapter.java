package com.luzpaez.growplant.vista.adaptadores;

import android.content.Context;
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

import com.google.android.material.button.MaterialButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Planta;
import java.util.List;

import io.noties.markwon.Markwon;

public class PlantGuardadoAdapter extends RecyclerView.Adapter<PlantGuardadoAdapter.ViewHolder> {

    private final Context context;
    private final List<Planta> plantas;

    public PlantGuardadoAdapter(Context context, List<Planta> plantas) {
        this.context = context;
        this.plantas = plantas;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(context)
                .inflate(R.layout.item_plant_guardada, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Planta planta = plantas.get(position);
        holder.txtName.setText(planta.getName());
        Markwon markwon = Markwon.create(context);
        markwon.setMarkdown(holder.txtInfoIA, planta.getInfoIA());

        // Decodificar imagen Base64
        if (planta.getImage_url() != null && !planta.getImage_url().isEmpty()) {
            try {
                byte[] imageBytes = Base64.decode(planta.getImage_url(), Base64.DEFAULT);
                Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                holder.imgPlant.setImageBitmap(decodedImage);
            } catch (Exception e) {
                holder.imgPlant.setImageResource(R.drawable.fotodefault);
            }
        } else {
            holder.imgPlant.setImageResource(R.drawable.fotodefault);
        }
    }

    @Override
    public int getItemCount() {
        return plantas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtInfoIA;
        ImageView imgPlant;
        MaterialButton btnToggleIAInfo; // <-- declarar aquí

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtPlantNameGuardada);
            txtInfoIA = itemView.findViewById(R.id.txtInfoIAGuardada);
            imgPlant = itemView.findViewById(R.id.imgPlantGuardada);
            btnToggleIAInfo = itemView.findViewById(R.id.btnToggleIAInfo); // <-- vincular aquí

            // Listener de expand/collapse
            btnToggleIAInfo.setOnClickListener(v -> {
                if (txtInfoIA.getVisibility() == View.GONE) {
                    txtInfoIA.setVisibility(View.VISIBLE);
                    btnToggleIAInfo.setText("Ocultar información IA");
                } else {
                    txtInfoIA.setVisibility(View.GONE);
                    btnToggleIAInfo.setText("Mostrar información IA");
                }
            });
        }
    }

}
