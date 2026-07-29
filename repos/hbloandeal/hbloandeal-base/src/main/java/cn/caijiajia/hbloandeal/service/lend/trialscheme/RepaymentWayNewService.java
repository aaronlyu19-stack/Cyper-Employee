package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.RepaymentWayBo;
import cn.caijiajia.hbloandeal.common.enums.RepaymentMethodEnum;
import cn.caijiajia.hbloandeal.common.msg.BeyondMaxFeeRateMsg;
import cn.caijiajia.hbloandeal.common.msg.CalcuAnnualRateFailMsg;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.RepaymentWayConfig;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipBo;
import cn.caijiajia.hbloandeal.configuration.TrailAnnualRateTipNewBo;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.delegator.EfuelFeignClient;
import cn.caijiajia.hbloandeal.lend.req.TrialSchemeReq;
import cn.caijiajia.hbloandeal.producer.HbLoanDealProducer;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.magicquery.MagicQueryInvokeService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class RepaymentWayNewService {
    @Autowired
    private Configs configs;

    @Autowired
    private PreLoanConfigService preLoanConfigService;

    @Autowired
    private EfuelFeignClient efuelFeignClient;

    @Autowired
    private MagicQueryInvokeService magicQueryInvokeService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private HbLoanDealProducer hbLoanDealProducer;

    private static final String DEFAULT_KEY = "default";

    private static final String REPAY_ANY_KEY = "REPAY_ANY";

    private static final String TAG_IDENTIFIER_TYPE = "UID";

    private static final DecimalFormat ANNUAL_DF = new DecimalFormat("0.00%");

    private static final DecimalFormat DAY_DF = new DecimalFormat("0.000%");

    private static final BigDecimal MAX_FEE_RATE = new BigDecimal("0.3599");

    private static final String DEFAULT_REPAY_STAGE_TIPS = "<font size=12 color='9A9DA0'>每期固定金额,提前还款须结清剩余费用</font>";

    private static final String DEFAULT_REPAY_ANY_TIPS = "<font size=12 color='9A9DA0'>提前结清，按日计息</font>";

    private static final String DEFAULT_LOCATION = "IN_RIGHT";

    private static final String INTERVAL_SYMBOL= "|";


    /**
     * 组装息费说明标题&desc&tips
     * @param repayTip
     * @return
     */
    public RepaymentWayBo buildRepaymentWayInfo(String repayTip){
        RepaymentWayBo repaymentWayBo = new RepaymentWayBo();
        if(repayTip.contains(INTERVAL_SYMBOL)){
            String title = repayTip.substring(StringUtils.ordinalIndexOf(repayTip,INTERVAL_SYMBOL,1)+1,StringUtils.ordinalIndexOf(repayTip,INTERVAL_SYMBOL,2));
            repaymentWayBo.setInterestRateTitle(title);
            String desc = repayTip.substring(StringUtils.ordinalIndexOf(repayTip,INTERVAL_SYMBOL,2)+1,repayTip.length());
            repaymentWayBo.setInterestRateDesc(desc);
            repayTip = repayTip.substring(0,StringUtils.ordinalIndexOf(repayTip,INTERVAL_SYMBOL,1));
            repaymentWayBo.setTips(repayTip);
        }else {
            repaymentWayBo.setTips(repayTip);
        }
        return repaymentWayBo;
    }

    public String getRepayAnyTips(TrailAnnualRateTipNewBo annualRateTipBo,String assetBank,BigDecimal customerIRR, BigDecimal lendRateIRR){
        String repayAnyTips = getRepaymentWayTipsNew(annualRateTipBo,assetBank, RepaymentWay.REPAY_ANY.name());
        BigDecimal anyFeeRate;
        if (lendRateIRR != null) {
            anyFeeRate = lendRateIRR.divide(new BigDecimal("36000"), 6, RoundingMode.HALF_UP);
        } else {
            anyFeeRate = customerIRR.divide(new BigDecimal("36000"), 6, RoundingMode.HALF_UP);
        }
        if (anyFeeRate.compareTo(BigDecimal.ZERO) != 0) {
            repayAnyTips = repayAnyTips.replace("#feeRateDsp", RateUtil.formatDailyRate(anyFeeRate));
        }
        return repayAnyTips;

    }

    public String getRepayStageTips(BigDecimal nominalAnnualFeeRate,BigDecimal realAnnualFeeRate,BigDecimal customerIRR,String feeRate,Date firstRepayDate,TrailAnnualRateTipNewBo annualRateTipBo,String businessType,Integer stageNo,String assetBank,String uid){
        //轻资产特殊逻辑
        if (StringUtils.isNotEmpty(assetBank) && assetBankConfigService.isLightAssetBank(assetBank) && customerIRR.compareTo(BigDecimal.ZERO) != 0) {
            nominalAnnualFeeRate = customerIRR;
            realAnnualFeeRate = customerIRR;
        }
        //分期还款话术说明
        String repaymentWayTips = getRepaymentWayTipsNew(annualRateTipBo,assetBank, RepaymentWay.REPAY_BY_STAGE_PLAN.name());
        boolean showNominalRate = repaymentWayTips.contains("#nominalAnnualRate") || repaymentWayTips.contains("#nominalDayRate") || repaymentWayTips.contains("#nominalMonthRate");
        boolean showRealRate = repaymentWayTips.contains("#realAnnualRate") || repaymentWayTips.contains("#realDayRate") || repaymentWayTips.contains("#nominalMonthRate");

        //计算年化失败
        boolean calcuAnnualFail = false;
        //超过最大年化35.99%
        boolean moreThanMaxFeeRate = false;
        if (showNominalRate && showRealRate) {
            calcuAnnualFail = nominalAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0 || realAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = nominalAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0 || realAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        } else if (showNominalRate) {
            calcuAnnualFail = nominalAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = nominalAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        } else if (showRealRate) {
            calcuAnnualFail = realAnnualFeeRate.compareTo(BigDecimal.ZERO) == 0;
            moreThanMaxFeeRate = realAnnualFeeRate.compareTo(MAX_FEE_RATE) > 0;
        }

        if (calcuAnnualFail && moreThanMaxFeeRate) {
            sendCalcuAnnualRateFailMsg(uid,assetBank,RepaymentWay.REPAY_BY_STAGE_PLAN.name());
            sendMoreThanMaxAnnualRateMsg(uid,businessType,stageNo);
            repaymentWayTips = DEFAULT_REPAY_STAGE_TIPS;
        } else if (calcuAnnualFail) {
            sendCalcuAnnualRateFailMsg(uid,assetBank,RepaymentWay.REPAY_BY_STAGE_PLAN.name());
            repaymentWayTips = DEFAULT_REPAY_STAGE_TIPS;
        } else if (moreThanMaxFeeRate) {
            sendMoreThanMaxAnnualRateMsg(uid,businessType,stageNo);
            Map<String, String> repaymentWayTipConfig = configs.getRepaymentWayTipConfig();
            if (MapUtils.isNotEmpty(repaymentWayTipConfig) && StringUtils.isNotEmpty(feeRate)) {
                String monthFeeRate = ANNUAL_DF.format(new BigDecimal(feeRate));
                repaymentWayTips = StringUtils.isNotEmpty(repaymentWayTipConfig.get(assetBank)) ? repaymentWayTipConfig.get(assetBank) : repaymentWayTipConfig.get(DEFAULT_KEY);
                repaymentWayTips = String.format(repaymentWayTips, monthFeeRate);
            } else {
                repaymentWayTips = DEFAULT_REPAY_STAGE_TIPS;
            }
        } else {
            //计算月利率与日利率
            String nominalAnnualRate = ANNUAL_DF.format(nominalAnnualFeeRate);
            String nominalDayRate = DAY_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(360), 5, BigDecimal.ROUND_HALF_UP));
            String nominalMonthRate = DAY_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(12), 5, BigDecimal.ROUND_HALF_UP));
            String realAnnualRate = ANNUAL_DF.format(realAnnualFeeRate);
            String realDayRate = DAY_DF.format(realAnnualFeeRate.divide(new BigDecimal(360), 5, BigDecimal.ROUND_HALF_UP));
            String realMonthRate = DAY_DF.format(realAnnualFeeRate.divide(new BigDecimal(12), 5, BigDecimal.ROUND_HALF_UP));
            //新增期费率
            String stageRate = "";
            if (null != stageNo){
                stageRate  = ANNUAL_DF.format(nominalAnnualFeeRate.divide(new BigDecimal(stageNo), 5, BigDecimal.ROUND_HALF_UP));
            }
            repaymentWayTips = repaymentWayTips.replace("#firstRepayDate", DateUtil.convert2Str(firstRepayDate, DateUtil.MD))
                    .replace("#nominalAnnualRate", nominalAnnualRate)
                    .replace("#nominalMonthRate", nominalMonthRate)
                    .replace("#nominalDayRate", nominalDayRate)
                    .replace("#realAnnualRate", realAnnualRate)
                    .replace("#realMonthRate", realMonthRate)
                    .replace("#realDayRate", realDayRate)
                    .replace("#stageRate",stageRate);
        }
        return repaymentWayTips;
    }

    private String getRepaymentWayTipsNew(TrailAnnualRateTipNewBo annualRateTipNewBo,String assetBank, String repayWayType){
        String defaultRepaymentWayTips = DEFAULT_REPAY_STAGE_TIPS;
        boolean repayAny = RepaymentWay.REPAY_ANY.name().equals(repayWayType) || RepaymentMethodEnum.ANY_REPAY.name().equals(repayWayType);
        if (repayAny) {
            defaultRepaymentWayTips = DEFAULT_REPAY_ANY_TIPS;
        }
        if (annualRateTipNewBo == null || MapUtils.isEmpty(annualRateTipNewBo.getTipInfo())) {
            return defaultRepaymentWayTips;
        }
        Map<String,String> tipInfo = annualRateTipNewBo.getTipInfo();
        if (repayAny) {
            return StringUtils.isNotEmpty(tipInfo.get(REPAY_ANY_KEY)) ? tipInfo.get(REPAY_ANY_KEY) : DEFAULT_REPAY_ANY_TIPS;
        }
        //借款全链路灰度
        if (1 == configs.getLendV3Gray()){
            String result = "";
            //对应资方配置不为空，则取对应返回
            if (StringUtils.isNotEmpty(assetBank) && StringUtils.isNotEmpty(tipInfo.get(assetBank)) && ! tipInfo.get(assetBank).contains("notShow")){
                return tipInfo.get(assetBank);
            }
            //对应资方配置的话术为notShow，则不取默认，返口空，直接不展示
            if (StringUtils.isNotEmpty(assetBank) && "notShow".equals(tipInfo.get(assetBank))){
                return result;
            }
            return tipInfo.get(DEFAULT_KEY);
        }else {
            //默认版本对应的话术不为空
            String defaultTips = StringUtils.isNotEmpty(tipInfo.get(DEFAULT_KEY)) ? tipInfo.get(DEFAULT_KEY) : defaultRepaymentWayTips;
            //如果对应资方配置的话术为空，则不取默认不展示
            return StringUtils.isNotEmpty(assetBank) && StringUtils.isNotEmpty(tipInfo.get(assetBank)) ? tipInfo.get(assetBank) : defaultTips;
        }
    }

    /**
     * 年化超过35.99%，发送神策消息
     * @param uid 用户ID
     * @param businessType 业务类型
     * @param stageNo 还款分期
     */
    private void sendMoreThanMaxAnnualRateMsg(String uid,String businessType,Integer stageNo) {
        BeyondMaxFeeRateMsg beyondMaxFeeRateMsg = BeyondMaxFeeRateMsg.builder()
                .stageNo(stageNo)
                .businessType(businessType)
                .uid(uid)
                .build();
        hbLoanDealProducer.sendMoreThanMaxAnnualRateMsg(beyondMaxFeeRateMsg);
    }

    /**
     * 计算年化异常，发送神策消息
     * @param uid 用户ID
     * @param assetBank 资金方
     * @param repaymentWayType 还款方式
     */
    private void sendCalcuAnnualRateFailMsg(String uid,String assetBank,String repaymentWayType) {
        CalcuAnnualRateFailMsg calcuAnnualRateFailMsg = CalcuAnnualRateFailMsg.builder()
                .bank(assetBank)
                .cjjId(ParameterThreadLocal.getCjjId())
                .repaymentWayType(repaymentWayType)
                .uid(uid)
                .build();
        hbLoanDealProducer.sendCalcuAnnualRateFailMsg(calcuAnnualRateFailMsg);
    }
}
