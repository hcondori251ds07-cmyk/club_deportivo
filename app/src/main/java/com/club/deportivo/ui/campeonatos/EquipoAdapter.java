package com.club.deportivo.ui.campeonatos;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemEquipoBinding;
import com.club.deportivo.model.Equipo;

import java.util.ArrayList;
import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Equipo item);
    }

    private final List<Equipo> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public EquipoAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setSublista(List<Equipo> nuevaLista) {
        items.clear();
        if (nuevaLista != null) items.addAll(nuevaLista);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipoBinding b = ItemEquipoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Equipo item = items.get(position);
        holder.b.tvNombre.setText(item.nombre);
        String del = (item.nombreDelegado != null && !item.nombreDelegado.isEmpty())
                ? "Delegado: " + item.nombreDelegado
                : (item.dniDelegado != null ? "DNI Delegado: " + item.dniDelegado : "Sin delegado");
        holder.b.tvDelegado.setText(del);
        holder.b.chipEstado.setText(item.estado);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemEquipoBinding b;
        VH(ItemEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
