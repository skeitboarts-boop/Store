package com.grocerystore.dao;

import com.grocerystore.model.Product;
import com.grocerystore.service.SupabaseService;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ProductDAO {

    private static final String TABLE = "products";
    private final SupabaseService service = new SupabaseService();

    public CompletableFuture<List<Product>> getAll() {
        return service.getAll(TABLE, "select=*&order=id.asc", Product[].class);
    }

    public CompletableFuture<List<Product>> search(String query) {
        String encoded = query.replace(" ", "%20");
        return service.getAll(TABLE, "select=*&name=ilike.*" + encoded + "*&order=id.asc", Product[].class);
    }

    public CompletableFuture<Product> insert(Product product) {
        return service.insert(TABLE, product, Product[].class);
    }

    public CompletableFuture<Void> update(Product product) {
        return service.update(TABLE, product.getId(), product);
    }

    public CompletableFuture<Void> delete(long id) {
        return service.delete(TABLE, id);
    }
}
