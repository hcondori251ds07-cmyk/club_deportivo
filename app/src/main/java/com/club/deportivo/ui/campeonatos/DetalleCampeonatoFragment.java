package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.databinding.FragmentDetalleCampeonatoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class DetalleCampeonatoFragment extends Fragment {

    private FragmentDetalleCampeonatoBinding b;
    private long campeonatoId;
    private Campeonato campeonato;
    private EquipoAdapter adapter;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentDetalleCampeonatoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        if (getArguments() != null) {
            campeonatoId = getArguments().getLong("campeonatoId", 0L);
        }

        b.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        b.rvEquipos.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new EquipoAdapter(item -> {
            if (sesion.esAdmin()) {
                Bundle args = new Bundle();
                args.putLong("equipoId", item.id);
                args.putLong("campeonatoId", campeonatoId);
                Navigation.findNavController(view).navigate(R.id.formularioEquipoFragment, args);
            }
        });
        b.rvEquipos.setAdapter(adapter);

        if (sesion.esAdmin()) {
            b.btnInscribirEquipo.setVisibility(View.VISIBLE);
            b.btnCrearEquipo.setVisibility(View.VISIBLE);

            b.btnInscribirEquipo.setOnClickListener(v -> mostrarDialogoInscribir());
            b.btnCrearEquipo.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putLong("campeonatoId", campeonatoId);
                Navigation.findNavController(view).navigate(R.id.formularioEquipoFragment, args);
            });
        } else {
            b.btnInscribirEquipo.setVisibility(View.GONE);
            b.btnCrearEquipo.setVisibility(View.GONE);
        }

        cargar();
    }

    private void cargar() {
        CampeonatoDao dao = new CampeonatoDao(requireContext());
        AppExecutors.ejecutar(this,
                () -> dao.obtener(campeonatoId),
                c -> {
                    if (c == null) return;
                    campeonato = c;
                    b.tvDenominacion.setText(c.denominacion);
                    b.tvTemporadaAnio.setText(c.temporada + " · " + c.anio);
                    b.tvFechas.setText("Inicio: " + c.fechaInicio + " | Fin: " + c.fechaFin);
                    b.tvReglasPuntos.setText("Puntos: Victoria (" + c.puntosVictoria + " pts) | Empate (" + c.puntosEmpate + " pts)");
                    b.chipEstado.setText(c.estado);
                    cargarEquipos();
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void cargarEquipos() {
        CampeonatoDao dao = new CampeonatoDao(requireContext());
        AppExecutors.ejecutar(this,
                () -> dao.listarEquiposDeCampeonato(campeonatoId),
                lista -> {
                    adapter.setSublista(lista);
                    b.tvEquiposVacio.setVisibility((lista == null || lista.isEmpty()) ? View.VISIBLE : View.GONE);
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void mostrarDialogoInscribir() {
        CampeonatoDao dao = new CampeonatoDao(requireContext());
        AppExecutors.ejecutar(this,
                () -> dao.listarEquiposNoInscritos(campeonatoId),
                equipos -> {
                    if (equipos == null || equipos.isEmpty()) {
                        Toast.makeText(requireContext(), "No hay equipos disponibles para inscribir. ¡Crea uno nuevo!", Toast.LENGTH_LONG).show();
                        return;
                    }
                    String[] nombres = new String[equipos.size()];
                    for (int i = 0; i < equipos.size(); i++) {
                        nombres[i] = equipos.get(i).nombre;
                    }
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Seleccionar Equipo para Inscribir")
                            .setItems(nombres, (dialog, which) -> {
                                Equipo e = equipos.get(which);
                                inscribir(e.id);
                            })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void inscribir(long equipoId) {
        long usuarioId = sesion.getUsuarioId();
        CampeonatoDao dao = new CampeonatoDao(requireContext());
        AppExecutors.ejecutar(this,
                () -> dao.inscribirEquipo(campeonatoId, equipoId, usuarioId),
                ok -> {
                    if (ok) {
                        Toast.makeText(requireContext(), "Equipo inscrito correctamente", Toast.LENGTH_SHORT).show();
                        cargarEquipos();
                    } else {
                        Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
                    }
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
