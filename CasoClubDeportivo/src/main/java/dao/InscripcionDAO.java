package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Inscripcion;
import modelo.Socio;

public interface InscripcionDAO {
    List<Inscripcion> listar() throws SQLException;
    List<Socio> listarSocios() throws SQLException;
    void insertar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException;
    void actualizar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}
