package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackRepaymentMsgBo {

    private String uid;

    private String cardNo;

    private Integer failAmount;

    private Integer successAmount;

    private String bizTypeA;

    private String bizTypeB;

    private String bizTypeC;

    private Integer bizTypeAAvailableLimit;

    private Integer bizTypeBAvailableLimit;

    private Integer bizTypeCAvailableLimit;

    private String totalAvailableLimit;

    private String trigger;

    private String bankName;

    private String transLogId;

    private String guide2PlanWords;

    private Integer orderCount;

    private String failCause;

    private String repayChannel;

    private String planNo;

    private String orderNo;

    private String status;

    /**
     * 订单渠道来源
     */
    private String channel;

}
