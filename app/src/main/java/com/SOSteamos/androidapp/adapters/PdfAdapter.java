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
import com.SOSteamos.androidapp.databinding.ItemPdfBinding;
import com.SOSteamos.androidapp.models.PdfDocument;

import java.util.List;

/**
 * Adaptador para mostrar la lista de documentos PDF de un integrante.
 */
public class PdfAdapter extends RecyclerView.Adapter<PdfAdapter.PdfViewHolder> {

    public interface OnPdfDeleteListener {
        void onPdfDelete(PdfDocument document);
    }

    private final List<PdfDocument> lista;
    private final boolean canDelete;
    private final OnPdfDeleteListener deleteListener;

    public PdfAdapter(List<PdfDocument> lista, boolean canDelete, OnPdfDeleteListener deleteListener) {
        this.lista = lista;
        this.canDelete = canDelete;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public PdfViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPdfBinding binding = ItemPdfBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new PdfViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PdfViewHolder holder, int position) {
        PdfDocument doc = lista.get(position);
        holder.bind(doc, canDelete, deleteListener);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class PdfViewHolder extends RecyclerView.ViewHolder {
        private final ItemPdfBinding binding;

        public PdfViewHolder(ItemPdfBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(PdfDocument doc, boolean canDelete, OnPdfDeleteListener deleteListener) {
            binding.tvPdfName.setText(doc.getName());
            binding.tvPdfDate.setText("Subido: " + (doc.getUploadDate() != null ? doc.getUploadDate() : "N/A"));

            binding.btnOpenPdf.setOnClickListener(v -> {
                Context context = v.getContext();
                if (doc.getUrl() != null && !doc.getUrl().isEmpty()) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(Uri.parse(doc.getUrl()), "application/pdf");
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        context.startActivity(intent);
                    } catch (Exception e) {
                        // Si no hay visor de PDF nativo, abrir en navegador
                        try {
                            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(doc.getUrl()));
                            context.startActivity(webIntent);
                        } catch (Exception ex) {
                            Toast.makeText(context, "No se pudo abrir el archivo PDF", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

            if (canDelete) {
                binding.btnDeletePdf.setVisibility(View.VISIBLE);
                binding.btnDeletePdf.setOnClickListener(v -> {
                    if (deleteListener != null) {
                        deleteListener.onPdfDelete(doc);
                    }
                });
            } else {
                binding.btnDeletePdf.setVisibility(View.GONE);
            }
        }
    }
}
