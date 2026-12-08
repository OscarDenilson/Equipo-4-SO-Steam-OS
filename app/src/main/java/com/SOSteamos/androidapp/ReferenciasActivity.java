package com.SOSteamos.androidapp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.SOSteamos.androidapp.adapters.ReferenciasAdapter;
import com.SOSteamos.androidapp.data.ReferenciasDataRepository;
import com.SOSteamos.androidapp.databinding.ActivityReferenciasBinding;
import com.SOSteamos.androidapp.models.LibroReferencia;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * ReferenciasActivity: Sección final de la aplicación donde se presentan
 * todas las referencias bibliográficas de libros de texto utilizados
 * en formato APA 7.ª edición.
 */
public class ReferenciasActivity extends AppCompatActivity {

    private ActivityReferenciasBinding binding;
    private final List<LibroReferencia> todosLosLibros = new ArrayList<>();
    private final List<LibroReferencia> librosFiltrados = new ArrayList<>();
    private ReferenciasAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityReferenciasBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        cargarDatos();
        setupRecyclerView();
        setupTabs();
        setupBotones();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarReferencias);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        binding.toolbarReferencias.setNavigationOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    private void cargarDatos() {
        todosLosLibros.clear();
        todosLosLibros.addAll(ReferenciasDataRepository.getLibrosTexto());

        librosFiltrados.clear();
        librosFiltrados.addAll(todosLosLibros);
    }

    private void setupRecyclerView() {
        adapter = new ReferenciasAdapter(librosFiltrados, libro -> copiarCitaAlPortapapeles(libro.getCitaApa()));
        binding.rvReferencias.setLayoutManager(new LinearLayoutManager(this));
        binding.rvReferencias.setAdapter(adapter);
    }

    private void setupTabs() {
        binding.tabLayoutReferencias.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                filtrarPorCategoria(position);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void filtrarPorCategoria(int position) {
        librosFiltrados.clear();
        if (position == 0) {
            // Todos
            librosFiltrados.addAll(todosLosLibros);
        } else if (position == 1) {
            // Sistemas Operativos
            for (LibroReferencia l : todosLosLibros) {
                if ("Sistemas Operativos".equalsIgnoreCase(l.getCategoria())) {
                    librosFiltrados.add(l);
                }
            }
        } else if (position == 2) {
            // Kernel & Linux
            for (LibroReferencia l : todosLosLibros) {
                if ("Kernel y Entorno Linux".equalsIgnoreCase(l.getCategoria())) {
                    librosFiltrados.add(l);
                }
            }
        } else if (position == 3) {
            // Android & Java
            for (LibroReferencia l : todosLosLibros) {
                if ("Desarrollo Android y Java".equalsIgnoreCase(l.getCategoria())) {
                    librosFiltrados.add(l);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void setupBotones() {
        binding.btnCopiarTodasLasCitas.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            sb.append("REFERENCIAS BIBLIOGRÁFICAS\n\n");
            for (int i = 0; i < todosLosLibros.size(); i++) {
                sb.append((i + 1)).append(". ").append(todosLosLibros.get(i).getCitaApa()).append("\n\n");
            }
            copiarCitaAlPortapapeles(sb.toString().trim());
            Toast.makeText(this, "Toda la bibliografía APA ha sido copiada al portapapeles", Toast.LENGTH_SHORT).show();
        });
    }

    private void copiarCitaAlPortapapeles(String texto) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText("Cita APA", texto);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, R.string.msg_cita_copiada, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
