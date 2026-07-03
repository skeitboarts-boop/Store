package com.grocerystore.model;

import com.google.gson.annotations.SerializedName;

/**
 * Модель "Позиция чека" — соответствует таблице sale_items в Supabase.
 */
public class SaleItem {

    private Long id;

    @SerializedName("sale_id")
    private Long saleId;

    @SerializedName("product_id")
    private Long productId;

    private int quantity;
    private double price;

    // Не хранится в БД, используется только для отображения в таблице UI
    private transient String productName;

    public SaleItem() {
    }

    public SaleItem(Long saleId, Long productId, int quantity, double price) {
        this.saleId = saleId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSaleId() {
        return saleId;
    }

    public void setSaleId(Long saleId) {
        this.saleId = saleId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public double getSum() {
        return quantity * price;
    }
}
