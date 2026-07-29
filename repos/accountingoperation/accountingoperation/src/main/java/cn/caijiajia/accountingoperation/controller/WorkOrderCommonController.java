package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * date 2019/7/19
 * time 下午5:07
 *
 * @author lilongsheng
 */
@Api(description = "工单共用接口")
@Controller
public class WorkOrderCommonController {

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @ApiOperation("获取工单详情路径")
    @RequestMapping(value = "/workOrderDetail", method = RequestMethod.GET)
    public void getWorkOrderDetail() {
        workOrderCommonService.getWorkOrderDetail();
    }
}
