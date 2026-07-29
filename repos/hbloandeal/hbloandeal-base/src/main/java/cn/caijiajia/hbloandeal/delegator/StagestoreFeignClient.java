package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.stagestore.common.req.GoodsOrderReq;
import cn.caijiajia.stagestore.common.resp.GoodsResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * StagestoreDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "stagestore", path = "/stagestore")
public interface StagestoreFeignClient {

    @PostMapping("/api/goodsInfo")
    List<GoodsResp> goodInfo(@RequestBody GoodsOrderReq goodsOrderReq);
}
