package cn.caijiajia.repayfront.middleware.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowProcessCode;
import cn.caijiajia.repayfront.middleware.bizflow.utils.RepayBizFlowUtils;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 默认保存上下文
 *
 * @author liMingLiang
 * @date 2020/3/6
 */
@Slf4j
public abstract class AbstractRepayBizFlowProcess<T> extends BaseBizFlowProcess<T> {

    private static final Logger LOGGER = Logger.of(log);

    protected ProcessResult dealProcess(T requestParam) {
        throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.MGR_CHECK_AUDIT_POLICY_OPERATE_UNSUPPORTED, getClass().getName());
    }

    protected ProcessResult dealProcess(ProcessContext<T> context, T requestParam) {
        return dealProcess(requestParam);
    }

    protected abstract BizFlowProcessCode processCode();

    @Override
    protected ProcessResult doProcess(ProcessContext<T> context, T requestParam) {
        try {
            return dealProcess(context, requestParam);
        } catch (Exception e) {
            logForException(context, e);
            return RepayBizFlowUtils.createPausedProcessResultWithContext(e.getMessage());
        }
    }

    private void logForException(ProcessContext<T> context, Exception e) {
        if (e instanceof CjjClientException) {
            LOGGER.warn(e, "业务流process执行异常，业务流水号：" + context.getBizSerial() + ", process：" + context.getProcessInfo().getProcessClassName() + ", 异常信息：" + e.getMessage());
        } else {
            LOGGER.error(e, "业务流process执行异常，业务流水号：" + context.getBizSerial() + ", process：" + context.getProcessInfo().getProcessClassName() + ", 异常信息：" + e.getMessage());
        }
    }

    @Override
    public String getName() {
        return processCode().getCaption();
    }
}
