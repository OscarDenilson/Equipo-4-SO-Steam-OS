package com.SOSteamos.androidapp;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.SOSteamos.androidapp.adapters.FundamentalesAdapter;
import com.SOSteamos.androidapp.adapters.PortadasAdapter;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ActivityFundamentalesBinding;
import com.SOSteamos.androidapp.databinding.DialogDetalleFundamentalBinding;
import com.SOSteamos.androidapp.databinding.DialogDetallePortadaBinding;
import com.SOSteamos.androidapp.databinding.DialogSubirFundamentalBinding;
import com.SOSteamos.androidapp.databinding.DialogSubirPortadaBinding;
import com.SOSteamos.androidapp.models.Fundamental;
import com.SOSteamos.androidapp.models.PortadaRevisada;
import com.google.android.material.tabs.TabLayout;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * FundamentalesActivity: Administra y despliega las 2 secciones académicas:
 * 1. Actividades Fundamentales
 * 2. Portadas Revisadas
 * Soporta permisos administrativos para creación, eliminación y subida de PDFs.
 */
public class FundamentalesActivity extends AppCompatActivity {

    private ActivityFundamentalesBinding binding;

    // ─── 1. Actividades Fundamentales ───
    private ListenerRegistration fundamentalesRegistration;
    private final List<Fundamental> fundamentalesList = new ArrayList<>();
    private FundamentalesAdapter fundamentalesAdapter;

    private ActivityResultLauncher<String> attachPdfLauncher;
    private Fundamental targetFundamentalForPdf;
    private ActivityResultLauncher<String> newFundamentalPdfLauncher;
    private Uri selectedNewPdfUri;
    private String selectedNewPdfName;
    private DialogSubirFundamentalBinding dialogFundamentalBindingRef;

    // ─── 2. Portadas Revisadas ───
    private ListenerRegistration portadasRegistration;
    private final List<PortadaRevisada> portadasList = new ArrayList<>();
    private PortadasAdapter portadasAdapter;

    private ActivityResultLauncher<String> attachPdfPortadaLauncher;
    private PortadaRevisada targetPortadaForPdf;
    private ActivityResultLauncher<String> newPortadaPdfLauncher;
    private Uri selectedNewPortadaPdfUri;
    private String selectedNewPortadaPdfName;
    private DialogSubirPortadaBinding dialogPortadaBindingRef;

    private int currentTabPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityFundamentalesBinding.inflate(getLayoutInflater());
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

        setupRoleUI();
        setupLaunchers();
        setupTabs();
        setupRecyclerViews();

        iniciarEscuchaFundamentales();
        iniciarEscuchaPortadas();
    }

    private void setupRoleUI() {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        if (isAdmin) {
            binding.tvRoleBadgeFundamental.setText(R.string.admin_badge);
            binding.tvRoleBadgeFundamental.setTextColor(getResources().getColor(R.color.steam_online_green));

            binding.tvRoleBadgePortadas.setText(R.string.admin_badge);
            binding.tvRoleBadgePortadas.setTextColor(getResources().getColor(R.color.steam_online_green));

            binding.fabSubirFundamental.setVisibility(View.VISIBLE);
            actualizarFabPorPestana(currentTabPosition);
        } else {
            binding.tvRoleBadgeFundamental.setText("USUARIO");
            binding.tvRoleBadgeFundamental.setTextColor(getResources().getColor(R.color.steam_cyan_accent));

            binding.tvRoleBadgePortadas.setText("USUARIO");
            binding.tvRoleBadgePortadas.setTextColor(getResources().getColor(R.color.steam_cyan_accent));

            binding.fabSubirFundamental.setVisibility(View.GONE);
            binding.fabSubirFundamental.setOnClickListener(null);
        }
    }

    private void setupTabs() {
        binding.tabLayoutFundamentales.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTabPosition = tab.getPosition();
                if (currentTabPosition == 0) {
                    binding.layoutSeccionActividades.setVisibility(View.VISIBLE);
                    binding.layoutSeccionPortadas.setVisibility(View.GONE);
                } else {
                    binding.layoutSeccionActividades.setVisibility(View.GONE);
                    binding.layoutSeccionPortadas.setVisibility(View.VISIBLE);
                }
                actualizarFabPorPestana(currentTabPosition);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void actualizarFabPorPestana(int tabPosition) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            binding.fabSubirFundamental.setVisibility(View.GONE);
            return;
        }

        binding.fabSubirFundamental.setVisibility(View.VISIBLE);
        if (tabPosition == 0) {
            binding.fabSubirFundamental.setText(R.string.btn_subir_fundamental);
            binding.fabSubirFundamental.setIconResource(R.drawable.ic_add_24dp);
            binding.fabSubirFundamental.setOnClickListener(v -> mostrarDialogoNuevaFundamental());
        } else {
            binding.fabSubirFundamental.setText(R.string.btn_subir_portada);
            binding.fabSubirFundamental.setIconResource(R.drawable.ic_upload_file_24dp);
            binding.fabSubirFundamental.setOnClickListener(v -> mostrarDialogoNuevaPortada());
        }
    }

    private void setupLaunchers() {
        // --- 1. Launchers para Actividades Fundamentales ---
        attachPdfLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && targetFundamentalForPdf != null) {
                        subirPdfAFundamental(targetFundamentalForPdf, uri);
                    }
                }
        );

        newFundamentalPdfLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && dialogFundamentalBindingRef != null) {
                        selectedNewPdfUri = uri;
                        selectedNewPdfName = obtenerNombreArchivo(uri);
                        dialogFundamentalBindingRef.tvArchivoSeleccionado.setText("PDF: " + selectedNewPdfName);
                        dialogFundamentalBindingRef.tvArchivoSeleccionado.setTextColor(getResources().getColor(R.color.steam_online_green));
                    }
                }
        );

        // --- 2. Launchers para Portadas Revisadas ---
        attachPdfPortadaLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && targetPortadaForPdf != null) {
                        subirPdfAPortada(targetPortadaForPdf, uri);
                    }
                }
        );

        newPortadaPdfLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && dialogPortadaBindingRef != null) {
                        selectedNewPortadaPdfUri = uri;
                        selectedNewPortadaPdfName = obtenerNombreArchivo(uri);
                        dialogPortadaBindingRef.tvArchivoSeleccionadoPortada.setText("Archivo: " + selectedNewPortadaPdfName);
                        dialogPortadaBindingRef.tvArchivoSeleccionadoPortada.setTextColor(getResources().getColor(R.color.steam_online_green));
                    }
                }
        );
    }

    private void setupRecyclerViews() {
        // RecyclerView 1: Fundamentales
        fundamentalesAdapter = new FundamentalesAdapter(fundamentalesList, new FundamentalesAdapter.OnFundamentalActionListener() {
            @Override
            public void onViewDetail(Fundamental fundamental) {
                mostrarDetalleFundamental(fundamental);
            }

            @Override
            public void onEdit(Fundamental fundamental) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    mostrarDialogoNuevaFundamental(fundamental);
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden editar fundamentales.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onOpenPdf(Fundamental fundamental) {
                abrirPdf(fundamental.getPdfUrl());
            }

            @Override
            public void onAttachPdf(Fundamental fundamental) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    targetFundamentalForPdf = fundamental;
                    attachPdfLauncher.launch("application/pdf");
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden adjuntar PDF.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onDelete(Fundamental fundamental) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    confirmarEliminarFundamental(fundamental);
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden eliminar fundamentales.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.rvFundamentales.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFundamentales.setAdapter(fundamentalesAdapter);

        // RecyclerView 2: Portadas Revisadas
        portadasAdapter = new PortadasAdapter(portadasList, new PortadasAdapter.OnPortadaActionListener() {
            @Override
            public void onViewDetail(PortadaRevisada portada) {
                mostrarDetallePortada(portada);
            }

            @Override
            public void onEdit(PortadaRevisada portada) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    mostrarDialogoNuevaPortada(portada);
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden editar portadas.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onOpenPdf(PortadaRevisada portada) {
                abrirPdf(portada.getPdfUrl());
            }

            @Override
            public void onAttachPdf(PortadaRevisada portada) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    targetPortadaForPdf = portada;
                    attachPdfPortadaLauncher.launch("*/*");
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden adjuntar archivo a la portada.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onDelete(PortadaRevisada portada) {
                if (FirebaseManager.getInstance().isAdmin()) {
                    confirmarEliminarPortada(portada);
                } else {
                    Toast.makeText(FundamentalesActivity.this, "Solo administradores pueden eliminar portadas.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.rvPortadasRevisadas.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPortadasRevisadas.setAdapter(portadasAdapter);
    }

    // =========================================================================
    //  SINCRONIZACIÓN EN TIEMPO REAL: ACTIVIDADES FUNDAMENTALES
    // =========================================================================

    private void iniciarEscuchaFundamentales() {
        binding.progressBarFundamentales.setVisibility(View.VISIBLE);

        fundamentalesRegistration = FirebaseManager.getInstance().listenFundamentales(new FirebaseManager.OnFundamentalesChangedListener() {
            @Override
            public void onFundamentalesChanged(List<Fundamental> fundamentales) {
                binding.progressBarFundamentales.setVisibility(View.GONE);
                fundamentalesList.clear();
                if (fundamentales != null) {
                    fundamentalesList.addAll(fundamentales);
                }
                fundamentalesAdapter.notifyDataSetChanged();
                actualizarVisibilidadFundamentales();
                setupRoleUI();
            }

            @Override
            public void onError(Exception e) {
                binding.progressBarFundamentales.setVisibility(View.GONE);
                actualizarVisibilidadFundamentales();
            }
        });
    }

    private void actualizarVisibilidadFundamentales() {
        if (fundamentalesList.isEmpty()) {
            binding.rvFundamentales.setVisibility(View.GONE);
            binding.layoutEmptyStateFundamentales.setVisibility(View.VISIBLE);
        } else {
            binding.rvFundamentales.setVisibility(View.VISIBLE);
            binding.layoutEmptyStateFundamentales.setVisibility(View.GONE);
        }
    }

    private void subirPdfAFundamental(Fundamental fundamental, Uri uri) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden adjuntar documentos.", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = obtenerNombreArchivo(uri);
        Toast.makeText(this, R.string.msg_subiendo_archivo, Toast.LENGTH_SHORT).show();

        FirebaseManager.getInstance().uploadFundamentalPdf(fundamental, uri, fileName, new FirebaseManager.OnUploadCompleteListener() {
            @Override
            public void onSuccess(String downloadUrl) {
                Toast.makeText(FundamentalesActivity.this, R.string.msg_archivo_subido, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(FundamentalesActivity.this, "Error al subir PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void mostrarDialogoNuevaFundamental() {
        mostrarDialogoNuevaFundamental(null);
    }

    private void mostrarDialogoNuevaFundamental(Fundamental fundamentalAEditar) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden crear o modificar fundamentales.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        dialogFundamentalBindingRef = DialogSubirFundamentalBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogFundamentalBindingRef.getRoot());
        AlertDialog dialog = builder.create();

        selectedNewPdfUri = null;
        selectedNewPdfName = null;

        boolean esEdicion = (fundamentalAEditar != null);
        if (esEdicion) {
            dialogFundamentalBindingRef.etTitulo.setText(fundamentalAEditar.getTitulo() != null ? fundamentalAEditar.getTitulo() : "");
            dialogFundamentalBindingRef.etDescripcion.setText(fundamentalAEditar.getDescripcion() != null ? fundamentalAEditar.getDescripcion() : "");
            dialogFundamentalBindingRef.etPonderacion.setText(fundamentalAEditar.getPonderacion() != null ? fundamentalAEditar.getPonderacion() : "");
            dialogFundamentalBindingRef.etFecha.setText(fundamentalAEditar.getFechaEntrega() != null ? fundamentalAEditar.getFechaEntrega() : "");
            dialogFundamentalBindingRef.btnGuardarFundamental.setText("Actualizar");
            if (fundamentalAEditar.getPdfName() != null && !fundamentalAEditar.getPdfName().isEmpty()) {
                dialogFundamentalBindingRef.tvArchivoSeleccionado.setText("PDF actual: " + fundamentalAEditar.getPdfName());
                dialogFundamentalBindingRef.tvArchivoSeleccionado.setTextColor(getResources().getColor(R.color.steam_cyan_accent));
            }
        }

        dialogFundamentalBindingRef.btnElegirPdf.setOnClickListener(v -> newFundamentalPdfLauncher.launch("application/pdf"));
        dialogFundamentalBindingRef.btnCancelarFundamental.setOnClickListener(v -> dialog.dismiss());

        dialogFundamentalBindingRef.btnGuardarFundamental.setOnClickListener(v -> {
            String titulo = dialogFundamentalBindingRef.etTitulo.getText() != null ? dialogFundamentalBindingRef.etTitulo.getText().toString().trim() : "";
            String desc = dialogFundamentalBindingRef.etDescripcion.getText() != null ? dialogFundamentalBindingRef.etDescripcion.getText().toString().trim() : "";
            String ponderacion = dialogFundamentalBindingRef.etPonderacion.getText() != null ? dialogFundamentalBindingRef.etPonderacion.getText().toString().trim() : "";
            String fecha = dialogFundamentalBindingRef.etFecha.getText() != null ? dialogFundamentalBindingRef.etFecha.getText().toString().trim() : "";

            if (titulo.isEmpty()) {
                dialogFundamentalBindingRef.tilTitulo.setError("Ingresa el título");
                return;
            }

            Fundamental fundamental;
            if (esEdicion) {
                fundamental = fundamentalAEditar;
            } else {
                fundamental = new Fundamental();
                fundamental.setNumero("Fundamental " + (fundamentalesList.size() + 1));
            }

            fundamental.setTitulo(titulo);
            fundamental.setDescripcion(desc.isEmpty() ? "Actividad fundamental de la unidad de aprendizaje." : desc);
            fundamental.setPonderacion(ponderacion.isEmpty() ? "20%" : ponderacion);
            fundamental.setFechaEntrega(fecha.isEmpty() ? "Por definir" : fecha);

            dialog.dismiss();
            Toast.makeText(FundamentalesActivity.this, esEdicion ? "Actualizando Fundamental..." : "Guardando Fundamental...", Toast.LENGTH_SHORT).show();

            if (selectedNewPdfUri != null) {
                FirebaseManager.getInstance().uploadFundamentalPdf(fundamental, selectedNewPdfUri, selectedNewPdfName, new FirebaseManager.OnUploadCompleteListener() {
                    @Override
                    public void onSuccess(String downloadUrl) {
                        Toast.makeText(FundamentalesActivity.this, esEdicion ? "Fundamental y archivo PDF actualizados" : "Fundamental y archivo PDF guardados", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(Exception e) {
                        Toast.makeText(FundamentalesActivity.this, "Fundamental guardada, error en PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                FirebaseManager.getInstance().saveFundamental(fundamental, new FirebaseManager.OnOperationCompleteListener() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(FundamentalesActivity.this, esEdicion ? "Fundamental actualizada exitosamente" : "Fundamental creada exitosamente", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(Exception e) {
                        Toast.makeText(FundamentalesActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        dialog.show();
    }

    private void confirmarEliminarFundamental(Fundamental fundamental) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden eliminar fundamentales.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_fundamental)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    FirebaseManager.getInstance().deleteFundamental(fundamental.getId(), new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(FundamentalesActivity.this, "Fundamental eliminada", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(FundamentalesActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void mostrarDetalleFundamental(Fundamental fundamental) {
        if (fundamental == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogDetalleFundamentalBinding detailBinding = DialogDetalleFundamentalBinding.inflate(LayoutInflater.from(this));
        builder.setView(detailBinding.getRoot());
        AlertDialog dialog = builder.create();

        detailBinding.tvNumeroDetalle.setText(fundamental.getNumero() != null ? fundamental.getNumero() : "Fundamental");
        detailBinding.tvPonderacionDetalle.setText(fundamental.getPonderacion() != null ? fundamental.getPonderacion() : "20%");
        detailBinding.tvTituloDetalle.setText(fundamental.getTitulo() != null ? fundamental.getTitulo() : "");
        detailBinding.tvDescripcionDetalle.setText(fundamental.getDescripcion() != null ? fundamental.getDescripcion() : "Sin descripción adicional.");
        detailBinding.tvFechaDetalle.setText("Entrega: " + (fundamental.getFechaEntrega() != null ? fundamental.getFechaEntrega() : "Por definir"));

        // Ocultar estado para eliminar "En Desarrollo"
        detailBinding.tvEstadoDetalle.setVisibility(View.GONE);

        boolean hasPdf = fundamental.getPdfUrl() != null && !fundamental.getPdfUrl().isEmpty();
        if (hasPdf) {
            detailBinding.ivDocIcon.setImageResource(R.drawable.ic_check_circle_24dp);
            detailBinding.ivDocIcon.setColorFilter(0xFFA4D007);
            detailBinding.tvEstadoDocDetalle.setText(R.string.msg_pdf_cargado);
            detailBinding.tvDocDescDetalle.setText("Archivo: " + (fundamental.getPdfName() != null ? fundamental.getPdfName() : "documento.pdf"));
            detailBinding.btnAbrirPdfDetalle.setVisibility(View.VISIBLE);
            detailBinding.btnAbrirPdfDetalle.setOnClickListener(v -> {
                dialog.dismiss();
                abrirPdf(fundamental.getPdfUrl());
            });
        } else {
            detailBinding.ivDocIcon.setImageResource(R.drawable.ic_pending_24dp);
            detailBinding.ivDocIcon.setColorFilter(0xFF66C0F4);
            detailBinding.tvEstadoDocDetalle.setText(R.string.msg_sin_pdf_fundamental);
            detailBinding.tvDocDescDetalle.setText("Actividad cargada y registrada en el sistema. Documento digital pendiente de adjuntar.");
            detailBinding.btnAbrirPdfDetalle.setVisibility(View.GONE);
        }

        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        if (isAdmin) {
            detailBinding.btnAdjuntarPdfDetalle.setVisibility(View.VISIBLE);
            detailBinding.btnAdjuntarPdfDetalle.setText(hasPdf ? "Cambiar PDF" : "Adjuntar PDF");
            detailBinding.btnAdjuntarPdfDetalle.setOnClickListener(v -> {
                dialog.dismiss();
                targetFundamentalForPdf = fundamental;
                attachPdfLauncher.launch("application/pdf");
            });
        } else {
            detailBinding.btnAdjuntarPdfDetalle.setVisibility(View.GONE);
        }

        detailBinding.btnCerrarDetalle.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // =========================================================================
    //  SINCRONIZACIÓN EN TIEMPO REAL: PORTADAS REVISADAS
    // =========================================================================

    private void iniciarEscuchaPortadas() {
        binding.progressBarPortadas.setVisibility(View.VISIBLE);

        portadasRegistration = FirebaseManager.getInstance().listenPortadasRevisadas(new FirebaseManager.OnPortadasChangedListener() {
            @Override
            public void onPortadasChanged(List<PortadaRevisada> portadas) {
                binding.progressBarPortadas.setVisibility(View.GONE);
                portadasList.clear();
                if (portadas != null) {
                    portadasList.addAll(portadas);
                }
                portadasAdapter.notifyDataSetChanged();
                actualizarVisibilidadPortadas();
                setupRoleUI();
            }

            @Override
            public void onError(Exception e) {
                binding.progressBarPortadas.setVisibility(View.GONE);
                actualizarVisibilidadPortadas();
            }
        });
    }

    private void actualizarVisibilidadPortadas() {
        if (portadasList.isEmpty()) {
            binding.rvPortadasRevisadas.setVisibility(View.GONE);
            binding.layoutEmptyStatePortadas.setVisibility(View.VISIBLE);
        } else {
            binding.rvPortadasRevisadas.setVisibility(View.VISIBLE);
            binding.layoutEmptyStatePortadas.setVisibility(View.GONE);
        }
    }

    private void mostrarDialogoNuevaPortada() {
        mostrarDialogoNuevaPortada(null);
    }

    private void mostrarDialogoNuevaPortada(PortadaRevisada portadaAEditar) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden registrar o modificar portadas.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        dialogPortadaBindingRef = DialogSubirPortadaBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogPortadaBindingRef.getRoot());
        AlertDialog dialog = builder.create();

        selectedNewPortadaPdfUri = null;
        selectedNewPortadaPdfName = null;

        boolean esEdicion = (portadaAEditar != null);
        if (esEdicion) {
            dialogPortadaBindingRef.etTituloPortada.setText(portadaAEditar.getTitulo() != null ? portadaAEditar.getTitulo() : "");
            dialogPortadaBindingRef.etActividadPortada.setText(portadaAEditar.getActividadAsociada() != null ? portadaAEditar.getActividadAsociada() : "");
            dialogPortadaBindingRef.etFechaRevisionPortada.setText(portadaAEditar.getFechaRevision() != null ? portadaAEditar.getFechaRevision() : "");
            dialogPortadaBindingRef.etCalificacionPortada.setText(portadaAEditar.getCalificacion() != null ? portadaAEditar.getCalificacion() : "");
            dialogPortadaBindingRef.etRevisorPortada.setText(portadaAEditar.getRevisor() != null ? portadaAEditar.getRevisor() : "");
            dialogPortadaBindingRef.etObservacionesPortada.setText(portadaAEditar.getObservaciones() != null ? portadaAEditar.getObservaciones() : "");
            dialogPortadaBindingRef.btnGuardarPortada.setText("Actualizar");
            if (portadaAEditar.getPdfNombre() != null && !portadaAEditar.getPdfNombre().isEmpty()) {
                dialogPortadaBindingRef.tvArchivoSeleccionadoPortada.setText("Archivo actual: " + portadaAEditar.getPdfNombre());
                dialogPortadaBindingRef.tvArchivoSeleccionadoPortada.setTextColor(getResources().getColor(R.color.steam_cyan_accent));
            }
        }

        dialogPortadaBindingRef.btnSeleccionarPdfPortada.setOnClickListener(v -> newPortadaPdfLauncher.launch("*/*"));
        dialogPortadaBindingRef.btnCancelarPortada.setOnClickListener(v -> dialog.dismiss());

        dialogPortadaBindingRef.btnGuardarPortada.setOnClickListener(v -> {
            String titulo = dialogPortadaBindingRef.etTituloPortada.getText() != null ? dialogPortadaBindingRef.etTituloPortada.getText().toString().trim() : "";
            String actividad = dialogPortadaBindingRef.etActividadPortada.getText() != null ? dialogPortadaBindingRef.etActividadPortada.getText().toString().trim() : "";
            String fecha = dialogPortadaBindingRef.etFechaRevisionPortada.getText() != null ? dialogPortadaBindingRef.etFechaRevisionPortada.getText().toString().trim() : "";
            String calificacion = dialogPortadaBindingRef.etCalificacionPortada.getText() != null ? dialogPortadaBindingRef.etCalificacionPortada.getText().toString().trim() : "";
            String revisor = dialogPortadaBindingRef.etRevisorPortada.getText() != null ? dialogPortadaBindingRef.etRevisorPortada.getText().toString().trim() : "";
            String obs = dialogPortadaBindingRef.etObservacionesPortada.getText() != null ? dialogPortadaBindingRef.etObservacionesPortada.getText().toString().trim() : "";

            if (titulo.isEmpty()) {
                dialogPortadaBindingRef.etTituloPortada.setError("Ingresa el título de la portada");
                return;
            }

            PortadaRevisada portada;
            if (esEdicion) {
                portada = portadaAEditar;
            } else {
                portada = new PortadaRevisada();
            }

            portada.setTitulo(titulo);
            portada.setActividadAsociada(actividad.isEmpty() ? "General" : actividad);
            portada.setFechaRevision(fecha.isEmpty() ? "Por definir" : fecha);
            portada.setCalificacion(calificacion.isEmpty() ? "APROBADA" : calificacion);
            portada.setRevisor(revisor.isEmpty() ? "Docente Titular" : revisor);
            portada.setObservaciones(obs.isEmpty() ? "Carátula institucional oficial revisada y aprobada." : obs);

            dialog.dismiss();
            Toast.makeText(FundamentalesActivity.this, esEdicion ? "Actualizando Portada..." : "Guardando Portada...", Toast.LENGTH_SHORT).show();

            FirebaseManager.getInstance().savePortadaRevisada(portada, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    if (selectedNewPortadaPdfUri != null) {
                        FirebaseManager.getInstance().uploadPdfPortada(portada.getId(), selectedNewPortadaPdfUri, selectedNewPortadaPdfName, new FirebaseManager.OnOperationCompleteListener() {
                            @Override
                            public void onSuccess() {
                                Toast.makeText(FundamentalesActivity.this, esEdicion ? "Portada y archivo actualizados" : getString(R.string.msg_portada_guardada), Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onError(Exception e) {
                                Toast.makeText(FundamentalesActivity.this, "Portada guardada, error al subir archivo: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    } else {
                        Toast.makeText(FundamentalesActivity.this, esEdicion ? "Portada actualizada exitosamente" : getString(R.string.msg_portada_guardada), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(FundamentalesActivity.this, "Error al guardar portada: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void subirPdfAPortada(PortadaRevisada portada, Uri uri) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden adjuntar documentos.", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = obtenerNombreArchivo(uri);
        Toast.makeText(this, R.string.msg_subiendo_archivo, Toast.LENGTH_SHORT).show();
        FirebaseManager.getInstance().uploadPdfPortada(portada.getId(), uri, fileName, new FirebaseManager.OnOperationCompleteListener() {
            @Override
            public void onSuccess() {
                Toast.makeText(FundamentalesActivity.this, R.string.msg_archivo_subido, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception e) {
                Toast.makeText(FundamentalesActivity.this, "Error al subir archivo: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmarEliminarPortada(PortadaRevisada portada) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden eliminar portadas.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_portada)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    FirebaseManager.getInstance().deletePortadaRevisada(portada.getId(), new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(FundamentalesActivity.this, R.string.msg_portada_eliminada, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(FundamentalesActivity.this, "Error al eliminar portada: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void mostrarDetallePortada(PortadaRevisada portada) {
        if (portada == null) return;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogDetallePortadaBinding detailBinding = DialogDetallePortadaBinding.inflate(LayoutInflater.from(this));
        builder.setView(detailBinding.getRoot());
        AlertDialog dialog = builder.create();

        detailBinding.tvDetalleTituloPortada.setText(portada.getTitulo() != null ? portada.getTitulo() : "Portada Oficial");
        detailBinding.tvDetalleActividadPortada.setText("Actividad: " + (portada.getActividadAsociada() != null ? portada.getActividadAsociada() : "General"));
        detailBinding.tvDetalleFechaRevision.setText(portada.getFechaRevision() != null ? portada.getFechaRevision() : "Por definir");
        detailBinding.tvDetalleRevisor.setText(portada.getRevisor() != null ? portada.getRevisor() : "Docente Titular");
        detailBinding.tvDetalleCalificacion.setText(portada.getCalificacion() != null ? portada.getCalificacion() : "APROBADA");
        detailBinding.tvDetalleObservaciones.setText(portada.getObservaciones() != null ? portada.getObservaciones() : "Sin observaciones adicionales.");

        boolean hasPdf = portada.getPdfUrl() != null && !portada.getPdfUrl().trim().isEmpty();
        if (hasPdf) {
            String fileUrl = portada.getPdfUrl();
            String fileName = portada.getPdfNombre() != null ? portada.getPdfNombre().toLowerCase() : "";
            boolean isImage = fileName.endsWith(".png") || fileName.endsWith(".jpg")
                    || fileName.endsWith(".jpeg") || fileName.endsWith(".webp")
                    || fileUrl.contains(".png") || fileUrl.contains(".jpg")
                    || fileUrl.contains(".jpeg") || fileUrl.contains(".webp");

            if (isImage) {
                detailBinding.cardDetallePortadaPreview.setVisibility(View.VISIBLE);
                Glide.with(this).load(fileUrl).centerCrop().into(detailBinding.ivDetallePortadaPreview);
            } else {
                detailBinding.cardDetallePortadaPreview.setVisibility(View.GONE);
            }

            detailBinding.tvDetalleEstadoPdfPortada.setText(portada.getPdfNombre() != null ? ("Archivo: " + portada.getPdfNombre()) : getString(R.string.msg_pdf_cargado));
            detailBinding.tvDetalleEstadoPdfPortada.setTextColor(0xFFA4D007);
            detailBinding.btnDetalleAbrirPdfPortada.setVisibility(View.VISIBLE);
            detailBinding.btnDetalleAbrirPdfPortada.setText(isImage ? "Visualizar Imagen de Portada" : "Visualizar Documento de Portada");
            detailBinding.btnDetalleAbrirPdfPortada.setOnClickListener(v -> {
                dialog.dismiss();
                abrirPdf(portada.getPdfUrl());
            });
        } else {
            detailBinding.cardDetallePortadaPreview.setVisibility(View.GONE);
            detailBinding.tvDetalleEstadoPdfPortada.setText(R.string.msg_sin_pdf_portada);
            detailBinding.tvDetalleEstadoPdfPortada.setTextColor(0xFF8F98A0);
            detailBinding.btnDetalleAbrirPdfPortada.setVisibility(View.GONE);
        }

        detailBinding.btnDetalleCerrarPortada.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    // =========================================================================
    //  UTILIDADES
    // =========================================================================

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

    private void abrirPdf(String pdfUrl) {
        if (pdfUrl == null || pdfUrl.trim().isEmpty()) {
            Toast.makeText(this, "No hay documento o archivo disponible.", Toast.LENGTH_SHORT).show();
            return;
        }

        String cleanUrl = pdfUrl.trim();
        try {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl));
            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(webIntent);
        } catch (Exception e1) {
            try {
                String viewerUrl = "https://docs.google.com/viewer?url=" + Uri.encode(cleanUrl);
                Intent docIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(viewerUrl));
                docIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(docIntent);
            } catch (Exception e2) {
                Toast.makeText(this, "No se pudo visualizar el archivo cargado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (fundamentalesRegistration != null) {
            fundamentalesRegistration.remove();
        }
        if (portadasRegistration != null) {
            portadasRegistration.remove();
        }
        binding = null;
    }
}
