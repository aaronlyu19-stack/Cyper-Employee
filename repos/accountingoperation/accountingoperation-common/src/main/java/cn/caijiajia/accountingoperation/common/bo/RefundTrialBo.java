package cn.caijiajia.accountingoperation.common.bo;

import lombok.*;

/**
 * date 2020/2/14
 * time 下午6:22
 *
 * @author lilongsheng
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RefundTrialBo {
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 结清时间
     */
    private String settleDate;

    /**
     * uid
     */
    private String uid;

    /**
     * 资方
     */
    private String bank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 贯穿
     */
    private String throughInterest;

    /**
     * 非贯穿
     */
    private String notThroughInterest;

    /**
     * 应退金额
     */
    private String shouldRefundAmount;

    /**
     * 创建时间
     */
    private String createdTime;
}
