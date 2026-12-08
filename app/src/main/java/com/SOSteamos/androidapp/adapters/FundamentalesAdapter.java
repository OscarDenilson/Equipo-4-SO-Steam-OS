package com.SOSteamos.androidapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ItemFundamentalBinding;
import com.SOSteamos.androidapp.models.Fundamental;

import java.util.List;

/**
 * Adaptador para mostrar la lista de Fundamentales del equipo y permitir acciones administrativas.
 */
public class FundamentalesAdapter extends RecyclerView.Adapter<FundamentalesAdapter.FundamentalViewHolder> {

    public interface OnFundamentalActionListener {
        void onViewDetail(Fundamental fundamental);
        void onEdit(Fundamental fundamental);
        void onOpenPdf(Fundamental fundamental);
        void onAttachPdf(Fundamental fundamental);
        void onDelete(Fundamental fundamental);
    }

    private final List<Fundamental> lista;
    private final OnFundamentalActionListener actionListener;

    public FundamentalesAdapter(List<Fundamental> lista, OnFundamentalActionListener actionListener) {
        this.lista = lista;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public FundamentalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFundamentalBinding binding = ItemFundamentalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new FundamentalViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FundamentalViewHolder holder, int position) {
        Fundamental fundamental = lista.get(position);
        holder.bind(fundamental, actionListener);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class FundamentalViewHolder extends RecyclerView.ViewHolder {
        private final ItemFundamentalBinding binding;

        public FundamentalViewHolder(ItemFundamentalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Fundamental fundamental, OnFundamentalActionListener actionListener) {
            binding.tvNumeroFundamental.setText(fundamental.getNumero());
            binding.tvPonderacion.setText("Ponderación: " + fundamental.getPonderacion());
            binding.tvTituloFundamental.setText(fundamental.getTitulo());
            binding.tvDescripcionFundamental.setText(fundamental.getDescripcion());
            binding.tvFechaEntrega.setText("Entrega: " + fundamental.getFechaEntrega());

            // Ocultar texto de estado para que no aparezca "En Desarrollo"
            binding.tvEstadoFundamental.setVisibility(View.GONE);

            // Clic en la tarjeta completa para ver el detalle de la Fundamental
            binding.getRoot().setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onViewDetail(fundamental);
                }
            });

            // Botón explícito "Ver Detalle"
            binding.btnVerDetalleFundamental.setOnClickListener(v -> {
                if (actionListener != null) {
                    actionListener.onViewDetail(fundamental);
                }
            });

            // Archivo PDF adjunto
            boolean hasPdf = fundamental.getPdfUrl() != null && !fundamental.getPdfUrl().isEmpty();
            if (hasPdf) {
                binding.btnVerPdfFundamental.setVisibility(View.VISIBLE);
                binding.tvPdfNameFundamental.setVisibility(View.VISIBLE);
                binding.tvPdfNameFundamental.setText(fundamental.getPdfName() != null ? fundamental.getPdfName() : "archivo.pdf");

                binding.btnVerPdfFundamental.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onOpenPdf(fundamental);
                    }
                });
            } else {
                binding.btnVerPdfFundamental.setVisibility(View.GONE);
                binding.tvPdfNameFundamental.setVisibility(View.GONE);
            }

            // Controles de Administrador: Solo visibles para usuarios Administradores
            boolean isAdmin = FirebaseManager.getInstance().isAdmin();
            if (isAdmin) {
                binding.btnEditarFundamental.setVisibility(View.VISIBLE);
                binding.btnEditarFundamental.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onEdit(fundamental);
                    }
                });

                binding.btnSubirPdfFundamental.setVisibility(View.VISIBLE);
                binding.btnSubirPdfFundamental.setText(hasPdf ? "Cambiar PDF" : "Adjuntar PDF");
                binding.btnSubirPdfFundamental.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onAttachPdf(fundamental);
                    }
                });

                binding.btnEliminarFundamental.setVisibility(View.VISIBLE);
                binding.btnEliminarFundamental.setOnClickListener(v -> {
                    if (actionListener != null) {
                        actionListener.onDelete(fundamental);
                    }
                });
            } else {
                binding.btnEditarFundamental.setVisibility(View.GONE);
                binding.btnEditarFundamental.setOnClickListener(null);
                binding.btnSubirPdfFundamental.setVisibility(View.GONE);
                binding.btnEliminarFundamental.setVisibility(View.GONE);
                binding.btnSubirPdfFundamental.setOnClickListener(null);
                binding.btnEliminarFundamental.setOnClickListener(null);
            }
        }
    }
}
