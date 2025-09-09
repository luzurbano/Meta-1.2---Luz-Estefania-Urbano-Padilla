package daoTest;

import dao.PersonaDAO;
import modelo.Persona;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PersonaDAOTest {

    @Test
    public void testAgregarYListar() {
        PersonaDAO dao = new PersonaDAO();

        Persona p = new Persona(1, "Ana", List.of("Dir1"), List.of("111"));
        dao.agregar(p);

        assertEquals(1, dao.listar().size());
        assertEquals("Ana", dao.listar().get(0).getNombre());
    }

    @Test
    public void testModificar() {
        PersonaDAO dao = new PersonaDAO();

        Persona p = new Persona(1, "Ana", List.of("Dir1"), List.of("111"));
        dao.agregar(p);

        Persona personaActualizada = new Persona(
                p.getId(),
                "Ana Actualizada",
                List.of("Dir2"),
                List.of("222")
        );
        dao.modificar(personaActualizada);

        Persona actualizado = dao.listar().get(0);
        assertEquals("Ana Actualizada", actualizado.getNombre());
        assertEquals("Dir2", actualizado.getDirecciones().get(0));
        assertEquals("222", actualizado.getTelefonos().get(0));
    }

    @Test
    public void testEliminar() {
        PersonaDAO dao = new PersonaDAO();

        Persona p = new Persona(1, "Pedro", List.of("DirX"), List.of("333"));
        dao.agregar(p);

        assertEquals(1, dao.listar().size());

        dao.eliminar(p.getId());

        assertTrue(dao.listar().isEmpty());
    }
}

