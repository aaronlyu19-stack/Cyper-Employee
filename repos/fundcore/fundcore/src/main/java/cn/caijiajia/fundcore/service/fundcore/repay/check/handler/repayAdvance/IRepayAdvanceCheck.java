package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductEarlyRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 *
 * @author huangshimin
 * @date 2024/2/20
 */
public interface IRepayAdvanceCheck {

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static enum RepayAdvanceSceneType {
        REPAY_ADVANCE(1, "支持提前还款"),
        EARLY_PART_REPAY(9, "提前部分还"),
        REPAY_ADVANCE_LIMIT_DAYS(11, "提前还当期发起时间限制（若配置为5，只能在“应还日”当天,及向前5天内还款）"),
        SKIP_REPAY_ADVANCE(12, "支持跨期提前单期还款"),


        ;
        private int sort;
        private String msg;
    }

    void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductEarlyRepayCheckModule fundDeductEarlyRepayCheckModule);

    RepayAdvanceSceneType scene();

}
