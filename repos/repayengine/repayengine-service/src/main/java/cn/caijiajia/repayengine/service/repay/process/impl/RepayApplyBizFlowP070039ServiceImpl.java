package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.adjustment.HeavyAssetAdjustmentService;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * repayengine 恢复额度节点
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070039ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private HeavyAssetAdjustmentService heavyAssetAdjustmentService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070039;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            heavyAssetAdjustmentService.handleHeavyAssetAdjust(repayContext.getBo().getRepayApplyNo(), repayContext.getSubBizSerial(), repayContext.getUid());
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("P070039重资产额度恢复发生异常", repayContext.getBo().getRepayApplyNo()));
            return createPausedProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }
}
