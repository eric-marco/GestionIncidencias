package es.ies;

import java.time.LocalDate;

public class Incidencia {

    private String nombre;
    private String descripcion;
    private String estado;
    private String prioridad;
    private LocalDate fecha;

    public Incidencia(String nom, String descr, String est, String prioridad) {
        setNombre(nom);
        setDescripcion(descr);
        setEstado(est);
        setPrioridad(prioridad);
        setFecha(LocalDate.now());
    }

    public Incidencia(String nom, String descr, String est, String prioridad, LocalDate fecha) {
        setNombre(nom);
        setDescripcion(descr);
        setEstado(est);
        setPrioridad(prioridad);
        setFecha(fecha);
    }


    public String getNombre() {
        return this.nombre;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setNombre(String nom) {
        this.nombre = nom;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descr) {
        this.descripcion = descr;
    }

    public String getEstado() {
        return this.estado;
    }

    public void setEstado(String est) {
        this.estado = est;
    }

    public String getPrioridad() {
        return this.prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }
}
