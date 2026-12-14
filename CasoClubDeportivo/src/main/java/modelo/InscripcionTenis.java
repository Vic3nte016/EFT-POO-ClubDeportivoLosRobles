package modelo;

public class InscripcionTenis extends Inscripcion implements Competitivo {
    private final int clases;
    private final boolean arriendaRaqueta;

    public InscripcionTenis(String codigo, Socio socio, int temporada, String categoria,
                           String dia, int clases, boolean arriendaRaqueta) {
        super(validarCodigo(codigo, "TEN", temporada), socio, temporada, categoria, dia);
        if (clases < 1 || clases > 8) {
            throw new IllegalArgumentException("Las clases deben estar entre 1 y 8.");
        }
        this.clases = clases;
        this.arriendaRaqueta = arriendaRaqueta;
    }

    public int getClases() {
        return clases;
    }

    public boolean isArriendaRaqueta() {
        return arriendaRaqueta;
    }

    @Override
    public String getDisciplina() {
        return "Tenis";
    }

    @Override
    public int calcularCuotaMensual() {
        // Se parte de $8000, mas $7000 por clase y $2000 si arrienda raqueta
        int extra = arriendaRaqueta ? 2000 : 0;
        return aplicarCategoria(8000 + 7000 * clases + extra);
    }

    @Override
    public boolean requiereLicencia() {
        return "Adulto".equals(getCategoria());
    }
}
