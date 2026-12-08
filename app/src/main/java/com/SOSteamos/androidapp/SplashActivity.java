package com.SOSteamos.androidapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.SOSteamos.androidapp.databinding.ActivitySplashBinding;

/**
 * SplashActivity – Portada de la aplicación Steam OS.
 *
 * Muestra el nombre del proyecto, el equipo y la materia.
 * Al presionar cualquier parte de la pantalla, navega al menú
 * de autenticación (AuthMenuActivity).
 *
 * El texto "Presiona para continuar" tiene una animación de
 * alfa pulsante para guiar al usuario.
 */
public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private ValueAnimator pulseAnimator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflar el layout con ViewBinding
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Iniciar animación pulsante en el texto "Presiona para continuar"
        startPulseAnimation();

        // Cualquier toque en la pantalla lleva al menú de autenticación
        binding.splashRoot.setOnClickListener(v -> navigateToAuthMenu());
    }

    /**
     * Inicia una animación alfa pulsante en el texto de instrucción.
     * Ciclo: 1.0 → 0.3 → 1.0, repetición infinita.
     */
    private void startPulseAnimation() {
        pulseAnimator = ObjectAnimator.ofFloat(binding.tvTapToContinue, View.ALPHA, 1f, 0.25f);
        pulseAnimator.setDuration(1100);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimator.start();
    }

    /**
     * Navega a la pantalla correspondiente según el estado de la sesión:
     * Si el usuario ya está autenticado, va directamente a MainActivity.
     * Si no ha iniciado sesión, va a AuthMenuActivity.
     */
     private void navigateToAuthMenu() {
        // Detener la animación antes de navegar
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }

        // Fundir la pantalla de portada al navegar
        binding.splashRoot.animate()
                .alpha(0f)
                .setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        // Justo después de hacer clic en la portada de inicio -> Integrantes del equipo
                        Intent intent = new Intent(SplashActivity.this, IntegrantesActivity.class);
                        intent.putExtra("EXTRA_FROM_SPLASH", true);
                        startActivity(intent);
                        // Animación de transición suave
                        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                        finish(); // Terminar la portada para que no vuelva con Back
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
        }
        binding = null;
    }
}
