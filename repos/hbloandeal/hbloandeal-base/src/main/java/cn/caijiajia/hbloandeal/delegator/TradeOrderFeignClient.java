package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.tradeorder.common.req.SubOrderQueryReq;
import cn.caijiajia.tradeorder.common.req.TradeOrderBillsQueryReq;
import cn.caijiajia.tradeorder.common.req.refund.RefundResultReq;
import cn.caijiajia.tradeorder.common.req.refund.RefundSubmitReq;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.req.trade.SyncTradeFlowReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeBankStageOrderReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeResultReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq;
import cn.caijiajia.tradeorder.common.req.view.TradeDataReq;
import cn.caijiajia.tradeorder.common.resp.OrderBillsResp;
import cn.caijiajia.tradeorder.common.resp.RepaymentResp;
import cn.caijiajia.tradeorder.common.resp.SubOrderBillsResp;
import cn.caijiajia.tradeorder.common.resp.refund.RefundResultResp;
import cn.caijiajia.tradeorder.common.resp.refund.RefundSubmitResp;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.trade.SyncTradeFlowResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeBankStageOrderResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeResultResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import cn.caijiajia.tradeorder.common.resp.view.TradeDataResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * TradeOrderDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "tradeorder", path = "/tradeorder")
public interface TradeOrderFeignClient {

    @PostMapping("/trade/submit")
    TradeSubmitResp tradeSubmit(@RequestBody TradeSubmitReq req);

    @PostMapping("/view/stageOrder/plan")
    List<StagePlanDom> queryStagePlan(@RequestBody StagePlanQueryReq req);

    @PostMapping("/trade/result")
    TradeResultResp tradeResult(@RequestBody TradeResultReq req);

    @PostMapping("/refund/submit")
    RefundSubmitResp refundSubmit(@RequestBody RefundSubmitReq req);

    @PostMapping("/refund/result")
    RefundResultResp refundResult(@RequestBody RefundResultReq req);

    @PostMapping("/view/trade/trade_data")
    TradeDataResp tradeData(@RequestBody TradeDataReq tradeDataReq);

    @PostMapping("/subbills")
    SubOrderBillsResp getSubbills(@RequestBody SubOrderQueryReq subOrderQueryReq);

    @PostMapping("/bills")
    OrderBillsResp getBills(@RequestBody TradeOrderBillsQueryReq tradeOrderBillsQueryReq);

    @PostMapping("/repay")
    RepaymentResp repaymentByRepayengine(@RequestBody RepayApplySubmitReq repayApplySubmitReq);

    @PostMapping("/trade/sync_trade_flow")
    SyncTradeFlowResp syncTradeFlow(@RequestBody SyncTradeFlowReq syncTradeFlowReq);

    @PostMapping(value = "/trade/getStageOrderBankStatus")
    TradeBankStageOrderResp getStageOrderBankStatus (@RequestBody TradeBankStageOrderReq tradeBankStageOrderReq);
}
