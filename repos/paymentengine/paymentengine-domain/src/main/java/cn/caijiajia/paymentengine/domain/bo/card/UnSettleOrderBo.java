package cn.caijiajia.paymentengine.domain.bo.card;

import lombok.*;

/**
 * 订单明细
 *
 * @author: wuqingwu
 * @create: 2024/12/19 17:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnSettleOrderBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 资金方
     */
    private String assetBank;

    /**
     * 资金包
     */
    private String assetId;
    /**
     * 分期状态
     */
    private String planStatus;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 业务类型
     */
    private String businessType;
}

