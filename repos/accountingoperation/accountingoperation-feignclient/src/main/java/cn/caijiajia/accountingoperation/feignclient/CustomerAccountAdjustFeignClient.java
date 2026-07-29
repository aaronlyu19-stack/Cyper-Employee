package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.*;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.*;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * @description: 客户维度调账
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:36 下午
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface CustomerAccountAdjustFeignClient {

    @ApiOperation("经办当月调整信息-查询")
    @PostMapping("/customerAccountAdjust/risk/queryAdjustInfo")
    QueryAdjustInfoResp queryAdjustInfo(@RequestBody @Valid QueryAdjustRiskInfoReq queryAdjustRiskInfoReq);

    @ApiOperation("客户维度调账-经办工单减免信息查询")
    @PostMapping("/customerAccountAdjust/queryWorkOrderInfo")
    QueryWorkOrderInfoResp queryWorkOrderInfo(@RequestBody QueryWorkOrderInfoReq queryWorkOrderInfoReq);

    @ApiOperation("客户维度调账-查询经办减免工单流水")
    @PostMapping("/customerAccountAdjust/selectWorkOrderList")
    SelectWorkOrderListResp selectWorkOrderList(@RequestBody @Valid SelectWorkOrderListReq selectWorkOrderListReq);

    @ApiOperation("线下预约还款订单查询")
    @PostMapping("/customerAccountAdjust/queryRepayOrderInfo")
    QueryCustomerOrderInfoResp queryRepayOrderInfo(@RequestBody QueryCustomerOrderInfoReq queryCustomerOrderInfoReq);

    @ApiOperation("客户订单-查询")
    @PostMapping("/customerAccountAdjust/queryCustomerOrderInfo")
    QueryCustomerOrderInfoResp queryCustomerOrderInfo(@RequestBody QueryCustomerOrderInfoReq queryCustomerOrderInfoReq);

    @ApiOperation("客户维度调账-试算")
    @PostMapping("/customerAccountAdjust/trial")
    QueryCustomerOrderInfoResp customerTrial(@RequestBody CustomerTrialReq customerTrialReq);

    @ApiOperation("客户维度调账-发起工单")
    @PostMapping("/customerAccountAdjust/startWorkOrder")
    StartWorkOrderResp startWorkOrder(@RequestBody @Valid StartWorkOrderReq startWorkOrderReq);

    @ApiOperation("工单查询接口")
    @PostMapping("/customerAccountAdjust/queryWorkOrderDetails")
    QueryWorkOrderDetailResp queryWorkOrderDetail(@RequestBody QueryWorkOrderDetailReq detailReq);

    @ApiOperation("文件下载接口")
    @PostMapping("/customerAccountAdjust/downFiles")
    List<String> downFiles(@RequestBody List<String> paths);
}
