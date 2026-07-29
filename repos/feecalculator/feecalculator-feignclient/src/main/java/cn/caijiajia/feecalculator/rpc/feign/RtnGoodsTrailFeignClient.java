package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.v2.req.rtngoods.RtnGoodsTrailReq;
import cn.caijiajia.feecalculator.common.v2.resp.rtngoods.RtnGoodsTrailResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Auther: houjun
 * @Date: 2020/5/9 20:59
 * @Description:
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface RtnGoodsTrailFeignClient {

    /**
     * 退款试算接口
     * @param req
     * @return
     */
    @PostMapping(value = "/rtnGoodsTrial")
    RtnGoodsTrailResp rtnGoodsTrail(@RequestBody RtnGoodsTrailReq req);
}
