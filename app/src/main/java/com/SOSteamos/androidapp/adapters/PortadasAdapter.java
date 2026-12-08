package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.SOSteamos.androidapp.R;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ItemPortadaRevisadaBinding;
import com.SOSteamos.androidapp.models.PortadaRevisada;

import java.util.List;

/**
 * PortadasAdapter: Adaptador para mostrar la lista de portadas institucionales
 * y carátulas académicas revisadas y aprobadas, con visualización de archivos.
 */
public class PortadasAdapter extends RecyclerView.Adapter<PortadasAdapter.PortadaViewHolder> {

    public interface OnPortadaActionListener {
        void onViewDetail(PortadaRevisada portada);
        void onEdit(PortadaRevisada portada);
        void onOpenPdf(PortadaRevisada portada);
        void onAttachPdf(PortadaRevisada portada);
        void onDelete(PortadaRevisada portada);
    }

    private final List<PortadaRevisada> portadas;
    private final OnPortadaActionListener listener;

    public PortadasAdapter(List<PortadaRevisada> portadas, OnPortadaActionListener listener) {
        this.portadas = portadas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PortadaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPortadaRevisadaBinding binding = ItemPortadaRevisadaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PortadaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PortadaViewHolder holder, int position) {
        holder.bind(portadas.get(position));
    }

    @Override
    public int getItemCount() {
        return portadas != null ? portadas.size() : 0;
    }

    class PortadaViewHolder extends RecyclerView.ViewHolder {

        private final ItemPortadaRevisadaBinding binding;

        public PortadaViewHolder(@NonNull ItemPortadaRevisadaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(PortadaRevisada portada) {
            binding.tvTituloPortada.setText(portada.getTitulo() != null ? portada.getTitulo() : "Portada Sin Título");

            if (portada.getCalificacion() != null && !portada.getCalificacion().trim().isEmpty()) {
                binding.tvBadgeCalificacion.setText(portada.getCalificacion());
                binding.tvBadgeCalificacion.setVisibility(View.VISIBLE);
            } else {
                binding.tvBadgeCalificacion.setText("APROBADA");
                binding.tvBadgeCalificacion.setVisibility(View.VISIBLE);
            }

            if (portada.getActividadAsociada() != null && !portada.getActividadAsociada().trim().isEmpty()) {
                binding.tvActividadPortada.setText("Actividad: " + portada.getActividadAsociada());
                binding.tvActividadPortada.setVisibility(View.VISIBLE);
            } else {
                binding.tvActividadPortada.setVisibility(View.GONE);
            }

            String fecha = (portada.getFechaRevision() != null && !portada.getFechaRevision().trim().isEmpty())
                    ? "Revisión: " + portada.getFechaRevision()
                    : "Revisión: Fecha no registrada";
            binding.tvFechaRevisionPortada.setText(fecha);

            String revisor = (portada.getRevisor() != null && !portada.getRevisor().trim().isEmpty())
                    ? "Revisor: " + portada.getRevisor()
                    : "Revisor: Docente Titular";
            binding.tvRevisorPortada.setText(revisor);

            if (portada.getObservaciones() != null && !portada.getObservaciones().trim().isEmpty()) {
                binding.tvObservacionesPortada.setText(portada.getObservaciones());
                binding.tvObservacionesPortada.setVisibility(View.VISIBLE);
            } else {
                binding.tvObservacionesPortada.setVisibility(View.GONE);
            }

            // Estado y Previsualización del archivo cargado (PDF / Imagen)
            boolean hasFile = portada.getPdfUrl() != null && !portada.getPdfUrl().trim().isEmpty();
            if (hasFile) {
                String fileUrl = portada.getPdfUrl();
                String fileName = portada.getPdfNombre() != null ? portada.getPdfNombre().toLowerCase() : "";
                boolean isImage = fileName.endsWith(".png") || fileName.endsWith(".jpg")
                        || fileName.endsWith(".jpeg") || fileName.endsWith(".webp")
                        || fileUrl.contains(".png") || fileUrl.contains(".jpg")
                        || fileUrl.contains(".jpeg") || fileUrl.contains(".webp");

                if (isImage) {
                    binding.cardThumbnailPortada.setVisibility(View.VISIBLE);
                    binding.tvThumbnailBadge.setText("PORTADA OFICIAL: " + (portada.getPdfNombre() != null ? portada.getPdfNombre() : "IMAGEN CARGADA"));
                    Glide.with(binding.getRoot().getContext())
                            .load(fileUrl)
                            .centerCrop()
                            .into(binding.ivPortadaThumbnail);

                    binding.cardThumbnailPortada.setOnClickListener(v -> {
                        if (listener != null) listener.onOpenPdf(portada);
                    });
                } else {
                    binding.cardThumbnailPortada.setVisibility(View.GONE);
                }

                binding.layoutEstadoPdfPortada.setVisibility(View.VISIBLE);
                binding.ivIconoPdfPortada.setImageResource(isImage ? R.drawable.ic_verified_24dp : R.drawable.ic_picture_as_pdf_24dp);
                binding.ivIconoPdfPortada.setColorFilter(binding.getRoot().getContext().getResources().getColor(R.color.steam_online_green));
                binding.tvEstadoPdfPortada.setText(portada.getPdfNombre() != null ? portada.getPdfNombre() : "Documento de Portada cargado y disponible");
                binding.tvEstadoPdfPortada.setTextColor(binding.getRoot().getContext().getResources().getColor(R.color.steam_online_green));
                binding.btnAbrirPdfPortada.setVisibility(View.VISIBLE);
                binding.btnAbrirPdfPortada.setText(isImage ? "Ver Imagen" : "Ver Portada");
            } else {
                binding.cardThumbnailPortada.setVisibility(View.GONE);
                binding.layoutEstadoPdfPortada.setVisibility(View.VISIBLE);
                binding.ivIconoPdfPortada.setImageResource(R.drawable.ic_pending_24dp);
                binding.ivIconoPdfPortada.setColorFilter(binding.getRoot().getContext().getResources().getColor(R.color.steam_cyan_accent));
                binding.tvEstadoPdfPortada.setText(R.string.msg_sin_pdf_portada);
                binding.tvEstadoPdfPortada.setTextColor(binding.getRoot().getContext().getResources().getColor(R.color.steam_text_muted));
                binding.btnAbrirPdfPortada.setVisibility(View.GONE);
            }

            // Controles de Administrador
            boolean isAdmin = FirebaseManager.getInstance().isAdmin();
            binding.btnEditarPortada.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
            binding.btnEditarPortada.setOnClickListener(v -> {
                if (listener != null) listener.onEdit(portada);
            });
            binding.btnAdjuntarPdfPortada.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
            binding.btnEliminarPortada.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

            // Listeners
            binding.btnVerDetallePortada.setOnClickListener(v -> {
                if (listener != null) listener.onViewDetail(portada);
            });
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) listener.onViewDetail(portada);
            });

            binding.btnAbrirPdfPortada.setOnClickListener(v -> {
                if (listener != null) listener.onOpenPdf(portada);
            });

            binding.btnAdjuntarPdfPortada.setOnClickListener(v -> {
                if (listener != null) listener.onAttachPdf(portada);
            });

            binding.btnEliminarPortada.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(portada);
            });
        }
    }
}
