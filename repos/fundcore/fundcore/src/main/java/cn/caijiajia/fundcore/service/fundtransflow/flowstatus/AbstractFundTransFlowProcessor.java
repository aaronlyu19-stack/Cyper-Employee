package cn.caijiajia.fundcore.service.fundtransflow.flowstatus;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.service.fundtransflow.FundRequestRecordService;
import cn.caijiajia.fundcore.service.fundtransflow.IFundTransFlowProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public abstract class AbstractFundTransFlowProcessor implements IFundTransFlowProcessor {


    @Autowired
    protected FundRequestRecordService fundRequestRecordService;

    protected void exceptionHandler(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception var2) {
            catchWarn("流程异常", var2);
        }
    }

    protected void catchWarn(String msg, Exception e) {
        log.warn("交易流程监控异常:{}", msg, e);
    }

    protected void catchWarn(String msg) {
        log.warn("交易流程监控异常:{}", msg);
    }


    protected static ProcessResult pausedResult(String pauseMessage) {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).message(pauseMessage).build();
    }


    protected static ProcessResult successResult(String message) {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).message(message).build();
    }
}
