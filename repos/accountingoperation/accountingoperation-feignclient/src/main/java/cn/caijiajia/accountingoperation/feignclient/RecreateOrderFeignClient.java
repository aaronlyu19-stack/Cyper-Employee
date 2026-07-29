package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.RecreateOrderApproveDetailReq;
import cn.caijiajia.accountingoperation.common.req.RecreateOrderWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderApproveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderProcessInfoResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadAndSaveFileResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface RecreateOrderFeignClient {


    @ApiOperation("上传Excel文件")
    @PostMapping(value = "/recreate-order/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    RecreateUploadAndSaveFileResp uploadAndSaveFile(@RequestPart("file") MultipartFile multipartFile);

    /**
     * 上传Excel结果
     *
     * @return
     */
    @ApiOperation("上传Excel结果")
    @RequestMapping(value = "/recreate-order/upload", method = RequestMethod.GET)
    RecreateUploadAndSaveFileResp getUploadResult(@RequestParam("batchNo") String batchNo);

    /**
     * 重建工单之工单信息查询
     *
     * @param
     * @return
     */
    @ApiOperation("工单信息查询")
    @RequestMapping(value = "/recreate-order/workOrder", method = RequestMethod.POST)
    RecreateOrderWorkOrderDetailResp getRecreateOrderWorkOrderDetail(@Valid @RequestBody RecreateOrderWorkOrderDetailReq recreateOrderWorkOrderDetailReq);

    /**
     * 重建工单之工单信息查询-订单信息
     *
     * @param
     * @return
     */
    @ApiOperation("工单信息查询-查看详情")
    @RequestMapping(value = "/recreate-order/orderInfo", method = RequestMethod.GET)
    RecreateOrderDetailResp getRecreateOrderDetailInfo(@RequestParam("recreateNo") String recreateNo);
    /**
     * 重建工单之工单信息查询-查看步骤
     *
     * @param
     * @return
     */
    @ApiOperation("工单信息查询-查看步骤")
    @RequestMapping(value = "/recreate-order/processInfo", method = RequestMethod.GET)
    RecreateOrderProcessInfoResp getRecreateProcessInfo(@RequestParam("orderSnapshotNo") String orderSnapshotNo);

    /**
     * 重建工单之审核展示信息查询
     *
     * @param
     * @return
     */
    @ApiOperation("审核信息查询")
    @RequestMapping(value = "/recreate-order/approve", method = RequestMethod.POST)
    RecreateOrderApproveDetailResp getRecreateOrderApproveDetail(@RequestBody RecreateOrderApproveDetailReq recreateOrderApproveDetailReq);

    /**
     * 提交工单
     *
     * @return
     */
    @ApiOperation("提交工单")
    @RequestMapping(value = "/recreate-order/submit", method = RequestMethod.POST)
    void submit(@Valid @RequestBody RecreateSubmitReq submitReq);
}
