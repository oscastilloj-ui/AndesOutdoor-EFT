package cl.duoc.andesoutdoor.controller;

import cl.duoc.andesoutdoor.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;
import java.util.Locale;

public class SeleccionarClienteController {
    @FXML private TextField txtBuscar;
    @FXML private ListView<Cliente> lista;
    @FXML private Label mensaje;
    private Cliente elegido;

    public void cargar(List<Cliente> clientes, Cliente actual) {
        var visibles = new FilteredList<>(FXCollections.observableArrayList(clientes));
        lista.setItems(visibles);
        lista.setCellFactory(vista -> new ListCell<>() {
            @Override protected void updateItem(Cliente cliente, boolean vacia) {
                super.updateItem(cliente, vacia);
                setText(vacia || cliente == null ? null : cliente.getNombreCompleto() + " — " + cliente.getRut());
            }
        });
        lista.getSelectionModel().select(actual);
        txtBuscar.textProperty().addListener((obs, antes, texto) -> {
            String criterio = texto.strip().toLowerCase(Locale.ROOT);
            visibles.setPredicate(c -> (c.getNombreCompleto() + " " + c.getRut())
                    .toLowerCase(Locale.ROOT).contains(criterio));
        });
    }

    @FXML private void aceptar() {
        elegido = lista.getSelectionModel().getSelectedItem();
        if (elegido == null) {
            mensaje.setText("Selecciona un cliente de la lista.");
            return;
        }
        cerrar();
    }

    @FXML private void cerrar() {
        lista.getScene().getWindow().hide();
    }

    public Cliente getElegido() {
        return elegido;
    }
}
