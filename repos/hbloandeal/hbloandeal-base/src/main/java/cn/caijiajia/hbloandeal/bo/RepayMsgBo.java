package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.math.BigDecimal;

/**
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayMsgBo {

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

    private String isOffline;

    private String failCause;

    /** 提前结清减免金额*/
    private BigDecimal earlySettleDeductAmount;

    /**
     * 订单渠道来源
     */
    private String channel;

}
