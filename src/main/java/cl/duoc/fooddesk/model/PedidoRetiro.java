package cl.duoc.fooddesk.model;

import java.time.LocalDateTime;

public class PedidoRetiro extends Pedido implements Calculable {

    private LocalDateTime horaRetiro;
    private String nombrePersonaRetira;

    public PedidoRetiro(Cliente cliente, LocalDateTime horaRetiro, String nombrePersonaRetira) {
        super(cliente);
        this.setHoraRetiro(horaRetiro);
        this.setNombrePersonaRetira(nombrePersonaRetira);
    }

    public PedidoRetiro(String codigo, LocalDateTime fechaRegistro, Cliente cliente,
                        LocalDateTime horaRetiro, String nombrePersonaRetira) {
        super(codigo, fechaRegistro, cliente);
        this.setHoraRetiro(horaRetiro);
        this.setNombrePersonaRetira(nombrePersonaRetira);
    }

    public LocalDateTime getHoraRetiro() {
        return horaRetiro;
    }

    public void setHoraRetiro(LocalDateTime horaRetiro) {
        if (horaRetiro != null) {
            this.horaRetiro = horaRetiro;
        } else {
            throw new IllegalArgumentException("La hora de retiro no puede estar vacia.");
        }
    }

    public String getNombrePersonaRetira() {
        return nombrePersonaRetira;
    }

    public void setNombrePersonaRetira(String nombrePersonaRetira) {
        if (nombrePersonaRetira != null && !nombrePersonaRetira.isBlank()) {
            this.nombrePersonaRetira = nombrePersonaRetira.trim();
        } else {
            throw new IllegalArgumentException("El nombre de quien retira no puede estar vacio.");
        }
    }
    @Override
    public double calcularTotal() {
        double subtotal = 0;

        for (int i = 0; i < getProductos().size(); i++) {
            subtotal += getProductos().get(i).getPrecio() * getCantidades().get(i);
        }

        return subtotal * 0.95;
    }
}