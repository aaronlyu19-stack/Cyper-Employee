package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 支持权益校验
 *
 * @author 付晓飞
 * @date 2026/1/9 10:27
 */
@Slf4j
@Service
public class FundSupportEquityDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        if (input.getCommonInput().isHasUsedEquity() && EquitySystemRpcService.isFeePackageProduct(input.getCommonInput().getEquityProductClass())) {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(input.getCommonInput().getBank(), input.getCommonInput().getAssetId());
            if (!BooleanUtils.isTrue(lendConfig.getLendSparklingModule().getSupportBenefits())) {
                MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_CONFIG_NOT_SUPPORT_EQUITY);
            }
        }
        return buildPredicateOutputForPass();
    }

}
