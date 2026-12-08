package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.SOSteamos.androidapp.databinding.ActivityLoginBinding;

/**
 * LoginActivity – Inicio de Sesión con Firebase Authentication.
 *
 * El usuario ingresa su correo electrónico y contraseña.
 * Firebase Authentication valida las credenciales.
 *   • Éxito  → Navega a MainActivity (pantalla principal)
 *   • Error  → Muestra mensaje de error en pantalla
 *
 * Al presionar "Volver" regresa al menú de autenticación.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    /** Instancia de Firebase Authentication */
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflar el layout con ViewBinding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Configurar listeners
        setupListeners();
    }

    /**
     * Verifica si ya existe una sesión activa al iniciar la activity.
     * Si el usuario ya está autenticado, lo lleva directamente a MainActivity.
     */
    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Ya hay sesión activa → ir a pantalla principal
            goToMainActivity();
        }
    }

    /**
     * Configura los eventos de clic para los componentes de la UI.
     */
    private void setupListeners() {
        // Botón "Iniciar Sesión"
        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        // Enlace "← Volver al menú"
        binding.tvBackToMenu.setOnClickListener(v -> {
            finish(); // Regresa a AuthMenuActivity
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });
    }

    /**
     * Valida los campos y llama a Firebase para autenticar al usuario.
     */
    private void attemptLogin() {
        // Limpiar error previo
        hideError();

        String email = getFieldText(binding.etEmail);
        String password = getFieldText(binding.etPassword);

        // Validar campos vacíos
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError(getString(R.string.error_empty_email));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError(getString(R.string.error_empty_password));
            return;
        }

        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);

        // Mostrar indicador de carga
        showLoading(true);

        // ─── Firebase: Iniciar Sesión ───────────────────────────────────────
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        // Inicio de sesión exitoso
                        Toast.makeText(this,
                                getString(R.string.login_success),
                                Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else {
                        // Si es cuenta de administrador predefinida y falló el login, intentamos crearla automáticamente
                        if (esCuentaAdminPredefinida(email, password)) {
                            crearCuentaAdminYEntrar(email, password);
                            return;
                        }

                        // Error de autenticación descriptivo
                        String errorMsg = getString(R.string.login_failed);
                        if (task.getException() != null) {
                            String rawMsg = task.getException().getMessage();
                            if (rawMsg != null && rawMsg.contains("CONFIGURATION_NOT_FOUND")) {
                                errorMsg = "Debes activar 'Correo y contraseña' en Firebase Console > Authentication > Métodos de inicio de sesión.";
                            } else if (rawMsg != null && (rawMsg.contains("INVALID_LOGIN_CREDENTIALS") || rawMsg.contains("wrong-password") || rawMsg.contains("user-not-found"))) {
                                errorMsg = "Credenciales incorrectas o usuario no registrado.";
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

    private boolean esCuentaAdminPredefinida(String email, String password) {
        if (email == null || password == null) return false;
        String e = email.trim().toLowerCase();
        if (e.equals("oscar@gmail.com") && password.equals("111011")) return true;
        if (e.equals("emiliano@gmail.com") && password.equals("Emi123")) return true;
        return false;
    }

    private void crearCuentaAdminYEntrar(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, regTask -> {
                    showLoading(false);
                    if (regTask.isSuccessful()) {
                        Toast.makeText(this, "Cuenta de Administrador activada con éxito", Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else {
                        String msg = regTask.getException() != null ? regTask.getException().getMessage() : getString(R.string.login_failed);
                        showError(msg);
                    }
                });
    }

    /**
     * Navega a MainActivity y limpia el stack de actividades de auth.
     */
    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, IntroduccionActivity.class);
        intent.putExtra(IntroduccionActivity.EXTRA_FROM_LOGIN, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    // ── Métodos auxiliares de UI ─────────────────────────────────────────────

    private String getFieldText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void showLoading(boolean isLoading) {
        binding.progressLogin.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
    }

    private void showError(String message) {
        binding.tvLoginError.setText(message);
        binding.tvLoginError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        binding.tvLoginError.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
