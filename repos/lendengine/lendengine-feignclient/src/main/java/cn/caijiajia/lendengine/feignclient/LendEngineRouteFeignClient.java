package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.preloan.PreLoanInfoResp;
import cn.caijiajia.lendengine.common.req.LendMatchV2Req;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.req.NetworkProxyRouteReq;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.NetworkProxyRouteResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value = "lendengine", path = "/lendengine")
public interface LendEngineRouteFeignClient {

    /**
     * 借款方案获取-V2
     */
    @PostMapping("/lendV3/lendMatchV2")
    LendMatchV2Resp lendMatchV2(@RequestBody LendMatchV2Req lendMatchV2Req);

    /**
     * 获取重资产借款路由
     *
     * @param 参考 {@link LendRouteV3Req}
     */
    @GetMapping("/lendV3/lendRoute")
    LendRouteV3Resp lendRoute(@RequestParam Map<String,String> params);

    /**
     * 获取重资产借款路由
     * @param params
     * @return
     */
    @GetMapping("/lendV2/lendRoute")
    LendRouteV2Resp lendRouteForLightAsset(@RequestParam Map<String,String> params);

    /**
     * 获取轻资产借款路由
     * @param lightLendRouteReq
     * @return
     */
    @PostMapping("/lendV3/lightLendRoute")
    LendRouteV3Resp lendRoute(LightLendRouteReq lightLendRouteReq);

    /**
     * 网络代理路由
     */
    @PostMapping("/lendV3/networkProxyRoute")
    NetworkProxyRouteResp networkProxyRoute(@RequestBody NetworkProxyRouteReq req);

    /**
     * 根据uid查询 预借款 信息
     *
     * @param uid
     * @return
     */
    @GetMapping("/openapi/getPreLoanInfo/{uid}")
    PreLoanInfoResp queryPreLoanInfo(@PathVariable(value = "uid") String uid);
}
