/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

import java.io.Serializable;

/**
 *
 * @author Hany
 */
public class CatalogRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    private String category;
    public CatalogRequest() { }
    public CatalogRequest(String category) {
        this.category = category;
    }
    public String getCategory() { 
        return category; 
    }
    public void setCategory(String category) {
        this.category = category; 
    }
}
