package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.req.InputItemReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * LoanStageOrderFeignClient - DecisionflowDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "decisionflow", path = "/decisionflow")
public interface DecisionflowFeignClient {

    @PostMapping("/v2.0/decisionRoute")
    DecisionRouteResp doRouteWithPathInfo(@RequestBody DecisionRouteReq decisionRouteReq);

    @PostMapping("/inputItem")
    Map<String, Object> getInputItemValues(@RequestBody List<InputItemReq> inputItemReqList);
}
