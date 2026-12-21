/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.io.Serializable;

/**
 *
 * @author Hany
 */
public class Wish implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long id;
    private final long listId;
    private final String name;
    private final String description;
    private final String imageUrl;
    private final String productUrl;
    private final Double targetPrice;   
    private final String currency;
    private final String status;
    private final double funded;     

    public Wish(long id, long listId, String name, String description, 
            String imageUrl, String productUrl, Double targetPrice, 
            String currency, String status, double funded) {
        this.id = id;
        this.listId = listId;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.targetPrice = targetPrice;
        this.currency = currency;
        this.status = status;
        this.funded = funded;
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getProductUrl() {
        return productUrl;
    }

    public Double getTargetPrice() {
        return targetPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public double getFunded() {
        return funded;
    }
    
    
}
