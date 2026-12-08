package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.SOSteamos.androidapp.databinding.ItemConclusionAManoBinding;
import com.SOSteamos.androidapp.models.ConclusionAMano;

import java.util.List;

/**
 * ConclusionesAManoAdapter: Despliega la lista de conclusiones realizadas a mano
 * y digitalizadas en un documento (PDF o imagen escaneada).
 * Regla de negocio: Cada usuario puede subir como máximo 1 documento.
 */
public class ConclusionesAManoAdapter extends RecyclerView.Adapter<ConclusionesAManoAdapter.ViewHolder> {

    public interface OnConclusionAManoActionListener {
        void onOpenDocument(ConclusionAMano item);
        void onEditOrReplace(ConclusionAMano item);
        void onDelete(ConclusionAMano item);
    }

    private final List<ConclusionAMano> lista;
    private final OnConclusionAManoActionListener listener;

    public ConclusionesAManoAdapter(List<ConclusionAMano> lista, OnConclusionAManoActionListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemConclusionAManoBinding binding = ItemConclusionAManoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        private final ItemConclusionAManoBinding binding;

        public ViewHolder(@NonNull ItemConclusionAManoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ConclusionAMano item) {
            binding.tvNombreConclusionMano.setText(item.getNombre() != null ? item.getNombre() : "Usuario de la Brigada");
            binding.tvRolConclusionMano.setText(item.getMatriculaORol() != null ? item.getMatriculaORol() : "Estudiante FIME");
            binding.tvFechaConclusionMano.setText(item.getFecha() != null ? item.getFecha() : "Octubre 2026");

            String obs = item.getObservaciones();
            if (obs != null && !obs.trim().isEmpty()) {
                binding.tvObservacionesConclusionMano.setText(obs);
                binding.tvObservacionesConclusionMano.setVisibility(View.VISIBLE);
            } else {
                binding.tvObservacionesConclusionMano.setText("Documento escaneado de conclusión individual a mano.");
                binding.tvObservacionesConclusionMano.setVisibility(View.VISIBLE);
            }

            String docNombre = item.getDocumentoNombre();
            binding.tvDocumentoNombre.setText(docNombre != null && !docNombre.isEmpty() ? docNombre : "Conclusion_Manuscrita.pdf");

            boolean canModify = com.SOSteamos.androidapp.data.FirebaseManager.getInstance().canModifyConclusionAMano(item);
            binding.btnEditarConclusionMano.setVisibility(canModify ? View.VISIBLE : View.GONE);
            binding.btnEliminarConclusionMano.setVisibility(canModify ? View.VISIBLE : View.GONE);

            binding.btnAbrirDocumento.setOnClickListener(v -> {
                if (listener != null) listener.onOpenDocument(item);
            });

            binding.btnEditarConclusionMano.setOnClickListener(v -> {
                if (canModify && listener != null) listener.onEditOrReplace(item);
            });

            binding.btnEliminarConclusionMano.setOnClickListener(v -> {
                if (canModify && listener != null) listener.onDelete(item);
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onOpenDocument(item);
            });
        }
    }
}
