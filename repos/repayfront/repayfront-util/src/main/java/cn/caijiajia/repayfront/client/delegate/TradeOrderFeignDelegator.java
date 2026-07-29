package cn.caijiajia.repayfront.client.delegate;

import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/7/2.
 */
@FeignClient(value = "tradeorder",path = "/tradeorder")
public interface TradeOrderFeignDelegator {

    @PostMapping("/view/stageOrder/plan")
    List<StagePlanDom> queryStagePlan(@RequestBody StagePlanQueryReq req);
}
