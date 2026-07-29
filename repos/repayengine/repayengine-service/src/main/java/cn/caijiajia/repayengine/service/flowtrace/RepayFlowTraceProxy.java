package cn.caijiajia.repayengine.service.flowtrace;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/17 10:28
 */
@Service
public class RepayFlowTraceProxy {

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepay(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepayApply(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_DEDUCT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepayDeduct(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_INCOME, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepayIncome(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepayRefund(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_MESSAGE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dealRepayMsg(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_RECORD, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayApplyRecord(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_REPAYMENT_BILL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void applyRepaymentBill(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void applyRepayTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_TRIAL_INTERRUPT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void trialInterrupt(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayApplyStrategy(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_APPLY_DEDUCT_BILL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void applyDeductBill(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_DEDUCT_SELECT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void deductSelect(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_DEDUCT_SPLIT_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void deductSplitTrial(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_DEDUCT_BOTTOM_BILL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void deductBottomBill(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_DEDUCT_RESULT_NOTICE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void deductResultNotice(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }


    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REFUND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayRefund(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REBATE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void repayRebate(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REFUND_BILL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void refundBill(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REFUND_EVENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void refundEvent(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REBATE_BILL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void rebateBill(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }


    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_REFUND_REBATE_EVENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void rebateEvent(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

    @FlowNode(nodeId = CommonConst.FLOWTRANCE_DEAL_REPAY_MESSAGE_SEND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void resultMsg(@FlowNodeBizData(type = ContextBizDataType.PROXY) FlowTraceBo flowTraceBo) {
        if(MapUtils.isNotEmpty(flowTraceBo.getBizDataMap())){
            FlowTraceContextThreadLocal.addBizData(flowTraceBo.getBizDataMap());
        }
    }

}
