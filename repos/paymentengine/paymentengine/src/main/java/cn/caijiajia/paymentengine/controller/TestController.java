package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/09 16:26
 */
@RestController
@Profile({"local", "dev", "sit", "test"})
@RequestMapping("/test")
public class TestController {

    @Autowired
    private BizFlowClient bizFlowClient;

    @GetMapping(value = "/bizFlow/restore")
    public BizflowResp restoreBizFlow(@RequestParam("key") String key, @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        return bizFlowClient.runBizFlow(req);
    }
}
