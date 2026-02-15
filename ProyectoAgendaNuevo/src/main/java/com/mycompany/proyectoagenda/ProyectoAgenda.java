package com.mycompany.proyectoagenda;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Persona;
import service.PersonaService;
import dao.IPersonaDAO;
import dao.PersonaDAO;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.layout.HBox;

public class ProyectoAgenda extends Application {

    private TextArea area;
    private PersonaService service;

    @Override
    public void start(Stage stage) {
        IPersonaDAO dao = new PersonaDAO();
        service = new PersonaService(dao);
        area = new TextArea();
        area.setEditable(false);
        area.setPrefHeight(480);

        Button btnAgregar = new Button("Agregar");
        Button btnEliminar = new Button("Eliminar");
        Button btnModificar = new Button("Modificar");

        btnAgregar.setOnAction(e -> agregar());
        btnEliminar.setOnAction(e -> eliminar());
        btnModificar.setOnAction(e -> modificar());

        HBox botones = new HBox(10, btnAgregar, btnEliminar, btnModificar);
        botones.setPadding(new Insets(10, 0, 0, 0));
        botones.setSpacing(15);

        VBox root = new VBox(12, area, botones);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 760, 560);
        stage.setScene(scene);
        stage.setTitle("Agenda");
        stage.show();

        refrescar();
    }

    private void agregar() {
        String nombre = prompt("Nombre:");
        if (nombre == null) {
            return;
        }
        List<String> direcciones = parseList(prompt("Direcciones (separadas por coma):"));
        List<String> telefonos = parseList(prompt("Teléfonos (separados por coma):"));
        service.agregarPersona(nombre, direcciones, telefonos);
        refrescar();
    }

    private void eliminar() {
        String idStr = prompt("ID a eliminar:");
        if (idStr == null) {
            return;
        }
        try {
            int id = Integer.parseInt(idStr.trim());
            service.eliminarPersona(id);
            refrescar();
        } catch (NumberFormatException ex) {
            showAlert("ID inválido.");
        }
    }

    private void modificar() {
        String idStr = prompt("ID a modificar:");
        if (idStr == null) {
            return;
        }
        int id;
        try {
            id = Integer.parseInt(idStr.trim());
        } catch (NumberFormatException ex) {
            showAlert("ID inválido.");
            return;
        }

        Persona persona = service.obtenerPersonas().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);

        if (persona == null) {
            showAlert("No se encontró la persona.");
            return;
        }

        String opcion = prompt(
                "¿Qué deseas modificar?\n"
                + "1. Nombre\n"
                + "2. Direcciones\n"
                + "3. Teléfonos\n"
        );
        if (opcion == null) {
            return;
        }

        switch (opcion.trim()) {
            case "1":
                String nuevoNombre = prompt("Nuevo nombre:");
                if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
                    persona.setNombre(nuevoNombre.trim());
                    service.modificarPersona(persona);
                    refrescar();
                }
                break;

            case "2":
                modificarDirecciones(persona);
                break;

            case "3":
                modificarTelefonos(persona);
                break;

            default:
                showAlert("Opción no válida.");
        }
    }

    private void modificarDirecciones(Persona persona) {
        if (persona.getDirecciones().isEmpty()) {
            showAlert("No tiene direcciones registradas.");
            return;
        }
        StringBuilder sbDir = new StringBuilder("Direcciones de " + persona.getNombre() + ":\n");
        for (int i = 0; i < persona.getDirecciones().size(); i++) {
            sbDir.append((i + 1)).append(". ").append(persona.getDirecciones().get(i)).append("\n");
        }
        String accionDir = prompt("¿Qué deseas hacer con las direcciones?"
                + "\n1. Agregar"
                + "\n2. Editar dirección"
                + "\n3. Eliminar dirección\n\n"
                + sbDir);
        if (accionDir == null) {
            return;
        }
        switch (accionDir.trim()) {
            case "1":
                String dirsInput = prompt("Direcciones a agregar (separadas por coma):");
                if (dirsInput != null) {
                    List<String> newDirs = persona.getDirecciones();
                    newDirs.addAll(parseList(dirsInput));
                    persona.setDirecciones(newDirs);
                    service.modificarPersona(persona);
                    refrescar();
                }
                break;
            case "2":
                String dirNum = prompt(sbDir + "\nNúmero de dirección a editar:");
                if (dirNum == null) {
                    return;
                }
                try {
                    int index = Integer.parseInt(dirNum.trim()) - 1;
                    if (index < 0 || index >= persona.getDirecciones().size()) {
                        showAlert("Número inválido.");
                        return;
                    }
                    String nuevaDir = prompt("Nueva dirección:");
                    if (nuevaDir != null && !nuevaDir.trim().isEmpty()) {
                        List<String> dirs = persona.getDirecciones();
                        dirs.set(index, nuevaDir.trim());
                        persona.setDirecciones(dirs);
                        service.modificarPersona(persona);
                        refrescar();
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Número inválido.");
                }
                break;
            case "3":
                String delNum = prompt(sbDir + "\nNúmero de dirección a eliminar:");
                if (delNum == null) {
                    return;
                }
                try {
                    int index = Integer.parseInt(delNum.trim()) - 1;
                    if (index < 0 || index >= persona.getDirecciones().size()) {
                        showAlert("Número inválido.");
                        return;
                    }
                    List<String> dirs = persona.getDirecciones();
                    dirs.remove(index);
                    persona.setDirecciones(dirs);
                    service.modificarPersona(persona);
                    refrescar();
                } catch (NumberFormatException ex) {
                    showAlert("Número inválido.");
                }
                break;
            default:
                showAlert("Opción no válida.");
        }
    }

    private void modificarTelefonos(Persona persona) {
        if (persona.getTelefonos().isEmpty()) {
            showAlert("No tiene teléfonos registrados.");
            return;
        }
        StringBuilder sbTel = new StringBuilder("Teléfonos de " + persona.getNombre() + ":\n");
        for (int i = 0; i < persona.getTelefonos().size(); i++) {
            sbTel.append((i + 1)).append(". ").append(persona.getTelefonos().get(i)).append("\n");
        }
        String accionTel = prompt("¿Qué deseas hacer con los teléfonos?\n"
                + "1. Agregar\n"
                + "2. Editar teléfono\n"
                + "3. Eliminar teléfono\n\n" + sbTel);
        if (accionTel == null) {
            return;
        }
        switch (accionTel.trim()) {
            case "1":
                String telAdd = prompt("Teléfonos a agregar (separados por coma):");
                if (telAdd != null) {
                    List<String> newTels = persona.getTelefonos();
                    newTels.addAll(parseList(telAdd));
                    persona.setTelefonos(newTels);
                    service.modificarPersona(persona);
                    refrescar();
                }
                break;
            case "2":
                String numEdit = prompt(sbTel + "\nNúmero de teléfono a editar:");
                if (numEdit == null) {
                    return;
                }
                try {
                    int index = Integer.parseInt(numEdit.trim()) - 1;
                    if (index < 0 || index >= persona.getTelefonos().size()) {
                        showAlert("Número inválido.");
                        return;
                    }
                    String nuevoTel = prompt("Nuevo número de teléfono:");
                    if (nuevoTel != null && !nuevoTel.trim().isEmpty()) {
                        List<String> tels = persona.getTelefonos();
                        tels.set(index, nuevoTel.trim());
                        persona.setTelefonos(tels);
                        service.modificarPersona(persona);
                        refrescar();
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Número inválido.");
                }
                break;
            case "3":
                String numDel = prompt(sbTel + "\nNúmero de teléfono a eliminar:");
                if (numDel == null) {
                    return;
                }
                try {
                    int index = Integer.parseInt(numDel.trim()) - 1;
                    if (index < 0 || index >= persona.getTelefonos().size()) {
                        showAlert("Número inválido.");
                        return;
                    }
                    List<String> tels = persona.getTelefonos();
                    tels.remove(index);
                    persona.setTelefonos(tels);
                    service.modificarPersona(persona);
                    refrescar();
                } catch (NumberFormatException ex) {
                    showAlert("Número inválido.");
                }
                break;
            default:
                showAlert("Opción no válida.");
        }
    }

    private void refrescar() {
        area.clear();
        for (Persona p : service.obtenerPersonas()) {
            area.appendText(p.toString() + "\n\n");
        }
    }

    private String prompt(String header) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Agenda");
        dialog.setHeaderText(header);
        dialog.setContentText(null);
        return dialog.showAndWait().orElse(null);
    }

    private List<String> parseList(String input) {
        if (input == null || input.trim().isEmpty()) {
            return List.of();
        }
        return Arrays.stream(input.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public String simularPrompt(String texto) {
        return texto;
    }
}
