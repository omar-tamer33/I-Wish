/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.client.utils;

/**
 *
 * @author shima
 */


import java.math.BigDecimal;
import java.math.RoundingMode;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

public class contribAmountPicker {
    private static final int[] PRESETS = {50, 100, 200};   

    private final ToggleButton[] presetButtons;
    private final ToggleButton fullButton;
    private final ToggleGroup group;
    private final TextField custom;

    private BigDecimal remaining = BigDecimal.ZERO;
    private String currency = "USD";
    private BigDecimal amount = BigDecimal.ZERO;
    private String error;
    private boolean updating;                
    private Runnable onChange = () -> { };

    public contribAmountPicker(ToggleButton preset1, ToggleButton preset2, ToggleButton preset3,
            ToggleButton full, ToggleGroup group, TextField custom) {
        this.presetButtons = new ToggleButton[] {preset1, preset2, preset3};
        this.fullButton = full;
        this.group = group;
        this.custom = custom;

        
        custom.setTextFormatter(new TextFormatter<>(change ->
                change.getControlNewText().matches("\\d{0,7}([.]\\d{0,2})?") ? change : null));

        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (updating) return;
            if (newToggle == null) {
                
                if (custom.getText().isBlank() && oldToggle != null) {
                    updating = true;
                    group.selectToggle(oldToggle);
                    updating = false;
                }
                return;
            }
            updating = true;                 
            custom.clear();
            updating = false;
            recompute();
        });
        custom.textProperty().addListener((obs, oldText, newText) -> {
            if (updating) return;
            if (!newText.isBlank()) {        
                updating = true;
                group.selectToggle(null);
                updating = false;
            } else if (group.getSelectedToggle() == null) {
                updating = true;             
                group.selectToggle(firstEnabled());
                updating = false;
            }
            recompute();
        });
    }

    public void setOnChange(Runnable onChange) { this.onChange = onChange; }

    
    public void setRemaining(BigDecimal remaining, String currency) {
        this.remaining = remaining;
        this.currency = currency;
        updating = true;
        for (int i = 0; i < PRESETS.length; i++) {
            BigDecimal value = BigDecimal.valueOf(PRESETS[i]);
            presetButtons[i].setUserData(value);
            presetButtons[i].setText(format(value, currency));
            presetButtons[i].setDisable(value.compareTo(remaining) > 0);   
        }
        fullButton.setUserData(remaining);
        fullButton.setText("Full (" + format(remaining, currency) + ")");
        fullButton.setDisable(remaining.signum() <= 0);
        custom.clear();
        custom.setDisable(remaining.signum() <= 0);
        group.selectToggle(firstEnabled());
        updating = false;
        recompute();
    }

   
    private ToggleButton firstEnabled() {
        if (!presetButtons[1].isDisabled()) return presetButtons[1];
        if (!presetButtons[0].isDisabled()) return presetButtons[0];
        if (!fullButton.isDisabled()) return fullButton;
        return null;
    }

    private void recompute() {
        String text = custom.getText() == null ? "" : custom.getText().trim();
        error = null;
        amount = BigDecimal.ZERO;
        if (remaining.signum() <= 0) {
            error = "This gift is already fully funded.";
        } else if (!text.isEmpty()) {
            try {
                BigDecimal value = new BigDecimal(text.endsWith(".") ? text + "0" : text);
                if (value.signum() <= 0) error = "The amount must be greater than 0.";
                else if (value.compareTo(remaining) > 0) error = "The maximum is " + format(remaining, currency) + ".";
                else amount = value.setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException e) {
                error = "Enter a valid amount.";
            }
        } else {
            Toggle selected = group.getSelectedToggle();
            if (selected != null) amount = ((BigDecimal) selected.getUserData()).setScale(2, RoundingMode.HALF_UP);
        }
        custom.getStyleClass().remove("input-error");         
        if (error != null) custom.getStyleClass().add("input-error");
        onChange.run();
    }

    public BigDecimal getAmount() { return amount; }
    public String getError() { return error; }
    public boolean isValid() { return error == null && amount.signum() > 0; }

    
    public static String format(BigDecimal value, String currency) {
        String symbol = "USD".equals(currency) ? "$" : (currency == null ? "" : currency + " ");
        BigDecimal v = value.setScale(2, RoundingMode.HALF_UP);
        String text = v.stripTrailingZeros().scale() <= 0 ? v.setScale(0).toPlainString() : v.toPlainString();
        return symbol + text;
    }
}