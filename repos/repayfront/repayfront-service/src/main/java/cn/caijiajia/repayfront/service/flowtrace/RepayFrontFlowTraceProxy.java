package cn.caijiajia.repayfront.service.flowtrace;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.repayfront.common.constant.Constants;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/17 10:28
 */
@Service
public class RepayFrontFlowTraceProxy {

    @FlowNode(nodeId = Constants.FLOWTRANCE_REPAY_GRAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayGray(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void earlyAudit(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_REPAY_CHECK_FUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayCheckFund(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_REPAY_CHECK_PRODUCT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayCheckProduct(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_REPAY_TOOL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayTool(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT_PRE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void auditPre(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT_INTERRUPT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void earlyAuditInterrupt(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT_SUBMIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void earlyAuditSubmit(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT_DEAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void earlyAuditDeal(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = Constants.FLOWTRANCE_EARLY_AUDIT_RESULT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void earlyAuditResult(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

}
