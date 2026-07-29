package cn.caijiajia.repayengineapi.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @description: bizflow流程节点父类
 * @author: wuqingwu
 * @create: 2024/09/09 17:13
 */
@Slf4j
@EqualsAndHashCode(callSuper = false)
public abstract class AbstractRepayBizFlowServiceImpl extends BaseBizFlowProcess<RepayFlowContext> {


    /**
     * 业务处理逻辑
     *
     * @param processContext 上下文
     * @param repayFlowContext   业务流程请求参数
     * @return
     */

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayFlowContext) {
        try {
            //初始化非业务变量
            initFacts(processContext);
            //预处理
            preProcess(repayFlowContext);
            //业务处理节点
            ProcessResult result = process(repayFlowContext);
            //统一销毁Bizflow控制对象
            refreshProcessContext(processContext);

            return result;
        } catch (CjjServerException ex) {
            log.warn("process error:", ex);
            repayFlowContext.setErrorCode(String.valueOf(ex.getCode()));
            repayFlowContext.setMessage(ex.getMessage());
            dealException(processContext,repayFlowContext);
            throw ex;
        } catch (Exception ex) {
            log.warn("process error:", ex);
            repayFlowContext.setErrorCode(String.valueOf(ErrorCode.COMMON_SERVER_ERROR.getCode()));
            repayFlowContext.setMessage(getMsg(ex.getMessage()));
            dealException(processContext, repayFlowContext);
            throw ex;
        }
    }

    protected String getMsg(String message){
        try {
            JSONObject jsonObject = JSON.parseObject(message);
            String respMsg = jsonObject.getString("message");
            if(StringUtils.isNotBlank(respMsg)){
                return respMsg;
            }
        } catch (Exception e) {
            //
        }
        return message;
    };


    protected void initFacts(ProcessContext<RepayFlowContext> processContext) {

    }


    protected void preProcess(RepayFlowContext repayContext) {

    }

    /**
     * 还款申请业务处理逻辑实现通用入口
     * @param repayContext 上下文
     * @return f返回结果
     */
    protected abstract ProcessResult process(RepayFlowContext repayContext);



    /**
     * 更新上下文后处理
     * @param processContext 上下文
     */
    protected void refreshProcessContext(ProcessContext<RepayFlowContext> processContext) {

    }

    /**
     * 异常时需处理逻辑
     * @param processContext 上下文
     * @param repayContext 上下文对象
     */
    protected void dealException(ProcessContext<RepayFlowContext> processContext, RepayFlowContext repayContext){

    }

}
