package dam.pmdm.api_cars.controller;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import dam.pmdm.api_cars.R;
import dam.pmdm.api_cars.model.Coche;

public class CocheAdapter extends RecyclerView.Adapter<CocheAdapter.CocheViewHolder> {

    private final List<Coche> listaCoches;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Coche coche);
    }

    public CocheAdapter(List<Coche> listaCoches, OnItemClickListener listener) {
        this.listaCoches = listaCoches;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CocheViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_coche, parent, false);
        return new CocheViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CocheViewHolder holder, int position) {
        Coche coche = listaCoches.get(position);
        holder.bind(coche, listener);
    }

    @Override
    public int getItemCount() {
        return listaCoches.size();
    }

    public static class CocheViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtMarca;
        private final TextView txtModelo;
        private final TextView txtPotencia;

        public CocheViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMarca = itemView.findViewById(R.id.txtMarca);
            txtModelo = itemView.findViewById(R.id.txtModelo);
            txtPotencia = itemView.findViewById(R.id.txtPotencia);
        }

        public void bind(final Coche coche, final OnItemClickListener listener) {
            txtMarca.setText(coche.getMarca());
            txtModelo.setText(coche.getModelo());
            txtPotencia.setText(coche.getPotencia() + " CV");

            itemView.setOnClickListener(v -> listener.onItemClick(coche));
        }
    }
}