package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author wuxiaoxing
 * @date 2022/10/26 16:00
 */
@Slf4j
@Component("lendBindCardPostHandleProcess003")
public class LendBindCardPostHandleProcess003 extends BaseChannelProcess {

    @Resource
    private ICardBasicService cardBasicService;


    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        cardBasicService.dealBindCardResultFromBizFlow(processContext,bizContext);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "借款绑卡后置处理";
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        String errorCode = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode();
        String errorMsg = ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getMsg();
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
        return super.exceptionCaught(processContext, bizContext, e);
    }
}
