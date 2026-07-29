package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveAresService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 贷后预约线下还款相关接口
 *
 * @author: wuqingwu
 * @create: 2025/09/19 10:11
 */
@Api("线下还款预约")
@RestController
@RequestMapping("/aresOfflineRepay")
public class OfflineRepayReserveAresController {

    @Autowired
    private OfflineRepayReserveAresService offlineRepayReserveAresService;

    @ApiOperation("订单信息查询")
    @RequestMapping(value = "/queryOrderInfoByUser", method = RequestMethod.POST)
    public QueryOrderInfoResp queryOrderInfoByUser(@RequestBody @Valid QueryOrderInfoReq req) {
        return offlineRepayReserveAresService.queryOrderInfoByUser(req);
    }

    @ApiOperation("订单预约线下还款试算")
    @RequestMapping(value = "/repayTrial", method = RequestMethod.POST)
    public AresOfflineRepayTrialResp repayTrial(@RequestBody @Valid AresOfflineRepayTrialReq trialReq) {
        return offlineRepayReserveAresService.repayTrial(trialReq);
    }

    @ApiOperation("保存订单预约信息")
    @RequestMapping(value = "/saveReserveInfo", method = RequestMethod.POST)
    public SaveReserveInfoResp saveReserveInfo(@RequestBody @Valid SaveReserveInfoReq req) {
        return offlineRepayReserveAresService.saveReserveInfo(req);
    }


    @ApiOperation("还享花-账单查询")
    @PostMapping("/queryEnjoyOrderByUser")
    public QueryEnjoyOrderResp queryEnjoyOrderByUser(@RequestBody @Valid QueryEnjoyOrderReq queryEnjoyOrderReq) {
        return offlineRepayReserveAresService.queryEnjoyOrderByUser(queryEnjoyOrderReq);
    }

    @ApiOperation("还享花-预约线下还款试算")
    @PostMapping("/enjoyRepayTrial")
    public AresEnjoyOfflineTrialResp enjoyRepayTrial(@RequestBody @Valid EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq) {
        return offlineRepayReserveAresService.enjoyRepayTrial(enjoyOfflineRepayTrialReq);
    }

    @ApiOperation("还享花-预约信息保存")
    @PostMapping("/enjoySaveReserveInfo")
    public SaveReserveInfoResp enjoySaveReserveInfo(@RequestBody @Valid SaveEnjoyReserveInfoReq enjoyOfflineRepaySaveReq) {
        return offlineRepayReserveAresService.enjoySaveReserveInfo(enjoyOfflineRepaySaveReq);
    }

    @ApiOperation("更新预约信息")
    @RequestMapping(value = "/updateReserveInfo", method = RequestMethod.POST)
    public BaseResp updateReserveInfo(@RequestBody @Valid AresUpdateReserveInfoReq req) {
        return offlineRepayReserveAresService.updateReserveInfo(req);
    }

    @ApiOperation("预约信息查询")
    @RequestMapping(value = "/queryReserveInfo", method = RequestMethod.POST)
    public QueryAresReserveInfoResp queryReserveInfo(@RequestBody @Valid QueryAresReserveInfoReq req) {
        return offlineRepayReserveAresService.queryReserveInfo(req);
    }

    @ApiOperation("预约分期信息查询")
    @RequestMapping(value = "/queryReserveDetail", method = RequestMethod.POST)
    public QueryReserveDetailQueryResp queryReserveDetail(@RequestBody @Valid QueryReserveDetailReq req) {
        return offlineRepayReserveAresService.queryReserveDetail(req);
    }


    @ApiOperation("挂销账明细查询")
    @RequestMapping(value = "/queryChargeDetails", method = RequestMethod.POST)
    public AresQueryChargeDetailsResp queryChargeDetails(@RequestBody @Valid AresQueryChargeDetailsReq aresQueryChargeDetailsReq) {
        return offlineRepayReserveAresService.queryChargeDetails(aresQueryChargeDetailsReq);
    }

}
