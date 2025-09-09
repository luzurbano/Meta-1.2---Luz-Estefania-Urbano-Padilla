package daoTest;

import dao.PersonaDAO;
import modelo.Persona;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonaDAOTest {

    private static PersonaDAO dao;

    @BeforeAll
    static void init() {
        dao = new PersonaDAO();
    }

    @Test
    @Order(1)
    void testAgregarPersonaCompleta() {
        Persona p = new Persona(0, "Ana López", List.of("Calle 1", "Calle 2"), List.of("111111111", "222222222"));
        dao.agregar(p.getNombre(), p.getDirecciones(), p.getTelefonos());

        Persona encontrada = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Ana López"))
                .findFirst().orElse(null);

        assertNotNull(encontrada);
        assertEquals(2, encontrada.getDirecciones().size());
        assertEquals(2, encontrada.getTelefonos().size());
    }

    @Test
    @Order(2)
    void testModificarTodo() {
        Persona p = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Ana López"))
                .findFirst().orElse(null);
        assertNotNull(p);

        List<String> nuevasDirs = List.of("Calle 3");
        List<String> nuevosTels = List.of("333333333");
        dao.modificar(p.getId(), "Ana Actualizada", nuevasDirs, nuevosTels, "editar", "reemplazar");

        Persona actualizado = dao.listar().stream()
                .filter(per -> per.getId() == p.getId())
                .findFirst().orElse(null);

        assertEquals("Ana Actualizada", actualizado.getNombre());
        assertEquals(nuevasDirs, actualizado.getDirecciones());
        assertEquals(nuevosTels, actualizado.getTelefonos());
    }

    @Test
    @Order(3)
    void testAgregarDireccionEspecifica() {
        Persona p = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Ana Actualizada"))
                .findFirst().orElse(null);
        assertNotNull(p);

        dao.modificar(p.getId(), null, List.of("Calle 4"), null, null, "agregar");

        Persona actualizado = dao.listar().stream()
                .filter(per -> per.getId() == p.getId())
                .findFirst().orElse(null);

        assertTrue(actualizado.getDirecciones().contains("Calle 4"));
    }

    @Test
    @Order(4)
    void testEliminarDireccionEspecifica() {
        Persona p = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Ana Actualizada"))
                .findFirst().orElse(null);
        assertNotNull(p);

        dao.eliminarDireccion(p.getId(), "Calle 3");

        Persona actualizado = dao.listar().stream()
                .filter(per -> per.getId() == p.getId())
                .findFirst().orElse(null);

        assertFalse(actualizado.getDirecciones().contains("Calle 3"));
        assertTrue(actualizado.getDirecciones().contains("Calle 4"));
    }

    @Test
    @Order(5)
    void testEliminarPersonaCompleta() {
        Persona p = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Ana Actualizada"))
                .findFirst().orElse(null);
        assertNotNull(p);

        dao.eliminar(p.getId());

        Persona eliminado = dao.listar().stream()
                .filter(per -> per.getId() == p.getId())
                .findFirst().orElse(null);

        assertNull(eliminado);
    }
}
