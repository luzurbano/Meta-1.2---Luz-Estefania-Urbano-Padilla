package modelo;

import java.util.List;

public class Persona {

    private int id;
    private String nombre;
    private List<String> direcciones;
    private List<String> telefonos;

    public Persona(int id, String nombre, List<String> direcciones, List<String> telefonos) {
        this.id = id;
        this.nombre = nombre;
        this.direcciones = direcciones;
        this.telefonos = telefonos;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<String> getDirecciones() {
        return direcciones;
    }

    public List<String> getTelefonos() {
        return telefonos;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setDirecciones(List<String> direcciones) {
        this.direcciones = direcciones;
    }

    public void setTelefonos(List<String> telefonos) {
        this.telefonos = telefonos;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Nombre: " + nombre
                + "\n   Direcciones: " + direcciones
                + "\n   Teléfonos: " + telefonos;
    }
}
