package cl.duoc.glowstudio.dao;

import cl.duoc.glowstudio.exception.DatosException;
import cl.duoc.glowstudio.model.Cliente;
import cl.duoc.glowstudio.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ClienteDAOImpl implements ClienteDAO {

    //1.CREATE NUEVO CLIENTE
    @Override
    public boolean insertar(Cliente cliente) {
        String sql = "INSERT INTO clientes (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cliente.getRut());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getTelefono());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //2.READ DEVUELVE TODOS LOS CLIENTES
    @Override
    public List<Cliente> obtenerTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono FROM clientes ORDER BY nombre";
        try (Connection conn = ConexionBD.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"));
                lista.add(cliente);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatosException("No se pudieron cargar los clientes.", e);
        }
        return lista;
    }
}
