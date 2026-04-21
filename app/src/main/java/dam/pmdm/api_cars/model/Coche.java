package dam.pmdm.api_cars.model;

public class Coche {
    private int id;
    private String marca;
    private String modelo;
    private int potencia;

    public Coche() {
    }

    public Coche(int id, String marca, String modelo, int potencia) {
        this.id = id;
        this.marca = marca;
        this.modelo = modelo;
        this.potencia = potencia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) {
        this.potencia = potencia;
    }

}