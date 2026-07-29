package cn.caijiajia.lendengine.service.lend.v3.bizflow.util;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author limingliang
 */
@Slf4j
public class AssetIdFilterUtils {

    private AssetIdFilterUtils() {
    }

    /**
     * @return true: 滤除；false: 通过
     */
    public static boolean filterByStageAndAnnualFeeRate(String bankAssetId, Integer stage, String annualFeeRateStr, FundConfigLendConfig lendRule, Map<String, Object> logDetailMap) {
        if (stage == null || StringUtils.isBlank(annualFeeRateStr)) {
            LELog.warn(log, null, () -> LogPayLoad.of("丘比特路由策略前置过滤分期或年化利率不存在", stage, annualFeeRateStr, bankAssetId));
            return false;
        }

        List<PeriodAmountMapping> periodAmountMappings = lendRule.getFundBasicConfigModule().getPeriodAmountMapping();
        if (CollectionUtils.isEmpty(periodAmountMappings)) {
            logDetailMap.put("资金配置中心不存在指定分期、利率配置", bankAssetId);
            return true;
        }
        Optional<PeriodAmountMapping> optional = periodAmountMappings.stream()
                .filter(mapping -> stage.equals(mapping.getPeriod()))
                .findAny();
        if (!optional.isPresent()) {
            logDetailMap.put("分期不存在", String.format("分期不存在: %s , 年化利率未校验: %s", stage, annualFeeRateStr));
            return true;
        }
        PeriodAmountMapping periodAmountMapping = optional.get();
        if (filterByAnnualFeeRate(bankAssetId, annualFeeRateStr, periodAmountMapping)) {
            logDetailMap.put("年化利率拦截", String.format("分期存在: %s , 年化利率拦截: %s : %s ~ %s", stage, annualFeeRateStr,
                    periodAmountMapping.getMinInterestRate(), periodAmountMapping.getMaxInterestRate()));
            return true;
        }
        return false;
    }

    /**
     * @return true：滤除；false：通过
     */
    private static boolean filterByAnnualFeeRate(String bankAssetId, String annualFeeRateStr, PeriodAmountMapping periodAmountMapping) {
        BigDecimal annualFeeRate = FeeRateAdaptorUtils.convertBigDecimal(annualFeeRateStr);
        BigDecimal maxInterestRate = periodAmountMapping.getMaxInterestRate();
        BigDecimal minInterestRate = periodAmountMapping.getMinInterestRate();
        if (maxInterestRate == null || minInterestRate == null || annualFeeRate == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("丘比特路由策略前置过滤年化利率不存在", annualFeeRateStr, periodAmountMapping, bankAssetId));
            return false;
        }
        return annualFeeRate.compareTo(minInterestRate) < 0 || annualFeeRate.compareTo(maxInterestRate) > 0;
    }

}
