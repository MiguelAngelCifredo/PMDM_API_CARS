package dam.pmdm.api_cars;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import dam.pmdm.api_cars.controller.CocheAdapter;
import dam.pmdm.api_cars.controller.CocheController;
import dam.pmdm.api_cars.model.Coche;
import dam.pmdm.api_cars.view.AddCocheActivity;
import dam.pmdm.api_cars.view.EditCocheActivity;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CocheAdapter adapter;
    private List<Coche> cochesList = new ArrayList<>();
    private CocheController controller;

    private TextView txtSinDatos;

    private final ActivityResultLauncher<Intent> addCocheLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    cargarCoches(); // Si el coche se añadió con éxito, recargamos la lista
                }
            }
    );

    private final ActivityResultLauncher<Intent> editCocheLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    cargarCoches(); // Si el coche se editó con éxito, recargamos la lista
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerCoches);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        txtSinDatos = findViewById(R.id.txtSinDatos);
        controller = new CocheController();

        configurarSwipeEliminar();

        findViewById(R.id.fabAddCoche).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddCocheActivity.class);
            addCocheLauncher.launch(intent);
        });

        // Cargar datos iniciales
        cargarCoches();
    }

    private void cargarCoches() {
        controller.getTodosLosCoches(this, new CocheController.VolleyResponseListener() {
            @Override
            public void onError(String mensaje) {
                if (mensaje.contains("No hay coches")) {
                    txtSinDatos.setVisibility(View.VISIBLE);

                    int tamanoAnterior = cochesList.size();
                    if (tamanoAnterior > 0) {
                        cochesList.clear();
                        if (adapter != null) { // Notificamos que se han eliminado todos los elementos que había
                            adapter.notifyItemRangeRemoved(0, tamanoAnterior);
                        }
                    }
                } else {
                    Toast.makeText(MainActivity.this, mensaje, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onResponse(List<Coche> coches) {
                txtSinDatos.setVisibility(View.GONE); // Ocultamos el aviso si hay datos

                cochesList = coches;

                adapter = new CocheAdapter(cochesList, coche -> {
                    Intent intent = new Intent(MainActivity.this, EditCocheActivity.class);
                    intent.putExtra("id", coche.getId());
                    intent.putExtra("marca", coche.getMarca());
                    intent.putExtra("modelo", coche.getModelo());
                    intent.putExtra("potencia", coche.getPotencia());
                    editCocheLauncher.launch(intent);
                });

                recyclerView.setAdapter(adapter);
            }
        });
    }

    private void configurarSwipeEliminar() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false; // No usamos drag & drop
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int posicion = viewHolder.getAdapterPosition();
                Coche cocheAEliminar = cochesList.get(posicion);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Eliminar Coche")
                        .setMessage("¿Estás seguro de que quieres eliminar el " + cocheAEliminar.getMarca() + "?")
                        .setPositiveButton("Sí, eliminar", (dialog, which) -> {
                            confirmarEliminacion(cocheAEliminar, posicion);
                        })
                        .setNegativeButton("Cancelar", (dialog, which) -> {
                            // Si cancela, devolvemos el ítem a su posición original
                            adapter.notifyItemChanged(posicion);
                        })
                        .setCancelable(false)
                        .show();
            }
        };

        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);
    }

    private void confirmarEliminacion(Coche coche, int posicion) {
        controller.eliminarCoche(this, coche.getId(), new CocheController.VolleyResponseListener() {
            @Override
            public void onResponse(List<Coche> coches) {
                cochesList.remove(posicion);
                adapter.notifyItemRemoved(posicion);
                Toast.makeText(MainActivity.this, "Coche eliminado con éxito", Toast.LENGTH_SHORT).show();
                if (cochesList.isEmpty()) {
                    txtSinDatos.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String mensaje) {
                Toast.makeText(MainActivity.this, mensaje, Toast.LENGTH_LONG).show();
                adapter.notifyItemChanged(posicion); // Restaurar si falla
            }
        });
    }

}