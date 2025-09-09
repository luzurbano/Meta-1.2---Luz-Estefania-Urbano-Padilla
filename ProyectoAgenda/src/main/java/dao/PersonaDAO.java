package dao;

import data.Conexion;
import modelo.Persona;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO {

    public List<Persona> listar() {
        List<Persona> lista = new ArrayList<>();
        String sqlPersonas = "SELECT id, nombre FROM Personas ORDER BY id";
        try (Connection conn = Conexion.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sqlPersonas)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");

                List<String> direcciones = new ArrayList<>();
                String sqlDir = "SELECT d.direccion FROM Direcciones d "
                        + "JOIN Persona_Direccion pd ON d.id = pd.direccionId "
                        + "WHERE pd.personaId=?";
                try (PreparedStatement pst = conn.prepareStatement(sqlDir)) {
                    pst.setInt(1, id);
                    try (ResultSet rt = pst.executeQuery()) {
                        while (rt.next()) {
                            direcciones.add(rt.getString("direccion"));
                        }
                    }
                }

                List<String> telefonos = new ArrayList<>();
                String sqlTel = "SELECT telefono FROM Telefonos WHERE personaId=? ORDER BY id";
                try (PreparedStatement pst = conn.prepareStatement(sqlTel)) {
                    pst.setInt(1, id);
                    try (ResultSet rt = pst.executeQuery()) {
                        while (rt.next()) {
                            telefonos.add(rt.getString("telefono"));
                        }
                    }
                }

                lista.add(new Persona(id, nombre, direcciones, telefonos));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public void agregar(String nombre, List<String> direcciones, List<String> telefonos) {
        String sqlInsert = "INSERT INTO Personas(nombre) VALUES(?)";
        try (Connection conn = Conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombre);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int personaId = keys.getInt(1);
                    insertarDirecciones(conn, personaId, direcciones);
                    insertarTelefonos(conn, personaId, telefonos);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertarDirecciones(Connection conn, int personaId, List<String> direcciones) throws SQLException {
        if (direcciones == null) {
            return;
        }
        String sqlInsertDir = "INSERT INTO Direcciones(direccion) VALUES(?)";
        String sqlSelectDir = "SELECT id FROM Direcciones WHERE direccion=?";
        String sqlPersonaDir = "INSERT INTO Persona_Direccion(personaId, direccionId) VALUES(?, ?)";

        for (String dir : direcciones) {
            dir = dir.trim();
            if (dir.isEmpty()) {
                continue;
            }
            int direccionId = -1;

            try (PreparedStatement pstSelect = conn.prepareStatement(sqlSelectDir)) {
                pstSelect.setString(1, dir);
                try (ResultSet rs = pstSelect.executeQuery()) {
                    if (rs.next()) {
                        direccionId = rs.getInt("id");
                    }
                }
            }

            if (direccionId == -1) {
                try (PreparedStatement pstInsert = conn.prepareStatement(sqlInsertDir, Statement.RETURN_GENERATED_KEYS)) {
                    pstInsert.setString(1, dir);
                    pstInsert.executeUpdate();
                    try (ResultSet rsKeys = pstInsert.getGeneratedKeys()) {
                        if (rsKeys.next()) {
                            direccionId = rsKeys.getInt(1);
                        }
                    }
                }
            }

            try (PreparedStatement pstRel = conn.prepareStatement(sqlPersonaDir)) {
                pstRel.setInt(1, personaId);
                pstRel.setInt(2, direccionId);
                pstRel.executeUpdate();
            }
        }
    }

    private void insertarTelefonos(Connection conn, int personaId, List<String> telefonos) throws SQLException {
        if (telefonos == null) {
            return;
        }
        String sqlTel = "INSERT INTO Telefonos(personaId, telefono) VALUES(?, ?)";
        for (String t : telefonos) {
            t = t.trim();
            if (t.isEmpty()) {
                continue;
            }
            try (PreparedStatement pst = conn.prepareStatement(sqlTel)) {
                pst.setInt(1, personaId);
                pst.setString(2, t);
                pst.executeUpdate();
            }
        }
    }

    public void eliminar(int id) {
        String sqlDeleteTel = "DELETE FROM Telefonos WHERE personaId=?";
        String sqlDeleteRel = "DELETE FROM Persona_Direccion WHERE personaId=?";
        String sqlDeletePersona = "DELETE FROM Personas WHERE id=?";
        try (Connection conn = Conexion.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteTel)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDeleteRel)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlDeletePersona)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modificar(int id, String nombre, List<String> direcciones, List<String> telefonos, String accionTelefonos, String accionDirecciones) {
        try (Connection conn = Conexion.getConnection()) {
            if (nombre != null) {
                String sqlNombre = "UPDATE Personas SET nombre=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(sqlNombre)) {
                    ps.setString(1, nombre);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
            }

            if (accionDirecciones != null) {
                switch (accionDirecciones) {
                    case "reemplazar":
                        String sqlDelRel = "DELETE FROM Persona_Direccion WHERE personaId=?";
                        try (PreparedStatement psDel = conn.prepareStatement(sqlDelRel)) {
                            psDel.setInt(1, id);
                            psDel.executeUpdate();
                        }
                        insertarDirecciones(conn, id, direcciones);
                        break;
                    case "agregar":
                        insertarDirecciones(conn, id, direcciones);
                        break;
                    case "borrar":
                        if (direcciones != null) {
                            String sqlDelRelDir = "DELETE FROM Persona_Direccion WHERE personaId=? AND direccionId=?";
                            String sqlSelectDir = "SELECT id FROM Direcciones WHERE direccion=?";
                            for (String dir : direcciones) {
                                int dirId = -1;
                                try (PreparedStatement psSel = conn.prepareStatement(sqlSelectDir)) {
                                    psSel.setString(1, dir);
                                    try (ResultSet rs = psSel.executeQuery()) {
                                        if (rs.next()) {
                                            dirId = rs.getInt("id");
                                        }
                                    }
                                }
                                if (dirId != -1) {
                                    try (PreparedStatement psDel = conn.prepareStatement(sqlDelRelDir)) {
                                        psDel.setInt(1, id);
                                        psDel.setInt(2, dirId);
                                        psDel.executeUpdate();
                                    }
                                }
                            }
                        }
                        break;
                }
            }

            if (accionTelefonos != null) {
                switch (accionTelefonos) {
                    case "editar":
                        String sqlDelTel = "DELETE FROM Telefonos WHERE personaId=?";
                        try (PreparedStatement psDel = conn.prepareStatement(sqlDelTel)) {
                            psDel.setInt(1, id);
                            psDel.executeUpdate();
                        }
                        insertarTelefonos(conn, id, telefonos);
                        break;
                    case "agregar":
                        insertarTelefonos(conn, id, telefonos);
                        break;
                    case "borrar":
                        String sqlDelAllTel = "DELETE FROM Telefonos WHERE personaId=?";
                        try (PreparedStatement psDel = conn.prepareStatement(sqlDelAllTel)) {
                            psDel.setInt(1, id);
                            psDel.executeUpdate();
                        }
                        break;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void eliminarTelefono(int personaId, String telefono) {
        String sql = "DELETE FROM Telefonos WHERE personaId=? AND telefono=?";
        try (Connection conn = Conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            ps.setString(2, telefono);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void modificarDireccionEspecifica(int personaId, String viejaDireccion, String nuevaDireccion) {
        try (Connection conn = Conexion.getConnection()) {
            String sqlInsert = "IF NOT EXISTS (SELECT 1 FROM Direcciones WHERE direccion=?) "
                    + "INSERT INTO Direcciones(direccion) VALUES(?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, nuevaDireccion);
                ps.setString(2, nuevaDireccion);
                ps.executeUpdate();
            }

            int nuevaId;
            String sqlGetId = "SELECT id FROM Direcciones WHERE direccion=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlGetId)) {
                ps.setString(1, nuevaDireccion);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    nuevaId = rs.getInt("id");
                }
            }

            String sqlUpdateRel = "UPDATE Persona_Direccion SET direccionId=? "
                    + "WHERE personaId=? AND direccionId=(SELECT id FROM Direcciones WHERE direccion=?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateRel)) {
                ps.setInt(1, nuevaId);
                ps.setInt(2, personaId);
                ps.setString(3, viejaDireccion);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void eliminarDireccion(int personaId, String direccion) {
        String sql = "DELETE FROM Persona_Direccion WHERE personaId=? AND direccionId=(SELECT id FROM Direcciones WHERE direccion=?)";
        try (Connection conn = Conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, personaId);
            ps.setString(2, direccion);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
