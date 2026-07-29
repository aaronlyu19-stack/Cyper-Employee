package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.RebuildAuditReq;
import cn.caijiajia.accountingoperation.common.resp.RebuildFailOrderResp;
import cn.caijiajia.accountingoperation.service.RebuildFailOrderService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@RestController
@RequestMapping("/mgr")
public class RebuildFailOrderMgrController {

    @Autowired
    private RebuildFailOrderService rebuildFailOrderService;

    /**
     * 查询失败重建工单
     *
     * @param workOrderNo
     * @return
     */
    @ApiOperation("查询失败重建工单")
    @RequestMapping(value = "/workOrders/fail/{workOrderNo}", method = RequestMethod.GET)
    public List<RebuildFailOrderResp> getFailRebuildOrder(@PathVariable @NotEmpty String workOrderNo) {
        return rebuildFailOrderService.getFailRebuildOrder(workOrderNo);
    }

    /**
     * 审核失败重建工单
     *
     * @param auditReq
     */
    @ApiOperation("审核失败重建工单")
    @RequestMapping(value = "/workOrders/audit", method = RequestMethod.POST)
    public void auditRebuildWorkOrder(@RequestBody @Valid RebuildAuditReq auditReq) {
        rebuildFailOrderService.auditRebuildWorkOrder(auditReq);
    }
}
