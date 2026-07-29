package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

public interface BizFlowPushResultProcess extends BizFlowPreInfoPushResultProcess<CommonInfoPushBo> {
    BizFlowPushResultProcess PAUSED= (commonInfoPushBo, processContext) -> ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
    BizFlowPushResultProcess DONE= (commonInfoPushBo, processContext) -> ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();

    @Override
    ProcessResult process(CommonInfoPushBo commonInfoPushBo, ProcessContext processContext);
}
