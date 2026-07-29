//package cn.caijiajia.repayengine.service.test.cases.controller;
//
//import cn.caijiajia.accountsettlement.common.request.settlementnotice.OrderStageReq;
//import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
//import cn.caijiajia.bizflow.common.req.BizFlowReq;
//import cn.caijiajia.repayengine.service.event.Event;
//import cn.caijiajia.repayengine.service.event.EventType;
//import cn.caijiajia.repayengine.service.impl.event.handler.DeductResultNoticeHandler;
//import cn.caijiajia.repayengine.service.impl.event.handler.IncomeNotifyHandler;
//import cn.caijiajia.repayengine.service.impl.event.handler.PushIncomeResultToAsHandler;
//import cn.caijiajia.repayengine.service.monitor.channeldeduct.dto.DeductResultNoticeInput;
//import cn.caijiajia.repayengine.service.test.cases.AbstractRepayApplySubmitTest;
//import cn.caijiajia.schedulerplus.client.ShardingContext;
//import com.alibaba.fastjson.JSON;
//import com.google.common.collect.Maps;
//import org.junit.Test;
//
//import java.util.Map;
//import java.util.UUID;
//
///**
// * 内部测试用各方法单元测试
// *
// * @author liMingLiang
// * @date 2020/9/14
// */
//public class RepayTestControllerTest extends AbstractRepayApplySubmitTest {
//
//    @Test
//    public void testRestoreBizFlow() {
//        BizFlowReq req = new BizFlowReq();
//        req.setBizKey("key");
//        req.setBizSerial("bizSerial");
//        bizFlowClient.runBizFlow(req);
//    }
//
//    @Test
//    public void testInsertEvent() {
//        iEventService.saveEvent(DeductResultNoticeHandler.buildEvent(JSON.parseObject("{\"amount\":55377,\"bank\":\"AIBANK\",\"channel\":\"PAYMENT\",\"deductSerial\":\"dc15f5d6-e27c-49f5-bf50-ce908003ff5a\",\"deductTime\":1600946262708,\"repayChannel\":\"BAOFOOPAY\",\"uid\":\"90311a84-1f6e-4aad-a930-100067377a97\"}", DeductResultNoticeInput.class)), "testOpt");
//        iEventService.saveEvent(IncomeNotifyHandler.buildEvent(JSON.parseObject("{\"bank\":\"YUECAI\",\"bizSerial\":\"40061b1f-bd19-4e92-9990-499d5a80ce4f\",\"cardBank\":\"中国银行\",\"cardNo\":\"6217***96\",\"deductChannel\":\"ALLINPAY\",\"ext\":\"{\\\"merchantSettleSign\\\":\\\"YUECAI\\\",\\\"payFinishTime\\\":\\\"2020-09-24 19:24:14\\\"}\",\"notifyPlans\":[{\"fee\":1710,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"merchantFee\":0,\"prepaymentFee\":0,\"principle\":16667,\"realRepayAmount\":18377,\"stageNo\":3,\"stageOrderNo\":\"CH202006241035374\",\"status\":\"PAY_OFF\",\"totalAmount\":18377,\"warrantyFee\":0}],\"repaymentDate\":1600946651000,\"stageOrderNo\":\"CH202006241035374\",\"uid\":\"7000f336-5b52-4d14-8af9-990ca26f0027\"}", IncomeNotify.class)), "testOpt");
//        iEventService.saveEvent(PushIncomeResultToAsHandler.buildEvent(JSON.parseObject("{\"orderStagePayOffReqList\":[{\"assetId\":\"SRCBANK_ZSPH_ZK\",\"bank\":\"SRCBANK\",\"orderEarlyPayOff\":false,\"orderNo\":\"BT202009241000080\",\"product\":\"BALANCE_TRANSFER\",\"stageList\":[{\"actualAmount\":17753,\"actualRepayDate\":1600938898000,\"amount\":17753,\"payOffEnum\":\"EARLY_PAY_OFF\",\"principal\":16255,\"repayDate\":1603468800000,\"repayWay\":\"ONLINE\",\"stage\":1}]}]}", OrderStageReq.class), UUID.randomUUID().toString()), "testOpt");
//    }
//
//
//    @Test
//    public void testRepayRefundResult() {
//        Event event = new Event();
//        event.setEventType(EventType.EVENTTYPE_REPAY_REFUND);
//        Map<String, String> data = Maps.newHashMap();
//        data.put("refundBillNo", "refundBillNo");
//        event.setEventData(data);
//        repayRefundHandler.handle(event);
//    }
//
//    @Test
//    public void testEventHandleJobDeductResultNoticeSender() {
//        eventHandleJobDeductResultNoticeSender.execute(ShardingContext.builder().build(), null);
//    }
//
//    @Test
//    public void testEventHandleJobRepayResultMsgSender() {
//        eventHandleJobRepayResultMsgSender.execute(ShardingContext.builder().build(), null);
//    }
//}
