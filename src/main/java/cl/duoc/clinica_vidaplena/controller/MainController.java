package cl.duoc.clinica_vidaplena.controller;

import cl.duoc.clinica_vidaplena.dao.PacienteDAO;
import cl.duoc.clinica_vidaplena.dao.PacienteDAOImpl;
import cl.duoc.clinica_vidaplena.dao.PersistenciaException;
import cl.duoc.clinica_vidaplena.model.Fonasa;
import cl.duoc.clinica_vidaplena.model.Isapre;
import cl.duoc.clinica_vidaplena.model.Paciente;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Locale;

/**
 * Controlador de la ventana principal de Clínica VidaPlena: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz PacienteDAO.
 */
public class MainController {

    private final PacienteDAO dao = new PacienteDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbPrevision;
    @FXML private TextField txtCodigoFicha;
    @FXML private TextField txtNombrePaciente;
    @FXML private TextField txtApellidoPaciente;
    @FXML private TextField txtAnioNacimiento;
    @FXML private TextField txtPesoKg;
    @FXML private ComboBox<String> cbTipoAtencion;
    @FXML private ComboBox<String> cbEstadoAtencion;
    @FXML private TextField txtNomResponsable;
    @FXML private TextField txtRutResponsable;
    @FXML private TextField txtTelefonoResponsable;

    // Campos específicos de previsión y hospitalización
    @FXML private TextField txtTramoFonasa;
    @FXML private TextField txtNombreIsapre;
    @FXML private TextField txtDiasHospitalizacion;
    @FXML private ComboBox<String> cbNivelUrgencia;
    @FXML private CheckBox chkHospitalizado;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Paciente> tabla;
    @FXML private TableColumn<Paciente, String> colCodigoFicha;
    @FXML private TableColumn<Paciente, String> colPrevision;
    @FXML private TableColumn<Paciente, String> colNombreCompleto;
    @FXML private TableColumn<Paciente, Integer> colAnioNacimiento;
    @FXML private TableColumn<Paciente, Double> colPesoKg;
    @FXML private TableColumn<Paciente, String> colTipoAtencion;
    @FXML private TableColumn<Paciente, String> colEstadoAtencion;
    @FXML private TableColumn<Paciente, String> colCosto;
    @FXML private TableColumn<Paciente, String> colNomResponsable;
    @FXML private TableColumn<Paciente, String> colRutResponsable;
    @FXML private TableColumn<Paciente, String> colTelefonoResponsable;
    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Paciente enEdicion;

    @FXML
    private void initialize() {
        cbPrevision.setItems(FXCollections.observableArrayList(Fonasa.PREVISION, Isapre.PREVISION));
        cbPrevision.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorPrevision());

        cbTipoAtencion.setItems(FXCollections.observableArrayList("Consulta", "Procedimiento", "Cirugía"));
        cbNivelUrgencia.setItems(FXCollections.observableArrayList("Baja", "Media", "Alta"));
        cbEstadoAtencion.setItems(FXCollections.observableArrayList(
                "Admitido", "En consulta", "En procedimiento", "En cirugía", "Alta médica", "Egresado"
        ));

        colCodigoFicha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoFicha()));
        colPrevision.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrevision()));
        colNombreCompleto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompletoPaciente()));
        colAnioNacimiento.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioNacimiento()));
        colPesoKg.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPesoKg()));
        colTipoAtencion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAtencion()));
        colEstadoAtencion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoAtencion()));
        colNomResponsable.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomResponsable()));
        colRutResponsable.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRutResponsable()));
        colTelefonoResponsable.setCellValueFactory(c -> {
            int fono = c.getValue().getTelefonoResponsable();
            return new SimpleStringProperty(fono == 0 ? "" : String.valueOf(fono));
        });
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoEstimado())));


        tabla.setPlaceholder(new Label("No hay pacientes registrados para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Paciente paciente;
        try {
            paciente = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                validarCupoMaximoSimultaneo();
                dao.insertar(paciente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(paciente) + " registrado correctamente.");
            } else {
                paciente.setCodigoFicha(enEdicion.getCodigoFicha());
                dao.actualizar(paciente);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(paciente) + " actualizado correctamente.");
            }
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Paciente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbPrevision.setValue(seleccionado.getPrevision());
        cbPrevision.setDisable(true);
        txtCodigoFicha.setText(seleccionado.getCodigoFicha());
        txtCodigoFicha.setDisable(true);

        txtNombrePaciente.setText(seleccionado.getNombrePaciente());
        txtApellidoPaciente.setText(seleccionado.getApellidoPaciente());
        txtAnioNacimiento.setText(String.valueOf(seleccionado.getAnioNacimiento()));
        txtPesoKg.setText(String.valueOf(seleccionado.getPesoKg()));
        cbTipoAtencion.setValue(seleccionado.getTipoAtencion());
        cbEstadoAtencion.setValue(seleccionado.getEstadoAtencion());
        cbEstadoAtencion.setDisable(false);

        if (seleccionado instanceof Fonasa fonasa) {
            txtTramoFonasa.setText(fonasa.getTramoFonasa());
            txtDiasHospitalizacion.setText(String.valueOf(fonasa.getDiasHospitalizacion()));
            cbNivelUrgencia.setValue(fonasa.getNivelUrgencia());
            chkHospitalizado.setSelected(fonasa.isHospitalizado());
        } else if (seleccionado instanceof Isapre isapre) {
            txtNombreIsapre.setText(isapre.getNombreIsapre());
            txtDiasHospitalizacion.setText(String.valueOf(isapre.getDiasHospitalizacion()));
            cbNivelUrgencia.setValue(isapre.getNivelUrgencia());
            chkHospitalizado.setSelected(isapre.isHospitalizado());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombrePaciente.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Paciente seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un paciente de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getCodigoFicha());
            if (enEdicion != null && enEdicion.getCodigoFicha().equals(seleccionado.getCodigoFicha())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los registros desde el almacenamiento y los muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de PacienteDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    /** Verifica la restricción R3: máximo 10 pacientes no egresados simultáneamente. */
    private void validarCupoMaximoSimultaneo() throws PersistenciaException {
        List<Paciente> actuales = dao.obtenerTodos();
        long activos = actuales.stream()
                .filter(p -> !"Egresado".equalsIgnoreCase(p.getEstadoAtencion()))
                .count();
        if (activos >= 10) {
            throw new IllegalArgumentException("Capacidad máxima alcanzada: ya existen 10 pacientes activos (no egresados) en el sistema.");
        }
    }

    private Paciente crearDesdeFormulario() {
        String prevision = cbPrevision.getValue();
        if (prevision == null) {
            throw new IllegalArgumentException("Selecciona la previsión del paciente.");
        }

        String codigoFicha = txtCodigoFicha.getText();
        String nombre = txtNombrePaciente.getText();
        String apellido = txtApellidoPaciente.getText();
        int anioNacimiento = leerEntero(txtAnioNacimiento.getText(), "Año de nacimiento: debe ser un número entero.");
        double pesoKg = leerDecimal(txtPesoKg.getText(), "Peso (kg): debe ser un número.");
        String tipoAtencion = cbTipoAtencion.getValue();
        int diasHosp = leerEntero(txtDiasHospitalizacion.getText(), "Días de hospitalización: debe ser un número entero.");
        String nivelUrgencia = cbNivelUrgencia.getValue();
        boolean hospitalizado = chkHospitalizado.isSelected();
        String nomResponsable = txtNomResponsable.getText();
        String rutResponsable = txtRutResponsable.getText();
        int telefonoResponsable = leerEntero(txtTelefonoResponsable.getText(), "Telefono: debe ser un número entero.");

        Paciente paciente;
        if (Fonasa.PREVISION.equals(prevision)) {
            paciente = new Fonasa(
                    nombre, apellido, anioNacimiento, pesoKg, tipoAtencion,
                    txtTramoFonasa.getText(), diasHosp, nivelUrgencia, hospitalizado,
                    nomResponsable, rutResponsable, telefonoResponsable);
        } else {
            paciente = new Isapre(
                    nombre, apellido, anioNacimiento, pesoKg, tipoAtencion,
                    txtNombreIsapre.getText(), diasHosp, nivelUrgencia, hospitalizado,
                    nomResponsable, rutResponsable, telefonoResponsable);
        }

        paciente.setCodigoFicha(codigoFicha);
        if (cbEstadoAtencion.getValue() != null) {
            paciente.setEstadoAtencion(cbEstadoAtencion.getValue());
        }
        return paciente;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorPrevision() {
        boolean esFonasa = Fonasa.PREVISION.equals(cbPrevision.getValue());
        boolean esIsapre = Isapre.PREVISION.equals(cbPrevision.getValue());
        txtTramoFonasa.setDisable(!esFonasa);
        txtNombreIsapre.setDisable(!esIsapre);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbPrevision.setDisable(false);
        cbPrevision.setValue(null);
        txtCodigoFicha.setDisable(false);
        txtCodigoFicha.clear();
        txtNombrePaciente.clear();
        txtApellidoPaciente.clear();
        txtAnioNacimiento.clear();
        txtPesoKg.clear();
        cbTipoAtencion.setValue(null);
        cbEstadoAtencion.setValue("Admitido");
        cbEstadoAtencion.setDisable(true); // Al crear siempre inicia en "Admitido"

        txtTramoFonasa.clear();
        txtNombreIsapre.clear();
        txtDiasHospitalizacion.setText("0");
        cbNivelUrgencia.setValue(null);
        chkHospitalizado.setSelected(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorPrevision();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Paciente registro) {
        return registro.getNombreCompletoPaciente() + " [" + registro.getCodigoFicha() + " - " + registro.getPrevision() + "]";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}