package com.optem.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class ReinscripcionView extends VBox {

    private StackPane contenedorIzquierdo;
    private VBox vistaManual;
    private VBox vistaSugerencia;
    private GridPane gridHorario;

    public ReinscripcionView() {
        this.setStyle("-fx-background-color: transparent;");
        this.setPadding(new Insets(30, 40, 30, 40));
        this.setSpacing(20);

        // --- 1. CABECERA ---
        VBox header = new VBox(5);
        header.setStyle("-fx-background-color: -color-accent; -fx-padding: 20; -fx-background-radius: 10;");
        Label titulo = new Label("📋 Reinscripción — Constructor de Horario Semestral");
        titulo.setStyle("-fx-font-weight: bold; -fx-font-size: 24px; -fx-text-fill: white;");
        Label subtitulo = new Label("Selecciona tus materias y grupos · Vista semanal automática");
        subtitulo.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        header.getChildren().addAll(titulo, subtitulo);

        // --- 2. CONTROLES DE MODO ---
        HBox controles = new HBox(30);
        controles.setAlignment(Pos.CENTER_LEFT);
        controles.setPadding(new Insets(10, 0, 10, 0));
        
        Label lblModo = new Label("Modo:");
        lblModo.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: -color-text-main;");
        
        ToggleGroup modoGroup = new ToggleGroup();
        RadioButton rbManual = new RadioButton("Manual");
        rbManual.setStyle("-fx-font-size: 14px; -fx-cursor: hand; -fx-text-fill: -color-text-main;");
        rbManual.setToggleGroup(modoGroup);
        rbManual.setSelected(true); 
        
        RadioButton rbSugerencia = new RadioButton("Sugerencia inteligente");
        rbSugerencia.setStyle("-fx-font-size: 14px; -fx-cursor: hand; -fx-text-fill: -color-text-main;");
        rbSugerencia.setToggleGroup(modoGroup);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnConfirmar = new Button("✅ Confirmar horario");
        btnConfirmar.setStyle("-fx-background-color: -color-accent; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 8 20; -fx-cursor: hand;");
        
        Button btnLimpiar = new Button("🗑 Limpiar todo");
        btnLimpiar.setStyle("-fx-background-color: transparent; -fx-border-color: -color-accent; -fx-border-radius: 8; -fx-text-fill: -color-accent; -fx-font-weight: bold; -fx-padding: 8 20; -fx-cursor: hand;");
        btnLimpiar.setOnAction(e -> limpiarHorario());

        controles.getChildren().addAll(lblModo, rbManual, rbSugerencia, spacer, btnConfirmar, btnLimpiar);

        HBox splitLayout = new HBox(20);
        VBox.setVgrow(splitLayout, Priority.ALWAYS);

        contenedorIzquierdo = new StackPane();
        contenedorIzquierdo.setMinWidth(450);
        contenedorIzquierdo.setPrefWidth(450);
        
        crearVistaManual();
        crearVistaSugerencia();
        
        contenedorIzquierdo.getChildren().add(vistaManual); 

        modoGroup.selectedToggleProperty().addListener((obs, old, newVal) -> {
            contenedorIzquierdo.getChildren().clear();
            limpiarHorario();
            if (newVal == rbManual) {
                contenedorIzquierdo.getChildren().add(vistaManual);
            } else {
                contenedorIzquierdo.getChildren().add(vistaSugerencia);
            }
        });

        // -- COLUMNA DERECHA (Calendario) --
        VBox contenedorDerecho = new VBox(15);
        HBox.setHgrow(contenedorDerecho, Priority.ALWAYS);
        
        Label lblCalendario = new Label("📅 Vista semanal");
        lblCalendario.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: -color-text-main;");
        
        crearGridHorario();
        ScrollPane scrollGrid = new ScrollPane(gridHorario);
        scrollGrid.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: -color-border; -fx-border-radius: 10;");
        scrollGrid.setFitToWidth(true);
        VBox.setVgrow(scrollGrid, Priority.ALWAYS);
        
        contenedorDerecho.getChildren().addAll(lblCalendario, scrollGrid);

        splitLayout.getChildren().addAll(contenedorIzquierdo, contenedorDerecho);
        this.getChildren().addAll(header, controles, splitLayout);
    }

    private void crearVistaManual() {
        vistaManual = new VBox(15);
        Label lblTitle = new Label("📚 Materias disponibles");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: -color-text-main;");
        vistaManual.getChildren().add(lblTitle);

        VBox listaMaterias = new VBox(15);
        listaMaterias.getChildren().addAll(
            crearTarjetaMateria("Programación de Microcontroladores (L40848)", "6 créditos", false, "#4CAF50", new String[]{"— No cursar —", "Grupo SE · Lun/Mié 13:00-15:00", "Grupo SF · Lun/Mié 11:00-13:00", "Grupo SG · Mié/Vie 07:30-09:30"}),
            crearTarjetaMateria("Requisitos y Especificación de Software (L40852)", "6 créditos", true, "#2196F3", new String[]{"— No cursar —", "Grupo SE · Lun/Mié 19:00-20:30", "Grupo S3 · Mar/Jue 07:00-08:30", "Grupo S4 · Mar/Jue 08:30-10:00"}),
            crearTarjetaMateria("Administración (L40831)", "6 créditos", false, "#9C27B0", new String[]{"— No cursar —", "Grupo SH · Lun/Mié 09:00-10:30"}),
            crearTarjetaMateria("Arquitectura de Software (L40836)", "6 créditos", true, "#FF9800", new String[]{"— No cursar —", "Grupo SH · Mar/Jue 13:30-15:30"}),
            crearTarjetaMateria("Desarrollo de Aplicaciones Web (ISWK14)", "6 créditos", false, "#E53935", new String[]{"— No cursar —", "Grupo SH · Vie 07:00-11:00"}),
            crearTarjetaMateria("Graficación (L40844)", "6 créditos", true, "#009688", new String[]{"— No cursar —", "Grupo SI · Mar/Jue 10:00-12:00"}),
            crearTarjetaMateria("Teoría de Lenguajes de Programación (L40858)", "6 créditos", true, "#795548", new String[]{"— No cursar —", "Grupo S5 · Jue 18:00-19:30"}),
            crearTarjetaMateria("Estructuras de Datos (L40840)", "8 créditos", false, "#607D8B", new String[]{"— No cursar —", "Grupo SG · Sáb 08:00-13:00"})
        );

        ScrollPane scroll = new ScrollPane(listaMaterias);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        vistaManual.getChildren().add(scroll);
    }

    private VBox crearTarjetaMateria(String titulo, String creditos, boolean mixta, String colorBorde, String[] opciones) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: -color-bg-panel; -fx-background-radius: 8; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);");
        card.setBorder(new Border(new BorderStroke(Color.web(colorBorde), Color.TRANSPARENT, Color.TRANSPARENT, Color.TRANSPARENT, BorderStrokeStyle.SOLID, BorderStrokeStyle.NONE, BorderStrokeStyle.NONE, BorderStrokeStyle.NONE, new CornerRadii(8), new BorderWidths(5, 0, 0, 0), Insets.EMPTY)));

        Label lblTitulo = new Label(titulo); lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: -color-text-main;"); lblTitulo.setWrapText(true);
        HBox tags = new HBox(10); tags.setAlignment(Pos.CENTER_LEFT);
        Label lblCred = new Label(creditos); lblCred.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 12px;"); tags.getChildren().add(lblCred);
        if (mixta) { Label lblMixta = new Label("🔄 Mixta"); lblMixta.setStyle("-fx-background-color: #6A1B9A; -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 3 8; -fx-background-radius: 10;"); tags.getChildren().add(lblMixta); }

        ComboBox<String> cbGrupos = new ComboBox<>(); cbGrupos.getItems().addAll(opciones); cbGrupos.setValue("— No cursar —"); cbGrupos.setMaxWidth(Double.MAX_VALUE);
        cbGrupos.setStyle("-fx-background-color: -color-bg-base; -fx-border-color: -color-border; -fx-border-radius: 5; -fx-text-fill: -color-text-main;");
        cbGrupos.setOnAction(e -> simularAgregarAlGrid(titulo, cbGrupos.getValue(), colorBorde));

        card.getChildren().addAll(lblTitulo, tags, cbGrupos); return card;
    }

    private void crearVistaSugerencia() {
        vistaSugerencia = new VBox(20);
        Label lblTitle = new Label("🤖 Horarios generados por IA");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: -color-text-main;");
        vistaSugerencia.getChildren().add(lblTitle);

        VBox op1 = crearTarjetaSugerencia("Opción 1", "55", "9", "• Programación Micro.: Lun/Mié 13:00-15:00\n• Requisitos de Software: Mar/Jue 07:00-08:30\n• Administración: Lun/Mié 09:00-10:30\n• Desarrollo Web: Vie 07:00-11:00\n• Graficación: Mar/Jue 10:00-12:00\n• Estructuras de Datos: Sáb 08:00-13:00");
        VBox op2 = crearTarjetaSugerencia("Opción 2", "55", "9", "• Programación Micro.: Lun/Mié 13:00-15:00\n• Requisitos de Software: Lun/Mié 19:00-20:30\n• Arquitectura Software: Mar/Jue 13:30-15:30\n• Teoría Lenguajes: Jue 18:00-19:30\n• Estructuras de Datos: Sáb 08:00-13:00");

        ScrollPane scroll = new ScrollPane(new VBox(20, op1, op2)); scroll.setFitToWidth(true); scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS); vistaSugerencia.getChildren().add(scroll);
    }

    private VBox crearTarjetaSugerencia(String titulo, String cred, String mat, String detalle) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: -color-bg-base; -fx-background-radius: 10; -fx-padding: 20; -fx-border-color: -color-border; -fx-border-radius: 10;");
        Label lblTitulo = new Label("📄 " + titulo); lblTitulo.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: -color-accent;");
        Label lblSubs = new Label("Créditos: " + cred + " · Materias: " + mat); lblSubs.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 12px;");
        Label lblDetalle = new Label(detalle); lblDetalle.setStyle("-fx-text-fill: -color-text-main; -fx-line-spacing: 5px;");

        Button btnUsar = new Button("☑ Usar " + titulo);
        btnUsar.setStyle("-fx-background-color: -color-accent; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10; -fx-cursor: hand;");
        btnUsar.setMaxWidth(Double.MAX_VALUE);
        btnUsar.setOnAction(e -> cargarSugerencia(detalle));
        card.getChildren().addAll(lblTitulo, lblSubs, lblDetalle, btnUsar); return card;
    }

    private void crearGridHorario() {
        gridHorario = new GridPane();
        gridHorario.setGridLinesVisible(true);
        gridHorario.setStyle("-fx-background-color: -color-bg-panel;");

        String[] dias = {"Hora", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb"};
        for (int i = 0; i < dias.length; i++) {
            Label lblDia = new Label(dias[i]);
            lblDia.setStyle("-fx-font-weight: bold; -fx-padding: 10; -fx-alignment: center; -fx-background-color: -color-bg-base; -fx-text-fill: -color-text-main;");
            lblDia.setMaxWidth(Double.MAX_VALUE);
            gridHorario.add(lblDia, i, 0);
            ColumnConstraints cc = new ColumnConstraints(); cc.setPercentWidth(i == 0 ? 10 : 15); gridHorario.getColumnConstraints().add(cc);
        }

        for (int i = 7; i <= 20; i++) {
            Label lblHora = new Label(String.format("%02d:00", i));
            lblHora.setStyle("-fx-padding: 10; -fx-text-fill: -color-text-muted; -fx-font-size: 11px;");
            gridHorario.add(lblHora, 0, i - 6);
        }
    }

    private void limpiarHorario() {
        gridHorario.getChildren().removeIf(node -> GridPane.getColumnIndex(node) != null && GridPane.getColumnIndex(node) > 0 && GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);
    }

    private void simularAgregarAlGrid(String materia, String seleccion, String color) {
        if (seleccion.equals("— No cursar —")) return;
        String nombreCorto = materia.split("\\(")[0].trim();
        
        if (seleccion.contains("Lun/Mié") && seleccion.contains("13:00")) { agregarBloque(nombreCorto, 1, 7, 2, color); agregarBloque(nombreCorto, 3, 7, 2, color); } 
        else if (seleccion.contains("Mar/Jue") && seleccion.contains("07:00")) { agregarBloque(nombreCorto, 2, 1, 2, color); agregarBloque(nombreCorto, 4, 1, 2, color); } 
        else if (seleccion.contains("Vie") && seleccion.contains("07:00")) { agregarBloque(nombreCorto, 5, 1, 4, color); } 
        else if (seleccion.contains("Sáb")) { agregarBloque(nombreCorto, 6, 2, 5, color); } 
        else { agregarBloque(nombreCorto, 2, 4, 2, color); }
    }

    private void cargarSugerencia(String detalle) {
        limpiarHorario();
        if(detalle.contains("Desarrollo Web")) {
            agregarBloque("Prog. Micro", 1, 7, 2, "#4CAF50"); agregarBloque("Prog. Micro", 3, 7, 2, "#4CAF50");
            agregarBloque("Req. Software", 2, 1, 2, "#2196F3"); agregarBloque("Req. Software", 4, 1, 2, "#2196F3");
            agregarBloque("Administración", 1, 3, 2, "#9C27B0"); agregarBloque("Administración", 3, 3, 2, "#9C27B0");
            agregarBloque("Desarrollo Web", 5, 1, 4, "#E53935");
            agregarBloque("Graficación", 2, 4, 2, "#009688"); agregarBloque("Graficación", 4, 4, 2, "#009688");
            agregarBloque("Estructuras Datos", 6, 2, 5, "#607D8B");
        } else {
            agregarBloque("Prog. Micro", 1, 7, 2, "#4CAF50"); agregarBloque("Prog. Micro", 3, 7, 2, "#4CAF50");
            agregarBloque("Req. Software", 1, 13, 2, "#2196F3"); agregarBloque("Req. Software", 3, 13, 2, "#2196F3");
            agregarBloque("Arq. Software", 2, 7, 2, "#FF9800"); agregarBloque("Arq. Software", 4, 7, 2, "#FF9800");
            agregarBloque("Teoría Lenguajes", 4, 12, 2, "#795548");
            agregarBloque("Estructuras Datos", 6, 2, 5, "#607D8B");
        }
    }

    private void agregarBloque(String texto, int colDia, int rowHora, int duracionHoras, String colorHex) {
        Label bloque = new Label(texto); bloque.setWrapText(true);
        bloque.setStyle("-fx-background-color: " + colorHex + "dd; -fx-text-fill: white; -fx-padding: 5; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 5;");
        bloque.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        gridHorario.add(bloque, colDia, rowHora, 1, duracionHoras); GridPane.setMargin(bloque, new Insets(2));
    }
}