package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.UserAccountPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 用户账户
 * 适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class UserAccountDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<UserAccountPredicateInput> {

    @Override
    public UserAccountPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        UserAccountPredicateInput input = new UserAccountPredicateInput();
        LendApplyCommitInput applyCommitInput = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        assembleCommonForInput(context, input);
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        if (!LendTypeCode.isLightPreLoan(context.getInput().getLendType())) {
            input.setUserLimitAccount(
                    lendBizCacheProxyService.userLimitAccount(commonInput.getBizSerial(), UserAccountGatherReq.builder()
                            .uid(commonInput.getUid())
                            .accountType(commonInput.getAccountType())
                            .userAccType(lendRecordDataBo.getUserAccType())
                            .productCd(account.getProductCd())
                            .lendSource(applyCommitInput.getLendSource())
                            .build(), null
                    ).orElse(null));
        }
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(UserAccountPredicateInput input) {
        if (input.getUserLimitAccount() == null && !LendTypeCode.isLightPreLoan(input.getCommonInput().getLendType())) {
            MonitorV2ExceptionUtils.throwExceptionWithMsg(ErrorRspCode.ACCOUNT_NOT_EXISTS, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "根据账户类型无法找到指定的额度账户");
        }
        return buildPredicateOutputForPass();
    }
}
