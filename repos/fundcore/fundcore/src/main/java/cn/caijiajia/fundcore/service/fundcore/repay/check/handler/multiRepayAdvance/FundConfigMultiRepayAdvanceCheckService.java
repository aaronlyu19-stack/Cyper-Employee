package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.multiRepayAdvance;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.domain.StagePlan;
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
 * 多期还款校验
 */
@Service
public class FundConfigMultiRepayAdvanceCheckService implements IFundConfigRepayChecks {

    @Autowired
    private List<IMultiRepayAdvanceCheck> iMultiRepayChecks;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 1.不包含最后一期
     * 2.还款数 > 1
     * 3.属于提前还
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        return !curRepayPlan.get(curRepayPlan.size() - 1).getStageNo().equals(context.getStageOrder().getTotalStage()) &&
                curRepayPlan.size() > 1 && stagePlanService.isRepayAdvance(curRepayPlan.get(0), repayTransBo.getBank());
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iMultiRepayChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductEarlyRepayMultiCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.MULTI_EARLY_REPAY;
    }


}
