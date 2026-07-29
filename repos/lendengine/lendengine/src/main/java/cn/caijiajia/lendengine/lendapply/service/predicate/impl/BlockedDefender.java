package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 适用流程：电商
 * 不适用流程：闪付
 *
 * @author liMingLiang
 */
@Service
public class BlockedDefender extends AbstractSimpleLendApplyDefenderForLendCommitService {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LoanMapService loanMapService;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (configFunctions.isSwitchOnV2(LEFunSwitchCode.REALRISK_BLOCK_CODE, input.getCommonInput().getUid())) {
            return buildPredicateOutputForPass();
        }
        loanMapService.userCodesValidation(commonInput.getUid(), commonInput.getBizSerial(), LendEngineServiceMapConstant.VALID);
        safetyRpc.checkAccountBlocked(commonInput.getUid(), commonInput.getAccountType(), commonInput.getLendSource());
        loanMapService.userCodesValidation(commonInput.getUid(), commonInput.getBizSerial(), LendEngineServiceMapConstant.QUIT);
        return buildPredicateOutputForPass();
    }

}
