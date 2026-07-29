package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * ares线下还款预约
 *
 * @author: wuqingwu
 * @create: 2025/10/13 15:59
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface OfflineRepayReserveAresFeignClient {

    @ApiOperation("订单查询")
    @PostMapping("/aresOfflineRepay/queryOrderInfoByUser")
    QueryOrderInfoResp queryOrderInfoByUser(@RequestBody @Valid QueryOrderInfoReq req);
        
    @ApiOperation("订单还款试算")
    @PostMapping("/aresOfflineRepay/repayTrial")
    AresOfflineRepayTrialResp repayTrial(@RequestBody @Valid AresOfflineRepayTrialReq trialReq);

    @ApiOperation("订单保存预约信息")
    @PostMapping("/aresOfflineRepay/saveReserveInfo")
    SaveReserveInfoResp saveReserveInfo(@RequestBody @Valid SaveReserveInfoReq req);


    @ApiOperation("还享花-账单查询")
    @PostMapping("/aresOfflineRepay/queryEnjoyOrderByUser")
    QueryEnjoyOrderResp queryEnjoyOrderByUser(@RequestBody @Valid QueryEnjoyOrderReq queryEnjoyOrderReq);

    @ApiOperation("还享花-还款试算")
    @PostMapping("/aresOfflineRepay/enjoyRepayTrial")
    AresEnjoyOfflineTrialResp enjoyRepayTrial(@RequestBody @Valid EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq);

    @ApiOperation("还享花-预约信息保存")
    @PostMapping("/aresOfflineRepay/enjoySaveReserveInfo")
    SaveReserveInfoResp enjoySaveReserveInfo(@RequestBody @Valid SaveEnjoyReserveInfoReq enjoyOfflineRepaySaveReq);

    @ApiOperation("更新预约信息")
    @PostMapping("/aresOfflineRepay/updateReserveInfo")
    BaseResp updateReserveInfo(@RequestBody @Valid AresUpdateReserveInfoReq req);

    @ApiOperation("预约信息查询")
    @PostMapping(value = "/aresOfflineRepay/queryReserveInfo")
    QueryAresReserveInfoResp queryReserveInfo(@RequestBody @Valid QueryAresReserveInfoReq req);

    @ApiOperation("预约分期信息查询")
    @PostMapping("/aresOfflineRepay/queryReserveDetail")
    QueryReserveDetailQueryResp queryReserveDetail(@RequestBody @Valid QueryReserveDetailReq req);


    @ApiOperation("挂销账明细查询")
    @PostMapping( "/aresOfflineRepay/queryChargeDetails")
    AresQueryChargeDetailsResp queryChargeDetails(@RequestBody @Valid AresQueryChargeDetailsReq aresQueryChargeDetailsReq);
}
