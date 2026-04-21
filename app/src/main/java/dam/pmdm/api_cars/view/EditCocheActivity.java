package dam.pmdm.api_cars.view;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import dam.pmdm.api_cars.R;
import dam.pmdm.api_cars.controller.CocheController;
import dam.pmdm.api_cars.model.Coche;

public class EditCocheActivity extends AppCompatActivity {

    private EditText etMarca, etModelo, etPotencia;
    private int idCoche;
    private CocheController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_coche);

        etMarca = findViewById(R.id.etMarca);
        etModelo = findViewById(R.id.etModelo);
        etPotencia = findViewById(R.id.etPotencia);
        controller = new CocheController();

        // 1. Recuperar los datos enviados desde MainActivity
        Intent intent = getIntent();
        idCoche = intent.getIntExtra("id", -1);
        etMarca.setText(intent.getStringExtra("marca"));
        etModelo.setText(intent.getStringExtra("modelo"));
        etPotencia.setText(String.valueOf(intent.getIntExtra("potencia", 0)));

        // 2. Lógica del botón (con confirmación)
        Button btnGuardar = findViewById(R.id.btnConfirmar);
        btnGuardar.setText("Guardar Cambios");
        btnGuardar.setOnClickListener(v -> mostrarDialogoConfirmacion());
    }

    private void mostrarDialogoConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Modificación")
                .setMessage("¿Deseas guardar los cambios efectuados?")
                .setPositiveButton("Sí, guardar", (dialog, which) -> ejecutarActualizacion())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void ejecutarActualizacion() {
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        String potenciaStr = etPotencia.getText().toString().trim();

        if (marca.isEmpty() || modelo.isEmpty() || potenciaStr.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        controller.actualizarCoche(this, idCoche, marca, modelo, Integer.parseInt(potenciaStr),
                new CocheController.VolleyResponseListener() {
                    @Override
                    public void onResponse(List<Coche> coches) {
                        Toast.makeText(EditCocheActivity.this, "Coche actualizado con éxito", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK); // Indicamos a MainActivity que debe refrescar
                        finish();
                    }

                    @Override
                    public void onError(String mensaje) {
                        Toast.makeText(EditCocheActivity.this, mensaje, Toast.LENGTH_LONG).show();
                    }
                });
    }
}