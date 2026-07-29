package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.req.LendRouteReq;
import cn.caijiajia.lendengine.common.req.OssLogReq;
import cn.caijiajia.lendengine.common.req.SeamlessRouteReq;
import cn.caijiajia.lendengine.common.resp.DecisionRouteResp;
import cn.caijiajia.lendengine.common.resp.OssLogResp;
import cn.caijiajia.lendengine.common.resp.SeamlessRouteResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "lendengine", path = "/lendengine/router")
public interface LendEngineRouterFeignClient {

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    @PostMapping("/seamless_lend_route")
    SeamlessRouteResp seamlessLendRoute(@RequestBody SeamlessRouteReq seamlessRouteReq);

    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    @PostMapping("/lend_route")
    String lendRoute(@RequestBody LendRouteReq routeReq);


    /**
     * 接口已删除
     *
     * @deprecated 接口已删除
     */
    @Deprecated
    @GetMapping("/decision_route")
    DecisionRouteResp decisionRoute(@RequestParam Map<String,String> params);

    @GetMapping("/getOssLogPageInfo")
    OssLogResp getOssLog(@Valid OssLogReq ossLogReq);

    @GetMapping(value = "/getOssLogDetail/{fileKey}")
    String getOssLogDetail(@PathVariable("fileKey") String fileKey);

    }
