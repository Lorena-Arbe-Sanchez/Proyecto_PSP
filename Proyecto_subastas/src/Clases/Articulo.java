package Clases;

import java.io.Serializable;

public class Articulo implements Serializable {

    private int id;
    private String nombre;
    private String descripcion;
    private float precioActual;
    private int idMejorPostor;

    public Articulo() {
    }

    public Articulo(int id, String nombre, String descripcion, float precioActual, int idMejorPostor) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioActual = precioActual;
        this.idMejorPostor = idMejorPostor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public float getPrecioActual() {
        return precioActual;
    }

    public void setPrecioActual(float precioActual) {
        this.precioActual = precioActual;
    }

    public int getIdMejorPostor() {
        return idMejorPostor;
    }

    public void setIdMejorPostor(int idMejorPostor) {
        this.idMejorPostor = idMejorPostor;
    }
}