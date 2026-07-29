package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.RecreateOrderApproveDetailReq;
import cn.caijiajia.accountingoperation.common.req.RecreateOrderWorkOrderDetailReq;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderApproveDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderProcessInfoResp;
import cn.caijiajia.accountingoperation.common.resp.RecreateOrderWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.service.recreate.RecreateOrderService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateUploadService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.validation.Valid;
import java.io.IOException;
import java.util.UUID;

@Api("订单重建")
@RestController
@RequestMapping(value = "/recreate-order")
public class RecreateOrderController {
    @Autowired
    private RecreateUploadService recreateUploadService;
    @Autowired
    private RecreateService recreateService;
    @Autowired
    private RecreateOrderService recreateOrderService;

    /**
     * 上传Excel文件
     *
     * @return
     */
    @ApiOperation("上传Excel文件")
    @PostMapping(value = "/upload",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RecreateUploadAndSaveFileResp uploadAndSaveFile(@RequestPart("file") MultipartFile multipartFile) {
        try {
            String batchNo =  UUID.randomUUID().toString();
            return recreateUploadService.upload(batchNo, multipartFile.getInputStream(), ParameterThreadLocal.getUid());
        } catch (IOException ex) {
            throw Checker.createClientException(ex, "文件解析失败");
        }
    }

    /**
     * 上传Excel结果
     *
     * @return
     */
    @ApiOperation("上传Excel结果")
    @RequestMapping(value = "/upload", method = RequestMethod.GET)
    public RecreateUploadAndSaveFileResp getUploadResult(@RequestParam("batchNo") String batchNo) {
        return recreateUploadService.getUploadResult(batchNo);
    }

	/**
	 * 重建工单之工单信息查询
	 *
	 * @param
	 * @return
	 */
    @ApiOperation("工单信息查询")
	@RequestMapping(value = "/workOrder", method = RequestMethod.POST)
	public RecreateOrderWorkOrderDetailResp getRecreateOrderWorkOrderDetail(@Valid @RequestBody RecreateOrderWorkOrderDetailReq recreateOrderWorkOrderDetailReq) {
		return recreateOrderService.getRecreateOrderWorkOrderDetail(recreateOrderWorkOrderDetailReq);
	}

    /**
     * 重建工单之工单信息查询-订单信息
     *
     * @param
     * @return
     */
    @ApiOperation("工单信息查询-查看详情")
    @RequestMapping(value = "/orderInfo", method = RequestMethod.GET)
    public RecreateOrderDetailResp getRecreateOrderDetailInfo(@RequestParam("recreateNo") String recreateNo) {
        return recreateOrderService.getRecreateOrderDetailInfo(recreateNo);
    }

    /**
     * 重建工单之工单信息查询-查看步骤
     *
     * @param
     * @return
     */
    @ApiOperation("工单信息查询-查看步骤")
    @RequestMapping(value = "/processInfo", method = RequestMethod.GET)
    public RecreateOrderProcessInfoResp getRecreateProcessInfo(@RequestParam("orderSnapshotNo") String orderSnapshotNo) {
        return recreateOrderService.getRecreateProcessInfo(orderSnapshotNo);
    }

	/**
	 * 重建工单之审核展示信息查询
	 *
	 * @param
	 * @return
	 */
    @ApiOperation("审核信息查询")
	@RequestMapping(value = "/approve", method = RequestMethod.POST)
	public RecreateOrderApproveDetailResp getRecreateOrderApproveDetail(@RequestBody RecreateOrderApproveDetailReq recreateOrderApproveDetailReq) {
		return recreateOrderService.getRecreateOrderApproveDetail(recreateOrderApproveDetailReq);
	}

    /**
     * 提交工单
     *
     * @return
     */
    @ApiOperation("提交工单")
    @RequestMapping(value = "/submit", method = RequestMethod.POST)
    public void submit(@Valid @RequestBody RecreateSubmitReq submitReq) {
        submitReq.setSubmitBy(ParameterThreadLocal.getUid());
        RecreateTicket submit = recreateService.submit(submitReq);
        Checker.checkArgument(submit != null && StringUtils.isNotBlank(submit.getAuditNo()),"BPM发单失败，请稍后重试");
    }

}
