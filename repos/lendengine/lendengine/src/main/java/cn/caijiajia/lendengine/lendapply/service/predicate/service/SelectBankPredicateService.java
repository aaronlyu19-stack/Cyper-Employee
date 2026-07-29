package cn.caijiajia.lendengine.lendapply.service.predicate.service;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.*;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ILendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.reselectbank.BankFailedRepeatDefender;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.reselectbank.LightAssetDefender;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author limingliang
 */
@Service
public class SelectBankPredicateService {

    @Autowired
    private LendApplyPredicateService lendApplyPredicateService;

    @Autowired
    private BankFailedRepeatDefender bankFailedRepeatDefender;

    @Autowired
    private BankCompleteByFundConfigDefender bankCompleteByFundConfigDefender;

    @Autowired
    private LightAssetDefender lightAssetDefender;

    @Autowired
    private RepayAnyDefender repayAnyDefender;

    @Autowired
    private MinLendAmountDefender minLendAmountDefender;

    @Autowired
    private LendAmountLegalityDefender lendAmountLegalityDefender;

    @Autowired
    private FundSupportProductAndSourceDefender fundSupportProductAndSourceDefender;

    @Autowired
    private FundSupportEquityDefender fundSupportEquityDefender;

    @Autowired
    private FundStageFeeRateDefender fundStageFeeRateDefender;

    @Autowired
    private FundCustomerRateCapDefender fundCustomerRateCapDefender;

    public SimpleLendApplyPredicateOutputWithTrace simplePredicate(LendApplyCommitInput input,
                                                                   LendApplyBo lendApplyBo,
                                                                   List<ILendApplyDefenderForReselectBankService<? extends SimpleLendApplyPredicateInput>> predicateServiceList) {

        for (ILendApplyDefenderForReselectBankService<? extends SimpleLendApplyPredicateInput> predicateService : predicateServiceList) {
            SimpleLendApplyPredicateOutput predicateOutput = lendApplyPredicateService.simplePredicate(predicateService, input, lendApplyBo);
            if (predicateOutput.isValid()) {
                continue;
            }
            arrangeOutput(predicateOutput);
            return SimpleLendApplyPredicateOutputWithTrace.of(predicateOutput, predicateService);
        }
        return SimpleLendApplyPredicateOutputWithTrace.of(buildPredicateOutputForPass(), null);
    }

    public List<ILendApplyDefenderForReselectBankService<? extends SimpleLendApplyPredicateInput>> fetchServiceForRouteBankCheck() {
        return Lists.newArrayList(
                bankFailedRepeatDefender,
                bankCompleteByFundConfigDefender,
                lightAssetDefender
        );
    }


    public List<ILendApplyDefenderForReselectBankService<? extends SimpleLendApplyPredicateInput>> fetchServiceForRouteBankCheckHeavyAsset() {
        return Lists.newArrayList(
                bankFailedRepeatDefender,
                bankCompleteByFundConfigDefender,
                lightAssetDefender,
                repayAnyDefender,
                minLendAmountDefender,
                lendAmountLegalityDefender,
                fundSupportProductAndSourceDefender,
                fundSupportEquityDefender,
                fundStageFeeRateDefender,
                fundCustomerRateCapDefender
        );
    }


    private void arrangeOutput(SimpleLendApplyPredicateOutput output) {
        if (!output.isValid() && output.getBlockScenePayload() == null) {
            output.setBlockScenePayload(MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.COMMON_ERROR_CODE_WITHOUT_DESC));
        }
    }
}
