package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.constants.RebuildAuditStatusEnum;
import cn.caijiajia.accountingoperation.service.RebuildFailOrderService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotEmpty;

@RestController
public class RebuildFailOrderController {

    @Autowired
    private RebuildFailOrderService rebuildFailOrderService;

    /**
     * 更新调整成功的失败重建工单
     *
     * @param stageOrderNo
     */
    @ApiOperation("更新调整成功的失败重建工单")
    @RequestMapping(value = "/workOrders/status/{stageOrderNo}", method = RequestMethod.GET)
    public void updateAdjustStatus(@PathVariable @NotEmpty String stageOrderNo) {
        rebuildFailOrderService.updateAdjustStatus(stageOrderNo, RebuildAuditStatusEnum.ADJUST_SUCCESS);
    }
}
