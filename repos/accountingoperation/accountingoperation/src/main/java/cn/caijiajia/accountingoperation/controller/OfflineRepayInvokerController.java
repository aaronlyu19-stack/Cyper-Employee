package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.DeductChannelEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrder;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.offlinerepay.PipelineInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.repayengine.common.RepayengineInvoker;
import cn.caijiajia.repayengine.common.req.PreRepayReq;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.PreRepayResult;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author yuyizhao
 */
@RestController
@RequestMapping({"/offline/repay"})
@Api("还款参与方接口")
@Slf4j
public class OfflineRepayInvokerController extends RepayengineInvoker {
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private OfflineRepayService repayService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;


    @Autowired
    private PipelineInfoService pipelineInfoService;

    @RequestMapping(value = {"/preRepay"}, method = {RequestMethod.POST})
    @ApiOperation("预还款")
    @Override
    public PreRepayResult preRepay(@Valid @RequestBody PreRepayReq req) {
        log.info("Offline pre repay");
        return PreRepayResult.builder().canRepay(true).build();
    }

    /**
     * 该接口在线下还款场景被RE调用，现已经实现解耦，该接口废弃
     * @param req
     * @return
     */
    @Deprecated
    @RequestMapping(value = {"/doRepay"}, method = {RequestMethod.POST})
    @ApiOperation("还款操作")
    @Override
    public RepayResult repay(@Valid @RequestBody RepayReq req) {
        log.info("Offline repay {}", req.getBizSerial());
        OfflineRepayWorkOrder order = offlineRepayWorkOrderService.selectByWorkOrderNo(req.getBizSerial());
        return buildRepayResult(order);
    }

    /**
     * 该接口在线下还款场景被RE调用，现已经实现解耦，该接口废弃
     */
    @Deprecated
    @RequestMapping(value = {"/queryRepayResult"}, method = {RequestMethod.POST})
    @ApiOperation("查询还款结果")
    @Override
    public RepayResult queryRepayReault(@Valid @RequestBody QueryRepayResultReq req) {
        log.info("Offline repay query {}", req.getBizSerial());
        OfflineRepayWorkOrder order = offlineRepayWorkOrderService.selectByWorkOrderNo(req.getBizSerial());
        return buildRepayResult(order);
    }

    private RepayResult buildRepayResult(OfflineRepayWorkOrder order) {

        return RepayResult.builder().result(convertResult(order)).repayChannel(DeductChannelEnum.OFFLINE_REPAY.toString()).build();
    }

    private RepayResult.Result convertResult(OfflineRepayWorkOrder order) {
        log.info("convertResult {}", JSON.toJSONString(order));
        if (order == null || StringUtils.isBlank(order.getStatus())) {
            log.info("convertResult order is null or Status null");
            return RepayResult.Result.UNKNOWN;
        }
        if (WorkOrderStatusEnum.SUCCESS_SET.contains(order.getStatus()) && isDoneByDocking(order.getWorkOrderNo())) {

            return RepayResult.Result.SUCCESS;
        }
        if (WorkOrderStatusEnum.FAIL_SET.contains(order.getStatus())) {
            return RepayResult.Result.FAILED;
        }
        log.info("convertResult is UNKNOWN");
        return RepayResult.Result.UNKNOWN;
    }

    public Boolean isDoneByDocking(String workOrderNo) {
        //通知结束了
        return pipelineInfoService.isDoneFoticRepayWorkOrderProcess(workOrderNo) ||
            offlineRepayReserveStoreService.dockingSuccess(workOrderNo);
    }
}
