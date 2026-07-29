package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlySettleCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huangshimin
 * @date 2024/2/20
 *
 * 提前结清还款校验
 */
public interface ISettleRepayCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum SettleRepaySceneType {
        /**
         * （提前结清也校验）放款日D+X日可提交提前还款
         */
        EARLY_SETTLE_INTERVAL_DAYS_AFTER_LEND_DATE(1, "（提前结清也校验）放款日D+X日可提交提前还款"),
        SETTLE_ADVANCE(3, "提前结清"),
        EARLY_SETTLE_AFTER_REPAY_ADVANCE(8, "提前还当期后提前结清"),
        EARLY_SETTLE_ON_REPAY_DATE(9, "还款日当天提前结清"),
        EARLY_SETTLE_ON_LAST_PLAN(10, "最后一期提前结清"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlySettleCheckModule fundDeductEarlySettleCheckModule);

    SettleRepaySceneType scene();
}
