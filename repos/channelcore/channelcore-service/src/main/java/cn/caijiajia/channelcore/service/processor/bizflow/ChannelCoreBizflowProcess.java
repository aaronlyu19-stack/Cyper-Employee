package cn.caijiajia.channelcore.service.processor.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * @author xun.wang
 * @description ChannelCoreBizflowProcess
 * @date 2020/10/15 3:54 下午
 */
public abstract class ChannelCoreBizflowProcess extends BaseBizFlowProcess<BizContext> {
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
    @Override
    public final ProcessResult doProcess(ProcessContext<BizContext> processContext, BizContext bizContext) {
        Map<String,Object> facts= processContext.getFacts();
        ChannelBusinessErrorEnum errorEnum=defaultResponseResult();
        String errorCode= errorEnum.getCode();
        String errorMsg= errorEnum.getMsg();
        try {
            boolean isPass = doProcessing(processContext,bizContext);
            if(isPass){
                return createSuccessProcessResult();
            }
        }catch (ServiceException se){
            log.warn("执行bizflow节点-"+getName()+"业务异常:{}", JSONObject.toJSONString(se));
            errorCode=se.getErrorCode();
            errorMsg= se.getErrorMessage();
        }catch (Exception e){
            log.warn("执行bizflow节点-"+getName()+"异常..",e);
            errorCode=ChannelBusinessErrorEnum.SERVICE_ERROR.getCode();
            errorMsg= ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg();
        }

        facts.put("errorCode",errorCode);
        facts.put("errorMsg",errorMsg);
        return createErrorProcessResult(errorMsg);
    }

    public abstract boolean doProcessing(ProcessContext<BizContext> processContext, BizContext request);

    public abstract ChannelBusinessErrorEnum defaultResponseResult();

}
