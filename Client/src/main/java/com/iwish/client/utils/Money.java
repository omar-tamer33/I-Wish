/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

import java.util.Locale;

/**
 *
 * @author Hany
 */
public class Money {
    private Money() { }

    public static String format(Double value, String currency) {
        if (value == null) {
            return "No price";
        }
        boolean dollars = currency == null || currency.isBlank()
                || currency.equalsIgnoreCase("USD");
        if (dollars) {
            if (value == Math.floor(value)) {
                return String.format(Locale.US, "$%.0f", value);
            }
            return String.format(Locale.US, "$%.2f", value);
        }
        return String.format(Locale.US, "%.2f", value) + " " + currency;
    }
}
