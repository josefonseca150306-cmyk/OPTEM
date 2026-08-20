package com.optem.ui;

import com.optem.logic.ActividadManager;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class RecursosView extends VBox {

    public RecursosView() {
        this.setPadding(new Insets(30));
        this.setSpacing(25);
        this.setStyle("-fx-background-color: transparent;");

        Label titulo = new Label("Recursos y Biblioteca");
        titulo.setStyle("-fx-font-weight: 800; -fx-font-size: 28px; -fx-text-fill: -color-text-main;");
        Label subtitulo = new Label("Material educativo específico para tus materias inscritas");
        subtitulo.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 14px;");

        VBox listaRecursos = new VBox(15);
        
        String correo = ActividadManager.getInstance().getCorreoActual();
        
        // Simulación Dinámica Aislada (No hay links, puro texto útil)
        if (correo.contains("jfonsecal001")) {
            agregarRecurso(listaRecursos, "📕 Libro: Arquitectura de Computadoras", "Autor: Morris Mano. PDF de la 3ra edición para estudiar procesadores. Guardado localmente en tu biblioteca.");
            agregarRecurso(listaRecursos, "📘 Apuntes PDF: Estructuras de Datos", "Ejercicios de árboles binarios y listas enlazadas en Java descargados del repositorio de la Mtra. Marcela.");
            agregarRecurso(listaRecursos, "📄 Documentación Oficial: Lexer JFLEX", "Manual en formato PDF con las reglas gramaticales base para el proyecto compilador JODA.");
            agregarRecurso(listaRecursos, "📰 Revista Digital: Ingeniería de Software", "Artículo en PDF sobre las nuevas tendencias y levantamiento de requisitos de software según estándares del IEEE.");
        } else if (correo.contains("fmartinezc017")) {
            agregarRecurso(listaRecursos, "📕 Código Civil Anotado del Edomex", "Material base para la materia de Derecho Civil en formato PDF.");
            agregarRecurso(listaRecursos, "📘 Revista: Criminología Moderna", "Estudios de caso y perfiles psicológicos completos.");
            agregarRecurso(listaRecursos, "📄 Documento Histórico: Leyes de Reforma", "Antecedentes históricos completos y apuntes descargados de la clase.");
        } else if (correo.contains("ahernandezh058")) {
            agregarRecurso(listaRecursos, "📕 Libro: Sistemas Operativos Modernos", "Autor: Andrew S. Tanenbaum. Conceptos de hilos y concurrencia completos en PDF.");
            agregarRecurso(listaRecursos, "📘 Manual Práctico: Cisco Packet Tracer", "Guía paso a paso en PDF para simular topologías de red complejas.");
            agregarRecurso(listaRecursos, "📄 Guía: Bases de Datos Avanzadas", "Ejercicios de subconsultas, vistas y triggers en formato PDF.");
        } else {
            agregarRecurso(listaRecursos, "📘 Guía de Bienvenida Optem", "Manual de uso rápido de las herramientas de Optem para estudiantes de primer ingreso en PDF.");
        }

        this.getChildren().addAll(titulo, subtitulo, listaRecursos);
    }

    private void agregarRecurso(VBox container, String title, String desc) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: -color-bg-panel; -fx-padding: 20; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 10, 0, 0, 2);");
        
        Label lblT = new Label(title);
        lblT.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: -color-accent;");
        
        Label lblD = new Label(desc);
        lblD.setStyle("-fx-text-fill: -color-text-muted; -fx-font-size: 13px;");
        lblD.setWrapText(true);
        
        card.getChildren().addAll(lblT, lblD);
        container.getChildren().add(card);
    }
}