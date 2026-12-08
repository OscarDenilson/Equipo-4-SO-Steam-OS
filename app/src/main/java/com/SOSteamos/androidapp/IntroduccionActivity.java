package com.SOSteamos.androidapp;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityOptionsCompat;
import com.SOSteamos.androidapp.databinding.ActivityIntroduccionBinding;

/**
 * IntroduccionActivity: Pantalla de introducción obligatoria tras iniciar sesión.
 * Presenta el contexto, objetivos y alcance del proyecto SteamOS.
 * Al hacer clic en "Ingresar y Continuar", lleva al usuario al menú
 * principal (MainActivity) donde se encuentran todos los apartados.
 * También es accesible como el primer apartado del menú principal.
 */
public class IntroduccionActivity extends AppCompatActivity {

    public static final String EXTRA_FROM_LOGIN = "EXTRA_FROM_LOGIN";
    private ActivityIntroduccionBinding binding;
    private boolean isFromLogin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        isFromLogin = getIntent().getBooleanExtra(EXTRA_FROM_LOGIN, false);

        binding = ActivityIntroduccionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupListeners();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarIntroduccion);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbarIntroduccion.setNavigationOnClickListener(v -> irAZonaPrincipal());
    }

    private void setupListeners() {
        binding.btnIngresarApartados.setOnClickListener(v -> irAZonaPrincipal());
    }

    private void irAZonaPrincipal() {
        if (isFromLogin) {
            com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            Intent intent;
            if (currentUser != null) {
                intent = new Intent(this, MainActivity.class);
            } else {
                intent = new Intent(this, AuthMenuActivity.class);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            ActivityOptionsCompat options = ActivityOptionsCompat.makeCustomAnimation(this, android.R.anim.fade_in, android.R.anim.fade_out);
            startActivity(intent, options.toBundle());
            finish();
        } else {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }
}
