package com.meta1;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    // Inyección del DAO mediante la interfaz al Controlador
    private PersonaController controlador = new PersonaController(new PersonaDAOImpl());
    
    private TableView<Persona> tabla;
    private ObservableList<Persona> listaPersonas;
    
    private TextField txtNombre, txtCalle, txtCiudad, txtTelefonos;
    private Button btnAgregar, btnActualizar, btnEliminar, btnLimpiar;
    private Persona personaSeleccionada = null;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Agenda SOLID - Meta 1.3");

        txtNombre = new TextField();
        txtCalle = new TextField(); txtCalle.setPromptText("Calle y número");
        txtCiudad = new TextField(); txtCiudad.setPromptText("Ciudad");
        txtTelefonos = new TextField(); txtTelefonos.setPromptText("Separados por coma");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setVgap(10); grid.setHgap(10);
        grid.add(new Label("Nombre:"), 0, 0); grid.add(txtNombre, 1, 0);
        grid.add(new Label("Calle:"), 0, 1); grid.add(txtCalle, 1, 1);
        grid.add(new Label("Ciudad:"), 0, 2); grid.add(txtCiudad, 1, 2);
        grid.add(new Label("Teléfonos:"), 0, 3); grid.add(txtTelefonos, 1, 3);

        btnAgregar = new Button("Agregar"); btnAgregar.setOnAction(e -> agregarPersona());
        btnActualizar = new Button("Modificar"); btnActualizar.setOnAction(e -> actualizarPersona()); btnActualizar.setDisable(true);
        btnEliminar = new Button("Eliminar"); btnEliminar.setOnAction(e -> eliminarPersona()); btnEliminar.setDisable(true);
        btnLimpiar = new Button("Limpiar"); btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox panelBotones = new HBox(10, btnAgregar, btnActualizar, btnEliminar, btnLimpiar);
        panelBotones.setPadding(new Insets(10, 15, 10, 15));

        tabla = new TableView<>();
        
        TableColumn<Persona, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<Persona, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        
        TableColumn<Persona, String> colDirecciones = new TableColumn<>("Dirección");
        colDirecciones.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccionesString()));
        colDirecciones.setPrefWidth(200);
        
        TableColumn<Persona, String> colTelefonos = new TableColumn<>("Teléfonos");
        colTelefonos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefonosString()));
        colTelefonos.setPrefWidth(150);

        tabla.getColumns().addAll(colId, colNombre, colDirecciones, colTelefonos);
        cargarDatosTabla();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) seleccionarPersona(newSel);
        });

        VBox root = new VBox(10, grid, panelBotones, tabla);
        primaryStage.setScene(new Scene(root, 700, 500));
        primaryStage.show();
    }

    private void cargarDatosTabla() {
        listaPersonas = FXCollections.observableArrayList(controlador.listarPersonas());
        tabla.setItems(listaPersonas);
    }

    private void agregarPersona() {
        Persona p = new Persona(0, txtNombre.getText().trim());
        p.addDireccion(new Direccion(0, txtCalle.getText().trim(), txtCiudad.getText().trim()));
        for (String tel : txtTelefonos.getText().split(",")) p.addTelefono(tel.trim());
        
        if (controlador.registrarPersona(p)) {
            cargarDatosTabla(); limpiarCampos();
        } else {
            mostrarAlerta("Error", "Revise los campos o conexión.");
        }
    }

    private void seleccionarPersona(Persona p) {
        personaSeleccionada = p;
        txtNombre.setText(p.getNombre());
        txtTelefonos.setText(p.getTelefonosString());
        if (!p.getDirecciones().isEmpty()) {
            txtCalle.setText(p.getDirecciones().get(0).getCalle());
            txtCiudad.setText(p.getDirecciones().get(0).getCiudad());
        }
        btnAgregar.setDisable(true); btnActualizar.setDisable(false); btnEliminar.setDisable(false);
    }

    private void actualizarPersona() {
        if (personaSeleccionada != null) {
            personaSeleccionada.setNombre(txtNombre.getText().trim());
            personaSeleccionada.getTelefonos().clear();
            for (String tel : txtTelefonos.getText().split(",")) personaSeleccionada.addTelefono(tel.trim());
            
            personaSeleccionada.getDirecciones().clear();
            personaSeleccionada.addDireccion(new Direccion(0, txtCalle.getText().trim(), txtCiudad.getText().trim()));
            
            if (controlador.modificarPersona(personaSeleccionada)) {
                cargarDatosTabla(); limpiarCampos();
            }
        }
    }

    private void eliminarPersona() {
        if (personaSeleccionada != null && controlador.darDeBaja(personaSeleccionada.getId())) {
            cargarDatosTabla(); limpiarCampos();
        }
    }

    private void limpiarCampos() {
        personaSeleccionada = null;
        txtNombre.clear(); txtCalle.clear(); txtCiudad.clear(); txtTelefonos.clear();
        tabla.getSelectionModel().clearSelection();
        btnAgregar.setDisable(false); btnActualizar.setDisable(true); btnEliminar.setDisable(true);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo); a.setHeaderText(null); a.setContentText(mensaje); a.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}