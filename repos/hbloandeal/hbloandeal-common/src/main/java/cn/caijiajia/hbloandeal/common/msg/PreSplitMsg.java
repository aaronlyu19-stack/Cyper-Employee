package cn.caijiajia.hbloandeal.common.msg;

import lombok.*;

/**
 * Created by roderickWang on 5/19/17.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSplitMsg {
    private Integer repayAmount;
    private String splitCount;
    private String splitDetail;
    private String cardNo;
    private String bankName;
    private String trigger;
    private String uid;
}
