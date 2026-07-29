package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.multiRepayAdvance;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayMultiCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huangshimin
 * @date 2024/2/20
 * 多期还款校验
 */
public interface IMultiRepayAdvanceCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    enum MultiRepayAdvanceSceneType {
        MULTI_REPAY_NOT_CONTAIN_EXCEED(1, "提前还多期"),

        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayMultiCheckModule fundDeductEarlyRepayMultiCheckModule);

    MultiRepayAdvanceSceneType scene();
}
