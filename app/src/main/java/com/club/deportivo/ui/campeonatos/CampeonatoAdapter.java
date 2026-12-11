package com.club.deportivo.ui.campeonatos;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemCampeonatoBinding;
import com.club.deportivo.model.Campeonato;

import java.util.ArrayList;
import java.util.List;

public class CampeonatoAdapter extends RecyclerView.Adapter<CampeonatoAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Campeonato item);
    }

    private final List<Campeonato> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public CampeonatoAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setSublista(List<Campeonato> nuevaLista) {
        items.clear();
        if (nuevaLista != null) items.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCampeonatoBinding b = ItemCampeonatoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Campeonato item = items.get(position);
        holder.b.tvDenominacion.setText(item.denominacion);
        holder.b.tvTemporadaAnio.setText(item.temporada + " · " + item.anio);
        holder.b.tvFechas.setText("Inicio: " + item.fechaInicio + " | Fin: " + item.fechaFin);
        holder.b.chipEstado.setText(item.estado);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemCampeonatoBinding b;
        VH(ItemCampeonatoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
