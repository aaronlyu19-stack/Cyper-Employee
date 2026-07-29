package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.UserRealInfoPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 用户实名校验
 *
 * @author 付晓飞
 * @date 2024/11/20 13:49
 */
@Service
public class UserRealNameDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<UserRealInfoPredicateInput> {

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Autowired
    private Configs configs;

    @Override
    public UserRealInfoPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        UserRealInfoPredicateInput input = new UserRealInfoPredicateInput();
        String uid = context.getInput().getUid();
        UserRealInfo info = customerFeignClientProxy.getUserRealInfoByUid(uid);
        if (info == null) {
            info = new UserRealInfo();
            info.setUid(uid);
        }
        CommonLendApplyPredicateInput commonInput = new CommonLendApplyPredicateInput();
        commonInput.setUid(uid);
        input.setCommonInput(commonInput);
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(UserRealInfoPredicateInput input) {
        String uid = input.getCommonInput().getUid();
        if (!LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.REAL_NAME_VERIFY_GRAY, uid, configs.getFunGraySwitchNew())) {
            return buildPredicateOutputForPass();
        }
        if (input.getUserRealInfo() != null) {
            MonitorV2ExceptionUtils.throwExceptionWithMsg(ErrorRspCode.USER_UNREAL_NAME_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "用户未实名");
        }
        return buildPredicateOutputForPass();
    }
}
