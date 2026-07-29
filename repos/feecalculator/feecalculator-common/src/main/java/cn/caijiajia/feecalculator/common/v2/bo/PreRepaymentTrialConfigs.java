package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import lombok.*;

/**
 * @author zhangxin
 * @date 2020-05-09 16:09
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreRepaymentTrialConfigs {

    /**
     * 提前结清相关规则
     */
    private RepayTrialConfigsV2 repayTrialConfigsV2;

    /**
     * 资方试算结果
     */
    private RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo;

    /**
     * 产品化配置信息
     */
    private ProductConfigs productConfigs;

    /**
     * 订单bank
     */
    private String bank;

    /**
     * 订单assetId
     */
    private String assetId;


}
