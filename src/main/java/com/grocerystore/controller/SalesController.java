package com.grocerystore.controller;

import com.grocerystore.dao.ClientDAO;
import com.grocerystore.dao.ProductDAO;
import com.grocerystore.dao.SaleDAO;
import com.grocerystore.model.Client;
import com.grocerystore.model.Product;
import com.grocerystore.model.Sale;
import com.grocerystore.model.SaleItem;
import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class SalesController implements Initializable {

    @FXML private TableView<Sale> tableView;
    @FXML private TableColumn<Sale, Long> idColumn;
    @FXML private TableColumn<Sale, String> clientColumn;
    @FXML private TableColumn<Sale, String> dateColumn;
    @FXML private TableColumn<Sale, Double> totalColumn;

    private final SaleDAO saleDAO = new SaleDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private final ObservableList<Sale> data = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        idColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        clientColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClientName()));
        dateColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSaleDate()));
        totalColumn.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getTotal()).asObject());

        tableView.setItems(data);
        loadAll();
    }

    private void loadAll() {
        saleDAO.getAllWithClientNames()
                .thenAccept(list -> Platform.runLater(() -> data.setAll(list)))
                .exceptionally(this::handleError);
    }

    @FXML
    private void onRefresh() {
        loadAll();
    }

    @FXML
    private void onDelete() {
        Sale selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите чек для удаления.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить чек №" + selected.getId() + "? Все позиции чека будут удалены.", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                saleDAO.delete(selected.getId())
                        .thenAccept(v -> Platform.runLater(this::loadAll))
                        .exceptionally(this::handleError);
            }
        });
    }

    @FXML
    private void onView() {
        Sale selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите чек для просмотра.");
            return;
        }
        saleDAO.getItems(selected.getId())
                .thenAccept(items -> Platform.runLater(() -> showItemsDialog(selected, items)))
                .exceptionally(this::handleError);
    }

    private void showItemsDialog(Sale sale, List<SaleItem> items) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Состав чека №" + sale.getId());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        TableView<SaleItem> itemsTable = new TableView<>();
        TableColumn<SaleItem, String> productCol = new TableColumn<>("Товар");
        productCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        productCol.setPrefWidth(200);

        TableColumn<SaleItem, Integer> qtyCol = new TableColumn<>("Кол-во");
        qtyCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()).asObject());

        TableColumn<SaleItem, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrice()).asObject());

        TableColumn<SaleItem, Double> sumCol = new TableColumn<>("Сумма");
        sumCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getSum()).asObject());

        itemsTable.getColumns().addAll(productCol, qtyCol, priceCol, sumCol);
        itemsTable.setItems(FXCollections.observableArrayList(items));
        itemsTable.setPrefSize(500, 300);

        VBox box = new VBox(10, itemsTable, new Label("Итого: " + sale.getTotal() + " руб."));
        box.setPadding(new Insets(10));

        dialog.getDialogPane().setContent(box);
        dialog.showAndWait();
    }

    @FXML
    private void onNewSale() {
        clientDAO.getAll().thenCombine(productDAO.getAll(), (clients, products) -> {
            Platform.runLater(() -> {
                Optional<Sale> result = showNewSaleDialog(clients, products);
                result.ifPresent(sale ->
                        saleDAO.createSale(sale, sale.getItems())
                                .thenAccept(created -> Platform.runLater(this::loadAll))
                                .exceptionally(this::handleError)
                );
            });
            return null;
        }).exceptionally(this::handleError);
    }

    private Optional<Sale> showNewSaleDialog(List<Client> clients, List<Product> products) {
        Dialog<Sale> dialog = new Dialog<>();
        dialog.setTitle("Новый чек");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Client> clientBox = new ComboBox<>(FXCollections.observableArrayList(clients));
        clientBox.setPromptText("Выберите клиента");
        clientBox.setPrefWidth(220);

        ComboBox<Product> productBox = new ComboBox<>(FXCollections.observableArrayList(products));
        productBox.setPromptText("Товар");
        productBox.setPrefWidth(200);

        Spinner<Integer> quantitySpinner = new Spinner<>(1, 10000, 1);
        quantitySpinner.setEditable(true);
        quantitySpinner.setPrefWidth(90);

        Button addItemButton = new Button("Добавить в чек");

        ObservableList<SaleItem> cart = FXCollections.observableArrayList();
        TableView<SaleItem> cartTable = new TableView<>(cart);

        TableColumn<SaleItem, String> productCol = new TableColumn<>("Товар");
        productCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProductName()));
        productCol.setPrefWidth(180);

        TableColumn<SaleItem, Integer> qtyCol = new TableColumn<>("Кол-во");
        qtyCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantity()).asObject());

        TableColumn<SaleItem, Double> priceCol = new TableColumn<>("Цена");
        priceCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrice()).asObject());

        TableColumn<SaleItem, Double> sumCol = new TableColumn<>("Сумма");
        sumCol.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getSum()).asObject());

        cartTable.getColumns().addAll(productCol, qtyCol, priceCol, sumCol);
        cartTable.setPrefSize(480, 220);

        Label totalLabel = new Label("Итого: 0 руб.");

        Runnable recalcTotal = () -> {
            double total = cart.stream().mapToDouble(SaleItem::getSum).sum();
            totalLabel.setText("Итого: " + total + " руб.");
        };

        addItemButton.setOnAction(e -> {
            Product product = productBox.getValue();
            Integer qty = quantitySpinner.getValue();
            if (product == null || qty == null || qty <= 0) {
                showWarning("Выберите товар и укажите количество.");
                return;
            }
            SaleItem item = new SaleItem(null, product.getId(), qty, product.getPrice());
            item.setProductName(product.getName());
            cart.add(item);
            recalcTotal.run();
        });

        Button removeItemButton = new Button("Удалить из чека");
        removeItemButton.setOnAction(e -> {
            SaleItem selected = cartTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                cart.remove(selected);
                recalcTotal.run();
            }
        });

        HBox itemControls = new HBox(10, productBox, quantitySpinner, addItemButton, removeItemButton);

        GridPane clientRow = new GridPane();
        clientRow.setHgap(10);
        clientRow.addRow(0, new Label("Клиент:"), clientBox);

        VBox root = new VBox(12, clientRow, new Separator(), itemControls, cartTable, totalLabel);
        root.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(root);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                if (cart.isEmpty()) {
                    showWarning("Добавьте хотя бы один товар в чек.");
                    return null;
                }
                Sale sale = new Sale();
                sale.setSaleDate(LocalDate.now().toString());
                sale.setClientId(clientBox.getValue() != null ? clientBox.getValue().getId() : null);
                double total = cart.stream().mapToDouble(SaleItem::getSum).sum();
                sale.setTotal(total);
                sale.setItems(new ArrayList<>(cart));
                return sale;
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private <T> T handleError(Throwable ex) {
        Platform.runLater(() -> showWarning("Ошибка при обращении к Supabase: " + ex.getMessage()));
        return null;
    }

    private void showWarning(String msg) {
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait();
    }
}
