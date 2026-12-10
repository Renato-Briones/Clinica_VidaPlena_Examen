package cl.duoc.clinica_vidaplena.dao;
import cl.duoc.clinica_vidaplena.model.Paciente;
import java.util.List;

public interface PacienteDAO {

    List<Paciente>obtenerTodos() throws PersistenciaException;

    void insertar(Paciente paciente) throws PersistenciaException;

    void actualizar(Paciente paciente) throws PersistenciaException;

    void eliminar(String codigoFicha) throws PersistenciaException;
}