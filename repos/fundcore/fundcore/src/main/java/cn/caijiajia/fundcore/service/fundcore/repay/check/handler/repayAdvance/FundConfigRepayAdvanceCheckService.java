package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayAdvance;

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
import java.util.Objects;

/**
 * @author huangshimin
 * @date 2024/2/22
 */
@Service
public class FundConfigRepayAdvanceCheckService implements IFundConfigRepayChecks {

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private List<IRepayAdvanceCheck> iRepayAdvanceCheckList;

    /**
     * 1.还款分期数量 = 1
     * 2.最后一期提前还算提前结清
     * 3.当前时间 < 应还日
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        List<StagePlan> stagePlans = context.getCurRepayPlan();
        String bank = repayTransBo.getBank();
        return stagePlans.size() == 1
                && !Objects.equals(stagePlans.get(0).getStageNo(), stagePlans.get(0).getTotalStage())
                && stagePlanService.isRepayAdvance(stagePlans.get(0), bank);
    }

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iRepayAdvanceCheckList.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductEarlyRepayCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.REPAY_ADVANCE;
    }
}
