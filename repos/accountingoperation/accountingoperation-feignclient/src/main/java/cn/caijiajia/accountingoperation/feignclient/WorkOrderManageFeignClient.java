package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 工单管理类
 *
 * @author: wuqingwu
 * @create: 2025/09/02 17:38
 */
@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface WorkOrderManageFeignClient {

    /**
     * 获取处理中工单
     *
     * @param workOrderQueryReq
     */
    @ApiOperation("获取处理中工单，支持补偿退款、还款冲销、重建订单三种工单")
    @PostMapping("/workOrder/queryUnfinishWorkOrder")
    WorkOrderQueryResp queryUnfinishWorkOrder(@Valid @RequestBody WorkOrderQueryReq workOrderQueryReq);
}
