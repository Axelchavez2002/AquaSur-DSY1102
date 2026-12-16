package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.Cliente;
import cl.duoc.aquasur.repository.ClienteRepository;
import cl.duoc.aquasur.util.Interfaz;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClienteController {
    private final ClienteRepository repository = new ClienteRepository();
    private final ObservableList<Cliente> visibles = FXCollections.observableArrayList();
    private List<Cliente> clientes = new ArrayList<>();

    @FXML private TextField txtBuscar, txtRut, txtNombres, txtApellidos, txtTelefono, txtCorreo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut, colNombres, colApellidos, colTelefono, colCorreo;
    @FXML private Button btnGuardar, btnModificar, btnEliminar;
    @FXML private Label lblCantidad, lblModo;

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombres.setCellValueFactory(new PropertyValueFactory<>("nombres"));
        colApellidos.setCellValueFactory(new PropertyValueFactory<>("apellidos"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        tblClientes.setItems(visibles);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, cliente) -> {
            if (cliente != null) mostrar(cliente);
            else reiniciarFormulario();
        });
        reiniciarFormulario();
        actualizar();
    }

    @FXML
    public void actualizar() {
        try {
            clientes = repository.listar();
            filtrar();
        } catch (SQLException | IllegalArgumentException e) {
            Interfaz.error(e);
        }
    }

    private void filtrar() {
        String filtro = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        List<Cliente> resultado = new ArrayList<>();
        for (Cliente c : clientes) {
            String texto = (c.getRut() + " " + c.getNombreCompleto()).toLowerCase(Locale.ROOT);
            if (texto.contains(filtro)) resultado.add(c);
        }
        tblClientes.getSelectionModel().clearSelection();
        visibles.setAll(resultado);
        lblCantidad.setText(resultado.size() + " cliente(s)");
    }

    private void mostrar(Cliente c) {
        txtRut.setText(c.getRut());
        txtNombres.setText(c.getNombres());
        txtApellidos.setText(c.getApellidos());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtRut.setEditable(false);
        btnGuardar.setDisable(true);
        btnModificar.setDisable(false);
        btnEliminar.setDisable(false);
        lblModo.setText("Editar cliente");
    }

    private Cliente capturar() {
        return new Cliente(txtRut.getText(), txtNombres.getText(), txtApellidos.getText(),
                txtTelefono.getText(), txtCorreo.getText());
    }

    @FXML
    public void guardar() {
        try {
            repository.guardar(capturar());
            limpiar();
            actualizar();
            Interfaz.info("Cliente registrado.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void modificar() {
        if (tblClientes.getSelectionModel().getSelectedItem() == null) return;
        try {
            repository.modificar(capturar());
            limpiar();
            actualizar();
            Interfaz.info("Cliente modificado.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void eliminar() {
        Cliente cliente = tblClientes.getSelectionModel().getSelectedItem();
        if (cliente == null || !Interfaz.confirmar("¿Eliminar a " + cliente.getNombreCompleto() + "?")) return;
        try {
            repository.eliminar(cliente);
            visibles.remove(cliente);
            limpiar();
            actualizar();
            Interfaz.info("Cliente eliminado.");
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void limpiar() {
        tblClientes.getSelectionModel().clearSelection();
        reiniciarFormulario();
    }

    private void reiniciarFormulario() {
        txtRut.clear();
        txtNombres.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtRut.setEditable(true);
        btnGuardar.setDisable(false);
        btnModificar.setDisable(true);
        btnEliminar.setDisable(true);
        lblModo.setText("Nuevo cliente");
    }
}
