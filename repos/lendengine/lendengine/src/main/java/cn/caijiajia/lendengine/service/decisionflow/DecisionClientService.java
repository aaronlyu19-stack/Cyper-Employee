package cn.caijiajia.lendengine.service.decisionflow;

import cn.caijiajia.decisionflow.client.DecisionRouteClient;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.decisionflow.common.req.InputItemV2Req;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * decisionflow jar 包化调用
 *
 * @author GengZhuozhuo
 * @date 2019-04-16
 */
@Service
@Slf4j
public class DecisionClientService {

    @Autowired
    private DecisionRouteClient decisionRouteClient;

    @Autowired
    private Configs configs;

    @Autowired
    private LendengineProducer lendengineProducer;

    /**
     * 执行路由
     *
     * @param decisionRouteReq
     * @return
     */
    public DecisionRouteResp doRouteWithPathInfo(DecisionRouteReq decisionRouteReq) {

        DecisionRouteResp decisionRouteResp;
        String uid = decisionRouteReq.getFacts().get("uid") == null ? ParameterThreadLocal.getUid() : decisionRouteReq.getFacts().get("uid").toString();

        // 借款路由传入bizNo
        decisionRouteReq.setBizNo(MapUtils.getString(decisionRouteReq.getFacts(), LendengineConstants.DECISIONFLOW_BIZSERIAL));
        // client
        decisionRouteResp = decisionRouteClient.executeRoute(decisionRouteReq);

        try {
            lendengineProducer.sendRouteResultMsg(decisionRouteReq, decisionRouteResp, uid);
        } catch (Exception e) {
            log.warn("发送路由结果监控消息异常", e);
        }

        return decisionRouteResp;

    }

    /**
     * 获取输入项值
     *
     * @param inputItemReqList
     * @return
     */
    public Map<String, Object> getInputItemValues(List<InputItemReq> inputItemReqList) {

        return decisionRouteClient.fetchInputItemValue(InputItemV2Req.builder().inputItemReqs(inputItemReqList).build());
    }

}
