package cn.caijiajia.channelcore.difference.defaults.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.BizFlowKey;
import cn.caijiajia.channelcore.service.consts.ProcessError;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;


/**
 * <pre>
 * 流程基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/12/10
 */
@Slf4j
public abstract class BaseChannelProcess extends BaseBizFlowProcess<BizContext> {

    @Override
    @SneakyThrows
    protected ProcessResult doProcess(ProcessContext<BizContext> processContext, BizContext bizContext) {
        try {
            return process(processContext, bizContext);
        } catch (Exception e) {
            log.warn(String.format("Channelcore Process BizFlow occur error by bizSerial %s", processContext.getBizSerial()), e);
            return exceptionCaught(processContext, bizContext, e);
        }
    }

    /**
     * 异常处理
     * 如果节点需要重试,抛出异常
     *
     * @param bizContext
     * @param e
     */
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        exceptionCaughtLendRepayConvert(processContext, e);
        String errorMsg = ProcessError.SYSTEM_ERROR.getErrorMsg();
        if (e instanceof BizException) {
            errorMsg = ((BizException) e).getErrorMessage();
        }
        if (e instanceof ServiceException) {
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        return createErrorProcessResult(errorMsg);
    }

    /**
     * 借还款异常处理转换
     * @param processContext
     * @param e
     */
    protected void exceptionCaughtLendRepayConvert(ProcessContext<BizContext> processContext, Exception e){
        String bizScene = FactsUtils.getFactsString(processContext.getFacts(), BizFact.BIZ_SCENE.getCode());
        String errorCode;
        String errorMsg;
        if(BizFlowKey.LEND_SUBMIT_PROCESS.getBizKey().equals(bizScene)){
            errorCode = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode();
            errorMsg = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg();
        }else if(BizFlowKey.REPAY_SUBMIT_PROCESS.getBizKey().equals(bizScene)){
            errorCode = ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getCode();
            errorMsg = ChannelBusinessErrorEnum.REPAY_SUBMIT_FAIL.getMsg();
        }else {
            return;
        }
        if (e instanceof BizException) {
            errorCode = ((BizException) e).getErrorCode();
            errorMsg = ((BizException) e).getErrorMessage();
        }
        if (e instanceof ServiceException) {
            errorCode = ((ServiceException) e).getErrorCode();
            errorMsg = ((ServiceException) e).getErrorMessage();
        }
        processContext.addFact(BizFact.ERROR_CODE.getCode(), errorCode);
        processContext.addFact(BizFact.ERROR_MSG.getCode(), errorMsg);
    }

    /**
     * process真正执行方法
     *
     * @param processContext
     * @param bizContext
     * @return
     */
    protected abstract ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext);


    protected void throwBizException(ChannelBusinessErrorEnum errorEnum) {
        throw new BizException(errorEnum.getCode(), errorEnum.getMsg());
    }

    protected ProcessResult callbackProcessAndRemoveSource(ProcessContext<BizContext> processContext,String callbackReasonMessage){
        processContext.getFacts().remove(BizFact.PROCESS_HANDLE_SOURCE.getCode());
        return createCallbackProcessResult(callbackReasonMessage);
    }

}
