package cn.caijiajia.lendengine.controller;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.consumer.LeOwoConfigConsumer;
import cn.caijiajia.lendengine.consumer.LendengineConsumer;
import cn.caijiajia.lendengine.consumer.LoanAuditMsg;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.service.impl.configcommon.LendHoldFuseAutomaticService;
import cn.caijiajia.lendengine.service.job.*;
import cn.caijiajia.lendengine.service.networkproxy.NetworkProxyService;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


/**
 * @author limingliang
 */
@RestController
@RequestMapping("/test")
@Slf4j
public class TestController {

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private LendengineConsumer lendengineConsumer;

    @Autowired
    private NetworkProxyService networkProxyService;


    @Autowired
    private LendHoldFuseAutomaticService lendHoldFuseAutomaticService;

    @Autowired
    private LendHoldAutoReleaseJob lendHoldAutoReleaseJob;

    @Autowired
    private LeOwoConfigConsumer leOwoConfigConsumer;

    @Autowired
    private AuditResultNoticeRetryJob auditResultNoticeRetryJob;

    @Autowired
    private EsignGenerateJob esignGenerateJob;

    @Autowired
    private LendApplyDoLendRestoreJob lendApplyDoLendRestoreJob;

    @Autowired
    private LendOrderCancelJob lendOrderCancelJob;


    @GetMapping(value = "/test")
    public void test() {
        BizDecisionHoldFuseAutomaticParamResp resp = lendHoldFuseAutomaticService.doStrategy();
        lendHoldFuseAutomaticService.handleStrategyResult(resp);
    }

    @GetMapping(value = "/testalex")
    public void test1() {
        auditResultNoticeRetryJob.execute("CH202410291000022,CH202410291000023");
    }

    @PostMapping(value = "/fetchProxyCode")
    public NetworkProxyCodeResp fetchProxyCode(@RequestBody NetworkProxyCodeReq networkProxyCodeReq) {
        return networkProxyService.fetchProxyCode(networkProxyCodeReq);
    }

    @GetMapping(value = "/bizFlow/restore")
    @FlowNode(nodeId = "00000", contextSourceType = ContextSourceType.METHOD_PARAM)
    public BizflowResp<?> restoreBizFlow(@FlowNodeBizData(type = ContextBizDataType.UID) @RequestParam("key") String key, @FlowNodeBizData(type = ContextBizDataType.NO) @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq<?> req = new BizFlowReq<>();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        return bizFlowClient.runBizFlow(req);
    }

    @PostMapping(value = "/msgResult/loanAuditResult")
    public String msgResultLoanAuditResult(@RequestBody LoanAuditMsg loanAuditMsg) {
        lendengineConsumer.receiveLoanAuditResult(loanAuditMsg);
        return "SUCCESS";
    }

    @PostMapping(value = "/msgResult/dockingNotifyResult")
    public String receiveDockingNotifyResult(@RequestBody JSONObject message) {
        lendengineConsumer.receiveDockingNotifyResult(message);
        return "SUCCESS";
    }

    @GetMapping(value = "/lendHoldAutoReleaseJob")
    public void lendHoldAutoReleaseJob() {
        lendHoldAutoReleaseJob.execute(null);
    }

    @PostMapping(value = "/leOwoConfigConsumer")
    public void leOwoConfigConsumer(@RequestBody JSONObject message) {
        leOwoConfigConsumer.receiveOwoConfig(message);
    }

    @RequestMapping(value = "/preLoanTest", method = RequestMethod.GET)
    public void hasPreLoanRecordsInProcess(@RequestBody JSONObject message) {
        lendengineConsumer.receiveLimitReviewResult(message);
    }

    @RequestMapping(value = "/esignGenerate", method = RequestMethod.GET)
    public void esignGenerate(@RequestParam String message) {
        esignGenerateJob.execute(message);
    }

    @RequestMapping(value = "/lendApplyDoLendRestore", method = RequestMethod.GET)
    public void lendApplyDoLendRestore(@RequestParam String param) {
        lendApplyDoLendRestoreJob.execute(param);
    }

    /**
     * 订单取消job
     *
     * @param param job入参数
     */
    @RequestMapping(value = "/lendOrderCancelJob", method = RequestMethod.GET)
    public void lendOrderCancelJob(@RequestParam String param) {
        lendOrderCancelJob.execute(param);
    }

}
