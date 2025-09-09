package appTest;

import dao.PersonaDAO;
import modelo.Persona;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AgendaAppTest {

    @Test
    public void testAgregarYModificarPersona() {
        PersonaDAO dao = new PersonaDAO();

        Persona p = new Persona(0, "Carlos", List.of("Dir1"), List.of("111"));
        dao.agregar(p);

        List<Persona> todos = dao.listar();
        assertFalse(todos.isEmpty(), "No se insertó la persona. Revisa la consola por excepciones y la conexión a BD.");

        Persona guardado = todos.stream()
                .filter(per -> "Carlos".equals(per.getNombre()))
                .findFirst()
                .orElse(null);

        assertNotNull(guardado, "No se encontró la persona 'Carlos' después de insertar. Revisa la inserción.");

        Persona personaModificada = new Persona(
                guardado.getId(),
                "Carlos Modificado",
                List.of("Dir3"),
                List.of("333")
        );
        dao.modificar(personaModificada);

        Persona modificado = dao.listar().stream()
                .filter(per -> per.getId() == guardado.getId())
                .findFirst()
                .orElse(null);

        assertNotNull(modificado, "No se encontró la persona modificada.");
        assertEquals("Carlos Modificado", modificado.getNombre());
        assertEquals(List.of("Dir3"), modificado.getDirecciones());
        assertEquals(List.of("333"), modificado.getTelefonos());

        dao.eliminar(modificado.getId());
    }
}

