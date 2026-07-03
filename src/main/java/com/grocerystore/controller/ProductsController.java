package com.grocerystore.controller;

import com.grocerystore.dao.ProductDAO;
import com.grocerystore.model.Product;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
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

public class ProductsController implements Initializable {

    @FXML private TextField searchField;
    @FXML private TableView<Product> tableView;
    @FXML private TableColumn<Product, Long> idColumn;
    @FXML private TableColumn<Product, String> nameColumn;
    @FXML private TableColumn<Product, String> categoryColumn;
    @FXML private TableColumn<Product, Double> priceColumn;
    @FXML private TableColumn<Product, Integer> quantityColumn;
    @FXML private TableColumn<Product, String> unitColumn;

    private final ProductDAO productDAO = new ProductDAO();
    private final ObservableList<Product> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        categoryColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategory()));
        priceColumn.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrice()).asObject());
        quantityColumn.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()).asObject());
        unitColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnit()));

        tableView.setItems(data);
        loadAll();
    }

    private void loadAll() {
        productDAO.getAll()
                .thenAccept(list -> Platform.runLater(() -> {
                    data.setAll(list);
                }))
                .exceptionally(this::handleError);
    }

    @FXML
    private void onSearch() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            loadAll();
            return;
        }
        productDAO.search(query.trim())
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
        Optional<Product> result = showProductDialog(null);
        result.ifPresent(product ->
                productDAO.insert(product)
                        .thenAccept(created -> Platform.runLater(this::loadAll))
                        .exceptionally(this::handleError)
        );
    }

    @FXML
    private void onEdit() {
        Product selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите товар для редактирования.");
            return;
        }
        Optional<Product> result = showProductDialog(selected);
        result.ifPresent(product -> {
            product.setId(selected.getId());
            productDAO.update(product)
                    .thenAccept(v -> Platform.runLater(this::loadAll))
                    .exceptionally(this::handleError);
        });
    }

    @FXML
    private void onDelete() {
        Product selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите товар для удаления.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить товар \"" + selected.getName() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                productDAO.delete(selected.getId())
                        .thenAccept(v -> Platform.runLater(this::loadAll))
                        .exceptionally(this::handleError);
            }
        });
    }

    /**
     * Диалог добавления / редактирования товара. Если passed product == null — режим добавления.
     */
    private Optional<Product> showProductDialog(Product existing) {
        Dialog<Product> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Добавить товар" : "Редактировать товар");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        TextField categoryField = new TextField(existing != null ? existing.getCategory() : "");
        TextField priceField = new TextField(existing != null ? String.valueOf(existing.getPrice()) : "");
        TextField quantityField = new TextField(existing != null ? String.valueOf(existing.getQuantity()) : "");
        TextField unitField = new TextField(existing != null ? existing.getUnit() : "шт");

        grid.addRow(0, new Label("Название:"), nameField);
        grid.addRow(1, new Label("Категория:"), categoryField);
        grid.addRow(2, new Label("Цена:"), priceField);
        grid.addRow(3, new Label("Количество:"), quantityField);
        grid.addRow(4, new Label("Ед. измерения:"), unitField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                try {
                    Product product = new Product();
                    product.setName(nameField.getText().trim());
                    product.setCategory(categoryField.getText().trim());
                    product.setPrice(Double.parseDouble(priceField.getText().trim().replace(",", ".")));
                    product.setQuantity(Integer.parseInt(quantityField.getText().trim()));
                    product.setUnit(unitField.getText().trim());
                    return product;
                } catch (NumberFormatException e) {
                    showWarning("Проверьте корректность цены и количества.");
                    return null;
                }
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
