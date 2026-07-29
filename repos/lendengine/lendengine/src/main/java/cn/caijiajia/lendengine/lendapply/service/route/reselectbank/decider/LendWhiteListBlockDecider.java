package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.MagicQueryFunctionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 交易白名单停止轮询
 *
 * @author gyk
 */
@Service
@Slf4j
public class LendWhiteListBlockDecider extends AbstractSimpleLendApplyReselectBankDecider {

    @Autowired
    private Configs configs;

    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        try {
            return whiteListVerify(input.getCommonInput().getUid());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("交易白名单停止轮询节点异常", input));
            return buildPredicateOutputForPass();
        }
    }

    private SimpleLendApplyPredicateOutput whiteListVerify(String uid) {
        if (magicQueryFunctionService.whiteListCheck(uid)) {
            return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                    MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.WHITE_LIST_BLOCKED));
        }
        return buildPredicateOutputForPass();
    }
}
