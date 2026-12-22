/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import com.iwish.server.dao.CatalogDao;
import java.util.List;
import models.CatalogProduct;

/**
 *
 * @author Hany
 */
public class CatalogService {
    private final CatalogDao dao = new CatalogDao();
    public List<CatalogProduct> getProducts(String category) throws Exception{
        return dao.findAll(category);
    }
}
