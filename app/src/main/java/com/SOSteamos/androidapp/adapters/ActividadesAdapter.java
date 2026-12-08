package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.SOSteamos.androidapp.databinding.ItemActividadIndividualBinding;
import com.SOSteamos.androidapp.models.ActividadIndividual;

import java.util.List;

/**
 * Adaptador para mostrar la lista de actividades individuales de un integrante.
 */
public class ActividadesAdapter extends RecyclerView.Adapter<ActividadesAdapter.ActividadViewHolder> {

    private final List<ActividadIndividual> lista;

    public ActividadesAdapter(List<ActividadIndividual> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ActividadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemActividadIndividualBinding binding = ItemActividadIndividualBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ActividadViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ActividadViewHolder holder, int position) {
        ActividadIndividual actividad = lista.get(position);
        holder.bind(actividad);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class ActividadViewHolder extends RecyclerView.ViewHolder {
        private final ItemActividadIndividualBinding binding;

        public ActividadViewHolder(ItemActividadIndividualBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ActividadIndividual actividad) {
            binding.tvTituloActividad.setText(actividad.getTitulo());
            binding.tvDescripcionActividad.setText(actividad.getDescripcion());
            binding.tvFechaActividad.setText("Fecha: " + actividad.getFecha());
            binding.tvEstadoActividad.setText(actividad.getEstado());

            // Color dinámico del badge de estado
            String estado = actividad.getEstado();
            int colorEstado;
            if (estado.contains("Completada") || estado.contains("Aprobada")) {
                colorEstado = 0xFFA4D007; // steam_online_green
            } else if (estado.contains("Revisión") || estado.contains("Pendiente")) {
                colorEstado = 0xFF66C0F4; // steam_cyan_accent
            } else {
                colorEstado = 0xFF8F98A0; // steam_text_muted
            }
            binding.tvEstadoActividad.setTextColor(colorEstado);
        }

    }
}
