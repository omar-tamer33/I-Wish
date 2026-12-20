/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.controllers.components;

/**
 *
 * @author Hany
 */
public interface ListDialog {
    void showError(String message);
    void setBusy(boolean busy);
    void close();
}
