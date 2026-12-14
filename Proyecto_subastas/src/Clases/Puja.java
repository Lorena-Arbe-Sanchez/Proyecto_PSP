package Clases;

import java.io.Serializable;
import java.util.Date;

public class Puja implements Serializable {

    // Crear enumeración para poder guardar los posibles valores del estado de la puja
    public enum Estado {
        RECHAZADA,
        ACEPTADA,
        SUPERADA
    }

    private int id;
    private int idArticulo;
    private int idUsuario;
    private float importe;
    private Date fecha;
    private Estado estado;
    private String idTransaccion;
    private String firmaDigital;
    private String clavePublica;

    public Puja() {
    }

    public Puja(int id, int idArticulo, int idUsuario, float importe, Date fecha, Estado estado) {
        this.id = id;
        this.idArticulo = idArticulo;
        this.idUsuario = idUsuario;
        this.importe = importe;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdArticulo() {
        return idArticulo;
    }

    public void setIdArticulo(int idArticulo) {
        this.idArticulo = idArticulo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public float getImporte() {
        return importe;
    }

    public void setImporte(float importe) {
        this.importe = importe;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getIdTransaccion() {
        return idTransaccion;
    }

    public void setIdTransaccion(String idTransaccion) {
        this.idTransaccion = idTransaccion;
    }

    public String getFirmaDigital() {
        return firmaDigital;
    }

    public void setFirmaDigital(String firmaDigital) {
        this.firmaDigital = firmaDigital;
    }

    public String getClavePublica() {
        return clavePublica;
    }

    public void setClavePublica(String clavePublica) {
        this.clavePublica = clavePublica;
    }
}