package modelo;

public class InscripcionNatacion extends Inscripcion {
    private final int nivel;
    private final int sesiones;

    public InscripcionNatacion(String codigo, Socio socio, int temporada, String categoria,
                              String dia, int nivel, int sesiones) {
        super(validarCodigo(codigo, "NAT", temporada), socio, temporada, categoria, dia);
        if (nivel < 1 || nivel > 5 || sesiones < 1 || sesiones > 5) {
            throw new IllegalArgumentException("El nivel y las sesiones deben estar entre 1 y 5.");
        }
        this.nivel = nivel;
        this.sesiones = sesiones;
    }

    public int getNivel() {
        return nivel;
    }

    public int getSesiones() {
        return sesiones;
    }

    @Override
    public String getDisciplina() {
        return "Natacion";
    }

    @Override
    public int calcularCuotaMensual() {
        // Se parte de $10000 y se suman $4000 por cada sesion semanal
        return aplicarCategoria(10000 + 4000 * sesiones);
    }
}
