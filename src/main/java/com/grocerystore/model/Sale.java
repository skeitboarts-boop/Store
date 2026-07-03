package com.grocerystore.model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель "Продажа / Чек" — соответствует таблице sales в Supabase.
 */
public class Sale {

    private Long id;

    @SerializedName("client_id")
    private Long clientId;

    @SerializedName("sale_date")
    private String saleDate;

    private double total;

    private transient String clientName;
    private transient List<SaleItem> items = new ArrayList<>();

    public Sale() {
    }

    public Sale(Long clientId, double total) {
        this.clientId = clientId;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getClientName() {
        return clientName;
    }

    public void setClientName(String clientName) {
        this.clientName = clientName;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }
}
