package modelo;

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

        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingresa el nombre completo");
        }

        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.length() != 9){
            throw new IllegalArgumentException("El telefono debe de tener maximo nueve digitos.");
        }

        for (int i = 0; i < telefono.length(); i++) {
            char caracter = telefono.charAt((i));

            if (caracter <'0' || caracter > '9') {
                throw new IllegalArgumentException("El telefono solo puede contener digitos.");
            }

        }
        this.telefono = telefono;
    }
}
