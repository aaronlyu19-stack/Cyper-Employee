package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.bo.RefundReasonConfigBo;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundType;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.refund.RefundUploadResp;
import cn.caijiajia.accountingoperation.constant.ReqTypeEnum;
import cn.caijiajia.accountingoperation.domain.Refund;
import cn.caijiajia.accountingoperation.domain.RefundAttachment;
import cn.caijiajia.accountingoperation.domain.excel.RefundEduce;
import cn.caijiajia.accountingoperation.excel.ExcelUtils;
import cn.caijiajia.accountingoperation.service.RefundAttachmentService;
import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.BeanValidationUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Api("退款")
@RestController
@RequestMapping(value = "/refund")
public class RefundController {
    @Autowired
    private RefundAttachmentService attachmentService;
    @Autowired
    private RefundService refundService;
    @Autowired
    private ChargeUpService chargeUpService;
    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    @Autowired
    private BeanValidationUtil beanValidationUtil;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @ApiOperation("退款提交（挂帐类）")
    @RequestMapping(value = "/charge-up/submit", method = RequestMethod.POST)
    public RefundChargeUpSubmitResp submitRefundChargeUp(@RequestBody @Valid RefundChargeUpSubmitReq submitReq) {
        validateByRefundType(submitReq);
        Refund refund = refundService.submitRefund(submitReq);
        RefundChargeUpSubmitResp resp = new RefundChargeUpSubmitResp();
        BeanUtils.copyProperties(refund, resp);
        return resp;
    }

    private void validateByRefundType(RefundChargeUpSubmitReq submitReq){

        //判断收款卡号是否包含空格
        for (RefundAccountReq refundAccountReq:submitReq.getAccountReqs()){
            Checker.checkArgument(!refundAccountReq.getPayeeAccount().contains(" "),refundAccountReq.getPayeeAccount()+"收款卡号不可以有空格");
        }

        if(submitReq.getRefundType() == RefundType.COMPENSATION_REFUND){
            List<String> orderNos = submitReq.getAccountReqs().stream().map(RefundAccountReq::getOrderNo).collect(Collectors.toList());
            Checker.checkArgument(CollectionUtils.isNotEmpty(orderNos),"订单号不能为空");
            Checker.checkArgument(RefundChargeUpFirstReasonType.COMPENSATION_TYPES.contains(submitReq.getRefundFirstReason()),"一级原因不正确");

            Optional<RefundAccountReq> accountReq = submitReq.getAccountReqs().stream().filter(it -> it.getAmount() <= 0).findFirst();
            Checker.checkAndThrowException(accountReq.isPresent(),"退款金额应大于0");
            return;
        }

        if(submitReq.getRefundType() == RefundType.SINGLE_REFUND || submitReq.getRefundType() == RefundType.BATCH_REFUND){
            Checker.checkArgument(CollectionUtils.isNotEmpty(submitReq.getVoucherReqs()),"挂帐订单号银行流水不能为空");
            Checker.checkArgument(RefundChargeUpFirstReasonType.SINGLE_BATCH_TYPES.contains(submitReq.getRefundFirstReason()),"一级原因不正确");
            submitReq.getVoucherReqs().forEach(it-> beanValidationUtil.validate(it));
            validateOverflow(submitReq);
            validateAccountReqs(submitReq);
            return;
        }
    }

    private void validateOverflow(RefundChargeUpSubmitReq submitReq) {
        int totalOverFlow = submitReq.getVoucherReqs().stream().map(it -> it.getOverFlowAmount())
                .reduce((l, r) -> l + r).orElse(0);
        int totalPay = submitReq.getAccountReqs().stream().map(it -> it.getAmount())
                .reduce((l, r) -> l + r).orElse(0);
        Checker.checkArgument(totalOverFlow == totalPay, "溢缴款金额和退款金额不一致");
    }

    private void validateAccountReqs(RefundChargeUpSubmitReq submitReq){
        for (RefundAccountReq accountReq : submitReq.getAccountReqs()) {
            Checker.checkArgument(StringUtils.isNotBlank(accountReq.getPayeeAccountType()), "收款方账户性质不能为空");
        }
    }

    @ApiOperation("退款审批查询（挂帐类）")
    @RequestMapping(value = "/charge-up/audit-query", method = RequestMethod.POST)
    public RefundChargeUpResp queryRefundChargeUp(@RequestBody @Valid RefundChargeUpQueryReq queryReq) {
        return refundService.getRefundResp(queryReq);
    }

    @ApiOperation("退款文件上传")
    @RequestMapping(value = "/upload-attachment", method = RequestMethod.POST)
    public RefundAttachmentResp uploadAttachment(@RequestParam("file") MultipartFile multipartFile) {
        RefundAttachment upload = attachmentService.upload(multipartFile);
        RefundAttachmentResp resp = new RefundAttachmentResp();
        BeanUtils.copyProperties(upload, resp);
        return resp;
    }

    @ApiOperation("退款文件下载")
    @RequestMapping(value = "/download-attachment/{attachmentNo}", method = RequestMethod.GET)
    public void downloadAttachment(@PathVariable String attachmentNo, final HttpServletResponse response) throws IOException {
        Pair<RefundAttachment, InputStream> download = attachmentService.download(attachmentNo);
        if (download != null) {
            // ~ 向客户端输出文件
            RefundAttachment attachment = download.getLeft();
            final String fileName = URLEncoder.encode(attachment.getAttachmentName(), GlobalConstants.UTF_8);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            response.setContentType("application/octet-stream");
            IOUtils.copy(download.getRight(), response.getOutputStream());
        }
    }

    @ApiOperation("单客户批量上传")
    @PostMapping("/singleCustomerUpload")
    public RefundUploadResp singleCustomerUpload(@RequestParam("file") MultipartFile multipartFile){
        return refundService.singleCustomerUpload(multipartFile);
    }

    @ApiOperation("多客户批量上传")
    @PostMapping("/multipleCustomerUpload")
    public RefundUploadResp multipleCustomerUpload(@RequestParam("file") MultipartFile multipartFile){
        return refundService.multipleCustomerUpload(multipartFile);
    }

    @ApiOperation("退款原因配置")
    @RequestMapping(value = "/reason-config", method = RequestMethod.GET)
    public RefundReasonConfigBo getConfigs() {
        RefundReasonConfigBo configBo = new RefundReasonConfigBo();
        configBo.setRefundChargeUpReasons(
                RefundChargeUpFirstReasonType.toCodeName(RefundChargeUpFirstReasonType.SINGLE_BATCH_TYPES));
        configBo.setRefundCompensateReasons(
                RefundChargeUpFirstReasonType.toCodeName(RefundChargeUpFirstReasonType.COMPENSATION_TYPES));
        return configBo;
    }

    /**
     * 挂销账明细查询
     *
     * @param getChargeDetailsReq
     * @return
     */
    @ApiOperation("挂销账明细查询")
    @RequestMapping(value = "/chargeDetails", method = RequestMethod.POST)
    public GetChargeDetailsResp getChargeDetails(@RequestBody @Valid GetChargeDetailsReq getChargeDetailsReq) {
        return chargeUpService.getChargeDetails(getChargeDetailsReq, true, true,false);
    }

    /**
     * 获取退款分类
     *
     * @param chargeClazzReq
     * @return
     */
    @ApiOperation("获取退款分类")
    @RequestMapping(value = "/refundClazz", method = RequestMethod.POST)
    public GetChargeRefundClazzResp queryChargeRefundClazz(@RequestBody @Valid GetChargeRefundClazzReq chargeClazzReq) {
        return chargeUpService.queryChargeRefundClazz(chargeClazzReq.getBankSerials());
    }

    /**
     * 订单号查询
     *
     * @param refundOrderDetailReq
     * @return
     */
    @ApiOperation("订单号查询")
    @RequestMapping(value = "/orderDetails", method = RequestMethod.POST)
    public RefundOrderDetailResp getChargeDetails(@RequestBody @Valid RefundOrderDetailReq refundOrderDetailReq) {
        return refundService.getValidateOrderDetails(refundOrderDetailReq);
    }

    /**
     * 字段脱敏
     * @param maskReq
     * @return
     */
    @ApiOperation("字段脱敏")
    @PostMapping("/desensitization")
    public String getDesensitization(@RequestBody @Valid MaskReq maskReq) {
        TuominEnum tuominEnum = EnumUtils.getEnum(TuominEnum.class, maskReq.getMask());
        String res = "";
       switch (tuominEnum){
           case IDCARD:
               res = workOrderCommonService.desensitization(maskReq.getParameter(), TuominEnum.IDCARD);
               break;
           case CARD_NO:
               res = workOrderCommonService.desensitization(maskReq.getParameter(), TuominEnum.CARD_NO);
               break;
           case MOBILE:
               res = workOrderCommonService.desensitization(maskReq.getParameter(), TuominEnum.MOBILE);
               break;
           default:
              break;
       }
       return res;
    }

    @ApiOperation("补偿退款批量文件上传模板下载")
    @GetMapping("/downloadTemplate")
    public void downloadTemplate(HttpServletResponse response){
        try {
            ExcelUtils.exportTemplate(response, "补偿退款批量上传文件模板", RefundEduce.class);
        }catch (Exception e){
            throw new CjjServerException(1001,"文件下载失败");
        }
    }

    @ApiOperation("获取操作人部门")
    @GetMapping("/queryUserOrg")
    public String queryUserOrg(@RequestParam String uid){
        return manualDeductCommonService.getUserOrgV2(ReqTypeEnum.REFUND, uid);
    }
}
