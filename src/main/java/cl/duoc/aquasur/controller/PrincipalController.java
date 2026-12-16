package cl.duoc.aquasur.controller;

import cl.duoc.aquasur.AquaSurApplication;
import cl.duoc.aquasur.util.Interfaz;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import java.io.IOException;

public class PrincipalController {
    @FXML private StackPane contenido;
    @FXML private Button btnClientes;
    @FXML private Button btnOrdenes;

    @FXML
    public void initialize() { abrirClientes(); }

    @FXML
    public void abrirClientes() { cargar("clientes.fxml", btnClientes, btnOrdenes); }

    @FXML
    public void abrirOrdenes() { cargar("ordenes.fxml", btnOrdenes, btnClientes); }

    private void cargar(String vista, Button activo, Button inactivo) {
        try {
            FXMLLoader loader = new FXMLLoader(AquaSurApplication.class.getResource("view/" + vista));
            Parent panel = loader.load();
            contenido.getChildren().setAll(panel);
            activo.getStyleClass().remove("nav-inactivo");
            if (!activo.getStyleClass().contains("nav-activo")) activo.getStyleClass().add("nav-activo");
            inactivo.getStyleClass().remove("nav-activo");
            if (!inactivo.getStyleClass().contains("nav-inactivo")) inactivo.getStyleClass().add("nav-inactivo");
        } catch (IOException e) {
            Interfaz.error(e);
        }
    }
}
