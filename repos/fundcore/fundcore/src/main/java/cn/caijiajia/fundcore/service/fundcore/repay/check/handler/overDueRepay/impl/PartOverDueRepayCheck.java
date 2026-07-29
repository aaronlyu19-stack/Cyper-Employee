package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductOverdueRepayCheckModule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.RepayCheckContext;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayPlanMode;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.overDueRepay.IOverDueRepayCheck;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2024/2/26.
 * <p>
 * 资方是否支持：逾期部分金额提交还款，一般助贷类资方默认配置“不支持”，资金侧hold账到整期结清推送。信托类、分润类、轻资产资方以实际情况为准。
 */
@Service
public class PartOverDueRepayCheck implements IOverDueRepayCheck {


    @Override
    public void repayCheck(RepayTransBo repayTransBo, RepayCheckContext context, FundDeductOverdueRepayCheckModule fundDeductOverdueRepayCheckModule) {
        // 轻资产跳过部分还款校验
        if (Objects.equals("lightAsset", context.getAssetsAttribute())) {
            return;
        }

        int dueRepayTotal = context.getCurRepayPlan().stream().mapToInt(StagePlan::getTotalAmount).sum();
        List<StagePlan> stagePlans = context.getCurRepayPlan();
        // 如果是结清，就不判断部分还款，直接跳过即可
        boolean isSettle = stagePlans.size() > 1 && stagePlans.get(stagePlans.size() - 1).getStageNo().equals(context.getStageOrder().getTotalStage());
        if (!isSettle && repayTransBo.getRepayReq().getRepayTotal() < dueRepayTotal && BooleanUtils.isFalse(fundDeductOverdueRepayCheckModule.getSupportPartOverdueRepay())) {
            throw CommonExceptionFactory.partOverDueRepayException;
        }

        context.getResultMap().putIfAbsent(OverDueRepaySceneType.PART_OVER_DUR_REPAY.name(), 1);
    }

    @Override
    public OverDueRepaySceneType scene() {
        return OverDueRepaySceneType.PART_OVER_DUR_REPAY;
    }
}
