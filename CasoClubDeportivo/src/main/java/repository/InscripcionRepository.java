package repository;

import dao.InscripcionDAO;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Inscripcion;
import modelo.Socio;

public class InscripcionRepository {
    // El controlador usa el repositorio y el DAO se encarga de hablar con MySQL
    private final InscripcionDAO dao;

    public InscripcionRepository(InscripcionDAO dao) {
        this.dao = dao;
    }

    public List<Inscripcion> listar() throws SQLException {
        return dao.listar();
    }

    public List<Socio> listarSocios() throws SQLException {
        return dao.listarSocios();
    }

    public void registrar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException {
        dao.insertar(inscripcion, socioNuevo);
    }

    public void editar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException {
        dao.actualizar(inscripcion, socioNuevo);
    }

    public void eliminar(String codigo) throws SQLException {
        dao.eliminar(codigo);
    }

    public Map<String, Integer> calcularCuotas(List<Inscripcion> inscripciones) {
        // Primero se cuenta cuantas inscripciones tiene cada socio usando su RUT
        Map<String, Integer> cantidades = new HashMap<>();
        for (Inscripcion inscripcion : inscripciones) {
            String rut = inscripcion.getSocio().getRut();
            cantidades.put(rut, cantidades.getOrDefault(rut, 0) + 1);
        }

        // El resultado guarda el monto final de cada inscripcion segun su codigo
        Map<String, Integer> cuotas = new HashMap<>();
        for (Inscripcion inscripcion : inscripciones) {
            int cantidad = cantidades.get(inscripcion.getSocio().getRut());
            cuotas.put(inscripcion.getIdentificador(), inscripcion.calcularCuotaMensual(cantidad));
        }
        return cuotas;
    }
}
