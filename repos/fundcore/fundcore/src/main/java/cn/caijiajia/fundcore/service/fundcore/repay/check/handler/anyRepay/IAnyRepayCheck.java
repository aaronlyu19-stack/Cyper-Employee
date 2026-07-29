package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.anyRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductFlexibleRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 *
 * 灵活还款校验
 *
 */
public interface IAnyRepayCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum AnyRepaySceneType {
        FLEXIBLE_REPAY_REMAIN_PRINCIPAL_MIN_AMOUNT(1, "灵活还款-剩余本金最小金额要求"),
        FLEXIBLE_REPAY_MIN_AMOUNT(2, "灵活还款-还款最小金额要求"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductFlexibleRepayCheckModule fundDeductFlexibleRepayCheckModule);

    AnyRepaySceneType scene();
}
