package cl.duoc.fooddesk.controller;

import cl.duoc.fooddesk.dao.ClienteDAO;
import cl.duoc.fooddesk.dao.ClienteDAOImpl;
import cl.duoc.fooddesk.dao.ProductoDAO;
import cl.duoc.fooddesk.dao.ProductoDAOImpl;
import cl.duoc.fooddesk.dao.PedidoDAO;
import cl.duoc.fooddesk.dao.PedidoDAOImpl;
import cl.duoc.fooddesk.dao.PersistenciaException;

import cl.duoc.fooddesk.model.Cliente;
import cl.duoc.fooddesk.model.Producto;
import cl.duoc.fooddesk.model.Pedido;
import cl.duoc.fooddesk.model.PedidoRetiro;
import cl.duoc.fooddesk.model.PedidoDespacho;
import cl.duoc.fooddesk.model.Calculable;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainController {

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();
    private final PedidoDAO pedidoDAO = new PedidoDAOImpl();

    @FXML private ComboBox<String> cbModulo;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtPrecio;

    @FXML private ComboBox<String> cbTipoPedido;
    @FXML private ComboBox<String> cbClientePedido;
    @FXML private ComboBox<String> cbEstadoPedido;
    @FXML private ComboBox<String> cbProductoPedido;

    @FXML private TextField txtCantidad;
    @FXML private TextField txtHoraRetiro;
    @FXML private TextField txtNombreRetira;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtDistancia;

    @FXML private ListView<String> listaProductosPedido;
    @FXML private Label lblTotalPedido;

    @FXML private TableView<Object> tabla;
    @FXML private TableColumn<Object, String> colId;
    @FXML private TableColumn<Object, String> colNombre;
    @FXML private TableColumn<Object, String> colDescripcion;
    @FXML private TableColumn<Object, String> colTelefono;
    @FXML private TableColumn<Object, String> colPrecio;
    @FXML private TableColumn<Object, String> colEstado;

    @FXML private Label lblMensaje;

    private Object enEdicion;

    private final ArrayList<Producto> productosPedido = new ArrayList<>();
    private final ArrayList<Integer> cantidadesPedido = new ArrayList<>();

    private List<Cliente> clientesDisponibles = new ArrayList<>();
    private List<Producto> productosDisponibles = new ArrayList<>();

    @FXML
    private void initialize() {

        cbModulo.setItems(FXCollections.observableArrayList(
                "Clientes",
                "Productos",
                "Pedidos"
        ));

        cbTipoPedido.setItems(FXCollections.observableArrayList(
                "Retiro",
                "Despacho"
        ));

        cbEstadoPedido.setItems(FXCollections.observableArrayList(
                "Recibido",
                "En preparacion",
                "Listo",
                "Entregado"
        ));

        cbModulo.setValue("Clientes");

        cbModulo.valueProperty().addListener(
                (obs, anterior, actual) -> {
                    limpiarFormulario();
                    cargarTabla();
                }
        );

        cbTipoPedido.valueProperty().addListener(
                (obs, anterior, actual) -> {
                    actualizarCamposPedido();
                    actualizarTotalPedido();
                }
        );

        txtDistancia.textProperty().addListener(
                (obs, anterior, actual) -> actualizarTotalPedido()
        );

        colId.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 0)));

        colNombre.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 1)));

        colDescripcion.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 2)));

        colTelefono.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 3)));

        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 4)));

        colEstado.setCellValueFactory(c ->
                new SimpleStringProperty(obtenerColumna(c.getValue(), 5)));

        tabla.setPlaceholder(new Label("No hay registros para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    private void actualizarCampos() {

        String modulo = cbModulo.getValue();

        boolean esCliente = "Clientes".equals(modulo);
        boolean esProducto = "Productos".equals(modulo);
        boolean esPedido = "Pedidos".equals(modulo);

        txtRut.setDisable(!esCliente);
        txtTelefono.setDisable(!esCliente);
        txtCorreo.setDisable(!esCliente);

        txtDescripcion.setDisable(!esProducto);
        txtPrecio.setDisable(!esProducto);

        txtNombre.setDisable(esPedido);

        cbTipoPedido.setDisable(!esPedido);
        cbClientePedido.setDisable(!esPedido);
        cbEstadoPedido.setDisable(!esPedido);
        cbProductoPedido.setDisable(!esPedido);
        txtCantidad.setDisable(!esPedido);

        listaProductosPedido.setDisable(!esPedido);

        actualizarCamposPedido();

        if (esCliente) {
            txtRut.setPromptText("RUT del cliente");
        } else {
            txtRut.setPromptText("No requerido para este módulo");
        }

        if (esProducto) {
            txtNombre.setPromptText("Nombre del producto");
        } else {
            txtNombre.setPromptText("Nombre");
        }
    }

    private void actualizarCamposPedido() {

        boolean esPedido = "Pedidos".equals(cbModulo.getValue());
        boolean esRetiro = "Retiro".equals(cbTipoPedido.getValue());
        boolean esDespacho = "Despacho".equals(cbTipoPedido.getValue());

        txtHoraRetiro.setDisable(!esPedido || !esRetiro);
        txtNombreRetira.setDisable(!esPedido || !esRetiro);

        txtDireccion.setDisable(!esPedido || !esDespacho);
        txtDistancia.setDisable(!esPedido || !esDespacho);
    }

    @FXML
    private void onGuardar() {

        try {

            if (cbModulo.getValue().equals("Clientes")) {

                Cliente cliente = new Cliente(
                        txtRut.getText(),
                        txtNombre.getText(),
                        txtTelefono.getText(),
                        txtCorreo.getText()
                );

                if (enEdicion == null) {
                    clienteDAO.insertar(cliente);
                    mostrarMensaje("Cliente registrado correctamente.");
                } else {
                    clienteDAO.actualizar(cliente);
                    mostrarMensaje("Cliente actualizado correctamente.");
                }

            } else if (cbModulo.getValue().equals("Productos")) {

                double precio = Double.parseDouble(
                        txtPrecio.getText().trim().replace(",", ".")
                );

                int id = 0;

                if (enEdicion != null) {
                    Producto productoAnterior = (Producto) enEdicion;
                    id = productoAnterior.getId();
                }

                Producto producto = new Producto(
                        id,
                        txtNombre.getText(),
                        txtDescripcion.getText(),
                        precio
                );

                if (enEdicion == null) {
                    productoDAO.insertar(producto);
                    mostrarMensaje("Producto registrado correctamente.");
                } else {
                    productoDAO.actualizar(producto);
                    mostrarMensaje("Producto actualizado correctamente.");
                }

            } else if (cbModulo.getValue().equals("Pedidos")) {

                guardarPedido();
            }

            limpiarFormulario();
            cargarTabla();

        } catch (NumberFormatException e) {
            mostrarMensaje("Revisa los valores numéricos ingresados.");
        } catch (DateTimeParseException e) {
            mostrarMensaje("La hora debe tener el formato HH:mm.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    private void guardarPedido() throws PersistenciaException {

        Cliente cliente = obtenerClienteSeleccionado();

        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona un cliente.");
        }

        if (productosPedido.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto.");
        }

        String tipo = cbTipoPedido.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de pedido.");
        }

        Pedido pedido;

        if (tipo.equals("Retiro")) {

            LocalTime hora = LocalTime.parse(txtHoraRetiro.getText().trim());

            if (enEdicion == null) {

                pedido = new PedidoRetiro(
                        cliente,
                        LocalDateTime.of(LocalDate.now(), hora),
                        txtNombreRetira.getText()
                );

            } else {

                Pedido pedidoAnterior = (Pedido) enEdicion;

                pedido = new PedidoRetiro(
                        pedidoAnterior.getCodigo(),
                        pedidoAnterior.getFechaRegistro(),
                        cliente,
                        LocalDateTime.of(LocalDate.now(), hora),
                        txtNombreRetira.getText()
                );
            }

        } else {

            double distancia = Double.parseDouble(
                    txtDistancia.getText().trim().replace(",", ".")
            );

            if (enEdicion == null) {

                pedido = new PedidoDespacho(
                        cliente,
                        txtDireccion.getText(),
                        distancia
                );

            } else {

                Pedido pedidoAnterior = (Pedido) enEdicion;

                pedido = new PedidoDespacho(
                        pedidoAnterior.getCodigo(),
                        pedidoAnterior.getFechaRegistro(),
                        cliente,
                        txtDireccion.getText(),
                        distancia
                );
            }
        }

        for (int i = 0; i < productosPedido.size(); i++) {

            pedido.agregarProducto(
                    productosPedido.get(i),
                    cantidadesPedido.get(i)
            );
        }

        if (cbEstadoPedido.getValue() != null) {
            pedido.setEstado(cbEstadoPedido.getValue());
        }

        if (enEdicion == null) {

            pedidoDAO.insertar(pedido);
            mostrarMensaje("Pedido registrado: " + pedido.getCodigo());

        } else {

            pedido.setId(((Pedido) enEdicion).getId());
            pedidoDAO.actualizar(pedido);
            mostrarMensaje("Pedido actualizado correctamente.");
        }
    }

    @FXML
    private void onAgregarProducto() {

        try {

            Producto producto = obtenerProductoSeleccionado();

            if (producto == null) {
                mostrarMensaje("Selecciona un producto.");
                return;
            }

            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            if (cantidad <= 0) {
                mostrarMensaje("La cantidad debe ser mayor que cero.");
                return;
            }

            productosPedido.add(producto);
            cantidadesPedido.add(cantidad);

            actualizarListaProductos();
            actualizarTotalPedido();

            txtCantidad.clear();

            mostrarMensaje("Producto agregado al pedido.");

        } catch (NumberFormatException e) {
            mostrarMensaje("Ingresa una cantidad válida.");
        }
    }

    @FXML
    private void onQuitarProducto() {

        int indice = listaProductosPedido.getSelectionModel().getSelectedIndex();

        if (indice < 0) {
            mostrarMensaje("Selecciona un producto de la lista.");
            return;
        }

        productosPedido.remove(indice);
        cantidadesPedido.remove(indice);

        actualizarListaProductos();
        actualizarTotalPedido();

        mostrarMensaje("Producto quitado del pedido.");
    }

    private void actualizarListaProductos() {

        listaProductosPedido.getItems().clear();

        for (int i = 0; i < productosPedido.size(); i++) {

            Producto producto = productosPedido.get(i);
            int cantidad = cantidadesPedido.get(i);

            listaProductosPedido.getItems().add(
                    producto.getNombre() + " x " + cantidad
            );
        }
    }

    private void actualizarTotalPedido() {

        double subtotal = 0;

        for (int i = 0; i < productosPedido.size(); i++) {

            subtotal += productosPedido.get(i).getPrecio()
                    * cantidadesPedido.get(i);
        }

        double total = subtotal;

        if ("Retiro".equals(cbTipoPedido.getValue())) {

            total = subtotal * 0.95;

        } else if ("Despacho".equals(cbTipoPedido.getValue())) {

            try {

                double distancia = Double.parseDouble(
                        txtDistancia.getText().trim().replace(",", ".")
                );

                total = subtotal + 1500 + (500 * distancia);

            } catch (NumberFormatException e) {

                total = subtotal + 1500;
            }
        }

        lblTotalPedido.setText("Total: " + formatearPrecio(total));
    }

    private Cliente obtenerClienteSeleccionado() {

        String seleccionado = cbClientePedido.getValue();

        if (seleccionado == null) {
            return null;
        }

        for (Cliente cliente : clientesDisponibles) {

            if (seleccionado.startsWith(cliente.getRut() + " - ")) {
                return cliente;
            }
        }

        return null;
    }

    private Producto obtenerProductoSeleccionado() {

        String seleccionado = cbProductoPedido.getValue();

        if (seleccionado == null) {
            return null;
        }

        for (Producto producto : productosDisponibles) {

            if (seleccionado.startsWith(producto.getId() + " - ")) {
                return producto;
            }
        }

        return null;
    }

    private void cargarOpcionesPedido() throws PersistenciaException {

        clientesDisponibles = clienteDAO.obtenerTodos();
        productosDisponibles = productoDAO.obtenerTodos();

        ArrayList<String> clientes = new ArrayList<>();

        for (Cliente cliente : clientesDisponibles) {

            clientes.add(
                    cliente.getRut() + " - " + cliente.getNombreCompleto()
            );
        }

        cbClientePedido.setItems(
                FXCollections.observableArrayList(clientes)
        );

        ArrayList<String> productos = new ArrayList<>();

        for (Producto producto : productosDisponibles) {

            productos.add(
                    producto.getId() + " - " + producto.getNombre()
            );
        }

        cbProductoPedido.setItems(
                FXCollections.observableArrayList(productos)
        );
    }

    @FXML
    private void onEditar() {

        Object seleccionado = tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Selecciona un registro de la tabla.");
            return;
        }

        enEdicion = seleccionado;

        if (seleccionado instanceof Cliente cliente) {

            txtRut.setText(cliente.getRut());
            txtNombre.setText(cliente.getNombreCompleto());
            txtTelefono.setText(cliente.getTelefono());
            txtCorreo.setText(cliente.getCorreo());

            mostrarMensaje("Editando cliente.");

        } else if (seleccionado instanceof Producto producto) {

            txtNombre.setText(producto.getNombre());
            txtDescripcion.setText(producto.getDescripcion());
            txtPrecio.setText(String.valueOf(producto.getPrecio()));

            mostrarMensaje("Editando producto.");

        } else if (seleccionado instanceof Pedido pedido) {

            try {

                cargarOpcionesPedido();

                cbTipoPedido.setValue(
                        pedido instanceof PedidoRetiro ? "Retiro" : "Despacho"
                );

                cbEstadoPedido.setValue(pedido.getEstado());

                cbClientePedido.setValue(
                        pedido.getCliente().getRut() + " - "
                                + pedido.getCliente().getNombreCompleto()
                );

                productosPedido.clear();
                cantidadesPedido.clear();

                for (int i = 0; i < pedido.getProductos().size(); i++) {

                    productosPedido.add(pedido.getProductos().get(i));
                    cantidadesPedido.add(pedido.getCantidades().get(i));
                }

                actualizarListaProductos();

                if (pedido instanceof PedidoRetiro retiro) {

                    txtHoraRetiro.setText(
                            retiro.getHoraRetiro().toLocalTime().toString()
                    );

                    txtNombreRetira.setText(
                            retiro.getNombrePersonaRetira()
                    );

                } else if (pedido instanceof PedidoDespacho despacho) {

                    txtDireccion.setText(despacho.getDireccion());

                    txtDistancia.setText(
                            String.valueOf(despacho.getDistanciaKm())
                    );
                }

                actualizarTotalPedido();

                mostrarMensaje("Editando pedido " + pedido.getCodigo());

            } catch (PersistenciaException e) {
                mostrarMensaje(e.getMessage());
            }
        }
    }

    @FXML
    private void onCancelar() {

        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {

        Object seleccionado = tabla.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Selecciona un registro para eliminar.");
            return;
        }

        try {

            if (seleccionado instanceof Cliente cliente) {

                clienteDAO.eliminar(cliente.getRut());
                mostrarMensaje("Cliente eliminado correctamente.");

            } else if (seleccionado instanceof Producto producto) {

                productoDAO.eliminar(producto.getId());
                mostrarMensaje("Producto eliminado correctamente.");

            } else if (seleccionado instanceof Pedido pedido) {

                pedidoDAO.eliminar(pedido.getId());
                mostrarMensaje("Pedido eliminado correctamente.");
            }

            limpiarFormulario();
            cargarTabla();

        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    private void configurarColumnas() {

        String modulo = cbModulo.getValue();

        if ("Clientes".equals(modulo)) {

            colId.setText("RUT");
            colNombre.setText("Nombre");
            colDescripcion.setText("Correo");
            colTelefono.setText("Teléfono");
            colPrecio.setText("Precio");

            colId.setVisible(true);
            colNombre.setVisible(true);
            colDescripcion.setVisible(true);
            colTelefono.setVisible(true);
            colPrecio.setVisible(false);
            colEstado.setVisible(false);

        } else if ("Productos".equals(modulo)) {

            colId.setText("ID");
            colNombre.setText("Nombre");
            colDescripcion.setText("Descripción");
            colTelefono.setText("Teléfono");
            colPrecio.setText("Precio");

            colId.setVisible(true);
            colNombre.setVisible(true);
            colDescripcion.setVisible(true);
            colTelefono.setVisible(false);
            colPrecio.setVisible(true);
            colEstado.setVisible(false);

        } else if ("Pedidos".equals(modulo)) {

            colId.setText("ID");
            colNombre.setText("Código");
            colDescripcion.setText("Cliente");
            colTelefono.setText("Tipo");
            colPrecio.setText("Total");
            colEstado.setText("Estado");

            colId.setVisible(true);
            colNombre.setVisible(true);
            colDescripcion.setVisible(true);
            colTelefono.setVisible(true);
            colPrecio.setVisible(true);
            colEstado.setVisible(true);
        }
    }

    private void cargarTabla() {

        try {

            configurarColumnas();

            tabla.getItems().clear();

            if (cbModulo.getValue().equals("Clientes")) {

                tabla.getItems().setAll(clienteDAO.obtenerTodos());

            } else if (cbModulo.getValue().equals("Productos")) {

                tabla.getItems().setAll(productoDAO.obtenerTodos());

            } else if (cbModulo.getValue().equals("Pedidos")) {

                tabla.getItems().setAll(pedidoDAO.obtenerTodos());
                cargarOpcionesPedido();
            }

        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    private String obtenerColumna(Object dato, int columna) {

        if (dato instanceof Cliente cliente) {

            switch (columna) {
                case 0:
                    return cliente.getRut();
                case 1:
                    return cliente.getNombreCompleto();
                case 2:
                    return cliente.getCorreo();
                case 3:
                    return cliente.getTelefono();
                case 4:
                    return "";
            }

        } else if (dato instanceof Producto producto) {

            switch (columna) {
                case 0:
                    return String.valueOf(producto.getId());
                case 1:
                    return producto.getNombre();
                case 2:
                    return producto.getDescripcion();
                case 3:
                    return "";
                case 4:
                    return formatearPrecio(producto.getPrecio());
            }

        } else if (dato instanceof Pedido pedido) {

            switch (columna) {
                case 0:
                    return String.valueOf(pedido.getId());
                case 1:
                    return pedido.getCodigo();
                case 2:
                    return pedido.getCliente().getNombreCompleto();
                case 3:
                    return pedido instanceof PedidoRetiro ? "Retiro" : "Despacho";
                case 4:
                    if (pedido instanceof Calculable calculable) {
                        return formatearPrecio(calculable.calcularTotal());
                    }
                case 5:
                    return pedido.getEstado();
            }
        }

        return "";
    }

    private String formatearPrecio(double precio) {

        return String.format(
                Locale.forLanguageTag("es-CL"),
                "$%,.0f",
                precio
        );
    }

    private void limpiarFormulario() {

        enEdicion = null;

        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDescripcion.clear();
        txtPrecio.clear();

        cbTipoPedido.setValue(null);
        cbClientePedido.setValue(null);
        cbEstadoPedido.setValue("Recibido");
        cbProductoPedido.setValue(null);

        txtCantidad.clear();
        txtHoraRetiro.clear();
        txtNombreRetira.clear();
        txtDireccion.clear();
        txtDistancia.clear();

        productosPedido.clear();
        cantidadesPedido.clear();

        listaProductosPedido.getItems().clear();

        lblTotalPedido.setText("Total: $0");

        actualizarCampos();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
