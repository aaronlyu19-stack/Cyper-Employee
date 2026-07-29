package cn.caijiajia.accountingoperationonline.feignclient;

import cn.caijiajia.accountingoperation.common.req.OfflineRepayReserveTrialReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoUpdateReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReservePlanInfoQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayQueryReq;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.OrderInfoQueryByUserResp;
import cn.caijiajia.accountingoperation.common.resp.ReserveInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.ReservePlanInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * @author maxinyu
 * @description:
 * @date 2023-11-01 10:36
 */
@FeignClient(name = "accountingoperationonline", path = "/accountingoperationonline")
public interface OfflineRepayReserveFeignClient {

    /**
     * 线下预约还款
     * @param req req
     * @return OfflineReserveRepayResp
     */
    @ApiOperation(value="线下预约还款")
    @PostMapping(value = "/offlineRepay/saveOfflineRepayReserveInfo")
    OfflineReserveRepayResp offlineReserveRepay(@RequestBody OfflineReserveRepayReq req);


    /**
     * 查询线下预约还款信息
     * @param req req
     * @return OfflineReserveRepayQueryResp
     */
    @ApiOperation(value="查询线下预约还款信息")
    @PostMapping(value = "/offlineRepay/query/offlineRepayReserveInfo")
    OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayQueryReq req);

    /**
     * 预约线下还款试算
     * @param trialReq trialReq
     * @return OfflineRepayReserveTrialResp
     */
    @ApiOperation("预约线下还款试算")
    @RequestMapping(value = "/offlineRepay/offlineRepayReserveTrial", method = RequestMethod.POST)
    OfflineRepayReserveTrialResp offlineRepayReserveTrial(@RequestBody @Valid OfflineRepayReserveTrialReq trialReq);

    /**
     * 保存预约信息
     * @param req req
     */
    @ApiOperation("保存预约信息")
    @RequestMapping(value = "/offlineRepay/saveReserveInfo", method = RequestMethod.POST)
    void saveReserveInfo(@RequestBody @Valid ReserveInfoSaveReq req);

    /**
     * 预约信息查询
     * @param req req
     * @return 预约查询信息
     */
    @ApiOperation("预约信息查询")
    @RequestMapping(value = "/offlineRepay/queryReserveInfo", method = RequestMethod.POST)
    ReserveInfoQueryResp queryReserveInfo(@RequestBody @Valid ReserveInfoQueryReq req);

    /**
     * 更新预约信息
     * @param req req
     */
    @ApiOperation("更新预约信息")
    @RequestMapping(value = "/offlineRepay/updateReserveInfo", method = RequestMethod.POST)
    void updateReserveInfo(@RequestBody @Valid ReserveInfoUpdateReq req);

}
