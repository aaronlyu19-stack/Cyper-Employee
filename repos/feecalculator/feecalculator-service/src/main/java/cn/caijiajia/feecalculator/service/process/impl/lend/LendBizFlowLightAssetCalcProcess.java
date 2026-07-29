package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bankgateway.common.bo.AmcTrialInfo;
import cn.caijiajia.bankgateway.common.bo.EquityTrialInfo;
import cn.caijiajia.bankgateway.common.bo.NormalTrialInfo;
import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.EquityContractInfo;
import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.LightTrialExtInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialLightAssetBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialLightAssetContext;
import cn.caijiajia.feecalculator.service.process.AbstractLendLightAssetBizFlowService;
import cn.sunline.common.enums.Indicator;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("lendBizFlowLightAssetCalcProcess")
public class LendBizFlowLightAssetCalcProcess extends AbstractLendLightAssetBizFlowService {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public String getName() {
        return BizFlowNodeEnum.lendBizFlowLightAssetCalcProcess.name();
    }

    @Override
    public ProcessResult process(ProcessContext<LoanTrialLightAssetContext> processContext) {

        LoanTrialLightAssetBo loanTrialLightAssetBo = processContext.getRequestParam().getLoanTrialLightAssetBo();

        StageOrderTrialReq stageOrderTrialReq = StageOrderTrialReq.builder()
                .stage(loanTrialLightAssetBo.getTotalStage())
                .amount(loanTrialLightAssetBo.getPrincipal())
                .assetId(loanTrialLightAssetBo.getAssetId())
                .bank(loanTrialLightAssetBo.getBank())
                .uid(loanTrialLightAssetBo.getUid())
                .reqSerial(loanTrialLightAssetBo.getReqSerial())
                .preLoan(LendTrialSceneEnum.PRE_LOAN.name().equals(loanTrialLightAssetBo.getLendTrialScene()))
                .build();
        StageOrderTrialResp stageOrderTrialResp = bankGateWayClient.queryStageOrderTrialInfo(stageOrderTrialReq);
        // 资方返回用户利率
        loanTrialLightAssetBo.setAnnualFeeRate(stageOrderTrialResp.getCustomerIRR());
        // 利率描述
        loanTrialLightAssetBo.setFeeRateDsp(stageOrderTrialResp.getFeeRateDsp());
        // 资产资金模式
        loanTrialLightAssetBo.setLoanFundMode(stageOrderTrialResp.getLoanFundMode());
        // 计算还款计划
        List<TrialPlanLightAssetDetail> lightAssetDetailList = BankGateWayClient.transferTrialPlanLightAssetDetails(stageOrderTrialResp.getStagePlans());
        // 构建常规试算结果
        LightAssetTrialLoanInfo normalTrial = buildNormalLightAssetTrial(stageOrderTrialResp);
        // 构建权益模式试算结果
        LightAssetTrialLoanInfo equityTrial = buildEquityLightAssetTrial(stageOrderTrialResp);
        // 构建AMC试算结果
        LightAssetTrialLoanInfo amcTrial = buildAmcLightAssetTrial(stageOrderTrialResp);

        processContext.addFact("lendTrialScene", loanTrialLightAssetBo.getLendTrialScene());

        processContext.getRequestParam().setLightAssetDetailList(lightAssetDetailList);
        processContext.getRequestParam().setNormalTrial(normalTrial);
        processContext.getRequestParam().setEquityTrial(equityTrial);
        processContext.getRequestParam().setAmcTrial(amcTrial);
        return createSuccessProcessResult();
    }

    private static LightAssetTrialLoanInfo buildEquityLightAssetTrial(StageOrderTrialResp stageOrderTrialResp) {
        LightAssetTrialLoanInfo equityTrial = null;
        EquityTrialInfo equityTrialInfo = stageOrderTrialResp.getEquityTrialInfo();
        if (equityTrialInfo != null && equityTrialInfo.isEquitySelected()) {
            List<TrialPlanLightAssetDetail> equityPlans = BankGateWayClient.transferLightTrialPlan(equityTrialInfo.getStagePlanInfoList());
            LightTrialExtInfo lightTrialExtInfo = buildEquityExtInfo(equityTrialInfo);
            equityTrial = LightAssetTrialLoanInfo.builder()
                    .annualFeeRate(equityTrialInfo.getRatioYear())
                    .equitySelected(equityTrialInfo.isEquitySelected() ? Indicator.Y.name() : Indicator.N.name())
                    .principal(equityTrialInfo.getTotalPrincipal())
                    .totalInterest(equityTrialInfo.getTotalInterest())
                    .totalStage(equityPlans.size())
                    .totalWarrantyFee(equityPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getWarrantyFee())).sum())
                    .totalMerchantFee(equityPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getMerchantFee())).sum())
                    .totalAmcFee(equityPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getAmcFee())).sum())
                    .totalAmount(equityPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getTotalAmount())).sum())
                    .trialStagePlans(equityPlans)
                    .ext(JSONObject.parseObject(JSONObject.toJSONString(lightTrialExtInfo)))
                    .build();
        }
        return equityTrial;
    }

    private static LightAssetTrialLoanInfo buildNormalLightAssetTrial(StageOrderTrialResp stageOrderTrialResp) {
        LightAssetTrialLoanInfo normalTrial = null;
        NormalTrialInfo normalTrialInfo = stageOrderTrialResp.getNormalTrialInfo();
        if (normalTrialInfo != null) {
            List<TrialPlanLightAssetDetail> normalPlans = BankGateWayClient.transferLightTrialPlan(normalTrialInfo.getStagePlanInfoList());
            normalTrial = LightAssetTrialLoanInfo.builder()
                    .annualFeeRate(normalTrialInfo.getRatioYear())
                    .equitySelected(Indicator.N.name())
                    .principal(normalTrialInfo.getTotalPrincipal())
                    .totalInterest(normalTrialInfo.getTotalInterest())
                    .totalStage(normalPlans.size())
                    .totalWarrantyFee(normalPlans.stream().mapToInt(detail-> IntegerUtil.nullToZeroInt(detail.getWarrantyFee())).sum())
                    .totalMerchantFee(normalPlans.stream().mapToInt(detail-> IntegerUtil.nullToZeroInt(detail.getMerchantFee())).sum())
                    .totalAmcFee(normalPlans.stream().mapToInt(detail-> IntegerUtil.nullToZeroInt(detail.getAmcFee())).sum())
                    .totalAmount(normalPlans.stream().mapToInt(detail-> IntegerUtil.nullToZeroInt(detail.getTotalAmount())).sum())
                    .trialStagePlans(normalPlans)
                    .build();
        }
        return normalTrial;
    }

    /**
     * 构建AMC试算结果
     *
     * @param stageOrderTrialResp 轻资产试算响应
     * @return AMC试算结果
     */
    private static LightAssetTrialLoanInfo buildAmcLightAssetTrial(StageOrderTrialResp stageOrderTrialResp) {
        LightAssetTrialLoanInfo amcTrial = null;
        AmcTrialInfo amcTrialInfo = stageOrderTrialResp.getAmcTrialInfo();
        if (amcTrialInfo != null) {
            List<TrialPlanLightAssetDetail> amcPlans = BankGateWayClient.transferLightTrialPlan(amcTrialInfo.getStagePlanInfoList());
            amcTrial = LightAssetTrialLoanInfo.builder()
                    .annualFeeRate(amcTrialInfo.getRatioYear())
                    .equitySelected(Indicator.N.name())
                    .principal(amcTrialInfo.getTotalPrincipal())
                    .totalInterest(amcTrialInfo.getTotalInterest())
                    .totalStage(amcPlans.size())
                    .totalWarrantyFee(amcPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getWarrantyFee())).sum())
                    .totalMerchantFee(amcPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getMerchantFee())).sum())
                    .totalAmcFee(amcPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getAmcFee())).sum())
                    .totalAmount(amcPlans.stream().mapToInt(detail -> IntegerUtil.nullToZeroInt(detail.getTotalAmount())).sum())
                    .trialStagePlans(amcPlans)
                    .build();
        }
        return amcTrial;
    }


    private static LightTrialExtInfo buildEquityExtInfo(EquityTrialInfo equityTrialInfo) {
        List<EquityContractInfo> contractInfoList = CollectionUtils.isEmpty(equityTrialInfo.getContractInfoList()) ? null :
                equityTrialInfo.getContractInfoList().stream()
                        .map(equityContractInfo -> EquityContractInfo.builder()
                                .url(equityContractInfo.getUrl())
                                .contractName(equityContractInfo.getContractName())
                                .build()).collect(Collectors.toList());
        return LightTrialExtInfo.builder()
                .equityAmount(equityTrialInfo.getEquityAmount())
                .equityNumber(equityTrialInfo.getEquityNumber())
                .contractInfoList(contractInfoList)
                .useEquityUrl(equityTrialInfo.getUseEquityUrl())
                .equityParValue(equityTrialInfo.getEquityParValue())
                .equitySupplierFullName(equityTrialInfo.getEquitySupplierFullName())
                .equitySupplierAbbreviation(equityTrialInfo.getEquitySupplierAbbreviation())
                .equitySupplierCustomerServiceLine(equityTrialInfo.getEquitySupplierCustomerServiceLine())
                .build();
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LoanTrialLightAssetContext> processContext, LoanTrialLightAssetContext loanTrialLightAssetContext) {
        return null;
    }

}
