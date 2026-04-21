package dam.pmdm.api_cars.controller;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dam.pmdm.api_cars.model.Coche;

public class CocheController {

    private static final String BASE_URL = "https://kompassaviacion.com/DAMDAW/cars/v2/";

    public interface VolleyResponseListener {
        void onError(String mensaje);
        void onResponse(List<Coche> coches);
    }

    public void getTodosLosCoches(Context context, VolleyResponseListener listener) {
        String url = BASE_URL + "/lst-coche.php"; //

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    List<Coche> listaCoches = new ArrayList<>();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            Coche coche = new Coche(
                                    obj.getInt("id"),
                                    obj.getString("marca"),
                                    obj.getString("modelo"),
                                    obj.getInt("potencia")
                            );
                            listaCoches.add(coche);
                        }
                        listener.onResponse(listaCoches);
                    } catch (JSONException e) {
                        listener.onError("Error al procesar los datos");
                    }
                },
                error -> {
                    // Manejo de errores según el PDF
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        listener.onError("No hay coches registrados"); //
                    } else {
                        listener.onError("Error de conexión con el servidor"); //
                    }
                });

        Volley.newRequestQueue(context).add(request);
    }

    public void eliminarCoche(Context context, int id, VolleyResponseListener listener) {
        String url = BASE_URL + "/del-coche.php?id=" + id; // El ID se pasa como parámetro

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> listener.onResponse(null), // Si hay éxito (200), avisamos
                error -> {
                    if (error.networkResponse != null) {
                        switch (error.networkResponse.statusCode) {
                            case 400: listener.onError("ID no válido"); break;
                            case 404: listener.onError("Coche no encontrado"); break;
                            default: listener.onError("Error en el servidor"); break;
                        }
                    } else {
                        listener.onError("Error de conexión");
                    }
                });

        Volley.newRequestQueue(context).add(request);
    }

    public void insertarCoche(Context context, String marca, String modelo, int potencia, VolleyResponseListener listener) {
        String url = BASE_URL + "/ins-coche.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> listener.onResponse(null),
                error -> {
                    if (error.networkResponse != null && error.networkResponse.statusCode == 400) {
                        listener.onError("Parámetros no válidos o faltan");
                    } else {
                        listener.onError("Error al insertar el coche");
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("marca", marca);
                params.put("modelo", modelo);
                params.put("potencia", String.valueOf(potencia));
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }

    public void actualizarCoche(Context context, int id, String marca, String modelo, int potencia, VolleyResponseListener listener) {
        String url = BASE_URL + "/upd-coche.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> listener.onResponse(null),
                error -> {
                    if (error.networkResponse != null) {
                        switch (error.networkResponse.statusCode) {
                            case 400: listener.onError("Parámetros no válidos"); break;
                            case 404: listener.onError("Coche no encontrado"); break;
                            default: listener.onError("Error en el servidor"); break;
                        }
                    } else {
                        listener.onError("Error de conexión");
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(id)); // El ID es obligatorio para saber qué coche editar
                params.put("marca", marca);
                params.put("modelo", modelo);
                params.put("potencia", String.valueOf(potencia));
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }

}
