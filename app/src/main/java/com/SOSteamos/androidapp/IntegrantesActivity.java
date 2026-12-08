package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.SOSteamos.androidapp.adapters.IntegrantesAdapter;
import com.SOSteamos.androidapp.data.FirebaseManager;
import com.SOSteamos.androidapp.databinding.ActivityIntegrantesBinding;
import com.SOSteamos.androidapp.databinding.DialogEditIntegranteBinding;
import com.SOSteamos.androidapp.databinding.DialogParticipacionBinding;
import com.SOSteamos.androidapp.models.Integrante;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

/**
 * IntegrantesActivity: Presenta la tabla del equipo con las 4 columnas requeridas.
 * Soporta edición, creación (máx 1 por usuario), eliminación y modificación de participación (admin).
 */
public class IntegrantesActivity extends AppCompatActivity {

    private ActivityIntegrantesBinding binding;
    private ListenerRegistration registration;
    public static final String EXTRA_FROM_SPLASH = "EXTRA_FROM_SPLASH";
    private final List<Integrante> integrantesList = new ArrayList<>();
    private IntegrantesAdapter adapter;
    private boolean userHasCard = false;
    private boolean isFromSplash = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        isFromSplash = getIntent().getBooleanExtra(EXTRA_FROM_SPLASH, false);

        binding = ActivityIntegrantesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Configurar Toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> {
            if (isFromSplash) {
                irAIntroduccion();
            } else {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        // Botones para continuar a la Introducción si se proviene de la portada de inicio
        if (isFromSplash) {
            binding.btnContinuarIntroduccion.setVisibility(View.VISIBLE);
            binding.btnContinuarIntroduccionBottom.setVisibility(View.VISIBLE);
            binding.btnContinuarIntroduccion.setOnClickListener(v -> irAIntroduccion());
            binding.btnContinuarIntroduccionBottom.setOnClickListener(v -> irAIntroduccion());
        }

        // Configurar Badge de rol
        if (FirebaseManager.getInstance().isAdmin()) {
            binding.tvRoleBadge.setText(R.string.admin_badge);
            binding.tvRoleBadge.setTextColor(getResources().getColor(R.color.steam_online_green));
        } else {
            binding.tvRoleBadge.setText("USUARIO");
            binding.tvRoleBadge.setTextColor(getResources().getColor(R.color.steam_cyan_accent));
        }

        setupRecyclerView();
        setupFab();
        iniciarEscuchaFirestore();
    }

    private void irAIntroduccion() {
        Intent intent = new Intent(IntegrantesActivity.this, IntroduccionActivity.class);
        intent.putExtra(IntroduccionActivity.EXTRA_FROM_LOGIN, true);
        intent.putExtra(EXTRA_FROM_SPLASH, true);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void setupRecyclerView() {
        adapter = new IntegrantesAdapter(
                integrantesList,
                this::abrirDetalleIntegrante,
                new IntegrantesAdapter.OnIntegranteActionListener() {
                    @Override
                    public void onEdit(Integrante integrante) {
                        if (FirebaseManager.getInstance().isAdmin() ||
                                FirebaseManager.getInstance().isOwner(integrante.getUid())) {
                            mostrarDialogoEditar(integrante);
                        } else {
                            Toast.makeText(IntegrantesActivity.this, "Solo puedes editar tu propia sección.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onDelete(Integrante integrante) {
                        if (FirebaseManager.getInstance().isAdmin() ||
                                FirebaseManager.getInstance().isOwner(integrante.getUid())) {
                            mostrarDialogoConfirmarEliminar(integrante);
                        } else {
                            Toast.makeText(IntegrantesActivity.this, "Solo puedes eliminar tu propia sección.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onChangePercentage(Integrante integrante) {
                        if (FirebaseManager.getInstance().isAdmin()) {
                            mostrarDialogoCambiarPorcentaje(integrante);
                        } else {
                            Toast.makeText(IntegrantesActivity.this, "Solo administradores pueden cambiar la participación.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        binding.rvIntegrantes.setLayoutManager(new LinearLayoutManager(this));
        binding.rvIntegrantes.setAdapter(adapter);
    }

    private void setupFab() {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean hasOwnSection = FirebaseManager.getInstance().userHasOwnSection(integrantesList);
        binding.fabCrearApartado.setVisibility((isAdmin || !hasOwnSection) ? View.VISIBLE : View.GONE);

        binding.fabCrearApartado.setOnClickListener(v -> {
            if (FirebaseManager.getInstance().isAdmin()) {
                // Admin siempre puede crear múltiples integrantes
                mostrarDialogoCrear();
            } else {
                // Usuario normal solo si aún no tiene su sección
                if (!FirebaseManager.getInstance().userHasOwnSection(integrantesList)) {
                    mostrarDialogoCrearPropio();
                } else {
                    binding.fabCrearApartado.setVisibility(View.GONE);
                    android.widget.Toast.makeText(IntegrantesActivity.this,
                            "Ya tienes tu sección creada. Puedes editarla desde la lista.",
                            android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void iniciarEscuchaFirestore() {
        binding.progressBarIntegrantes.setVisibility(View.VISIBLE);

        registration = FirebaseManager.getInstance().listenIntegrantes(new FirebaseManager.OnIntegrantesChangedListener() {
            @Override
            public void onIntegrantesChanged(List<Integrante> integrantes) {
                binding.progressBarIntegrantes.setVisibility(View.GONE);
                integrantesList.clear();
                if (integrantes != null) {
                    integrantesList.addAll(integrantes);
                }
                // Ordenar automáticamente alfabéticamente por el campo del nombre
                integrantesList.sort((a, b) -> {
                    String nomA = a.getNombre() != null ? a.getNombre().trim() : "";
                    String nomB = b.getNombre() != null ? b.getNombre().trim() : "";
                    return nomA.compareToIgnoreCase(nomB);
                });
                adapter.notifyDataSetChanged();

                // Admin siempre ve el FAB para crear más integrantes; usuario normal lo ve solo si aún no tiene su sección
                boolean isAdmin = FirebaseManager.getInstance().isAdmin();
                boolean hasOwnSection = FirebaseManager.getInstance().userHasOwnSection(integrantesList);
                binding.fabCrearApartado.setVisibility(
                        (isAdmin || !hasOwnSection) ? View.VISIBLE : View.GONE
                );
            }

            @Override
            public void onError(Exception e) {
                binding.progressBarIntegrantes.setVisibility(View.GONE);
                Toast.makeText(IntegrantesActivity.this, "Error al cargar integrantes: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirDetalleIntegrante(Integrante integrante) {
        Intent intent = new Intent(this, DetalleIntegranteActivity.class);
        intent.putExtra("EXTRA_INTEGRANTE", integrante);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    // ─── Diálogo: Crear Apartado ────────────────────────────────────────

    private void mostrarDialogoCrear() {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden crear apartados.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogEditIntegranteBinding dialogBinding = DialogEditIntegranteBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        dialogBinding.tvDialogTitle.setText(R.string.dialog_crear_apartado_title);

        dialogBinding.btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnGuardar.setOnClickListener(v -> {
            String nombre = dialogBinding.etNombre.getText() != null ? dialogBinding.etNombre.getText().toString().trim() : "";
            String matricula = dialogBinding.etMatricula.getText() != null ? dialogBinding.etMatricula.getText().toString().trim() : "";
            String rol = dialogBinding.etRol.getText() != null ? dialogBinding.etRol.getText().toString().trim() : "";

            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.setError(getString(R.string.error_empty_name));
                return;
            }
            if (matricula.isEmpty()) {
                dialogBinding.tilMatricula.setError("Ingresa la matrícula");
                return;
            }
            if (rol.isEmpty()) {
                rol = "Miembro del Equipo";
            }

            // Generar identificador único nuevo para permitir que el admin cree más de un integrante
            String newId = "member_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
            Integrante nuevo = new Integrante();
            nuevo.setId(newId);
            nuevo.setUid(newId);
            nuevo.setNombre(nombre);
            nuevo.setMatricula(matricula);
            nuevo.setRol(rol);
            nuevo.setPorcentajeParticipacion(100);

            dialog.dismiss();

            FirebaseManager.getInstance().saveIntegrante(nuevo, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(IntegrantesActivity.this, R.string.msg_apartado_creado, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(IntegrantesActivity.this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // ─── Diálogo: Editar Apartado ───────────────────────────────────────

    private void mostrarDialogoEditar(Integrante integrante) {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(integrante.getUid());
        if (!isAdmin && !isOwner) {
            Toast.makeText(this, "Solo puedes editar tu propia sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogEditIntegranteBinding dialogBinding = DialogEditIntegranteBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        dialogBinding.tvDialogTitle.setText(R.string.dialog_editar_apartado_title);
        dialogBinding.etNombre.setText(integrante.getNombre());
        dialogBinding.etMatricula.setText(integrante.getMatricula());
        dialogBinding.etRol.setText(integrante.getRol());

        dialogBinding.btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnGuardar.setOnClickListener(v -> {
            String nombre = dialogBinding.etNombre.getText() != null ? dialogBinding.etNombre.getText().toString().trim() : "";
            String matricula = dialogBinding.etMatricula.getText() != null ? dialogBinding.etMatricula.getText().toString().trim() : "";
            String rol = dialogBinding.etRol.getText() != null ? dialogBinding.etRol.getText().toString().trim() : "";

            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.setError(getString(R.string.error_empty_name));
                return;
            }
            if (matricula.isEmpty()) {
                dialogBinding.tilMatricula.setError("Ingresa la matrícula");
                return;
            }
            if (rol.isEmpty()) {
                rol = "Miembro del Equipo";
            }

            integrante.setNombre(nombre);
            integrante.setMatricula(matricula);
            integrante.setRol(rol);

            dialog.dismiss();

            FirebaseManager.getInstance().saveIntegrante(integrante, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(IntegrantesActivity.this, R.string.msg_apartado_actualizado, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(IntegrantesActivity.this, "Error al actualizar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // ─── Diálogo: Crear sección propia (usuario normal) ─────────────────

    private void mostrarDialogoCrearPropio() {
        String currentUid = FirebaseManager.getInstance().getCurrentUserUid();
        if (currentUid == null) {
            Toast.makeText(this, "Debes iniciar sesión para crear tu sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogEditIntegranteBinding dialogBinding = DialogEditIntegranteBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        dialogBinding.tvDialogTitle.setText("Crear mi sección");

        dialogBinding.btnCancelar.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnGuardar.setOnClickListener(v -> {
            String nombre = dialogBinding.etNombre.getText() != null ? dialogBinding.etNombre.getText().toString().trim() : "";
            String matricula = dialogBinding.etMatricula.getText() != null ? dialogBinding.etMatricula.getText().toString().trim() : "";
            String rol = dialogBinding.etRol.getText() != null ? dialogBinding.etRol.getText().toString().trim() : "";

            if (nombre.isEmpty()) {
                dialogBinding.tilNombre.setError(getString(R.string.error_empty_name));
                return;
            }
            if (matricula.isEmpty()) {
                dialogBinding.tilMatricula.setError("Ingresa tu matrícula");
                return;
            }
            if (rol.isEmpty()) {
                rol = "Miembro del Equipo";
            }

            Integrante nuevo = new Integrante();
            nuevo.setId(currentUid);
            nuevo.setUid(currentUid);
            nuevo.setNombre(nombre);
            nuevo.setMatricula(matricula);
            nuevo.setRol(rol);
            nuevo.setPorcentajeParticipacion(100);

            dialog.dismiss();

            // Para los usuarios no admins, una vez creado un integrante el botón de nuevo integrante desaparece
            binding.fabCrearApartado.setVisibility(View.GONE);

            FirebaseManager.getInstance().saveIntegrante(nuevo, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(IntegrantesActivity.this, "¡Tu sección fue creada! Ahora puedes subir tus archivos.", Toast.LENGTH_LONG).show();
                }

                @Override
                public void onError(Exception e) {
                    boolean isAdmin = FirebaseManager.getInstance().isAdmin();
                    boolean hasOwnSection = FirebaseManager.getInstance().userHasOwnSection(integrantesList);
                    binding.fabCrearApartado.setVisibility((isAdmin || !hasOwnSection) ? View.VISIBLE : View.GONE);
                    Toast.makeText(IntegrantesActivity.this, "Error al crear tu sección: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    // ─── Diálogo: Confirmar Eliminación ─────────────────────────────────

    private void mostrarDialogoConfirmarEliminar(Integrante integrante) {
        boolean isAdmin = FirebaseManager.getInstance().isAdmin();
        boolean isOwner = FirebaseManager.getInstance().isOwner(integrante.getUid());
        if (!isAdmin && !isOwner) {
            Toast.makeText(this, "Solo puedes eliminar tu propia sección.", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_mensaje)
                .setNegativeButton(R.string.btn_cancelar, null)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> {
                    FirebaseManager.getInstance().deleteIntegrante(integrante.getId(), integrante.getUid(), new FirebaseManager.OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            Toast.makeText(IntegrantesActivity.this, R.string.msg_apartado_eliminado, Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onError(Exception e) {
                            Toast.makeText(IntegrantesActivity.this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    // ─── Diálogo: Modificar Porcentaje (Solo Admin: 0-200%) ──────────────

    private void mostrarDialogoCambiarPorcentaje(Integrante integrante) {
        if (!FirebaseManager.getInstance().isAdmin()) {
            Toast.makeText(this, "Solo administradores pueden modificar la participación.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogParticipacionBinding dialogBinding = DialogParticipacionBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());
        AlertDialog dialog = builder.create();

        dialogBinding.tvTargetMember.setText("Integrante: " + integrante.getNombre());
        dialogBinding.etPorcentaje.setText(String.valueOf(integrante.getPorcentajeParticipacion()));

        dialogBinding.btnCancelarPart.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.btnGuardarPart.setOnClickListener(v -> {
            String partStr = dialogBinding.etPorcentaje.getText() != null ? dialogBinding.etPorcentaje.getText().toString().trim() : "";
            if (partStr.isEmpty()) {
                dialogBinding.tilPorcentaje.setError("Ingresa un porcentaje");
                return;
            }

            int valor;
            try {
                valor = Integer.parseInt(partStr);
            } catch (NumberFormatException e) {
                dialogBinding.tilPorcentaje.setError("Debe ser un número entero");
                return;
            }

            if (valor < 0 || valor > 200) {
                dialogBinding.tilPorcentaje.setError("El porcentaje debe estar entre 0% y 200%");
                return;
            }

            dialog.dismiss();

            FirebaseManager.getInstance().updateParticipacion(integrante.getId(), valor, new FirebaseManager.OnOperationCompleteListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(IntegrantesActivity.this, "Porcentaje actualizado a " + valor + "%", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(Exception e) {
                    Toast.makeText(IntegrantesActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registration != null) {
            registration.remove();
        }
        binding = null;
    }
}
