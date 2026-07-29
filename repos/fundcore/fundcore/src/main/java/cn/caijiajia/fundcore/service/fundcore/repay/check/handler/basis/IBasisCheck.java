package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huangshimin
 * @date 2024/2/20
 * <p>
 * 对资状态
 * 切口时间
 * 还款卡
 */
public interface IBasisCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum BasisCheckType {
        FUND_STATUS(1, "对资状态校验"),
        CUT_DAY_CHECK(2, "切扣时间校验"),
        REPAY_CARD_CHECK(3, "还款卡信息校验"),
        DEBT_TRANSFER_CHECK(4, "债转校验"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule);

    BasisCheckType scene();
}
