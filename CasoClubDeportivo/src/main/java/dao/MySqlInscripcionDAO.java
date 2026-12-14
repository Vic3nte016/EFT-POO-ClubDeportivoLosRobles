package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Inscripcion;
import modelo.InscripcionFutbol;
import modelo.InscripcionNatacion;
import modelo.InscripcionTenis;
import modelo.Socio;

public class MySqlInscripcionDAO implements InscripcionDAO {
    private final ConexionBD conexion;

    public MySqlInscripcionDAO(ConexionBD conexion) {
        this.conexion = conexion;
    }

    @Override
    public List<Inscripcion> listar() throws SQLException {
        // La consulta junta los datos de la inscripcion, del socio y de la disciplina
        String sql = """
                SELECT i.codigo, i.categoria, i.dia, i.estado, s.rut, s.nombre_completo, s.telefono,
                       f.posicion, f.talla, n.nivel, n.sesiones, t.clases, t.raqueta
                FROM inscripcion i
                JOIN socio s ON i.socio_rut = s.rut
                LEFT JOIN futbol f ON i.codigo = f.codigo
                LEFT JOIN natacion n ON i.codigo = n.codigo
                LEFT JOIN tenis t ON i.codigo = t.codigo
                ORDER BY i.codigo
                """;
        List<Inscripcion> inscripciones = new ArrayList<>();
        try (Connection bd = conexion.conectar();
             PreparedStatement consulta = bd.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                inscripciones.add(leerInscripcion(filas));
            }
        }
        return inscripciones;
    }

    private Inscripcion leerInscripcion(ResultSet fila) throws SQLException {
        String codigo = fila.getString("codigo");
        // El ano viene incluido en el codigo, por ejemplo FUT-2026-001
        int temporada = Integer.parseInt(codigo.substring(4, 8));
        Socio socio = leerSocio(fila);
        String categoria = fila.getString("categoria");
        String dia = fila.getString("dia");

        Inscripcion inscripcion = switch (codigo.substring(0, 3)) {
            case "FUT" -> new InscripcionFutbol(codigo, socio, temporada, categoria, dia,
                    fila.getString("posicion"), fila.getString("talla"));
            case "NAT" -> new InscripcionNatacion(codigo, socio, temporada, categoria, dia,
                    fila.getInt("nivel"), fila.getInt("sesiones"));
            case "TEN" -> new InscripcionTenis(codigo, socio, temporada, categoria, dia,
                    fila.getInt("clases"), fila.getBoolean("raqueta"));
            default -> throw new SQLException("El código tiene un prefijo desconocido: " + codigo);
        };
        inscripcion.setEstado(fila.getString("estado"));
        return inscripcion;
    }

    private Socio leerSocio(ResultSet fila) throws SQLException {
        return new Socio(fila.getString("rut"), fila.getString("nombre_completo"),
                fila.getString("telefono"));
    }

    @Override
    public List<Socio> listarSocios() throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono FROM socio ORDER BY nombre_completo, rut";
        List<Socio> socios = new ArrayList<>();
        try (Connection bd = conexion.conectar();
             PreparedStatement consulta = bd.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                socios.add(leerSocio(filas));
            }
        }
        return socios;
    }

    @Override
    public void insertar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException {
        guardar(inscripcion, socioNuevo, false);
    }

    @Override
    public void actualizar(Inscripcion inscripcion, boolean socioNuevo) throws SQLException {
        guardar(inscripcion, socioNuevo, true);
    }

    private void guardar(Inscripcion inscripcion, boolean socioNuevo, boolean edicion)
            throws SQLException {
        try (Connection bd = conexion.conectar()) {
            // Se guarda el socio nuevo, la inscripcion y su detalle en una sola operacion
            bd.setAutoCommit(false);
            try {
                if (socioNuevo) {
                    insertarSocio(bd, inscripcion.getSocio());
                }
                guardarDatosComunes(bd, inscripcion, edicion);

                // Cada deporte tiene detalles distintos y se guardan en su propia tabla
                if (inscripcion instanceof InscripcionFutbol futbol) {
                    String sql = edicion ? "UPDATE futbol SET posicion = ?, talla = ? WHERE codigo = ?"
                            : "INSERT INTO futbol (posicion, talla, codigo) VALUES (?, ?, ?)";
                    try (PreparedStatement orden = bd.prepareStatement(sql)) {
                        orden.setString(1, futbol.getPosicion());
                        orden.setString(2, futbol.getTalla());
                        orden.setString(3, futbol.getIdentificador());
                        verificarFila(orden);
                    }
                } else if (inscripcion instanceof InscripcionNatacion natacion) {
                    String sql = edicion ? "UPDATE natacion SET nivel = ?, sesiones = ? WHERE codigo = ?"
                            : "INSERT INTO natacion (nivel, sesiones, codigo) VALUES (?, ?, ?)";
                    try (PreparedStatement orden = bd.prepareStatement(sql)) {
                        orden.setInt(1, natacion.getNivel());
                        orden.setInt(2, natacion.getSesiones());
                        orden.setString(3, natacion.getIdentificador());
                        verificarFila(orden);
                    }
                } else if (inscripcion instanceof InscripcionTenis tenis) {
                    String sql = edicion ? "UPDATE tenis SET clases = ?, raqueta = ? WHERE codigo = ?"
                            : "INSERT INTO tenis (clases, raqueta, codigo) VALUES (?, ?, ?)";
                    try (PreparedStatement orden = bd.prepareStatement(sql)) {
                        orden.setInt(1, tenis.getClases());
                        orden.setBoolean(2, tenis.isArriendaRaqueta());
                        orden.setString(3, tenis.getIdentificador());
                        verificarFila(orden);
                    }
                } else {
                    throw new IllegalArgumentException("Disciplina desconocida.");
                }
                bd.commit();
            } catch (SQLException | RuntimeException error) {
                try {
                    // Si algo falla, se deshacen los cambios de este guardado
                    bd.rollback();
                } catch (SQLException falloRollback) {
                    error.addSuppressed(falloRollback);
                }
                throw error;
            }
        }
    }

    private void insertarSocio(Connection bd, Socio socio) throws SQLException {
        // Aqui se guarda el RUT, el nombre y el telefono de un socio nuevo
        String sql = "INSERT INTO socio (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
        try (PreparedStatement orden = bd.prepareStatement(sql)) {
            orden.setString(1, socio.getRut());
            orden.setString(2, socio.getNombreCompleto());
            orden.setString(3, socio.getTelefono());
            verificarFila(orden);
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Ese RUT ya está registrado. Selecciónalo en la lista.", error);
            }
            throw error;
        }
    }

    private void guardarDatosComunes(Connection bd, Inscripcion i, boolean edicion)
            throws SQLException {
        // Guarda los datos comunes de la inscripcion y el RUT que la vincula al socio
        String sql = edicion
                ? "UPDATE inscripcion SET socio_rut = ?, categoria = ?, dia = ?, estado = ? WHERE codigo = ?"
                : "INSERT INTO inscripcion (socio_rut, categoria, dia, estado, codigo) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement orden = bd.prepareStatement(sql)) {
            orden.setString(1, i.getSocio().getRut());
            orden.setString(2, i.getCategoria());
            orden.setString(3, i.getDiaEntrenamiento());
            orden.setString(4, edicion ? i.getEstado() : "Postulada");
            orden.setString(5, i.getIdentificador());
            verificarFila(orden);
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                throw new IllegalArgumentException("El código ya existe. Ingresa otro correlativo.", error);
            }
            throw error;
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        // Al borrar la inscripcion, MySQL borra tambien el detalle de su deporte
        String sql = "DELETE FROM inscripcion WHERE codigo = ?";
        try (Connection bd = conexion.conectar();
             PreparedStatement orden = bd.prepareStatement(sql)) {
            orden.setString(1, codigo);
            verificarFila(orden);
        }
    }

    private void verificarFila(PreparedStatement orden) throws SQLException {
        if (orden.executeUpdate() != 1) {
            throw new SQLException("La operación no encontró exactamente una fila.");
        }
    }
}
