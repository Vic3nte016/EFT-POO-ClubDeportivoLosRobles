package modelo;

public class PruebaSocio {
    public static void main(String[] args) {
        try {
            Socio socio = new Socio("00000000-0", "Socio de prueba", "123456789");
            System.out.println("Socio creado. Teléfono: " + socio.getTelefono());
        } catch (IllegalArgumentException error) {
            System.out.println(error.getMessage());
        }
    }
}