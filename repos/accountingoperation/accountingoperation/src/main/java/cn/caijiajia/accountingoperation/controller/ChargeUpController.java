package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.resp.*;
import cn.caijiajia.accountingoperation.common.resp.ReviewChargeUpDataResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.StartWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.chargeoff.ChargeOffWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.service.ConfigService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.chargeup.WorkOrderService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.framework.global.GlobalConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * Date:2018/11/20
 * Time:上午11:04
 *
 * @author:lilongsheng
 */
@Api(description = "挂销账")
@RestController
@RequestMapping(value = "/chargeUp")
public class ChargeUpController {

    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private ChargeOffService chargeOffService;

    @Autowired
    private ConfigService configService;

    @Autowired
    private WorkOrderService workOrderService;

    /**
     * 下载模板
     *
     * @return
     */
    @ApiOperation("下载模板")
    @RequestMapping(value = "/downloadTemplate", method = RequestMethod.GET)
    public void downloadTemplate(HttpServletResponse response) {
        chargeUpService.downloadTemplate(response);
    }

    /**
     * 上传Excel文件
     *
     * @return
     */
    @ApiOperation("上传Excel文件")
    @PostMapping(value = "/uploadAndSaveFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadAndSaveFileResp uploadAndSaveFile(@RequestPart("file") MultipartFile multipartFile) {
        return chargeUpService.uploadAndSaveFile(multipartFile);
    }

    /**
     * 删除挂账记录
     *
     * @param deleteRecordReq
     */
    @ApiOperation("删除挂账记录")
    @RequestMapping(value = "/deleteChargeUpRecord", method = RequestMethod.POST)
    public void deleteRecords(@RequestBody @Valid DeleteRecordReq deleteRecordReq) {
        chargeUpService.deleteRecord(deleteRecordReq);
    }

    /**
     * 取消本次挂账操作
     *
     * @param cancelChargeUpReq
     */
    @ApiOperation("取消本次挂账操作")
    @RequestMapping(value = "/cancelChargeUpRecord", method = RequestMethod.POST)
    public void cancelChargeUp(@RequestBody @Valid CancelChargeUpReq cancelChargeUpReq) {
        chargeUpService.cancelChargeUp(cancelChargeUpReq);
    }

    /**
     * 分页获取临时挂账表数据
     *
     * @param getPendingByPageReq
     * @return
     */
    @ApiOperation("分页获取临时挂账表数据")
    @RequestMapping(value = "/chargeUpPendingByPage", method = RequestMethod.GET)
    public GetPendingByPageResp getPendingByPage(@Valid GetPendingByPageReq getPendingByPageReq) {
        return chargeUpService.getPendingByPage(getPendingByPageReq);
    }

    /**
     * 挂账操作
     * @param confirmChargeUpReq
     */
    @ApiOperation("挂账操作")
    @RequestMapping(value = "/confirmChargeUp", method = RequestMethod.POST)
    public void startChargeUpWorkOrder(@RequestBody @Valid ConfirmChargeUpReq confirmChargeUpReq) {
        chargeUpService.startChargeUpWorkOrder(confirmChargeUpReq);
    }

    @ApiOperation("获取挂帐工单详情")
    @RequestMapping(value = "/queryChargeUpWorkOrderDetail", method = RequestMethod.GET)
    public ChargeUpWorkOrderDetailResp queryWorkOrderDetail(@RequestParam("workOrderNo") @ApiParam("工单号")
                                                            @NotBlank(message = "工单号不能为空！") String workOrderNo) {
        return chargeUpService.queryWorkOrderDetail(workOrderNo);
    }


    @ApiOperation("复核操作")
    @RequestMapping(value = "/reviewChargeUpData", method = RequestMethod.POST)
    public ReviewChargeUpDataResp reviewChargeUpData(@RequestBody @Valid ReviewChargeUpDataReq reviewChargeUpDataReq) {
        return chargeUpService.reviewChargeUpData(reviewChargeUpDataReq);
    }

    @ApiOperation("挂账BPM审批校验")
    @RequestMapping(value = "/bpmWorkOrderCheck", method = RequestMethod.POST)
    public void bpmWorkOrderCheck(@RequestBody ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq){
        chargeUpService.bpmWorkOrderCheck(bpmWorkOrderApproveReq);
    }

    @ApiOperation("挂账走bpm工单审批")
    @RequestMapping(value = "/bpmWorkOrderApprove", method = RequestMethod.POST)
    public void bpmWorkOrderApprove(@RequestBody ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        chargeUpService.bpmWorkOrderApprove(bpmWorkOrderApproveReq);
    }

    @ApiOperation("挂账走bpm工单审批")
    @RequestMapping(value = "/chargeOffBpmWorkOrderApprove", method = RequestMethod.POST)
    public void chargeOffBpmWorkOrderApprove(@RequestBody ChargeUpBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        chargeUpService.chargeOffBpmWorkOrderApprove(bpmWorkOrderApproveReq);
    }

    /**
     * 确认人工销账
     *
     * @param
     */
    @ApiOperation("确认人工销账")
    @RequestMapping(value = "/confirmChargeOff", method = RequestMethod.POST)
    public void confirmChargeOff(@RequestBody @Valid ConfirmChargeOffReq confirmChargeOffReq) {
        chargeUpService.confirmChargeOff(confirmChargeOffReq);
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
        return chargeUpService.getChargeDetails(getChargeDetailsReq,true, false,true);
    }

    /**
     * 溢缴款管控操作
     *
     * @param chargeClazzReq
     * @return
     */
    @ApiOperation("溢缴款管控操作")
    @RequestMapping(value = "/flowControl", method = RequestMethod.POST)
    public OverFlowControlResp overFlowControl(@RequestBody @Valid OverFlowControlReq chargeClazzReq) {
        return chargeUpService.overFlowControl(chargeClazzReq);
    }

    /**
     * 管控状态列表
     * @return
     */
    @ApiOperation("管控状态列表")
    @RequestMapping(value = "/controlTypeList", method = RequestMethod.GET)
    public List<String> controlTypeList() {
        return chargeUpService.controlTypeList();
    }

    @ApiOperation("获取销账工单详情")
    @RequestMapping(value = "/queryChargeOffWorkOrderDetail", method = RequestMethod.GET)
    public ChargeOffWorkOrderDetailResp queryChargeOffWorkOrderDetail(
            @RequestParam("workOrderNo") @ApiParam("工单号")
            @NotBlank(message = "工单号不能为空！") String workOrderNo) {
        return chargeOffService.queryChargeOffWorkOrderDetail(workOrderNo);
    }


    /**
     * 查看销账日志
     *
     * @param getChargeOffLogsReq
     * @return
     */
    @ApiOperation("查看销账日志")
    @RequestMapping(value = "/chargeOffLogs", method = RequestMethod.GET)
    public List<GetChargeOffLogsResp> getChargeOffLogs(@Valid GetChargeOffLogsReq getChargeOffLogsReq) {
        return chargeUpService.getChargeOffLogs(getChargeOffLogsReq);
    }

    /**
     * 挂销账汇总查询
     *
     * @param getChargeSummaryReq
     * @return
     */
    @ApiOperation("挂销账汇总查询")
    @RequestMapping(value = "/chargeSummary", method = RequestMethod.POST)
    public GetChargeSummaryResp getChargeSummary(@RequestBody @Valid GetChargeSummaryReq getChargeSummaryReq) {
        return chargeUpService.getChargeSummary(getChargeSummaryReq);
    }

    /**
     * 获取工单金额
     *
     * @param workNo
     * @return
     */
    @ApiOperation("获取工单金额")
    @RequestMapping(value = "/offlineRepay/getWorkOrder", method = RequestMethod.GET)
    public GetWorkOrderResp getWorkOrderAmount(String workNo) {
        return chargeUpService.getWorkOrderAmount(workNo);
    }

    /**
     * 获取挂账类型（暂时未使用）
     * @param chargeUpType
     * @return
     */
    @ApiOperation("查询所有工单")
    @RequestMapping(value = "/chargeUpType/{chargeUpType}", method = RequestMethod.GET)
    public GetChargeUpTypeResp getChargeUpType(@PathVariable @NotEmpty String chargeUpType) {
        return chargeUpService.getChargeUpType(chargeUpType);
    }

    @ApiOperation("获取挂账配置")
    @RequestMapping(value = "/configs", method = RequestMethod.GET)
    public Object configs(@RequestParam("specialFlag") Boolean specialFlag) {
        return configService.getChargeConfigs(specialFlag);
    }

    /** 以下接口属于挂销账二期 * */

    /**
     * 单笔挂账
     * @param singleChargeUpReq
     */
    @ApiOperation("单笔挂账")
    @RequestMapping(value = "/singleChargeUp", method = RequestMethod.POST)
    public void singleChargeUp(@RequestBody @Valid SingleChargeUpReq singleChargeUpReq) {
        chargeUpService.singleChargeUp(singleChargeUpReq, ChargeSubTypeEnum.BATCH_CHARGE_UP_WORK);
    }

    /**
     * 挂账查询
     * @param chargeUpLogsReq
     * @return
     */
    @ApiOperation("挂账查询")
    @RequestMapping(value = "/chargeUpLogs", method = RequestMethod.POST)
    public ChargeUpLogsResp chargeUpLogs(@RequestBody @Valid ChargeUpLogsReq chargeUpLogsReq) {
        return chargeUpService.chargeUpLogs(chargeUpLogsReq);
    }

    // 挂账记录修改分三步，加锁-修改-解锁
    // 注意事项，修改中的页面关闭必须触发解锁
    /**
     * 挂账记录修改前锁状态为CHARGE_UP_EDITING
     * @param bankSerial
     */
    @ApiOperation("修改挂账记录前")
    @RequestMapping(value = "lockEditingStatus", method = RequestMethod.GET)
    public void lockEditingStatus(@RequestParam("bankSerial") String bankSerial) {
        chargeUpService.lockEditingStatus(bankSerial);
    }

    /**
     * 挂账记录修改并解锁
     * @param editChargeUpRecordReq 请求
     * @return 工单信息
     */
    @ApiOperation("挂账记录修改")
    @RequestMapping(value = "editChargeUpRecord", method = RequestMethod.POST)
    public StartWorkOrderResp editChargeUpRecord(@RequestBody @Valid EditChargeUpRecordReq editChargeUpRecordReq) {
        Checker.checkArgument(StringUtils.isBlank(editChargeUpRecordReq.getRemark())||
                editChargeUpRecordReq.getRemark().length()<=100,"备注最长不得超过100字符");
        return chargeUpService.editChargeUpRecordFlow(editChargeUpRecordReq);
    }

    // 进入发单页面时先检查当前登陆用户的编辑状态并默认解锁正在编辑中的状态
    /**
     * 默认解锁正在编辑中的状态
     * @param bankSerial
     */
    @ApiOperation("默认解锁正在编辑中的状态")
    @RequestMapping(value = "defaultUnlock", method = RequestMethod.GET)
    public void defaultUnlock(@RequestParam("bankSerial") String bankSerial) {
        chargeUpService.defaultUnlock(bankSerial);
    }

    /**
     * 查询挂账记录修改日志
     * @param bankSerial
     * @return
     */
    @ApiOperation("查询挂账记录修改日志")
    @RequestMapping(value = "editChargeUpLogs", method = RequestMethod.GET)
    public EditChargeUpLogsResp queryEditChargeUpLogs(@RequestParam("bankSerial") String bankSerial) {
        return chargeUpService.queryEditChargeUpLogs(bankSerial);
    }

    /**
     * 挂销账明细查询导出
     * @param getChargeDetailsResp
     */
    @ApiOperation("挂销账明细查询导出")
    @RequestMapping(value = "exportFile", method = RequestMethod.POST)
    public void exportFile(GetChargeDetailsResp getChargeDetailsResp) {
        chargeUpService.exportFile(getChargeDetailsResp);
    }

    /**
     * 神灯还款入账差异处理
     * @param autoChargeUpList
     */
    @ApiOperation("线上自动挂账")
    @RequestMapping(value = "autoChargeUpOnline", method = RequestMethod.POST)
    public void autoChargeUpOnline(@RequestBody List<AutoChargeUpOnlineReq> autoChargeUpList) {
        chargeUpService.autoChargeUpOnline(autoChargeUpList, ChargeSubTypeEnum.MAGIC_LAMP_CHARG_UP);
    }

    /**
     * 神灯挂帐差异处理
     * @param autoChargeUpList
     */
    @ApiOperation("神灯挂帐差异处理")
    @RequestMapping(value = "autoChargeUpSubmit", method = RequestMethod.POST)
    public void autoChargeUpSubmit(@RequestBody List<SdRefundChargeUpSubmitReq> autoChargeUpList) {
        chargeUpService.autoChargeUpSubmit(autoChargeUpList, ChargeSubTypeEnum.MAGIC_LAMP_CHARG_UP);
    }

    @ApiOperation("文件上传")
    @PostMapping("/uploadFile")
    public String uploadFile(@RequestParam("file") MultipartFile multipartFile){
        return workOrderService.uploadChargeFile(multipartFile);
    }

    @ApiOperation("挂销账文件下载")
    @GetMapping("/downloadAttachment/{fileId}")
    public void downloadAttachment(@PathVariable String fileId, final HttpServletResponse response) throws IOException {
        Pair<String, InputStream> file = workOrderService.getChargeFile(fileId);
        if (Objects.nonNull(file)){
            String fileName = URLEncoder.encode(file.getLeft(), GlobalConstants.UTF_8);
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
            response.setContentType("application/octet-stream");
            IOUtils.copy(file.getRight(), response.getOutputStream());
        }
    }

}
