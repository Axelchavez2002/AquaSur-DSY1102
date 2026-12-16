package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.model.*;
import cl.duoc.aquasur.repository.OrdenRepository;
import cl.duoc.aquasur.util.Interfaz;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class OrdenFormularioController {
    private OrdenRepository repository;
    private OrdenServicio existente;
    private boolean guardado;

    @FXML private TextField txtCodigo, txtPeso, txtCantidad;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<TipoServicio> cmbTipo;
    @FXML private ComboBox<Modalidad> cmbModalidad;
    @FXML private ComboBox<CategoriaPrenda> cmbCategoria;
    @FXML private VBox panelPeso, panelSeco;
    @FXML private Label lblTitulo, lblFecha, lblBase, lblDescuento, lblRecargo, lblFinal;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoServicio.values()));
        cmbCategoria.setItems(FXCollections.observableArrayList(CategoriaPrenda.values()));
        cmbModalidad.setItems(FXCollections.observableArrayList(Modalidad.values()));
        cmbTipo.valueProperty().addListener((obs, antes, actual) -> { mostrarCampos(); calcular(); });
        cmbModalidad.valueProperty().addListener((obs, antes, actual) -> calcular());
        cmbCategoria.valueProperty().addListener((obs, antes, actual) -> calcular());
        cmbCliente.valueProperty().addListener((obs, antes, actual) -> calcular());
        txtCodigo.textProperty().addListener((obs, antes, actual) -> calcular());
        txtPeso.textProperty().addListener((obs, antes, actual) -> calcular());
        txtCantidad.textProperty().addListener((obs, antes, actual) -> calcular());
        cmbTipo.setValue(TipoServicio.PESO);
        cmbModalidad.setValue(Modalidad.NORMAL);
        lblFecha.setText(LocalDate.now().toString());
        mostrarCampos();
    }

    public void configurar(OrdenRepository repository, List<Cliente> clientes, OrdenServicio existente) {
        this.repository = repository;
        this.existente = existente;
        cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        if (existente != null) {
            lblTitulo.setText("Modificar orden");
            txtCodigo.setText(existente.getCodigo());
            txtCodigo.setEditable(false);
            lblFecha.setText(existente.getFechaIngreso().toString());
            cmbTipo.setValue(existente.getTipoServicio());
            cmbTipo.setDisable(true);
            cmbModalidad.setValue(existente.getModalidad());
            for (Cliente cliente : clientes) {
                if (cliente.getRut().equals(existente.getCliente().getRut())) cmbCliente.setValue(cliente);
            }
            if (existente instanceof LavadoPorPeso peso) {
                txtPeso.setText(peso.getPesoKg().stripTrailingZeros().toPlainString());
            } else if (existente instanceof LavadoEnSeco seco) {
                cmbCategoria.setValue(seco.getCategoria());
                txtCantidad.setText(String.valueOf(seco.getCantidad()));
            }
        }
        mostrarCampos();
        calcular();
    }

    private void mostrarCampos() {
        boolean porPeso = cmbTipo.getValue() == TipoServicio.PESO;
        panelPeso.setVisible(porPeso);
        panelPeso.setManaged(porPeso);
        panelSeco.setVisible(!porPeso);
        panelSeco.setManaged(!porPeso);
    }

    private OrdenServicio capturar() {
        String codigo = txtCodigo.getText();
        Cliente cliente = cmbCliente.getValue();
        Modalidad modalidad = cmbModalidad.getValue();
        TipoServicio tipo = cmbTipo.getValue();
        if (tipo == null) throw new IllegalArgumentException("Seleccione el tipo de servicio.");
        LocalDate fecha = existente == null ? LocalDate.now() : existente.getFechaIngreso();

        if (tipo == TipoServicio.PESO) {
            String entrada = txtPeso.getText().trim().replace(',', '.');
            if (!entrada.matches("[0-9]+(\\.[0-9]+)?")) {
                throw new IllegalArgumentException("Ingrese un peso numérico, por ejemplo 4,5.");
            }
            BigDecimal peso = new BigDecimal(entrada);
            if (existente == null) return new LavadoPorPeso(codigo, cliente, modalidad, peso);
            return new LavadoPorPeso(codigo, cliente, fecha, modalidad, Estado.PENDIENTE, peso);
        }

        String entrada = txtCantidad.getText().trim();
        if (!entrada.matches("[0-9]+")) throw new IllegalArgumentException("Ingrese una cantidad entera mayor a cero.");
        int cantidad = Integer.parseInt(entrada);
        CategoriaPrenda categoria = cmbCategoria.getValue();
        if (existente == null) return new LavadoEnSeco(codigo, cliente, modalidad, categoria, cantidad);
        return new LavadoEnSeco(codigo, cliente, fecha, modalidad, Estado.PENDIENTE, categoria, cantidad);
    }

    private void mostrarCobro(OrdenServicio orden) {
        lblBase.setText(Interfaz.moneda(orden.calcularValorBase()));
        lblDescuento.setText(Interfaz.moneda(orden.calcularDescuento()));
        lblRecargo.setText(Interfaz.moneda(orden.calcularRecargo()));
        lblFinal.setText(Interfaz.moneda(orden.calcularValorFinal()));
    }

    private void calcular() {
        try {
            mostrarCobro(capturar());
        } catch (IllegalArgumentException e) {
            lblBase.setText("—");
            lblDescuento.setText("—");
            lblRecargo.setText("—");
            lblFinal.setText("—");
        }
    }

    @FXML
    public void guardar() {
        try {
            OrdenServicio orden = capturar();
            mostrarCobro(orden);
            if (!Interfaz.confirmar("Total: " + Interfaz.moneda(orden.calcularValorFinal()) + ". ¿Confirmar guardado?")) return;
            if (existente == null) repository.guardar(orden);
            else repository.modificar(orden);
            guardado = true;
            cerrar();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            Interfaz.error(e);
        }
    }

    @FXML
    public void cancelar() { cerrar(); }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    public boolean isGuardado() { return guardado; }
}
