package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import cn.caijiajia.accountingoperation.service.workorder.WorkOrderManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 工单管理类
 *
 * @author: wuqingwu
 * @create: 2025/09/02 17:34
 */
@Api("工单管理类")
@RestController
@RequestMapping("/workOrder")
public class WorkOrderManageController {

    @Autowired
    private WorkOrderManageService workOrderManageService;

    @ApiOperation("获取处理中工单")
    @PostMapping("/queryUnfinishWorkOrder")
    public WorkOrderQueryResp queryUnfinishWorkOrder(@Valid @RequestBody WorkOrderQueryReq workOrderQueryReq) {
        return workOrderManageService.queryUnfinishWorkOrder(workOrderQueryReq);
    }
}
