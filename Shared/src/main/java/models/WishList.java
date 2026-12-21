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
public class WishList implements Serializable{
    private static final long serialVersionUID = 1L;
    private final long id;
    private final String name;
    private final int wishCount;
    private final int protectedWishes;
    private final double protectedTotal;

    public WishList(long id, String name, int wishCount,
            int protectedWishes, double protectedTotal) {
        this.id = id;
        this.name = name;
        this.wishCount = wishCount;
        this.protectedWishes = protectedWishes;
        this.protectedTotal = protectedTotal;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getWishCount() {
        return wishCount;
    }

    public int getProtectedWishes() {
        return protectedWishes;
    }

    public double getProtectedTotal() {
        return protectedTotal;
    }
    
    @Override
    public String toString(){
        return name;
    }
}
