package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.SOSteamos.androidapp.databinding.ActivityMainBinding;

/**
 * MainActivity: Menú Principal tras autenticación con el título
 * "Sistema Operativo: Steam OS" y accesos a Integrantes, Fundamentales y Proyecto.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean isGuestMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        isGuestMode = getIntent().getBooleanExtra("EXTRA_GUEST_MODE", false);

        // 1. Inflar el layout con ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 2. Configurar la barra superior
        setSupportActionBar(binding.topAppBar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // 3. Mostrar información del usuario autenticado
        cargarDatosUsuario();

        // 4. Configurar eventos de navegación hacia cada sección
        setupMenuListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null && !isGuestMode) {
            cerrarSesion();
        } else {
            cargarDatosUsuario();
        }
    }

    private void cargarDatosUsuario() {
        if (isGuestMode) {
            binding.tvUserName.setText(getString(R.string.user_name_label, "Invitado (Modo Demo)"));
            binding.tvUserEmail.setText(getString(R.string.user_email_label, "invitado@steamos.local"));
            return;
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String displayName = currentUser.getDisplayName();
            String email = currentUser.getEmail();

            if (displayName != null && !displayName.trim().isEmpty()) {
                binding.tvUserName.setText(getString(R.string.user_name_label, displayName));
            } else {
                binding.tvUserName.setText(getString(R.string.user_name_label, "Usuario Steam"));
            }

            if (email != null && !email.trim().isEmpty()) {
                binding.tvUserEmail.setText(getString(R.string.user_email_label, email));
            } else {
                binding.tvUserEmail.setText(getString(R.string.user_email_label, "Sin correo"));
            }
        }
    }

    private void setupMenuListeners() {
        // --- 0. Módulo Introducción (Primera Opción) ---
        binding.btnIntroduccion.setOnClickListener(v -> abrirIntroduccion());
        binding.cardIntroduccion.setOnClickListener(v -> abrirIntroduccion());

        // --- 1. Módulo Integrantes ---
        binding.btnIntegrantes.setOnClickListener(v -> abrirIntegrantes());
        binding.cardIntegrantes.setOnClickListener(v -> abrirIntegrantes());

        // --- 2. Módulo Fundamentales ---
        binding.btnFundamentales.setOnClickListener(v -> abrirFundamentales());
        binding.cardFundamentales.setOnClickListener(v -> abrirFundamentales());

        // --- 3. Módulo Proyecto ---
        binding.btnProyecto.setOnClickListener(v -> abrirProyecto());
        binding.cardProyecto.setOnClickListener(v -> abrirProyecto());

        // --- 4. Módulo Conclusiones ---
        binding.btnConclusiones.setOnClickListener(v -> abrirConclusiones());
        binding.cardConclusiones.setOnClickListener(v -> abrirConclusiones());

        // --- 5. Módulo Referencias Bibliográficas (Al final) ---
        binding.btnReferencias.setOnClickListener(v -> abrirReferencias());
        binding.cardReferencias.setOnClickListener(v -> abrirReferencias());

        // --- Cerrar Sesión ---
        binding.btnLogout.setOnClickListener(v -> cerrarSesion());
    }

    private void abrirIntroduccion() {
        Intent intent = new Intent(this, IntroduccionActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void abrirIntegrantes() {
        Intent intent = new Intent(this, IntegrantesActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void abrirFundamentales() {
        Intent intent = new Intent(this, FundamentalesActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void abrirProyecto() {
        Intent intent = new Intent(this, ProyectoActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void abrirConclusiones() {
        Intent intent = new Intent(this, ConclusionesActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void abrirReferencias() {
        Intent intent = new Intent(this, ReferenciasActivity.class);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
    }

    private void cerrarSesion() {
        FirebaseAuth.getInstance().signOut();
        Intent intent = new Intent(this, AuthMenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
        startActivity(intent, options.toBundle());
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
