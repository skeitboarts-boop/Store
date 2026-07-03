package com.grocerystore.dao;

import com.grocerystore.model.Client;
import com.grocerystore.model.Product;
import com.grocerystore.model.Sale;
import com.grocerystore.model.SaleItem;
import com.grocerystore.service.SupabaseService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class SaleDAO {

    private static final String SALES_TABLE = "sales";
    private static final String ITEMS_TABLE = "sale_items";

    private final SupabaseService service = new SupabaseService();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Получить все чеки со связанным именем клиента (для отображения в таблице).
     */
    public CompletableFuture<List<Sale>> getAllWithClientNames() {
        CompletableFuture<List<Sale>> salesFuture = service.getAll(SALES_TABLE, "select=*&order=id.desc", Sale[].class);
        CompletableFuture<List<Client>> clientsFuture = clientDAO.getAll();

        return salesFuture.thenCombine(clientsFuture, (sales, clients) -> {
            Map<Long, String> clientNames = clients.stream()
                    .collect(Collectors.toMap(Client::getId, Client::getFullName));
            for (Sale sale : sales) {
                if (sale.getClientId() != null) {
                    sale.setClientName(clientNames.getOrDefault(sale.getClientId(), "—"));
                } else {
                    sale.setClientName("Без клиента");
                }
            }
            return sales;
        });
    }

    /**
     * Получить позиции конкретного чека с названиями товаров.
     */
    public CompletableFuture<List<SaleItem>> getItems(long saleId) {
        CompletableFuture<List<SaleItem>> itemsFuture =
                service.getAll(ITEMS_TABLE, "select=*&sale_id=eq." + saleId, SaleItem[].class);
        CompletableFuture<List<Product>> productsFuture = productDAO.getAll();

        return itemsFuture.thenCombine(productsFuture, (items, products) -> {
            Map<Long, String> productNames = products.stream()
                    .collect(Collectors.toMap(Product::getId, Product::getName));
            for (SaleItem item : items) {
                item.setProductName(productNames.getOrDefault(item.getProductId(), "—"));
            }
            return items;
        });
    }

    /**
     * Создать новый чек: вставляет строку в sales, затем все позиции в sale_items.
     * Возвращает созданный чек с присвоенным id.
     */
    public CompletableFuture<Sale> createSale(Sale sale, List<SaleItem> items) {
        return service.insert(SALES_TABLE, sale, Sale[].class)
                .thenCompose(createdSale -> {
                    for (SaleItem item : items) {
                        item.setSaleId(createdSale.getId());
                    }
                    CompletableFuture<?>[] inserts = items.stream()
                            .map(item -> service.insert(ITEMS_TABLE, item, SaleItem[].class))
                            .toArray(CompletableFuture[]::new);

                    return CompletableFuture.allOf(inserts).thenApply(v -> createdSale);
                });
    }

    /**
     * Удалить чек (позиции удалятся автоматически по ON DELETE CASCADE в БД).
     */
    public CompletableFuture<Void> delete(long saleId) {
        return service.delete(SALES_TABLE, saleId);
    }
}
