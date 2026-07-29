package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.IFundConfigRepayChecks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/20
 * 逾期还款校验
 */
@Service
public class FundConfigOverDueRepayChecksService implements IFundConfigRepayChecks {

    @Autowired
    private List<IOverDueRepayCheck> iOverDueRepayChecks;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 只要有一笔逾期，都算逾期
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        return context.getCurRepayPlan().stream().anyMatch(stagePlanService::isOverdue);
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iOverDueRepayChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductOverdueRepayCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.OVERDUE_REPAY;
    }


}
