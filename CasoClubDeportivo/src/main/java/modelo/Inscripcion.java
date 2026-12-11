package modelo;

public abstract class Inscripcion {
    private final String identificador;
    private Socio socio;
    private int temporada;

    public Inscripcion(String identificador, Socio socio, int temporada) {
        this.identificador = identificador;
        this.socio = socio;
        this.temporada = temporada;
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
}