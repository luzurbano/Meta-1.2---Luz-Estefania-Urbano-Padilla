package dao;

import java.util.List;
import modelo.Persona;

public interface IPersonaDAO {
    List<Persona> listar();
    void agregar(Persona persona);
    void eliminar(int id);
    void modificar(Persona persona);
}
