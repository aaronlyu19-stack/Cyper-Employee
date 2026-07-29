package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huangshimin
 * @date 2024/2/20
 * 逾期还款校验
 */
public interface IOverDueRepayCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum OverDueRepaySceneType {
        OVER_DUE_EARLY_SETTLE_REPAY_IN_ONE(7, "逾期提前结清一笔还"),
        OVER_DUE_REPAY(8, "逾期还款（单期）"),
        MULTI_OVER_DUE_REPAY_IN_ONE(9, "逾期多期一笔还"),
        OVER_DUE_NORMAL_REPAY_IN_ONE(10, "逾期非逾期一笔还"),
        PART_OVER_DUR_REPAY(12, "逾期部分还款"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule);

    OverDueRepaySceneType scene();
}
