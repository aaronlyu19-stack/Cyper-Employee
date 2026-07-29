package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bankgateway.common.req.GetLightAssetRateReq;
import cn.caijiajia.bankgateway.common.resp.GetLightAssetRateResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.process.AbstractLendLightAssetBizFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service("lendBizFlowLightAssetCutInterestProcess")
public class LendBizFlowLightAssetCutInterestProcess extends AbstractLendLightAssetBizFlowService {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendBizFlowLightAssetCutInterestProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialLightAssetContext> processContext) {

        List<TrialPlanLightAssetDetail> trialStagePlans = processContext.getRequestParam().getLightAssetDetailList();
        LoanTrialLightAssetBo loanTrialBo = processContext.getRequestParam().getLoanTrialLightAssetBo();
        GetLightAssetRateResp lightAssetRateResp = bankGateWayClient.getLightAssetRate(GetLightAssetRateReq.builder()
                .bank(loanTrialBo.getBank())
                .uid(loanTrialBo.getUid())
                .build());

        // 用户上次定价
        BigDecimal lastRate = lightAssetRateResp.getPreviousRate() != null ?
                new BigDecimal(lightAssetRateResp.getPreviousRate()) : Constants.HIGHEST_IRR;

        // 每期应收金额
        Integer pmt = FunctionTools.formatBigDecimal2Tnt(
                FunctionTools.calPMT(lastRate, loanTrialBo.getPrincipal(), loanTrialBo.getTotalStage())
        );

        // 计算每期金额变动并赋值
        trialStagePlans.forEach(e -> e.setCutInterestRates(IntegerUtil.subtract(e.getTotalAmount(), pmt)));

        LightAssetTrialLoanInfo normalTrial = processContext.getRequestParam().getNormalTrial();
        if (normalTrial != null) {
            normalTrial.getTrialStagePlans().forEach(e -> e.setCutInterestRates(IntegerUtil.subtract(e.getTotalAmount(), pmt)));
        }
        LightAssetTrialLoanInfo amcTrial = processContext.getRequestParam().getAmcTrial();
        if(amcTrial != null){
            amcTrial.getTrialStagePlans().forEach(e -> e.setCutInterestRates(IntegerUtil.subtract(e.getTotalAmount(), pmt)));
        }

        processContext.getRequestParam().setLightAssetDetailList(trialStagePlans);

        return createSuccessProcessResult();
    }

}
