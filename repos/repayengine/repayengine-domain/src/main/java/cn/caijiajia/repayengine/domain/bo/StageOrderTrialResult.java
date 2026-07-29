package cn.caijiajia.repayengine.domain.bo;

import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import lombok.*;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/1/11 21:43
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderTrialResult {

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 资方
     */
    private String assetBank;
    /**
     * 资产包
     */
    private String assetId;
    /**
     * 资产Key assetBank@assetId
     */
    private String assetKey;
    /**
     * 支付方式
     */
    private PayToolItem payToolItem;
}
