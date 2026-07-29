package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductNormalRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 * 正常还款校验
 *
 */
public interface INormalRepayCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum NormalRepaySceneType {
        REPAY_ON_BILLING_DATE(1, "账单日还款（单期）"),
        PART_REPAY_ON_BILLING_DATE(3, "账单日部分还款"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductNormalRepayCheckModule fundDeductNormalRepayCheckModule);

    NormalRepaySceneType scene();
}
