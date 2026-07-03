package com.grocerystore.controller;

import com.grocerystore.dao.ClientDAO;
import com.grocerystore.model.Client;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class ClientsController implements Initializable {

    @FXML private TextField searchField;
    @FXML private TableView<Client> tableView;
    @FXML private TableColumn<Client, Long> idColumn;
    @FXML private TableColumn<Client, String> fullNameColumn;
    @FXML private TableColumn<Client, String> phoneColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> addressColumn;

    private final ClientDAO clientDAO = new ClientDAO();
    private final ObservableList<Client> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        fullNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        phoneColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        emailColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        addressColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAddress()));

        tableView.setItems(data);
        loadAll();
    }

    private void loadAll() {
        clientDAO.getAll()
                .thenAccept(list -> Platform.runLater(() -> data.setAll(list)))
                .exceptionally(this::handleError);
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            loadAll();
            return;
        }
        clientDAO.search(query.trim())
                .thenAccept(list -> Platform.runLater(() -> data.setAll(list)))
                .exceptionally(this::handleError);
    }

    @FXML
    private void onReset() {
        searchField.clear();
        loadAll();
    }

    @FXML
    private void onAdd() {
        Optional<Client> result = showClientDialog(null);
        result.ifPresent(client ->
                clientDAO.insert(client)
                        .thenAccept(created -> Platform.runLater(this::loadAll))
                        .exceptionally(this::handleError)
        );
    }

    @FXML
    private void onEdit() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите клиента для редактирования.");
            return;
        }
        Optional<Client> result = showClientDialog(selected);
        result.ifPresent(client -> {
            client.setId(selected.getId());
            clientDAO.update(client)
                    .thenAccept(v -> Platform.runLater(this::loadAll))
                    .exceptionally(this::handleError);
        });
    }

    @FXML
    private void onDelete() {
        Client selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите клиента для удаления.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить клиента \"" + selected.getFullName() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                clientDAO.delete(selected.getId())
                        .thenAccept(v -> Platform.runLater(this::loadAll))
                        .exceptionally(this::handleError);
            }
        });
    }

    private Optional<Client> showClientDialog(Client existing) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Добавить клиента" : "Редактировать клиента");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField fullNameField = new TextField(existing != null ? existing.getFullName() : "");
        TextField phoneField = new TextField(existing != null ? existing.getPhone() : "");
        TextField emailField = new TextField(existing != null ? existing.getEmail() : "");
        TextField addressField = new TextField(existing != null ? existing.getAddress() : "");

        grid.addRow(0, new Label("ФИО:"), fullNameField);
        grid.addRow(1, new Label("Телефон:"), phoneField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("Адрес:"), addressField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (fullNameField.getText().isBlank()) {
                    showWarning("Поле ФИО обязательно для заполнения.");
                    return null;
                }
                Client client = new Client();
                client.setFullName(fullNameField.getText().trim());
                client.setPhone(phoneField.getText().trim());
                client.setEmail(emailField.getText().trim());
                client.setAddress(addressField.getText().trim());
                return client;
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private Void handleError(Throwable ex) {
        Platform.runLater(() -> showWarning("Ошибка при обращении к Supabase: " + ex.getMessage()));
        return null;
    }

    private void showWarning(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
