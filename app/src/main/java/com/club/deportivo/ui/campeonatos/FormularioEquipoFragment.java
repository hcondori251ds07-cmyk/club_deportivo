package com.club.deportivo.ui.campeonatos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.databinding.FragmentFormularioEquipoBinding;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

public class FormularioEquipoFragment extends Fragment {

    private FragmentFormularioEquipoBinding b;
    private long equipoId = 0L;
    private long campeonatoId = 0L;
    private Equipo equipoActual;
    private SessionManager sesion;

    private static final String[] ESTADOS = {
            EstadoEquipo.ACTIVO,
            EstadoEquipo.INACTIVO
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentFormularioEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());
        if (!sesion.esAdmin()) {
            Toast.makeText(requireContext(), "Acceso solo para administradores", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(view).popBackStack();
            return;
        }

        if (getArguments() != null) {
            equipoId = getArguments().getLong("equipoId", 0L);
            campeonatoId = getArguments().getLong("campeonatoId", 0L);
        }

        b.toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(view).popBackStack());
        if (equipoId > 0) {
            b.toolbar.setTitle(R.string.equipo_editar_titulo);
        }

        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, ESTADOS);
        b.actvEstado.setAdapter(adapterEstado);
        b.actvEstado.setText(EstadoEquipo.ACTIVO, false);

        b.btnGuardar.setOnClickListener(v -> guardar(view));

        if (equipoId > 0) {
            cargarData();
        }
    }

    private void cargarData() {
        EquipoDao dao = new EquipoDao(requireContext());
        AppExecutors.ejecutar(this,
                () -> dao.obtener(equipoId),
                e -> {
                    if (e == null) return;
                    equipoActual = e;
                    b.etNombre.setText(e.nombre);
                    b.etDniDelegado.setText(e.dniDelegado);
                    b.actvEstado.setText(e.estado, false);
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void guardar(View view) {
        String nombre = texto(b.etNombre.getText());
        String dniDel = texto(b.etDniDelegado.getText());
        String estado = texto(b.actvEstado.getText());

        b.tilNombre.setError(null);
        b.tilDniDelegado.setError(null);

        boolean ok = true;
        if (nombre.isEmpty()) {
            b.tilNombre.setError(getString(R.string.error_requerido));
            ok = false;
        }
        if (!dniDel.isEmpty() && dniDel.length() != 8) {
            b.tilDniDelegado.setError(getString(R.string.error_dni));
            ok = false;
        }
        if (!ok) return;

        Equipo eq = (equipoActual != null) ? equipoActual : new Equipo();
        eq.nombre = nombre;
        eq.dniDelegado = dniDel.isEmpty() ? null : dniDel;
        eq.estado = estado.isEmpty() ? EstadoEquipo.ACTIVO : estado;

        b.btnGuardar.setEnabled(false);
        EquipoDao dao = new EquipoDao(requireContext());
        CampeonatoDao campDao = new CampeonatoDao(requireContext());
        long usuarioId = sesion.getUsuarioId();

        AppExecutors.ejecutar(this,
                () -> {
                    long id;
                    if (eq.id > 0) {
                        dao.actualizar(eq);
                        id = eq.id;
                    } else {
                        id = dao.insertar(eq);
                    }
                    if (campeonatoId > 0) {
                        campDao.inscribirEquipo(campeonatoId, id, usuarioId);
                    }
                    return id;
                },
                id -> {
                    b.btnGuardar.setEnabled(true);
                    Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(view).popBackStack();
                },
                e -> {
                    b.btnGuardar.setEnabled(true);
                    Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
                });
    }

    private static String texto(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
