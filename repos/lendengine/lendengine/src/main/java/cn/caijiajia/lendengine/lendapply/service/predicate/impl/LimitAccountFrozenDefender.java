package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.AccountFrozenStatePredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author: handian
 * @Date: 2021/11/4 11:22 上午
 * @Description: 额度账户冻结状态校验
 * 适用流程：闪付、电商
 */
@Service
public class LimitAccountFrozenDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<AccountFrozenStatePredicateInput> {

    @Autowired
    protected LendengineFunctions functions;

    @Override
    public AccountFrozenStatePredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        AccountFrozenStatePredicateInput input = new AccountFrozenStatePredicateInput();
        assembleCommonForInput(context, input);
        input.setFrozen(context.getLendApplyBo().fetchAccount().getFrozen());
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(AccountFrozenStatePredicateInput input) {
        if (BooleanUtils.isTrue(input.getFrozen())) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.LIMIT_ACCOUNT_FROZEN);
        }
        return buildPredicateOutputForPass();
    }

}
