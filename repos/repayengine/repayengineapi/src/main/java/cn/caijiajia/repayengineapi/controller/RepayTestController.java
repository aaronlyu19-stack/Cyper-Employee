package cn.caijiajia.repayengineapi.controller;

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
 * 测试
 * @author: wuqingwu
 * @create: 2024/09/06 10:35
 */
@RestController
@Profile({"local", "dev", "sit", "test"})
@RequestMapping("/test")
public class RepayTestController {



    @Autowired
    private BizFlowClient bizFlowClient;


    /**
     * 拉起流程
     * @param key 流程key
     * @param bizSerial 流水号
     * @return 结果
     */
    @GetMapping(value = "/bizFlow/restore")
    public BizflowResp restoreBizFlow(@RequestParam("key") String key, @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        req.setIgnoreNextHandleTime(true);
        return bizFlowClient.runBizFlow(req);
    }

}
