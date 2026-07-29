package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ISimpleOutputLendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 权益对客利率校验
 *
 * @author 付晓飞
 * @date 2026/1/9 18:09
 */
@Slf4j
@Service
public class FundCustomerRateCapDefender extends AbstractSimpleLendApplyDefenderForLendCommitService implements ISimpleOutputLendApplyDefenderForReselectBankService {

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (commonInput.isHasUsedEquity() && EquitySystemRpcService.isFeePackageProduct(commonInput.getEquityProductClass())) {
            String equityFeeRate = loanCorePricingProxyService.safetyFetchEquityFeeRate(commonInput.getUid(), commonInput.getLendSource(), commonInput.getBank(), commonInput.getAssetId());
            String annualFeeRate = commonInput.getAnnualFeeRate();
            if (equityFeeRate == null) {
                MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_CONFIG_CUSTOMER_RATE_CAP_EMPTY);
            }
            // 轮询路出的资金包的对客利率只能大于等于当前的订单利率（非券后利率）
            if ((new BigDecimal(equityFeeRate)).compareTo(new BigDecimal(annualFeeRate)) < 0) {
                MonitorV2ExceptionUtils.throwException(ErrorRspCode.FUND_CONFIG_CUSTOMER_RATE_CAP_ERROR);
            }
        }
        return buildPredicateOutputForPass();
    }

}
