package cl.duoc.glowstudio.dao;

import cl.duoc.glowstudio.exception.DatosException;
import cl.duoc.glowstudio.model.Cliente;
import cl.duoc.glowstudio.model.EstadoServicio;
import cl.duoc.glowstudio.model.ManicuraPedicura;
import cl.duoc.glowstudio.model.Peluqueria;
import cl.duoc.glowstudio.model.Servicio;
import cl.duoc.glowstudio.model.TratamientoFacial;
import cl.duoc.glowstudio.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ServicioDAOImpl  implements ServicioDAO {

    //1.CREATE
    @Override
    public boolean insertar(Servicio servicio) {
        String sql = "INSERT INTO servicios (codigo, tipo, nombre_servicio, profesional, " +
                "bloques, estado, rut_cliente) VALUES ( ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, servicio.getCodigo());
                stmt.setString(2, servicio.getTipo().name());
                stmt.setString(3, servicio.getNombreServicio());
                stmt.setString(4, servicio.getProfesional());
                stmt.setInt(5, servicio.getBloques());
                stmt.setString(6, servicio.getEstado().name());
                stmt.setString(7, servicio.getCliente().getRut());
                stmt.executeUpdate();
            }
            insertarDatosDelTipo(conn, servicio);

            //CONFIRMA LAS TABLAS:
            conn.commit();
            return true;
            //SI ALGO FALLA, NO SE GUARDA
        } catch (SQLException e) {
            e.printStackTrace();
            deshacer(conn);
            return false;
        } finally {
            ConexionBD.cerrar(conn);
        }
    }
    //2.READ
    @Override
    public List<Servicio> obtenerTodos() {
        List<Servicio> lista = new ArrayList <>();
        String sql = "SELECT s.codigo, s.tipo, s.nombre_servicio, s.profesional, s.bloques, s.estado,"
                + " c.rut, c.nombre, c.telefono, m.zona, m.diseno_artistico, f.tipo_piel, f.pasos,"
                + " p.tecnica, p.largo_cabello"
                + " FROM servicios s"
                + " JOIN clientes c ON c.rut = s.rut_cliente"
                + " LEFT JOIN serv_manicura m ON m.codigo = s.codigo"
                + " LEFT JOIN serv_facial f ON f.codigo = s.codigo"
                + " LEFT JOIN serv_peluqueria p ON p.codigo = s.codigo"
                + " ORDER BY s.codigo";
        try (Connection conn = ConexionBD.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"));
                lista.add(crearServicio(rs, cliente));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new DatosException("No se pudieron cargar los servicios.", e);
        }
        return lista;
    }

    //3.UPDATE
    @Override
    public boolean actualizar(Servicio servicio) {
        String sql = "UPDATE servicios SET nombre_servicio = ?, profesional = ?, "
                + "bloques = ?, estado = ?, rut_cliente = ? "
                + "WHERE codigo = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            int filas;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, servicio.getNombreServicio());
                stmt.setString(2, servicio.getProfesional());
                stmt.setInt(3, servicio.getBloques());
                stmt.setString(4, servicio.getEstado().name());
                stmt.setString(5, servicio.getCliente().getRut());
                stmt.setString(6, servicio.getCodigo());
                filas = stmt.executeUpdate();
            }
            actualizarDatosDelTipo(conn, servicio);
            conn.commit();
            return filas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            deshacer(conn);
            return false;
        } finally {
            ConexionBD.cerrar(conn);
        }
    }
    //4. DELETE
    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM servicios WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
//---METODO APOYO

    private Servicio crearServicio(ResultSet rs, Cliente cliente) throws SQLException {
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre_servicio");
        String profesional = rs.getString("profesional");
        int bloques = rs.getInt("bloques");
        EstadoServicio estado = EstadoServicio.valueOf(rs.getString("estado"));
        String tipo = rs.getString("tipo");

        switch (tipo) {
            case "MANICURA":
                return new ManicuraPedicura(codigo, nombre, profesional, bloques, estado, cliente,
                        ManicuraPedicura.Zona.valueOf(rs.getString("zona")),
                        rs.getBoolean("diseno_artistico"));
            case "FACIAL":
                return new TratamientoFacial(codigo, nombre, profesional, bloques, estado, cliente,
                        TratamientoFacial.TipoPiel.valueOf(rs.getString("tipo_piel")),
                        rs.getInt("pasos"));
            default:
                return new Peluqueria(codigo, nombre, profesional, bloques, estado, cliente,
                        Peluqueria.Tecnica.valueOf(rs.getString("tecnica")),
                        Peluqueria.LargoCabello.valueOf(rs.getString("largo_cabello")));
        }
    }

    /** Inserta la fila en la tabla propia del tipo (usa la misma conexión de la transacción). */
    private void insertarDatosDelTipo(Connection conn, Servicio servicio) throws SQLException {
        if (servicio instanceof ManicuraPedicura) {
            ManicuraPedicura m = (ManicuraPedicura) servicio;
            String sql = "INSERT INTO serv_manicura (codigo, zona, diseno_artistico) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, m.getCodigo());
                stmt.setString(2, m.getZona().name());
                stmt.setBoolean(3, m.isDisenoArtistico());
                stmt.executeUpdate();
            }
        } else if (servicio instanceof TratamientoFacial) {
            TratamientoFacial f = (TratamientoFacial) servicio;
            String sql = "INSERT INTO serv_facial (codigo, tipo_piel, pasos) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, f.getCodigo());
                stmt.setString(2, f.getTipoPiel().name());
                stmt.setInt(3, f.getPasos());
                stmt.executeUpdate();
            }
        } else {
            Peluqueria p = (Peluqueria) servicio;
            String sql = "INSERT INTO serv_peluqueria (codigo, tecnica, largo_cabello) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, p.getCodigo());
                stmt.setString(2, p.getTecnica().name());
                stmt.setString(3, p.getLargoCabello().name());
                stmt.executeUpdate();
            }
        }
    }

    /** Actualiza la fila en la tabla propia del tipo. */
    private void actualizarDatosDelTipo(Connection conn, Servicio servicio) throws SQLException {
        if (servicio instanceof ManicuraPedicura) {
            ManicuraPedicura m = (ManicuraPedicura) servicio;
            String sql = "UPDATE serv_manicura SET zona = ?, diseno_artistico = ? WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, m.getZona().name());
                stmt.setBoolean(2, m.isDisenoArtistico());
                stmt.setString(3, m.getCodigo());
                stmt.executeUpdate();
            }
        } else if (servicio instanceof TratamientoFacial) {
            TratamientoFacial f = (TratamientoFacial) servicio;
            String sql = "UPDATE serv_facial SET tipo_piel = ?, pasos = ? WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, f.getTipoPiel().name());
                stmt.setInt(2, f.getPasos());
                stmt.setString(3, f.getCodigo());
                stmt.executeUpdate();
            }
        } else {
            Peluqueria p = (Peluqueria) servicio;
            String sql = "UPDATE serv_peluqueria SET tecnica = ?, largo_cabello = ? WHERE codigo = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, p.getTecnica().name());
                stmt.setString(2, p.getLargoCabello().name());
                stmt.setString(3, p.getCodigo());
                stmt.executeUpdate();
            }
        }
    }

    /** Deshace la transacción si algo falló a mitad de camino. */
    private void deshacer(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
