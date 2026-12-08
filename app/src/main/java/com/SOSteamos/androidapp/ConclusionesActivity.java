package com.SOSteamos.androidapp;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.SOSteamos.androidapp.adapters.ConclusionesAdapter;
import com.SOSteamos.androidapp.adapters.ConclusionesAManoAdapter;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ActivityConclusionesBinding;
import com.SOSteamos.androidapp.databinding.DialogSubirConclusionBinding;
import com.SOSteamos.androidapp.databinding.DialogSubirConclusionAManoBinding;
import com.SOSteamos.androidapp.models.ConclusionPersonal;
import com.SOSteamos.androidapp.models.ConclusionAMano;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * ConclusionesActivity: Módulo de Conclusiones con 3 apartados:
 * 1. Conclusión General del proyecto SteamOS (Síntesis Final).
 * 2. Conclusiones Personales donde cada integrante y usuario puede cargar y registrar la suya.
 * 3. Conclusiones a Mano donde cada usuario puede subir como máximo 1 documento digitalizado (PDF o imagen).
 */
public class ConclusionesActivity extends AppCompatActivity {

    private ActivityConclusionesBinding binding;

    // Apartado 2: Conclusiones Personales
    private final List<ConclusionPersonal> conclusionesList = new ArrayList<>();
    private ConclusionesAdapter adapterPersonales;
    private ListenerRegistration registrationPersonales;

    // Apartado 3: Conclusiones a Mano (1 documento por usuario)
    private final List<ConclusionAMano> conclusionesAManoList = new ArrayList<>();
    private ConclusionesAManoAdapter adapterAMano;
    private ListenerRegistration registrationAMano;

    private ActivityResultLauncher<String> filePickerManoLauncher;
    private Uri selectedManoDocUri = null;
    private String selectedManoDocName = null;
    private DialogSubirConclusionAManoBinding dialogManoBindingRef = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityConclusionesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupLaunchers();
        setupToolbar();
        setupTabs();
        setupRecyclerViews();
        iniciarEscuchasFirestore();

        binding.btnSubirConclusion.setOnClickListener(v -> mostrarDialogoSubirConclusion(null));
        binding.btnSubirConclusionMano.setOnClickListener(v -> gestionarSubidaConclusionMano());

        binding.btnIrAReferencias.setOnClickListener(v -> abrirReferencias());
        binding.cardIrAReferencias.setOnClickListener(v -> abrirReferencias());
    }

    private void abrirReferencias() {
        Intent intent = new Intent(this, ReferenciasActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void setupLaunchers() {
        filePickerManoLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedManoDocUri = uri;
                        selectedManoDocName = obtenerNombreArchivo(uri);
                        if (dialogManoBindingRef != null) {
                            dialogManoBindingRef.tvArchivoSeleccionadoMano.setText("Archivo: " + selectedManoDocName);
                            dialogManoBindingRef.tvArchivoSeleccionadoMano.setTextColor(getColor(R.color.steam_online_green));
                        }
                    }
                }
        );
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarConclusiones);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbarConclusiones.setNavigationOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void setupTabs() {
        binding.tabLayoutConclusiones.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                if (pos == 0) {
                    binding.layoutSeccionGeneral.setVisibility(View.VISIBLE);
                    binding.layoutSeccionPersonales.setVisibility(View.GONE);
                    binding.layoutSeccionAMano.setVisibility(View.GONE);
                } else if (pos == 1) {
                    binding.layoutSeccionGeneral.setVisibility(View.GONE);
                    binding.layoutSeccionPersonales.setVisibility(View.VISIBLE);
                    binding.layoutSeccionAMano.setVisibility(View.GONE);
                } else {
                    binding.layoutSeccionGeneral.setVisibility(View.GONE);
                    binding.layoutSeccionPersonales.setVisibility(View.GONE);
                    binding.layoutSeccionAMano.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerViews() {
        // RecyclerView 1: Conclusiones Personales
        adapterPersonales = new ConclusionesAdapter(conclusionesList, new ConclusionesAdapter.OnConclusionActionListener() {
            @Override
            public void onEdit(ConclusionPersonal item) {
                mostrarDialogoSubirConclusion(item);
            }

            @Override
            public void onDelete(ConclusionPersonal item) {
                confirmarEliminarConclusion(item);
            }
        });
        binding.rvConclusionesPersonales.setLayoutManager(new LinearLayoutManager(this));
        binding.rvConclusionesPersonales.setAdapter(adapterPersonales);

        // RecyclerView 2: Conclusiones a Mano (Tercera Categoría)
        adapterAMano = new ConclusionesAManoAdapter(conclusionesAManoList, new ConclusionesAManoAdapter.OnConclusionAManoActionListener() {
            @Override
            public void onOpenDocument(ConclusionAMano item) {
                abrirDocumentoMano(item);
            }

            @Override
            public void onEditOrReplace(ConclusionAMano item) {
                mostrarDialogoSubirConclusionMano(item);
            }

            @Override
            public void onDelete(ConclusionAMano item) {
                confirmarEliminarConclusionMano(item);
            }
        });
        binding.rvConclusionesAMano.setLayoutManager(new LinearLayoutManager(this));
        binding.rvConclusionesAMano.setAdapter(adapterAMano);
    }

    private void iniciarEscuchasFirestore() {
        // Escucha Conclusiones Personales
        binding.progressBarConclusiones.setVisibility(View.VISIBLE);
        registrationPersonales = FirebaseManager.getInstance().listenConclusionesPersonales(new FirebaseManager.OnConclusionesChangedListener() {
            @Override
            public void onConclusionesChanged(List<ConclusionPersonal> conclusiones) {
                binding.progressBarConclusiones.setVisibility(View.GONE);
                conclusionesList.clear();
                if (conclusiones != null) {
                    conclusionesList.addAll(conclusiones);
                }
                adapterPersonales.notifyDataSetChanged();
                actualizarVisibilidadPersonales();
            }

            @Override
            public void onError(Exception e) {
                binding.progressBarConclusiones.setVisibility(View.GONE);
                actualizarVisibilidadPersonales();
            }
        });

        // Escucha Conclusiones a Mano (Tercera Categoría)
        binding.progressBarConclusionesMano.setVisibility(View.VISIBLE);
        registrationAMano = FirebaseManager.getInstance().listenConclusionesAMano(new FirebaseManager.OnConclusionesAManoChangedListener() {
            @Override
            public void onConclusionesAManoChanged(List<ConclusionAMano> conclusiones) {
                binding.progressBarConclusionesMano.setVisibility(View.GONE);
                conclusionesAManoList.clear();
                if (conclusiones != null) {
                    conclusionesAManoList.addAll(conclusiones);
                }
                adapterAMano.notifyDataSetChanged();
                actualizarVisibilidadAMano();
            }

            @Override
            public void onError(Exception e) {
                binding.progressBarConclusionesMano.setVisibility(View.GONE);
                actualizarVisibilidadAMano();
            }
        });
    }

    private void actualizarVisibilidadPersonales() {
        if (conclusionesList.isEmpty()) {
            binding.rvConclusionesPersonales.setVisibility(View.GONE);
            binding.layoutEmptyStateConclusiones.setVisibility(View.VISIBLE);
        } else {
            binding.rvConclusionesPersonales.setVisibility(View.VISIBLE);
            binding.layoutEmptyStateConclusiones.setVisibility(View.GONE);
        }
    }

    private void actualizarVisibilidadAMano() {
        if (conclusionesAManoList.isEmpty()) {
            binding.rvConclusionesAMano.setVisibility(View.GONE);
            binding.layoutEmptyStateConclusionesMano.setVisibility(View.VISIBLE);
        } else {
            binding.rvConclusionesAMano.setVisibility(View.VISIBLE);
            binding.layoutEmptyStateConclusionesMano.setVisibility(View.GONE);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  APARTADO 2: LÓGICA DE CONCLUSIONES PERSONALES
    // ─────────────────────────────────────────────────────────────────────────

    private void mostrarDialogoSubirConclusion(ConclusionPersonal itemAEditar) {
        if (itemAEditar != null && !FirebaseManager.getInstance().canModifyConclusionPersonal(itemAEditar)) {
            Toast.makeText(this, "Solo puedes modificar tu propia conclusión personal. Los administradores pueden modificar cualquiera.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogSubirConclusionBinding dialogBinding = DialogSubirConclusionBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        boolean esEdicion = (itemAEditar != null);

        if (esEdicion) {
            dialogBinding.tvDialogConclusionTitle.setText("Editar Conclusión Personal");
            dialogBinding.btnGuardarConclusion.setText("Actualizar");
            dialogBinding.etNombreConclusion.setText(itemAEditar.getNombre());
            dialogBinding.etRolConclusion.setText(itemAEditar.getRolOMatricula());
            dialogBinding.etTextoConclusion.setText(itemAEditar.getTexto());
        } else {
            dialogBinding.tvDialogConclusionTitle.setText("Subir Conclusión Personal");
            dialogBinding.btnGuardarConclusion.setText(R.string.btn_guardar);
            dialogBinding.etNombreConclusion.setText("");
            dialogBinding.etRolConclusion.setText("");
            dialogBinding.etTextoConclusion.setText("");
        }

        dialogBinding.btnCancelarConclusion.setOnClickListener(v -> dialog.dismiss());

        dialogBinding.btnGuardarConclusion.setOnClickListener(v -> {
            String nombre = dialogBinding.etNombreConclusion.getText() != null ? dialogBinding.etNombreConclusion.getText().toString().trim() : "";
            String rol = dialogBinding.etRolConclusion.getText() != null ? dialogBinding.etRolConclusion.getText().toString().trim() : "";
            String texto = dialogBinding.etTextoConclusion.getText() != null ? dialogBinding.etTextoConclusion.getText().toString().trim() : "";

            if (nombre.isEmpty()) {
                dialogBinding.tilNombreConclusion.setError("Ingresa tu nombre completo");
                return;
            }
            if (texto.isEmpty()) {
                dialogBinding.tilTextoConclusion.setError("Ingresa tu conclusión personal");
                return;
            }

            String fechaActual = new SimpleDateFormat("dd 'de' MMMM, yyyy", new Locale("es", "MX")).format(new Date());

            ConclusionPersonal conclusion;
            if (esEdicion) {
                conclusion = itemAEditar;
            } else {
                conclusion = new ConclusionPersonal();
                String currentUid = FirebaseManager.getInstance().getCurrentUserUid();
                conclusion.setUid(currentUid != null ? currentUid : "usuario_app");
            }

            conclusion.setNombre(nombre);
            conclusion.setRolOMatricula(rol.isEmpty() ? "Integrante del Equipo" : rol);
            conclusion.setTexto(texto);
            conclusion.setFecha(fechaActual);

            dialog.dismiss();

            // Reflejo optimista instantáneo
            if (esEdicion) {
                for (int i = 0; i < conclusionesList.size(); i++) {
                    if (conclusionesList.get(i).getId() != null && conclusionesList.get(i).getId().equals(conclusion.getId())) {
                        conclusionesList.set(i, conclusion);
                        break;
                    }
                }
            } else {
                conclusionesList.add(conclusion);
            }
            adapterPersonales.notifyDataSetChanged();
            actualizarVisibilidadPersonales();

            Toast.makeText(ConclusionesActivity.this, "Guardando conclusión...", Toast.LENGTH_SHORT).show();

            FirebaseManager.getInstance().saveConclusionPersonal(conclusion, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(ConclusionesActivity.this, R.string.msg_conclusion_guardada, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(ConclusionesActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void confirmarEliminarConclusion(ConclusionPersonal item) {
        if (!FirebaseManager.getInstance().canModifyConclusionPersonal(item)) {
            Toast.makeText(this, "Solo puedes eliminar tu propia conclusión personal. Los administradores pueden eliminar cualquiera.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage("¿Deseas eliminar la conclusión personal de " + (item.getNombre() != null ? item.getNombre() : "este integrante") + "?")
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    conclusionesList.remove(item);
                    adapterPersonales.notifyDataSetChanged();
                    actualizarVisibilidadPersonales();

                    Toast.makeText(ConclusionesActivity.this, "Eliminando conclusión...", Toast.LENGTH_SHORT).show();

                    FirebaseManager.getInstance().deleteConclusionPersonal(item, new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(ConclusionesActivity.this, "Conclusión eliminada exitosamente", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(ConclusionesActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  APARTADO 3: LÓGICA DE CONCLUSIONES A MANO
    // ─────────────────────────────────────────────────────────────────────────

    private void gestionarSubidaConclusionMano() {
        if (!FirebaseManager.getInstance().isAdmin()) {
            String currentUid = FirebaseManager.getInstance().getCurrentUserUid();
            String currentEmail = FirebaseManager.getInstance().getCurrentUserEmail();
            ConclusionAMano propia = null;
            for (ConclusionAMano c : conclusionesAManoList) {
                if ((currentUid != null && currentUid.equals(c.getUserId())) ||
                    (currentEmail != null && currentEmail.equalsIgnoreCase(c.getUserId()))) {
                    propia = c;
                    break;
                }
            }
            if (propia != null) {
                mostrarDialogoSubirConclusionMano(propia);
                return;
            }
        }
        mostrarDialogoSubirConclusionMano(null);
    }

    private void mostrarDialogoSubirConclusionMano(ConclusionAMano itemAEditar) {
        if (itemAEditar != null && !FirebaseManager.getInstance().canModifyConclusionAMano(itemAEditar)) {
            Toast.makeText(this, "Solo puedes modificar tu propia conclusión a mano. Los administradores pueden modificar cualquiera.", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedManoDocUri = null;
        selectedManoDocName = null;

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogSubirConclusionAManoBinding dialogBinding = DialogSubirConclusionAManoBinding.inflate(LayoutInflater.from(this));
        dialogManoBindingRef = dialogBinding;
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        boolean esEdicion = (itemAEditar != null);

        if (esEdicion) {
            dialogBinding.tvDialogConclusionManoTitle.setText("Editar Conclusión a Mano");
            dialogBinding.btnGuardarConclusionMano.setText(R.string.btn_guardar);
            dialogBinding.etNombreConclusionMano.setText(itemAEditar.getNombre());
            dialogBinding.etRolConclusionMano.setText(itemAEditar.getMatriculaORol());
            dialogBinding.etObservacionesConclusionMano.setText(itemAEditar.getObservaciones());

            String docActual = itemAEditar.getDocumentoNombre() != null ? itemAEditar.getDocumentoNombre() : "Documento registrado";
            dialogBinding.tvArchivoSeleccionadoMano.setText("Actual: " + docActual + " (Selecciona uno nuevo para reemplazarlo)");
            dialogBinding.tvArchivoSeleccionadoMano.setTextColor(getColor(R.color.steam_cyan_accent));
        } else {
            dialogBinding.tvDialogConclusionManoTitle.setText("Subir Conclusión a Mano");
            dialogBinding.btnGuardarConclusionMano.setText(R.string.btn_guardar);
            dialogBinding.etNombreConclusionMano.setText("");
            dialogBinding.etRolConclusionMano.setText("");
            dialogBinding.etObservacionesConclusionMano.setText("");
            dialogBinding.tvArchivoSeleccionadoMano.setText("Ningún archivo seleccionado");
            dialogBinding.tvArchivoSeleccionadoMano.setTextColor(getColor(R.color.steam_text_muted));
        }

        // Selector de archivo digital (PDF o Imagen)
        dialogBinding.btnSeleccionarDocumentoMano.setOnClickListener(v -> {
            filePickerManoLauncher.launch("*/*");
        });

        dialogBinding.btnCancelarConclusionMano.setOnClickListener(v -> {
            dialogManoBindingRef = null;
            dialog.dismiss();
        });

        dialogBinding.btnGuardarConclusionMano.setOnClickListener(v -> {
            String nombre = dialogBinding.etNombreConclusionMano.getText() != null ? dialogBinding.etNombreConclusionMano.getText().toString().trim() : "";
            String rol = dialogBinding.etRolConclusionMano.getText() != null ? dialogBinding.etRolConclusionMano.getText().toString().trim() : "";
            String obs = dialogBinding.etObservacionesConclusionMano.getText() != null ? dialogBinding.etObservacionesConclusionMano.getText().toString().trim() : "";

            if (nombre.isEmpty()) {
                dialogBinding.tilNombreConclusionMano.setError("Ingresa tu nombre completo");
                return;
            }

            if (!esEdicion && selectedManoDocUri == null) {
                Toast.makeText(ConclusionesActivity.this, R.string.msg_archivo_requerido, Toast.LENGTH_LONG).show();
                return;
            }

            String fechaActual = new SimpleDateFormat("dd 'de' MMMM, yyyy", new Locale("es", "MX")).format(new Date());

            ConclusionAMano conclusion;
            if (esEdicion) {
                conclusion = itemAEditar;
            } else {
                conclusion = new ConclusionAMano();
                String currentUid = FirebaseManager.getInstance().getCurrentUserUid();
                conclusion.setUserId(currentUid != null ? currentUid : "usuario_app");
            }

            conclusion.setNombre(nombre);
            conclusion.setMatriculaORol(rol.isEmpty() ? "Integrante de la Brigada" : rol);
            conclusion.setObservaciones(obs.isEmpty() ? "Conclusión manuscrita individual digitalizada." : obs);
            conclusion.setFecha(fechaActual);

            if (selectedManoDocUri != null) {
                conclusion.setDocumentoNombre(selectedManoDocName != null ? selectedManoDocName : "Conclusion_Manuscrita.pdf");
                conclusion.setDocumentoUrl(selectedManoDocUri.toString());
            }

            dialogManoBindingRef = null;
            dialog.dismiss();

            // Reflejo optimista en la lista
            if (esEdicion) {
                for (int i = 0; i < conclusionesAManoList.size(); i++) {
                    if (conclusionesAManoList.get(i).getId() != null && conclusionesAManoList.get(i).getId().equals(conclusion.getId())) {
                        conclusionesAManoList.set(i, conclusion);
                        break;
                    }
                }
            } else {
                conclusionesAManoList.add(conclusion);
            }
            adapterAMano.notifyDataSetChanged();
            actualizarVisibilidadAMano();

            Toast.makeText(ConclusionesActivity.this, "Guardando conclusión a mano...", Toast.LENGTH_SHORT).show();

            // Guardar metadatos en Firestore
            final Uri uriParaSubir = selectedManoDocUri;
            final String nombreParaSubir = selectedManoDocName;
            FirebaseManager.getInstance().saveConclusionAMano(conclusion, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    if (uriParaSubir != null) {
                        FirebaseManager.getInstance().uploadDocumentoConclusionAMano(
                                conclusion.getId(),
                                uriParaSubir,
                                nombreParaSubir,
                                new FirebaseManager.OnOperationCompleteListener() {
                                    @Override
                                    public void onSuccess() {
                                        Toast.makeText(ConclusionesActivity.this, R.string.msg_conclusion_mano_guardada, Toast.LENGTH_SHORT).show();
                                    }

                                    @Override
                                    public void onError(Exception e) {
                                        Toast.makeText(ConclusionesActivity.this, "Error al subir archivo: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                }
                        );
                    } else {
                        Toast.makeText(ConclusionesActivity.this, R.string.msg_conclusion_mano_guardada, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(ConclusionesActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
    }

    private void confirmarEliminarConclusionMano(ConclusionAMano item) {
        if (!FirebaseManager.getInstance().canModifyConclusionAMano(item)) {
            Toast.makeText(this, "Solo puedes eliminar tu propia conclusión a mano. Los administradores pueden eliminar cualquiera.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage("¿Deseas eliminar el documento de conclusión a mano de " + (item.getNombre() != null ? item.getNombre() : "este usuario") + "?")
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    conclusionesAManoList.remove(item);
                    adapterAMano.notifyDataSetChanged();
                    actualizarVisibilidadAMano();

                    Toast.makeText(ConclusionesActivity.this, "Eliminando documento...", Toast.LENGTH_SHORT).show();

                    FirebaseManager.getInstance().deleteConclusionAMano(item, new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(ConclusionesActivity.this, "Documento de conclusión a mano eliminado", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(ConclusionesActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private void abrirDocumentoMano(ConclusionAMano item) {
        if (item == null || item.getDocumentoUrl() == null || item.getDocumentoUrl().trim().isEmpty()) {
            Toast.makeText(this, "No hay documento adjunto disponible para abrir.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = item.getDocumentoUrl().trim();
        try {
            Uri targetUri = Uri.parse(url);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(targetUri, url.endsWith(".png") || url.endsWith(".jpg") || url.endsWith(".jpeg") ? "image/*" : "application/pdf");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e1) {
            try {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(webIntent);
            } catch (Exception e2) {
                try {
                    String docsViewer = "https://docs.google.com/viewer?url=" + Uri.encode(url);
                    Intent docIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(docsViewer));
                    docIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(docIntent);
                } catch (Exception e3) {
                    Toast.makeText(this, "No se pudo abrir el documento adjunto (" + (item.getDocumentoNombre() != null ? item.getDocumentoNombre() : "") + ")", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private String obtenerNombreArchivo(Uri uri) {
        String resultado = null;
        if ("content".equalsIgnoreCase(uri.getScheme())) {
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
        return (resultado != null && !resultado.isEmpty()) ? resultado : "Conclusion_Manuscrita_" + System.currentTimeMillis() + ".pdf";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registrationPersonales != null) {
            registrationPersonales.remove();
        }
        if (registrationAMano != null) {
            registrationAMano.remove();
        }
        binding = null;
    }
}
