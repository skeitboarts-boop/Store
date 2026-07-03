module grocery.store {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires com.google.gson;
    requires okhttp3;

    opens com.grocerystore to javafx.graphics, javafx.fxml;
    opens com.grocerystore.controller to javafx.fxml;
    opens com.grocerystore.model to com.google.gson;

    exports com.grocerystore;
    exports com.grocerystore.controller;
    exports com.grocerystore.model;
}
