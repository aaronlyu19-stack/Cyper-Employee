package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.normalRepay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.repay.RepayCheckSceneTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.IFundConfigRepayChecks;
import cn.caijiajia.fundcore.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * @author huangshimin
 * @date 2024/2/20
 * <p>
 * 正常还款校验
 */
@Service
public class FundConfigNormalRepayCheckService implements IFundConfigRepayChecks {

    @Autowired
    private List<INormalRepayCheck> iNormalRepayCheckList;

    @Override
    public boolean isEnable(RepayTransBo repayTransBo) {
        return true;
    }

    /**
     * 正常还款 = 还款日还款
     * 1.还款一期
     * 2.还款日 = 当前日期
     *
     * @param repayTransBo
     * @param context
     * @return
     */
    @Override
    public boolean support(RepayTransBo repayTransBo, RepayCheckContext context) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        return curRepayPlan.size() == 1 && DateUtils.compareDate(new Date(), curRepayPlan.get(0).getRepayDate()) == 0;
    }

    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context) {
        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        iNormalRepayCheckList.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, context, fundConfigFundRepayRule.getFundDeductNormalRepayCheckModule()));
    }

    @Override
    public RepayCheckSceneTypeEnum handlerType() {
        return RepayCheckSceneTypeEnum.NORMAL_REPAY;
    }


}
