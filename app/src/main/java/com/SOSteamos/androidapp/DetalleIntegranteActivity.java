package com.SOSteamos.androidapp;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.SOSteamos.androidapp.adapters.ActividadesAdapter;
import com.SOSteamos.androidapp.adapters.PdfAdapter;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ActivityDetalleIntegranteBinding;
import com.SOSteamos.androidapp.models.ActividadIndividual;
import com.SOSteamos.androidapp.models.Integrante;
import com.SOSteamos.androidapp.models.PdfDocument;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * DetalleIntegranteActivity: Muestra el perfil del integrante, sus documentos PDF
 * (con soporte para subida/borrado por el dueño o admin) y su historial de actividades.
 */
public class DetalleIntegranteActivity extends AppCompatActivity {

    private ActivityDetalleIntegranteBinding binding;
    private Integrante integrante;
    private PdfAdapter pdfAdapter;
    private final List<PdfDocument> pdfList = new ArrayList<>();
    private ListenerRegistration integranteListener;

    private ActivityResultLauncher<String> imagePickerLauncher;
    private ActivityResultLauncher<String> pdfPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityDetalleIntegranteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configurar Toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Obtener datos iniciales del integrante pasados por el Intent
        integrante = (Integrante) getIntent().getSerializableExtra("EXTRA_INTEGRANTE");
        if (integrante == null) {
            finish();
            return;
        }

        setupLaunchers();
        setupPdfRecyclerView();
        cargarDetalles(integrante);
        escucharCambiosFirestore();
    }

    private void setupLaunchers() {
        // Selector de Imagen de Perfil
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        subirFotoPerfil(uri);
                    }
                }
        );

        // Selector de Documentos PDF
        pdfPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        subirPdf(uri);
                    }
                }
        );
    }

    private void setupPdfRecyclerView() {
        boolean canDelete = FirebaseManager.getInstance().isAdmin() ||
                (integrante != null && FirebaseManager.getInstance().isOwner(integrante.getUid()));
        pdfAdapter = new PdfAdapter(pdfList, canDelete, this::confirmarEliminarPdf);
        binding.rvPdfs.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPdfs.setAdapter(pdfAdapter);
    }

    private void escucharCambiosFirestore() {
        String docId = integrante.getId();
        if (docId == null || docId.isEmpty()) return;

        integranteListener = FirebaseFirestore.getInstance()
                .collection("integrantes")
                .document(docId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !snapshot.exists()) return;
                    Integrante actualizado = snapshot.toObject(Integrante.class);
                    if (actualizado != null) {
                        actualizado.setId(snapshot.getId());
                        integrante = actualizado;
                        cargarDetalles(integrante);
                    }
                });
    }

    private void cargarDetalles(Integrante item) {
        binding.toolbar.setTitle(item.getNombre());
        binding.tvNombreIntegrante.setText(item.getNombre());
        binding.tvRolIntegrante.setText(item.getRol() != null && !item.getRol().isEmpty() ? item.getRol() : "Miembro del Equipo");
        binding.tvMatriculaIntegrante.setText(getString(R.string.label_matricula, item.getMatricula()));

        // Participación (cuando tenga 100%, barra llenada en verde; si supera 100%, porcentaje adicional en azul)
        int porcentaje = item.getPorcentajeParticipacion();
        if (porcentaje <= 100) {
            binding.tvParticipacionBadge.setText(porcentaje + "%");
            binding.tvParticipacionBadge.setTextColor(getResources().getColor(R.color.steam_online_green));
            binding.progressParticipacion.setMax(100);
            binding.progressParticipacion.setProgress(Math.max(0, porcentaje));
            binding.progressParticipacionExtra.setVisibility(View.GONE);
            binding.layoutLabelsParticipacion.setVisibility(View.GONE);
        } else {
            int extra = porcentaje - 100;
            binding.tvParticipacionBadge.setText(porcentaje + "% (+" + extra + "% EXTRA)");
            binding.tvParticipacionBadge.setTextColor(getResources().getColor(R.color.steam_cyan_accent));
            binding.progressParticipacion.setMax(100);
            binding.progressParticipacion.setProgress(100); // 100% llenada en verde
            binding.progressParticipacionExtra.setVisibility(View.VISIBLE);
            binding.progressParticipacionExtra.setMax(100);
            binding.progressParticipacionExtra.setProgress(Math.min(100, extra)); // adicional en azul
            binding.layoutLabelsParticipacion.setVisibility(View.VISIBLE);
            binding.tvLabelBase.setText("● Base: 100%");
            binding.tvLabelExtra.setText("● Adicional: +" + extra + "%");
        }

        // Cargar Avatar (Glide con URL o fallback)
        if (item.getPhotoUrl() != null && !item.getPhotoUrl().isEmpty()) {
            Glide.with(this)
                    .load(item.getPhotoUrl())
                    .placeholder(R.drawable.ic_avatar_default)
                    .error(R.drawable.ic_avatar_default)
                    .circleCrop()
                    .into(binding.ivAvatar);
        } else if (item.getAvatarResId() != 0) {
            binding.ivAvatar.setImageResource(item.getAvatarResId());
        } else {
            binding.ivAvatar.setImageResource(R.drawable.ic_avatar_default);
        }

        // Modificaciones permitidas para el dueño de la sección o administradores
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(item.getUid());
        boolean canModify = isAdmin || isOwner;
        binding.btnCambiarFoto.setVisibility(canModify ? View.VISIBLE : View.GONE);
        binding.btnSubirPdf.setVisibility(canModify ? View.VISIBLE : View.GONE);

        if (canModify) {
            binding.btnCambiarFoto.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
            binding.btnSubirPdf.setOnClickListener(v -> pdfPickerLauncher.launch("application/pdf"));
        } else {
            binding.btnCambiarFoto.setOnClickListener(null);
            binding.btnSubirPdf.setOnClickListener(null);
        }

        // Cargar lista de PDFs
        pdfList.clear();
        if (item.getPdfDocuments() != null && !item.getPdfDocuments().isEmpty()) {
            pdfList.addAll(item.getPdfDocuments());
            binding.tvSinPdfs.setVisibility(View.GONE);
            binding.rvPdfs.setVisibility(View.VISIBLE);
        } else {
            binding.tvSinPdfs.setVisibility(View.VISIBLE);
            binding.rvPdfs.setVisibility(View.GONE);
        }
        pdfAdapter.notifyDataSetChanged();

        // Cargar lista de actividades individuales
        List<ActividadIndividual> actividades = item.getActividades();
        if (actividades != null && !actividades.isEmpty()) {
            ActividadesAdapter adapter = new ActividadesAdapter(actividades);
            binding.rvActividades.setLayoutManager(new LinearLayoutManager(this));
            binding.rvActividades.setAdapter(adapter);
            binding.tvSinActividades.setVisibility(View.GONE);
            binding.rvActividades.setVisibility(View.VISIBLE);
        } else {
            binding.tvSinActividades.setVisibility(View.VISIBLE);
            binding.rvActividades.setVisibility(View.GONE);
        }
    }

    private void subirFotoPerfil(Uri imageUri) {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(integrante.getUid());
        if (!isAdmin && !isOwner) {
            Toast.makeText(this, "Solo puedes cambiar la foto de tu propia sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        mostrarCargandoSubida(true, getString(R.string.msg_subiendo_archivo));

        FirebaseManager.getInstance().uploadProfilePhoto(integrante.getId(), integrante.getUid(), imageUri, new FirebaseManager.OnUploadCompleteListener() {
            @Override
            public void onSuccess(String downloadUrl) {
                mostrarCargandoSubida(false, null);
                integrante.setPhotoUrl(downloadUrl);
                Glide.with(DetalleIntegranteActivity.this)
                        .load(downloadUrl)
                        .circleCrop()
                        .into(binding.ivAvatar);
                Toast.makeText(DetalleIntegranteActivity.this, "Foto de perfil actualizada", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                mostrarCargandoSubida(false, null);
                Toast.makeText(DetalleIntegranteActivity.this, "Error al subir foto: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void subirPdf(Uri pdfUri) {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(integrante.getUid());
        if (!isAdmin && !isOwner) {
            Toast.makeText(this, "Solo puedes subir documentos a tu propia sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = obtenerNombreArchivo(pdfUri);
        mostrarCargandoSubida(true, getString(R.string.msg_subiendo_archivo));

        FirebaseManager.getInstance().uploadIntegrantePdf(integrante, pdfUri, fileName, new FirebaseManager.OnUploadCompleteListener() {
            @Override
            public void onSuccess(String downloadUrl) {
                mostrarCargandoSubida(false, null);
                Toast.makeText(DetalleIntegranteActivity.this, R.string.msg_archivo_subido, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                mostrarCargandoSubida(false, null);
                Toast.makeText(DetalleIntegranteActivity.this, R.string.msg_error_subida + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarEliminarPdf(PdfDocument doc) {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(integrante.getUid());
        if (!isAdmin && !isOwner) {
            Toast.makeText(this, "Solo puedes eliminar documentos de tu propia sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_pdf)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    FirebaseManager.getInstance().deleteIntegrantePdf(integrante, doc, new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(DetalleIntegranteActivity.this, R.string.msg_archivo_eliminado, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(DetalleIntegranteActivity.this, "Error al eliminar archivo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private String obtenerNombreArchivo(Uri uri) {
        String resultado = null;
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        resultado = cursor.getString(index);
                    }
                }
            } catch (Exception ignored) {}
        }
        if (resultado == null) {
            resultado = uri.getPath();
            if (resultado != null) {
                int cut = resultado.lastIndexOf('/');
                if (cut != -1) {
                    resultado = resultado.substring(cut + 1);
                }
            }
        }
        return (resultado != null && !resultado.isEmpty()) ? resultado : "documento_" + System.currentTimeMillis() + ".pdf";
    }

    private void mostrarCargandoSubida(boolean visible, String mensaje) {
        binding.progressBarSubida.setVisibility(visible ? View.VISIBLE : View.GONE);
        binding.tvEstadoSubida.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (mensaje != null) {
            binding.tvEstadoSubida.setText(mensaje);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (integranteListener != null) {
            integranteListener.remove();
        }
        binding = null;
    }
}
