package cn.caijiajia.repayfront.middleware.bizflow.utils;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstarctBizFlowProcess;

/**
 * @author liMingLiang
 * @date 2020/3/17
 */
public class RepayBizFlowUtils {

    private RepayBizFlowUtils() {
    }

    /**
     * 暂停并保存context
     *
     * @param pauseMessage 暂停消息
     */
    public static ProcessResult createPausedProcessResultWithContext(String pauseMessage) {
        return AbstarctBizFlowProcess.createPausedProcessResult(pauseMessage, true);
    }
}
