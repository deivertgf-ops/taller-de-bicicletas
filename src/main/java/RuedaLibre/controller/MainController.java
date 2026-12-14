package RuedaLibre.controller;

import RuedaLibre.dao.MySqlBicicletaDao;
import RuedaLibre.model.*;
import RuedaLibre.repository.BicicletaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtOrdenTrabajo;
    @FXML private TextField txtMarca;
    @FXML private Spinner<Integer> spnAro;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbEstado;

    // Datos Ciclista (C4)
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCiclista;
    @FXML private TextField txtTelefono;

    // Específicos Urbana (C1)
    @FXML private ComboBox<String> cmbFreno;
    @FXML private ComboBox<String> cmbAccesorios;

    // Específicos Montaña (C1)
    @FXML private ComboBox<String> cmbSuspension;
    @FXML private Spinner<Integer> spnVelocidades;

    // Tabla y columnas
    @FXML private TableView<Bicicleta> tblBicicletas;
    @FXML private TableColumn<Bicicleta, String> colOt;
    @FXML private TableColumn<Bicicleta, String> colTipo;
    @FXML private TableColumn<Bicicleta, String> colMarca;
    @FXML private TableColumn<Bicicleta, Integer> colAro;
    @FXML private TableColumn<Bicicleta, String> colMaterial;
    @FXML private TableColumn<Bicicleta, String> colDetalle;
    @FXML private TableColumn<Bicicleta, String> colCiclista;
    @FXML private TableColumn<Bicicleta, String> colEstado;
    @FXML private TableColumn<Bicicleta, String> colCosto;

    // Filtros, Regla R4 y Checklist C3
    @FXML private TextField txtBuscar;
    @FXML private Label lblResumenDescuento;
    @FXML private TextArea txtChecklist;

    private final BicicletaRepository repository = new BicicletaRepository(new MySqlBicicletaDao());
    private final ObservableList<Bicicleta> listaBicicletas = FXCollections.observableArrayList();
    private final NumberFormat formatoClp = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Bicicleta Urbana", "Bicicleta de Montaña"));
        cmbTipo.getSelectionModel().selectFirst();

        spnAro.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(16, 29, 28));
        cmbMaterial.setItems(FXCollections.observableArrayList(Bicicleta.MATERIALES_VALIDOS));
        cmbMaterial.getSelectionModel().selectFirst();

        cmbEstado.setItems(FXCollections.observableArrayList(Bicicleta.ESTADOS_VALIDOS));
        cmbEstado.getSelectionModel().selectFirst();

        cmbFreno.setItems(FXCollections.observableArrayList(BicicletaUrbana.FRENOS_VALIDOS));
        cmbFreno.getSelectionModel().selectFirst();
        cmbAccesorios.setItems(FXCollections.observableArrayList(BicicletaUrbana.ACCESORIOS_VALIDOS));
        cmbAccesorios.getSelectionModel().selectLast();

        cmbSuspension.setItems(FXCollections.observableArrayList(BicicletaMontana.SUSPENSIONES_VALIDAS));
        cmbSuspension.getSelectionModel().selectFirst();
        spnVelocidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(7, 12, 9));

        configurarTabla();
        actualizarCamposPorTipo();

        cmbTipo.setOnAction(e -> actualizarCamposPorTipo());
        tblBicicletas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cargarEnFormulario(newSel);
            }
        });

        cargarDatos();
    }

    private void configurarTabla() {
        colOt.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOrdenTrabajo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoNombre()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colAro.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getAro()).asObject());
        colMaterial.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMaterialMarco()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));
        colCiclista.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCiclista() + " (" + c.getValue().getRutCiclista() + ")"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> {
            int costo = repository.calcularCostoServicio(c.getValue());
            return new SimpleStringProperty(formatoClp.format(costo));
        });
    }

    private void actualizarCamposPorTipo() {
        boolean esUrbana = "Bicicleta Urbana".equals(cmbTipo.getValue());
        cmbFreno.setDisable(!esUrbana);
        cmbAccesorios.setDisable(!esUrbana);

        cmbSuspension.setDisable(esUrbana);
        spnVelocidades.setDisable(esUrbana);

        if (!txtOrdenTrabajo.isDisabled() && txtOrdenTrabajo.getText().isBlank()) {
            txtOrdenTrabajo.setPromptText(esUrbana ? "Ej: OT-UR0048" : "Ej: OT-MT0145");
        }
    }

    private void cargarDatos() {
        try {
            listaBicicletas.setAll(repository.obtenerTodas());
            tblBicicletas.setItems(listaBicicletas);
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    private void cargarEnFormulario(Bicicleta b) {
        txtOrdenTrabajo.setText(b.getOrdenTrabajo());
        txtOrdenTrabajo.setDisable(true); // C5: Inmutable una vez registrada
        cmbTipo.setDisable(true);

        txtMarca.setText(b.getMarca());
        spnAro.getValueFactory().setValue(b.getAro());
        cmbMaterial.setValue(b.getMaterialMarco());
        cmbEstado.setValue(b.getEstado());

        txtRut.setText(b.getCiclista().getRut());
        txtNombreCiclista.setText(b.getCiclista().getNombreCompleto());
        txtTelefono.setText(b.getCiclista().getTelefono());

        if (b instanceof BicicletaUrbana bu) {
            cmbTipo.setValue("Bicicleta Urbana");
            actualizarCamposPorTipo();
            cmbFreno.setValue(bu.getTipoFreno());
            cmbAccesorios.setValue(bu.getIncluyeAccesorios());
        } else if (b instanceof BicicletaMontana bm) {
            cmbTipo.setValue("Bicicleta de Montaña");
            actualizarCamposPorTipo();
            cmbSuspension.setValue(bm.getTipoSuspension());
            spnVelocidades.getValueFactory().setValue(bm.getCantidadVelocidades());
        }

        int cantCiclista = repository.obtenerCantidadPorCiclista(b.getRutCiclista());
        int costoFinal = b.calcularCostoFinal(cantCiclista);
        if (cantCiclista >= 3) {
            lblResumenDescuento.setText("Regla R4 activa (" + cantCiclista + " bicis): 10% DCTO aplicado -> Total: " + formatoClp.format(costoFinal));
        } else {
            lblResumenDescuento.setText("Bicicletas del cliente: " + cantCiclista + " (Sin descuento R4) -> Total: " + formatoClp.format(costoFinal));
        }
    }

    private Bicicleta construirDesdeFormulario() {
        Ciclista ciclista = new Ciclista(
                txtRut.getText(),
                txtNombreCiclista.getText(),
                txtTelefono.getText()
        );

        String ot = txtOrdenTrabajo.getText();
        String marca = txtMarca.getText();
        int aro = spnAro.getValue();
        String material = cmbMaterial.getValue();
        String estado = cmbEstado.getValue();

        if ("Bicicleta Urbana".equals(cmbTipo.getValue())) {
            return new BicicletaUrbana(ot, marca, aro, material, estado, ciclista,
                    cmbFreno.getValue(), cmbAccesorios.getValue());
        } else {
            return new BicicletaMontana(ot, marca, aro, material, estado, ciclista,
                    cmbSuspension.getValue(), spnVelocidades.getValue());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Bicicleta nueva = construirDesdeFormulario();
            repository.registrarBicicleta(nueva);
            cargarDatos();
            onLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso", "Orden " + nueva.getOrdenTrabajo() + " registrada.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione una orden de la tabla para actualizar.");
            return;
        }
        try {
            Bicicleta actualizada = construirDesdeFormulario();
            repository.actualizarBicicleta(actualizada);
            cargarDatos();
            onLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa", "Orden " + actualizada.getOrdenTrabajo() + " actualizada.");
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione una orden de la tabla para eliminar.");
            return;
        }
        repository.eliminarBicicleta(seleccionada.getOrdenTrabajo());
        cargarDatos();
        onLimpiar();
    }

    @FXML
    private void onGenerarChecklist() {
        Bicicleta seleccionada = tblBicicletas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Seleccione una bicicleta de la tabla para emitir su checklist.");
            return;
        }
        txtChecklist.setText(seleccionada.generarChecklistSeguridad());
    }

    @FXML
    private void onBuscar() {
        String filtro = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            tblBicicletas.setItems(listaBicicletas);
            return;
        }
        ObservableList<Bicicleta> filtrada = listaBicicletas.filtered(b ->
                b.getOrdenTrabajo().toLowerCase().contains(filtro) ||
                        b.getMarca().toLowerCase().contains(filtro) ||
                        b.getRutCiclista().toLowerCase().contains(filtro) ||
                        b.getNombreCiclista().toLowerCase().contains(filtro) ||
                        b.getEstado().toLowerCase().contains(filtro)
        );
        tblBicicletas.setItems(filtrada);
    }

    @FXML
    private void onLimpiar() {
        txtOrdenTrabajo.clear();
        txtOrdenTrabajo.setDisable(false);
        cmbTipo.setDisable(false);
        cmbTipo.getSelectionModel().selectFirst();
        txtMarca.clear();
        spnAro.getValueFactory().setValue(28);
        cmbMaterial.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().selectFirst();
        txtRut.clear();
        txtNombreCiclista.clear();
        txtTelefono.clear();
        cmbFreno.getSelectionModel().selectFirst();
        cmbAccesorios.getSelectionModel().selectLast();
        cmbSuspension.getSelectionModel().selectFirst();
        spnVelocidades.getValueFactory().setValue(9);
        lblResumenDescuento.setText("Regla R4: 10% descuento automático si el ciclista registra 3 o más bicicletas.");
        txtChecklist.clear();
        tblBicicletas.getSelectionModel().clearSelection();
        actualizarCamposPorTipo();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}