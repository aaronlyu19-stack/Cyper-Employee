package cn.caijiajia.hbloandeal.bo.loan;

import lombok.*;

/**
 * @author shehong
 * @date 2019/6/18
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeamlessModelBo {
    private String bank;
    private Integer channelLimit;
    private String actualCode;
    private String uid;
    private boolean blocked;

    public String getAssetBank(){
        return bank;
    }
}
