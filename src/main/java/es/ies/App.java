package es.ies;

import java.time.LocalDate;
import java.util.Optional;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    // Controles de la cabecera y de los formularios
    private ComboBox<String> comboOrdenarFecha;
    private ComboBox<String> comboFiltrar;
    private TextField campoTexto;
    private TextField cuadroBusqueda;
    private TextField ponerNombre;
    private ComboBox<String> comboEstado;
    private ComboBox<String> comboPrioridad;
    private TextArea ponerDescripcion;
    private Button botonAñadir;

    // Lista de incidencias y botones de acción
    private TableView<Incidencia> listaIncidencias;
    private ObservableList<Incidencia> incidencias;
    private TableView<Incidencia> listaBorrados;
    private ObservableList<Incidencia> borrados;
    private Button consultarDatos;
    private Button editarIncidencia;
    private Button limpiarResueltas;
    private Button eliminarIncidencia;
    private Button marcarResueltas;
    private Button papelera;

    // Contadores y notificaciones
    private Label contIncidencias;
    private Label contResueltas;
    private Label contEnProceso;
    private Label contadorAbiertos;
    private Label notificaciones;
    private int resueltas = 1;
    private int enProceso = 1;
    private int abiertas = 1;

    // ======================= VENTANA PRINCIPAL =======================
    public void start(Stage stage) throws Exception {

        // ---------- Cabecera: título, filtro por estado y buscador ----------
        Label titulo = new Label("Gestión de Incidencias");
        titulo.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");

        Region regionHeader = new Region();
        HBox.setHgrow(regionHeader, Priority.ALWAYS);

        comboOrdenarFecha = new ComboBox<>();
        comboOrdenarFecha.getItems().addAll("Más recientes primero", "Más antiguas primero");
        comboOrdenarFecha.setPromptText("Ordenar por fecha");
        comboOrdenarFecha.setOnAction(e -> ordenarPorFecha());

        comboFiltrar = new ComboBox<>();
        comboFiltrar.getItems().addAll("Abierta", "En proceso", "Resuelta", "Todas");
        comboFiltrar.setPromptText("Filtrar por estado");
        comboFiltrar.setOnAction(e -> filtrar());

        cuadroBusqueda = new TextField();
        cuadroBusqueda.setPromptText("Buscar incidencia");
        cuadroBusqueda.setPrefWidth(300);
        cuadroBusqueda.setOnKeyPressed(e -> buscarPorTexto());

        HBox header = new HBox(30, titulo, regionHeader, comboOrdenarFecha, comboFiltrar, cuadroBusqueda);
        header.setAlignment(Pos.CENTER);

        // ---------- Formulario rápido para añadir incidencias ----------
        campoTexto = new TextField();
        campoTexto.setPromptText("Ingrese el nombre de la incidencia");
        campoTexto.setPrefHeight(30);

        HBox.setHgrow(campoTexto, Priority.ALWAYS);

        botonAñadir = new Button("Añadir incidencia");
        botonAñadir.setDefaultButton(true);
        botonAñadir.setPrefHeight(40);
        botonAñadir.setPrefWidth(130);
        botonAñadir.setOnAction(e -> aniadirIncidencia(new Stage()));
        botonAñadir.setStyle("-fx-font-weight: bold;");

        Label nuevaIncidencia = new Label("Nueva incidencia:");
        nuevaIncidencia.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox formulario = new HBox(10,
                nuevaIncidencia,
                campoTexto,
                botonAñadir);

        formulario.setAlignment(Pos.CENTER_LEFT);

        // ---------- Lista de incidencias ----------

        // He usado IA para añadir las incidencias, pero vamos, que es lo mismo que en
        // un ComboBox

        incidencias = FXCollections.observableArrayList();

        incidencias.add(new Incidencia("Error al iniciar sesión", "No se puede inicar seisón por motivos deconocidos",
                "Abierta", "Alta", LocalDate.of(2024, 6, 1)));
        incidencias.add(new Incidencia("No carga la página principal",
                "La página principal del programa no carga y no sabemos por qué", "En proceso", "Media",
                LocalDate.of(2025, 11, 1)));
        incidencias.add(
                new Incidencia("Error al guardar", "Al guardar aparecía una ventana de error", "Resuelta", "Baja",
                        LocalDate.of(2023, 11, 30)));

        borrados = FXCollections.observableArrayList();

        borrados.add(new Incidencia("Prueba de la papelera", "Esta incidencia sirve para probar la papelera",
                "Resuelta", "Baja", LocalDate.now()));

        listaIncidencias = new TableView<>(incidencias);
        listaIncidencias.setStyle("-fx-font-size: 18px;");
        listaIncidencias.setPrefHeight(350);

        listaBorrados = new TableView<>(incidencias);
        listaBorrados.setStyle("-fx-font-size: 14px;");
        listaBorrados.setPrefHeight(250);

        // Ajusta automáticamente el ancho de las columnas para ocupar todo el ancho de
        // la tabla
        listaIncidencias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Columna "Nombre": lee getNombre() de cada Incidencia
        TableColumn<Incidencia, String> columnaNombre = new TableColumn<>("Nombre");
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaNombre.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaIncidencias.getColumns().add(columnaNombre);

        // Columna "Estado": lee getEstado() de cada Incidencia
        TableColumn<Incidencia, String> columnaEstado = new TableColumn<>("Estado");
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaEstado.setPrefWidth(40);
        columnaEstado.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaIncidencias.getColumns().add(columnaEstado);

        // Columna "Prioridad": lee getPrioridad() de cada Incidencia
        TableColumn<Incidencia, String> columnaPrioridad = new TableColumn<>("Prioridad");
        columnaPrioridad.setCellValueFactory(new PropertyValueFactory<>("prioridad"));
        columnaPrioridad.setPrefWidth(40);
        columnaPrioridad.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaIncidencias.getColumns().add(columnaPrioridad);

        // Columna "Fecha": lee getFecha() de cada Incidencia
        TableColumn<Incidencia, LocalDate> columnaFecha = new TableColumn<>("Fecha");
        columnaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        columnaFecha.setPrefWidth(40);
        columnaFecha.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaIncidencias.getColumns().add(columnaFecha);

        // ---------- Botones de acción (a la derecha de la lista) ----------

        Label icono = new Label("\uD83D\uDDD1");
        icono.setStyle("-fx-font-size: 18px;");

        VBox botonesAccion = new VBox(30,
                consultarDatos = new Button("Consultar datos"),
                editarIncidencia = new Button("Editar incidencia"),
                limpiarResueltas = new Button("Limpiar resueltas"),
                eliminarIncidencia = new Button("Eliminar incidencia"),
                marcarResueltas = new Button("Marcar resuelta ✔"),
                papelera = new Button("Papelera", icono));

        consultarDatos.setOnAction(
                e -> consultarInformacion(new Stage(), listaIncidencias.getSelectionModel().getSelectedIndex()));

        editarIncidencia.setOnAction(
                e -> editarIncidencia(new Stage(), listaIncidencias.getSelectionModel().getSelectedIndex()));

        limpiarResueltas.setOnAction(e -> limpiarRes());

        eliminarIncidencia.setOnAction(e -> borrar(listaIncidencias.getSelectionModel().getSelectedIndex(), 1));

        marcarResueltas.setOnAction(
                e -> marcarResuelta(listaIncidencias.getSelectionModel().getSelectedIndex()));

        papelera.setOnAction(e -> papelera(new Stage()));

        for (Button b : new Button[] { consultarDatos, editarIncidencia, limpiarResueltas, eliminarIncidencia,
                marcarResueltas, papelera }) {
            b.setPrefSize(130, 30);
        }

        botonesAccion.setAlignment(Pos.CENTER);
        HBox.setHgrow(listaIncidencias, Priority.ALWAYS);

        HBox ListaYBotones = new HBox(20, listaIncidencias, botonesAccion);
        ListaYBotones.setAlignment(Pos.CENTER);

        // ---------- Contadores y notificaciones (parte inferior) ----------

        // Creamos labels independientes para el título y el valor numérico
        Label lblIncidencias = new Label("Incidencias:");
        contIncidencias = new Label(String.valueOf(3));

        Label lblResueltas = new Label("Resueltas:");
        contResueltas = new Label(String.valueOf(resueltas));

        Label lblEnProceso = new Label("En proceso:");
        contEnProceso = new Label(String.valueOf(enProceso));

        Label lblAbiertas = new Label("Abiertas:");
        contadorAbiertos = new Label(String.valueOf(abiertas));

        notificaciones = new Label();
        notificaciones.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        notificaciones.setMinWidth(Region.USE_PREF_SIZE); // Evita que se recorte el texto de la derecha

        String estiloTarjeta = "-fx-border-color: black;" +
                "-fx-border-width: 1px;" +
                "-fx-border-radius: 10px;" +
                "-fx-background-radius: 10px;" +
                "-fx-background-color: white;" +
                "-fx-padding: 8px 12px;";

        // Llamamos al método para empaquetar cada título y su valor con el estilo de
        // tarjeta
        HBox caja1 = crearCajaContador(lblIncidencias, contIncidencias, estiloTarjeta);
        HBox caja2 = crearCajaContador(lblResueltas, contResueltas, estiloTarjeta);
        HBox caja3 = crearCajaContador(lblEnProceso, contEnProceso, estiloTarjeta);
        HBox caja4 = crearCajaContador(lblAbiertas, contadorAbiertos, estiloTarjeta);

        // Las cuatro cajas en cuadrícula de 2x2
        GridPane contadores = new GridPane();
        contadores.setHgap(20);
        contadores.setVgap(5);
        contadores.add(caja1, 0, 0);
        contadores.add(caja2, 0, 1);
        contadores.add(caja3, 1, 0);
        contadores.add(caja4, 1, 1);

        // El Region empuja las notificaciones hacia la derecha
        Region separadorInfo = new Region();
        HBox.setHgrow(separadorInfo, Priority.ALWAYS);

        HBox informacion = new HBox(20, contadores, separadorInfo, notificaciones);
        informacion.setAlignment(Pos.CENTER_LEFT);
        HBox.setMargin(notificaciones, new Insets(0, 20, 0, 0));

        // ---------- Montaje final de la ventana ----------
        VBox raiz = new VBox(14,
                header,
                formulario,
                ListaYBotones,
                informacion);

        raiz.setPadding(new Insets(20));
        raiz.setStyle("-fx-background-color: #DCE6F1");

        // 16. Permitimos que la lista crezca verticalmente si crece la ventana
        VBox.setVgrow(listaIncidencias, Priority.ALWAYS);

        Scene scene = new Scene(raiz, 1100, 600);
        stage.setTitle("Gestor de incidencias"); // Le pongo título a la ventana
        stage.setResizable(false);
        stage.setScene(scene); // Asigno el contenido (scene) a la ventana (stage)
        stage.show();

    }

    // ======================= AÑADIR INCIDENCIAS =======================

    // Funciones para añadir incidencias.
    private void aniadirIncidencia(Stage stage) {

        // --- Fila superior: nombre y estado ---
        ponerNombre = new TextField();
        ponerNombre.setPromptText("¿Cuál es la nueva incidencia?");
        ponerNombre.setText(campoTexto.getText());
        ponerNombre.setPrefWidth(500);
        // El TextField ponerNombre esta si el usuario no pone nombre o quiere poner un
        // nombre distinto
        // a la incidencia despues de poner el nombre en el TextField campotexto

        comboEstado = new ComboBox<>();
        comboEstado.getItems().addAll("Abierta", "En proceso", "Resuelta");
        comboEstado.setPromptText("Estado");

        comboPrioridad = new ComboBox<>();
        comboPrioridad.getItems().addAll("Alta", "Media", "Baja");
        comboPrioridad.setPromptText("Prioridad");

        HBox nombreYestado = new HBox(30,
                new Label("Nombre de la incidencia:"),
                ponerNombre,
                comboEstado,
                comboPrioridad);

        nombreYestado.setAlignment(Pos.CENTER);

        // --- Descripción (el GridPane deja que el TextArea ocupe el espacio sobrante)
        ponerDescripcion = new TextArea();
        ponerDescripcion.setPrefRowCount(10);
        ponerDescripcion.setWrapText(true);

        GridPane descripcion = new GridPane();
        descripcion.setVgap(6);
        descripcion.add(new Label("Descripción de la incidencia:"), 0, 0);
        descripcion.add(ponerDescripcion, 0, 1);
        GridPane.setHgrow(ponerDescripcion, Priority.ALWAYS);
        GridPane.setVgrow(ponerDescripcion, Priority.ALWAYS);
        VBox.setVgrow(descripcion, Priority.ALWAYS);

        // --- Botones ---
        Button aniadir = new Button("Añadir");
        aniadir.setOnAction(e -> confirmarAniadir(
                ponerNombre.getText(),
                ponerDescripcion.getText(),
                comboEstado.getValue(),
                comboPrioridad.getValue(),
                stage));
        aniadir.setDefaultButton(true);
        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e -> cancelar(stage));

        HBox aniadirYcancelar = new HBox(10,
                aniadir,
                cancelar);
        aniadirYcancelar.setAlignment(Pos.CENTER);

        // --- Montaje de la ventana ---
        VBox formIncidencia = new VBox(14,
                nombreYestado,
                descripcion,
                aniadirYcancelar);
        formIncidencia.setPadding(new Insets(20));
        formIncidencia.setStyle("-fx-background-color: #E8EDF5;");

        Scene scene = new Scene(formIncidencia, 1000, 400);
        stage.setTitle("Nueva incidencia");
        stage.setScene(scene);
        stage.setResizable(false); // Esto lo he buscado en intrnet que no estaba seguro de cómo se hacía
        stage.show();
    }

    // Comprueba que hay nombre; si lo hay, crea la incidencia y la añade a la lista
    private void confirmarAniadir(String nom, String desc, String estado, String prioridad, Stage stage) {

        if (nom != null && estado != null && prioridad != null) {

            incidencias.add(new Incidencia(nom, desc, estado, prioridad));
            listaIncidencias.setItems(incidencias);
            mostrarMensaje("Se ha añadido la incidencia.");
            actualizarContadores();
            stage.close();

        } else {
            if (nom == null || nom.trim().equals("")) {
                ponerNombre.setStyle("-fx-border-color:red;" + "-fx-background-color:#ffb8c9;" + "-fx-text-fill: red;");
            }
            if (estado == null) {
                comboEstado.setStyle("-fx-border-color:red;" + "-fx-background-color:#ffb8c9;" + "-fx-text-fill: red;");
            }
            if (prioridad == null) {
                comboPrioridad
                        .setStyle("-fx-border-color:red;" + "-fx-background-color:#ffb8c9;" + "-fx-text-fill: red;");
            }
        }

    }

    // ======================= BORRAR INCIDENCIAS =======================

    // Funciones para borrar incidencias
    // llegada == 1: viene del botón (pide confirmación); llegada == 2: viene de
    // "Limpiar resueltas"
    public void borrar(int ind, int llegada) {
        boolean confirmar = false;
        if (llegada == 1) {
            if (ind < 0) {
                mostrarError("Selecciona una incidencia\n para poder borrarla.");
            } else {
                Alert confirmacion = new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "¿Estás seguro de que quieres borrar esta incidencia?",
                        ButtonType.YES,
                        ButtonType.NO);
                Optional respuesta = confirmacion.showAndWait();
                if (respuesta.isPresent() && respuesta.get() == ButtonType.YES)
                    confirmar = true;
            }

        }
        if (llegada == 2 || confirmar) {
            borrados.add(incidencias.get(ind));
            incidencias.remove(ind);
            listaIncidencias.setItems(incidencias);
            mostrarMensaje("Se ha borrado la incidencia");
        }
        actualizarContadores();
    }

    private void limpiarRes() {
        // En este método me compliqué la vida yo solo intentando usar Iterator, y al
        // final
        // la IA me dijo que usase un for y lo resolví inmediatamente.

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Estás seguro de que quieres borrar esta incidencia?",
                ButtonType.YES,
                ButtonType.NO);
        Optional respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {

            // Se recorre la lista y se borran las resueltas (ind-- porque al borrar se
            // desplazan los índices)
            for (int ind = 0; ind < incidencias.size(); ind++) {
                Incidencia inc = incidencias.get(ind);
                if (inc.getEstado().equals("Resuelta")) {
                    borrar(ind, 2);
                    ind--;
                }
                mostrarMensaje("Se han limpiado las\n" + "incidencias resueltas");
            }
        }
    }

    // ======================= EDITAR INCIDENCIAS =======================

    public void editarIncidencia(Stage stage, int i) {
        if (i < 0 || i >= incidencias.size()) {
            mostrarError("Selecciona una incidencia\n para poder editarla.");
            return;
        }

        Incidencia inc = incidencias.get(i);

        TextField txtNombre = new TextField(inc.getNombre());
        txtNombre.setPrefWidth(350);

        ComboBox<String> comboEstado = new ComboBox<>();
        comboEstado.getItems().addAll("Abierta", "En proceso", "Resuelta");
        comboEstado.setValue(inc.getEstado());

        ComboBox<String> comboPrioridad = new ComboBox<>();
        comboPrioridad.getItems().addAll("Alta", "Media", "Baja");
        comboPrioridad.setValue(inc.getPrioridad());

        TextArea txtDescripcion = new TextArea(inc.getDescripcion());
        txtDescripcion.setPrefRowCount(6);
        txtDescripcion.setWrapText(true);

        Button guardar = new Button("Guardar");
        guardar.setDefaultButton(true);
        guardar.setOnAction(e -> confirmarEditar(
                inc,
                txtNombre.getText(),
                txtDescripcion.getText(),
                comboEstado.getValue(),
                comboPrioridad.getValue(),
                stage));

        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(e -> stage.close());

        HBox filaCampos = new HBox(10, new Label("Nombre:"), txtNombre, new Label("Estado:"), comboEstado,
                new Label("Prioridad:"), comboPrioridad);
        filaCampos.setAlignment(Pos.CENTER_LEFT);

        HBox botones = new HBox(10, guardar, cancelar);
        botones.setAlignment(Pos.CENTER);

        VBox formEditar = new VBox(12,
                filaCampos,
                new Label("Descripción:"),
                txtDescripcion,
                botones);
        formEditar.setPadding(new Insets(20));
        formEditar.setStyle("-fx-background-color: #E8EDF5;");

        stage.setTitle("Editar incidencia");
        stage.setScene(new Scene(formEditar, 850, 350));
        stage.setResizable(false);
        stage.show();
    }

    private void confirmarEditar(Incidencia inc, String nom, String desc, String estado, String prioridad,
            Stage stage) {
        String nombreLimpio = (nom == null) ? "" : nom.trim();

        if (nombreLimpio.isEmpty()) {
            mostrarError("Pon un nombre a la incidencia.");
            return;
        }
        if (estado == null) {
            mostrarError("Selecciona un estado para la incidencia.");
            return;
        }
        if (prioridad == null) {
            mostrarError("Selecciona una prioridad para la incidencia.");
            return;
        }

        inc.setNombre(nombreLimpio);
        inc.setDescripcion(desc);
        inc.setEstado(estado);
        inc.setPrioridad(prioridad);

        listaIncidencias.refresh();
        actualizarContadores();
        mostrarMensaje("Se ha editado la incidencia.");
        stage.close();
    }

    // ======================= CONSULTAR, BUSCAR Y FILTRAR =======================

    // Funciones informativas, busqueda y filtrado
    private void consultarInformacion(Stage stage, int i) {

        // --- Cada dato: etiqueta en negrita + texto de la incidencia ---
        Label nombreIncidencia = new Label("Nombre: ");
        Label textoNombre = new Label(incidencias.get(i).getNombre());
        textoNombre.setWrapText(true);
        textoNombre.setMaxWidth(750);
        HBox nombreYtexto = new HBox(10, nombreIncidencia, textoNombre);

        Label descripcionIncidencia = new Label("Descripción: ");
        Label textoDescripcion = new Label(incidencias.get(i).getDescripcion());
        textoDescripcion.setWrapText(true);
        textoDescripcion.setMaxWidth(720);
        HBox descripcionYtexto = new HBox(10, descripcionIncidencia, textoDescripcion);

        Label estadoIncidencia = new Label("Estado: ");
        Label textoEstado = new Label(incidencias.get(i).getEstado());
        textoEstado.setWrapText(true);
        HBox estadoYtexto = new HBox(10, estadoIncidencia, textoEstado);

        Label prioridadIncidencia = new Label("Prioridad: ");
        Label textoPrioridad = new Label(incidencias.get(i).getPrioridad());
        textoPrioridad.setWrapText(true);
        HBox prioridadYtexto = new HBox(10, prioridadIncidencia, textoPrioridad);

        Label fechaIncidencia = new Label("Fecha: ");
        Label textoFecha = new Label(incidencias.get(i).getFecha().toString());
        textoFecha.setWrapText(true);
        HBox fechaYtexto = new HBox(10, fechaIncidencia, textoFecha);

        // --- Estilos ---
        nombreIncidencia.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        textoNombre.setStyle("-fx-font-size: 16px;");

        descripcionIncidencia.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        textoDescripcion.setStyle("-fx-font-size: 16px;");

        estadoIncidencia.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        textoEstado.setStyle("-fx-font-size: 16px;");

        prioridadIncidencia.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        textoPrioridad.setStyle("-fx-font-size: 16px;");

        fechaIncidencia.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        textoFecha.setStyle("-fx-font-size: 16px;");

        // --- Montaje de la ventana ---
        VBox informacion = new VBox(20,
                nombreYtexto,
                descripcionYtexto,
                estadoYtexto,
                prioridadYtexto,
                fechaYtexto);

        informacion.setPadding(new Insets(60));
        informacion.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(informacion, Priority.ALWAYS);
        informacion.setStyle("-fx-background-color: #E8EDF5;");

        Scene scene = new Scene(informacion, 900, 250);
        stage.setTitle("Informacion de la incidencia");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.setResizable(false);
        stage.show();

    }

    // Muestra solo las incidencias cuyo nombre contiene el texto escrito
    private void buscarPorTexto() {

        String textoBusqueda = cuadroBusqueda.getText().toLowerCase();

        ObservableList<Incidencia> resultados = FXCollections.observableArrayList();

        for (Incidencia inc : incidencias) {

            if (inc.getNombre().toLowerCase().contains(textoBusqueda)) {
                resultados.add(inc);
            }
        }

        listaIncidencias.setItems(resultados);
    }

    private void ordenarPorFecha() {
        String ordenSeleccionado = comboOrdenarFecha.getValue();
        if (ordenSeleccionado == null)
            return;

        if (ordenSeleccionado.equals("Más recientes primero")) {
            incidencias.sort((a, b) -> b.getFecha().compareTo(a.getFecha()));
        } else {
            incidencias.sort((a, b) -> a.getFecha().compareTo(b.getFecha()));
        }

        listaIncidencias.refresh();
    }

    // Muestra solo las incidencias del estado elegido en el ComboBox ("Todas" las
    // muestra todas)
    private void filtrar() {

        String estadoFiltrar = comboFiltrar.getValue();

        ObservableList<Incidencia> resultados = FXCollections.observableArrayList();

        for (Incidencia inc : incidencias) {

            if (estadoFiltrar.equals("Todas") ||
                    inc.getEstado().equals(estadoFiltrar)) {

                resultados.add(inc);
            }
        }

        listaIncidencias.setItems(resultados);
    }

    // ======================= MARCAR RESUELTA =======================

    private void marcarResuelta(int i) {
        if (i < 0) {
            mostrarError("Selecciona una incidencia para poder marcarla como resuelta.");
        } else {
            incidencias.get(i).setEstado("Resuelta");
            listaIncidencias.setItems(incidencias);
            mostrarMensaje("Se ha marcado la incidencia como resuelta.");
        }
        actualizarContadores();
        listaIncidencias.refresh();
    }

    // ==================================PAPELERA================================

    private void papelera(Stage stage) {

        listaBorrados.setItems(borrados);

        // Columna "Nombre": lee getNombre() de cada Incidencia
        TableColumn<Incidencia, String> columnaNombre = new TableColumn<>("Nombre");
        columnaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        columnaNombre.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaBorrados.getColumns().add(columnaNombre);

        // Columna "Estado": lee getEstado() de cada Incidencia
        TableColumn<Incidencia, String> columnaEstado = new TableColumn<>("Estado");
        columnaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        columnaEstado.setPrefWidth(40);
        columnaEstado.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaBorrados.getColumns().add(columnaEstado);

        // Columna "Prioridad": lee getPrioridad() de cada Incidencia
        TableColumn<Incidencia, String> columnaPrioridad = new TableColumn<>("Prioridad");
        columnaPrioridad.setCellValueFactory(new PropertyValueFactory<>("prioridad"));
        columnaPrioridad.setPrefWidth(40);
        columnaPrioridad.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaBorrados.getColumns().add(columnaPrioridad);

        // Columna "Fecha": lee getFecha() de cada Incidencia
        TableColumn<Incidencia, LocalDate> columnaFecha = new TableColumn<>("Fecha");
        columnaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        columnaFecha.setPrefWidth(40);
        columnaFecha.setStyle("-fx-alignment: CENTER;"); // Centra el texto en la columna
        listaBorrados.getColumns().add(columnaFecha);

        Button vaciarPapelera = new Button("Vaciar");
        Button eliminar1 = new Button("Eliminar incidencia");
        Button restaurarTodo = new Button("Restaurar todas");
        Button restaurar1 = new Button("Restaurar incidencia");
        Button salir = new Button("Salir");

        for (Button b : new Button[] { vaciarPapelera, eliminar1, restaurarTodo, restaurar1, salir }) {
            b.setPrefSize(130, 30);
        }

        VBox botonesPapelera = new VBox(20,
                vaciarPapelera, eliminar1, restaurarTodo, restaurar1, salir);
        HBox papelera = new HBox(5, listaBorrados,
                botonesPapelera);
        papelera.setPadding(new Insets(20));
        papelera.setStyle("-fx-background-color: #DCE6F1");

        Scene scene = new Scene(papelera, 800,
                600);
        stage.setTitle("Papelera de incidencias.");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

    }

    // ======================= MENSAJES Y CONTADORES =======================

    // Mensaje normal en la zona de notificaciones
    private void mostrarMensaje(String text) {
        notificaciones.setText(text);
        notificaciones.setStyle("-fx-background-color:transparent;" + "-fx-text-fill:black;-fx-font-size: 16px;"
                + "-fx-font-weight: bold;");
    }

    // Mensaje de error (con borde y fondo rojo)
    private void mostrarError(String text) {
        notificaciones.setText(text);
        notificaciones.setStyle("-fx-border-color: red; -fx-border-style: solid; -fx-border-width: 2px;" +
                "-fx-background-color:#FF746D;" + "-fx-text-fill: red;" + "-fx-font-size: 16px;-fx-font-weight: bold;");
    }

    // Recuenta las incidencias por estado desde cero y actualiza los contadores
    private void actualizarContadores() {
        abiertas = 0;
        resueltas = 0;
        enProceso = 0;
        for (Incidencia i : incidencias) {
            switch (i.getEstado()) {
                case "Abierta":
                    abiertas++;
                    break;

                case "En proceso":
                    enProceso++;
                    break;

                case "Resuelta":
                    resueltas++;
                    break;
            }
        }

        contIncidencias.setText(String.valueOf(incidencias.size()));
        contResueltas.setText(String.valueOf(resueltas));
        contEnProceso.setText(String.valueOf(enProceso));
        contadorAbiertos.setText(String.valueOf(abiertas));
    }

    // ======================= AUXILIARES =======================

    // Cierra la ventana secundaria
    private void cancelar(Stage stage) {
        stage.close();
    }

    // Crea una "tarjeta" con el texto a la izquierda y el valor a la derecha
    private HBox crearCajaContador(Label lblTexto, Label lblValor, String estilo) {
        Region muelle = new Region();
        HBox.setHgrow(muelle, Priority.ALWAYS); // Esto hace de muelle y empuja el valor a la derecha

        HBox caja = new HBox(lblTexto, muelle, lblValor);
        caja.setPrefWidth(220);
        caja.setAlignment(Pos.CENTER_LEFT);
        caja.setStyle(estilo);
        return caja;
    }

    public static void main(String[] args) {
        launch();
    }
}