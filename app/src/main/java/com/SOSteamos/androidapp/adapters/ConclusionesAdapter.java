package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ItemConclusionPersonalBinding;
import com.SOSteamos.androidapp.models.ConclusionPersonal;

import java.util.List;

/**
 * ConclusionesAdapter: Despliega la lista de conclusiones personales
 * individuales cargadas por cada integrante del equipo o usuario.
 */
public class ConclusionesAdapter extends RecyclerView.Adapter<ConclusionesAdapter.ConclusionViewHolder> {

    public interface OnConclusionActionListener {
        void onEdit(ConclusionPersonal item);
        void onDelete(ConclusionPersonal item);
    }

    private final List<ConclusionPersonal> lista;
    private final OnConclusionActionListener listener;

    public ConclusionesAdapter(List<ConclusionPersonal> lista, OnConclusionActionListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ConclusionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemConclusionPersonalBinding binding = ItemConclusionPersonalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ConclusionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ConclusionViewHolder holder, int position) {
        holder.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    class ConclusionViewHolder extends RecyclerView.ViewHolder {

        private final ItemConclusionPersonalBinding binding;

        public ConclusionViewHolder(@NonNull ItemConclusionPersonalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ConclusionPersonal item) {
            binding.tvNombreConclusion.setText(item.getNombre() != null ? item.getNombre() : "Integrante");
            binding.tvRolConclusion.setText(item.getRolOMatricula() != null ? item.getRolOMatricula() : "Estudiante FIME");
            binding.tvFechaConclusion.setText(item.getFecha() != null ? item.getFecha() : "Octubre 2026");
            binding.tvTextoConclusion.setText(item.getTexto() != null ? item.getTexto() : "");

            // Control de permisos: solo administradores o el autor pueden editar/eliminar
            boolean canModify = FirebaseManager.getInstance().canModifyConclusionPersonal(item);
            binding.layoutAccionesConclusion.setVisibility(canModify ? View.VISIBLE : View.GONE);
            binding.btnEditarConclusion.setVisibility(canModify ? View.VISIBLE : View.GONE);
            binding.btnEliminarConclusion.setVisibility(canModify ? View.VISIBLE : View.GONE);

            binding.btnEditarConclusion.setOnClickListener(v -> {
                if (canModify && listener != null) listener.onEdit(item);
            });
            binding.btnEliminarConclusion.setOnClickListener(v -> {
                if (canModify && listener != null) listener.onDelete(item);
            });

            // Al hacer clic en la tarjeta solo se abre edición si tiene permisos
            binding.getRoot().setOnClickListener(v -> {
                if (canModify && listener != null) listener.onEdit(item);
            });
        }
    }
}
