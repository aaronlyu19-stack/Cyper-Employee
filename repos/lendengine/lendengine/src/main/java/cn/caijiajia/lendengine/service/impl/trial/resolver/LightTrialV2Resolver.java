package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.dto.CreditInfoDto;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.v2.bo.LightAssetTrialLoanInfo;
import cn.caijiajia.feecalculator.common.v2.bo.TrialPlanLightAssetDetail;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialLightReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * @Auther: handian
 * @Date: 2021/8/25 11:09 上午
 * @Description: 轻资产试算V2
 */
@Service
@Slf4j
public class LightTrialV2Resolver extends TrialResolverBase implements ITrialResolver {

    private static String APR = "APR";
    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private EquityService equityService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LIGHT_LEND_SCHEMA_FEE_CALC, contextSourceType = ContextSourceType.METHOD_PARAM)
    public TrialOutput trial(@FlowNodeBizData(type = ContextBizDataType.PROXY) TrialInput input) throws CjjServerException {

        Args.notNull(input, "input");
        Args.notNull(input.getAssetBank(), "assetBank");
        Args.notNull(input.getAssetProductId(), "assetProductId");
        input.validate();
        LoanTrialLightReq lightReq = LoanTrialLightReq.builder()
                .uid(input.getUid())
                .reqSerial(input.getBizSerial())
                .principal(input.getLendAmount())
                .assetId(input.getAssetProductId())
                .bank(input.getAssetBank())
                .lendDate(new Date())
                .totalStage(input.getStage())
                //仅为轻资产预借款时,才需要设置此值。否则为null
                .lendTrialScene(LendTypeCode.isLightPreLoan(input.getLendType()) ? LendTrialSceneEnum.PRE_LOAN.name() : null)
                .build();
        LoanTrialLightAssetResp lightAssetResp;
        try {
            lightAssetResp = loanTrialFeignClient.lightLoanTrial(lightReq);
        } catch (Exception e) {
            //异常直接会在还呗App端展示，封装异常
            if (StringUtils.contains(e.getMessage(), "业务流决策异常中断")) {
                throw new CjjClientException(1008, "试算失败");
            }
            throw e;
        }
        // 试算结果处理：
        //  试算返回三套还款计划：正常、amc、权益，最多两套且正常和amc不会同时出现；
        TrialOutput output;
        LightAssetTrialLoanInfo normalTrialInfo = lightAssetResp.getNormalTrialInfo();
        LightAssetTrialLoanInfo amcTrialInfo = lightAssetResp.getAmcTrialInfo();
        // 如果有amc计划，优化拿amc计划
        if (amcTrialInfo != null) {
            // amc 计划构建
            output = buildTrialOutput(input, amcTrialInfo);
        } else if (normalTrialInfo == null) {
            // 如果正常的没有返回，兜底取最外层的数据
            output = buildTrialOutput(input, lightAssetResp);
        } else {
            // 如果没有amc的，处理正常的
            output = buildTrialOutput(input, normalTrialInfo);
        }
        // 放款模式传参
        output.setLoanFundMode(lightAssetResp.getLoanFundMode());
        // 权益试算结果处理
        LightAssetTrialLoanInfo equityTrialInfo = lightAssetResp.getEquityTrialInfo();
        buildEquityTrialOutput(output, equityTrialInfo, input);
        if (output.isCanUseEquity()) {
            // 支持权益时，构建权益试算结果
            TrialOutput equityTrialOutput = buildTrialOutput(input, equityTrialInfo);
            output.setEquityTrialOutput(equityTrialOutput);
        }
        return output;
    }

    /**
     * 构建权益试算结果
     *
     * @param equityTrialOutput 试算结果
     * @param equityTrialInfo   算费接口权益试算结果
     * @param input
     */
    private void buildEquityTrialOutput(TrialOutput equityTrialOutput, LightAssetTrialLoanInfo equityTrialInfo, TrialInput input) {
        try {
            // 不支持权益
            EquityConf equityConf = equityService.getEquityConf(input.getAssetBank(), input.getUid(), FEE_PACKAGE_PRODUCT_CLASS);
            if (!BooleanUtils.isTrue(input.getSupportEquity()) || equityConf == null || !BooleanUtils.isTrue(equityConf.getIsOpen())) {
                equityTrialOutput.setCanUseEquity(false);
                return;
            }

            // 权益分期计划缺失或扩展信息缺失
            if (equityTrialInfo == null || CollectionUtils.isEmpty(equityTrialInfo.getTrialStagePlans()) || ObjectUtils.isEmpty(equityTrialInfo.getExt())) {
                equityTrialOutput.setCanUseEquity(false);
                return;
            }
            // 权益信息缺失
            String equitySelected = equityTrialInfo.getEquitySelected();
            Integer equityAmount = equityTrialInfo.getExt().getInteger("equityAmount");
            String useEquityUrl = equityTrialInfo.getExt().getString("useEquityUrl");
            JSONArray contractInfoList = equityTrialInfo.getExt().getJSONArray("contractInfoList");
            if (!StringUtils.equals("Y", equitySelected) || ObjectUtils.isEmpty(contractInfoList)
                    || ObjectUtils.isEmpty(equityAmount) || StringUtils.isBlank(useEquityUrl)) {
                equityTrialOutput.setCanUseEquity(false);
                return;
            }
            // 设置权益信息
            equityTrialOutput.setCanUseEquity(true);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("试算结果权益计划处理异常", equityTrialInfo, equityTrialOutput));
            equityTrialOutput.setCanUseEquity(false);
        }
    }

    /**
     * 构建试算结果
     *
     * @param input             试算输入
     * @param lightAssetResp    算费接口试算结果
     * @return      试算结果
     */
    @Deprecated
    private TrialOutput buildTrialOutput(TrialInput input, LoanTrialLightAssetResp lightAssetResp) {
        TrialOutput output = new TrialOutput();
        output.setRewardAmount(input.getRewardAmount());
        List<StagePlanDom> planInfos = new ArrayList<>();
        for (TrialPlanLightAssetDetail trialStagePlan : lightAssetResp.getTrialStagePlans()) {
            planInfos.add(StagePlanDom.builder()
                    .repayAmount(trialStagePlan.getTotalAmount())
                    .lendAmount(trialStagePlan.getPrincipal())
                    .fee(trialStagePlan.getInterest())
                    .preferential(0)
                    .warrantyFee(Optional.ofNullable(trialStagePlan.getWarrantyFee()).orElse(0))
                    .repayDate(trialStagePlan.getRepaymentDate())
                    .repayDateStr(LendengineCommonUtils.getDateStr(trialStagePlan.getRepaymentDate(), "yyyy.MM.dd"))
                    .cutInterestAmount(Optional.ofNullable(trialStagePlan.getCutInterestRates()).orElse(0))
                    .merchantFee(Optional.ofNullable(trialStagePlan.getMerchantFee()).orElse(0))
                    .build());
        }
        output.setStagePlans(planInfos);
        output.setTotalCutInterestAmount(lightAssetResp.getTotalCutInterestRates());
        output.setTotalMerchantFee(lightAssetResp.getTotalMerchantFee());

        //取年化利率
        setAnnualYearRate(planInfos, output, input);
        //资方年化利率
        output.setCustomerIRR(lightAssetResp.getAnnualFeeRate() == null ? null : lightAssetResp.getAnnualFeeRate().setScale(10, BigDecimal.ROUND_HALF_UP));
        output.setCustomerIRRPreposition(calIRRPreposition(lightAssetResp.getAnnualFeeRate()));
        //读取资金配置中心利率展示是IRR还是APR
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(input.getAssetBank(), input.getAssetProductId());
        String feeRateCaliber = Optional.ofNullable(lendConfig).map(c -> c.getFundBasicConfigModule().getRateCaliber()).orElse(null);
        if (APR.equals(feeRateCaliber) && !ObjectUtils.isEmpty(lightAssetResp.getAnnualFeeRate())) {
            output.setCustomerIRR(FunctionTools.irrToAPR(lightAssetResp.getAnnualFeeRate(), input.getStage()).setScale(10, BigDecimal.ROUND_HALF_UP));
            output.setCustomerIRRPreposition(calIRRPreposition(FunctionTools.irrToAPR(lightAssetResp.getAnnualFeeRate(), input.getStage())));
            log.info("轻资产试算原始费率 {}, 转换后为 {}", lightAssetResp.getAnnualFeeRate(), output.getCustomerIRR());
        }
        output.setFeeRateDsp(feeRateDsp(lightAssetResp.getFeeRateDsp(), input.getUid(),
                BankEnum.valueOf(input.getAssetBank()), input.getAssetProductId()));
        output.aggTotal();
        return output;
    }

    /**
     * 构建试算结果
     *
     * @param input             试算输入
     * @param trialLoanInfo    算费接口试算结果
     * @return      试算结果
     */
    private TrialOutput buildTrialOutput(TrialInput input, LightAssetTrialLoanInfo trialLoanInfo) {
        if (trialLoanInfo == null) {
            return null;
        }
        TrialOutput output = new TrialOutput();
        output.setRewardAmount(input.getRewardAmount());
        List<StagePlanDom> planInfos = new ArrayList<>();
        for (TrialPlanLightAssetDetail trialStagePlan : trialLoanInfo.getTrialStagePlans()) {
            StagePlanDom stagePlan = StagePlanDom.builder()
                    .repayAmount(trialStagePlan.getTotalAmount())
                    .lendAmount(trialStagePlan.getPrincipal())
                    .fee(trialStagePlan.getInterest())
                    .preferential(0)
                    .warrantyFee(Optional.ofNullable(trialStagePlan.getWarrantyFee()).orElse(0))
                    .repayDate(trialStagePlan.getRepaymentDate())
                    .repayDateStr(LendengineCommonUtils.getDateStr(trialStagePlan.getRepaymentDate(), "yyyy.MM.dd"))
                    .cutInterestAmount(Optional.ofNullable(trialStagePlan.getCutInterestRates()).orElse(0))
                    .merchantFee(Optional.ofNullable(trialStagePlan.getMerchantFee()).orElse(0))
                    .build();
            // 如果存在amc费率，则取amc费率
            stagePlan.setAmcFee(Optional.ofNullable(trialStagePlan.getAmcFee()).orElse(0));
            stagePlan.setOriginalAmcFee(Optional.ofNullable(trialStagePlan.getAmcFee()).orElse(0));
            stagePlan.setCouponAmcFee(0);
            planInfos.add(stagePlan);
        }
        output.setTotalAmc(trialLoanInfo.getTotalAmcFee());
        output.setStagePlans(planInfos);
        output.setTotalCutInterestAmount(trialLoanInfo.getTotalCutInterestRates());
        output.setTotalMerchantFee(trialLoanInfo.getTotalMerchantFee());
        // 扩展信息赋值
        output.setExtendInfos(trialLoanInfo.getExt());

        //取年化利率
        setAnnualYearRate(planInfos, output, input);
        //资方年化利率
        output.setCustomerIRR(trialLoanInfo.getAnnualFeeRate() == null ? null : trialLoanInfo.getAnnualFeeRate().setScale(10, BigDecimal.ROUND_HALF_UP));
        output.setCustomerIRRPreposition(calIRRPreposition(trialLoanInfo.getAnnualFeeRate()));
        //读取资金配置中心利率展示是IRR还是APR
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(input.getAssetBank(), input.getAssetProductId());
        String feeRateCaliber = Optional.ofNullable(lendConfig).map(c -> c.getFundBasicConfigModule().getRateCaliber()).orElse(null);
        if (APR.equals(feeRateCaliber) && !ObjectUtils.isEmpty(trialLoanInfo.getAnnualFeeRate())) {
            output.setCustomerIRR(FunctionTools.irrToAPR(trialLoanInfo.getAnnualFeeRate(), input.getStage()).setScale(10, BigDecimal.ROUND_HALF_UP));
            output.setCustomerIRRPreposition(calIRRPreposition(FunctionTools.irrToAPR(trialLoanInfo.getAnnualFeeRate(), input.getStage())));
            log.info("轻资产试算原始费率 {}, 转换后为 {}", trialLoanInfo.getAnnualFeeRate(), output.getCustomerIRR());
        }
        output.aggTotal();
        return output;
    }

    /**
     * 利率描述
     *
     * @param feeRateDsp
     * @param uid
     * @param bank
     * @param assetId
     * @return
     */
    private String feeRateDsp(String feeRateDsp, String uid, BankEnum bank, String assetId) {
        if (StringUtils.isNotBlank(feeRateDsp)) {
            return feeRateDsp;
        }
        CreditInfoMsg creditInfoMsg = bankGatewayProxyService.queryCreditInfo(CreditInfoDto.builder()
                .uid(uid)
                .channel(bank.toString())
                .assetId(assetId)
                .build());
        if (creditInfoMsg != null && StringUtils.isNotEmpty(creditInfoMsg.getCreditStatus()) && CreditStatusEnum.UNCREATED.toString().equals(creditInfoMsg.getCreditStatus())) {
            return configs.getBocConfigs().getUncreatedTrialTips();
        }
        return null;
    }

}
