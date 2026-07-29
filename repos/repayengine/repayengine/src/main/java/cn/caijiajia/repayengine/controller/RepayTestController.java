package cn.caijiajia.repayengine.controller;

import cn.caijiajia.accountsettlement.common.request.settlementnotice.OrderStageReq;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.impl.event.handler.*;
import cn.caijiajia.repayengine.service.job.EventHandleJobDeductResultNoticeSender;
import cn.caijiajia.repayengine.service.job.EventHandleJobRepayResultMsgSender;
import cn.caijiajia.repayengine.service.job.RebateHandleJob;
import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;
import cn.caijiajia.repayengine.service.repay.process.impl.RepayApplyBizFlowPE070037ServiceImpl;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * @author liMingLiang
 * @date 2018/11/27
 */
@RestController
@Profile({"local", "dev", "sit", "test"})
@RequestMapping("/test")
public class RepayTestController {


    @Autowired
    private RepayRefundHandler repayRefundHandler;

    @Autowired
    private RepayRebateHandler repayRebateHandler;

    @Autowired
    private RebateHandleJob rebateHandleJob;


    @Autowired
    private EventHandleJobDeductResultNoticeSender eventHandleJobDeductResultNoticeSender;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private EventHandleJobRepayResultMsgSender eventHandleJobRepayResultMsgSender;

    @Autowired
    private IEventService iEventService;


    @GetMapping(value = "/bizFlow/restore")
    public BizflowResp restoreBizFlow(@RequestParam("key") String key, @RequestParam("bizSerial") String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(key);
        req.setBizSerial(bizSerial);
        req.setIgnoreNextHandleTime(true);
        return bizFlowClient.runBizFlow(req);
    }

    @PostMapping(value = "/event/insert/{eventType}")
    public String insertEvent(@PathVariable String eventType, @RequestBody String objStr) {
        switch (eventType) {
            case EventType.EVENTTYPE_DEDUCT_RESULT_NOTICE:
                iEventService.saveEvent(DeductResultNoticeHandler.buildEvent(JSON.parseObject(objStr, DeductResultNoticeInput.class)), "testOpt");
                break;
            case EventType.EVENTTYPE_INCOME_RESULT_NOTIFY:
                iEventService.saveEvent(IncomeNotifyHandler.buildEvent(JSON.parseObject(objStr, IncomeNotify.class)), "testOpt");
                break;
            case EventType.EVENTTYPE_INCOME_RESULT_TO_AS:
                iEventService.saveEvent(PushIncomeResultToAsHandler.buildEvent(JSON.parseObject(objStr, OrderStageReq.class), UUID.randomUUID().toString()), "testOpt");
                break;
            default:
        }
        return "SUCCESS";
    }

    @GetMapping(value = "/event/eventHandleJobDeductResultNoticeSender")
    public JobResult eventHandleJobDeductResultNoticeSender() {
        return eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), null);
    }

    @GetMapping(value = "/event/eventHandleJobRepayResultMsgSender")
    public JobResult eventHandleJobRepayResultMsgSender() {
        return eventHandleJobRepayResultMsgSender.execute(ShardingContext.builder().build(), null);
    }


    /**
     * 根据repayApplyNo运行指定的退款job
     */
    @RequestMapping(value = "/event/refund/{refundBillNo}", method = RequestMethod.GET)
    public HandleResult repayRefundResult(@PathVariable String refundBillNo) {
        Event event = new Event();
        event.setEventType(EventType.EVENTTYPE_REPAY_REFUND);
        Map<String, String> data = Maps.newHashMap();
        data.put("refundBillNo", refundBillNo);
        event.setEventData(data);
        return repayRefundHandler.handle(event);
    }

    /**
     * 根据eventNo运行指定的退款job
     */
    @RequestMapping(value = "/event/rebate/{eventNo}", method = RequestMethod.GET)
    public HandleResult handleRepayRebate(@PathVariable String eventNo) {
        Event event = iEventService.getEventByEventNo(eventNo);
        return repayRebateHandler.handle(event);
    }

    /**
     * 根据payNo运行指定的退款job
     */
    @RequestMapping(value = "/event/rebateHandleJob/{shardingTotal}/{shardingItem}", method = RequestMethod.GET)
    public JobResult rebateHandleJob(@PathVariable Integer shardingTotal, @PathVariable Integer shardingItem) {
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).compensationFlag(true).shardingId("").build();
        return rebateHandleJob.execute(shardingContext, null);
    }

    @Autowired
    private RepayApplyBizFlowPE070037ServiceImpl repayApplyBizFlowPE070037Service;


    /**
     * 根据eventNo运行指定的退款job
     */
    @RequestMapping(value = "/repayApplyBizFlowPE070037Service", method = RequestMethod.POST)
    public RepayApplyContext handleRepayRebate(@RequestBody RepayApplyContext repayContext) {
        repayApplyBizFlowPE070037Service.process(repayContext);
        return repayContext;
    }
}
