package service;

import dao.IPersonaDAO;
import modelo.Persona;

import java.util.List;

public class PersonaService {

    private final IPersonaDAO dao;

    public PersonaService(IPersonaDAO dao) {
        this.dao = dao;
    }

    public List<Persona> obtenerPersonas() {
        return dao.listar();
    }

    public void agregarPersona(String nombre, List<String> direcciones, List<String> telefonos) {
        Persona persona = new Persona(0, nombre, direcciones, telefonos);
        dao.agregar(persona);
    }

    public void eliminarPersona(int id) {
        dao.eliminar(id);
    }

    public void modificarPersona(Persona persona) {
        dao.modificar(persona);
    }

}
