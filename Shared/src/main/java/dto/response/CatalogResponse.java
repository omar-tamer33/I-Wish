/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class CatalogResponse implements Serializable {
    private static final long serialVersionUID = 1L;
    private boolean success;
    private String message;
    private ArrayList<CatalogProduct> products = new ArrayList<>();
    
    public CatalogResponse() { }
    public static CatalogResponse ok(List<CatalogProduct> products){
        CatalogResponse r = new CatalogResponse();
        r.success = true;
        r.products = new ArrayList<>(products);
        return r;
    }
    public static CatalogResponse error(String message){
        CatalogResponse r = new CatalogResponse();
        r.success = false;
        r.message = message;
        return r;
    }
    
    public boolean isSuccess(){
        return success;
    }
    public void setSuccess(boolean success){
        this.success = success;
    }
    public String getMessage(){
        return message; 
    }
    public void setMessage(String message){ 
        this.message = message; 
    }
    public ArrayList<CatalogProduct> getProducts(){ 
        return products; 
    }
    public void setProducts(ArrayList<CatalogProduct> products){ 
        this.products = products;
    }
}
