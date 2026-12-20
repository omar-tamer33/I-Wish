/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto.requests;

/**
 *
 * @author shima
 */

import enums.ContributionAction;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ContributionRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private ContributionAction action;
    private int userId;
    private List<Long> itemIds = new ArrayList<>();                
    private Map<Long, BigDecimal> amounts = new LinkedHashMap<>(); 
    private String videoFileName;                                   
    private byte[] videoBytes;

    public static ContributionRequest info(int userId, List<Long> itemIds) {
        ContributionRequest r = new ContributionRequest();
        r.action = ContributionAction.GET_CONTRIBUTION_INFO;
        r.userId = userId;
        r.itemIds = new ArrayList<>(itemIds);
        return r;
    }

    public static ContributionRequest contribute(int userId, Map<Long, BigDecimal> amounts,
            String videoFileName, byte[] videoBytes) {
        ContributionRequest r = new ContributionRequest();
        r.action = ContributionAction.CONTRIBUTE;
        r.userId = userId;
        r.amounts = new LinkedHashMap<>(amounts);
        r.videoFileName = videoFileName;
        r.videoBytes = videoBytes;
        return r;
    }

    public ContributionAction getAction() { return action; }
    public int getUserId() { return userId; }
    public List<Long> getItemIds() { return itemIds; }
    public Map<Long, BigDecimal> getAmounts() { return amounts; }
    public String getVideoFileName() { return videoFileName; }
    public byte[] getVideoBytes() { return videoBytes; }
}
