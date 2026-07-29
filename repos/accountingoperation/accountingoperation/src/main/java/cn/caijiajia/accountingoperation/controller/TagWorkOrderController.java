package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.tag.TagDetailReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderApproverReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderStartReq;
import cn.caijiajia.accountingoperation.common.resp.tag.TagDetailResp;
import cn.caijiajia.accountingoperation.domain.TagBatch;
import cn.caijiajia.accountingoperation.service.TagWorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * date 2019/12/16
 * time 下午7:57
 *
 * @author lilongsheng
 */
@Api(description = "资产标签")
@RestController
@RequestMapping(value = "/orderTag")
public class TagWorkOrderController {

    @Autowired
    private TagWorkOrderService tagWorkOrderService;

    @ApiOperation("发起资产标签工单")
    @RequestMapping(value = "/preStartWorkOrder", method = RequestMethod.POST)
    public void startWorkOrder(@RequestBody TagWorkOrderStartReq tagWorkOrderStartReq) {
        tagWorkOrderService.startWorkOrder(tagWorkOrderStartReq);
    }

    @ApiOperation("审核处理")
    @RequestMapping(value = "/approveWorkOrder", method = RequestMethod.POST)
    public void approveWorkOrder(@RequestBody TagWorkOrderApproverReq tagWorkOrderApproverReq) {
        tagWorkOrderService.approveWorkOrder(tagWorkOrderApproverReq);
    }

    @ApiOperation("踢退处理")
    @RequestMapping(value = "/rejectWorkOrder", method = RequestMethod.POST)
    public void rejectWorkOrder(@RequestBody TagWorkOrderApproverReq tagWorkOrderApproverReq) {
        tagWorkOrderService.rejectWorkOrder(tagWorkOrderApproverReq);
    }

    @ApiOperation("获取页面下拉框值")
    @RequestMapping(value = "/pullValue", method = RequestMethod.GET)
    public Object pullValue() {
        return tagWorkOrderService.getPullValue();
    }

    @ApiOperation("查询标签明细（审核、踢退工单和查询使用）")
    @RequestMapping(value = "/tagDetail", method = RequestMethod.POST)
    public TagDetailResp tagDetail(@RequestBody TagDetailReq tagDetailReq) {
        return tagWorkOrderService.getDagDetail(tagDetailReq);
    }

    @ApiOperation("获取打标批次信息")
    @RequestMapping(value = "/getTagBatchInfo", method = RequestMethod.GET)
    public TagBatch getTagBatchInfo(@RequestParam("batchNo") String batchNo) {
        return tagWorkOrderService.getTagBatchInfo(batchNo);
    }
}
