package cn.caijiajia.accountingoperation.controller;


import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepaySaveReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReservePlanInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveDetailReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayPageQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayPageQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.enjoy.EnjoyOfflineRepayService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api("线下还款预约")
@RestController
@RequestMapping("/offlineRepay")
public class OfflineRepayReserveController {

    @Autowired
    private OfflineRepayReserveService reserveService;
    @Autowired
    private EnjoyOfflineRepayService enjoyOfflineRepayService;
    @Autowired
    private OfflineRepayReserveInfoService reserveInfoService;

    @ApiOperation("订单分期信息查询")
    @RequestMapping(value = "/queryPlanInfoByUser", method = RequestMethod.POST)
    public PlanInfoQueryByUserResp queryPlanInfoByUser(@RequestBody @Valid OrderInfoQueryByUserReq req) {
        return reserveService.queryPlanInfoByUser(req);
    }

    @ApiOperation("预约线下还款试算")
    @RequestMapping(value = "/offlineRepayReserveTrial", method = RequestMethod.POST)
    public OfflineRepayReserveTrialResp offlineRepayReserveTrial(@RequestBody @Valid OfflineRepayReserveTrialReq trialReq) {
        return reserveService.offlineRepayReserveTrialSplit(trialReq);
    }

    @ApiOperation("订单信息查询")
    @RequestMapping(value = "/queryOrderInfoByUser", method = RequestMethod.POST)
    public OrderInfoQueryByUserResp queryOrderInfoByUser(@RequestBody @Valid OrderInfoQueryByUserReq req) {
        return reserveService.queryOrderInfoByUser(req);
    }

    @ApiOperation("预约信息查询")
    @RequestMapping(value = "/queryReserveInfo", method = RequestMethod.POST)
    public ReserveInfoQueryResp queryReserveInfo(@RequestBody @Valid ReserveInfoQueryReq req) {
        return reserveService.queryReserveInfo(req);
    }

    @ApiOperation("预约分期信息查询")
    @RequestMapping(value = "/queryReservePlanInfo", method = RequestMethod.POST)
    public ReservePlanInfoQueryResp queryReservePlanInfo(@RequestBody @Valid ReservePlanInfoQueryReq req) {
        return reserveService.queryReservePlanInfo(req);
    }

    @ApiOperation("保存预约信息")
    @RequestMapping(value = "/saveReserveInfo", method = RequestMethod.POST)
    public void saveReserveInfo(@RequestBody @Valid ReserveInfoSaveReq req) {
        reserveService.saveReserveInfo(req, Constants.OUTTER_INVOKE);
    }

    @ApiOperation("更新预约信息")
    @RequestMapping(value = "/updateReserveInfo", method = RequestMethod.POST)
    public void updateReserveInfo(@RequestBody @Valid ReserveInfoUpdateReq req) {
        reserveService.updateReserveInfo(req, Constants.OUTTER_INVOKE);
    }

    /**
     * 还享花-查询
     */
    @ApiOperation("还享花-查询")
    @PostMapping("/enjoy-query")
    public EnjoyOfflineRepayQueryResp enjoyQuery(@RequestBody @Valid EnjoyOfflineRepayQueryReq enjoyOfflineRepayQueryReq) {
        return enjoyOfflineRepayService.enjoyQuery(enjoyOfflineRepayQueryReq);
    }

    /**
     * 还享花-试算
     *
     * @param enjoyOfflineRepayTrialReq
     * @return
     */
    @ApiOperation("还享花-试算")
    @PostMapping("/enjoy-trial")
    public List<EnjoyOfflineRepayTrialResp> enjoyTrial(@RequestBody @Valid EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq) {
        return enjoyOfflineRepayService.enjoyTrial(enjoyOfflineRepayTrialReq);
    }

    /**
     * 还享花-预约信息保存
     *
     * @param enjoyOfflineRepaySaveReq
     */
    @ApiOperation("还享花-预约信息保存")
    @PostMapping("/enjoy-save")
    public void enjoySave(@RequestBody @Valid EnjoyOfflineRepaySaveReq enjoyOfflineRepaySaveReq) {
        enjoyOfflineRepayService.enjoySave(enjoyOfflineRepaySaveReq, Constants.OUTTER_INVOKE);
    }


    /*********核心预约还款功能迁移********/

    @ApiOperation(value="线下预约还款")
    @PostMapping(value = "/saveOfflineRepayReserveInfo")
    public OfflineReserveRepayResp offlineReserveRepay(@RequestBody OfflineReserveRepayReq req) {
        return reserveInfoService.outterGraySave(req);
    }

    @ApiOperation(value="查询线下预约还款信息")
    @PostMapping(value = "/query/offlineRepayReserveInfo")
    public OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayQueryReq req) {
        return reserveInfoService.grayQuery(req);
    }

    @ApiOperation(value="更新线下预约还款信息")
    @PostMapping(value = "/test/updateReserveInfo")
    public OfflineReserveDetailResp updateReserveDetail(@RequestBody OfflineReserveDetailReq req) {
        return reserveInfoService.updateReserveDetail(req);
    }

    @ApiOperation(value="分页查询线下预约还款信息")
    @PostMapping(value = "/test/page/offlineRepayReserveInfo")
    public OfflineReserveRepayPageQueryResp queryPageOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayPageQueryReq req) {
        return reserveInfoService.queryPageOfflineRepayReserveInfo(req);
    }

}
