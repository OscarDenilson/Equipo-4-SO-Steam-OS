package com.SOSteamos.androidapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.SOSteamos.androidapp.R;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ItemIntegranteTablaBinding;
import com.SOSteamos.androidapp.models.Integrante;

import java.util.List;

/**
 * Adaptador para mostrar la tabla de integrantes con sus 4 columnas y acciones según permisos.
 */
public class IntegrantesAdapter extends RecyclerView.Adapter<IntegrantesAdapter.IntegranteViewHolder> {

    public interface OnIntegranteClickListener {
        void onIntegranteClick(Integrante integrante);
    }

    public interface OnIntegranteActionListener {
        void onEdit(Integrante integrante);
        void onDelete(Integrante integrante);
        void onChangePercentage(Integrante integrante);
    }

    private final List<Integrante> lista;
    private final OnIntegranteClickListener clickListener;
    private final OnIntegranteActionListener actionListener;

    public IntegrantesAdapter(List<Integrante> lista,
                              OnIntegranteClickListener clickListener,
                              OnIntegranteActionListener actionListener) {
        this.lista = lista;
        this.clickListener = clickListener;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public IntegranteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemIntegranteTablaBinding binding = ItemIntegranteTablaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new IntegranteViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull IntegranteViewHolder holder, int position) {
        Integrante integrante = lista.get(position);
        holder.bind(integrante, clickListener, actionListener);
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class IntegranteViewHolder extends RecyclerView.ViewHolder {
        private final ItemIntegranteTablaBinding binding;

        public IntegranteViewHolder(ItemIntegranteTablaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Integrante integrante,
                         OnIntegranteClickListener clickListener,
                         OnIntegranteActionListener actionListener) {
            // Columna 1: Fotografía (Glide o recurso local)
            if (integrante.getPhotoUrl() != null && !integrante.getPhotoUrl().isEmpty()) {
                Glide.with(binding.ivFoto.getContext())
                        .load(integrante.getPhotoUrl())
                        .placeholder(R.drawable.ic_avatar_default)
                        .error(R.drawable.ic_avatar_default)
                        .circleCrop()
                        .into(binding.ivFoto);
            } else if (integrante.getAvatarResId() != 0) {
                binding.ivFoto.setImageResource(integrante.getAvatarResId());
            } else {
                binding.ivFoto.setImageResource(R.drawable.ic_avatar_default);
            }

            // Columna 2: Nombre y Rol
            binding.tvNombre.setText(integrante.getNombre());
            binding.tvRol.setText(integrante.getRol() != null && !integrante.getRol().isEmpty() ? integrante.getRol() : "Miembro del Equipo");

            // Columna 3: Matrícula
            binding.tvMatricula.setText(integrante.getMatricula());

            // Columna 4: Porcentaje de participación
            int porcentaje = integrante.getPorcentajeParticipacion();
            if (porcentaje <= 100) {
                binding.tvPorcentaje.setText(porcentaje + "%");
                binding.tvPorcentaje.setTextColor(0xFFA4D007); // steam_online_green
                binding.miniProgressBase.setMax(100);
                binding.miniProgressBase.setProgress(Math.max(0, porcentaje));
                binding.miniProgressExtra.setVisibility(View.GONE);
            } else {
                int extra = porcentaje - 100;
                binding.tvPorcentaje.setText(porcentaje + "%");
                binding.tvPorcentaje.setTextColor(0xFF66C0F4); // steam_cyan_accent
                binding.miniProgressBase.setMax(100);
                binding.miniProgressBase.setProgress(100); // Base 100% llena en verde
                binding.miniProgressExtra.setVisibility(View.VISIBLE);
                binding.miniProgressExtra.setMax(100);
                binding.miniProgressExtra.setProgress(Math.min(100, extra)); // Extra en azul
            }

            // Clic general en la fila para ver detalles
            binding.cardRow.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onIntegranteClick(integrante);
                }
            });

            // Permisos: admin puede todo; el dueño puede editar y eliminar su sección
            FirebaseManager fm = FirebaseManager.getInstance();
            boolean isAdmin = fm.isAdmin();
            boolean isOwner = fm.isOwner(integrante.getUid());
            boolean canEditOrDelete = isAdmin || isOwner;

            if (canEditOrDelete) {
                binding.layoutBotonesAccion.setVisibility(View.VISIBLE);

                // Botón Editar: dueño o admin
                binding.btnEditar.setVisibility(View.VISIBLE);
                binding.btnEditar.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onEdit(integrante);
                });

                // Botón Eliminar: dueño o admin
                binding.btnEliminar.setVisibility(View.VISIBLE);
                binding.btnEliminar.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onDelete(integrante);
                });

                // Botón Porcentaje: solo admin
                if (isAdmin) {
                    binding.btnModificarPorcentaje.setVisibility(View.VISIBLE);
                    binding.btnModificarPorcentaje.setOnClickListener(v -> {
                        if (actionListener != null) actionListener.onChangePercentage(integrante);
                    });
                } else {
                    binding.btnModificarPorcentaje.setVisibility(View.GONE);
                    binding.btnModificarPorcentaje.setOnClickListener(null);
                }
            } else {
                binding.layoutBotonesAccion.setVisibility(View.GONE);
                binding.btnEditar.setVisibility(View.GONE);
                binding.btnEliminar.setVisibility(View.GONE);
                binding.btnModificarPorcentaje.setVisibility(View.GONE);
                binding.btnEditar.setOnClickListener(null);
                binding.btnEliminar.setOnClickListener(null);
                binding.btnModificarPorcentaje.setOnClickListener(null);
            }
        }
    }
}
