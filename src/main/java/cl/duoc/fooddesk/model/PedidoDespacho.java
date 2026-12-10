
package cl.duoc.fooddesk.model;

import java.time.LocalDateTime;

public class PedidoDespacho extends Pedido implements Calculable {

    private String direccion;
    private double distanciaKm;

    public PedidoDespacho(Cliente cliente, String direccion, double distanciaKm) {
        super(cliente);
        this.setDireccion(direccion);
        this.setDistanciaKm(distanciaKm);
    }

    public PedidoDespacho(String codigo, LocalDateTime fechaRegistro, Cliente cliente,
                          String direccion, double distanciaKm) {
        super(codigo, fechaRegistro, cliente);
        this.setDireccion(direccion);
        this.setDistanciaKm(distanciaKm);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion != null && !direccion.isBlank()) {
            this.direccion = direccion.trim();
        } else {
            throw new IllegalArgumentException("La direccion no puede estar vacia.");
        }
    }

    public double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(double distanciaKm) {
        if (distanciaKm >= 0.5 && distanciaKm <= 20) {
            this.distanciaKm = distanciaKm;
        } else {
            throw new IllegalArgumentException("La distancia debe estar entre 0.5 y 20 km.");
        }
    }

    @Override
    public double calcularTotal() {
        double subtotal = 0;

        for (int i = 0; i < getProductos().size(); i++) {
            subtotal += getProductos().get(i).getPrecio() * getCantidades().get(i);
        }

        return subtotal + 1500 + (500 * distanciaKm);
    }
}
