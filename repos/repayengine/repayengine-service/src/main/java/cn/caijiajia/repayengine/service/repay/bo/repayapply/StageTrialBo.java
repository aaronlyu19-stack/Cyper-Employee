package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import lombok.*;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageTrialBo {

    /**
     * 提前结清计算规则
     */
    private String earlySettleFeeRule;

    /**
     * 是否提前结清
     */
    private Boolean earlySettle;

    /**
     * 是否单期结清
     */
    private Boolean planSettle;

    /**
     * 资方提前结清收取金额明细
     */

    private RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo;
    

    /** 还款试算配置信息 */
    private RepayTrialConfigsV2 repayTrialConfig;
}
