package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.UserInfoPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.ENJOY_PAY_ACCOUNT_CLOSED_ERROR;
import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 用户信息校验
 * 适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class UserInfoDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<UserInfoPredicateInput> {

    @Autowired
    private Configs configs;

    @Override
    public UserInfoPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        UserInfoPredicateInput input = new UserInfoPredicateInput();
        assembleCommonForInput(context, input);
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        input.setUserVo(lendBizCacheProxyService.userInfoFromUser(commonInput.getBizSerial(), commonInput.getUid(), null).orElse(null));
        return input;
    }

    @Override
    @SuppressWarnings("java:S2259")
    public SimpleLendApplyPredicateOutput verify(UserInfoPredicateInput input) {
        UserVo userVo = input.getUserVo();

        if (userVo == null) {
            MonitorV2ExceptionUtils.throwExceptionWithMsg(ENJOY_PAY_ACCOUNT_CLOSED_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "抱歉，该账户已失效");
        }
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.USER_STATUS_VERIFY_GRAY, input.getCommonInput().getUid(), configs.getFunGraySwitchNew())) {
            if (BooleanUtils.isFalse(userVo.getUserAvailable())) {
                MonitorV2ExceptionUtils.throwExceptionWithMsg(ENJOY_PAY_ACCOUNT_CLOSED_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "抱歉，该账户已失效");
            }
        } else {
            if (Meta.Status.CLOSED.equals(userVo.getStatus()) || Meta.Status.CHANGE_MOBILE.equals(userVo.getStatus())) {
                MonitorV2ExceptionUtils.throwExceptionWithMsg(ENJOY_PAY_ACCOUNT_CLOSED_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "抱歉，该账户已失效");
            }
        }
        return buildPredicateOutputForPass();
    }
}
