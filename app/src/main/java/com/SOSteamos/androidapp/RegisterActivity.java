package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.SOSteamos.androidapp.databinding.ActivityRegisterBinding;

/**
 * RegisterActivity – Registro de nueva cuenta con Firebase Authentication.
 *
 * El usuario ingresa: nombre, correo electrónico, contraseña y confirmación.
 * Firebase Authentication crea la nueva cuenta.
 *   • Éxito  → Cierra la pantalla (finish) → regresa a AuthMenuActivity
 *   • Error  → Muestra mensaje de error en pantalla
 *
 * Flujo de retorno: RegisterActivity.finish() → AuthMenuActivity (menú principal)
 */
public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;

    /** Instancia de Firebase Authentication */
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflar el layout con ViewBinding
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Configurar listeners
        setupListeners();
    }

    /**
     * Configura los eventos de clic para los componentes de la UI.
     */
    private void setupListeners() {
        // Botón "Crear Cuenta"
        binding.btnRegister.setOnClickListener(v -> attemptRegister());

        // Enlace "← Volver al menú"
        binding.tvBackToMenu.setOnClickListener(v -> {
            finish(); // Regresa a AuthMenuActivity
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    /**
     * Valida los campos del formulario y llama a Firebase para crear la cuenta.
     */
    private void attemptRegister() {
        // Limpiar errores previos
        hideError();
        clearFieldErrors();

        String name    = getFieldText(binding.etName);
        String email   = getFieldText(binding.etEmail);
        String pass    = getFieldText(binding.etPassword);
        String confirm = getFieldText(binding.etConfirmPassword);

        // ── Validaciones de campos ────────────────────────────────────────────
        if (TextUtils.isEmpty(name)) {
            binding.tilName.setError(getString(R.string.error_empty_name));
            return;
        }
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError(getString(R.string.error_empty_email));
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            binding.tilPassword.setError(getString(R.string.error_empty_password));
            return;
        }
        if (pass.length() < 6) {
            binding.tilPassword.setError(getString(R.string.error_short_password));
            return;
        }
        if (!pass.equals(confirm)) {
            binding.tilConfirmPassword.setError(getString(R.string.error_password_mismatch));
            return;
        }

        // Mostrar indicador de carga
        showLoading(true);

        // ─── Firebase: Crear nueva cuenta ───────────────────────────────────
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(name)
                                    .build();
                            firebaseUser.updateProfile(profileUpdates);
                        }

                        // Registro exitoso — mostrar mensaje y volver al menú auth
                        Toast.makeText(this,
                                getString(R.string.register_success, name),
                                Toast.LENGTH_LONG).show();

                        // Opcional: cerrar sesión inmediatamente para que el usuario
                        // inicie sesión de forma explícita desde el menú.
                        mAuth.signOut();

                        // Regresar a AuthMenuActivity (finish elimina esta pantalla del stack)
                        finish();
                        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
                    } else {
                        // Error al registrar — mostrar mensaje descriptivo
                        String errorMsg = getString(R.string.register_failed);
                        if (task.getException() != null) {
                            String rawMsg = task.getException().getMessage();
                            if (rawMsg != null && rawMsg.contains("CONFIGURATION_NOT_FOUND")) {
                                errorMsg = "Debes activar 'Correo y contraseña' en Firebase Console > Authentication > Métodos de inicio de sesión.";
                            } else if (rawMsg != null && (rawMsg.contains("EMAIL_EXISTS") || rawMsg.contains("already in use"))) {
                                errorMsg = "Este correo ya está registrado. Prueba a iniciar sesión.";
                            } else if (rawMsg != null && rawMsg.contains("network error")) {
                                errorMsg = "Error de conexión de red. Comprueba tu conexión a Internet.";
                            } else {
                                errorMsg = task.getException().getLocalizedMessage();
                            }
                        }
                        showError(errorMsg);
                    }
                });
    }

    // ── Métodos auxiliares de UI ─────────────────────────────────────────────

    private String getFieldText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showLoading(boolean isLoading) {
        binding.progressRegister.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!isLoading);
    }

    private void showError(String message) {
        binding.tvRegisterError.setText(message);
        binding.tvRegisterError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        binding.tvRegisterError.setVisibility(View.GONE);
    }

    private void clearFieldErrors() {
        binding.tilName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
