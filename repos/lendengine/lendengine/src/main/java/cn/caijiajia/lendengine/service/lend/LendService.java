package cn.caijiajia.lendengine.service.lend;

import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.common.bo.LendTrailBo;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.ProductConfigService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.service.trial.ITrialService;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * lendController服务处理类
 * 用以承接lendController中的参数转换，日志打印等逻辑
 *
 * @author: 黄昊
 * @date: 2025/7/7 10:48 AM
 */
@Service
public class LendService {

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private ProductConfigService productConfigService;

    @Autowired
    private ITrialService trialService;

    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 借款试算处理
     *
     * @param req le借款试算请求参数
     * @return 借款试算返回信息
     */
    public LendSchemeTrailResp trialScheme(LendSchemeTrailReq req) {

        // 打印借款试算处理埋点
        lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.LEND_SCHEME, JSON.toJSONString(req));

        // 填充部分借款试算请求参数
        fillReqParam(req);

        // 借款试算请求参数转换
        TrialInput trialInput = convertTrialInput(req);

        // 算费借款试算处理
        long startTime = System.currentTimeMillis();
        TrialOutput output = trialService.trial(trialInput);

        // 借款试算耗时打印
        logMonitorService.trailLog(req.getAssetBank(), startTime);

        // 借款试算结果转换
        return convertLendSchemeTrailResp(output);

    }

    /**
     * 填充部分借款试算请求参数
     *
     * @param req 借款试算请求参数
     */
    private void fillReqParam(LendSchemeTrailReq req) {
        if (!Strings.isNullOrEmpty(req.getProductCd())) {
            req.setBizType(productConfigService.getBizTypeByProductCd(req.getProductCd()));
            req.setProduct(productConfigService.getProductByProductCd(req.getProductCd()));
            req.setBizTypeTag(productConfigService.getTagByProductCd(req.getProductCd(), req.getBizTypeTag()));
        }
    }

    /**
     * 借款试算实现类请求入参转换
     *
     * @param req le借款试算请求参数
     * @return 借款试算实现类请求入参
     */
    private TrialInput convertTrialInput(LendSchemeTrailReq req) {
        TrialInput trialInput = new TrialInput();
        trialInput.setUid(req.getUid());
        trialInput.setLendAmount(req.getLendAmount());
        trialInput.setAssetProductId(req.getAssetProductId());
        trialInput.setAssetBank(req.getAssetBank());
        trialInput.setBizType(BizTypeCode.valueOf(req.getBizType()));

        if (StringUtils.isNotBlank(req.getLendTypeCode())) {
            trialInput.setLendType(EnumUtils.getIfPresent(LendTypeCode.class, req.getLendTypeCode()).orElse(LendTypeCode.LOAN));
        } else {
            trialInput.setLendType(LendTypeCode.LOAN);
        }

        trialInput.setStage(req.getStage());
        trialInput.setCouponId(req.getCouponId());
        trialInput.setBizTypeTag(req.getBizTypeTag());
        trialInput.setTrailReason(req.getTrailReason());
        trialInput.setLendCardId(req.getLendCardId());
        trialInput.setRepayCardId(req.getRepayCardId());
        trialInput.setCalculationMethod(req.getCalculationMethod());
        trialInput.setFeeRate(req.getFeeRate());
        trialInput.setProduct(req.getProduct());
        trialInput.setBizSerial(req.getBizSerial());
        trialInput.setLendSource(LendSourceService.transferToAlias(req.getLendSource()));
        if (StringUtils.isNotBlank(req.getRepayPlanWay())) {
            trialInput.setRepayPlanWay(EnumUtils.getIfPresent(RepayPlanWay.class, req.getRepayPlanWay()).orElse(RepayPlanWay.SELF));
        }
        trialInput.setProductCd(req.getProductCd());
        trialInput.setBizTypeTag(LeBizTypeTagUtils.fixBizTypeTag(trialInput.getBizTypeTag()));
        trialInput.setCycleInterval(req.getCycleInterval());
        trialInput.setCycleType(req.getCycleType());
        trialInput.setHasUsedEquity(req.getHasUsedEquity());
        trialInput.setSupportEquity(req.getSupportEquity());
        trialInput.setCanUseEquity(req.getCanUseEquity());
        return trialInput;
    }

    /**
     * 借款试算返回转换
     *
     * @param output 借款试算实现类输出
     * @return 借款试算接口返回
     */
    private static LendSchemeTrailResp convertLendSchemeTrailResp(TrialOutput output) {
        LendTrailBo trailBo = convertTrailBo(output);
        TrialOutput equityTrialOutput = output.getEquityTrialOutput();
        LendTrailBo equityTrialBo = convertTrailBo(equityTrialOutput);
        LendSchemeTrailResp resp = LendSchemeTrailResp.builder()
                .feeRate(output.getFeeRate())
                .feeType(output.getFeeType())
                .repayPlans(convertRepayPlans(output.getStagePlans()))
                .totalFee(output.getTotalFee())
                .totalLendAmount(output.getTotalLendAmount())
                .totalRepayAmount(output.getTotalRepayAmount())
                .totalWarrantyFee(output.getTotalWarrantyFee())
                .totalAmcFee(output.getTotalAmc())
                .minFeeRate(output.getMinFeeRate())
                .maxFeeRate(output.getMaxFeeRate())
                .minTotalFee(output.getMinTotalFee())
                .maxTotalFee(output.getMaxTotalFee())
                .feeRateDsp(output.getFeeRateDsp())
                .customerIRR(output.getCustomerIRR())
                .customerIRRPreposition(output.getCustomerIRRPreposition())
                .lendRateIRR(output.getLendRateIRR())
                .lendRateIRRPreposition(output.getLendRateIRRPreposition())
                .assetBanks(output.getAssetBanks())
                .nameAnnualFeeRate(output.getNameAnnualFeeRate())
                .realAnnualFeeRate(output.getRealAnnualFeeRate())
                .originFeeRate(output.getOriginRate())
                .applyPrincipal(output.getApplyPrincipal())
                .reducePrincipal(output.getReducePrincipal())
                .discountAmount(output.getDiscountAmount())
                .actualAnnualFeeRate(output.getActualAnnualFeeRate())
                .totalCutInterestAmount(output.getTotalCutInterestAmount())
                .totalCutEquityInterestRates(output.getTotalCutEquityInterestFee())
                .originalFirstStageRepayAmt(output.getOriginalFirstStageRepayAmt())
                .originalRealAnnualFeeRate(output.getOriginalRealAnnualFeeRate())
                .originalActualAnnualFeeRate(output.getOriginalActualAnnualFeeRate())
                .totalMerchantFee(output.getTotalMerchantFee())
                .totalInterest(output.getTotalInterest())
                .capitalIRRPreposition(output.getCapitalIRRPreposition())
                .irrByDay(output.getIrrByDay())
                .lendDays(output.getLendDays())
                .riskPricing(output.getRiskIrr())
                .lendTrailBo(trailBo)
                .equityLendTrailBo(equityTrialBo)
                .canUseEquity(equityTrialOutput != null && output.isCanUseEquity())
                .twentyFourTrialGray(output.getTwentyFourTrialGray())
                .twentyFourTrialRate(output.getTwentyFourTrialRate())
                .tsOriginalRealAnnualFeeRate(output.getTsOriginalRealAnnualFeeRate())
                .totalExtraFee(output.getTotalExtraFee())
                .loanFundMode(output.getLoanFundMode())
                .build();
        return resp;
    }

    /**
     * 构建借款试算返回信息，轻资产权益试算会返回两套试算结果，结构与外层一致
     *
     * @param trialOutput 借款试算结果
     * @return 权益试算返回信息
     */
    private static LendTrailBo convertTrailBo(TrialOutput trialOutput) {
        if (trialOutput == null) {
            return null;
        }
        return LendTrailBo.builder()
                .feeRate(trialOutput.getFeeRate())
                .feeType(trialOutput.getFeeType())
                .repayPlans(convertRepayPlans(trialOutput.getStagePlans()))
                .totalFee(trialOutput.getTotalFee())
                .totalLendAmount(trialOutput.getTotalLendAmount())
                .totalRepayAmount(trialOutput.getTotalRepayAmount())
                .totalWarrantyFee(trialOutput.getTotalWarrantyFee())
                .totalAmcFee(trialOutput.getTotalAmc())
                .minFeeRate(trialOutput.getMinFeeRate())
                .maxFeeRate(trialOutput.getMaxFeeRate())
                .minTotalFee(trialOutput.getMinTotalFee())
                .maxTotalFee(trialOutput.getMaxTotalFee())
                .feeRateDsp(trialOutput.getFeeRateDsp())
                .customerIRR(trialOutput.getCustomerIRR())
                .customerIRRPreposition(trialOutput.getCustomerIRRPreposition())
                .lendRateIRR(trialOutput.getLendRateIRR())
                .lendRateIRRPreposition(trialOutput.getLendRateIRRPreposition())
                .assetBanks(trialOutput.getAssetBanks())
                .nameAnnualFeeRate(trialOutput.getNameAnnualFeeRate())
                .realAnnualFeeRate(trialOutput.getRealAnnualFeeRate())
                .originFeeRate(trialOutput.getOriginRate())
                .applyPrincipal(trialOutput.getApplyPrincipal())
                .reducePrincipal(trialOutput.getReducePrincipal())
                .discountAmount(trialOutput.getDiscountAmount())
                .actualAnnualFeeRate(trialOutput.getActualAnnualFeeRate())
                .totalCutInterestAmount(trialOutput.getTotalCutInterestAmount())
                .totalMerchantFee(trialOutput.getTotalMerchantFee())
                .totalInterest(trialOutput.getTotalInterest())
                .capitalIRRPreposition(trialOutput.getCapitalIRRPreposition())
                .irrByDay(trialOutput.getIrrByDay())
                .lendDays(trialOutput.getLendDays())
                .riskPricing(trialOutput.getRiskIrr())
                .extendInfos(trialOutput.getExtendInfos())
                .tsOriginalRealAnnualFeeRate(trialOutput.getTsOriginalRealAnnualFeeRate())
                .totalExtraFee(trialOutput.getTotalExtraFee())
                .benefitParValue(trialOutput.getBenefitParValue())
                .benefitSupplierFullName(trialOutput.getBenefitSupplierFullName())
                .benefitSupplierCustomerServiceLine(trialOutput.getBenefitSupplierCustomerServiceLine())
                .build();
    }

    /**
     * 还款分期计划转换
     *
     * @param plans 算费返回的还款计划
     * @return le试算返回的还款计划
     */
    private static List<RepayPlanBo> convertRepayPlans(List<StagePlanDom> plans) {
        List<RepayPlanBo> list = new ArrayList<>();
        if (plans == null)
            return list;
        RepayPlanBo bo;
        int idx = 1;
        for (StagePlanDom planInfo : plans) {
            bo = new RepayPlanBo();
            bo.setStageIdx(idx++);
            bo.setPrinciple(planInfo.getLendAmount());
            bo.setRepayAmount(planInfo.getRepayAmount());
            bo.setLendAmount(planInfo.getLendAmount());
            bo.setFee(planInfo.getFee());
            bo.setRepayDate(planInfo.getRepayDate());
            bo.setPreferential(planInfo.getPreferential());
            bo.setWarrantyFee(planInfo.getWarrantyFee());
            bo.setCutInterestAmount(planInfo.getCutInterestAmount());
            bo.setMerchantFee(planInfo.getMerchantFee());
            bo.setCouponFee(planInfo.getCouponFee());
            bo.setCouponWarrantyFee(planInfo.getCouponWarrantyFee());
            bo.setSchdTotRebateInterest(planInfo.getSchdTotRebateInterest());
            bo.setSchdTotRebateWarrantyFee(planInfo.getSchdTotRebateWarrantyFee());
            bo.setOrigSchdGuarFeeIn(planInfo.getOrigSchdGuarFeeIn());
            bo.setSchdTotalGuarFeeIn(planInfo.getSchdTotalGuarFeeIn());
            bo.setCoupGuarFeeIn(planInfo.getCoupGuarFeeIn());
            bo.setAdjGuarFeeIn(planInfo.getAdjGuarFeeIn());
            bo.setOrigSchdGuarFeeOut(planInfo.getOrigSchdGuarFeeOut());
            bo.setSchdTotalGuarFeeOut(planInfo.getSchdTotalGuarFeeOut());
            bo.setCoupGuarFeeOut(planInfo.getCoupGuarFeeOut());
            bo.setAdjGuarFeeOut(planInfo.getAdjGuarFeeOut());
            bo.setAmcFee(planInfo.getAmcFee());
            bo.setOriginalAmcFee(planInfo.getOriginalAmcFee());
            bo.setCouponAmcFee(planInfo.getCouponAmcFee());
            bo.setSchdTotRebateAmcFee(planInfo.getSchdTotRebateAmcFee());
            bo.setAdjustAmcFee(planInfo.getAdjustAmcFee());
            bo.setExtraFee(planInfo.getExtraFee());
            bo.setCouponExtraFee(planInfo.getCouponExtraFee());
            bo.setOriginalExtraFee(planInfo.getOriginalExtraFee());
            list.add(bo);
        }
        return list;
    }
}
