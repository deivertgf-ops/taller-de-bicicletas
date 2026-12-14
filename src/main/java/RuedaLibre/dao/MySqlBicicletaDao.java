package RuedaLibre.dao;

import RuedaLibre.model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlBicicletaDao implements BicicletaDao {

    @Override
    public List<Bicicleta> listarTodas() {
        List<Bicicleta> lista = new ArrayList<>();
        String sql = "SELECT b.*, c.nombre_completo, c.telefono " +
                "FROM bicicletas b " +
                "INNER JOIN ciclistas c ON b.rut_ciclista = c.rut " +
                "ORDER BY b.orden_trabajo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Ciclista ciclista = new Ciclista(
                        rs.getString("rut_ciclista"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                String ot = rs.getString("orden_trabajo");
                String tipo = rs.getString("tipo");
                String marca = rs.getString("marca");
                int aro = rs.getInt("aro");
                String material = rs.getString("material_marco");
                String estado = rs.getString("estado");

                if ("URBANA".equalsIgnoreCase(tipo)) {
                    lista.add(new BicicletaUrbana(
                            ot, marca, aro, material, estado, ciclista,
                            rs.getString("tipo_freno"),
                            rs.getString("incluye_accesorios")
                    ));
                } else {
                    lista.add(new BicicletaMontana(
                            ot, marca, aro, material, estado, ciclista,
                            rs.getString("tipo_suspension"),
                            rs.getInt("cantidad_velocidades")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar bicicletas desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void guardar(Bicicleta b) {
        String sqlCiclista = "INSERT INTO ciclistas (rut, nombre_completo, telefono) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";

        String sqlBici = "INSERT INTO bicicletas (" +
                "orden_trabajo, tipo, marca, aro, material_marco, estado, rut_ciclista, " +
                "tipo_freno, incluye_accesorios, tipo_suspension, cantidad_velocidades) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCiclista = conn.prepareStatement(sqlCiclista);
                 PreparedStatement psBici = conn.prepareStatement(sqlBici)) {

                Ciclista c = b.getCiclista();
                psCiclista.setString(1, c.getRut());
                psCiclista.setString(2, c.getNombreCompleto());
                psCiclista.setString(3, c.getTelefono());
                psCiclista.executeUpdate();

                psBici.setString(1, b.getOrdenTrabajo());
                psBici.setString(2, b instanceof BicicletaUrbana ? "URBANA" : "MONTANA");
                psBici.setString(3, b.getMarca());
                psBici.setInt(4, b.getAro());
                psBici.setString(5, b.getMaterialMarco());
                psBici.setString(6, b.getEstado());
                psBici.setString(7, c.getRut());

                if (b instanceof BicicletaUrbana bu) {
                    psBici.setString(8, bu.getTipoFreno());
                    psBici.setString(9, bu.getIncluyeAccesorios());
                    psBici.setNull(10, Types.VARCHAR);
                    psBici.setNull(11, Types.INTEGER);
                } else if (b instanceof BicicletaMontana bm) {
                    psBici.setNull(8, Types.VARCHAR);
                    psBici.setNull(9, Types.VARCHAR);
                    psBici.setString(10, bm.getTipoSuspension());
                    psBici.setInt(11, bm.getCantidadVelocidades());
                }

                psBici.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ya existe una bicicleta registrada con la orden " + b.getOrdenTrabajo());
            }
            throw new RuntimeException("Error al guardar bicicleta en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Bicicleta b) {
        String sqlCiclista = "UPDATE ciclistas SET nombre_completo = ?, telefono = ? WHERE rut = ?";
        String sqlBici = "UPDATE bicicletas SET marca = ?, aro = ?, material_marco = ?, estado = ?, " +
                "tipo_freno = ?, incluye_accesorios = ?, tipo_suspension = ?, cantidad_velocidades = ? " +
                "WHERE orden_trabajo = ?";

        try (Connection conn = ConexionBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCiclista = conn.prepareStatement(sqlCiclista);
                 PreparedStatement psBici = conn.prepareStatement(sqlBici)) {

                Ciclista c = b.getCiclista();
                psCiclista.setString(1, c.getNombreCompleto());
                psCiclista.setString(2, c.getTelefono());
                psCiclista.setString(3, c.getRut());
                psCiclista.executeUpdate();

                psBici.setString(1, b.getMarca());
                psBici.setInt(2, b.getAro());
                psBici.setString(3, b.getMaterialMarco());
                psBici.setString(4, b.getEstado());

                if (b instanceof BicicletaUrbana bu) {
                    psBici.setString(5, bu.getTipoFreno());
                    psBici.setString(6, bu.getIncluyeAccesorios());
                    psBici.setNull(7, Types.VARCHAR);
                    psBici.setNull(8, Types.INTEGER);
                } else if (b instanceof BicicletaMontana bm) {
                    psBici.setNull(5, Types.VARCHAR);
                    psBici.setNull(6, Types.VARCHAR);
                    psBici.setString(7, bm.getTipoSuspension());
                    psBici.setInt(8, bm.getCantidadVelocidades());
                }
                psBici.setString(9, b.getOrdenTrabajo());

                psBici.executeUpdate();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar bicicleta en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String ordenTrabajo) {
        String sql = "DELETE FROM bicicletas WHERE orden_trabajo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ordenTrabajo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar bicicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarBicicletasPorCiclista(String rutCiclista) {
        String sql = "SELECT COUNT(*) FROM bicicletas WHERE rut_ciclista = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutCiclista.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al contar bicicletas del ciclista: " + e.getMessage(), e);
        }
        return 0;
    }
}