package cl.duoc.glowstudio.controller;

import cl.duoc.glowstudio.exception.DatosException;
import cl.duoc.glowstudio.exception.ReglaNegocioException;
import cl.duoc.glowstudio.model.Servicio;
import cl.duoc.glowstudio.repository.ServicioRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainController {
    @FXML
    private TextField txtBuscar;
    @FXML
    private Label lblConteo;
    @FXML
    private Label lblMensaje;
    @FXML
    private TableView<Servicio> tablaServicios;
    @FXML
    private TableColumn<Servicio, String> colCodigo;
    @FXML
    private TableColumn<Servicio, String> colTipo;
    @FXML
    private TableColumn<Servicio, String> colServicio;
    @FXML
    private TableColumn<Servicio, String> colProfesional;
    @FXML
    private TableColumn<Servicio, String> colCliente;
    @FXML
    private TableColumn<Servicio, String> colEstado;
    @FXML
    private TableColumn<Servicio, Integer> colTotal;

    private ServicioRepository repository;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoTexto"));
        colServicio.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colProfesional.setCellValueFactory(new PropertyValueFactory<>("profesional"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteTexto"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoTexto"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        tablaServicios.setRowFactory(tabla -> new FilaServicio());
    }

    public void setRepository(ServicioRepository repository) {
        this.repository = repository;
        try {
            repository.cargar();
            mostrarServicios(repository.obtenerServicios());
            mostrarExito("Datos cargados desde la base de datos.");
        } catch (DatosException e) {
            mostrarError(e.getMessage() + " Revise que MySQL esté encendido en XAMPP.");
        }
    }

    @FXML
    public void onBuscar() {
        List<Servicio> encontrados = repository.buscar(txtBuscar.getText());
        mostrarServicios(encontrados);
    }

    private void mostrarServicios(List<Servicio> lista) {
        tablaServicios.setItems(FXCollections.observableArrayList(lista));
        lblConteo.setText(lista.size() + " de " + repository.obtenerServicios().size() + " servicios");
    }

    private void refrescarTabla() {
        mostrarServicios(repository.buscar(txtBuscar.getText()));
    }

    //BOTONES:
    @FXML
    public void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    public void onEditar() {
        Servicio seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un servicio de la tabla para editarlo.");
        } else if (!repository.puedeModificarse(seleccionado)) {
            mostrarError("El servicio " + seleccionado.getCodigo() + " ya está finalizado: no se puede editar.");
        } else {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    public void onEliminar() {
        Servicio seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un servicio de la tabla para eliminarlo.");
            return;
        }


        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el servicio " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText(seleccionado.getNombreServicio() + " de " + seleccionado.getCliente().getNombre());
        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);

        if (respuesta != ButtonType.OK) {
            mostrarExito("Eliminación cancelada.");
            return;
        }
        try {
            repository.eliminar(seleccionado.getCodigo());
            refrescarTabla();
            mostrarExito("Servicio " + seleccionado.getCodigo() + " eliminado.");
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (DatosException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Servicio servicio) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/glowstudio/views/form_view.fxml"));
            Parent raiz = loader.load();

            FormController formulario = loader.getController();
            formulario.iniciar(repository, servicio);

            Stage ventana = new Stage();
            if (servicio == null) {
                ventana.setTitle("Nuevo servicio");
            } else {
                ventana.setTitle("Editar servicio");
            }
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz, 560, 660));
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarExito(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    // MENSAJES
    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().remove("mensaje-error");
        lblMensaje.getStyleClass().add("mensaje-ok");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().remove("mensaje-ok");
        lblMensaje.getStyleClass().add("mensaje-error");
        lblMensaje.setText(mensaje);
    }


    private static class FilaServicio extends TableRow<Servicio> {

        @Override
        protected void updateItem(Servicio servicio, boolean vacia) {
            super.updateItem(servicio, vacia);
            getStyleClass().removeAll("fila-agendado", "fila-en-atencion", "fila-finalizado");

            if (vacia || servicio == null) {
                return;
            }
            switch (servicio.getEstado()) {
                case AGENDADO:
                    getStyleClass().add("fila-agendado");
                    break;
                case EN_ATENCION:
                    getStyleClass().add("fila-en-atencion");
                    break;
                default:
                    getStyleClass().add("fila-finalizado");
            }
        }
    }
}
