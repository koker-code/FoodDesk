package cl.duoc.fooddesk.model;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class Pedido {

    private static int contadorPedidos = 1;

    private int id;
    private final String codigo;
    private LocalDateTime fechaRegistro;
    private Cliente cliente;
    private ArrayList<Producto> productos;
    private ArrayList<Integer> cantidades;
    private String estado;

    public Pedido(Cliente cliente) {
        this(String.format("FD-%04d", contadorPedidos++),
                LocalDateTime.now(), cliente);
    }

    public Pedido(String codigo, LocalDateTime fechaRegistro, Cliente cliente) {
        this.codigo = codigo;
        this.fechaRegistro = fechaRegistro;
        this.cliente = cliente;
        this.productos = new ArrayList<>();
        this.cantidades = new ArrayList<>();
        this.estado = "Recibido";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id >= 0) {
            this.id = id;
        } else {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public ArrayList<Producto> getProductos() {
        return productos;
    }

    public ArrayList<Integer> getCantidades() {
        return cantidades;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado != null &&
                (estado.equals("Recibido") ||
                        estado.equals("En preparacion") ||
                        estado.equals("Listo") ||
                        estado.equals("Entregado"))) {
            this.estado = estado;
        } else {
            throw new IllegalArgumentException("El estado del pedido no es valido.");
        }
    }
    public void agregarProducto(Producto producto, int cantidad) {
        if (producto != null && cantidad > 0) {
            productos.add(producto);
            cantidades.add(cantidad);
        }
    }
}