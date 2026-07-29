package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.common.bo.EnjoyPayInfoResp;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayPrePayReq;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayPrePayResp;
import cn.caijiajia.hbloandeal.common.resp.LendOperationRecordReq;
import cn.caijiajia.hbloandeal.common.resp.LendOperationRecordResp;
import cn.caijiajia.hbloandeal.common.resp.PreLoanInfoResp;
import cn.caijiajia.hbloandeal.openapi.TradeSubmitInfo;
import cn.caijiajia.hbloandeal.service.openapi.OpenTradeService;
import cn.caijiajia.tradeorder.common.req.refund.RefundResultReq;
import cn.caijiajia.tradeorder.common.req.refund.RefundSubmitReq;
import cn.caijiajia.tradeorder.common.req.trade.TradeResultReq;
import cn.caijiajia.tradeorder.common.resp.refund.RefundResultResp;
import cn.caijiajia.tradeorder.common.resp.refund.RefundSubmitResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeResultResp;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Created by Terry on 2019/8/29.
 */
@RestController
@RequestMapping("/openapi")
public class OpenApiController {

    @Autowired
    private OpenTradeService openTradeService;

    @RequestMapping(value = "/enjoypay/users/{uid}/status",method = RequestMethod.GET)
    public EnjoyPayInfoResp getEnjoyPayWayInfo(@PathVariable("uid") String uid){
        return openTradeService.getEnjoyPayInfo(uid);
    }

    @RequestMapping(value = "/tradesubmit",method = RequestMethod.POST)
    public TradeSubmitResp submitTrade(@RequestBody TradeSubmitInfo tradeSubmitInfo) {
        return openTradeService.submitTrade(tradeSubmitInfo);
    }

    @RequestMapping(value = "/traderesult",method = RequestMethod.POST)
    public TradeResultResp tradeResult(@RequestBody TradeResultReq req) {
        return openTradeService.tradeResult(req);
    }

    @RequestMapping(value = "/refundsubmit",method = RequestMethod.POST)
    public RefundSubmitResp refundSubmit(@RequestBody RefundSubmitReq req) {
        return openTradeService.refundSubmit(req);
    }

    @RequestMapping(value = "/refundresult",method = RequestMethod.POST)
    public RefundResultResp refundResult(@RequestBody RefundResultReq req) {
        return openTradeService.refundResult(req);
    }

    @RequestMapping(value = "/calculateInterest",method = RequestMethod.POST)
    public EnjoyPayPrePayResp calculateInterest(@Valid @RequestBody EnjoyPayPrePayReq enjoyPayPrePayReq) {
        return openTradeService.calculateFee(enjoyPayPrePayReq);
    }

    @ApiOperation("获取预借款用户状态")
    @RequestMapping(value = "/getPreLoanInfo/{uid}", method = RequestMethod.GET)
    public PreLoanInfoResp queryPreLoanInfo(@PathVariable String uid) {
        return openTradeService.queryPreLoanInfo(uid);
    }

    @ApiOperation("获取借款操作日志")
    @RequestMapping(value = "/loanOperationRecord", method = RequestMethod.POST)
    public List<LendOperationRecordResp> loanOperationRecord(@RequestBody LendOperationRecordReq req) {
        return openTradeService.loanOperationQuery(req);
    }

}