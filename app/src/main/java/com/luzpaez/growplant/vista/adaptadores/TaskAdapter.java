package com.luzpaez.growplant.vista.adaptadores;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final Context context;
    private final List<Task> tasks;
    private final OnTaskCheckChangeListener listener;

    public interface OnTaskCheckChangeListener {
        void onTaskCheckChange(Task task, boolean isChecked);
    }

    public TaskAdapter(Context context, List<Task> tasks, OnTaskCheckChangeListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recordatorio, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(tasks.get(position));
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    /** Actualiza una tarea existente en la lista */
    public void actualizarTask(Task task) {
        for (int i = 0; i < tasks.size(); i++) {
            if (task.getId() != null && task.getId().equals(tasks.get(i).getId())) {
                tasks.set(i, task);
                notifyItemChanged(i);
                break;
            }
        }
    }

    /** Elimina una tarea de la lista usando solo el ID */
    public void removeTask(String taskId) {
        if (taskId == null) return;

        for (int i = 0; i < tasks.size(); i++) {
            if (taskId.equals(tasks.get(i).getId())) {
                tasks.remove(i);
                notifyItemRemoved(i);
                break;
            }
        }
    }

    /** Agrega una nueva tarea */
    public void addTask(Task task) {
        tasks.add(task);
        notifyItemInserted(tasks.size() - 1);
    }

    /** Devuelve la lista de tareas */
    public List<Task> getTasks() {
        return tasks;
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvDescripcionTarea, tvFechaFinalizacion;
        ImageView imgRecordatorio;
        CheckBox checkTareaCompletada;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDescripcionTarea = itemView.findViewById(R.id.tvDescripcionTarea);
            tvFechaFinalizacion = itemView.findViewById(R.id.tvFechaFinalizacion);
            imgRecordatorio = itemView.findViewById(R.id.imgRecordatorio);
            checkTareaCompletada = itemView.findViewById(R.id.checkTareaCompletada);

            checkTareaCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Task task = tasks.get(position);
                    listener.onTaskCheckChange(task, isChecked);
                }
            });
        }

        void bind(Task task) {
            tvDescripcionTarea.setText(task.getTaskDescription());
            tvFechaFinalizacion.setText(task.getDueDate());
            checkTareaCompletada.setOnCheckedChangeListener(null);
            checkTareaCompletada.setChecked(task.isCompleted());

            checkTareaCompletada.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onTaskCheckChange(task, isChecked);
                }
            });

            if (task.getImageUrl() != null && !task.getImageUrl().isEmpty()) {
                try {
                    byte[] bytes = Base64.decode(task.getImageUrl(), Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    imgRecordatorio.setImageBitmap(bitmap);
                } catch (Exception e) {
                    imgRecordatorio.setImageResource(R.drawable.fotodefault);
                }
            } else {
                imgRecordatorio.setImageResource(R.drawable.fotodefault);
            }
        }

    }
}
