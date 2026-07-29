package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.*;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.*;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * @description: 客户维度调账
 * @author: xiajiyun
 * @createDate: 2022-11-07 4:24 下午
 */
@Api(value = "/customerAccountAdjust", description = "客户维度调账")
@RestController
@RequestMapping("/customerAccountAdjust")
public class CustomerAccountAdjustController {

    /**
     * 经办当月调整信息-查询
     * wiki：http://wiki.caijj.net/pages/viewpage.action?pageId=211273310
     *
     * Ares集成账务调整功能
     * http://wiki.caijj.net/pages/viewpage.action?pageId=260440642
     */

    @Autowired
    private CustomerAccountAdjustService customerAccountAdjustService;

    @ApiOperation("经办当月调整信息查询-前端调用")
    @PostMapping("/handled/queryAdjustInfo")
    public QueryAdjustInfoResp queryAdjustInfo(@RequestBody QueryAdjustInfoReq queryAdjustInfoReq) {
        return customerAccountAdjustService.queryAdjustInfo(queryAdjustInfoReq);
    }

    @ApiOperation("经办当月调整信息查询-Ares调用")
    @PostMapping("/risk/queryAdjustInfo")
    public QueryAdjustInfoResp queryAdjustInfoByRisk(@RequestBody QueryAdjustRiskInfoReq queryAdjustRiskInfoReq) {
        return customerAccountAdjustService.queryAdjustInfoByRisk(queryAdjustRiskInfoReq);
    }

    @ApiOperation("客户订单-查询")
    @PostMapping("/queryCustomerOrderInfo")
    public QueryCustomerOrderInfoResp queryCustomerOrderInfo(@RequestBody QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        return customerAccountAdjustService.queryCustomerOrderInfo(queryCustomerOrderInfoReq);
    }

    @ApiOperation("线下预约还款订单查询")
    @PostMapping("/queryRepayOrderInfo")
    public QueryCustomerOrderInfoResp queryRepayOrderInfo(@RequestBody QueryCustomerOrderInfoReq queryCustomerOrderInfoReq) {
        return customerAccountAdjustService.queryRepayOrderInfo(queryCustomerOrderInfoReq);
    }

    @ApiOperation("客户维度调账-试算")
    @PostMapping("/trial")
    public QueryCustomerOrderInfoResp customerTrial(@RequestBody CustomerTrialReq customerTrialReq) {
        return customerAccountAdjustService.customerTrial(customerTrialReq);
    }

    @ApiOperation("客户维度调账-发起工单")
    @PostMapping("/startWorkOrder")
    public StartWorkOrderResp startWorkOrder(@RequestBody @Valid StartWorkOrderReq startWorkOrderReq) {
        return customerAccountAdjustService.startWorkOrder(startWorkOrderReq);
    }

    @ApiOperation("客户维度调账-经办工单减免信息查询")
    @PostMapping("/queryWorkOrderInfo")
    public QueryWorkOrderInfoResp queryWorkOrderInfo(@RequestBody QueryWorkOrderInfoReq queryWorkOrderInfoReq) {
        return customerAccountAdjustService.queryWorkOrderInfo(queryWorkOrderInfoReq);
    }

    /**
     * 贷后做实时计算用的接口，尽量不要随便动
     *
     * @param selectWorkOrderListReq
     * @return
     */
    @ApiModelProperty("客户维度调账-查询经办减免工单流水")
    @PostMapping("/selectWorkOrderList")
    public SelectWorkOrderListResp selectWorkOrderList(@RequestBody @Valid SelectWorkOrderListReq selectWorkOrderListReq) {
        return customerAccountAdjustService.selectWorkOrderList(selectWorkOrderListReq);
    }

    @ApiOperation("工单查询接口")
    @PostMapping("/queryWorkOrderDetails")
    public QueryWorkOrderDetailResp queryWorkOrderDetail(@RequestBody QueryWorkOrderDetailReq detailReq) {
        return customerAccountAdjustService.queryWorkOrderDetail(detailReq);
    }

    @ApiOperation("文件下载接口")
    @PostMapping("/downFiles")
    public List<String> downFiles(@RequestBody List<String> paths) {
        return customerAccountAdjustService.downFiles(paths);
    }

}
