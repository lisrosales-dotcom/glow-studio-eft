package cl.duoc.glowstudio.controller;

import cl.duoc.glowstudio.exception.DatosException;
import cl.duoc.glowstudio.exception.ReglaNegocioException;
import cl.duoc.glowstudio.exception.ValidacionException;
import cl.duoc.glowstudio.model.Cliente;
import cl.duoc.glowstudio.model.EstadoServicio;
import cl.duoc.glowstudio.model.ManicuraPedicura;
import cl.duoc.glowstudio.model.Peluqueria;
import cl.duoc.glowstudio.model.Servicio;
import cl.duoc.glowstudio.model.TipoServicio;
import cl.duoc.glowstudio.model.TratamientoFacial;
import cl.duoc.glowstudio.model.Validador;
import cl.duoc.glowstudio.repository.ServicioRepository;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormController {

    @FXML private Label lblTitulo;
    @FXML private Label lblError;

    @FXML private ComboBox<TipoServicio> cboTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombreServicio;
    @FXML private TextField txtProfesional;
    @FXML private TextField txtBloques;
    @FXML private ComboBox<EstadoServicio> cboEstado;

    @FXML private GridPane panelManicura;
    @FXML private ComboBox<ManicuraPedicura.Zona> cboZona;
    @FXML private CheckBox chkDiseno;

    @FXML private GridPane panelFacial;
    @FXML private ComboBox<TratamientoFacial.TipoPiel> cboTipoPiel;
    @FXML private TextField txtPasos;

    @FXML private GridPane panelPeluqueria;
    @FXML private ComboBox<Peluqueria.Tecnica> cboTecnica;
    @FXML private ComboBox<Peluqueria.LargoCabello> cboLargo;

    @FXML private ComboBox<Cliente> cboCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private GridPane panelClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    private ServicioRepository repository;
    private boolean modoEdicion;
    private boolean guardado = false;
    private String mensajeResultado;

    @FXML
    public void initialize() {
        cboTipo.getItems().addAll(TipoServicio.values());
        cboZona.getItems().addAll(ManicuraPedicura.Zona.values());
        cboTipoPiel.getItems().addAll(TratamientoFacial.TipoPiel.values());
        cboTecnica.getItems().addAll(Peluqueria.Tecnica.values());
        cboLargo.getItems().addAll(Peluqueria.LargoCabello.values());

        onTipoCambiado();          // al inicio, los 3 recuadros quedan desactivados
        onClienteNuevoCambiado();  // al inicio, se elige un cliente existente
        lblError.setText("");
    }

    public void iniciar(ServicioRepository repository, Servicio servicio) {
        this.repository = repository;
        cboCliente.getItems().addAll(repository.obtenerClientes());

        if (servicio == null) {
            modoEdicion = false;
            lblTitulo.setText("Nuevo servicio");

            cboEstado.getItems().add(EstadoServicio.inicial());
            cboEstado.setValue(EstadoServicio.inicial());
            cboEstado.setDisable(true);
        } else {
            modoEdicion = true;
            cargarDatos(servicio);
        }
    }

    private void cargarDatos(Servicio s) {
        lblTitulo.setText("Editar servicio " + s.getCodigo());

        cboTipo.setValue(s.getTipo());
        cboTipo.setDisable(true);       // el tipo no se cambia (define la letra del código)
        onTipoCambiado();
        txtCodigo.setText(s.getCodigo());
        txtCodigo.setDisable(true);     // C5 / RF4: el código no se puede editar

        txtNombreServicio.setText(s.getNombreServicio());
        txtProfesional.setText(s.getProfesional());
        txtBloques.setText(String.valueOf(s.getBloques()));

        EstadoServicio actual = s.getEstado();
        cboEstado.getItems().add(actual);
        if (actual.siguiente() != null) {
            cboEstado.getItems().add(actual.siguiente());
        }
        cboEstado.setValue(actual);

        if (s instanceof ManicuraPedicura) {
            ManicuraPedicura m = (ManicuraPedicura) s;
            cboZona.setValue(m.getZona());
            chkDiseno.setSelected(m.isDisenoArtistico());
        } else if (s instanceof TratamientoFacial) {
            TratamientoFacial f = (TratamientoFacial) s;
            cboTipoPiel.setValue(f.getTipoPiel());
            txtPasos.setText(String.valueOf(f.getPasos()));
        } else if (s instanceof Peluqueria) {
            Peluqueria p = (Peluqueria) s;
            cboTecnica.setValue(p.getTecnica());
            cboLargo.setValue(p.getLargoCabello());
        }

        cboCliente.setValue(s.getCliente());
        chkClienteNuevo.setDisable(true);
    }


    @FXML
    public void onTipoCambiado() {
        TipoServicio tipo = cboTipo.getValue();
        panelManicura.setDisable(tipo != TipoServicio.MANICURA);
        panelFacial.setDisable(tipo != TipoServicio.FACIAL);
        panelPeluqueria.setDisable(tipo != TipoServicio.PELUQUERIA);

        if (tipo == null) {
            txtCodigo.setPromptText("Primero elija el tipo");
        } else {
            txtCodigo.setPromptText("Ejemplo: " + tipo.getLetra() + "-0001");
        }
    }

    @FXML
    public void onClienteNuevoCambiado() {
        boolean esNuevo = chkClienteNuevo.isSelected();
        cboCliente.setDisable(esNuevo);
        panelClienteNuevo.setDisable(!esNuevo);
    }

    // ----- Botones -----
    @FXML
    public void onGuardar() {
        try {
            Servicio servicio = crearServicioDesdeFormulario();
            if (modoEdicion) {
                repository.actualizar(servicio);
                mensajeResultado = "Servicio " + servicio.getCodigo() + " actualizado.";
            } else {
                repository.registrar(servicio, chkClienteNuevo.isSelected());
                mensajeResultado = "Servicio " + servicio.getCodigo() + " registrado.";
            }
            guardado = true;
            cerrarVentana();

        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());     // DATO MAL ESCRITO
        } catch (ReglaNegocioException e) {
            lblError.setText(e.getMessage());     // REGLA NEG. NO SE CUMPLE
        } catch (DatosException e) {
            lblError.setText(e.getMessage());     // FALLO LA BASE DE DATOS
        }
    }

    @FXML
    public void onCancelar() {
        guardado = false;
        cerrarVentana();
    }

    private Servicio crearServicioDesdeFormulario() {
        // 1) datos comunes
        TipoServicio tipo = Validador.seleccion("Tipo", cboTipo.getValue());
        String codigo = Validador.formato("Código", txtCodigo.getText(),
                tipo.patronCodigo(), tipo.getLetra() + "-0001");
        String nombre = Validador.texto("Nombre del servicio", txtNombreServicio.getText(), 40);
        String profesional = Validador.texto("Profesional", txtProfesional.getText(), 40);
        int bloques = Validador.rango("Bloques de 30 minutos", txtBloques.getText(),
                Servicio.BLOQUES_MINIMO, Servicio.BLOQUES_MAXIMO);
        EstadoServicio estado = Validador.seleccion("Estado", cboEstado.getValue());

        switch (tipo) {
            case MANICURA: {
                ManicuraPedicura.Zona zona = Validador.seleccion("Zona", cboZona.getValue());
                boolean diseno = chkDiseno.isSelected();
                Cliente cliente = leerCliente();
                if (modoEdicion) {
                    return new ManicuraPedicura(codigo, nombre, profesional, bloques, estado, cliente, zona, diseno);
                } else {
                    return new ManicuraPedicura(codigo, nombre, profesional, bloques, cliente, zona, diseno);
                }
            }
            case FACIAL: {
                TratamientoFacial.TipoPiel piel = Validador.seleccion("Tipo de piel", cboTipoPiel.getValue());
                int pasos = Validador.rango("Pasos del protocolo", txtPasos.getText(),
                        TratamientoFacial.PASOS_MINIMO, TratamientoFacial.PASOS_MAXIMO);
                Cliente cliente = leerCliente();
                if (modoEdicion) {
                    return new TratamientoFacial(codigo, nombre, profesional, bloques, estado, cliente, piel, pasos);
                } else {
                    return new TratamientoFacial(codigo, nombre, profesional, bloques, cliente, piel, pasos);
                }
            }
            default: {
                Peluqueria.Tecnica tecnica = Validador.seleccion("Técnica", cboTecnica.getValue());
                Peluqueria.LargoCabello largo = Validador.seleccion("Largo del cabello", cboLargo.getValue());
                Cliente cliente = leerCliente();
                if (modoEdicion) {
                    return new Peluqueria(codigo, nombre, profesional, bloques, estado, cliente, tecnica, largo);
                } else {
                    return new Peluqueria(codigo, nombre, profesional, bloques, cliente, tecnica, largo);
                }
            }
        }
    }

    private Cliente leerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        } else {
            return Validador.seleccion("Cliente", cboCliente.getValue());
        }
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) lblTitulo.getScene().getWindow();
        ventana.close();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }
}