package cn.caijiajia.lendengine.lendapply.service.entrance;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;

/**
 * @author limingliang
 */
public class LendApplyPredicateOutputBuilder {

    private LendApplyPredicateOutputBuilder() {
    }

    public static SimpleLendApplyPredicateOutput buildPredicateOutputForPass() {
        return buildPredicateOutputForPass(null);
    }

    public static SimpleLendApplyPredicateOutput buildPredicateOutputForPass(BlockScenePayload blockScenePayload) {
        SimpleLendApplyPredicateOutput output = new SimpleLendApplyPredicateOutput();
        output.setBlockScenePayload(blockScenePayload);
        output.setValid(true);
        return output;
    }

    public static SimpleLendApplyPredicateOutput buildPredicateOutputForBlocked(BlockScenePayload blockScenePayload) {
        SimpleLendApplyPredicateOutput output = new SimpleLendApplyPredicateOutput();
        output.setBlockScenePayload(blockScenePayload);
        output.setValid(false);
        return output;
    }

    public static SimpleLendApplyPredicateOutput buildPredicateOutputForBlocked(CjjException cjjException) {
        BlockScenePayload blockScenePayload = MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(cjjException.getCode(), cjjException.getMessage(), cjjException.getDeveloperMessage());
        SimpleLendApplyPredicateOutput output = new SimpleLendApplyPredicateOutput();
        output.setBlockScenePayload(blockScenePayload);
        output.setValid(false);
        BizFlowResponseUtils.assembleStackTrace(cjjException, blockScenePayload);
        return output;
    }

    public static SimpleLendApplyPredicateOutput buildPredicateOutputForBlocked(Exception exception) {
        BlockScenePayload blockScenePayload = MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.RPC_COMMON_EXCEPTION.getCode(), exception.getMessage(), BlockedSenceConstants.LOAN_STEP_END_DEFAULT);
        SimpleLendApplyPredicateOutput output = new SimpleLendApplyPredicateOutput();
        output.setBlockScenePayload(blockScenePayload);
        output.setValid(false);
        BizFlowResponseUtils.assembleStackTrace(exception, blockScenePayload);
        return output;
    }
}
