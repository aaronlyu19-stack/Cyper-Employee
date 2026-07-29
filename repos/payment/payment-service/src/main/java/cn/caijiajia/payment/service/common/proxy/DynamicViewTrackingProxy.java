package cn.caijiajia.payment.service.common.proxy;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.payment.common.enums.FlowNodeConstant;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 动态视图埋点
 */
@Service
public class DynamicViewTrackingProxy {

    /**
     * bizflow bizSerial
     */
    public static final String FLOW_TRACE_CONTEXT_BIZ_DATA_KEY_BIZ_FLOW_BIZ_SERIAL = "bizflowBizSerial";

    /**
     * 协议签约预签约
     */
    @FlowNode(nodeId = FlowNodeConstant.SIGN_CONTRACT_PRE_VALIDATION_CARD_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void signContractPreValidationCard(@FlowNodeBizData(type = ContextBizDataType.PROXY) DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput) {
        if (Objects.isNull(dynamicViewTrackingCommonInput)) {
            return;
        }

        pushContextBizData(dynamicViewTrackingCommonInput.getBizData());
        return;
    }

    /**
     * 代付策略之前
     */
    @FlowNode(nodeId = FlowNodeConstant.MERCH_PAY_TACTICS_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void merchPaySactics(@FlowNodeBizData(type = ContextBizDataType.PROXY) DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput) {
        return;
    }

    /**
     * 代付申请之前
     */
    @FlowNode(nodeId = FlowNodeConstant.MERCH_PAY_APPLY_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void merchPayApply(@FlowNodeBizData(type = ContextBizDataType.PROXY) DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput) {
        return;
    }

    /**
     * 代付申请之前
     */
    @FlowNode(nodeId = FlowNodeConstant.USER_PAY_APPLY_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void userPayApply(@FlowNodeBizData(type = ContextBizDataType.PROXY) DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput) {
        return;
    }

    /**
     * 代付申请之前
     */
    @FlowNode(nodeId = FlowNodeConstant.SEARCH_LOG_CODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void searchLog(@FlowNodeBizData(type = ContextBizDataType.PROXY) DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput) {
        return;
    }

    private void pushContextBizData(Map<String, String> bizData) {
        if (MapUtils.isEmpty(bizData)) {
            return;
        }
        try {
            FlowTraceContextThreadLocal.addBizData(bizData);
        } catch (Exception e) {
            return;
        }
    }
}
