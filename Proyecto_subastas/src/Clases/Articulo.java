package Clases;

import java.io.Serializable;

public class Articulo implements Serializable {

    private int id;
    private String nombre;
    private String descripcion;
    private float precioActual;
    private Usuario mejorPostor;

    public Articulo() {
    }

    public Articulo(int id, String nombre, String descripcion, float precioActual, Usuario mejorPostor) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioActual = precioActual;
        this.mejorPostor = mejorPostor;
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

    public Usuario getMejorPostor() {
        return mejorPostor;
    }

    public void setMejorPostor(Usuario mejorPostor) {
        this.mejorPostor = mejorPostor;
    }
}