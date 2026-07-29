package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.LendOutOfRangeBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.PeriodBo;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

public interface IPreAdSupportService {

    default boolean isAfterAdmission(LendRouteContextV3 context, String bankAsset) {
        return context.getFundInfoV3().getProcessAfterAdmission().contains(bankAsset);
    }

    default boolean isSpecialExclude(LendRouteContextV3 context, String bankAsset) {
        List<String> list;
        if (StringUtils.isNotEmpty(bankAsset) && CollectionUtils.isNotEmpty(list = context.getLendRouteBoV3().getExcludeBanks())) {
            return !list.contains(bankAsset.split("-")[0]);
        }
        return true;
    }


    default boolean isRepayTypeCanSupport(FundConfigLendConfig lendConfig, String productCd) {
        List<String> supportProducts = JSON.parseArray(lendConfig.getFundBasicConfigModule().getFinancialProducts()).toJavaList(String.class);
        return StringUtils.isNotBlank(productCd) && supportProducts.contains(productCd);
    }

    default boolean isCanLend(LendRouteContextV3 context, PeriodBo periodBo, String bankAsset, LinkedHashMap<String, Object> logMap) {
        if (LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3())) {
            return isCanLendPreLend(context, periodBo, bankAsset, logMap);
        }
        PeriodAmountMapping fundBo = getBankLimitConfiguration(context, bankAsset, periodBo.getPeriodCode());
        try {
            if (ObjectUtils.isEmpty(fundBo)) {
                logMap.put(bankAsset, "未找到资方配置");
                return false;
            }
            int fundMin = fundBo.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI;
            int fundMax = fundBo.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
            int minAmt = Math.max(fundMin, periodBo.getLoanAmountLimitMin());
            int maxAmt = Math.min(fundMax, periodBo.getLoanAmountLimitMax());
            int lendAmount = context.getLendRouteBoV3().getLendAmount();
            boolean flag = !(lendAmount > maxAmt || lendAmount < minAmt);
            if (!flag) {
                LinkedHashMap<String, String> map = new LinkedHashMap<>();
                map.put("客群", periodBo.getLoanAmountLimitMin() + "-" + periodBo.getLoanAmountLimitMax());
                map.put("资方", fundMin + "-" + fundMax);
                logMap.put("借款金额过滤", map);
                // REQ-26756重资产借款路由匹配专项,代表有资方因为借款金额不在撮合范围内而被过滤
                dealLendOutOfRange(context, maxAmt, logMap);
            }
            return flag;
        } catch (Exception e) {
            logMap.put("借款金额异常", e.getMessage());
            return false;
        }
    }

    /**
     * 处理超出范围的贷款路由
     *
     * @param context 路由上下文
     * @param maxAmt  最大可用金额
     * @param logMap  日志映射
     */
    default void dealLendOutOfRange(LendRouteContextV3 context, int maxAmt, LinkedHashMap<String, Object> logMap) {
        try {
            logMap.put("lendHeavyOutOfRange", true);
            // 灰度
            if (BooleanUtils.isNotTrue(context.getLendRouteBoV3().getLimitLessGrayFlag())) {
                logMap.put("lendOutOfRangeGray", false);
                return;
            }
            // 如果不满足金额二次路由标志
            if (BooleanUtils.isNotTrue(context.getLendRouteBoV3().getAmountOverSecondReRouteFlag())) {
                logMap.put("lendOutOfRange", true);
                // 设置超出范围金额标志和最大可用金额
                context.setLendOutOfRangeBo(LendOutOfRangeBo.builder()
                        .outOfRangeAmountFlag(true)
                        .maxAvailableAmount(maxAmt)
                        .build());
            }
        } catch (Exception e) {
            // 将异常信息添加到日志映射中
            logMap.put("处理金额超出范围异常", e.getMessage());
        }
    }

    default boolean isCanLendPreLend(LendRouteContextV3 context, PeriodBo periodBo, String bankAsset, LinkedHashMap<String, Object> logMap) {
        PeriodAmountMapping fundBo = getBankLimitConfiguration(context, bankAsset, periodBo.getPeriodCode());
        try {
            if (ObjectUtils.isEmpty(fundBo)) {
                logMap.put(bankAsset, "未找到资方配置");
                return false;
            }
            int fundMin = fundBo.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI;
            int fundMax = fundBo.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
            int lendAmount = context.getLendRouteBoV3().getLendAmount();
            boolean removed = lendAmount > fundMax || lendAmount < fundMin;
            if (removed) {
                LinkedHashMap<String, String> map = new LinkedHashMap<>();
                map.put("资方", fundMin + "-" + fundMax);
                logMap.put("借款金额过滤", map);
            }
            return !removed;
        } catch (Exception e) {
            logMap.put("借款金额异常", e.getMessage());
            return false;
        }
    }

    default PeriodAmountMapping getBankLimitConfiguration(LendRouteContextV3 context, String bankAsset, Integer stage) {
        FundConfigLendConfig lendConfig = getLendConfig(context.getLendRouteBoV3().getLendApplyBizSerial(), bankAsset);
        if (org.springframework.util.CollectionUtils.isEmpty(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping())) {
            return null;
        }
        Optional<PeriodAmountMapping> optionalPeriodAmountMapping = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream()
                .filter(periodAmountMapping -> periodAmountMapping.getPeriod().equals(stage))
                .findFirst();
        return optionalPeriodAmountMapping.orElse(null);
    }

    /**
     * @param lendApplyBizSerial 在借款流程中，需要与流程本身绑定
     */
    FundConfigLendConfig getLendConfig(String lendApplyBizSerial, String bankKey);

    default LinkedHashMap<String, Object> buildLogMap(LendRouteContextV3 context, String repayType, Integer stage, String type) {
        String repay_stage = type + "-" + repayType + "-" + stage;
        LinkedHashMap<String, LinkedHashMap<String, Object>> logMap = context.getFundInfoV3().getFilterLogicLog();
        if (org.springframework.util.CollectionUtils.isEmpty(logMap)) {
            logMap = new LinkedHashMap<>();
            context.getFundInfoV3().setFilterLogicLog(logMap);
        }
        LinkedHashMap<String, Object> detailMap = logMap.get(repay_stage);
        if (org.springframework.util.CollectionUtils.isEmpty(detailMap)) {
            detailMap = new LinkedHashMap<>();
            logMap.put(repay_stage, detailMap);
        }
        return detailMap;
    }

    default List<String> recordLendRuleWarn(LendRouteContextV3 context) {
        List<String> warnLendRuleList = Optional.ofNullable(context.getFundInfoV3().getWithOutLendRules()).orElse(new ArrayList<>());
        if (CollectionUtils.isEmpty(warnLendRuleList)) {
            context.getFundInfoV3().setWithOutLendRules(warnLendRuleList);
        }
        return warnLendRuleList;
    }
}
