package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.SOSteamos.androidapp.databinding.ActivityAuthMenuBinding;

/**
 * AuthMenuActivity – Menú principal de autenticación.
 *
 * Presenta dos opciones al usuario:
 *   1. Iniciar Sesión  → LoginActivity
 *   2. Registrarse     → RegisterActivity
 *
 * Esta pantalla es el destino al que regresa el usuario tras
 * completar o cancelar el registro (RegisterActivity hace finish()).
 */
public class AuthMenuActivity extends AppCompatActivity {

    private ActivityAuthMenuBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflar el layout con ViewBinding
        binding = ActivityAuthMenuBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Botón "Iniciar Sesión" → LoginActivity
        binding.btnGoToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(AuthMenuActivity.this, LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });

        // Botón "Registrarse" → RegisterActivity
        binding.btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(AuthMenuActivity.this, RegisterActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);
        });

        // Botón "Explorar como Invitado" → IntroduccionActivity con modo demo
        binding.btnGuestMode.setOnClickListener(v -> {
            Intent intent = new Intent(AuthMenuActivity.this, IntroduccionActivity.class);
            intent.putExtra("EXTRA_GUEST_MODE", true);
            intent.putExtra(IntroduccionActivity.EXTRA_FROM_LOGIN, true);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
