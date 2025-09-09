package com.mycompany.proyectoagenda;

import dao.PersonaDAO;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelo.Persona;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ProyectoAgenda extends Application {

    private TextArea area;
    private PersonaDAO dao = new PersonaDAO();

    @Override
    public void start(Stage stage) {
        area = new TextArea();
        area.setEditable(false);
        area.setPrefHeight(480);

        Button btnAgregar = new Button("Agregar");
        Button btnEliminar = new Button("Eliminar");
        Button btnModificar = new Button("Modificar");

        btnAgregar.setOnAction(e -> agregar());
        btnEliminar.setOnAction(e -> eliminar());
        btnModificar.setOnAction(e -> modificar());

        VBox root = new VBox(12, area, btnAgregar, btnEliminar, btnModificar);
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

        String dirs = prompt("Direcciones (separadas por coma):");
        List<String> direcciones = parseList(dirs);

        String tels = prompt("Teléfonos (separados por coma):");
        List<String> telefonos = parseList(tels);

        dao.agregar(nombre, direcciones, telefonos);
        refrescar();
    }

    private void eliminar() {
        String idStr = prompt("ID a eliminar:");
        if (idStr == null) {
            return;
        }
        try {
            int id = Integer.parseInt(idStr.trim());
            dao.eliminar(id);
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

        Persona persona = dao.listar().stream()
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

        String nombre = null;
        List<String> direcciones = null;
        List<String> telefonos = null;
        String accionTelefonos = null;
        String accionDirecciones = null;

        switch (opcion.trim()) {
            case "1":
                nombre = prompt("Nuevo nombre:");
                if (nombre != null) {
                    dao.modificar(id, nombre, null, null, null, null);
                }
                break;

            case "2":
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
                        if (dirsInput == null) {
                            return;
                        }
                        List<String> dirsAdd = parseList(dirsInput);
                        dao.modificar(id, null, dirsAdd, null, null, "agregar");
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
                            if (nuevaDir == null || nuevaDir.trim().isEmpty()) {
                                return;
                            }
                            dao.modificarDireccionEspecifica(id, persona.getDirecciones().get(index), nuevaDir.trim());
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
                            dao.eliminarDireccion(id, persona.getDirecciones().get(index));
                        } catch (NumberFormatException ex) {
                            showAlert("Número inválido.");
                        }
                        break;

                    default:
                        showAlert("Opción no válida.");
                        return;
                }
                break;

            case "3":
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
                        if (telAdd == null) {
                            return;
                        }
                        telefonos = parseList(telAdd);
                        dao.modificar(id, null, null, telefonos, "agregar", null);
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
                            if (nuevoTel == null || nuevoTel.trim().isEmpty()) {
                                return;
                            }

                            dao.eliminarTelefono(id, persona.getTelefonos().get(index));
                            dao.modificar(id, null, null, List.of(nuevoTel.trim()), "agregar", null);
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
                            dao.eliminarTelefono(id, persona.getTelefonos().get(index));
                        } catch (NumberFormatException ex) {
                            showAlert("Número inválido.");
                        }
                        break;

                    default:
                        showAlert("Opción no válida.");
                        return;
                }
                break;

            default:
                showAlert("Opción no válida.");
        }

        refrescar();
    }

    private void refrescar() {
        area.clear();
        for (Persona p : dao.listar()) {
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
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public String simularPrompt(String input) {
        if (input == null) {
            return null;
        }
        return input;
    }

}
