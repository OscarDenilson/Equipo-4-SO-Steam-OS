package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.SOSteamos.androidapp.databinding.ItemReferenciaLibroBinding;
import com.SOSteamos.androidapp.models.LibroReferencia;

import java.util.List;

/**
 * Adaptador para mostrar la lista de referencias bibliográficas
 * de libros de texto en formato APA 7.ª edición.
 */
public class ReferenciasAdapter extends RecyclerView.Adapter<ReferenciasAdapter.ReferenciaViewHolder> {

    public interface OnReferenciaActionListener {
        void onCopiarCita(LibroReferencia libro);
    }

    private final List<LibroReferencia> lista;
    private final OnReferenciaActionListener listener;

    public ReferenciasAdapter(List<LibroReferencia> lista, OnReferenciaActionListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReferenciaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReferenciaLibroBinding binding = ItemReferenciaLibroBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ReferenciaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReferenciaViewHolder holder, int position) {
        holder.bind(lista.get(position));
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    class ReferenciaViewHolder extends RecyclerView.ViewHolder {

        private final ItemReferenciaLibroBinding binding;

        public ReferenciaViewHolder(@NonNull ItemReferenciaLibroBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(LibroReferencia libro) {
            binding.tvTituloLibro.setText(libro.getTitulo());
            binding.tvCategoriaLibro.setText(libro.getCategoria().toUpperCase());
            binding.tvAnioBadge.setText(libro.getAnio());
            binding.tvAutoresEdicionLibro.setText(libro.getAutores() + " • " + libro.getEdicion());
            binding.tvEditorialIsbnLibro.setText(libro.getEditorial() + " • " + libro.getIsbn());
            binding.tvCitaApaLibro.setText(libro.getCitaApa());
            binding.tvAreaAplicacionLibro.setText(libro.getAreaAplicacion());

            binding.btnCopiarCita.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCopiarCita(libro);
                }
            });
        }
    }
}
