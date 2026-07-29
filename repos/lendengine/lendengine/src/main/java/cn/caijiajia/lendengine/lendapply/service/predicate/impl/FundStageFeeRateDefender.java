package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 资方分期费率校验（重资产、还享花）
 *
 * @author fuxiaofei
 * at 2022/7/22 3:34 下午
 */
@Slf4j
@Service
public class FundStageFeeRateDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    private Configs configs;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        Integer stage = commonInput.getStage();
        String assetId = commonInput.getAssetId();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(commonInput.getBank(), assetId);
        PeriodAmountMapping periodAmountMapping = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().filter(p -> stage.equals(p.getPeriod())).findFirst().get();

        BigDecimal effectiveMaxRate = periodAmountMapping.getMaxInterestRate();

        // 灰度内 + 资方支持权益场景：用 customerRateCap 或 equityRate 兜底替换 maxInterestRate
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.EQUITY_FUND_STAGE_FEE_RATE_GRAY, commonInput.getUid(), configs.getFunGraySwitchNew())
                && BooleanUtils.isTrue(lendConfig.getLendSparklingModule().getSupportBenefits())) {
            BigDecimal customerRateCap = lendConfig.getFundBasicConfigModule().getCustomerRateCap();
            if (customerRateCap != null) {
                effectiveMaxRate = customerRateCap;
            } else {
                // customerRateCap 为空时，使用权益利率配置兜底
                EquityConf equityConf = configs.getEquityHoldConf();
                if (equityConf != null && StringUtils.isNotBlank(equityConf.getEquityRate())) {
                    effectiveMaxRate = new BigDecimal(equityConf.getEquityRate());
                }
                // equityRate 也为空时，降级使用原有 maxInterestRate
            }
        }

        boolean b = filterByAnnualFeeRate(commonInput.getAssetId(), commonInput.getActualAnnualFeeRate(),
                periodAmountMapping.getMinInterestRate(), effectiveMaxRate);
        if (b) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_STAGE_FEE_LIMIT);
        }
        return buildPredicateOutputForPass();
    }


    /**
     * @return true：滤除；false：通过
     */
    private boolean filterByAnnualFeeRate(String bankAssetId, String annualFeeRateStr,
                                           BigDecimal minInterestRate, BigDecimal maxInterestRate) {
        BigDecimal annualFeeRate = FeeRateAdaptorUtils.convertBigDecimal(annualFeeRateStr);
        if (maxInterestRate == null || minInterestRate == null || annualFeeRate == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("资方分期费率校验年化利率不存在",
                    annualFeeRateStr, bankAssetId));
            return false;
        }
        return annualFeeRate.compareTo(minInterestRate) < 0 || annualFeeRate.compareTo(maxInterestRate) > 0;
    }

}
