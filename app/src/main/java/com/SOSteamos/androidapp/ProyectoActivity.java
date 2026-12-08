package com.SOSteamos.androidapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.SOSteamos.androidapp.databinding.ActivityProyectoBinding;

/**
 * ProyectoActivity: Módulo educativo e investigativo del Proyecto Integrador
 * enfocado en la arquitectura, características, compatibilidad y ecosistema
 * del sistema operativo SteamOS de Valve Corporation.
 */
public class ProyectoActivity extends AppCompatActivity {

    private static final String STEAMOS_OFFICIAL_URL = "https://store.steampowered.com/steamos/?l=spanish";

    private ActivityProyectoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityProyectoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1. Configurar barra de herramientas superior
        setupToolbar();

        // 2. Configurar botón hacia la web oficial de SteamOS
        setupOfficialWebButton();

        // 3. Configurar navegación rápida por categorías / Chips
        setupCategoryChips();

        // 4. Configurar botón de retorno
        binding.btnVolverMenu.setOnClickListener(v -> cerrarConTransicion());
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> cerrarConTransicion());
    }

    private void setupOfficialWebButton() {
        binding.btnVisitarSitioOficial.setOnClickListener(v -> {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(STEAMOS_OFFICIAL_URL));
                startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(this, "No se pudo abrir el navegador web.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupCategoryChips() {
        binding.chipGroupCategorias.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                binding.chipTodos.setChecked(true);
                return;
            }

            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipTodos) {
                mostrarTodasLasSecciones();
            } else if (checkedId == R.id.chipGeneral) {
                filtrarOSaltar(binding.cardSec1General);
            } else if (checkedId == R.id.chipCaracteristicas) {
                filtrarOSaltar(binding.cardSec2Caracteristicas);
            } else if (checkedId == R.id.chipProton) {
                filtrarOSaltar(binding.cardSec3Proton);
            } else if (checkedId == R.id.chipArquitectura) {
                filtrarOSaltar(binding.cardSec4Arquitectura);
            } else if (checkedId == R.id.chipEscritorio) {
                filtrarOSaltar(binding.cardSec5Escritorio);
            } else if (checkedId == R.id.chipDispositivos) {
                filtrarOSaltar(binding.cardSec6Dispositivos);
            } else if (checkedId == R.id.chipPunto1) {
                filtrarOSaltar(binding.cardSec7Desempeno);
            } else if (checkedId == R.id.chipPunto2) {
                filtrarOSaltar(binding.cardSec8Multitarea);
            } else if (checkedId == R.id.chipPunto3) {
                filtrarOSaltar(binding.cardSec9Almacenaje);
            } else if (checkedId == R.id.chipPunto4) {
                filtrarOSaltar(binding.cardSec10Redes);
            }
        });
    }

    private void mostrarTodasLasSecciones() {
        binding.cardSec1General.setVisibility(View.VISIBLE);
        binding.cardSec2Caracteristicas.setVisibility(View.VISIBLE);
        binding.cardSec3Proton.setVisibility(View.VISIBLE);
        binding.cardSec4Arquitectura.setVisibility(View.VISIBLE);
        binding.cardSec5Escritorio.setVisibility(View.VISIBLE);
        binding.cardSec6Dispositivos.setVisibility(View.VISIBLE);
        binding.cardSec7Desempeno.setVisibility(View.VISIBLE);
        binding.cardSec8Multitarea.setVisibility(View.VISIBLE);
        binding.cardSec9Almacenaje.setVisibility(View.VISIBLE);
        binding.cardSec10Redes.setVisibility(View.VISIBLE);

        binding.nestedScrollView.post(() -> binding.nestedScrollView.smoothScrollTo(0, 0));
    }

    private void filtrarOSaltar(View targetCard) {
        // Habilitar visibilidad de todas las tarjetas para mantener continuidad
        binding.cardSec1General.setVisibility(View.VISIBLE);
        binding.cardSec2Caracteristicas.setVisibility(View.VISIBLE);
        binding.cardSec3Proton.setVisibility(View.VISIBLE);
        binding.cardSec4Arquitectura.setVisibility(View.VISIBLE);
        binding.cardSec5Escritorio.setVisibility(View.VISIBLE);
        binding.cardSec6Dispositivos.setVisibility(View.VISIBLE);
        binding.cardSec7Desempeno.setVisibility(View.VISIBLE);
        binding.cardSec8Multitarea.setVisibility(View.VISIBLE);
        binding.cardSec9Almacenaje.setVisibility(View.VISIBLE);
        binding.cardSec10Redes.setVisibility(View.VISIBLE);

        // Desplazar suavemente hacia la sección seleccionada
        binding.nestedScrollView.post(() -> {
            int top = targetCard.getTop() - 20;
            if (top < 0) top = 0;
            binding.nestedScrollView.smoothScrollTo(0, top);
        });
    }

    private void cerrarConTransicion() {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
