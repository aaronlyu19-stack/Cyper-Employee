package cn.caijiajia.accountingoperation.service.remittance;

import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.accountentry.feignclient.AccountEntryFeignDelegator;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceDealWithBo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfo;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceOrderInfoPending;
import cn.caijiajia.accountingoperation.bo.remittance.RemittanceWorkOrder;
import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import cn.caijiajia.accountingoperation.common.bo.RemittanceTaskInfoBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.msg.RemittanceBackMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.GetPendingByPageReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.RemittanceBpmApproveReq;
import cn.caijiajia.accountingoperation.common.req.remittance.*;
import cn.caijiajia.accountingoperation.common.resp.remittance.ConfirmRemittanceOrderInfoResp;
import cn.caijiajia.accountingoperation.common.resp.remittance.RemittanceOrderResp;
import cn.caijiajia.accountingoperation.common.resp.remittance.TaskInfoResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.RemittanceOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.StagePlanStatus;
import cn.caijiajia.accountingoperation.delegator.OaPlusFeignDelegator;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.RemittanceWorkOrderProxy;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoPendingRepository;
import cn.caijiajia.accountingoperation.repository.RemittanceOrderInfoRepository;
import cn.caijiajia.accountingoperation.repository.RemittanceWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.loancore.LoanSetOrderFailedGrayService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.accountingoperation.util.ExcelToolUtil;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.accountsettlement.common.util.JsonUtil;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.feignclient.LoanOperationFeignClient;
import cn.caijiajia.feignclient.LoanOrderFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.RefundProcessWayEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.operation.OrderFailedResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.common.util.BusinessTypeUtils;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.sunline.common.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.util.StringUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.common.constants.Constants.LIGHT_ASSET;
import static cn.sunline.common.DateUtils.DD;
import static cn.sunline.common.DateUtils.MM;

/**
 * date 2019/8/20
 * time 下午2:24
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class RemittanceService {

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private Configs configs;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private DealwithExcelService dealwithExcelService;

    @Autowired
    private RemittanceOrderInfoPendingRepository remittanceOrderInfoPendingRepository;

    @Autowired
    private RemittanceWorkOrderRepository remittanceWorkOrderRepository;

    @Autowired
    private RemittanceOrderInfoRepository remittanceOrderInfoRepository;

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private RemittanceWorkOrderProxy remittanceWorkOrderProxy;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AccountEntryFeignDelegator accountEntryFeignDelegator;

    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private LoanSetOrderFailedGrayService loanSetOrderFailedGrayService;
    @Autowired
    private OaPlusFeignDelegator oaPlusFeignDelegator;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;

    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;

    private static final String PENDING_STATUS_ERROR = RemittanceExcelPendingStatusEnum.ERROR.name();
    private static final String PENDING_STATUS_PREPARED = RemittanceExcelPendingStatusEnum.PREPARED.name();

    private static final Set<String> PENDING_STATUS_PREPARED_ERROR = Sets.newHashSet(RemittanceExcelPendingStatusEnum.ERROR.name(), RemittanceExcelPendingStatusEnum.PREPARED.name());
    private static final String SET_ORDER_FAILED_PREFIX = "SET_ORDER_FAILED_";
    private static final List<String> SOLD_OR_PRE_SOLD_STATUS_LIST = Lists.newArrayList(TagTypeEnum.SOLD.name(), TagTypeEnum.PRE_SOLD.name());

    /**
     * 单笔退汇订单查询
     *
     * @param singleQueryOrderReq 单笔退汇订单查询请求参数
     * @return RemittanceOrderResp
     */
    public RemittanceOrderResp singleQueryOrder(SingleQueryOrderReq singleQueryOrderReq) {
        String stageOrderNo = singleQueryOrderReq.getStageOrderNo();
        String dockingOrderNo = singleQueryOrderReq.getDockingOrderNo();
        String bank = singleQueryOrderReq.getBank();

        if (StringUtils.isAllBlank(dockingOrderNo, stageOrderNo)) {
            throw new CjjClientException(ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_ORDER_VALIDATION.getCode(),
                                         ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_ORDER_VALIDATION.getDesc());
        }
        //核心订单号和资方订单号只能输入一个
        if (StringUtils.isNoneBlank(stageOrderNo, dockingOrderNo)) {
            throw new CjjClientException(ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_LOAN_DOCKING_ORDER_INPUT.getCode(),
                                         ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_LOAN_DOCKING_ORDER_INPUT.getDesc());
        }
        //资方借据号需输入资金包
        if (StringUtils.isNotEmpty(dockingOrderNo) && StringUtils.isEmpty(bank)) {
            throw new CjjClientException(ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_DOCKING_ORDER_INPUT.getCode(),
                                         ErrorCodeMsgEnum.REMITTANCE_SINGLE_QUERY_DOCKING_ORDER_INPUT.getDesc());
        }

        RemittanceOrderBo remittanceOrderBo = initRemittanceOrderBo(singleQueryOrderReq);

        // 通过核心订单号查询
        if (StringUtils.isNotBlank(remittanceOrderBo.getStageOrderNo())) {
            orderInfoService.buildRemittanceOrderBoWithOrderNo(remittanceOrderBo);
            orderInfoService.setDockingInfoWithBo(remittanceOrderBo);
        }
        //通过借据号查询
        else if (StringUtil.isNotEmpty(remittanceOrderBo.getDockingOrderNo())) {
            orderInfoService.setOrderNoByDockingOrderNo(remittanceOrderBo);

            orderInfoService.buildRemittanceOrderBoWithOrderNo(remittanceOrderBo);
            orderInfoService.setDockingInfoWithBo(remittanceOrderBo);
        }
        // 通过合同号查询
        else if (StringUtils.isNotBlank(remittanceOrderBo.getContractNo())) {
            buildRemittanceOrderBoWithContractNo(remittanceOrderBo);
        }

        if (Objects.isNull(remittanceOrderBo.getUid())) {
            return RemittanceOrderResp.builder().remittanceOrderBos(Collections.emptyList()).build();
        }

        // 退汇资方拦截
        orderInfoService.checkAllowRemittanceBank(remittanceOrderBo.getBank());
        workOrderCommonService.checkDifferentCompany(remittanceOrderBo.getUid());
        String refundProcessWay = getDealWithType(remittanceOrderBo);
        return RemittanceOrderResp.builder()
                .remittanceOrderBos(Lists.newArrayList(remittanceOrderBo))
                .dealWithType(refundProcessWay)
                .totalSize(1)
                .principalAmount(remittanceOrderBo.getPrincipal())
                .reverseAmount(remittanceOrderBo.getReversedAmount())
                .build();
    }

    private void buildRemittanceOrderBoWithContractNo(RemittanceOrderBo remittanceOrderBo) {
        orderInfoService.setDockingInfoWithBo(remittanceOrderBo);
        orderInfoService.buildRemittanceOrderBoWithOrderNo(remittanceOrderBo);
    }

    private String getDealWithType(RemittanceOrderBo remittanceOrderBo) {
        if (!remittanceOrderBo.getSupportRemittanceFlag()) {
            return null;
        }

        Map<String, AccountingProcess> map = configs.getAccountingProcess();
        String key = remittanceOrderBo.getBank() + "-" + remittanceOrderBo.getAssetId();
        AccountingProcess accountingProcess = map.get(key);
        if (Objects.isNull(accountingProcess)) {
            throw new CjjClientException(12001, String.format("根据组合%s获取不到对应的退汇处理方式，请核对！", key));
        }
        return accountingProcess.getRefundProcess().getRefundProcessWay();
    }

    private RemittanceOrderBo initRemittanceOrderBo(SingleQueryOrderReq singleQueryOrderReq) {
        RemittanceOrderBo remittanceOrderBo = new RemittanceOrderBo();
        remittanceOrderBo.setDockingOrderNo(singleQueryOrderReq.getDockingOrderNo());
        remittanceOrderBo.setStageOrderNo(singleQueryOrderReq.getStageOrderNo());
        remittanceOrderBo.setBank(singleQueryOrderReq.getBank());
        return remittanceOrderBo;
    }

    public void downloadTemplate(HttpServletResponse response) {
        String templateName = "订单失效.xlsx";
        String fileName = String.format("订单失效%s.xlsx", DateUtils.format(new Date(), MM+DD));
        ExcelToolUtil.downloadTemplate(templateName, fileName, response);
    }

    public String uploadAndSaveFile(MultipartFile multipartFile, String bank) {
        if (multipartFile.isEmpty()) {
            return null;
        }
        // 退汇资方拦截
        orderInfoService.checkAllowRemittanceBank(bank);
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings = dealwithExcelService.dealWithExcel(multipartFile, bank);
        remittanceOrderInfoPendingRepository.batchInsertRecord(remittanceOrderInfoPendings);
        if (CollectionUtils.isEmpty(remittanceOrderInfoPendings)) {
            return null;
        } else {
            return remittanceOrderInfoPendings.get(0).getBizSerial();
        }
    }

    public void deleteOrderInfo(DeleteOrderInfoReq deleteOrderInfoReq) {
        remittanceOrderInfoPendingRepository.batchUpdateWithSerialsAndStatus(deleteOrderInfoReq.getSerials(), PENDING_STATUS_PREPARED_ERROR, RemittanceExcelPendingStatusEnum.CANCELED.name());
    }

    public void cancelRemittance(CancelRemittanceReq cancelChargeUpReq) {
        remittanceOrderInfoPendingRepository.batchUpdateWithBizSerialsAndStatus(cancelChargeUpReq.getBizSerial(), PENDING_STATUS_PREPARED_ERROR, RemittanceExcelPendingStatusEnum.CANCELED.name());

    }

    public RemittanceOrderResp getRemittancePendingByPage(GetPendingByPageReq getPendingByPageReq) {
        Integer totalSize;
        Integer totalErrorSize;
        PageHelper.startPage(getPendingByPageReq.getCurrentPage(), getPendingByPageReq.getPageSize(), false);
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings;
        if (getPendingByPageReq.isOnlyShowErrorFlag()) {
            remittanceOrderInfoPendings = remittanceOrderInfoPendingRepository.queryRecordByBizSerialAndStatus(getPendingByPageReq.getBizSerial(), Lists.newArrayList(PENDING_STATUS_ERROR));
        } else {
            remittanceOrderInfoPendings = remittanceOrderInfoPendingRepository.queryRecordByBizSerialAndStatus(getPendingByPageReq.getBizSerial(), Lists.newArrayList(PENDING_STATUS_PREPARED_ERROR));
        }
        totalSize = remittanceOrderInfoPendingRepository.countByExample(getPendingByPageReq.getBizSerial(), Lists.newArrayList(PENDING_STATUS_PREPARED_ERROR));
        totalErrorSize = remittanceOrderInfoPendingRepository.countByExample(getPendingByPageReq.getBizSerial(), Lists.newArrayList(PENDING_STATUS_ERROR));

        List<RemittanceOrderBo> remittanceOrderBos = transToRemittanceOrderBo(remittanceOrderInfoPendings);
        return RemittanceOrderResp
                .builder()
                .remittanceOrderBos(remittanceOrderBos)
                .totalSize(totalSize)
                .totalErrorSize(totalErrorSize)
                .build();
    }

    private List<RemittanceOrderBo> transToRemittanceOrderBo(List<RemittanceOrderInfoPending> remittanceOrderInfoPendings) {
        if (CollectionUtils.isEmpty(remittanceOrderInfoPendings)) {
            return Collections.emptyList();
        }
        List<RemittanceOrderBo> remittanceOrderBos = Lists.newArrayList();
        remittanceOrderInfoPendings.forEach(v -> {
            RemittanceOrderBo remittanceOrderBo = new RemittanceOrderBo();
            BeanUtils.copyProperties(v, remittanceOrderBo);
            if (StringUtils.isNotBlank(v.getErrorMessage())) {

                remittanceOrderBo.setErrorMessages(Lists.newArrayList(v.getErrorMessage()));
            }
            remittanceOrderBos.add(remittanceOrderBo);
        });
        return remittanceOrderBos;

    }

    public ConfirmRemittanceOrderInfoResp confirmRemittanceOrderInfo(ConfirmRemittanceOrderInfoReq confirmRemittanceOrderInfoReq) {
        String bizSerial = confirmRemittanceOrderInfoReq.getBizSerial();
        List<String> serials = confirmRemittanceOrderInfoReq.getSerials();
        String bank = confirmRemittanceOrderInfoReq.getBank();
        if (StringUtils.isBlank(bizSerial)) {
            throw new CjjClientException(12001, "请核对批次号");
        }

        List<RemittanceOrderInfoPending> errorRecords = remittanceOrderInfoPendingRepository.queryRecordWithSerialAndStatus(bizSerial, serials, PENDING_STATUS_ERROR);
        if (CollectionUtils.isNotEmpty(errorRecords)) {
            throw new CjjClientException(12001, "异常数据未删除，请核对");
        }
        List<RemittanceOrderInfoPending> remittanceOrderInfoPendings = remittanceOrderInfoPendingRepository.queryRecordWithSerialAndStatus(bizSerial, serials, PENDING_STATUS_PREPARED);
        if (CollectionUtils.isEmpty(remittanceOrderInfoPendings)) {
            throw new CjjClientException(12001, "数据为空请核对该批次数据");
        }

        List<RemittanceOrderBo> remittanceOrderBos = orderInfoService.buildLoanRemittanceOrderBoWithBank(remittanceOrderInfoPendings, bank);
        return transToConfirmRemittanceOrderInfoResp(remittanceOrderBos, confirmRemittanceOrderInfoReq);
    }

    /**
     * 判断不在日期范围
     * @param confirmRemittanceOrderInfoReq
     * @param remittanceOrderBo
     * @return
     */
    private boolean isDateOutOfRange(ConfirmRemittanceOrderInfoReq confirmRemittanceOrderInfoReq,
            RemittanceOrderBo remittanceOrderBo) {

        // 比较时 结束时间+1天
        DateTime dateTime = new DateTime(confirmRemittanceOrderInfoReq.getEndDate());
        dateTime = dateTime.plusDays(1);

        boolean lessThanStart = confirmRemittanceOrderInfoReq.getStartDate() != null
                && remittanceOrderBo.getCreatetAt().before(confirmRemittanceOrderInfoReq.getStartDate());
        boolean greaterThanEnd = confirmRemittanceOrderInfoReq.getEndDate() != null
                && remittanceOrderBo.getCreatetAt().after(dateTime.toDate());
        return lessThanStart || greaterThanEnd;
    }

    private ConfirmRemittanceOrderInfoResp transToConfirmRemittanceOrderInfoResp(List<RemittanceOrderBo> remittanceOrderBos, ConfirmRemittanceOrderInfoReq confirmRemittanceOrderInfoReq) {
        ConfirmRemittanceOrderInfoResp remittanceOrderInfoResp = new ConfirmRemittanceOrderInfoResp();
        List<String> failTotalSerials = Lists.newArrayList();
        List<String> successTotalSerials = Lists.newArrayList();
        remittanceOrderBos.forEach(v -> {
            if (!StringUtils.equals(v.getBank(), confirmRemittanceOrderInfoReq.getBank())) {
                throw new CjjClientException(12001, "请核对资方bank信息");
            }

            //日期范围内才返回
            if (isDateOutOfRange(confirmRemittanceOrderInfoReq, v)) {
                failTotalSerials.add(v.getSerial());
            } else {
                successTotalSerials.add(v.getSerial());
            }
        });

        if (CollectionUtils.isNotEmpty(remittanceOrderBos)) {
            String refundProcessWay = getDealWithType(remittanceOrderBos.get(0));
            remittanceOrderInfoResp.setDealWithType(refundProcessWay);
        }

        remittanceOrderInfoResp.setFailTotalSerials(failTotalSerials);
        remittanceOrderInfoResp.setSuccessTotalSerials(successTotalSerials);

        remittanceOrderBos.removeIf(v -> remittanceOrderInfoResp.getFailTotalSerials().contains(v.getSerial()));
        remittanceOrderInfoResp.setRemittanceOrderBos(remittanceOrderBos);
        remittanceOrderInfoResp.setTotalSize(remittanceOrderBos.size());

        int totalReversedAmount = remittanceOrderBos.stream().mapToInt(RemittanceOrderBo::getReversedAmount).sum();
        int totalPrincipalAmount = remittanceOrderBos.stream().mapToInt(RemittanceOrderBo::getPrincipal).sum();
        remittanceOrderInfoResp.setReverseAmount(totalReversedAmount);
        remittanceOrderInfoResp.setPrincipalAmount(totalPrincipalAmount);

        return remittanceOrderInfoResp;
    }

    /**
     * 调用会计系统的上传接口
     * jsonResponse.put("fileId", fileId);
     * jsonResponse.put("fileName", fileName);
     * jsonResponse.put("url", url);
     *
     * @param file
     * @return
     */
    public JSON uploadAttachment(MultipartFile file) {
        Map<String, Object> remittanceConfig = configs.getRemittanceConfig();
        String folderPath = remittanceConfig.get("folderPath").toString();
        if (StringUtils.isBlank(folderPath)) {
            throw new CjjClientException(12001, "附件路径未配置，请核对");
        }
        return accountEntryFeignDelegator.upload(file, folderPath);
    }

    public Response downloadAttachment(String path) {
        return accountEntryFeignDelegator.download(path);
    }

    public void preStartWorkOrder(RemittanceStartReq remittanceStartReq) {
        // 该工单号用户loan锁分期
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.REMITTANCE);

        List<RemittanceOrderBo> remittanceOrderBos = remittanceStartReq.getRemittanceOrderBos();
        if (CollectionUtils.isEmpty(remittanceOrderBos)) {
            throw new CjjClientException(12001, "退汇订单信息数据为空，请核对");
        }
        List<OrdersInfo> ordersInfoList = Lists.newArrayList();
        remittanceOrderBos.forEach(v -> {
            StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(
                    StageOrdersReq
                            .builder()
                            .orderNo(Lists.newArrayList(v.getStageOrderNo()))
                            .includePlan(true)
                            .build());
            if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
                throw new CjjClientException(12001, "请核对退汇订单信息");
            }

            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            ordersInfo.getPlanInfoList().forEach(planInfo -> {
                //校验订单分期存在还款
                if (StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus())) {
                    throw new CjjClientException(ErrorCodeMsgEnum.REMITTANCE_PLAN_STATUS_PAY_OFF.getCode(),
                                                 ErrorCodeMsgEnum.REMITTANCE_PLAN_STATUS_PAY_OFF.getDesc());
                }
            });
            // 校验销商还款计划
            Checker.checkAndThrowException(negotiateRepayService.checkOrderNegotiating(ordersInfo.getOrderNo()), ordersInfo.getOrderNo() + "订单已在协商还款流程中，不支持发起");
            ordersInfoList.add(ordersInfo);
        });

        orderInfoService.checkStagePlanStaus(ordersInfoList);
        startWorkOrder(remittanceStartReq, workOrderNo);
    }

    public void approveWorkOrder(RemittanceWorkOrderReq remittanceWorkOrderReq) {

        List<RemittanceWorkOrder> remittanceWorkOrders = remittanceWorkOrderRepository.selectRecordByTaskNo(Lists.newArrayList(remittanceWorkOrderReq.getTaskNo()));

        if (CollectionUtils.isEmpty(remittanceWorkOrders)) {
            log.warn("根据任务号{}找不到对应工单信息", remittanceWorkOrderReq.getTaskNo());
            throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
        }

        checkWorkOrderStatus(remittanceWorkOrders);
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "yes");
        try {
            flowplusRpcService.completeTask(remittanceWorkOrderReq.getTaskId(), variables);
        } catch (Exception e) {
            throw new CjjClientException(12001, "调用工单系统审核失败，请稍后重试", e);
        }
        // 由于网络连接的不稳定性，审核、踢退调用工单系统接口后，均不作任何操作表处理
//        RemittanceDealWithBo remittanceDealWithBo = transToRemittanceDealWithBo(remittanceWorkOrderReq.getTaskNo(), workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()), WorkOrderStatusEnum.APPROVING);
//        remittanceWorkOrderProxy.approveRecordByTaskNo(remittanceDealWithBo);
    }

    private RemittanceDealWithBo transToRemittanceDealWithBo(String taskNo, String approver, WorkOrderStatusEnum targetStatus) {
        return RemittanceDealWithBo.builder()
                .taskNo(taskNo)
                .approver(approver)
                .auditorDate(new Date())
                .targetStatus(targetStatus)
                .build();
    }

    private void checkWorkOrderStatus(List<RemittanceWorkOrder> remittanceWorkOrders) {
        String taskStatus = remittanceWorkOrders.get(0).getTaskStatus();
        if (!WorkOrderStatusEnum.APPROVING.name().equals(taskStatus)) {
            throw new CjjClientException(12001, "退汇工单状态异常，请核对");
        }
    }

    public void rejectWorkOrder(RemittanceWorkOrderReq remittanceWorkOrderReq) {
        if (StringUtils.isBlank(remittanceWorkOrderReq.getRejectReason())) {
            throw new CjjClientException(12001, "踢退原因不能为空，请核对");
        }
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "no");
        variables.put("rejectReason", remittanceWorkOrderReq.getRejectReason());
        flowplusRpcService.rejectWorkOrder(remittanceWorkOrderReq.getTaskId(), variables);
    }

    /**
     * 先调用loan再调用docking
     *
     * @param callbackFlowplusReq
     */
    public void callback(CallbackFlowplusReq callbackFlowplusReq) {
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus());
        String taskNo = callbackFlowplusReq.getTaskNo();
        RemittanceDealWithBo remittanceDealWithBo;
        distributedLock.lock(Constants.REMITTANCE_LOCK_PRE + taskNo);
        try {
            List<RemittanceWorkOrder> remittanceWorkOrders = remittanceWorkOrderRepository.selectRecordByTaskNo(Lists.newArrayList(taskNo));
            if (org.springframework.util.CollectionUtils.isEmpty(remittanceWorkOrders)) {
                log.warn("该退汇工单记录不存在，taskNo:{}", taskNo);
                return;
            }
            remittanceWorkOrders.removeIf(v -> !Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(v.getTaskStatus()));
            if (CollectionUtils.isEmpty(remittanceWorkOrders)) {
                log.info("退汇工单状态已经是入账结束状态，请核对");
                return;
            }
            RemittanceWorkOrder remittanceWorkOrder = remittanceWorkOrders.get(0);
            String operator = workOrderCommonService.getCorrectName(callbackFlowplusReq.getOperator());
            switch (workOrderStatusEnum) {
                case EXPIRED:
                    remittanceDealWithBo = transToRemittanceDealWithBo(taskNo, operator, workOrderStatusEnum);
                    remittanceDealWithBo.setMessage("工单过期");
                    remittanceWorkOrderProxy.expireWorkOrder(remittanceDealWithBo, RemittanceOrderStatusEnum.EXPIRED);
                    log.info("退汇工单过期结案，工单号:{}", taskNo);
                    break;
                case REJECTED:
                    remittanceDealWithBo = transToRemittanceDealWithBo(taskNo, operator, workOrderStatusEnum);
                    remittanceDealWithBo.setRejectReason(callbackFlowplusReq.getRejectReason());
                    remittanceWorkOrderProxy.rejectWorkOrder(remittanceDealWithBo, RemittanceOrderStatusEnum.REJECTED);
                    log.info("退汇工单踢退结案，工单号:{}", callbackFlowplusReq.getTaskNo());
                    break;
                case SUCCESS:
                    remittanceDealWithBo = transToRemittanceDealWithBo(taskNo, operator, workOrderStatusEnum);
                    remittanceWorkOrderProxy.successWorkOrder(remittanceDealWithBo, RemittanceOrderStatusEnum.SUCCESS);
                    try {
                        dealWithRemittance(remittanceWorkOrder);
                    } catch (Exception e) {
                        log.warn("退汇工单结案后，{}后续操作异常", taskNo);
                        throw new CjjClientException(12001, "退汇工单失败,请联系相关开发人员", e);
                    }
                    log.info("退汇工单成功结案，工单号:{}", callbackFlowplusReq.getTaskNo());
                    break;

                default:
                    break;
            }
        } finally {
            distributedLock.unlock(Constants.REMITTANCE_LOCK_PRE + taskNo);
        }
    }

    /**
     * 先调用loan后调用docking
     * <p>
     * loan 处理状态,SUCCESS成功，FAIL失败
     * <p>
     * docking 退汇结果 SUCCESS：成功  UNKNOWN：处理中
     *
     * @param remittanceWorkOrder
     */
    private void dealWithRemittance(RemittanceWorkOrder remittanceWorkOrder) {
        List<RemittanceOrderInfo> remittanceOrderInfos = remittanceOrderInfoRepository.selectRecordByTaskNos(Lists.newArrayList(remittanceWorkOrder.getTaskNo()));
        List<String> orderNos = remittanceOrderInfos.stream().map(RemittanceOrderInfo::getStageOrderNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNos)) {
            throw new CjjClientException(12001, "退汇订单号为空，请稍后重试");
        }
        // 批量退汇
        List<OrderFailedResp> orderFailedResps=loanSetOrderFailedGrayService.setOrderFailed(orderNos, remittanceWorkOrder);
        if (orderFailedResps == null) {
            throw new CjjClientException(12001,"批量退汇异常！！");
        }
        //获取订单
        List<String> orders = orderFailedResps.stream().filter(orderFailedResp ->
            "SUCCESS".equals(orderFailedResp.getResult())
        ).map(OrderFailedResp::getOrderNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orders)) {
            throw new CjjClientException(12001, "批量退汇全部失败！！"+ JsonUtil.toJSONString(orderFailedResps));
        }
        StageOrdersResp stageOrdersResp =loanFeignClientProxy.getOrdersInfo(null,null,orders, null,false,null);
        if (stageOrdersResp == null|| CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            log.warn("入账前获取借款订单详情失败！！orderNo:{}",orderNos.toString());
            throw new CjjClientException(12001, "退汇获取订单详情失败！！！");
        }

        //进行额度恢复
        recoveryLimit(stageOrdersResp);
        log.info("批量退汇额度恢复完成。退汇单号：{}", orderNos);
        List<String> successOrderNos = Lists.newArrayList();
        Map<String, String> failOrderMap = Maps.newHashMap();
        if (configs.getRemittanceConfig().get("mockLoanReturn").toString().equals("1")) {
            orderFailedResps.forEach(v ->
                    successOrderNos.add(v.getOrderNo()));
        } else {
            orderFailedResps.forEach(v -> {
                if (StringUtils.equals(v.getResult(), "SUCCESS")) {
                    successOrderNos.add(v.getOrderNo());
                } else {
                    failOrderMap.put(v.getOrderNo(), v.getMessage());
                }
            });
        }

        if (failOrderMap.size() > 0) {
            remittanceWorkOrderProxy.failRemittanceOrderInfo(failOrderMap, remittanceWorkOrder.getTaskNo(), RemittanceOrderStatusEnum.FAIL);
        }
        // 退汇通知
        stageOrdersResp.getOrdersInfoList().forEach(x -> {
            RemittanceBackMsg msg = RemittanceBackMsg.builder()
                    .uid(x.getUid()).orderNo(x.getOrderNo()).channel(x.getChannel()).build();
            accountingOperationProducer.sendRemittanceMsg(msg);
        });
        // 调用docking
        if (CollectionUtils.isNotEmpty(successOrderNos)) {
            OrderReexChangeBo orderReexChangeBoResp = bankGatewayProxyService.orderReexChangeApply(OrderReexChangeReq
                    .builder()
                    .bank(remittanceWorkOrder.getBank())
                    .batchNo(remittanceWorkOrder.getTaskNo())
                    .orderNos(successOrderNos)
                    .build());
            log.info("【退汇处理】资方docking调用完成，任务号：{},返回结果:{}", remittanceWorkOrder.getTaskNo(), orderReexChangeBoResp);
            if (StringUtils.equals(orderReexChangeBoResp.getReexChangeStatus(), "SUCCESS")) {
                remittanceWorkOrderProxy.successWorkOrder(RemittanceDealWithBo.builder()
                                .taskNo(orderReexChangeBoResp.getBatchNo())
                                .orderNos(orderReexChangeBoResp.getOrderNoList())
                                .targetStatus(WorkOrderStatusEnum.FINISHED)
                                .build()
                        , RemittanceOrderStatusEnum.FINISHED);
            } else if (StringUtils.equals(orderReexChangeBoResp.getReexChangeStatus(), "FAILED")) {
                orderNos.removeAll(orderReexChangeBoResp.getOrderNoList());
                remittanceWorkOrderProxy.failWorkOrder(orderReexChangeBoResp, WorkOrderStatusEnum.EXCEPTION, RemittanceOrderStatusEnum.PART_SUCCESS);
                throw new CjjClientException(12001, "退汇失败");

            } else {
                log.info("等待docking的退汇处理消息，该批次号:{}", orderReexChangeBoResp.getBatchNo());
            }
        }
    }

    public void startWorkOrder(RemittanceStartReq remittanceStartReq, String workOrderNo) {
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startRemittanceProcess(remittanceStartReq);
        } catch (Exception e) {
            throw new CjjClientException(12001, "调用退汇工单系统异常，请稍后重新发单", e);
        }
        String taskNo = processInstanceResp.getOrderNo();
        remittanceWorkOrderProxy.initRemittanceWorkOrder(remittanceStartReq, taskNo, workOrderNo);
    }

    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        CallbackFlowplusReq req = workOrderCommonService.transToCallbackFlowplusReq(message);
        callback(req);
    }

    public TaskInfoResp queryRemittanceWorkOrder(QueryWorkOrderReq queryWorkOrderReq) {
        List<RemittanceWorkOrder> remittanceWorkOrders = remittanceWorkOrderRepository.selectRecordByReq(queryWorkOrderReq);
        if (queryWorkOrderReq.getFlag()) {
            if (CollectionUtils.isEmpty(remittanceWorkOrders)) {
                throw new CjjClientException(12001, "该任务号非法，请踢退后重新发单");
            }
        }else if(queryWorkOrderReq.hasConditionQuery()){
            //有条件且查询结果为空
            if(CollectionUtils.isEmpty(remittanceWorkOrders)){
                return null;
            }
        }
        List<RemittanceOrderInfo> remittanceOrderInfos = remittanceOrderInfoRepository.selectRecordByReq(queryWorkOrderReq, remittanceWorkOrders);
        return transToTaskInfoResp(remittanceOrderInfos, remittanceWorkOrders, queryWorkOrderReq);
    }

    private TaskInfoResp transToTaskInfoResp(List<RemittanceOrderInfo> remittanceOrderInfos,
            List<RemittanceWorkOrder> remittanceWorkOrders, QueryWorkOrderReq queryWorkOrderReq) {
        TaskInfoResp taskInfoResp = new TaskInfoResp();
        if (CollectionUtils.isEmpty(remittanceWorkOrders) && CollectionUtils.isEmpty(remittanceOrderInfos)) {
            return null;
        }
        List<RemittanceOrderInfo> remittanceOrderInfosByTaskNos;
        List<RemittanceWorkOrder> remittanceWorkOrdersByTaskNos;
        if (CollectionUtils.isNotEmpty(remittanceWorkOrders)) {
            List<String> taskNos = remittanceWorkOrders.stream().map(RemittanceWorkOrder::getTaskNo).collect(Collectors.toList());
            remittanceOrderInfosByTaskNos = remittanceOrderInfoRepository.selectRecordByTaskNos(taskNos);
            buildTaskInfoResp(taskInfoResp, remittanceOrderInfos, remittanceOrderInfosByTaskNos, remittanceWorkOrders);
        } else {
            List<String> taskNos = remittanceOrderInfos.stream().map(RemittanceOrderInfo::getTaskNo).collect(Collectors.toList());
            remittanceWorkOrdersByTaskNos = remittanceWorkOrderRepository.selectRecordByTaskNo(taskNos);
            List<RemittanceTaskInfoBo> remittanceTaskInfoBos = Lists.newArrayList();
            buildRemittanceTaskInfos(remittanceOrderInfos, remittanceWorkOrdersByTaskNos, remittanceTaskInfoBos);
            taskInfoResp.setRemittanceTaskInfoBoList(remittanceTaskInfoBos);
        }

        setTotalInfo(taskInfoResp);
        if (Boolean.FALSE.equals(queryWorkOrderReq.getFlag())) {
            taskInfoResp.setTotalSize(remittanceWorkOrderRepository.selectCountByReq(queryWorkOrderReq));
        } else {
            taskInfoResp.setTotalSize(getTaskInfoList(taskInfoResp.getRemittanceTaskInfoBoList()));
        }

        return taskInfoResp;
    }

    private Integer getTaskInfoList(List<RemittanceTaskInfoBo> taskInfoBoList) {
        int count = 0;
        for (RemittanceTaskInfoBo taskInfoBo: taskInfoBoList) {
            if (taskInfoBo.getRemittanceStartReq() != null
                    && CollectionUtils.isNotEmpty(taskInfoBo.getRemittanceStartReq().getRemittanceOrderBos())) {
                count += taskInfoBo.getRemittanceStartReq().getRemittanceOrderBos().size();
            }
        }
        return count;
    }

    /**
     * 设置汇总信息
     * @param taskInfoResp
     */
    private void setTotalInfo(TaskInfoResp taskInfoResp) {
        int principalAmount = 0;
        int reversedAmount = 0;

        if (taskInfoResp != null && CollectionUtils.isNotEmpty(taskInfoResp.getRemittanceTaskInfoBoList())) {
            for (RemittanceTaskInfoBo remittanceTaskInfoBo: taskInfoResp.getRemittanceTaskInfoBoList()) {
                if (remittanceTaskInfoBo.getRemittanceStartReq() != null
                        && CollectionUtils.isNotEmpty(remittanceTaskInfoBo.getRemittanceStartReq().getRemittanceOrderBos())) {
                    principalAmount += remittanceTaskInfoBo.getRemittanceStartReq()
                            .getRemittanceOrderBos().stream()
                            .mapToInt(e->ObjectUtils.defaultIfNull(e.getPrincipal(),0))
                            .sum();

                    reversedAmount += remittanceTaskInfoBo.getRemittanceStartReq()
                            .getRemittanceOrderBos().stream()
                            .mapToLong(RemittanceOrderBo::getReversedAmount)
                            .sum();
                }
            }
        }
        taskInfoResp.setPrincipalAmount(principalAmount);
        taskInfoResp.setReverseAmount(reversedAmount);
    }

    private void buildTaskInfoResp(TaskInfoResp
                                           taskInfoResp, List<RemittanceOrderInfo> remittanceOrderInfos, List<RemittanceOrderInfo> remittanceOrderInfosByTaskNos, List<RemittanceWorkOrder> remittanceWorkOrders) {
        List<RemittanceTaskInfoBo> remittanceTaskInfoBos = Lists.newArrayList();
        if (CollectionUtils.isEmpty(remittanceOrderInfos)) {
            buildRemittanceTaskInfos(remittanceOrderInfosByTaskNos, remittanceWorkOrders, remittanceTaskInfoBos);
            taskInfoResp.setRemittanceTaskInfoBoList(remittanceTaskInfoBos);
        } else {
            // 工单信息与订单信息去共有
            List<String> taskNos1 = remittanceOrderInfos.stream().map(RemittanceOrderInfo::getTaskNo).collect(Collectors.toList());
            List<String> taskNos2 = remittanceWorkOrders.stream().map(RemittanceWorkOrder::getTaskNo).collect(Collectors.toList());
            List<String> commonTaskNos = taskNos2.stream().filter(taskNos1::contains).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(commonTaskNos)) {
                return;
            }
            List<RemittanceWorkOrder> realRemittanceWorkOrders = remittanceWorkOrders.stream().filter(v -> commonTaskNos.contains(v.getTaskNo())).collect(Collectors.toList());
            List<RemittanceOrderInfo> realRemittanceOrderInfos = remittanceOrderInfos.stream().filter(v -> commonTaskNos.contains(v.getTaskNo())).collect(Collectors.toList());
            buildRemittanceTaskInfos(realRemittanceOrderInfos, realRemittanceWorkOrders, remittanceTaskInfoBos);
            taskInfoResp.setRemittanceTaskInfoBoList(remittanceTaskInfoBos);
        }
    }

    private void buildRemittanceTaskInfos
            (List<RemittanceOrderInfo> remittanceOrderInfos, List<RemittanceWorkOrder> remittanceWorkOrders, List<RemittanceTaskInfoBo> remittanceTaskInfoBos) {
        RemittanceStartReq remittanceStartReq = new RemittanceStartReq();

        List<RemittanceOrderBo> remittanceOrderBos = Lists.newArrayList();
        remittanceOrderInfos.forEach(k -> {
            RemittanceOrderBo remittanceOrderBo = new RemittanceOrderBo();
            BeanUtils.copyProperties(k, remittanceOrderBo);
            int dockingRealAmount = ObjectUtils.defaultIfNull(k.getDockingRealAmount(), 0);
            int reversedAmount = orderInfoService.getReverseAmount(k.getStageOrderNo());
            remittanceOrderBo.setReversedAmount(reversedAmount);
            remittanceOrderBo.setDockingRealAmount(dockingRealAmount);
            remittanceOrderBo.setDockingOrderStatus(k.getDockingOrderStatus());
            remittanceOrderBo.setStatus(k.getOrderStatus());
            remittanceOrderBos.add(remittanceOrderBo);
        });

        remittanceWorkOrders.forEach(v -> {
            RemittanceTaskInfoBo remittanceTaskInfoBo = new RemittanceTaskInfoBo();
            BeanUtils.copyProperties(v, remittanceTaskInfoBo);

            RemittanceStartReq.RemittanceAttachmentBo remittanceAttachmentBo = new RemittanceStartReq.RemittanceAttachmentBo();
            String certificate = v.getCertificate();
            if (StringUtils.isNotBlank(certificate)) {
                List<RemittanceStartReq.RemittanceAttachmentBo.Certificate> certificates = JSON.parseObject(certificate, new TypeReference<List<RemittanceStartReq.RemittanceAttachmentBo.Certificate>>() {
                });
                remittanceAttachmentBo.setCertificates(certificates);

            }
            remittanceAttachmentBo.setDealWithExplain(v.getDealExplain());
            remittanceAttachmentBo.setDealWithReason(v.getDealReason());
            remittanceAttachmentBo.setDealWithType(v.getDealType());
            remittanceAttachmentBo.setRejectReason(v.getRejectReason());

            remittanceStartReq.setRemittanceOrderBos(remittanceOrderBos);
            remittanceStartReq.setRemittanceAttachmentBo(remittanceAttachmentBo);
            remittanceTaskInfoBo.setRemittanceStartReq(remittanceStartReq);

            remittanceTaskInfoBos.add(remittanceTaskInfoBo);
        });
    }

    public JSONObject getRemittanceConfig() {
        JSONObject jsonObject = new JSONObject();

        JSONObject bankJsonObject = new JSONObject();
        for (BankEnum bankEnum : BankEnum.values()) {
            bankJsonObject.put(bankEnum.name(), bankEnum.getBankName());
        }

        JSONObject taskStatusJsonObject = new JSONObject();
        for (WorkOrderStatusEnum workOrderStatusEnum : WorkOrderStatusEnum.values()) {
            switch (workOrderStatusEnum) {
                case PENDING:
                case HALTED:
                    break;
                default:
                    taskStatusJsonObject.put(workOrderStatusEnum.name(), workOrderStatusEnum.getName());
            }
        }

        JSONObject dealWithReasonJsonObject = new JSONObject();
        for (DealWithReasonEnum dealWithReasonEnum : DealWithReasonEnum.values()) {
            dealWithReasonJsonObject.put(dealWithReasonEnum.name(), dealWithReasonEnum.getName());
        }

        JSONObject assetIdJsonObject = new JSONObject();
        Map<String, FundsPartner> fundsPartnerConfig = configs.getFundsPartnerConfig();
        for (Map.Entry<String, FundsPartner> entry : fundsPartnerConfig.entrySet()) {
            FundsPartner fundsPartner = entry.getValue();
            //退汇资方下拉框过滤轻资产
            if(LIGHT_ASSET.equals(fundsPartner.getAssetsAttribute())){
                continue;
            }
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("assetCode", fundsPartner.getBankCode());
            jsonObject1.put("assetName", fundsPartner.getBankName());
            jsonObject1.put("bankCode", fundsPartner.getBankCode());
            assetIdJsonObject.put(fundsPartner.getBankCode(), jsonObject1);
        }

        JSONObject assetIdDealTypeJsonObject = new JSONObject();
        Map<String, AccountingProcess> accountingProcess = configs.getAccountingProcess();
        for (Map.Entry<String, AccountingProcess> entry : accountingProcess.entrySet()) {
            if(Objects.nonNull(entry.getValue())
                    && Objects.nonNull(entry.getValue().getRefundProcess()) &&
                    StringUtils.isNotBlank(entry.getValue().getRefundProcess().getRefundProcessWay())){
                AccountingProcess.RefundProcess refundProcess = entry.getValue().getRefundProcess();
                String refundProcessWay = refundProcess.getRefundProcessWay();
                log.info("资方配置key:{},value:{}", JSONObject.toJSONString(entry.getKey()), JSONObject.toJSONString(entry.getValue()));
                RefundProcessWayEnum refundProcessWayEnum;
                try {
                    refundProcessWayEnum = RefundProcessWayEnum.valueOf(refundProcessWay);
                } catch (Exception e) {
                    log.warn("获取不到该类型的退汇处理方式key:{}", entry.getKey());
                    throw new CjjClientException(12001, String.format("获取不到该类型的退汇处理方式key:%s", entry.getKey()));
                }
                assetIdDealTypeJsonObject.put(refundProcessWayEnum.name(), refundProcessWayEnum.getDesc());
            }else {
                log.warn("存在空资方配置key:{},value:{}", JSONObject.toJSONString(entry.getKey()), JSONObject.toJSONString(entry.getValue()));
            }
        }

        jsonObject.put("bank", bankJsonObject);
        jsonObject.put("taskStatus", taskStatusJsonObject);
        jsonObject.put("dealWithReason", dealWithReasonJsonObject);
        jsonObject.put("assetIdDealTypeJsonObject", assetIdDealTypeJsonObject);
        jsonObject.put("assetIdJsonObject", assetIdJsonObject);

        return jsonObject;
    }

    public void abortRemittanceJob(String workOrderNos) {
        String[] splits = workOrderNos.split(",");
        List<String> workOrderNoList = new ArrayList<>(Arrays.asList(splits));
        workOrderNoList.forEach(v -> {
            callback(CallbackFlowplusReq.builder()
                    .workOrderNo(v)
                    .status("STATUS_REJECTED")
                    .orderNo(v)
                    .build());
            log.info("废弃工单job手动触发完成，工单号:{}", v);
        });
    }

    public void retryRemittance(String taskNo) {
        List<RemittanceWorkOrder> remittanceWorkOrders = remittanceWorkOrderRepository.selectRecordByTaskNo(Lists.newArrayList(taskNo));

        if (org.springframework.util.CollectionUtils.isEmpty(remittanceWorkOrders)) {
            throw new CjjClientException(12001, "该退汇工单号搜索不到对应记录");
        }
        remittanceWorkOrders.removeIf(v -> !StringUtils.equals(WorkOrderStatusEnum.SUCCESS.name(), v.getTaskStatus()));
        if (org.springframework.util.CollectionUtils.isEmpty(remittanceWorkOrders)) {
            log.info("退汇工单状态不满足调用loan退汇的状态，请核对");
            return;
        }
        RemittanceWorkOrder remittanceWorkOrder = new RemittanceWorkOrder();
        remittanceWorkOrder.setTaskNo(taskNo);
        remittanceWorkOrder.setBank(remittanceWorkOrders.get(0).getBank());
        dealWithRemittance(remittanceWorkOrder);
    }

    public void onDockingRemittanceMessage(OrderReexChangeBo orderReexChangeBo) {
        if (StringUtils.equals(orderReexChangeBo.getReexChangeStatus(), "SUCCESS")) {
            if (StringUtils.isBlank(orderReexChangeBo.getBatchNo())) {
                throw new CjjClientException(12001, "docking返回退汇工单号为空，请核对");
            }
            remittanceWorkOrderProxy.successWorkOrder(RemittanceDealWithBo.builder()
                    .taskNo(orderReexChangeBo.getBatchNo())
                    .orderNos(orderReexChangeBo.getOrderNoList())
                    .targetStatus(WorkOrderStatusEnum.FINISHED)
                    .build(), RemittanceOrderStatusEnum.FINISHED);
        } else {
            log.info("等待docking的退汇处理消息，该批次号:{}", orderReexChangeBo.getBatchNo());
        }
    }

    private void recoveryLimit(StageOrdersResp stageOrdersResp){
        for (OrdersInfo ordersInfo : stageOrdersResp.getOrdersInfoList()) {
            // 调用额度恢复接口时需要对 businessType 进行特殊处理。API_ASSET类型需要带上渠道参数。(拍拍贷问题修复)
            String heavyBusinessType = businessTypeBindUtil
                    .bindHeavyBusinessType(ordersInfo.getBusinessType(), ordersInfo.getChannel());
            UpdateAvailableLimitReq req = UpdateAvailableLimitReq.builder()
                    .amount(ordersInfo.getPrincipal())
//                    .businessType(ordersInfo.getBusinessType())
                    .businessType(heavyBusinessType)
                    .event(AccountOperationTypeEnum.REPAY)
                    .limitDeductType(LimitDeductTypeEnum.NORMAL)
                    .transSerial(SET_ORDER_FAILED_PREFIX+ordersInfo.getOrderNo())
                    .uid(ordersInfo.getUid())
                    .limitLockedId(ordersInfo.getOrderNo())
                    .build();
            creditAccountFeignClient.repay(req);
        }
    }

    public void remittanceWorkOrderBpmApprove(RemittanceBpmApproveReq req) {
        List<RemittanceWorkOrder> remittanceWorkOrders = remittanceWorkOrderRepository.selectRecordByTaskNo(Lists.newArrayList(req.getTaskNo()));
        if (CollectionUtils.isEmpty(remittanceWorkOrders)) {
            log.warn("根据任务号{}找不到对应工单信息", req.getTaskNo());
            throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
        }
        if ("同意".equals(req.getActionName())) {
            checkWorkOrderStatus(remittanceWorkOrders);
        } else {
            if (StringUtils.isBlank(req.getCommentMsg())) {
                throw new CjjClientException(12001, "踢退原因不能为空，请核对");
            }
        }
        Map<String, Object> remittanceConfig = configs.getRemittanceConfig();
        String uid = ParameterThreadLocal.getUid();
        Map<String, String> param = new HashMap<>();
        param.put("submitUid", uid); //审批人（摩卡系统uuid和下面的p_u相同）
        param.put("processKey", remittanceConfig.get("processKey").toString()); //processKey
        param.put("taskInstId", req.getTaskInstId()); //任务实例ID
        param.put("processInstId", req.getProcessInstId()); //e流程实例ID
        param.put("actionName", req.getActionName()); //审核动作（默认为同意/不同意）
        param.put("commentMsg", req.getCommentMsg()); //审批意见/留言
        oaPlusFeignDelegator.completeTask(param);
    }

    /**
     * 校验是否有待出让或者出让
     * @param req
     */
    public Boolean checkSoldOrPreSoldStatus(RemittanceBpmApproveReq req) {
        if (StringUtils.isEmpty(req.getTaskNo()) && CollectionUtils.isEmpty(req.getStageOrderNoList())) {
            throw new CjjClientException(12001, "参数错误");
        }

        List<RemittanceOrderInfo> remittanceOrderInfoList = null;
        List<String> stageOrderNoList = req.getStageOrderNoList();
        String taskNo = req.getTaskNo();

        if (StringUtils.isNotEmpty(taskNo)) {
            remittanceOrderInfoList = remittanceOrderInfoRepository.selectRecordByTaskNos(Lists.newArrayList(taskNo));
            if (CollectionUtils.isEmpty(remittanceOrderInfoList)) {
                throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
            }

            for (RemittanceOrderInfo remittanceOrderInfo : remittanceOrderInfoList) {
                if (!checkSoldOrPreSoldStatusByOrderNo(remittanceOrderInfo.getStageOrderNo())) {
                    return false;
                }
            }
        } else if(CollectionUtils.isNotEmpty(stageOrderNoList)) {
           for (String stageOrderNo: stageOrderNoList) {
               if (!checkSoldOrPreSoldStatusByOrderNo(stageOrderNo)) {
                   return false;
               }
           }
        }

        return true;
    }

    private Boolean checkSoldOrPreSoldStatusByOrderNo(String stageOrderNo) {
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(
                StageOrdersReq
                        .builder()
                        .orderNo(Lists.newArrayList(stageOrderNo))
                        .includePlan(true)
                        .build());
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, "请核对退汇订单信息");
        }

        OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
        for (OrdersInfo.PlanInfo planInfo: ordersInfo.getPlanInfoList()) {
            //校验订单分期是否存在已出让/待出让
            if (SOLD_OR_PRE_SOLD_STATUS_LIST.contains(planInfo.getProcessTagType())) {
                return false;
            }
        }

        return true;
    }
}
