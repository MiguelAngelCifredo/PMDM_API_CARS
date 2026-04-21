package dam.pmdm.api_cars.view;

import android.app.Activity;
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

public class AddCocheActivity extends AppCompatActivity {

    private EditText etMarca, etModelo, etPotencia;
    private CocheController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_coche);

        etMarca = findViewById(R.id.etMarca);
        etModelo = findViewById(R.id.etModelo);
        etPotencia = findViewById(R.id.etPotencia);
        Button btnConfirmar = findViewById(R.id.btnConfirmar);

        controller = new CocheController();

        btnConfirmar.setOnClickListener(v -> {
            if (validarCampos()) {
                mostrarDialogoConfirmacion();
            }
        });
    }

    /**
     * Valida que los campos cumplan con los requisitos de la API (1-25 caracteres)
     */
    private boolean validarCampos() {
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        String potencia = etPotencia.getText().toString().trim();

        if (marca.isEmpty() || modelo.isEmpty() || potencia.isEmpty()) {
            Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (marca.length() > 25 || modelo.length() > 25) {
            Toast.makeText(this, "Marca y modelo no pueden superar los 25 caracteres", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    /**
     * Requisito: El usuario debe confirmar antes de añadir
     */
    private void mostrarDialogoConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar inserción")
                .setMessage("¿Estás seguro de que deseas añadir este coche?")
                .setPositiveButton("Sí, añadir", (dialog, which) -> ejecutarInsercion())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /**
     * Llama al controlador para realizar la petición POST
     */
    private void ejecutarInsercion() {
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        int potencia = Integer.parseInt(etPotencia.getText().toString().trim());

        controller.insertarCoche(this, marca, modelo, potencia, new CocheController.VolleyResponseListener() {
            @Override
            public void onResponse(List<Coche> coches) {
                // Éxito (HTTP 201)
                Toast.makeText(AddCocheActivity.this, "Coche insertado correctamente", Toast.LENGTH_SHORT).show();
                setResult(Activity.RESULT_OK); // Avisamos a MainActivity para que refresque la lista
                finish(); // Cerramos la Activity
            }

            @Override
            public void onError(String mensaje) {
                // Error (HTTP 400 o 500)
                Toast.makeText(AddCocheActivity.this, "Error: " + mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

}