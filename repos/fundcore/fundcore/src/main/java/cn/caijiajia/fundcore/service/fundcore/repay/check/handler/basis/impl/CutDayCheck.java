package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.basis.IBasisCheck;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2024/3/22.
 * <p>
 * 校验是否已在切扣日之后
 */
@Service
public class CutDayCheck implements IBasisCheck {

    @Autowired
    private StandIncomeHelper standIncomeHelper;


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {
        List<StagePlan> curRepayPlan = context.getCurRepayPlan();
        StageOrder order = context.getStageOrder();
        // 轻资产跳过切扣日校验
        if (Objects.equals("lightAsset", context.getAssetsAttribute())) {
            return;
        }

        FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
        if (standIncomeHelper.checkCutDeductDaysByFundConfig(order, curRepayPlan.get(0), fundConfigFundRepayRule)) {
            throw CommonExceptionFactory.cutDeductDaysException;
        }
    }

    @Override
    public BasisCheckType scene() {
        return BasisCheckType.CUT_DAY_CHECK;
    }
}
