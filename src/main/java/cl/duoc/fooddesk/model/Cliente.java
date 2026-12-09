package cl.duoc.fooddesk.model;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setTelefono(telefono);
        this.setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut != null && !rut.isBlank()) {
            this.rut = rut.trim();
        } else {
            throw new IllegalArgumentException("El RUT no puedee estar vacio.");
        }
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto != null && !nombreCompleto.isBlank()) {
            this.nombreCompleto = nombreCompleto.trim();
        } else {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono != null && telefono.matches("[0-9]{9}")) {
            this.telefono = telefono;
        } else {
            throw new IllegalArgumentException("El tellfono debe tener 9 digitos.");
        }
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo != null && correo.contains("@") && correo.contains(".")) {
            this.correo = correo.trim();
        } else {
            throw new IllegalArgumentException("El correo electronico no es valido.");
        }
    }
}
