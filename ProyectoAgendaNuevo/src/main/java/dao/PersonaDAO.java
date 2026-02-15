package dao;

import data.Conexion;
import modelo.Persona;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonaDAO implements IPersonaDAO {

    @Override
    public List<Persona> listar() {
        List<Persona> lista = new ArrayList<>();
        String sqlPersonas = "SELECT id, nombre FROM Personas ORDER BY id";
        try (Connection conn = Conexion.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sqlPersonas)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String nombre = rs.getString("nombre");
                List<String> direcciones = obtenerDirecciones(conn, id);
                List<String> telefonos = obtenerTelefonos(conn, id);
                lista.add(new Persona(id, nombre, direcciones, telefonos));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private List<String> obtenerDirecciones(Connection conn, int personaId) throws SQLException {
        List<String> direcciones = new ArrayList<>();
        String sql = "SELECT d.direccion FROM Direcciones d JOIN Persona_Direccion pd ON d.id = pd.direccionId WHERE pd.personaId=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, personaId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    direcciones.add(rs.getString("direccion"));
                }
            }
        }
        return direcciones;
    }

    private List<String> obtenerTelefonos(Connection conn, int personaId) throws SQLException {
        List<String> telefonos = new ArrayList<>();
        String sql = "SELECT telefono FROM Telefonos WHERE personaId=? ORDER BY id";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, personaId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    telefonos.add(rs.getString("telefono"));
                }
            }
        }
        return telefonos;
    }

    @Override
    public void agregar(Persona persona) {
        String sqlInsert = "INSERT INTO Personas(nombre) VALUES(?)";
        try (Connection conn = Conexion.getConnection(); PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, persona.getNombre());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int personaId = keys.getInt(1);
                    insertarDirecciones(conn, personaId, persona.getDirecciones());
                    insertarTelefonos(conn, personaId, persona.getTelefonos());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void insertarDirecciones(Connection conn, int personaId, List<String> direcciones) throws SQLException {
        if (direcciones == null || direcciones.isEmpty()) {
            return;
        }
        String sqlInsertDir = "INSERT INTO Direcciones(direccion) VALUES(?)";
        String sqlSelectDir = "SELECT id FROM Direcciones WHERE direccion=?";
        String sqlInsertRel = "INSERT INTO Persona_Direccion(personaId, direccionId) VALUES(?, ?)";
        for (String dir : direcciones) {
            dir = dir.trim();
            if (dir.isEmpty()) {
                continue;
            }
            int direccionId = -1;
            try (PreparedStatement pst = conn.prepareStatement(sqlSelectDir)) {
                pst.setString(1, dir);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        direccionId = rs.getInt("id");
                    }
                }
            }
            if (direccionId == -1) {
                try (PreparedStatement pst = conn.prepareStatement(sqlInsertDir, Statement.RETURN_GENERATED_KEYS)) {
                    pst.setString(1, dir);
                    pst.executeUpdate();
                    try (ResultSet rsKeys = pst.getGeneratedKeys()) {
                        if (rsKeys.next()) {
                            direccionId = rsKeys.getInt(1);
                        }
                    }
                }
            }
            try (PreparedStatement pst = conn.prepareStatement(sqlInsertRel)) {
                pst.setInt(1, personaId);
                pst.setInt(2, direccionId);
                pst.executeUpdate();
            }
        }
    }

    private void insertarTelefonos(Connection conn, int personaId, List<String> telefonos) throws SQLException {
        if (telefonos == null || telefonos.isEmpty()) {
            return;
        }
        String sqlInsertTel = "INSERT INTO Telefonos(personaId, telefono) VALUES(?, ?)";
        for (String tel : telefonos) {
            tel = tel.trim();
            if (tel.isEmpty()) {
                continue;
            }
            try (PreparedStatement pst = conn.prepareStatement(sqlInsertTel)) {
                pst.setInt(1, personaId);
                pst.setString(2, tel);
                pst.executeUpdate();
            }
        }
    }

    @Override
    public void modificar(Persona persona) {
        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlNombre = "UPDATE Personas SET nombre=? WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(sqlNombre)) {
                    ps.setString(1, persona.getNombre());
                    ps.setInt(2, persona.getId());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Persona_Direccion WHERE personaId=?")) {
                    ps.setInt(1, persona.getId());
                    ps.executeUpdate();
                }

                insertarDirecciones(conn, persona.getId(), persona.getDirecciones());

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Telefonos WHERE personaId=?")) {
                    ps.setInt(1, persona.getId());
                    ps.executeUpdate();
                }

                insertarTelefonos(conn, persona.getId(), persona.getTelefonos());

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);
            try {

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Persona_Direccion WHERE personaId=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Telefonos WHERE personaId=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Personas WHERE id=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}
