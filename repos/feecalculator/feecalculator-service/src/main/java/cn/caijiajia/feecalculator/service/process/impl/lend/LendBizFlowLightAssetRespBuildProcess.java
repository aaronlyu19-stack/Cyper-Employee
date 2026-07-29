package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.process.AbstractLendLightAssetBizFlowService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service("lendBizFlowLightAssetRespBuildProcess")
public class LendBizFlowLightAssetRespBuildProcess extends AbstractLendLightAssetBizFlowService {
    @Override
    public String getName() {
        return BizFlowNodeEnum.lendBizFlowLightAssetRespBuildProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialLightAssetContext> processContext) {

        LoanTrialLightAssetContext context = processContext.getRequestParam();
        List<TrialPlanLightAssetDetail> lightAssetDetails = context.getLightAssetDetailList();
        LoanTrialLightAssetBo loanTrialBo = context.getLoanTrialLightAssetBo();

        LoanTrialLightAssetResp loanTrialLightAssetResp = buildLoanTrialResp(loanTrialBo, lightAssetDetails);
        loanTrialLightAssetResp.setNormalTrialInfo(context.getNormalTrial());
        loanTrialLightAssetResp.setEquityTrialInfo(context.getEquityTrial());
        loanTrialLightAssetResp.setAmcTrialInfo(context.getAmcTrial());
        processContext.getRequestParam().setLoanTrialLightAssetResp(loanTrialLightAssetResp);

        return createSuccessProcessResult();
    }

    private LoanTrialLightAssetResp buildLoanTrialResp(LoanTrialLightAssetBo loanTrialBo, List<TrialPlanLightAssetDetail> trialStagePlansAndAdjust) {
        LoanTrialLightAssetResp loanTrialResp = new LoanTrialLightAssetResp();

        BeanCopyUtil.copy(loanTrialBo, loanTrialResp);
        loanTrialResp.setTotalAmount(trialStagePlansAndAdjust.stream().mapToInt(TrialPlanLightAssetDetail::getTotalAmount).sum());
        loanTrialResp.setPrincipal(trialStagePlansAndAdjust.stream().mapToInt(TrialPlanLightAssetDetail::getPrincipal).sum());
        loanTrialResp.setTotalInterest(trialStagePlansAndAdjust.stream().mapToInt(TrialPlanLightAssetDetail::getInterest).sum());
        loanTrialResp.setTotalWarrantyFee(trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getWarrantyFee())).sum());
        loanTrialResp.setTotalMerchantFee(trialStagePlansAndAdjust.stream().mapToInt(trialStagePlan -> IntegerUtil.nullToZeroInt(trialStagePlan.getMerchantFee())).sum());
        loanTrialResp.setTrialStagePlans(trialStagePlansAndAdjust);
        trialStagePlansAndAdjust.forEach(e-> e.setCutInterestRates(Objects.isNull(e.getCutInterestRates())?0:e.getCutInterestRates()));
        loanTrialResp.setTotalCutInterestRates(trialStagePlansAndAdjust.stream().mapToInt(TrialPlanLightAssetDetail::getCutInterestRates).sum());
        return loanTrialResp;
    }
}
