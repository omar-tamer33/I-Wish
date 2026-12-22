/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author Hany
 */
public class CatalogProduct implements Serializable{
    private static final long serialVersionUID = 1L;
    private long id;
    private String provider;
    private String externalId;
    private String name;
    private String category;
    private String description;
    private Double current_price;
    private String currency;
    private String imageUrl;
    private String productUrl;
    private LocalDateTime lastSyncedAt;
    
    public CatalogProduct(){
    }

    public CatalogProduct(long id, String provider, String externalId,
            String name, String category, String description,
            Double current_price, String currency, String imageUrl,
            String productUrl, LocalDateTime lastSyncedAt) {
        this.id = id;
        this.provider = provider;
        this.externalId = externalId;
        this.name = name;
        this.category = category;
        this.description = description;
        this.current_price = current_price;
        this.currency = currency;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.lastSyncedAt = lastSyncedAt;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getExternalId() {
        return externalId;
    }

    public void setExternalId(String externalId) {
        this.externalId = externalId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCurrent_price() {
        return current_price;
    }

    public void setCurrent_price(Double current_price) {
        this.current_price = current_price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public void setProductUrl(String productUrl) {
        this.productUrl = productUrl;
    }

    public LocalDateTime getLastSyncedAt() {
        return lastSyncedAt;
    }

    public void setLastSyncedAt(LocalDateTime lastSyncedAt) {
        this.lastSyncedAt = lastSyncedAt;
    }
    
    
}
