package modelo;

import java.util.List;

// Datos que comparten las inscripciones de todos los deportes
public abstract class Inscripcion {
    public static final List<String> ESTADOS =
            List.of("Postulada", "Inscrita", "Activa", "Retirada");
    private final String identificador;
    private final Socio socio;
    private final int temporada;
    private final String categoria;
    private final String diaEntrenamiento;
    private String estado;

    protected Inscripcion(String identificador, Socio socio, int temporada,
                          String categoria, String diaEntrenamiento) {
        if (identificador == null || identificador.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el codigo de la inscripcion.");
        }

        if (socio == null) {
            throw new IllegalArgumentException("Selecciona un socio.");
        }

        if (temporada < 2025 || temporada > 2030) {
            throw new IllegalArgumentException("La temporada debe estar entre 2025 y 2030.");
        }

        boolean categoriaValida = "Juvenil".equals(categoria)
                || "Adulto".equals(categoria)
                || "Senior".equals(categoria);

        if (!categoriaValida) {
            throw new IllegalArgumentException("Selecciona Juvenil, Adulto o Senior.");
        }

        boolean diaValido = "Lunes".equals(diaEntrenamiento)
                || "Martes".equals(diaEntrenamiento)
                || "Miercoles".equals(diaEntrenamiento)
                || "Jueves".equals(diaEntrenamiento)
                || "Viernes".equals(diaEntrenamiento)
                || "Sabado".equals(diaEntrenamiento);

        if (!diaValido) {
            throw new IllegalArgumentException("Selecciona un dia entre lunes y sabado.");
        }

        this.identificador = identificador;
        this.socio = socio;
        this.temporada = temporada;
        this.categoria = categoria;
        this.diaEntrenamiento = diaEntrenamiento;
        this.estado = "Postulada";
    }

    public String getIdentificador() {
        return identificador;
    }

    public Socio getSocio() {
        return socio;
    }

    public int getTemporada() {
        return temporada;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDiaEntrenamiento() {
        return diaEntrenamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!ESTADOS.contains(estado == null ? "" : estado)) {
            throw new IllegalArgumentException("Selecciona un estado válido.");
        }
        this.estado = estado;
    }

    protected static String validarCodigo(String codigo, String prefijo, int temporada) {
        if (codigo == null || !codigo.matches(prefijo + "-" + temporada + "-[0-9]{3}")) {
            throw new IllegalArgumentException("Usa el formato " + prefijo + "-" + temporada + "-001.");
        }
        return codigo;
    }

    // Si el socio esta en la categoria Senior, se cobra el 80 % de la cuota
    protected int aplicarCategoria(int cuota) {
        return "Senior".equals(categoria) ? cuota * 80 / 100 : cuota;
    }

    // R4: desde tres inscripciones se descuenta un 10 % a cada cuota del mismo socio
    public int calcularCuotaMensual(int cantidadDelSocio) {
        int cuota = calcularCuotaMensual();
        return cantidadDelSocio >= 3 ? cuota * 90 / 100 : cuota;
    }

    public abstract String getDisciplina();

    public abstract int calcularCuotaMensual();
}