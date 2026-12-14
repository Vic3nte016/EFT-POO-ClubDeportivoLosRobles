package modelo;

// Datos del socio que se guardan en la tabla socio
public class Socio {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el RUT del socio.");
        }

        String rutNormalizado = rut.trim().replace(".", "").toUpperCase(java.util.Locale.ROOT);
        if (!rutNormalizado.matches("[0-9]{1,8}-[0-9K]")) {
            throw new IllegalArgumentException("Ingresa el RUT con guion, por ejemplo 00000001-9.");
        }
        this.rut = rutNormalizado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el nombre completo");
        }

        String nombre = nombreCompleto.trim();
        if (nombre.length() > 120) {
            throw new IllegalArgumentException("El nombre admite hasta 120 caracteres.");
        }
        this.nombreCompleto = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.length() != 9){
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }

        for (int i = 0; i < telefono.length(); i++) {
            char caracter = telefono.charAt(i);

            if (caracter <'0' || caracter > '9') {
                throw new IllegalArgumentException("El telefono solo puede contener digitos.");
            }

        }
        this.telefono = telefono;
    }
    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
