package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.earlySettle;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.IFundConfigRepayChecks;
import cn.caijiajia.fundcore.util.DateUtils;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/20
 * 提前结清还款校验
 */
@Service
public class FundConfigSettleRepayCheckService implements IFundConfigRepayChecks {

    @Autowired
    private List<ISettleRepayCheck> iSettleRepayChecks;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 1.包含最后一期还款
     * 2.当前时间 <= 首期应还日
     * 3.当前时间 < 最后一期还款日
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        StagePlan lastStagePlan = curRepayPlan.get(curRepayPlan.size() - 1);
        return lastStagePlan.getStageNo().equals(lastStagePlan.getTotalStage()) &&
                DateUtils.compareDate(new Date(), curRepayPlan.get(0).getRepayDate()) <= 0 &&
                DateUtils.compareDate(new Date(), lastStagePlan.getRepayDate()) < 0;
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iSettleRepayChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductEarlySettleCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.EARLY_SETTLE;
    }


}
