package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingSupportBank;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class TrustRepayPlanHandler extends FetchLocalRepayPlanHandler{

    @Override
    protected List<RepayPlanStoreResult.RepayPlan> stagePlan2AssetPlan(List<StagePlan> stagePlanList, ClearingQueryAssetPlanContext context) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return null;
        }
        List<RepayPlanStoreResult.RepayPlan> repayPlans = super.stagePlan2AssetPlan(stagePlanList, context);
        Optional.ofNullable(context.getRepayReq()).ifPresent(req -> {
                    List<RepayReq.StagePlanBo> stagePlans = req.getStagePlans();
                    if (CollectionUtils.isEmpty(stagePlans)) {
                        return;
                    }
                    RepayReq.StagePlanBo stagePlanBo = stagePlans.stream().findFirst().get();
                    repayPlans.stream().filter(repayPlan -> repayPlan.getStageNo().intValue() == stagePlanBo.getStage().intValue()).findFirst().ifPresent( repayPlan -> {
                        repayPlan.setBreachEarlySettle(Optional.ofNullable(req.getEarlySettleDamages()).orElse(0));
                    });
                }
        );

        return repayPlans;
    }

    @Override
    public List<String> supportBanks() {
        return Arrays.asList(BankEnum.SDICTKTRUST.name(),BankEnum.SHTRUST.name(),BankEnum.XZTRUST.name(),BankEnum.ZRTRUST.name());
    }

    @Override
    public int handlerOrder() {
        return 1;
    }


}
