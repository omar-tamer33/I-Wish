/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package handlers.catalog;

import dto.requests.CatalogRequest;
import dto.response.CatalogResponse;
import services.CatalogService;

/**
 *
 * @author Hany
 */
public class CatalogHandler {
    private final CatalogService service = new CatalogService();
    public CatalogResponse handle(CatalogRequest request){
        try{
            return CatalogResponse.ok(
                    service.getProducts(request.getCategory()));
        }
        catch (Exception e){
            e.printStackTrace();
            return CatalogResponse.error("Could not load the catalog.");
        }
    }
}
