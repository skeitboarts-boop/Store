package com.grocerystore.dao;

import com.grocerystore.model.Client;
import com.grocerystore.service.SupabaseService;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ClientDAO {

    private static final String TABLE = "clients";
    private final SupabaseService service = new SupabaseService();

    public CompletableFuture<List<Client>> getAll() {
        return service.getAll(TABLE, "select=*&order=id.asc", Client[].class);
    }

    public CompletableFuture<List<Client>> search(String query) {
        String encoded = query.replace(" ", "%20");
        return service.getAll(TABLE, "select=*&full_name=ilike.*" + encoded + "*&order=id.asc", Client[].class);
    }

    public CompletableFuture<Client> insert(Client client) {
        return service.insert(TABLE, client, Client[].class);
    }

    public CompletableFuture<Void> update(Client client) {
        return service.update(TABLE, client.getId(), client);
    }

    public CompletableFuture<Void> delete(long id) {
        return service.delete(TABLE, id);
    }
}
