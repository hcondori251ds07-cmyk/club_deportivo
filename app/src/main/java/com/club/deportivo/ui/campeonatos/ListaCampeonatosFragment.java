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
import com.club.deportivo.databinding.FragmentListaCampeonatosBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.util.List;

public class ListaCampeonatosFragment extends Fragment {

    private FragmentListaCampeonatosBinding b;
    private CampeonatoAdapter adapter;
    private SessionManager sesion;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentListaCampeonatosBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sesion = new SessionManager(requireContext());

        b.rvCampeonatos.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CampeonatoAdapter(item -> {
            Bundle args = new Bundle();
            args.putLong("campeonatoId", item.id);
            Navigation.findNavController(view).navigate(R.id.detalleCampeonatoFragment, args);
        });
        b.rvCampeonatos.setAdapter(adapter);

        if (sesion.esAdmin()) {
            b.fabAgregar.setVisibility(View.VISIBLE);
            b.fabAgregar.setOnClickListener(v ->
                    Navigation.findNavController(view).navigate(R.id.formularioCampeonatoFragment));
        } else {
            b.fabAgregar.setVisibility(View.GONE);
        }

        cargar();
    }

    private void cargar() {
        b.progress.setVisibility(View.VISIBLE);
        b.tvVacio.setVisibility(View.GONE);
        CampeonatoDao dao = new CampeonatoDao(requireContext());
        AppExecutors.ejecutar(this,
                dao::listar,
                lista -> {
                    b.progress.setVisibility(View.GONE);
                    adapter.setSublista(lista);
                    if (lista == null || lista.isEmpty()) {
                        b.tvVacio.setVisibility(View.VISIBLE);
                    }
                },
                e -> {
                    b.progress.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
