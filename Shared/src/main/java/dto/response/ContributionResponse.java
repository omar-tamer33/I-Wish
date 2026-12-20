/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.response;

/**
 *
 * @author shima
 */


import java.io.Serializable;
import com.iwish.shared.dto.ContributionItemDTO;
import java.util.ArrayList;
import java.util.List;

public class ContributionResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private List<ContributionItemDTO> items = new ArrayList<>();

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<ContributionItemDTO> getItems() { return items; }
    public void setItems(List<ContributionItemDTO> items) { this.items = items; }
}