package cn.caijiajia.hbloandeal.translog.resp;

import cn.caijiajia.repayfront.common.resp.RepayRuleConfResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author cyt
 * @date 2023/09/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayRuleVO {

    /**
     * 还款规则说明
     */
    private String title;

    /**
     * 资方名称描述
     */
    private String bankNameDesc;

    /**
     * 黑暗期描述
     */
    private String repayDarkDesc;

    /**
     * 黑暗期值
     */
    private List<RepayRuleConfResp.MultiRepayDarkVo> multiRepayDarkVoList;

    /**
     * 还款规则明细
     */
    private String repayRuleDetailTips;

    /**
     * 按期还款标题
     */
    private String repayPlanTitle;

    /**
     * 还款日是否支持还款
     */
    private String expireRepay;

    /**
     * 是否支持还款日前还款
     */
    private String earlyRepay;

    /**
     * 是否支持部分还款
     */
    private String appBeforePartRepayExceed;

    /**
     * 放款后X天内不得还款
     */
    private String repayLimitByRepayPlanDesc;

    /**
     * 提前结清标题
     */
    private String earlySettleTitle;

    /**
     * 支持最后一期提前结清
     */
    private String clearEarlyOnlyLastPlan;

    /**
     * 放款后X天内不得提前结清
     */
    private String repayLimitByEarlySettleDesc;

    /**
     * 提前结清有违约金
     */
    private String containClearEarlyFee;

    /**
     * 固定展示提前结清将收回已享受优惠
     */
    private String earlySettleTips;

    /**
     * 是否展示还款规则入口
     */
    private Boolean isShow;
}
