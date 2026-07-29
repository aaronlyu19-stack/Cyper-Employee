package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.acl.loan.LoanAccountTranslator;
import cn.caijiajia.accountingoperation.bizflow.BizFlowExeService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveBuilderService;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit.ManualDeductSubmitTCJRProcess;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayApplyProcess;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayChargeOffProcess;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayDockingProcess;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.OfflineRepayResultProcess;
import cn.caijiajia.accountingoperation.bizflow.offlinerepay.enjoy.EnjoyOfflineRepayApplyProcess;
import cn.caijiajia.accountingoperation.bo.abs.*;
import cn.caijiajia.accountingoperation.bo.manualdeduction.DockingCenterTestBo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.KuaiyuFeeRepayBo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionInput;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.FeatureTag;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.msg.ReductionSignResultMsg;
import cn.caijiajia.accountingoperation.common.req.CancelChargeUpReq;
import cn.caijiajia.accountingoperation.common.req.ConfirmChargeUpReq;
import cn.caijiajia.accountingoperation.common.req.DeleteRecordReq;
import cn.caijiajia.accountingoperation.common.req.GetPendingByPageReq;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.GetPendingByPageResp;
import cn.caijiajia.accountingoperation.common.resp.RefundTrialAOResp;
import cn.caijiajia.accountingoperation.common.resp.UploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.ABS.ABSFileTypeEnum;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.consumer.AccountingoperationConsumer;
import cn.caijiajia.accountingoperation.consumer.AutoRecreateOrderConsumer;
import cn.caijiajia.accountingoperation.consumer.ManualDeductionConsumer;
import cn.caijiajia.accountingoperation.consumer.ReductionSignResultConsumer;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.job.*;
import cn.caijiajia.accountingoperation.job.abs.ABSDataLoadingJob;
import cn.caijiajia.accountingoperation.job.abs.ABSLoanInfoJob;
import cn.caijiajia.accountingoperation.job.abs.ABSPayInfoJob;
import cn.caijiajia.accountingoperation.job.adjust.AdjustAutoUpJob;
import cn.caijiajia.accountingoperation.job.manualdeduct.HandleManualDeductHandleStatusJob;
import cn.caijiajia.accountingoperation.job.manualdeduct.ManualDeductBatchDealJob;
import cn.caijiajia.accountingoperation.job.manualdeduct.ManualDeductBatchRequestJob;
import cn.caijiajia.accountingoperation.job.manualdeduct.MultipleBillDeductJob;
import cn.caijiajia.accountingoperation.job.negotiateRepay.NegotiateRepayCancelJob;
import cn.caijiajia.accountingoperation.job.order.rebuild.BatchRebuildOrderJob;
import cn.caijiajia.accountingoperation.job.repayreverse.*;
import cn.caijiajia.accountingoperation.job.standingbook.PushChargeTransJob;
import cn.caijiajia.accountingoperation.job.tag.TagBatchPushJob;
import cn.caijiajia.accountingoperation.job.tag.TagDataRecordBatchRequestJob;
import cn.caijiajia.accountingoperation.mapper.ManualDeductDataRecordMapper;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.CooperationWithChargeUpProxy;
import cn.caijiajia.accountingoperation.proxy.RepayReverseProxy;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoPendingRepository;
import cn.caijiajia.accountingoperation.service.*;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.ManualAccountAdjustService;
import cn.caijiajia.accountingoperation.service.chargeup.*;
import cn.caijiajia.accountingoperation.service.dockingcenter.DockingAllocationCenterService;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.impl.tagbatch.MarkTagService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductBatchService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.AbortOfflineWorkService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.pipeline.offlinerepay.OfflineRepayWorkOrderProcess;
import cn.caijiajia.accountingoperation.service.point.PointAdjustJobService;
import cn.caijiajia.accountingoperation.service.remittance.DealwithExcelService;
import cn.caijiajia.accountingoperation.service.repayreserve.*;
import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.client.job.BizFlowShardingRestoreJob;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.cncharge.common.bo.msg.KeFuLoanFeePayResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.reconciliation.common.bo.RepairStepMessage;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author wuyichao
 */
//@Profile({"dev", "sit"})
@RestController
public class TestController {

    @Autowired
    private RebuildFailOrderJob rebuildFailOrderJob;

    @Autowired
    private BatchRebuildOrderJob batchRebuildOrderJob;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private FixDataJob fixDataJob;

    @Autowired
    private RepayIncomeJob repayIncomeJob;

    @Autowired
    private AutoRecreateOrderConsumer autoRecreateOrderConsumer;

    @Autowired
    private AccountingOperationProducer operationProducer;

    @Autowired
    private HandleManualDeductHandleStatusJob handleManualDeductHandleStatusJob;

    @Autowired
    private ManualDeductSubmitTCJRProcess manualDeductSubmitTCJRProcess;

    @Autowired
    private ManualDeductDataRecordMapper manualDeductDataRecordMapper;

    @Autowired
    private SendRepaySmsMsgService sendRepaySmsMsgService;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;
    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private AccountAdjustApplyService accountAdjustApplyService;
    @Autowired
    private GetBankFlowToChargeUpJob getBankFlowToChargeUpJob;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private EnjoyOfflineRepayApplyProcess enjoyOfflineRepayApplyProcess;
    @Autowired
    private ManualAccountAdjustService manualAccountAdjustService;
    @Autowired
    private AccountAdjustService accountAdjustService;
    @Autowired
    private OfflineRepayDockingProcess offlineRepayDockingProcess;
    @Autowired
    private OfflineRepayChargeOffProcess offlineRepayChargeOffProcess;
    @Autowired
    private AccountingoperationConsumer accountingoperationConsumer;
    @Autowired
    private AdjustAutoUpJob adjustAutoUpJob;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
    @Autowired
    private MatchOfflineReserveRepayInfoService matchOfflineReserveRepayInfoService;
    @Autowired
    private ManualDeductBatchService manualDeductBatchService;
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private PointAdjustJobService pointAdjustJobService;
    @Autowired
    private CardCommonService cardCommonService;
    @Autowired
    private MultipleBillDeductJob multipleBillDeductJob;
    @Autowired
    private ReconciliationService reconciliationService;
    @Autowired
    private OfflineReserveRepayNotifyJob offlineReserveRepayNotifyJob;
    @Autowired
    private RefundResultSyncJob refundResultSyncJob;
    @Autowired
    private RefundBankEntrprisesJob refundBankEntrprisesJob;
    @Autowired
    private OverFlowPaymentControlReleaseJob overFlowPaymentControlReleaseJob;
    @Autowired
    private RefundService refundService;
    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;
    @Resource
    private TnqBillClientProxy billClientProxy;

    @Autowired
    private ReductionSignResultConsumer reductionSignResultConsumer;

    @Autowired
    private OfflineRepayAbnormalWorkOrderSupplementDataJob offlineRepayJob;

    @Autowired
    private AbortOfflineWorkJob abortOfflineWorkJob;
    @Autowired
    private PushChargeTransJob pushChargeTransJob;

    @Autowired
    private ChargeUpMatchRepayOrderJob chargeUpMatchRepayOrderJob;

    @Autowired
    private InvoiceQueryPollJob invoiceQueryPollJob;

    @Autowired
    private InvoiceRefundingPollJob invoiceRefundingPollJob;

    /**
     * 测试开票校验退款状态轮询Job
     * @param message message
     */
    @PostMapping("/testInvoiceRefundingPollJob")
    public void testInvoiceRefundingPollJob(@RequestBody String message) {
        invoiceRefundingPollJob.execute(message);
    }

    /**
     * 测试开票信息查询轮询Job
     * @param message message
     */
    @PostMapping("/testInvoiceQueryPollJob")
    public void testInvoiceQueryPollJob(@RequestBody String message) {
        invoiceQueryPollJob.execute(message);
    }

    @RequestMapping(value = "/testOfflineRepayJob", method = RequestMethod.POST)
    public void testOfflineRepayJob(@RequestBody @Valid String externalData) {
        offlineRepayJob.execute(externalData);
    }
    @GetMapping("/multipleBillDeductJob")
    public void test(){
        multipleBillDeductJob.execute("123");
    }

    @GetMapping("/testRepayIncomeJob")
    public String testRepayIncomeJob() {
        repayIncomeJob.execute("");

        return "SUCCESS";
    }

    /**
     * 测试自动
     * @param message message
     */
    @PostMapping("/receiveReconciliationRecreateOrderMessage")
    public void receiveReconciliationRecreateOrderMessage(@RequestBody RepairStepMessage message) {
        autoRecreateOrderConsumer.receiveReconciliationRecreateOrderMessage(message);
    }

    @RequestMapping(value = "/testRebuildFailOrderJob", method = RequestMethod.GET)
    public void testRebuildFailOrderJob() {
        rebuildFailOrderJob.execute("");
    }

    @RequestMapping(value = "/testBatchRebuildJob", method = RequestMethod.POST)
    public void testBatchRebuildJob(@RequestBody @Valid String externalData) {
        batchRebuildOrderJob.execute(externalData);
    }

    @RequestMapping(value = "/testUploadS3service", method = RequestMethod.GET)
    public void uploadS3servic(@RequestParam("bucketName") String bucketName, @RequestParam("folderName") String folderName, @RequestParam("fileName") String fileName) {
//        bucketName = "loan";
//        folderName = "/writeoff";
//        fileName = "/Users/lilongsheng/Desktop/HXBO20191104001.txt";
        File file = new File(fileName);
        boolean b = s3Service.uploadFile(bucketName, folderName, file);
        System.out.println("b = " + b);
    }

    @RequestMapping(value = "/testDownloadS3service", method = RequestMethod.GET)
    public void downloadS3service() throws Exception {
        String bucketName = "lattebank-loan-dev";
        String folderName = "remittance/excelTemplate";
        String fileName = "excelTemplate.xlsx";
        InputStream in = s3Service.downloadFile(bucketName, folderName, fileName);
        OutputStream out = new FileOutputStream("pdf.xlsx");
        try {
            IOUtils.copy(in, out);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RequestMapping(value = "/testDownloadTemplate", method = RequestMethod.GET)
    public void testDownloadTemplate(HttpServletResponse response) {
        chargeUpService.downloadTemplate(response);
    }


    @RequestMapping(value = "/testChargeUpPendingByPage", method = RequestMethod.GET)
    public GetPendingByPageResp testChargeUpPendingByPage(@Valid GetPendingByPageReq getPendingByPageReq) {
        return chargeUpService.getPendingByPage(getPendingByPageReq);
    }

    @RequestMapping(value = "/testCancelChargeUp", method = RequestMethod.POST)
    public void cancelChargeUp(@RequestBody @Valid CancelChargeUpReq cancelChargeUpReq) {
        chargeUpService.cancelChargeUp(cancelChargeUpReq);
    }

    @RequestMapping(value = "/testChargeUpRecord", method = RequestMethod.DELETE)
    public void deleteRecords(@RequestBody @Valid DeleteRecordReq deleteRecordReq) {
        chargeUpService.deleteRecord(deleteRecordReq);
    }

    @RequestMapping(value = "/testConfirmChargeUp", method = RequestMethod.POST)
    public void chargeUp(@RequestBody @Valid ConfirmChargeUpReq confirmChargeUpReq) {
        chargeUpService.startChargeUpWorkOrder(confirmChargeUpReq);
    }

    @Autowired
    private ExcelUtil excelUtil;

    @Autowired
    private ChargeUpTransLogService chargeUpTransLogService;

    @Autowired
    private ChargeUpPendingLogService chargeUpPendingLogService;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private NegotiateRepayCancelJob negotiateRepayCancelJob;

    @RequestMapping(value = "/testDealWithExcel", method = RequestMethod.GET)
    public void chargeUp() throws FileNotFoundException {
        String fileName = "测试数据1.xlsx";
        String path = "/Users/lilongsheng/Desktop/测试数据1.xlsx";
        File file = new File(path);
        FileInputStream in;
        System.out.println("LocalDateTime.now()1 = " + LocalDateTime.now());
        in = new FileInputStream(file);
        System.out.println("LocalDateTime.now()2 = " + LocalDateTime.now());

        Workbook wb = null;
        try {
            System.out.println("LocalDateTime.now()3 = " + LocalDateTime.now());
            wb = WorkbookFactory.create(in);
            System.out.println("LocalDateTime.now()4 = " + LocalDateTime.now());

        } catch (IOException e) {
            e.printStackTrace();
        }
        Sheet sheet = wb != null ? wb.getSheetAt(0) : null;
        List<ChargeUpPendingLog> chargeUpPendingLogs = excelUtil.setChargeUpPendingLogs(fileName, ParameterThreadLocal.getUid(), sheet).getRight();
        System.out.println("LocalDateTime.now()5 = " + LocalDateTime.now());

        if (CollectionUtils.isEmpty(chargeUpPendingLogs)) {
            return;
        }
        List<String> bankSerials = chargeUpPendingLogService.getBankSerials(chargeUpPendingLogs);
        List<String> bizSerials = chargeUpPendingLogService.getBizSerials(chargeUpPendingLogs);
        chargeUpPendingLogService.checkChargeUpPending(bankSerials, bizSerials);

        String bizSerial = chargeUpPendingLogService.saveChargeUpPendingLog(chargeUpPendingLogs);
        List<String> existBankSerials = overFlowPaymentService.checkBankSerial(bankSerials);
        if (CollectionUtils.isNotEmpty(existBankSerials)) {
            chargeUpPendingLogService.updateStatusByBankSerialAndBizSerial(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name(), Lists.newArrayList(ChargeUpStatusEnum.PREPARING.name()), ChargeUpConstants.BANK_SERIAL_DUPLLICATION, existBankSerials, bizSerial);
        }
        System.out.println("bizSerial = " + bizSerial);
    }

    @RequestMapping(value = "/testUpateChargeUpPendingStatusByBizSerial", method = RequestMethod.POST)
    public void testUpateChargeUpPendingStatusByBizSerial(@RequestBody @Valid ConfirmChargeUpReq confirmChargeUpReq) {
//        chargeUpPendingLogService.updateChargeUpPendingLog(confirmChargeUpReq);
    }

    @Autowired
    private OfflineRepayService offlineRepayService;
    @Autowired
    private OfflineRepayWorkOrderProcess offlineRepayWorkOrderProcess;

    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;

    @RequestMapping(value = "testOfflineRepay", method = RequestMethod.GET)
    public void testOfflineRepay(@Valid @NotBlank String workOrderNo) {
        pipelineTaskFactory.newPipelineTask(workOrderNo, PipelineTaskEnum.OFFLINE_REPAY_WORK_ORDER.toString(), offlineRepayWorkOrderProcess, workOrderNo).run();
//        pipelineTaskFactory.restoreTaskFromDatabase(workOrderNo).run();

    }

    @Autowired
    private ChargeOffService chargeOffService;

    @RequestMapping(value = "chargeOffBySystem", method = RequestMethod.GET)
    public void chargeOffBySystem(@RequestParam("workOrderNo") String workOrderNo) {
        chargeOffService.chargeOffBySystem(workOrderNo, ChargeSubTypeEnum.OFFLINE_REPAY_ORDER,true);

    }

    @Autowired
    private DelegatorBuildService delegatorBuildService;

//    @RequestMapping(value = "getWorkOrderDetail", method = RequestMethod.GET)
//    public void getWorkOrderDetail(@RequestParam("workOrderNo") String workOrderNo) {
//        delegatorBuildService.getWorkOrderDetail(workOrderNo);
//
//    }

    @RequestMapping(value = "testChargeOff", method = RequestMethod.GET)
    public void testChargeOff(@RequestParam("workOrderNo") String workOrderNo) {
        chargeOffService.chargeOffBySystem(workOrderNo, ChargeSubTypeEnum.OFFLINE_REPAY_ORDER, true);

    }

    @Autowired
    private AbortAccountAdjustJob abortAccountAdjustJob;

    @RequestMapping(value = "/abortAccountAdjustJob", method = RequestMethod.GET)
    public void abortAccountAdjustJob(@RequestParam("workOrderNos") String workOrderNos) {
        abortAccountAdjustJob.execute(workOrderNos);

    }

    @Autowired
    private RetryAccountAdjustJob retryAccountAdjustJob;

    @RequestMapping(value = "/retryAccountAdjustJob", method = RequestMethod.GET)
    public void retryAccountAdjustJob(@RequestParam("workOrderNos") String workOrderNos) {
        retryAccountAdjustJob.execute(workOrderNos);

    }


    @Autowired
    private AbortRepayReverseJob abortRepayReverseJob;

    @RequestMapping(value = "/abortRepayReverseJob", method = RequestMethod.GET)
    public void abortRepayReverseJob(@RequestParam("workOrderNos") String workOrderNos) {
        abortRepayReverseJob.execute(workOrderNos);

    }

    @Autowired
    private RetryRepayReverseJob retryRepayReverseJob;

    @RequestMapping(value = "/retryRepayReverseJob", method = RequestMethod.GET)
    public void retryRepayReverseJob(@RequestParam("workOrderNos") String workOrderNos) {
        retryRepayReverseJob.execute(workOrderNos);

    }

    @RequestMapping(value = "/abortOfflineWorkJob", method = RequestMethod.GET)
    public void abortOfflineWorkJob(@RequestParam("workOrderNos") String workOrderNos) {
        abortOfflineWorkJob.execute(workOrderNos);

    }

    @Autowired
    private CreateFailOrderService createFailOrderService;

    @RequestMapping(value = "/createFailOrderService", method = RequestMethod.GET)
    public void createFailOrderService(@RequestParam("workOrderNos") String workOrderNos) {
        String path = "/Users/lilongsheng/Desktop/百信40笔异常订单tohexin.xlsx";
        createFailOrderService.readExcel(path);

    }

    @Autowired
    private FixLoanDataService fixLoanDataService;

    @RequestMapping(value = "/fixLoanDataService", method = RequestMethod.GET)
    public void getStagePlan() {
        fixLoanDataService.run("ACCOUNT_ADJUST");

    }

    @Autowired
    private DealwithExcelService dealwithExcelService;

    @Autowired
    private RemittanceOrderInfoPendingRepository remittanceOrderInfoPendingRepository;

    @RequestMapping(value = "/analysisRemittanceExcel", method = RequestMethod.GET)
    public String analysisRemittanceExcel(@RequestParam("path") String path) throws IOException {
        path = "/Users/lilongsheng/Desktop/订单失效0921.xlsx";
        final File excelFile = new File(path);
        FileInputStream in = new FileInputStream(excelFile);
        Workbook wb = WorkbookFactory.create(in);
        Sheet sheet = wb.getSheetAt(0);
        String bank = "";
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings = dealwithExcelService.transToRemittancePendings("excelTemplate", sheet, bank);
        remittanceOrderInfoPendingRepository.batchInsertRecord(remittanceOrderInfoPendings);
        if (CollectionUtils.isEmpty(remittanceOrderInfoPendings)) {
            return null;
        } else {
            return remittanceOrderInfoPendings.get(0).getBizSerial();

        }
    }


    @Autowired
    private DockingAllocationCenterService dockingAllocationCenterService;

    @RequestMapping(value = "/dockingCenter", method = RequestMethod.POST)
    public void dockingCenter(@RequestBody @Valid DockingCenterTestBo bo) {
        ManualDeductionInput manualDeductionInput = ManualDeductionInput.builder().orderNo(bo.getOrderNo()).deductAmount(bo.getDeductAmount()).stagePlanNoList(bo.getStagePlanNos()).build();
        dockingAllocationCenterService.dockingRepayRule(bo.getTargetAmount(), manualDeductionInput);
    }

    @Autowired
    private CooperationWithChargeUpProxy cooperationWithChargeUp;

    @Autowired
    private RepayReverseProxy repayReverseProxy;

    @RequestMapping(value = "/cooperationWithChargeUp", method = RequestMethod.GET)
    public void cooperationWithChargeUp(@RequestParam("workOrderNo") String workOrderNo) {
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = repayReverseProxy.selectRecordByWorkOrderNo(workOrderNo);
        if (org.springframework.util.CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            throw new CjjClientException(12001, "该冲销工单号搜索不到对应记录");
        }
        workOrderRepayReverseWithBLOBs.removeIf(v -> !StringUtils.equals("SUCCESS", v.getStatus()));
        if (org.springframework.util.CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            return;
        }
        String enterprise = "shuhe";
        cooperationWithChargeUp.cooperationWithChargeUp(workOrderRepayReverseWithBLOBs, enterprise, ChargeSubTypeEnum.OFFLINE_REPAY_WORK);
    }

    @Autowired
    NormalToWriteOffOrSoldJob normalToWriteOffOrSoldJob;

    @RequestMapping(value = "/normalToWriteOffOrSoldJob", method = RequestMethod.GET)
    public void normalToWriteOffOrSoldJob(@RequestParam("externalData") String externalData) {
        normalToWriteOffOrSoldJob.execute(externalData);
    }

    @Autowired
    ManualDeductionConsumer manualDeductionConsumer;

    @RequestMapping(value = "/manualDeductionConsumer", method = RequestMethod.GET)
    public void manualDeductionConsumer() {
//        "userId": "jxd-09b6f32c35434d5c8af84f3e9eb62ad9",
//                "orderNo": "JX20191111077187",
//                "loanFeeNo": "SPPN_20191114215751_163",
//                "loanFeeTime": "2019-11-14 21:57:56",
//                "loanFee": 6560,
//                "status": 3,
//                "assetBank": "MNW",
//                "bizSerial": "8c75f6e7bf4f4629a5453ada8b18dd15",
//                "errorMessage": "OK"
        String userId = "";
        String orderNo = "";
        String loanFeeNo = "";
        String loanFeeTime = "2019-11-14 21:57:56";
        int loanFee = 5000;
        int status = 3;
        String assetBank = "MNW";
        String bizSerial = "1234567890";
        String errorMessage = "OK";

        KeFuLoanFeePayResult keFuLoanFeePayResult = KeFuLoanFeePayResult.builder()
                .userId(userId)
                .orderNo(orderNo)
                .loanFeeNo(loanFeeNo)
                .loanFeeTime(loanFeeTime)
                .loanFee(loanFee)
                .status(status)
                .assetBank(assetBank)
                .bizSerial(bizSerial)
                .errorMessage(errorMessage)
                .build();
        manualDeductionConsumer.receiveLoanFeeManualDeductionMsg(keFuLoanFeePayResult);
    }

    @Autowired
    private LoanAccountTranslator loanAccountTranslator;

    @RequestMapping(value = "/loanAccountTranslator", method = RequestMethod.GET)
    public void loanAccountTranslator() {
        String uid = "0a213d25-cfba-4312-948d-1a53aba45e18";
        String businessType = "HUGE_LOAN_LV2";

        loanAccountTranslator.getLimitResps(uid, StringUtils.isNotBlank(businessType) ? Lists.newArrayList(businessType) : null);
    }

    @Autowired
    private UpdateWorkNoJob updateWorkNoJob;

    @RequestMapping(value = "/updateWorkNoJob", method = RequestMethod.GET)
    public void updateWorkNoJob() {
        String bankserial = "";
        updateWorkNoJob.execute(bankserial);
    }

    @Autowired
    private ManualFixOfflineRepayJob manualFixOfflineRepayJob;

    @RequestMapping(value = "/manualFixOfflineRepayJob", method = RequestMethod.GET)
    public void manualFixOfflineRepayJob() {
        String dateStr = "OFFLINE_REPAY_20190804_0001";
        manualFixOfflineRepayJob.execute(dateStr);
    }

    @Autowired
    private TagBatchService tagBatchService;

    @RequestMapping(value = "/kyOrderPlanSync", method = RequestMethod.GET)
    public void kyOrderPlanSync(@RequestParam String externalData) {
        tagBatchService.kyOrderPlanSync(externalData);
    }

    @RequestMapping(value = "/tagBatchPushRetry", method = RequestMethod.POST)
    public void tagBatchPushRetry(@RequestBody String externalData) {
        tagBatchService.tagBatchPushRetry(externalData);
    }

    @RequestMapping(value = "/tagBatchPush", method = RequestMethod.GET)
    public void tagBatchPush(@RequestParam String externalData) {
        tagBatchService.tagBatchPush(externalData);
    }


    @Autowired
    private TagWorkOrderService tagWorkOrderService;

    @RequestMapping(value = "/checkTagManage", method = RequestMethod.GET)
    public void checkTagManage(@RequestParam String externalData) {
        FlowplusWorkOrderMsg flowplusWorkOrderMsg = new FlowplusWorkOrderMsg();
        flowplusWorkOrderMsg.setOrderNo(externalData);
        String status = "STATUS_APPROVED";
        String operatior = "lls";
        flowplusWorkOrderMsg.setStatus(status);
        flowplusWorkOrderMsg.setOperator(operatior);
        tagWorkOrderService.onReceiveFlowPlusMessage(flowplusWorkOrderMsg);
    }


    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @RequestMapping(value = "/getStagePlan", method = RequestMethod.GET)
    public void getStagePlan(@RequestParam String externalData) {
        String uid = "";
        String stagePlanNo = "";
        manualDeductionRpcService.getStagePlan(uid, stagePlanNo);
    }

    @Autowired
    private RefundOrderTrialService refundOrderTrialService;

    @RequestMapping(value = "/setExportData", method = RequestMethod.GET)
    public RefundTrialAOResp setExportData(@RequestParam String orderNo) {
        ArrayList<String> orderNos = Lists.newArrayList(orderNo);
        Integer partitionSize = 2;
        return refundOrderTrialService.setExportData(orderNos, partitionSize);
    }

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private NewTrialService newTrialService;

    @RequestMapping(value = "/isEarlySettlementFlag", method = RequestMethod.GET)
    public Boolean isEarlySettlementFlag() {
        String orderNo = "CH20191220000003";
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder().includePlan(true).orderNo(Lists.newArrayList(orderNo)).build());
        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        return newTrialService.isEarlySettlementFlag(ordersInfo);
    }

   /* @Autowired
    private ABSProcessDataJob absProcessDataJob;
    @RequestMapping(value = "/absProcessDataJob", method = RequestMethod.POST)
    public void absProcessDataJob(@RequestBody @Valid String bo) {
        absProcessDataJob.execute(bo);
    }
*/

    @Autowired
    private ABSDataLoadingJob absDataLoadingJob;

    @RequestMapping(value = "/absDataLoadingJob", method = RequestMethod.POST)
    public void absDataLoadingJob(@RequestBody @Valid String bo) {
        absDataLoadingJob.execute(bo);
    }

    @RequestMapping(value = "/testDownloadabsProcessDataJob", method = RequestMethod.GET)
    public void testDownloadabsProcessDataJob(@RequestParam("type") String type) throws Exception {
       /* String bucketName = "lattebank-loan-dev";
        String folderName = "remittance/excelTemplate";
        String fileName = "excelTemplate.xlsx";*/
        //        bucketName = "loan";
//        folderName = "/writeoff";
        String dealDate = DateUtil.convert2Str(new Date(), DateUtil.DATE_FORMAT_WITH_HYPHEN);
        //   String fileName = "/Users/moruihai/Desktop/HXBO20191104001.txt";
        //   s3Service.uploadFile(bucketName, "ABS_"+dealDate, ABSFileTypeEnum.APPLYINFO_DAT, inputStream, null);
        //  s3Service.uploadFile(bucketName, "ABS_"+dealDate, ABSFileTypeEnum.APPLYINFO_OK, inputStreamOK, null);
        ABSFileTypeEnum file = ABSFileTypeEnum.valueOf(type);

        InputStream in = s3Service.downloadFile("lattebank-loan-dev", "ABS_" + dealDate, file.getDataName());
        InputStream in1 = s3Service.downloadFile("lattebank-loan-dev", "ABS_" + dealDate, file.getOkName());

//
        OutputStream out = new FileOutputStream("/Users/moruihai/Documents/小贷ABS/file/" + file.getDataName());
        OutputStream out1 = new FileOutputStream("/Users/moruihai/Documents/小贷ABS/file/" + file.getOkName());

        try {
            IOUtils.copy(in, out);

            IOUtils.copy(in1, out1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @RequestMapping(value = "/testAbsGenerateDate", method = RequestMethod.POST)
    public void testAbsGenerateDate(@RequestBody @Valid List<ABSProcessDataBo> absProcessDataBoss) {
        parse(absProcessDataBoss);
        // dataProcessService.batchInsert(absProcessDataBoss,0L);
    }

    private void parse(List<ABSProcessDataBo> absProcessDataBoss) {
        if (CollectionUtils.isEmpty(absProcessDataBoss)) {
            return;
        }
        String pwd = "b4450bdee63089a2";
        BigDecimal totalAmount = new BigDecimal(0);
        int totalRow = 0;
        for (ABSProcessDataBo item : absProcessDataBoss) {
            if (item.getBizType().equals(ABSFileTypeEnum.APPLYINFO.getType())) {
                ABSLoanInfoBo applyInfo = JSON.parseObject(item.getBizContext(), ABSLoanInfoBo.class);
               /* applyInfo.setAPPLICANTNAME(AesForAbsUtil.EnEvaluate(applyInfo.getAPPLICANTNAME(),pwd));
                applyInfo.setCERTID(AesForAbsUtil.EnEvaluate(applyInfo.getCERTID(),pwd));
                applyInfo.setMOBILETELEPHONE(AesForAbsUtil.EnEvaluate(applyInfo.getMOBILETELEPHONE(),pwd));
                applyInfo.setDERECTMEMCOMPNAME1(AesForAbsUtil.EnEvaluate(applyInfo.getDERECTMEMCOMPNAME1(),pwd));
                applyInfo.setDERECTMEMTEL1(AesForAbsUtil.EnEvaluate(applyInfo.getDERECTMEMTEL1(),pwd));
                applyInfo.setLINKMAN(AesForAbsUtil.EnEvaluate(applyInfo.getLINKMAN(),pwd));
                applyInfo.setLINKMANTEL(AesForAbsUtil.EnEvaluate(applyInfo.getLINKMANTEL(),pwd));
                applyInfo.setRECIEVEACCOUNTNAME(AesForAbsUtil.EnEvaluate(applyInfo.getRECIEVEACCOUNTNAME(),pwd));
                applyInfo.setRECIEVEACCOUNTNO(AesForAbsUtil.EnEvaluate(applyInfo.getRECIEVEACCOUNTNO(),pwd));
                applyInfo.setPERSONHACOUNTNAME1(AesForAbsUtil.EnEvaluate(applyInfo.getPERSONHACOUNTNAME1(),pwd));
                applyInfo.setPERSONHACOUNTNUM1(AesForAbsUtil.EnEvaluate(applyInfo.getPERSONHACOUNTNUM1(),pwd));
*/
                try {
                    // BigDecimal appltAmt = new BigDecimal(applyInfo.getLOANAPPROVEMONEY());
                    totalAmount = totalAmount.add(new BigDecimal(applyInfo.getLOANAPPROVEMONEY()));
                    totalRow++;
                    String sb = AccountingOperationUtil.reflect(applyInfo);
                    item.setBizContext(sb);
                } catch (Exception e) {

                }

            } else if (item.getBizType().equals(ABSFileTypeEnum.PAYSCHEDULEINFO.getType())) {
                ABSStagePlanBo stagePlanBo = JSON.parseObject(item.getBizContext(), ABSStagePlanBo.class);
                try {
                    totalAmount = totalAmount.add(new BigDecimal(stagePlanBo.getSHOULDTOTALMONEY()));
                    totalRow++;
                    String sb = AccountingOperationUtil.reflect(stagePlanBo);
                    item.setBizContext(sb);

                } catch (Exception e) {
                }

            } else if (item.getBizType().equals(ABSFileTypeEnum.PAYBACKINFO.getType())) {
                ABSRepayInfo repayInfo = JSON.parseObject(item.getBizContext(), ABSRepayInfo.class);
                /*repayInfo.setACCOUNTNO(AesForAbsUtil.EnEvaluate(repayInfo.getACCOUNTNO(),pwd));*/
                try {
                    totalAmount = totalAmount.add(new BigDecimal(repayInfo.getREALTOTALMONEY()));
                    totalRow++;
                    String sb = AccountingOperationUtil.reflect(repayInfo);
                    item.setBizContext(sb);

                } catch (Exception e) {

                }

            } else if (item.getBizType().equals(ABSFileTypeEnum.BUYBACKINFO.getType())) {
                ABSRebackInfo repayInfo = JSON.parseObject(item.getBizContext(), ABSRebackInfo.class);
                try {
                    totalAmount = totalAmount.add(new BigDecimal(repayInfo.getBUYBACKAMOUNT()));
                    totalRow++;
                    String sb = AccountingOperationUtil.reflect(repayInfo);
                    item.setBizContext(sb);
                } catch (Exception e) {

                }

            }
        }

        String outContextOK = "nums=" + totalRow + "~@~" +
                "totalamount=" + totalAmount + "";
        ABSProcessDataBo absProcessDataBoOk = ABSProcessDataBo.builder()
                .bathNo(absProcessDataBoss.get(0).getBathNo())
                .dealDate(absProcessDataBoss.get(0).getDealDate())
                .bizType(absProcessDataBoss.get(0).getBizType() + "Col")
                .bizContext(outContextOK).busiSerial(absProcessDataBoss.get(0).getBizType() + "Col")
                .build();
        absProcessDataBoss.add(absProcessDataBoOk);

    }

    @Autowired
    private ABSLoanInfoJob absLoanInfoJob;

    @RequestMapping(value = "/absLoanInfoJob", method = RequestMethod.POST)
    public void absLoanInfoJob(@RequestBody @Valid String bo) {
        absLoanInfoJob.execute(bo);
    }

    @Autowired
    private ABSPayInfoJob absPayInfoJob;

    @RequestMapping(value = "/absPayInfoJob", method = RequestMethod.POST)
    public void absPayInfoJob(@RequestBody @Valid String bo) {
        absPayInfoJob.execute(bo);
    }


    @Autowired
    private cn.caijiajia.accountingoperation.service.recreate.pipeline.LoanTryOrderProcess loanTryOrderProcess;

    @RequestMapping(value = "testCallLoanCreateOrder", method = RequestMethod.GET)
    public void testCallLoanCreateOrder(@Valid @NotBlank String workOrderNo) {
        pipelineTaskFactory.newPipelineTask(workOrderNo, PipelineTaskEnum.RECREATE_WORK_ORDER.toString(), loanTryOrderProcess, workOrderNo).run();

    }

    @RequestMapping(value = "testRetryPipeline", method = RequestMethod.GET)
    public void testRetryPipelne(@Valid @NotBlank String taskSerial) {
        pipelineTaskFactory.restoreTaskFromDatabase(taskSerial).run();
    }


    @Autowired
    private FileUploadService fileUploadService;

    @ApiOperation("上传模板")
    @RequestMapping(value = "/upload-tmp", method = RequestMethod.POST)
    public String uploadAndSaveFile(@RequestParam("file") MultipartFile multipartFile,
                                    @RequestParam("folder") String folder) {
        String batchNo = UUID.randomUUID().toString();
        fileUploadService.upload(batchNo, folder, multipartFile);
        return batchNo;
    }


    @RequestMapping(value = "/fixDataJob", method = RequestMethod.POST)
    public void fixDataJob(@RequestBody String bo) {
        fixDataJob.execute(bo);
    }


    @Autowired
    private SyncOfflineReserveRepayInfoJob syncOfflineReserveRepayInfoJob;


    @RequestMapping(value = "/syncOfflineReserveRepayInfoJobTest", method = RequestMethod.POST)
    public void syncOfflineReserveRepayInfoJobTest(@RequestBody String externalData) {
        syncOfflineReserveRepayInfoJob.execute(externalData);
    }

    @Autowired
    private MatchOfflineReserveRepayInfoJob matchOfflineReserveRepayInfoJob;
    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private OfflineRepayResultProcess offlineRepayResultProcess;
    @Autowired
    private OfflineRepayReserveBuilderService builderService;
    @Autowired
    private ChargeOffProcessService chargeOffProcessService;
    @Autowired
    private HandleOfflineReserveRepayProcessJob handleOfflineReserveRepayProcessJob;
    @Autowired
    private OfflineRepayApplyProcess offlineRepayApplyProcess;
    @Autowired
    private NoticeCoreService noticeCoreService;


    private OfflineRepayReserveContext buildContext(Long id) {
        OfflineRepayReserveProcess process = offlineRepayReserveProcessMapper.selectByPrimaryKey(id);
        OfflineRepayReserveContext context = builderService.build(process, true);
        return context;
    }

    /**
     * 线下还款 - match匹配
     */
    @GetMapping("/test/matchOfflineReserveRepayInfoJob")
    public void matchOfflineReserveRepayInfoJob(@RequestParam Long id) {
//        Long id = 598L;
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineReserveQueryService.selectByPrimaryKey(id);
        matchOfflineReserveRepayInfoJob.process(offlineRepayReserveProcess);
//        matchOfflineReserveRepayInfoJob.queryNeedHandleData(null, null, 10);
    }


    /**
     * 批量match
     */
    @GetMapping(value = "/matchOfflineReserveRepayInfoJobTest")
    public void matchOfflineReserveRepayInfoJobTest() {
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses =
                matchOfflineReserveRepayInfoJob.queryNeedHandleData(1, 0, 10);
        offlineRepayReserveProcesses.forEach(offlineRepayReserveProcess -> {
            matchOfflineReserveRepayInfoJob.process(offlineRepayReserveProcess);
        });
    }


    /**
     * 线下还款- 线下还款提交RE
     */
    @GetMapping("offlineRepayApplyProcess")
    public void OfflineRepayApplyProcess(@RequestParam Long id) {
        OfflineRepayReserveContext context = buildContext(id);
        offlineRepayApplyProcess.process(null, context);
    }

    /**
     * 还享花-线下还款- 线下还款提交RE
     */
    @GetMapping("enjoyOfflineRepayApplyProcess")
    public void enjoyOfflineRepayApplyProcess(@RequestParam Long id) {
        OfflineRepayReserveContext context = buildContext(id);
        enjoyOfflineRepayApplyProcess.process(null, context);
    }


    /**
     * 线下还款-RE结果-节点
     */
    @GetMapping("/offlineRepayResultProcess")
    public void offlineRepayResultProcess(@RequestParam Long id) {
        OfflineRepayReserveContext context = buildContext(id);
        offlineRepayResultProcess.process(null, context);
    }

    /**
     * 线下还款-docking-节点
     *
     * @param id
     */
    @GetMapping("offlineRepayDockingProcess")
    public void offlineRepayDockingProcess(@RequestParam Long id) {
        OfflineRepayReserveContext context = buildContext(id);
        offlineRepayDockingProcess.process(null, context);
    }

    /**
     * 线下还款-销账-节点
     *
     * @param id
     */
    @GetMapping("offlineRepayChargeOffProcess")
    public void offlineRepayChargeOffProcess(@RequestParam Long id) {
        OfflineRepayReserveContext context = buildContext(id);
        offlineRepayChargeOffProcess.process(null, context);
    }

    /**
     * 通知核心
     *
     * @param id
     */
    @GetMapping("/noticeCore")
    public void noticeCore(@RequestParam Long id) {
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineReserveQueryService.selectByPrimaryKey(id);
        noticeCoreService.noticeCore(offlineRepayReserveProcess, Constants.INNER_INVOKE);
    }


    /**
     * 启动-线下还款流程bizflow
     */
    @GetMapping(value = "/handleOfflineReserveRepayProcessJob")
    public void handleOfflineReserveRepayProcessJob() {
        Long id = 550L;
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineReserveQueryService.selectByPrimaryKey(id);
        handleOfflineReserveRepayProcessJob.process(offlineRepayReserveProcess);
    }


    @GetMapping(value = "/senMail")
    public void sendEmail() {
        operationProducer.sendRepayEmail(null);
    }

    @GetMapping(value = "/sendRepaySuccessSms")
    public void sendRepaySuccessSms() {
//        operationProducer.sendRepaySuccessSms(null);
    }

    @GetMapping(value = "/sendRepayFailSms")
    public void sendRepayFailSms() {
//        operationProducer.sendRepayFailSms(null);
    }

    @GetMapping("/queryNeedHandleData")
    public void queryNeedHandleData() {
        List<ManualDeductDataRecord> manualDeductDataRecords = handleManualDeductHandleStatusJob.queryNeedHandleData(null, null, 10);
        for (ManualDeductDataRecord manualDeductDataRecord : manualDeductDataRecords) {
            handleManualDeductHandleStatusJob.process(manualDeductDataRecord);
        }

    }

    @GetMapping("/manualDeductSubmitTCJRProcess")
    public void manualDeductSubmitTCJRProcess() {
        String orderNo = "AS202108121000070";
        ManualDeductContext manualDeductContext = new ManualDeductContext();
        manualDeductContext.setSceneCode("test2");
        manualDeductContext.setDeductNo("Test002");
        manualDeductContext.setBatchNo(UUID.randomUUID().toString());
        ManualDeductionSubmitReq submitReq = new ManualDeductionSubmitReq();
        submitReq.setUid("a7e1c959-01f9-49cf-b27e-ec10465a22f3");
        submitReq.setDeductAmount(101);
        submitReq.setDeductCardId("5e7c0c3e-c113-42a3-9163-1180c2b7b840");
        submitReq.setDeductTag("A");
        submitReq.setOperator("测试用的1");
        submitReq.setIsRequired("Y");
        List<TrailOrderInfo> trailOrderInfoList = new ArrayList<>();
        // 要还的订单
        TrailOrderInfo trailOrderInfo = new TrailOrderInfo();
        trailOrderInfo.setOrderNo(orderNo);
        trailOrderInfo.setStagePlanNo("CH2021032410000690600");
        trailOrderInfoList.add(trailOrderInfo);
        submitReq.setTrailOrderInfoList(trailOrderInfoList);
        manualDeductContext.setSubmitReq(submitReq);
        manualDeductSubmitTCJRProcess.process(null, manualDeductContext);
    }

    @GetMapping("/queryTcjrNeedHandleData")
    public void queryTcjrNeedHandleData() {
        // 时间转化，查询N小时前的数据
        ManualDeductDataRecordExample example = new ManualDeductDataRecordExample();
        ManualDeductDataRecordExample.Criteria criteria = example.createCriteria();
        criteria.andHandleStatusIn(ManualDeductResultEnum.getNotFinalStatus()).andIdIn(Arrays.asList(12L));

        List<ManualDeductDataRecord> manualDeductDataRecords = manualDeductDataRecordMapper.selectByExample(example);
        manualDeductDataRecords.forEach(manualDeductDataRecord -> {
            handleManualDeductHandleStatusJob.process(manualDeductDataRecord);
        });
    }

    @GetMapping("sendSms")
    public void sendSms() {
        Long id = 854L;
        OfflineRepayReserveProcess offlineRepayReserveProcess = offlineRepayReserveProcessMapper.selectByPrimaryKey(id);
        // 查询核心预约信息
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(offlineRepayReserveProcess.getReserveNo())
                .getOfflineRepayReserveInfoItem();
        sendRepaySmsMsgService.sendSms(offlineRepayReserveProcess, offlineRepayReserveInfoItem);
    }

    /**
     * AO-工单调账发起-模拟bizflow节点
     */
    @GetMapping("/accountAdjustApplyService")
    public void accountAdjustApplyService(@RequestParam String reserveNo) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveNo);
        OfflineRepayReserveProcess process = new OfflineRepayReserveProcess();
        process.setReserveNo(repayDetail.getReserveNo());
        OfflineRepayReserveContext context = new OfflineRepayReserveContext(process, repayDetail);
        accountAdjustApplyService.applyAdjust(context);
    }

    @GetMapping("/test02")
    public void TestJson() {
//         /Users/admin/Documents/rede.txt， option + command +c ,mac复制文件路径，并将文件格式设置成文本
//        String str = readFileByLines("/Users/admin/Documents/rede.txt");
//        StageOrdersResp stageOrdersResp = JSON.parseObject(str, StageOrdersResp.class);
//        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
//        ManualDeductCommonService manualDeductCommonService = new ManualDeductCommonService();
//        manualDeductCommonService.filterCondition(ordersInfoList, new ManualDeductInfoQueryReq(), new CustomerInfoRes(), true);
    }

    /**
     * 获取银行流水自动挂帐
     */
    @PostMapping("/getBankFlowToChargeUpJob")
    public void getBankFlowToChargeUpJob(@RequestBody String str) {
        getBankFlowToChargeUpJob.execute(str);
    }

    /**
     * 根据业务类型查询产品组
     */
    @GetMapping("/queryProductGroupCd")
    public PFProductGroupItem queryProductGroupCd() {
        return tnqBillClientProxy.queryProductGroupCd(BusinessTypeEnum.ENJOY_PAY);
    }

    /**
     * 人工扣款更新RE返回结果
     */
    @GetMapping("/updateManualDeductResult")
    public void updateManualDeductResult() {
        String deductExecNo = "bd0720a5-5397-4497-918f-bfdf1fb532c8";
        String str = "{\"uid\":\"5f2c5d77-5ef7-4222-95a7-c12ce1d4b030\",\"bizSerial\":\"bd0720a5-5397-4497-918f-bfdf1fb532c8\",\"repayApplyNo\":\"143ac5cb-652c-4e60-8a42-120b765bc63a\",\"lockSerial\":\"143ac5cb-652c-4e60-8a42-120b765bc63a\",\"repayType\":\"BY_AMOUNT\",\"repayWay\":\"MANUAL_DEDUCT\",\"repayTag\":\"\",\"repayAmount\":34597,\"successAmount\":0,\"failureAmount\":34597,\"status\":\"FAILURE\",\"repayApplySplit\":false,\"requestSource\":\"accountingoperation\",\"stageOrderNoList\":[],\"stagePlanNoList\":[],\"stagePlanItemList\":[],\"repayDetailList\":[{\"orderNo\":null,\"stagePlanNo\":\"-\",\"billNo\":null,\"repayChannel\":null,\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"deductStatus\":\"RECORD_FAILED\",\"deductDesc\":\"入账失败\",\"repayAmount\":null,\"principle\":null,\"fee\":null,\"lateFee\":null,\"interest\":null,\"warrantyFee\":null,\"earlySettleFee\":null}],\"message\":\"还款失败，由于无可用的还款渠道\",\"extInfoMap\":{\"sceneCode\":\"usr_mdt\",\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"assetType\":\"heavyAsset\",\"billNoList\":\"[\\\"202111\\\"]\"},\"createAt\":1640250851000,\"updateAt\":1640250851000}";
        RepayApplyResultResp repayApplyResultResp = JSON.parseObject(str, RepayApplyResultResp.class);
        manualDeductCommonService.updateManualDeductResult(repayApplyResultResp, deductExecNo);
    }

    @PostMapping("/manualAccountAdjustService")
    public void manualAccountAdjustService(@RequestBody Map<String, String> externalData) {
        manualAccountAdjustService.manualAdjust(externalData.get("externalData"));
    }


    @GetMapping("/checkCapitalAllocationCenterRule")
    public void checkCapitalAllocationCenterRule() {
        accountAdjustService.checkCapitalAllocationCenterRule(null, null);
    }

    @PostMapping("/receiveFlowplusMessage")
    public void receiveFlowplusMessage(@RequestBody String flowplusWorkOrderMsg) {
        accountingoperationConsumer.receiveFlowplusMessage(flowplusWorkOrderMsg);
    }

    @PostMapping("/handleReductionSignResultMsg")
    public void receiveFlowplusMessage(@RequestBody ReductionSignResultMsg message) {
        reductionSignResultConsumer.handleReductionSignResultMsg(message);
    }

    @GetMapping("/adjustAutoUpJob")
    public void adjustAutoUpJob() {
        List<AccountAdjustAutoPlan> accountAdjustAutoPlans = adjustAutoUpJob.queryNeedHandleData(null, null, 1);
        accountAdjustAutoPlans.forEach(accountAdjustAutoPlan -> adjustAutoUpJob.process(accountAdjustAutoPlan));
    }


    /**
     * 人工扣款-消息测试
     */
    @GetMapping("/sendDeductMsg")
    public void sendDeductMsg() {
        String uid = "291d919d-fc9d-408b-ab47-162050387103";
        String str = "{\"uid\":\"291d919d-fc9d-408b-ab47-162050387103\",\"bizSerial\":\"7881c259-ba07-4b70-983b-30015a9e4a82\",\"repayApplyNo\":\"36f5cdb5-2a19-43ff-bb69-92269bc3dff4\",\"lockSerial\":\"36f5cdb5-2a19-43ff-bb69-92269bc3dff4\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"AO_OFFLINE\",\"repayTag\":\"\",\"repayAmount\":67437,\"successAmount\":0,\"failureAmount\":67437,\"status\":\"FAILURE\",\"repayApplySplit\":false,\"requestSource\":\"accountingoperation\",\"stageOrderNoList\":[\"CH202204081000020\"],\"stagePlanNoList\":[\"CH2022040810000200602\",\"CH2022040810000200603\",\"CH2022040810000200604\",\"CH2022040810000200605\"],\"stagePlanItemList\":[{\"stagePlanNo\":\"CH2022040810000200602\",\"stageOrderNo\":\"CH202204081000020\",\"amount\":16692},{\"stagePlanNo\":\"CH2022040810000200603\",\"stageOrderNo\":\"CH202204081000020\",\"amount\":16748},{\"stagePlanNo\":\"CH2022040810000200604\",\"stageOrderNo\":\"CH202204081000020\",\"amount\":16915},{\"stagePlanNo\":\"CH2022040810000200605\",\"stageOrderNo\":\"CH202204081000020\",\"amount\":17082}],\"repayDetailList\":[{\"orderNo\":null,\"stagePlanNo\":\"-\",\"billNo\":null,\"repayChannel\":\"SNBANK\",\"payChannel\":\"DOCKING\",\"payType\":\"FUND_OFFLINE_PAY\",\"deductStatus\":\"RECORD_FAILED\",\"deductDesc\":\"入账失败\",\"repayAmount\":null,\"principle\":null,\"fee\":null,\"lateFee\":null,\"interest\":null,\"warrantyFee\":null,\"earlySettleFee\":null}],\"rebackAmount\":null,\"rebackCardNo\":null,\"rebackChannel\":null,\"reduceAmount\":0,\"standardCodeList\":[\"P999999\"],\"message\":\"还款校验不通过:资方不允许跳期还款\",\"extInfoMap\":{\"sceneCode\":\"off_aut_rep\",\"extRepayType\":\"OFFLINE\",\"fundOfflinePayParams\":\"{\\\"dockingSubmitAmt\\\":\\\"100111\\\",\\\"repayAccount\\\":\\\"621712345678901\\\",\\\"repayAccountName\\\":\\\"lisi\\\"}\",\"assetType\":\"heavyAsset\"},\"createAt\":1650251751000,\"updateAt\":1650251821000}";
        RepayApplyResultResp repayApplyResultResp = JSON.parseObject(str, RepayApplyResultResp.class);

        manualDeductCommonService.sendDeductMsg(uid, "test", "test001", repayApplyResultResp, null);
    }

    /**
     * 调账结清，推送到资金组
     *
     * @param workOrderNo 调账工单号
     */
    @GetMapping("adjustSettleSendBankgateway")
    public void adjustSettleSendBankgateway(@RequestParam String workOrderNo) {
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
        AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
        accountAdjustOrderReq.setOrderNo(order.getOrderNo());// CH202204151000018
        accountAdjustOrderReq.setAdjustSerial(UUID.randomUUID().toString());
//        accountAdjustService.adjustSettleSendBankgateway(accountAdjustOrderReq, workOrderNo);
    }


    /**
     * 模拟匹配挂帐流水
     *
     * @param reserveNo
     * @return
     */
    @GetMapping("getOverFlowPayment")
    public List<OverFlowPayment> getOverFlowPayment(@RequestParam String reserveNo) {
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveNo);

        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setUid(repayDetail.getOfflineRepayReserveInfoItem().getUid());

        return matchOfflineReserveRepayInfoService.getOverFlowPayment(reserveProcess, repayDetail, true);
    }

    /**
     * 人工扣款-模拟批量处理流程
     */
    @GetMapping("batchSubmit")
    public void batchSubmit(@RequestParam Integer shardingTotal, @RequestParam Integer shardingItem) {
        manualDeductBatchService.batchSubmit(shardingTotal, shardingItem, null);
    }

    /**
     * 查询资金组assetid
     *
     * @param req
     * @return
     */
    @PostMapping("/getStageOrder")
    public String getStageOrder(@RequestBody GetStageOrderReq req) {
        return refundRepository.bankGatewayGetStageOrder(req.getUid(), req.getOrderNo(), req.getBank());
    }

    /**
     * 模拟-积分调整job
     * @param externalData
     */
    @GetMapping("pointAdjustJob")
    public void pointAdjustJob(@RequestParam(value = "externalData") String externalData){
        pointAdjustJobService.execute(externalData);
    }

    /**
     * 获取默认卡
     * @param uid
     * @param businessType
     * @param bank
     * @param channel
     * @return
     */
    @GetMapping("/testQueryDefaultCard")
    public DefaultDebitCardBo testQueryDefaultCard(@RequestParam("uid") String uid,
                                                   @RequestParam("businessType") String businessType,
                                                   @RequestParam("bank") String bank,
                                                   @RequestParam("channel") String channel){
        return cardCommonService.getDefaultDebitCardV2(uid, businessType, bank, channel);
    }


    /**
     * 以行为单位读取文件，常用于读面向行的格式化文件
     */
    private static String readFileByLines(String fileName) {
        StringBuffer sb = new StringBuffer();
        try {
            BufferedReader in = new BufferedReader(new FileReader(fileName));
            while (in.ready()) {
                sb = (new StringBuffer(in.readLine()));
            }
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return sb.toString();
    }


    // 元旦，为了海尔无缘调增，做的模版，执行job: manualAccountAdjustJob，海尔消金助贷业务，因调账工单不支持无缘调增，业务需要后台手动调账提前结清手续费
    public static void main(String[] args) {
        try {
            // to do
            List<Map<String, String>> maps = redExcel("/Users/maxinyu/Desktop/海尔提前结清手续费-无缘调增登记模版.xlsx");
            List<AccountAdjustOrderReq> accountAdjustOrderReqs = new ArrayList<>();
            maps.forEach(stringStringMap -> {
                List<AccountAdjustOrderReq.AdjustPlan> planList = new ArrayList<>();

                AccountAdjustOrderReq accountAdjustOrderReq = new AccountAdjustOrderReq();
                accountAdjustOrderReq.setAdjustSerial(UUID.randomUUID().toString());
                accountAdjustOrderReq.setOrderNo(stringStringMap.get("订单号"));

                AccountAdjustOrderReq.AdjustPlan adjustPlan = new AccountAdjustOrderReq.AdjustPlan();
                adjustPlan.setStagePlanNo(stringStringMap.get("分期号"));

                List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = new ArrayList<>();
                AccountAdjustOrderReq.AdjustDetail adjustDetail = new AccountAdjustOrderReq.AdjustDetail();
                //To-DO（调账方向修改）
                adjustDetail.setDirection(AccountAdjustOrderDirectionEnum.DOWN);
                //To-DO（调账成分修改）
                adjustDetail.setComponents(ComponentsEnum.INTEREST);
                adjustDetail.setAmount(Integer.parseInt(stringStringMap.get("调增提前结清手续费金额(单位分)"))); // to do
                adjustDetails.add(adjustDetail);

                adjustPlan.setAdjustDetails(adjustDetails);
                planList.add(adjustPlan);
                accountAdjustOrderReq.setPlanList(planList);

                accountAdjustOrderReqs.add(accountAdjustOrderReq);
            });
            maps.forEach(System.out::println);
            System.out.println(JSON.toJSONString(accountAdjustOrderReqs));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取excel内容
     * <p>
     * 用户模式下：
     * 弊端：对于少量的数据可以，单数对于大量的数据，会造成内存占据过大，有时候会造成内存溢出
     * 建议修改成事件模式
     */
    public static List<Map<String, String>> redExcel(String filePath) throws Exception {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new Exception("文件不存在!");
        }
        InputStream in = new FileInputStream(file);

        // 读取整个Excel
        XSSFWorkbook sheets = new XSSFWorkbook(in);
        // 获取第一个表单Sheet
        XSSFSheet sheetAt = sheets.getSheetAt(0);
        ArrayList<Map<String, String>> list = new ArrayList<>();

        //默认第一行为标题行，i = 0
        XSSFRow titleRow = sheetAt.getRow(0);
        // 循环获取每一行数据
        for (int i = 1; i < sheetAt.getPhysicalNumberOfRows(); i++) {
            XSSFRow row = sheetAt.getRow(i);
            LinkedHashMap<String, String> map = new LinkedHashMap<>();
            // 读取每一格内容
            for (int index = 0; index < row.getPhysicalNumberOfCells(); index++) {
                XSSFCell titleCell = titleRow.getCell(index);
                XSSFCell cell = row.getCell(index);
                // cell.setCellType(XSSFCell.CELL_TYPE_STRING); 过期，使用下面替换
                cell.setCellType(CellType.STRING);
                if (cell.getStringCellValue().equals("")) {
                    continue;
                }
                map.put(getString(titleCell), getString(cell));
            }
            if (map.isEmpty()) {
                continue;
            }
            list.add(map);
        }
        return list;
    }

    /**
     * 把单元格的内容转为字符串
     *
     * @param xssfCell 单元格
     * @return String
     */
    public static String getString(XSSFCell xssfCell) {
        if (xssfCell == null) {
            return "";
        }
        if (xssfCell.getCellTypeEnum() == CellType.NUMERIC) {
            return String.valueOf(xssfCell.getNumericCellValue());
        } else if (xssfCell.getCellTypeEnum() == CellType.BOOLEAN) {
            return String.valueOf(xssfCell.getBooleanCellValue());
        } else {
            return xssfCell.getStringCellValue();
        }
    }

    /**
     * 上传网银流水接口
     * @param multipartFile
     * @param reconciliationNo
     * @throws IOException
     */
    @PostMapping(value = "/uploadOnlineBankStatements")
    public void uploadOnlineBankStatements(@RequestPart("file") MultipartFile multipartFile,
                                           @RequestParam("reconciliationNo") String reconciliationNo) throws IOException {
        reconciliationService.uploadOnlineBankStatements(multipartFile,reconciliationNo);
    }

    /**
     * 预约失败通知
     */
    @PostMapping("/testOfflineReserveRepayNotifyJob")
    public void testOfflineReserveRepayNotifyJob(@RequestBody String externalData){
        offlineReserveRepayNotifyJob.execute(externalData);
    }

    /**
     * 预约退款中状态数据
     * @param externalData
     */
    @PostMapping("/testRefundResultSyncJob")
    public void testRefundResultSyncJob(@RequestBody String externalData){
        refundResultSyncJob.execute(externalData);
    }

    /**
     * 银企退款job
     * @param externalData
     */
    @PostMapping("/testRefundBankEntrprisesJob")
    public void testRefundBankEntrprisesJob(@RequestBody String externalData) {
        refundBankEntrprisesJob.execute(externalData);
    }

    @PostMapping("/testOverFlowPaymentControlReleaseJob")
    public void testOverFlowPaymentControlReleaseJob(@RequestBody String externalData) {
        overFlowPaymentControlReleaseJob.execute(externalData);
    }

    @PostMapping("/testChargeRefund")
    public void testChargeRefund(@RequestBody FlowplusWorkOrderMsg message) {
        refundService.onReceiveFlowplusMessage(message, ChargeSubTypeEnum.OVERPAY_REFUND_WORK);
    }

    @GetMapping("/testUploadAndSaveFile")
    public void testDate(@RequestParam("path") String path) throws IOException {
        FileInputStream inputStream = new FileInputStream(new File(path));
        MultipartFile multipartFile = new MockMultipartFile("挂销账.xlsx", "挂销账.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", inputStream);
        UploadAndSaveFileResp uploadAndSaveFileResp = chargeUpService.uploadAndSaveFile(multipartFile);
        System.out.println(uploadAndSaveFileResp);
    }

    @Autowired
    private MarkTagService markTagService;

    @PostMapping("/testMarkTagFile")
    public UploadAndSaveFileResp testMarkTagFile(@RequestBody String externalData) throws IOException {
        JSONObject json = JSONObject.parseObject(externalData);
        String path = json.getString("path");
        String tagGroup = json.getString("tagGroup");
        String tagTypeDetail = json.getString("tagTypeDetail");
        FileInputStream fileInputStream = new FileInputStream(new File(path));
        MultipartFile multipartFile = new MockMultipartFile("处置标0526.xlsx","处置标0526.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", fileInputStream);
        UploadAndSaveFileResp uploadAndSaveFileResp = markTagService.uploadAndSaveFile(multipartFile, tagGroup, tagTypeDetail);
        return uploadAndSaveFileResp;
    }

    @PostMapping("/testBatchInsert")
    public void testBatchInsert(@RequestBody List<Integer> ids) {
        overFlowPaymentService.testBatchInsert(ids);
    }

    @PostMapping("/testCheckManualDeductTime")
    public void testCheckManualDeductTime() {
        manualDeductCommonService.checkManualDeductTime(null);
    }

    @PostMapping("/testNegotiateRepayCancelJob")
    public JobResult execute(@RequestBody String externalData) {
        return negotiateRepayCancelJob.execute(externalData);
    }

    @PostMapping("/testCheckOffLineReverseRepay")
    public void testCheckOffLineReverseRepay(@RequestParam("uid") String uid, @RequestParam("orderNo") String orderNo) {
        // 线下还款预约-检查是否可还
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill(uid, orderNo, RangeType.L);
        negotiateRepayService.validateOfflineReserveRepay(loanInfoNewItemFeignV2);
    }

    @PostMapping("/testValidOrder")
    public void testValidOrder(@RequestParam("uid") String uid, @RequestParam("orderNo") String orderNo) {
        // 协商还款订单校验
        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = billClientProxy.findByUidBill(uid, orderNo, RangeType.L);
        negotiateRepayService.validOrder(loanInfoNewItemFeignV2);
    }

    @Autowired
    private SyncReserveInfoFromLoanJob syncReserveInfoFromLoanJob;
    @Autowired
    private BizFlowShardingRestoreJob bizFlowShardingRestoreJob;
    @PostMapping("/testBizFlowShardingRestoreJob")
    public void testBizFlowShardingRestoreJob(@RequestBody String externalData) {
        bizFlowShardingRestoreJob.execute(externalData);
    }

    @Autowired
    private ManualDeductBatchDealJob manualDeductBatchDealJob;
    @PostMapping("/testManualDeductBatchDealJob")
    public void testManualDeductBatchDealJob() {
        manualDeductBatchDealJob.execute(ShardingContext.builder().build(), "d");
    }


    @PostMapping("/syncReserveInfoFromLoanJob")
    public JobResult executeSyncReserveInfoFromLoanJob(@RequestBody String externalData) {
        return syncReserveInfoFromLoanJob.execute(externalData);
    }

    @Autowired
    private BizFlowExeService bizFlowExeService;

    /**
     * 模拟-触发bizflow
     */
    @GetMapping("/test/callBack")
    public void callBack(@Param("lawId") String lawId) {
        Map<String, Object> facts = Maps.newHashMap();
        bizFlowExeService.callBackBizFlow(lawId, facts);
    }

    @Autowired
    private ManualDeductBatchRequestJob manualDeductBatchRequestJob;

    @Autowired
    private TagDataRecordBatchRequestJob tagDataRecordBatchRequestJob;

    @Autowired
    private TagBatchPushJob tagBatchPushJob;

    @PostMapping("/manualDeductBatchRequestJob")
    public JobResult manualDeductBatchRequestJob(@RequestBody String externalData) {
        return manualDeductBatchRequestJob.execute(externalData);
    }

    /**
     * 批量打标
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping("/tagDataRecordBatchRequestJob")
    public JobResult tagDataRecordBatchRequestJob(@RequestBody String externalData) {
        return tagDataRecordBatchRequestJob.execute(externalData);
    }

    /**
     * 批量打标
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping("/tagBatchPushJob")
    public JobResult tagBatchPushJob(@RequestBody String externalData) {
        return tagBatchPushJob.execute(externalData);
    }

    @Autowired
    private WorkOrderCommonService workOrderCommonService;
    /**
     * 批量打标
     * @param orderNo orderNo
     * @param stageNo stageNo
     */
    @PostMapping("/checkFeature")
    public void checkFeature(String orderNo, Integer stageNo) {
        workOrderCommonService.checkFeature(new KuaiyuFeeRepayBo(), orderNo, stageNo);
    }

    @Autowired
    private CardInfoService cardInfoService;

    /**
     * 模拟-卡要素
     * @param cardId cardId
     * @param uid uid
     */
    @PostMapping("/enhanceFeature")
    public void checkFeature(String cardId,  String uid) {
        CardVo cardVo = new CardVo();
        cardVo.setCardId(cardId);
        cardInfoService.enhanceFeature(cardVo, new CardInfo(), FeatureTag.getCardFeatures(), uid);
    }

    /**
     * 模拟-卡要素
     */
    @PostMapping("/pushChargeTransJob")
    public void pushChargeTransJob() {
        pushChargeTransJob.execute(null);
    }


    /**
     * 修改挂账repayOrder
     */
    @PostMapping("/chargeUpMatchRepayOrderJob")
    public void chargeUpMatchRepayOrderJob(String externalData) {
        chargeUpMatchRepayOrderJob.execute(externalData);
    }


}
