package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 资方费率校验（重资产、还享花）
 *
 * @author fuxiaofei
 * at 2022/7/22 3:33 下午
 */
@Slf4j
@Service
public class FundFeeLimitDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        String assetId = commonInput.getAssetId();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(commonInput.getBank(), assetId);
        BigDecimal actualAnnualFeeRate = FeeRateAdaptorUtils.convertBigDecimal(commonInput.getActualAnnualFeeRate());
        BigDecimal fundFeeRate = lendConfig.getFundBasicConfigModule().getDefaultFeeRule();
        if (fundFeeRate != null && fundFeeRate.compareTo(actualAnnualFeeRate) < 0) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_FEE_LIMIT);
        }
        return buildPredicateOutputForPass();
    }

}
