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

    private PersonaDAO dao = new PersonaDAO();
    private TableView<Persona> tabla;
    private ObservableList<Persona> listaPersonas;
    
    private TextField txtNombre, txtDireccion, txtTelefonos;
    private Button btnAgregar, btnActualizar, btnEliminar, btnLimpiar;
    private Persona personaSeleccionada = null;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Agenda - Gestión de Personas y Direcciones");

        // 1. Configurar Campos de Texto
        txtNombre = new TextField();
        txtNombre.setPromptText("Ej. Juan Pérez");
        
        txtDireccion = new TextField();
        // Actualizamos el placeholder para mostrar cómo ingresar varias direcciones
        txtDireccion.setPromptText("Ej. Calle 1, Ciudad A ; Calle 2, Ciudad B");
        
        txtTelefonos = new TextField();
        txtTelefonos.setPromptText("Ej. 555-1234, 555-9876 (separados por coma)");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setVgap(10);
        grid.setHgap(10);
        grid.add(new Label("Nombre:"), 0, 0);
        grid.add(txtNombre, 1, 0);
        grid.add(new Label("Direcciones:"), 0, 1);
        grid.add(txtDireccion, 1, 1);
        grid.add(new Label("Teléfonos:"), 0, 2);
        grid.add(txtTelefonos, 1, 2);

        // 2. Configurar Botones
        btnAgregar = new Button("Agregar");
        btnAgregar.setOnAction(e -> agregarPersona());

        btnActualizar = new Button("Modificar");
        btnActualizar.setOnAction(e -> actualizarPersona());
        btnActualizar.setDisable(true); 

        btnEliminar = new Button("Eliminar");
        btnEliminar.setOnAction(e -> eliminarPersona());
        btnEliminar.setDisable(true); 

        btnLimpiar = new Button("Limpiar Campos");
        btnLimpiar.setOnAction(e -> limpiarCampos());

        HBox panelBotones = new HBox(10, btnAgregar, btnActualizar, btnEliminar, btnLimpiar);
        panelBotones.setPadding(new Insets(10, 15, 10, 15));

        // 3. Configurar Tabla
        tabla = new TableView<>();
        
        TableColumn<Persona, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        
        TableColumn<Persona, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colNombre.setPrefWidth(150);
        
        TableColumn<Persona, String> colDireccion = new TableColumn<>("Direcciones");
        // Extraemos las direcciones usando el nuevo método que creamos en el Modelo
        colDireccion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDireccionesString()));
        colDireccion.setPrefWidth(250);
        
        TableColumn<Persona, String> colTelefonos = new TableColumn<>("Teléfonos");
        colTelefonos.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTelefonosString()));
        colTelefonos.setPrefWidth(200);

        tabla.getColumns().addAll(colId, colNombre, colDireccion, colTelefonos);
        cargarDatosTabla();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                seleccionarPersona(newSelection);
            }
        });

        // 4. Unir todo en la ventana principal
        VBox root = new VBox(10, grid, panelBotones, tabla);
        Scene scene = new Scene(root, 750, 500);
        
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // --- MÉTODOS DE LÓGICA (CRUD) ---

    private void cargarDatosTabla() {
        listaPersonas = FXCollections.observableArrayList(dao.obtenerTodasLasPersonas());
        tabla.setItems(listaPersonas);
    }

    private void agregarPersona() {
        if (txtNombre.getText().trim().isEmpty() || txtTelefonos.getText().trim().isEmpty() || txtDireccion.getText().trim().isEmpty()) {
            mostrarAlerta("Error", "El nombre, al menos una dirección y un teléfono son obligatorios.");
            return;
        }
        
        // Usamos el nuevo constructor que solo pide ID y Nombre
        Persona p = new Persona(0, txtNombre.getText().trim());
        
        // Separar y agregar teléfonos
        String[] telefonosArray = txtTelefonos.getText().split(",");
        for (String tel : telefonosArray) {
            p.addTelefono(tel.trim());
        }
        
        // Separar y crear objetos Direccion
        String[] direccionesArray = txtDireccion.getText().split(";");
        for (String dirTexto : direccionesArray) {
            String[] partes = dirTexto.split(",");
            String calle = partes[0].trim();
            // Si el usuario olvidó poner la coma para la ciudad, asignamos una por defecto
            String ciudad = (partes.length > 1) ? partes[1].trim() : "Sin especificar"; 
            p.addDireccion(new Direccion(0, calle, ciudad));
        }
        
        if (dao.insertarPersona(p)) {
            cargarDatosTabla();
            limpiarCampos();
        } else {
            mostrarAlerta("Error", "No se pudo insertar en la base de datos.");
        }
    }

    private void seleccionarPersona(Persona p) {
        personaSeleccionada = p;
        txtNombre.setText(p.getNombre());
        txtDireccion.setText(p.getDireccionesString());
        txtTelefonos.setText(p.getTelefonosString());
        
        btnAgregar.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
    }

    private void actualizarPersona() {
        if (personaSeleccionada != null) {
            personaSeleccionada.setNombre(txtNombre.getText().trim());
            
            // Reemplazar teléfonos
            personaSeleccionada.getTelefonos().clear();
            String[] telefonosArray = txtTelefonos.getText().split(",");
            for (String tel : telefonosArray) {
                personaSeleccionada.addTelefono(tel.trim());
            }
            
            // Reemplazar direcciones
            personaSeleccionada.getDirecciones().clear();
            String[] direccionesArray = txtDireccion.getText().split(";");
            for (String dirTexto : direccionesArray) {
                String[] partes = dirTexto.split(",");
                String calle = partes[0].trim();
                String ciudad = (partes.length > 1) ? partes[1].trim() : "Sin especificar";
                personaSeleccionada.addDireccion(new Direccion(0, calle, ciudad));
            }
            
            if (dao.actualizarPersona(personaSeleccionada)) {
                cargarDatosTabla();
                limpiarCampos();
            } else {
                mostrarAlerta("Error", "No se pudo actualizar la persona.");
            }
        }
    }

    private void eliminarPersona() {
        if (personaSeleccionada != null) {
            if (dao.eliminarPersona(personaSeleccionada.getId())) {
                cargarDatosTabla();
                limpiarCampos();
            } else {
                mostrarAlerta("Error", "No se pudo eliminar de la base de datos.");
            }
        }
    }

    private void limpiarCampos() {
        personaSeleccionada = null;
        txtNombre.clear();
        txtDireccion.clear();
        txtTelefonos.clear();
        tabla.getSelectionModel().clearSelection();
        
        btnAgregar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    // Método principal que arranca la aplicación
    public static void main(String[] args) {
        launch(args);
    }
}
