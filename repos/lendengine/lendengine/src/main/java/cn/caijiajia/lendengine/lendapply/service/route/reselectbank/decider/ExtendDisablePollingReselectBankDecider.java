package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleOutputLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.ExtendDisablePollingReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author limingliang
 */
@Service
public class ExtendDisablePollingReselectBankDecider extends AbstractSimpleOutputLendApplyReselectBankDecider<ExtendDisablePollingReselectBankDecideInput> {

    @Autowired
    protected BlockCodeFeignClient blockCodeRpc;

    @Override
    public ExtendDisablePollingReselectBankDecideInput assemblePredicateInput(LendApplyCommitContext context) {
        ExtendDisablePollingReselectBankDecideInput input = new ExtendDisablePollingReselectBankDecideInput();
        assembleCommonForInput(context, input);
        input.setExtField(context.getLendApplyBo().getExtField());
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(ExtendDisablePollingReselectBankDecideInput input) {
        Boolean cannotPolling = MapUtils.getBoolean(input.getExtField(), "cannotPolling");
        if (BooleanUtils.isTrue(cannotPolling)) {
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.EXTEND_CANNOT_POLLING));
        }
        return buildPredicateOutputForPass();
    }
}
