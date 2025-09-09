package appTest;

import com.mycompany.proyectoagenda.ProyectoAgenda;
import dao.PersonaDAO;
import modelo.Persona;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AgendaAppTest {

    private static ProyectoAgenda app;
    private static PersonaDAO dao;

    @BeforeAll
    static void init() {
        app = new ProyectoAgenda();
        dao = new PersonaDAO();
    }

    @Test
    @Order(1)
    void testSimularPromptCancelar() {
        String resultado = app.simularPrompt(null);
        assertNull(resultado);
    }

    @Test
    @Order(2)
    void testSimularPromptAceptar() {
        String resultado = app.simularPrompt("Prueba");
        assertEquals("Prueba", resultado);
    }

    @Test
    @Order(3)
    void testFlujoCompletoConTodo() {
        // Agregar persona con direcciones y teléfonos
        Persona p = new Persona(0, "Carlos", List.of("Dir1", "Dir2"), List.of("111", "222"));
        dao.agregar(p.getNombre(), p.getDirecciones(), p.getTelefonos());

        Persona guardado = dao.listar().stream()
                .filter(per -> per.getNombre().equals("Carlos"))
                .findFirst().orElse(null);
        assertNotNull(guardado);
        assertEquals(2, guardado.getDirecciones().size());
        assertEquals(2, guardado.getTelefonos().size());

        // Modificar todo: nombre, direcciones, teléfonos
        dao.modificar(guardado.getId(), "Carlos Modificado", List.of("Dir3"), List.of("333"), "editar", "reemplazar");

        Persona actualizado = dao.listar().stream()
                .filter(per -> per.getId() == guardado.getId())
                .findFirst().orElse(null);
        assertEquals("Carlos Modificado", actualizado.getNombre());
        assertEquals(List.of("Dir3"), actualizado.getDirecciones());
        assertEquals(List.of("333"), actualizado.getTelefonos());

        // Agregar dirección y teléfono específicos
        dao.modificar(actualizado.getId(), null, List.of("Dir4"), List.of("444"), "agregar", "agregar");
        Persona conAgregados = dao.listar().stream()
                .filter(per -> per.getId() == actualizado.getId())
                .findFirst().orElse(null);
        assertTrue(conAgregados.getDirecciones().contains("Dir4"));
        assertTrue(conAgregados.getTelefonos().contains("444"));

        // Eliminar dirección específica
        dao.eliminarDireccion(conAgregados.getId(), "Dir3");
        Persona despuesElimDir = dao.listar().stream()
                .filter(per -> per.getId() == conAgregados.getId())
                .findFirst().orElse(null);
        assertFalse(despuesElimDir.getDirecciones().contains("Dir3"));

        // Eliminar persona
        dao.eliminar(conAgregados.getId());
        Persona eliminado = dao.listar().stream()
                .filter(per -> per.getId() == conAgregados.getId())
                .findFirst().orElse(null);
        assertNull(eliminado);
    }
}
