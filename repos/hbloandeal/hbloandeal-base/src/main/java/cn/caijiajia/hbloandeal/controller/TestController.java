package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.config.ApiChannelCoreConfiguration;
import cn.caijiajia.hbloandeal.consumer.LendOrderConsumer;
import cn.caijiajia.hbloandeal.consumer.LendResultMsgConsumer;
import cn.caijiajia.hbloandeal.job.RedisClearJob;
import cn.caijiajia.hbloandeal.service.resignentry.ResignEntryBaseService;
import cn.caijiajia.lendengine.common.mq.LendOrderHoldMsg;
import cn.caijiajia.lendengine.common.mq.LendResultMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
public class TestController {
    @Autowired
    private ResignEntryBaseService entryBaseService;

    @Autowired
    private BizFlowStatelessClient bizFlowClient;

    @Autowired
    private ApiChannelCoreConfiguration apiChannelCoreConfiguration;

    @Autowired
    private LendResultMsgConsumer lendResultMsgConsumer;

    @Autowired
    private LendOrderConsumer lendOrderConsumer;

    @Autowired
    private RedisClearJob redisClearJob;

    @GetMapping(value = "/testRedisClearJob")
    public void testRedisClearJob() {
        redisClearJob.execute("");
    }

    @GetMapping(value = "/insertRedisTestData")
    public void insertRedisTestData(){
        redisClearJob.insertRedisTestData();
    }

    @PostMapping(value = "/testExeResignEntryHandle")
    public ResignEntryHandleResp testExeResignEntryHandle(@RequestBody ResignEntryHandleReq resignEntryHandleReq) {
        return entryBaseService.testExeResignEntryHandle(resignEntryHandleReq);
    }

    @GetMapping(value = "/bizFlow/restore")
    @FlowNode(nodeId= "00000", contextSourceType = ContextSourceType.METHOD_PARAM)
    public BizflowResp<?> restoreBizFlow(@FlowNodeBizData(type = ContextBizDataType.UID)  @RequestParam("key") String key, @FlowNodeBizData(type = ContextBizDataType.NO) @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq<?> req = new BizFlowReq<>();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        return bizFlowClient.runBizFlow(req);
    }


    /**
     * 测试，获取过滤api渠道列表
     *
     * @return 过滤api渠道列表
     */
    @GetMapping(value = "/testFilterChannelList")
    public List<String> filterChannelList() {
        return apiChannelCoreConfiguration.filterChannelList();
    }

    /**
     * 测试，获取需要展示api渠道列表
     *
     * @return 需要展示api渠道列表
     */
    @GetMapping(value = "/testShowOrderChannelList")
    public List<String> showOrderChannelList() {
        return apiChannelCoreConfiguration.showOrderChannelList();
    }


    @PostMapping(value = "/testLendResultDefaultCard")
    public void setDefaultCardAfterLent(@RequestBody LendResultMsg lendMsg) throws Exception {
        lendResultMsgConsumer.setDefaultCardAfterLent(lendMsg);
    }

    @PostMapping(value = "/testLendOrderCacheDelete")
    public void testLendOrderCacheDelete(@RequestBody LendOrderHoldMsg lendOrderHoldMsg) {
        lendOrderConsumer.orderCacheDelete(lendOrderHoldMsg);
    }
}
