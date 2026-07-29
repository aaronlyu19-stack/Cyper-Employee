package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;

import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 调用riskbizcore应用相关接口委托类
 * 1. http://wiki.caijj.net/pages/viewpage.action?pageId=215257772
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/9
 */
@Slf4j
@Component("apiRiskBizCoreDelegator")
public class RiskBizCoreDelegator {
    /**
     * API风险期数场景
     */
    private static final String API_RISK_PERIOD = "API_RISK_PERIOD";
    /**
     * 可用期数
     */
    private static final String AVAILABLE_PERIOD = "availablePeriod";

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    /**
     * 风险撞库
     *
     * @param req 审计API访问的请求对象，包含评估风险所需的所有参数
     * @return 返回风险评估结果，结果以JSONObject的形式返回，包含风险评估的相关信息
     */
    @FlowNode(nodeId = FlowNodeConstants.ACCESS_RISK,contextSourceType= ContextSourceType.METHOD_PARAM)
    public JSONObject auditApiAccess(AuditApiReq req) {
        FlowNodeUtils.addBizSceneInfoTraceContext(req.getScene());
        return riskbizcoreFeignClient.auditApiAccess(req);
    }

    /**
     * API风险期数
     *
     * @param uid
     * @param lawId
     * @param channel
     * @return
     */
    public List<Integer> riskAvailablePeriod(String uid, String lawId, String channel) {
        AuditActionBo actionBo = new AuditActionBo();
        actionBo.setUid(uid);
        actionBo.setBizSerialNo(lawId);
        actionBo.setChannel(channel);
        actionBo.setScene(API_RISK_PERIOD);
        actionBo.setExtInfo(Maps.newHashMap());
        try {
            RiskAuditResult riskAuditResult = riskbizcoreFeignClient.auditAction(actionBo);
            if (riskAuditResult != null && !riskAuditResult.getOuts().isEmpty()) {
                final Map<String, Object> outs = riskAuditResult.getOuts();
                if (outs.containsKey(AVAILABLE_PERIOD)) {
                    final Object availablePeriod = outs.get(AVAILABLE_PERIOD);
                    if (availablePeriod != null) {
                        return Arrays.stream(availablePeriod.toString().split(",")).map(Integer::valueOf).collect(Collectors.toList());
                    }
                }
            }
        } catch (Exception e) {
            log.error("query API_RISK_PERIOD error", e);
        }
        return Lists.newArrayList();
    }

}
