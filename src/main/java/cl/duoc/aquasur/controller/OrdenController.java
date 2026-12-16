package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.AquaSurApplication;
import cl.duoc.aquasur.model.*;
import cl.duoc.aquasur.repository.ClienteRepository;
import cl.duoc.aquasur.repository.OrdenRepository;
import cl.duoc.aquasur.util.Interfaz;
import javafx.beans.property.SimpleLongProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdenController {
    private final OrdenRepository repository = new OrdenRepository();
    private final ClienteRepository clientes = new ClienteRepository();
    private final ObservableList<OrdenServicio> visibles = FXCollections.observableArrayList();
    private List<OrdenServicio> ordenes = new ArrayList<>();

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TableView<OrdenServicio> tblOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colCodigo, colCliente;
    @FXML private TableColumn<OrdenServicio, Long> colValor;
    @FXML private TableColumn<OrdenServicio, LocalDate> colFecha;
    @FXML private TableColumn<OrdenServicio, TipoServicio> colTipo;
    @FXML private TableColumn<OrdenServicio, Modalidad> colModalidad;
    @FXML private TableColumn<OrdenServicio, Estado> colEstado;
    @FXML private Label lblCantidad, lblSuma;
    @FXML private Button btnDetalle, btnModificar, btnEliminar, btnEntregar;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoServicio"));
        colModalidad.setCellValueFactory(new PropertyValueFactory<>("modalidad"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(fila ->
                new SimpleLongProperty(fila.getValue().getValorFinal()).asObject());
        colValor.setCellFactory(columna -> new TableCell<OrdenServicio, Long>() {
            @Override
            protected void updateItem(Long valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : Interfaz.moneda(valor));
            }
        });
        tblOrdenes.setItems(visibles);
        cmbEstado.setItems(FXCollections.observableArrayList("Todos", "Pendiente", "Entregada"));
        cmbEstado.getSelectionModel().selectFirst();
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());
        cmbEstado.valueProperty().addListener((obs, anterior, actual) -> filtrar());
        tblOrdenes.getSelectionModel().selectedItemProperty().addListener((obs, antes, actual) -> botones(actual));
        botones(null);
        actualizar();
    }

    @FXML
    public void actualizar() {
        try {
            ordenes = repository.listar();
            filtrar();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void limpiarFiltros() {
        txtBuscar.clear();
        cmbEstado.getSelectionModel().selectFirst();
    }

    private void filtrar() {
        String busqueda = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        String estado = cmbEstado.getValue();
        List<OrdenServicio> resultado = new ArrayList<>();
        BigDecimal suma = BigDecimal.ZERO;
        for (OrdenServicio o : ordenes) {
            String texto = (o.getCodigo() + " " + o.getNombreCliente()).toLowerCase(Locale.ROOT);
            boolean coincideEstado = estado == null || estado.equals("Todos") || o.getEstado().toString().equals(estado);
            if (texto.contains(busqueda) && coincideEstado) {
                resultado.add(o);
                suma = suma.add(BigDecimal.valueOf(o.calcularValorFinal()));
            }
        }
        tblOrdenes.getSelectionModel().clearSelection();
        visibles.setAll(resultado);
        lblCantidad.setText(String.valueOf(resultado.size()));
        lblSuma.setText(Interfaz.moneda(suma));
    }

    private void botones(OrdenServicio orden) {
        boolean pendiente = orden != null && orden.getEstado() == Estado.PENDIENTE;
        btnDetalle.setDisable(orden == null);
        btnModificar.setDisable(!pendiente);
        btnEliminar.setDisable(!pendiente);
        btnEntregar.setDisable(!pendiente);
    }

    @FXML
    public void nueva() { abrirFormulario(null); }

    @FXML
    public void modificar() {
        OrdenServicio o = tblOrdenes.getSelectionModel().getSelectedItem();
        if (o != null) {
            try {
                o.verificarPendiente();
                abrirFormulario(o);
            } catch (IllegalStateException e) {
                Interfaz.error(e);
            }
        }
    }

    private void abrirFormulario(OrdenServicio existente) {
        try {
            List<Cliente> lista = clientes.listar();
            if (lista.isEmpty()) {
                throw new IllegalStateException("Registre al menos un cliente antes de crear una orden.");
            }
            FXMLLoader loader = new FXMLLoader(AquaSurApplication.class.getResource("view/orden-formulario.fxml"));
            Parent raiz = loader.load();
            OrdenFormularioController controller = loader.getController();
            controller.configurar(repository, lista, existente);
            Stage ventana = new Stage();
            ventana.initOwner(tblOrdenes.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setTitle(existente == null ? "Nueva orden" : "Modificar orden");
            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(AquaSurApplication.class.getResource("view/estilos.css").toExternalForm());
            ventana.setScene(escena);
            ventana.setMinWidth(600);
            ventana.setMinHeight(570);
            ventana.showAndWait();
            if (controller.isGuardado()) actualizar();
        } catch (IOException | SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void detalle() {
        OrdenServicio o = tblOrdenes.getSelectionModel().getSelectedItem();
        if (o == null) return;
        String texto = "Código: " + o.getCodigo() + "\nCliente: " + o.getCliente() +
                "\nFecha: " + o.getFechaIngreso() + "\nTipo: " + o.getTipoServicio() +
                "\nModalidad: " + o.getModalidad() + "\nEstado: " + o.getEstado() +
                "\nServicio: " + o.getDetalleServicio() +
                "\n\nValor base: " + Interfaz.moneda(o.calcularValorBase()) +
                "\nDescuento: " + Interfaz.moneda(o.calcularDescuento()) +
                "\nSubtotal: " + Interfaz.moneda(o.calcularSubtotal()) +
                "\nRecargo: " + Interfaz.moneda(o.calcularRecargo()) +
                "\nValor final: " + Interfaz.moneda(o.calcularValorFinal());
        Interfaz.detalle("Detalle de orden", texto);
    }

    @FXML
    public void eliminar() {
        OrdenServicio o = tblOrdenes.getSelectionModel().getSelectedItem();
        if (o == null || !Interfaz.confirmar("¿Eliminar la orden " + o.getCodigo() + "?")) return;
        try {
            repository.eliminar(o);
            ordenes.remove(o);
            actualizar();
            Interfaz.info("Orden eliminada.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void entregar() {
        OrdenServicio o = tblOrdenes.getSelectionModel().getSelectedItem();
        if (o == null || !Interfaz.confirmar("¿Marcar la orden " + o.getCodigo() + " como entregada? Esta acción es irreversible.")) return;
        try {
            repository.entregar(o);
            actualizar();
            Interfaz.info("Orden entregada.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }
}
