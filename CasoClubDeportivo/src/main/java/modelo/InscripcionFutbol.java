package modelo;

import java.util.List;

public class InscripcionFutbol extends Inscripcion implements Competitivo {
    public static final List<String> POSICIONES =
            List.of("Arquero", "Defensa", "Mediocampista", "Delantero");
    public static final List<String> TALLAS = List.of("S", "M", "L", "XL");

    private final String posicion;
    private final String talla;

    public InscripcionFutbol(String codigo, Socio socio, int temporada, String categoria,
                            String dia, String posicion, String talla) {
        super(validarCodigo(codigo, "FUT", temporada), socio, temporada, categoria, dia);
        if (posicion == null || !POSICIONES.contains(posicion)
                || talla == null || !TALLAS.contains(talla)) {
            throw new IllegalArgumentException("Selecciona una posición y talla válidas.");
        }
        this.posicion = posicion;
        this.talla = talla;
    }

    public String getPosicion() {
        return posicion;
    }

    public String getTalla() {
        return talla;
    }

    @Override
    public String getDisciplina() {
        return "Futbol";
    }

    @Override
    public int calcularCuotaMensual() {
        // Futbol cuesta $12000 al mes y los arqueros pagan $3000 extra
        int extra = "Arquero".equals(posicion) ? 3000 : 0;
        return aplicarCategoria(12000 + extra);
    }

    @Override
    public boolean requiereLicencia() {
        return "Adulto".equals(getCategoria());
    }
}
