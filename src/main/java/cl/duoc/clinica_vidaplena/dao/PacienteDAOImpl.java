package cl.duoc.clinica_vidaplena.dao;

import cl.duoc.clinica_vidaplena.conexion.ConexionBD;
import cl.duoc.clinica_vidaplena.model.Fonasa;
import cl.duoc.clinica_vidaplena.model.Isapre;
import cl.duoc.clinica_vidaplena.model.Paciente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {

    private static final int PREVISION_FONASA = 1;
    private static final int PREVISION_ISAPRE = 2;

    @Override
    public List<Paciente> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT codigo_ficha, id_prevision, nombre_paciente, apellido_paciente,
                       anio_nacimiento, peso_kg, tipo_atencion, estado_atencion,
                       tramo_fonasa, nombre_isapre, dias_hospitalizacion,
                       nivel_urgencia, hospitalizado,
                       nomresponsable, rutresponsable, telefonoresponsable
                FROM paciente
                ORDER BY codigo_ficha
                """;
        List<Paciente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigoFicha = rs.getString("codigo_ficha");
                int idPrevision = rs.getInt("id_prevision");
                String nombrePaciente = rs.getString("nombre_paciente");
                String apellidoPaciente = rs.getString("apellido_paciente");
                int anioNacimiento = rs.getInt("anio_nacimiento");
                double pesoKg = rs.getDouble("peso_kg");
                String tipoAtencion = rs.getString("tipo_atencion");
                String estadoAtencion = rs.getString("estado_atencion");
                int diasHospitalizacion = rs.getInt("dias_hospitalizacion");
                String nivelUrgencia = rs.getString("nivel_urgencia");
                boolean hospitalizado = rs.getBoolean("hospitalizado");
                String nomResponsable = rs.getString("nomresponsable");
                String rutResponsable = rs.getString("rutresponsable");
                int telefonoResponsable = rs.getInt("telefonoresponsable");

                Paciente paciente;

                if (idPrevision == PREVISION_FONASA) {
                    paciente = new Fonasa(
                            nombrePaciente,
                            apellidoPaciente,
                            anioNacimiento,
                            pesoKg,
                            tipoAtencion,
                            rs.getString("tramo_fonasa"),
                            diasHospitalizacion,
                            nivelUrgencia,
                            hospitalizado,
                            nomResponsable,
                            rutResponsable,
                            telefonoResponsable
                    );
                } else {
                    paciente = new Isapre(
                            nombrePaciente,
                            apellidoPaciente,
                            anioNacimiento,
                            pesoKg,
                            tipoAtencion,
                            rs.getString("nombre_isapre"),
                            diasHospitalizacion,
                            nivelUrgencia,
                            hospitalizado,
                            nomResponsable,
                            rutResponsable,
                            telefonoResponsable
                    );
                }

                paciente.setCodigoFicha(codigoFicha);
                paciente.setEstadoAtencion(estadoAtencion);
                paciente.setNomResponsable(nomResponsable);
                paciente.setRutResponsable(rutResponsable);
                paciente.setTelefonoResponsable(telefonoResponsable);
                lista.add(paciente);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de pacientes.", e);
        }
    }

    private int contarPacientesPorResponsable(Connection conn, String rutResponsable, String excluirCodigoFicha) throws SQLException {
        String sql = (excluirCodigoFicha == null)
                ? "SELECT COUNT(*) FROM paciente WHERE rutresponsable = ?"
                : "SELECT COUNT(*) FROM paciente WHERE rutresponsable = ? AND codigo_ficha <> ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutResponsable.trim());
            if (excluirCodigoFicha != null) {
                ps.setString(2, excluirCodigoFicha.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public void insertar(Paciente paciente) throws PersistenciaException {
        String sql = """
                INSERT INTO paciente (codigo_ficha, id_prevision, nombre_paciente, apellido_paciente,
                                      anio_nacimiento, peso_kg, tipo_atencion, estado_atencion,
                                      tramo_fonasa, nombre_isapre, dias_hospitalizacion,
                                      nivel_urgencia, hospitalizado,
                                      nomresponsable, rutresponsable, telefonoresponsable)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int cantidadActual = contarPacientesPorResponsable(conn, paciente.getRutResponsable(), null);
            if (cantidadActual >= 3) {
                throw new PersistenciaException("El responsable ya tiene el máximo de 3 pacientes asignados.");
            }

            if (paciente instanceof Fonasa fonasa) {
                ps.setString(1, fonasa.getCodigoFicha());
                ps.setInt(2, PREVISION_FONASA);
                ps.setString(3, fonasa.getNombrePaciente());
                ps.setString(4, fonasa.getApellidoPaciente());
                ps.setInt(5, fonasa.getAnioNacimiento());
                ps.setDouble(6, fonasa.getPesoKg());
                ps.setString(7, fonasa.getTipoAtencion());
                ps.setString(8, fonasa.getEstadoAtencion());
                ps.setString(9, fonasa.getTramoFonasa());
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, fonasa.getDiasHospitalizacion());
                ps.setString(12, fonasa.getNivelUrgencia());
                ps.setBoolean(13, fonasa.isHospitalizado());
                ps.setString(14, fonasa.getNomResponsable());
                ps.setString(15, fonasa.getRutResponsable());
                ps.setInt(16, fonasa.getTelefonoResponsable());
            } else if (paciente instanceof Isapre isapre) {
                ps.setString(1, isapre.getCodigoFicha());
                ps.setInt(2, PREVISION_ISAPRE);
                ps.setString(3, isapre.getNombrePaciente());
                ps.setString(4, isapre.getApellidoPaciente());
                ps.setInt(5, isapre.getAnioNacimiento());
                ps.setDouble(6, isapre.getPesoKg());
                ps.setString(7, isapre.getTipoAtencion());
                ps.setString(8, isapre.getEstadoAtencion());
                ps.setNull(9, Types.VARCHAR);
                ps.setString(10, isapre.getNombreIsapre());
                ps.setInt(11, isapre.getDiasHospitalizacion());
                ps.setString(12, isapre.getNivelUrgencia());
                ps.setBoolean(13, isapre.isHospitalizado());
                ps.setString(14, isapre.getNomResponsable());
                ps.setString(15, isapre.getRutResponsable());
                ps.setInt(16, isapre.getTelefonoResponsable());
            } else {
                throw new PersistenciaException("Tipo de previsión de paciente no soportado.");
            }

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el paciente.", e);
        }
    }

    @Override
    public void actualizar(Paciente paciente) throws PersistenciaException {
        String sql = """
                UPDATE paciente
                SET id_prevision = ?, nombre_paciente = ?, apellido_paciente = ?,
                    anio_nacimiento = ?, peso_kg = ?, tipo_atencion = ?, estado_atencion = ?,
                    tramo_fonasa = ?, nombre_isapre = ?, dias_hospitalizacion = ?,
                    nivel_urgencia = ?, hospitalizado = ?,
                    nomresponsable = ?, rutresponsable = ?, telefonoresponsable = ?
                WHERE codigo_ficha = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int cantidadActual = contarPacientesPorResponsable(
                    conn,
                    paciente.getRutResponsable(),
                    paciente.getCodigoFicha()
            );
            if (cantidadActual >= 3) {
                throw new PersistenciaException("El responsable ya tiene el máximo de 3 pacientes asignados.");
            }

            if (paciente instanceof Fonasa fonasa) {
                ps.setInt(1, PREVISION_FONASA);
                ps.setString(2, fonasa.getNombrePaciente());
                ps.setString(3, fonasa.getApellidoPaciente());
                ps.setInt(4, fonasa.getAnioNacimiento());
                ps.setDouble(5, fonasa.getPesoKg());
                ps.setString(6, fonasa.getTipoAtencion());
                ps.setString(7, fonasa.getEstadoAtencion());
                ps.setString(8, fonasa.getTramoFonasa());
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, fonasa.getDiasHospitalizacion());
                ps.setString(11, fonasa.getNivelUrgencia());
                ps.setBoolean(12, fonasa.isHospitalizado());
                ps.setString(13, fonasa.getNomResponsable());
                ps.setString(14, fonasa.getRutResponsable());
                ps.setInt(15, fonasa.getTelefonoResponsable());
            } else if (paciente instanceof Isapre isapre) {
                ps.setInt(1, PREVISION_ISAPRE);
                ps.setString(2, isapre.getNombrePaciente());
                ps.setString(3, isapre.getApellidoPaciente());
                ps.setInt(4, isapre.getAnioNacimiento());
                ps.setDouble(5, isapre.getPesoKg());
                ps.setString(6, isapre.getTipoAtencion());
                ps.setString(7, isapre.getEstadoAtencion());
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, isapre.getNombreIsapre());
                ps.setInt(10, isapre.getDiasHospitalizacion());
                ps.setString(11, isapre.getNivelUrgencia());
                ps.setBoolean(12, isapre.isHospitalizado());
                ps.setString(13, isapre.getNomResponsable());
                ps.setString(14, isapre.getRutResponsable());
                ps.setInt(15, isapre.getTelefonoResponsable());
            } else {
                throw new PersistenciaException("Tipo de previsión de paciente no soportado.");
            }

            ps.setString(16, paciente.getCodigoFicha());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del paciente.", e);
        }
    }

    @Override
    public void eliminar(String codigoFicha) throws PersistenciaException {
        String sql = "DELETE FROM paciente WHERE codigo_ficha = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoFicha);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el paciente.", e);
        }
    }
}