package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.req.LightAssetOrderReq;
import cn.caijiajia.lendengine.common.resp.LightAssetOrderResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.feignclient<br>
 * Date: 2020-04-26<br>
 * Time: 15:32<br>
 *
 * @author zhangzhiwei
 */
@FeignClient(value = "lendengine", path = "/lendengine/orderview")
@Deprecated
public interface LightAssetOrderFeignClient {

    /**
     *
     * @see LendViewFeignClient#lightAssetOrderQuery(LightAssetOrderReq)
     * @param req
     * @return
     */
    @Deprecated
    @PostMapping("/lightAssetOrders/query")
    List<LightAssetOrderResp> lightAssetOrderQuery(@Valid @RequestBody LightAssetOrderReq req);
}
