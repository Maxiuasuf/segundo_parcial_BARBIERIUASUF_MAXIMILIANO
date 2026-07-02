package controlador;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import modelo.Producto;
import modelo.ItemCarrito;

import java.io.*;
import java.net.URL;
import java.util.*;

public class Controlador implements Initializable {

    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;
    @FXML private TableColumn<Producto, Integer> colStock;

    @FXML private ListView<ItemCarrito> listaCarrito;
    @FXML private TextField txtCantidad;
    @FXML private Label lblMensaje;

    private List<Producto> productos;
    private List<ItemCarrito> carrito;
    private static final String ARCHIVO = "productos.dat";

    private ObservableList<Producto> productosObservable;
    private ObservableList<ItemCarrito> carritoObservable;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        productos = new ArrayList<>();
        carrito = new ArrayList<>();
        productosObservable = FXCollections.observableArrayList();
        carritoObservable = FXCollections.observableArrayList();

        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tablaProductos.setItems(productosObservable);
        listaCarrito.setItems(carritoObservable);

        cargarProductos();
    }

    @SuppressWarnings("unchecked")
    private void cargarProductos() {
        System.out.println("Directorio actual: " + System.getProperty("user.dir"));
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVO))) {
            productos = (List<Producto>) ois.readObject();
            productosObservable.setAll(productos);
        } catch (Exception e) {
            mostrarMensaje("Error al leer el archivo de productos: " + e.getMessage());
        }
    }

    @FXML
    private void agregarAlCarrito() {
        Producto seleccionado = tablaProductos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarMensaje("Debe seleccionar un producto");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText());
        } catch (NumberFormatException e) {
            mostrarMensaje("Ingrese una cantidad numerica valida.");
            return;
        }

        if (cantidad <= 0) {
            mostrarMensaje("La cantidad debe ser mayor a 0.");
            return;
        }

        if (cantidad > seleccionado.getStock()) {
            mostrarMensaje("No hay stock suficiente.");
            return;
        }

        carrito.add(new ItemCarrito(seleccionado, cantidad));
        carritoObservable.setAll(carrito);
        txtCantidad.clear();
        mostrarMensaje("Producto agregado al carrito.");
    }

    @FXML
    private void confirmarCompra() {
        if (carrito.isEmpty()) {
            mostrarMensaje("El carrito está vaciio.");
            return;
        }

        try {
            for (ItemCarrito item : carrito) {
                Producto p = item.getProducto();
                p.setStock(p.getStock() - item.getCantidad());
            }

            generarTicket();
            guardarProductos();

            carrito.clear();
            carritoObservable.clear();
            tablaProductos.refresh();
            mostrarMensaje("Compra confirmada. Ticket generado correctamente");

        } catch (IOException e) {
            mostrarMensaje("Error al confirmar la compra: " + e.getMessage());
        }
    }

    private double calcularTotal() {
        double total = 0;
        for (ItemCarrito item : carrito) total += item.getSubtotal();
        return total;
    }

    private void generarTicket() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("ticket.txt"))) {
            for (ItemCarrito item : carrito) {
                pw.println(item.getProducto().getNombre() + " - " + item.getCantidad()
                        + " - " + item.getSubtotal());
            }
            pw.println("TOTAL A PAGAR: $" + calcularTotal());
        }
    }

    private void guardarProductos() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO))) {
            oos.writeObject(productos);
        }
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }
}
