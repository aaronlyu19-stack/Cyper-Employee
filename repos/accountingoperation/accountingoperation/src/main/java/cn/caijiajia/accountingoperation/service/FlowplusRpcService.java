package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;
import cn.caijiajia.accountingoperation.bo.RefundCompensationBo;
import cn.caijiajia.accountingoperation.bo.point.StartWorkOrderBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateConfigBo;
import cn.caijiajia.accountingoperation.common.bo.*;
import cn.caijiajia.accountingoperation.common.bo.workorder.AttachmentBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.*;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.req.remittance.RemittanceStartReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAdjustRuleUpdateReq;
import cn.caijiajia.accountingoperation.common.req.tag.TagWorkOrderStartReq;
import cn.caijiajia.accountingoperation.common.resp.ChargeUpWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.IncomeTradeResp;
import cn.caijiajia.accountingoperation.common.resp.RepayReverseWorkOrderResp;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.AccountAdjustDetailResp;
import cn.caijiajia.accountingoperation.common.resp.chargeoff.ChargeOffWorkOrderDetailResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineChargeOffResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineReceiptHandleResp;
import cn.caijiajia.accountingoperation.common.resp.remittance.TaskInfoResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.MatchRemarkTypeEnum;
import cn.caijiajia.accountingoperation.constant.RefundAccountTypeEnum;
import cn.caijiajia.accountingoperation.converter.RepayReverseConverter;
import cn.caijiajia.accountingoperation.converter.WorkOrderRepayReverseWithBLOBsConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustConfigProxy;
import cn.caijiajia.accountingoperation.proxy.AccountEntryProxy;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustService;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.chargeup.WorkOrderService;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.accountingoperation.service.offlinerepay.ChannelService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.TransferService;
import cn.caijiajia.accountingoperation.service.order.orderinfo.StageOrderService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.util.EnumUtil;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.*;
import java.util.Base64;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.accountingoperation.constant.Constants.OHTER_REPAY;
import static cn.caijiajia.accountingoperation.util.BpmUtil.isOprSystem;
import static cn.caijiajia.accountingoperation.util.DateUtil.HMS;

@Component
@Slf4j
public class FlowplusRpcService {
    private static final String RECREATE_TITLE = "重建工单审批-";

    @Autowired
    @Setter
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private AccountAdjustConfigProxy adjustConfigProxy;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private RefundAttachmentService refundAttachmentService;

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private RefundRepository refundRepository;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private AccountAdjustService accountAdjustService;

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private AccountAdjustWorkOrderRepository workOrderRepository;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private WorkOrderRepayReverseWithBLOBsConverter workOrderRepayReverseWithBLOBsConverter;

    @Autowired
    private PersonasFeignClientProxy personProxy;

    @Autowired
    private AccountEntryProxy accountEntryProxy;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private ChargeUpTransLogService chargeUpTransLogService;


    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private TransferService transferService;

    @Autowired
    private LoanRpcService loanRpcService;

    private static final String OFFLINE_REPAY_PROCESS_KEY = "accountingoperation_offline_repay_flow";

    private static final String REPAY_REVERSE_PROCESS_KEY = "accountingoperation_repay_reverse_flow";

    private static final String REMITTANCE_PROCESS_KEY = "accountingoperation_remittance_flow";

    private static final String ACCOUNT_ADJUST_PROCESS_KEY = "accountingoperation_account_adjust_flow";

    private static final String BPM_NOT_APPROVAL = "1";

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;


    /**
     * 启动流程
     * @param workOrderNo 工单
     * @param needSupervisorApprove 是否需要审批
     * @param paths 路径
     * @param userApplyInfoResp 用户信息
     * @return 结果
     */
    public ProcessInstanceResp startProcess(String workOrderNo, String needSupervisorApprove, List<String> paths, UserApplyInfoResp userApplyInfoResp) {
        Map<String, Object> offlineRepayCommonConfig = configs.getOfflineRepayCommonConfig();
        String processKey = offlineRepayCommonConfig.get("processKey").toString();
        Map<String, Object> variables = buildVariables(offlineRepayCommonConfig, processKey, workOrderNo, needSupervisorApprove, userApplyInfoResp);
        LocalDate localDate = new LocalDate();
        LocalDate localDate1 = localDate.plusDays(Integer.parseInt(offlineRepayCommonConfig.get("dueDate").toString()));
        Date date = localDate1.toDate();
        // 暂时不使用
        String issue = "『" + workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()) + "』" + "发起" + "『线下还款』";
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .attachments(buildOfflineAttachments(paths))
                        .issue(workOrderNo)// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                        .variables(variables)
                        .build();

        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 启动流程
     * @param offlineRepayCommonConfig  offlineRepayCommonConfig
     * @param processKey offlineRepayCommonConfig
     * @param workOrderNo offlineRepayCommonConfig
     * @param needSupervisorApprove offlineRepayCommonConfig
     * @param userApplyInfoResp userApplyInfoResp
     * @return Map<String, Object>
     */
    public Map<String, Object> buildVariables(Map<String, Object> offlineRepayCommonConfig, String processKey,
                                              String workOrderNo, String needSupervisorApprove, UserApplyInfoResp userApplyInfoResp) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("orderType", WorkOrderTypeEnum.OFFLINE_REPAY.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        if (OFFLINE_REPAY_PROCESS_KEY.equals(processKey)) {
            Map<String, Object> dataMap = Maps.newHashMap();
            dataMap.put("AUDITORURL", offlineRepayCommonConfig.get("auditorUrl"));
            dataMap.put("OPERATORURL", offlineRepayCommonConfig.get("operatorUrl"));
            dataMap.put("NEEDSUPERVISORAPPROVE", needSupervisorApprove);
            dataMap.put("WORKORDERNO", workOrderNo);
            if (userApplyInfoResp != null) {
                dataMap.put("uid", userApplyInfoResp.getUid());
                dataMap.put("phone", userApplyInfoResp.getMobile());
            }

            variables.put("dataMap", dataMap);
            OfflineReceiptHandleResp offlineInfo = offlineRepayService.getCreateObjectByWorkOrderNo(workOrderNo);
            Boolean otherPay = isOtherPay(offlineInfo);
            if (Boolean.TRUE.equals(otherPay)) {
                dataMap.put("remark", OHTER_REPAY);
            }
            variables.put("CMOKAZ", JSON.toJSONString(offlineInfo));
        } else {
            variables.put("auditorUrl", offlineRepayCommonConfig.get("auditorUrl"));
            variables.put("operatorUrl", offlineRepayCommonConfig.get("operatorUrl"));
            variables.put("needSupervisorApprove", needSupervisorApprove);
            variables.put("workOrderNo", workOrderNo);
        }
        return variables;
    }

    /**
     * 判断是否为其他还款
     * @param offlineInfo offlineInfo
     * @return boolean
     */
    public Boolean isOtherPay(OfflineReceiptHandleResp offlineInfo) {
        if (CollectionUtils.isEmpty(offlineInfo.getTransferList())) {
            return false;
        } else {
            return offlineInfo.getTransferList().stream().map(OfflineChargeOffResp::getRemark).anyMatch(remark -> StringUtils.equals(remark, OHTER_REPAY));
        }
    }

    public void completeTask(String taskId, Map<String, Object> variables) {
        flowplusFeignDelegator.completeTask(taskId, variables);
    }

    public void rejectWorkOrder(String taskId, Map<String, Object> variables) {
        flowplusFeignDelegator.completeTask(taskId, variables);
    }

    /**
     * 调账工单-订单维度
     * @param accountAdjustBo
     * @return
     */
    public ProcessInstanceResp startAccountAdjustProcess(AccountAdjustBo accountAdjustBo) {
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        AccountAdjustDetailResp workOrderDetail = accountAdjustService.getWorkOrderDetail(accountAdjustBo);
        Map<String, Object> variables = buildAccountAdjustVariables(accountAdjustConfig, accountAdjustBo, workOrderDetail, null);
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        String processKey = accountAdjustConfig.get("processKey").toString();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(workOrderInfo.getWorkOrderNo())// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
                        .variables(variables)
                        .attachments(getFileBase64Encode(workOrderDetail.getAnnexPaths()))
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 调账工单-客户维度
     *
     * @param accountAdjustBo
     * @param customerDto
     * @return
     */
    /**
     * 调账工单-客户维度
     * @param accountAdjustBo 调账对象
     * @param startWorkOrderReq 调账请求
     * @param byUidBillsV2 订单
     * @param userApplyInfoResp 用户信息
     * @return ProcessInstanceResp
     */
    public ProcessInstanceResp startAccountAdjustProcessByCustomer(AccountAdjustBo accountAdjustBo,
                                                                   StartWorkOrderReq startWorkOrderReq,
                                                                   TnqBillRespFeignV2 byUidBillsV2, UserApplyInfoResp userApplyInfoResp) {
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        List<AccountAdjustDetailResp> workOrderDetail = accountAdjustService.getWorkOrderDetailByCustomer(accountAdjustBo);
        Map<String, Object> variables = buildAdjustVariablesByCustomer(accountAdjustConfig,
                accountAdjustBo,
                workOrderDetail,
                startWorkOrderReq,
                byUidBillsV2, userApplyInfoResp);
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        String processKey = Objects.isNull(accountAdjustConfig.get("processCustomerAdjustKey")) ? "customer_adjust"
                : accountAdjustConfig.get("processCustomerAdjustKey").toString();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(workOrderInfo.getWorkOrderNo())// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
                        .variables(variables)
                        .attachments(getFileBase64Encode(workOrderDetail.get(0).getAnnexPaths()))
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    public ProcessInstanceResp startAccountAdjustProcessV1(AccountAdjustBo accountAdjustBo,
                                                           AccountAdjustWorkOrderReq workOrderReq,
                                                           String approveCode,
                                                           List<LoanInfoNewItemFeign> ordersInfos) {
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        List<AccountAdjustDetailResp> workOrderDetails = accountAdjustService.getWorkOrderDetailByCustomer(accountAdjustBo);
        Map<String, Object> variables = buildAccountAdjustVariables(accountAdjustConfig, accountAdjustBo, workOrderReq, workOrderDetails, approveCode, ordersInfos);
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        String processKey = Objects.isNull(accountAdjustConfig.get("processCustomerAdjustKey")) ? "customer_adjust"
                : accountAdjustConfig.get("processCustomerAdjustKey").toString();
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(workOrderInfo.getWorkOrderNo())
                        .dueDate(date)
                        .variables(variables)
                        .attachments(getFileBase64Encode(workOrderDetails.get(0).getAnnexPaths()))
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 订单维度
     * @param config
     * @param accountAdjustBo
     * @param workOrderDetail
     * @param approveCode
     * @return
     */
    private Map<String, Object> buildAccountAdjustVariables(Map<String, Object> config,
                                                            AccountAdjustBo accountAdjustBo,
                                                            AccountAdjustDetailResp workOrderDetail,
                                                            String approveCode) {
        JSONObject detailObject = new JSONObject();
        // 订单信息
        JSONObject orderInfoName = new JSONObject();
        orderInfoName.put("name", "姓名");
        orderInfoName.put("customerNo", "客户号");
        orderInfoName.put("uid", "UID");
        orderInfoName.put("bankName", "放款机构");
        orderInfoName.put("assetId", "资金包");
        JSONObject orderInfoValue = new JSONObject();
        orderInfoValue.put("name", workOrderDetail.getName());
        orderInfoValue.put("customerNo", workOrderDetail.getCustomerNo());
        orderInfoValue.put("uid", workOrderDetail.getUid());
        orderInfoValue.put("bankName", StringUtils.isNotBlank(workOrderDetail.getBankName()) ? BankEnum.valueOf(workOrderDetail
                .getBankName()).getBankName() : "");
        orderInfoValue.put("assetId", workOrderDetail.getAssetId());
        JSONArray orderInfos = new JSONArray();
        orderInfos.add(orderInfoName);
        orderInfos.add(orderInfoValue);
        JSONObject firstRow = new JSONObject();
        firstRow.put("adjustComponent", "调整成分");
        firstRow.put("fee", "利息");
        firstRow.put("warrantyFee", "担保费");
        firstRow.put("earlySettleFee", "提前结清手续费");
        firstRow.put("lateFee", "违约金");
        firstRow.put("interest", "罚息");
        JSONObject secondRow = new JSONObject();
        secondRow.put("adjustComponent", "剩余应还");
        secondRow.put("fee", amountFormat(workOrderDetail.getTotalLeftFee()));
        secondRow.put("warrantyFee", amountFormat(workOrderDetail.getTotalLeftWarrantyFee()));
        secondRow.put("earlySettleFee", amountFormat(workOrderDetail.getTotalLeftEarlySettle()));
        secondRow.put("lateFee", amountFormat(workOrderDetail.getTotalLeftLateFee()));
        secondRow.put("interest", amountFormat(workOrderDetail.getTotalLeftInterest()));
        JSONObject thirdRow = new JSONObject();
        thirdRow.put("adjustComponent", "调账总金额");
        thirdRow.put("fee", amountFormat(workOrderDetail.getTotalAdjustFee()));
        thirdRow.put("warrantyFee", amountFormat(workOrderDetail.getTotalAdjustWarrantyFee()));
        thirdRow.put("earlySettleFee", amountFormat(workOrderDetail.getTotalAdjustEarlySettle()));
        thirdRow.put("lateFee", amountFormat(workOrderDetail.getTotalAdjustLateFee()));
        thirdRow.put("interest", amountFormat(workOrderDetail.getTotalAdjustInterest()));
        JSONArray adjustInfo = new JSONArray();
        adjustInfo.add(firstRow);
        adjustInfo.add(secondRow);
        adjustInfo.add(thirdRow);
        JSONArray planInfo = getPlanInfo(workOrderDetail);
        List<Integer> amountList = Arrays.asList(workOrderDetail.getTotalAdjustFee(), workOrderDetail.getTotalAdjustWarrantyFee(),
                workOrderDetail.getTotalAdjustEarlySettle(), workOrderDetail.getTotalAdjustLateFee(), workOrderDetail.getTotalAdjustInterest());
        detailObject.put("adjustDirection", AccountAdjustOrderDirectionEnum.valueOf(workOrderDetail.getAdjustDirection()).getDesc());
        detailObject.put("adjustType", workOrderDetail.getAdjustType());
        detailObject.put("adjustReason", workOrderDetail.getAdjustReason());
        detailObject.put("adjustRemark", StringUtils.isBlank(workOrderDetail.getAdjustRemark()) ? "无" : workOrderDetail.getAdjustRemark());
        detailObject.put("orderInfo", orderInfos);
        detailObject.put("adjustInfo", adjustInfo);
        detailObject.put("totalAdjustAmount", getTotalAdjustAmount(amountList));
        detailObject.put("planInfo", planInfo);

        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        Integer expireDayAutoAdjust = accountAdjustWorkOrderInfo.getExpireDayAutoAdjust();
        String key = "DJSWAYDRTZ";
        String daysKey = "DAYS";

        Map<String, Object> variables = Maps.newHashMap();
        String advancedAudit = getAdvancedAudit(config, accountAdjustWorkOrderInfo);
        variables.put("orderType", WorkOrderTypeEnum.ACCOUNT_ADJUST.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        variables.put("operatorUid", ParameterThreadLocal.getUid());
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("WORKORDERNO", accountAdjustWorkOrderInfo.getWorkOrderNo());
        if (StringUtils.isNotBlank(approveCode)) {
            dataMap.put("APPROVECODE", approveCode);
        }
        dataMap.put("ADVANCEDAUDIT", advancedAudit);
        dataMap.put("PAGEDATA", detailObject);
        // 添加减免金额（调账流程修改，需要用到此字段）
        double adjustTotal = workOrderDetail.getTotalAdjustFee() + workOrderDetail.getTotalAdjustWarrantyFee() +
                workOrderDetail.getTotalAdjustEarlySettle() + workOrderDetail.getTotalAdjustLateFee() +
                +workOrderDetail.getTotalAdjustInterest();

        dataMap.put("ADJUST_TOTAL", adjustTotal / 100d);
        // DJSWAYDRTZ：是否展示（D+%s日内未按约定还款自动调增），1:是|0:否
        dataMap.put(key, 0);
        dataMap.put(daysKey, configs.getRepayReserveConfigBo().getExpireDayAutoAdjust());
        if (expireDayAutoAdjust != null) {
            dataMap.put(key, 1);
            // 动态数值：天
            dataMap.put(daysKey, IntegerUtil.nullToZeroInt(expireDayAutoAdjust));
        }
        dataMap.put("uid", workOrderDetail.getUid());
        dataMap.put("phone", "");
        variables.put("dataMap", dataMap);
        return variables;
    }

    /**
     * 订单维度
     * @param config
     * @param accountAdjustBo
     * @param workOrderReq
     * @param approveCode
     * @return
     */
    private Map<String, Object> buildAccountAdjustVariables(Map<String, Object> config,
                                                            AccountAdjustBo accountAdjustBo,
                                                            AccountAdjustWorkOrderReq workOrderReq,
                                                            List<AccountAdjustDetailResp> workOrderDetails,
                                                            String approveCode,
                                                            List<LoanInfoNewItemFeign> ordersInfos) {
        JSONObject detailObject = new JSONObject();
        // 用户信息
        JSONObject orderInfoName = new JSONObject();
        orderInfoName.put("name", "姓名");
        orderInfoName.put("customerNo", "客户号");
        orderInfoName.put("uid", "UID");
        JSONObject orderInfoValue = new JSONObject();
        orderInfoValue.put("name", workOrderDetails.get(0).getName());
        orderInfoValue.put("customerNo", workOrderDetails.get(0).getCustomerNo());
        orderInfoValue.put("uid", workOrderDetails.get(0).getUid());

        JSONArray orderInfos = new JSONArray();
        orderInfos.add(orderInfoName);
        orderInfos.add(orderInfoValue);

        // 调整信息块-订单减免信息汇总
        JSONArray orderAdjustList = new JSONArray();
        JSONObject orderAdjustListFirstRow = new JSONObject();
        orderAdjustListFirstRow.put("orderNo", "订单号");
        orderAdjustListFirstRow.put("bankName", "资金方");
        orderAdjustListFirstRow.put("assetId", "资金包");
        orderAdjustListFirstRow.put("exceedStatus", "逾期状态");
        orderAdjustListFirstRow.put("feeTotal", "总息费");
        orderAdjustListFirstRow.put("maxAdjustAmount", "最高可减免");
        orderAdjustListFirstRow.put("adjustAmount", "减免金额");
        orderAdjustList.add(orderAdjustListFirstRow);

        Map<String, LoanInfoNewItemFeign> orderMap = ordersInfos.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, Function.identity()));
        // 调整前手续费金额总和, 调整前罚息金额, 调整前滞纳金金额总和, 调整前担保费总和, 调整前提前结清手续费总和
        Integer totalLeftFee = 0, totalLeftInterest = 0, totalLeftLateFee = 0, totalLeftWarrantyFee = 0, totalLeftAmcFee = 0, totalLeftEarlySettle = 0;
        // 调整手续费,调整担保费, 调整罚息, 调整滞纳金, 调整的提前结清手续费
        Integer totalAdjustFee = 0, totalAdjustWarrantyFee = 0, totalAdjustAmcFee = 0, totalAdjustInterest = 0, totalAdjustLateFee = 0, totalAdjustEarlySettle = 0;
        List<String> orderNoList = Lists.newArrayList();
        for (AccountAdjustDetailResp detailResp : workOrderDetails) {
            String stageOrderNo = detailResp.getStageOrderNo();
            LoanInfoNewItemFeign loanInfoNewItemFeign = orderMap.get(stageOrderNo);
            JSONObject orderAdjustListSecondRow = new JSONObject();
            orderAdjustListSecondRow.put("orderNo", stageOrderNo);
            orderAdjustListSecondRow.put("bankName", BankEnum.valueOf(loanInfoNewItemFeign.getBank()).getBankName());
            orderAdjustListSecondRow.put("assetId", loanInfoNewItemFeign.getAssetId());
            orderAdjustListSecondRow.put("exceedStatus", loanInfoNewItemFeign.getExceedStatus());
            orderAdjustListSecondRow.put("feeTotal", "-");
            orderAdjustListSecondRow.put("maxAdjustAmount", "-");
            orderAdjustListSecondRow.put("adjustAmount", "-");
            orderAdjustList.add(orderAdjustListSecondRow);

            // 剩余应还
            totalLeftFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftFee());
            totalLeftInterest += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftInterest());
            totalLeftLateFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftLateFee());
            totalLeftWarrantyFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftWarrantyFee());
            totalLeftAmcFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftAmcFee());
            totalLeftEarlySettle += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftEarlySettle());

            // 调账金额
            totalAdjustFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustFee());
            totalAdjustWarrantyFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustWarrantyFee());
            totalAdjustAmcFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustAmcFee());
            totalAdjustInterest += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustInterest());
            totalAdjustLateFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustLateFee());
            totalAdjustEarlySettle += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustEarlySettle());
            orderNoList.add(stageOrderNo);
        }
        // // 调整信息块-调整成分汇总
        JSONObject firstRow = new JSONObject();
        firstRow.put("adjustComponent", "调整成分");
        firstRow.put("fee", "利息");
        firstRow.put("warrantyFee", "担保费");
        firstRow.put("earlySettleFee", "提前结清手续费");
        firstRow.put("amcFee", "资产咨询顾问服务费");
        firstRow.put("lateFee", "违约金");
        firstRow.put("interest", "罚息");
        JSONObject secondRow = new JSONObject();
        secondRow.put("adjustComponent", "剩余应还");
        secondRow.put("fee", amountFormat(totalLeftFee));
        secondRow.put("warrantyFee", amountFormat(totalLeftWarrantyFee));
        secondRow.put("amcFee", amountFormat(totalLeftAmcFee));
        secondRow.put("earlySettleFee", amountFormat(totalLeftEarlySettle));
        secondRow.put("lateFee", amountFormat(totalLeftLateFee));
        secondRow.put("interest", amountFormat(totalLeftInterest));
        JSONObject thirdRow = new JSONObject();
        thirdRow.put("adjustComponent", "调账总金额");
        thirdRow.put("fee", amountFormat(totalAdjustFee));
        thirdRow.put("warrantyFee", amountFormat(totalAdjustWarrantyFee));
        thirdRow.put("amcFee", amountFormat(totalAdjustAmcFee));
        thirdRow.put("earlySettleFee", amountFormat(totalAdjustEarlySettle));
        thirdRow.put("lateFee", amountFormat(totalAdjustLateFee));
        thirdRow.put("interest", amountFormat(totalAdjustInterest));
        JSONArray adjustInfo = new JSONArray();
        adjustInfo.add(firstRow);
        adjustInfo.add(secondRow);
        adjustInfo.add(thirdRow);
        // 调账总金额合计
        List<Integer> amountList = Arrays.asList(totalAdjustFee, totalAdjustWarrantyFee, totalAdjustEarlySettle, totalAdjustLateFee, totalAdjustInterest);

        // 调整的分期计划明细
        JSONArray planInfo = getPlanInfo(workOrderDetails);
        detailObject.put("adjustDirection", AccountAdjustOrderDirectionEnum.valueOf(workOrderReq.getAdjustDirection()).getDesc());
        detailObject.put("adjustType", workOrderReq.getAdjustType());
        detailObject.put("adjustReason", workOrderReq.getAdjustReason());
        detailObject.put("adjustRemark", StringUtils.isBlank(workOrderReq.getDescription()) ? "无" : workOrderReq.getDescription());
        // 用户订单信息
        detailObject.put("orderInfo", orderInfos);
        detailObject.put("orderAdjustList", orderAdjustList);
        detailObject.put("adjustInfo", adjustInfo);
        detailObject.put("totalAdjustAmount", getTotalAdjustAmount(amountList));
        detailObject.put("planInfo", planInfo);

        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        Integer expireDayAutoAdjust = accountAdjustWorkOrderInfo.getExpireDayAutoAdjust();
        String key = "DJSWAYDRTZ";
        String daysKey = "DAYS";

        Map<String, Object> variables = Maps.newHashMap();
        String advancedAudit = getAdvancedAuditByCustomer(config, accountAdjustWorkOrderInfo, orderNoList);
        variables.put("orderType", WorkOrderTypeEnum.ACCOUNT_ADJUST.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        variables.put("operatorUid", ParameterThreadLocal.getUid());
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("WORKORDERNO", accountAdjustWorkOrderInfo.getWorkOrderNo());
        if (StringUtils.isNotBlank(approveCode)) {
            dataMap.put("APPROVECODE", approveCode);
        }
        dataMap.put("ADVANCEDAUDIT", advancedAudit);
        dataMap.put("PAGEDATA", detailObject);
        // 添加减免金额（调账流程修改，需要用到此字段）
        double adjustTotal = totalAdjustFee + totalAdjustWarrantyFee + totalAdjustAmcFee + totalAdjustInterest +
                totalAdjustLateFee + totalAdjustEarlySettle;

        dataMap.put("ADJUST_TOTAL", adjustTotal / 100d);
        // DJSWAYDRTZ：是否展示（D+%s日内未按约定还款自动调增），1:是|0:否
        dataMap.put(key, 0);
        dataMap.put(daysKey, configs.getRepayReserveConfigBo().getExpireDayAutoAdjust());
        if (expireDayAutoAdjust != null) {
            dataMap.put(key, 1);
            // 动态数值：天
            dataMap.put(daysKey, IntegerUtil.nullToZeroInt(expireDayAutoAdjust));
        }

        variables.put("dataMap", dataMap);
        return variables;
    }

    /**
     * 客户维度
     */
    private Map<String, Object> buildAdjustVariablesByCustomer(Map<String, Object> config,
                                                               AccountAdjustBo accountAdjustBo,
                                                               List<AccountAdjustDetailResp> workOrderDetail,
                                                               StartWorkOrderReq startWorkOrderReq,
                                                               TnqBillRespFeignV2 byUidBillsV2, UserApplyInfoResp userApplyInfoResp) {
        Map<String, LoanInfoNewItemFeignV2> orderCollect = byUidBillsV2.getLoanList().stream().collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
        Map<String, StartWorkOrderReq.AccountAdjustTrial> reqOrderCollect = startWorkOrderReq.getOrderInfoList().stream()
                .collect(Collectors.toMap(StartWorkOrderReq.AccountAdjustTrial::getOrderNo, Function.identity()));

        JSONObject detailObject = new JSONObject();
        // 用户信息
        JSONObject orderInfoName = new JSONObject();
        orderInfoName.put("name", "姓名");
        orderInfoName.put("customerNo", "客户号");
        orderInfoName.put("uid", "UID");
        JSONObject orderInfoValue = new JSONObject();
        orderInfoValue.put("name", workOrderDetail.get(0).getName());
        orderInfoValue.put("customerNo", workOrderDetail.get(0).getCustomerNo());
        orderInfoValue.put("uid", workOrderDetail.get(0).getUid());

        JSONArray orderInfos = new JSONArray();
        orderInfos.add(orderInfoName);
        orderInfos.add(orderInfoValue);

        // 调整信息块-订单减免信息汇总
        JSONArray orderAdjustList = new JSONArray();
        JSONObject orderAdjustListFirstRow = new JSONObject();
        orderAdjustListFirstRow.put("orderNo", "订单号");
        orderAdjustListFirstRow.put("bankName", "资金方");
        orderAdjustListFirstRow.put("assetId", "资金包");
        orderAdjustListFirstRow.put("exceedStatus", "逾期状态");
        orderAdjustListFirstRow.put("feeTotal", "总息费");
        orderAdjustListFirstRow.put("maxAdjustAmount", "最高可减免");
        orderAdjustListFirstRow.put("adjustAmount", "减免金额");
        orderAdjustList.add(orderAdjustListFirstRow);

        // 调整前手续费金额总和, 调整前罚息金额, 调整前滞纳金金额总和, 调整前担保费总和, 调整前资产管理咨询费总和, 调整前提前结清手续费总和
        Integer totalLeftFee = 0, totalLeftInterest = 0, totalLeftLateFee = 0, totalLeftWarrantyFee = 0, totalLeftAmcFee = 0, totalLeftEarlySettle = 0;
        // 调整手续费,调整担保费, 调整资产管理咨询费, 调整罚息, 调整滞纳金, 调整的提前结清手续费
        Integer totalAdjustFee = 0, totalAdjustWarrantyFee = 0, totalAdjustAmcFee = 0, totalAdjustInterest = 0, totalAdjustLateFee = 0, totalAdjustEarlySettle = 0;
        List<String> orderNoList = Lists.newArrayList();
        for (AccountAdjustDetailResp detailResp : workOrderDetail) {
            String stageOrderNo = detailResp.getStageOrderNo();
            StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial = reqOrderCollect.get(stageOrderNo);
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderCollect.get(stageOrderNo);
            JSONObject orderAdjustListSecondRow = new JSONObject();
            orderAdjustListSecondRow.put("orderNo", stageOrderNo);
            orderAdjustListSecondRow.put("bankName", BankEnum.valueOf(loanInfoNewItemFeignV2.getBank()).getBankName());
            orderAdjustListSecondRow.put("assetId", loanInfoNewItemFeignV2.getAssetId());
            orderAdjustListSecondRow.put("exceedStatus", loanInfoNewItemFeignV2.getExceedStatus());
            orderAdjustListSecondRow.put("feeTotal", amountFormat(accountAdjustTrial.getFeeTotal()));
            orderAdjustListSecondRow.put("maxAdjustAmount", amountFormat(accountAdjustTrial.getMaxAdjustAmount()));
            orderAdjustListSecondRow.put("adjustAmount", amountFormat(accountAdjustTrial.getAdjustAmount()));
            orderAdjustList.add(orderAdjustListSecondRow);

            // 剩余应还
            totalLeftFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftFee());
            totalLeftInterest += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftInterest());
            totalLeftLateFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftLateFee());
            totalLeftWarrantyFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftWarrantyFee());
            totalLeftAmcFee += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftAmcFee());
            totalLeftEarlySettle += IntegerUtil.nullToZeroInt(detailResp.getTotalLeftEarlySettle());

            // 调账金额
            totalAdjustFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustFee());
            totalAdjustWarrantyFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustWarrantyFee());
            totalAdjustAmcFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustAmcFee());
            totalAdjustInterest += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustInterest());
            totalAdjustLateFee += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustLateFee());
            totalAdjustEarlySettle += IntegerUtil.nullToZeroInt(detailResp.getTotalAdjustEarlySettle());
            orderNoList.add(stageOrderNo);
        }
        // // 调整信息块-调整成分汇总
        JSONObject firstRow = new JSONObject();
        firstRow.put("adjustComponent", "调整成分");
        firstRow.put("fee", "利息");
        firstRow.put("warrantyFee", "担保费");
        firstRow.put("amcFee", "资产咨询顾问服务费");
        firstRow.put("earlySettleFee", "提前结清手续费");
        firstRow.put("lateFee", "违约金");
        firstRow.put("interest", "罚息");
        JSONObject secondRow = new JSONObject();
        secondRow.put("adjustComponent", "剩余应还");
        secondRow.put("fee", amountFormat(totalLeftFee));
        secondRow.put("warrantyFee", amountFormat(totalLeftWarrantyFee));
        secondRow.put("amcFee", amountFormat(totalLeftAmcFee));
        secondRow.put("earlySettleFee", amountFormat(totalLeftEarlySettle));
        secondRow.put("lateFee", amountFormat(totalLeftLateFee));
        secondRow.put("interest", amountFormat(totalLeftInterest));
        JSONObject thirdRow = new JSONObject();
        thirdRow.put("adjustComponent", "调账总金额");
        thirdRow.put("fee", amountFormat(totalAdjustFee));
        thirdRow.put("warrantyFee", amountFormat(totalAdjustWarrantyFee));
        thirdRow.put("amcFee", amountFormat(totalAdjustAmcFee));
        thirdRow.put("earlySettleFee", amountFormat(totalAdjustEarlySettle));
        thirdRow.put("lateFee", amountFormat(totalAdjustLateFee));
        thirdRow.put("interest", amountFormat(totalAdjustInterest));
        JSONArray adjustInfo = new JSONArray();
        adjustInfo.add(firstRow);
        adjustInfo.add(secondRow);
        adjustInfo.add(thirdRow);
        // 调账总金额合计
        List<Integer> amountList = Arrays.asList(totalAdjustFee, totalAdjustWarrantyFee, totalAdjustAmcFee, totalAdjustEarlySettle, totalAdjustLateFee, totalAdjustInterest);

        // 调整的分期计划明细
        JSONArray planInfo = getPlanInfo(workOrderDetail);
        detailObject.put("adjustDirection", AccountAdjustOrderDirectionEnum.valueOf(startWorkOrderReq.getAdjustDirection().name()).getDesc());
        detailObject.put("adjustType", startWorkOrderReq.getAdjustType());
        detailObject.put("adjustReason", startWorkOrderReq.getAdjustReason());
        detailObject.put("adjustRemark", StringUtils.isBlank(startWorkOrderReq.getDescription()) ? "无" : startWorkOrderReq.getDescription());
        // 用户订单信息
        detailObject.put("orderInfo", orderInfos);
        detailObject.put("orderAdjustList", orderAdjustList);
        detailObject.put("adjustInfo", adjustInfo);
        detailObject.put("totalAdjustAmount", getTotalAdjustAmount(amountList));
        detailObject.put("planInfo", planInfo);

        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        Integer expireDayAutoAdjust = accountAdjustWorkOrderInfo.getExpireDayAutoAdjust();
        String key = "DJSWAYDRTZ";
        String daysKey = "DAYS";
        String fpnKey = "ISFPN";


        Map<String, Object> variables = Maps.newHashMap();
        // 是否走多级审批
        String advancedAudit = getAdvancedAuditByCustomer(config, accountAdjustWorkOrderInfo, orderNoList);
        variables.put("orderType", WorkOrderTypeEnum.CUSTOMER_ACCOUNT_ADJUST.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        variables.put("operatorUid", ParameterThreadLocal.getUid());
        HashMap<String, Object> dataMap = new HashMap<>();
        dataMap.put("WORKORDERNO", accountAdjustWorkOrderInfo.getWorkOrderNo());
        dataMap.put("ADVANCEDAUDIT", advancedAudit);
        dataMap.put("PAGEDATA", detailObject);
        dataMap.put("fileResoure", startWorkOrderReq.getAnnexSource());
        // 添加调账类型
        dataMap.put("adjustType", startWorkOrderReq.getAdjustType());
        // 添加减免金额（调账审批流程用到此字段）
        double adjustTotal = totalAdjustFee + totalAdjustWarrantyFee + totalAdjustAmcFee + totalAdjustInterest +
                totalAdjustLateFee + totalAdjustEarlySettle;

        dataMap.put("ADJUST_TOTAL", adjustTotal / 100d);
        // DJSWAYDRTZ：是否展示（D+%s日内未按约定还款自动调增），1:是|0:否
        dataMap.put(key, 0);
        dataMap.put(daysKey, configs.getRepayReserveConfigBo().getExpireDayAutoAdjust());
        if (expireDayAutoAdjust != null && expireDayAutoAdjust > 0) {
            dataMap.put(key, 1);
            // 动态数值：天
            dataMap.put(daysKey, IntegerUtil.nullToZeroInt(expireDayAutoAdjust));
        }

        // ISFPN：是否富强公证，1:是|0:否
        ConfirmScenceEnum confirmScenceEnum = accountAdjustBo.getConfirmScenceEnum();
        if (Objects.nonNull(confirmScenceEnum) && confirmScenceEnum.equals(ConfirmScenceEnum.FPN_CONFIRM)) {
            dataMap.put(fpnKey, 1);
        } else {
            dataMap.put(fpnKey, 0);
        }
        if (userApplyInfoResp != null) {
            dataMap.put("uid", userApplyInfoResp.getUid());
            dataMap.put("phone", userApplyInfoResp.getMobile());
        }
        variables.put("dataMap", dataMap);
        return variables;
    }


    /**
     * 是否走多级审批-订单维度
     * @param config
     * @param accountAdjustWorkOrderInfo
     * @return
     */
    private String getAdvancedAudit(Map<String, Object> config,
                                    AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        ArrayList<Integer> sorts = Lists.newArrayList(accountAdjustWorkOrderInfo.getFee(), accountAdjustWorkOrderInfo.getInterest(),
                accountAdjustWorkOrderInfo.getLateFee(), accountAdjustWorkOrderInfo.getWarrantyFee(), accountAdjustWorkOrderInfo.getEarlySettle());
        Integer maxAmount = sorts.stream().max(Comparator.comparing(Function.identity())).get();
        if (maxAmount < Integer.valueOf(config.get("amount").toString())) {
            List<String> status = Collections.singletonList(WorkOrderStatusEnum.FINISHED.name());
            DateTime now = DateUtil.getStartDateTimeOfDay(new Date());
            Date startDate = now.toDate();
            Date endDate = now.plusDays(1).toDate();
            // 查询当天的工单，
            List<AccountAdjustWorkOrder> adjustWorkOrders = workOrderRepository.queryWorkOrderRecordByOrderNoAndStatus(
                    accountAdjustWorkOrderInfo.getStageOrderNo(), status, startDate, endDate);
            return CollectionUtils.isEmpty(adjustWorkOrders) ? "false" : "true";
        }
        return "true";
    }

    /**
     * 是否走多级审批-客户维度
     * @param config
     * @param accountAdjustWorkOrderInfo
     * @return
     */
    private String getAdvancedAuditByCustomer(Map<String, Object> config,
                                              AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo,
                                              List<String> orderNos) {
        ArrayList<Integer> sorts = Lists.newArrayList(accountAdjustWorkOrderInfo.getFee(), accountAdjustWorkOrderInfo.getInterest(),
                accountAdjustWorkOrderInfo.getLateFee(), accountAdjustWorkOrderInfo.getWarrantyFee(), accountAdjustWorkOrderInfo.getEarlySettle());
        Integer maxAmount = sorts.stream().max(Comparator.comparing(Function.identity())).get();
        if (maxAmount < Integer.parseInt(config.get("amount").toString())) {
            List<String> status = Collections.singletonList(WorkOrderLockEnum.SUCCESS.name());
            DateTime now = DateUtil.getStartDateTimeOfDay(new Date());
            Date startDate = now.toDate();
            Date endDate = now.plusDays(1).toDate();
            // 查询当天的工单
            List<AccountAdjustTransLog> accountAdjustTransLog = accountAdjustTransLogRepository.getAccountAdjustTransLog(orderNos, status, startDate, endDate);
            return CollectionUtils.isEmpty(accountAdjustTransLog) ? "false" : "true";
        }
        return "true";
    }


    private JSONArray getPlanInfo(AccountAdjustDetailResp workOrderDetail) {
        return getPlanInfo(Collections.singletonList(workOrderDetail));
    }

    private JSONArray getPlanInfo(List<AccountAdjustDetailResp> workOrderDetailList) {
        JSONArray planInfos = new JSONArray();
        JSONObject firstRow = new JSONObject();
        firstRow.put("orderNo", getJsonObject("订单号", false));
        firstRow.put("planNo", getJsonObject("分期计划号", false));
        firstRow.put("exceedStatus", getJsonObject("逾期状态", false));
        firstRow.put("obtainedLabel", getJsonObject("获取标", false));
        firstRow.put("leftFee", getJsonObject("剩余应还利息", false));
        firstRow.put("leftWarrantyFee", getJsonObject("剩余应还担保费", false));
        firstRow.put("leftAmcFee", getJsonObject("剩余资产咨询顾问服务费", false));
        firstRow.put("leftEarlySettleFee", getJsonObject("剩余应还提前结清手续费", false));
        firstRow.put("leftLateFee", getJsonObject("剩余应还违约金", false));
        firstRow.put("leftInterest", getJsonObject("剩余应还罚息", false));
        firstRow.put("adjustFee", getJsonObject("调整利息", false));
        firstRow.put("adjustWarrantyFee", getJsonObject("调整担保费", false));
        firstRow.put("adjustAmcFee", getJsonObject("调整资产咨询顾问服务费", false));
        firstRow.put("adjustEarlySettleFee", getJsonObject("调整提前结清手续费", false));
        firstRow.put("adjustLateFee", getJsonObject("调整违约金", false));
        firstRow.put("adjustInterest", getJsonObject("调整罚息", false));
        firstRow.put("afterLeftFee", getJsonObject("调整后应还利息", false));
        firstRow.put("afterLeftWarrantyFee", getJsonObject("调整后应还担保费", false));
        firstRow.put("afterLeftAmcFee", getJsonObject("调整后应还资产咨询顾问服务费", false));
        firstRow.put("afterLeftEarlySettleFee", getJsonObject("调整后应还提前结清手续费", false));
        firstRow.put("afterLeftLateFee", getJsonObject("调整后应还违约金", false));
        firstRow.put("afterLeftInterest", getJsonObject("调整后应还罚息", false));
        planInfos.add(firstRow);

        for (AccountAdjustDetailResp workOrderDetail : workOrderDetailList) {
            List<AccountAdjustPlanInfoDto> planInfoDtos = workOrderDetail.getPlanInfos();
            for (AccountAdjustPlanInfoDto planInfoDto : planInfoDtos) {
                AccountAdjustPlanInfoDto.AdjustComponentInfo adjustComponentInfo = planInfoDto.getAdjustComponentInfos().get(0);
                String showColor = adjustComponentInfo.getShowColor();
                boolean isShow = false;
                if ("GRAY".equals(showColor)) {
                    isShow = true;
                }
                JSONObject row = new JSONObject();
                row.put("orderNo", getJsonObject(workOrderDetail.getStageOrderNo(), isShow));
                row.put("planNo", getJsonObject(planInfoDto.getStagePlanNo(), isShow));
                row.put("exceedStatus", getJsonObject(planInfoDto.getExceedStatus(), isShow));
                row.put("obtainedLabel", getJsonObject(planInfoDto.getObtainedLabel(), isShow));
                List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = planInfoDto.getAdjustComponentInfos();
                Map<ComponentsEnum, AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfoMap = componentInfos.stream()
                        .collect(Collectors.toMap(AccountAdjustPlanInfoDto.AdjustComponentInfo::getComponents, Function.identity()));
                row.put("leftFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.FEE), "LEFT"));
                row.put("leftWarrantyFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.WARRANTY_FEE), "LEFT"));
                row.put("leftAmcFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.AMC_FEE), "LEFT"));
                row.put("leftEarlySettleFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.EARLY_SETTLE_FEE), "LEFT"));
                row.put("leftLateFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.LATE_FEE), "LEFT"));
                row.put("leftInterest", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.INTEREST), "LEFT"));
                row.put("adjustFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.FEE), "ADJUST"));
                row.put("adjustWarrantyFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.WARRANTY_FEE), "ADJUST"));
                row.put("adjustAmcFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.AMC_FEE), "ADJUST"));
                row.put("adjustEarlySettleFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.EARLY_SETTLE_FEE), "ADJUST"));
                row.put("adjustLateFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.LATE_FEE), "ADJUST"));
                row.put("adjustInterest", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.INTEREST), "ADJUST"));
                row.put("afterLeftFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.FEE), "AFTER"));
                row.put("afterLeftWarrantyFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.WARRANTY_FEE), "AFTER"));
                row.put("afterLeftAmcFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.AMC_FEE), "AFTER"));
                row.put("afterLeftEarlySettleFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.EARLY_SETTLE_FEE), "AFTER"));
                row.put("afterLeftLateFee", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.LATE_FEE), "AFTER"));
                row.put("afterLeftInterest", getAmountJsonObject(componentInfoMap.get(ComponentsEnum.INTEREST), "AFTER"));
                planInfos.add(row);
            }
        }
        return planInfos;
    }

    private JSONObject getJsonObject(String value, boolean showColor) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("value", value);
        if (showColor) {
            jsonObject.put("color", "GRAY");
        }
        return jsonObject;
    }

    private JSONObject getAmountJsonObject(AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo, String status) {
        JSONObject jsonObject = new JSONObject();
        if ("LEFT".equals(status)) {
            jsonObject.put("value", amountFormat(componentInfo.getLeftAmount()));
            if ("GRAY".equals(componentInfo.getShowColor())) {
                jsonObject.put("color", componentInfo.getShowColor());
            }
        } else if ("ADJUST".equals(status)) {
            jsonObject.put("value", amountFormat(componentInfo.getAdjustAmount()));
            jsonObject.put("color", componentInfo.getShowColor());
        } else {
            jsonObject.put("value", amountFormat(componentInfo.getAfterLeftAmount()));
            if ("GRAY".equals(componentInfo.getShowColor())) {
                jsonObject.put("color", componentInfo.getShowColor());
            }
        }
        return jsonObject;
    }

    private String getTotalAdjustAmount(List<Integer> amounts) {
        int sum = amounts.stream().mapToInt(a -> a == null ? 0 : a).sum();
        return amountFormat(sum);
    }

    private String amountFormat(Integer amount) {
        amount = amount == null ? 0 : amount;
        if (amount == 0) {
            return "-";
        }
        BigDecimal bigDecimal = new BigDecimal(amount).divide(BigDecimal.valueOf(100)).setScale(2, RoundingMode.DOWN);
        DecimalFormat format = new DecimalFormat("0.00");
        return format.format(bigDecimal);
    }

    public List<String> getFileBase64Encode(List<String> paths) {
        List<String> files = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(paths)) {
            for (String path : paths) {
                InputStream inputStream = s3Service.downloadFile(bucketName, path);
                int i = path.indexOf("_");
                String fileName = path.substring(i++);
                try {
                    byte[] bytes = IOUtils.toByteArray(inputStream);
                    String encode = Base64.getEncoder().encodeToString(bytes);
                    files.add(fileName + "," + encode);
                } catch (IOException e) {
                    log.warn("文件转化Base64失败，path:{}", path);
                    throw new CjjClientException(12001, "文件转化Base64失败!");
                }
            }
        }
        return files;
    }


    public ProcessInstanceResp startRepayReverseProcess(SubmitReverseWorkOrderReq req) {
        RepayReverseConfig repayReverseConfig = configs.getRepayReverseConfig();
        Map<String, Object> variables = buildRepayReverseVariables(repayReverseConfig, req);
        LocalDate localDate = new LocalDate();
        LocalDate localDate1 = localDate.plusDays(repayReverseConfig.getDueDate());
        Date date = localDate1.toDate();
        String issue = "『" + workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()) + "』" + "发起" + "『冲销工单』";
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(repayReverseConfig.getProcessKey())
                        .attachments(buildEntryAttachment(req.getAttachmentBos()))
                        .dueDate(date)// 当前时间加上过期天数
                        .issue(issue)// 任务摘要
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                        .variables(variables)
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    private List<String> buildEntryAttachment(List<AttachmentBo> attachmentBos) {
        if (CollectionUtils.isNotEmpty(attachmentBos)) {
            List<String> multipartFileArray = new ArrayList<>();
            for (AttachmentBo attachment : attachmentBos) {
                try {
                    InputStream inputStream = accountEntryProxy.downloadFile(attachment.getFileId());
                    MockMultipartFile file = new MockMultipartFile(attachment.getFileName(), inputStream);
                    multipartFileArray.add(attachment.getFileName() + "," + Base64.getEncoder().encodeToString(file.getBytes()));
                } catch (IOException e) {
                    log.warn("buildAttachment error", e);
                    throw new CjjClientException(12001, "文件打开失败，请核对");
                }
            }
            return multipartFileArray;
        }
        return Collections.emptyList();
    }

    private Map<String, Object> buildRepayReverseVariables(RepayReverseConfig repayReverseConfig, SubmitReverseWorkOrderReq req) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.REPAY_REVERSE.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        if (REPAY_REVERSE_PROCESS_KEY.equals(repayReverseConfig.getProcessKey())) {
            Map<String, Object> dataMap = Maps.newHashMap();
            dataMap.put("AUDITORURL", repayReverseConfig.getAuditorUrl());
            dataMap.put("OPERATORURL", repayReverseConfig.getOperatorUrl());
            variables.put("dataMap", dataMap);
            variables.put("CMOKAZ", JSON.toJSONString(buildRepayReverseInfo(req)));
        } else {
            variables.put("auditorUrl", repayReverseConfig.getAuditorUrl());
            variables.put("operatorUrl", repayReverseConfig.getOperatorUrl());
        }
        return variables;

    }

    private RepayReverseWorkOrderResp buildRepayReverseInfo(SubmitReverseWorkOrderReq req) {
        List<WorkOrderRepayReverseWithBLOBs> reverseWithBLOBsList = new ArrayList<>();
        for (IncomeTradeReq tradeReq : req.getIncomeTradeReqList()) {
            reverseWithBLOBsList.addAll(RepayReverseConverter.toWorkOrderRepayReverseWithBLOBs(tradeReq, req));
        }
        RepayReverseWorkOrderResp resp = new RepayReverseWorkOrderResp();
        PageInfo<WorkOrderRepayReverseWithBLOBs> pageInfo = new PageInfo<>(reverseWithBLOBsList);
        resp.setTotalNum(pageInfo.getTotal());
        resp.setTotalPages(pageInfo.getPages());
        if (org.springframework.util.CollectionUtils.isEmpty(reverseWithBLOBsList)) {
            resp.setList(Collections.emptyList());
            return resp;
        }
        List<IncomeTradeResp> tradeRespList = workOrderRepayReverseWithBLOBsConverter.toIncomeTradeRespList(reverseWithBLOBsList);

        // 按分期排序
        tradeRespList = tradeRespList.stream()
                .sorted(Comparator.comparing(IncomeTradeResp::getStageOrderNo))
                .sorted(Comparator.comparing(IncomeTradeResp::getStagePlanNo))
                .collect(Collectors.toList());

        // 分期号对应的成分列表
        List<String> billNoList = tradeRespList.stream().map(IncomeTradeResp::getStageOrderNo)
                .collect(Collectors.toList());

        Map<String, String> termStatus = stageOrderService.getRepaymentStatusMap(billNoList);
        tradeRespList.forEach(incomeTradeResp -> {
            incomeTradeResp.setStatus(termStatus.get(incomeTradeResp.getStagePlanNo()));
        });
        resp.setList(tradeRespList);
        resp.setUid(personProxy.getUidByCustomNo(reverseWithBLOBsList.get(0).getCustomerNo()));
        int totalAmount = reverseWithBLOBsList.stream()
                .mapToInt(WorkOrderRepayReverse::getAmount).sum();
        resp.setTotalAmount(totalAmount);
        return resp;
    }


    public ProcessInstanceResp startRemittanceProcess(RemittanceStartReq req) {
        Map<String, Object> remittanceConfig = configs.getRemittanceConfig();
        LocalDate localDate = new LocalDate();
        LocalDate localDate1 = localDate.plusDays(Integer.parseInt(remittanceConfig.get("dueDate").toString()));
        Date date = localDate1.toDate();
        String issue = "『" + workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()) + "』" + "发起" + "『放款冲销工单』";
        String processKey = remittanceConfig.get("processKey").toString();
        Map<String, Object> variables = buildRemittanceVariables(remittanceConfig, processKey, req);
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .attachments(buildReittanceAttachments(req.getRemittanceAttachmentBo()))
                        .issue(issue)// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                        .variables(variables)
                        .build();

        return flowplusFeignDelegator.startProcess(processInstanceReq);

    }

    private List<String> buildReittanceAttachments(RemittanceStartReq.RemittanceAttachmentBo remittanceAttachmentBo) {
        if (Objects.nonNull(remittanceAttachmentBo) && CollectionUtils.isNotEmpty(remittanceAttachmentBo.getCertificates())) {

            List<AttachmentBo> attachmentBos = new ArrayList<>();
            for (RemittanceStartReq.RemittanceAttachmentBo.Certificate certificate : remittanceAttachmentBo.getCertificates()) {
                AttachmentBo attachmentBo = AttachmentBo.builder().fileId(certificate.getFileId()).fileName(certificate.getFileName()).url(certificate.getUrl()).build();
                attachmentBos.add(attachmentBo);
            }
            return buildEntryAttachment(attachmentBos);
        }
        return Collections.emptyList();
    }

    private Map<String, Object> buildRemittanceVariables(Map<String, Object> remittanceConfig, String processKey, RemittanceStartReq req) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.REMITTANCE.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        if (REMITTANCE_PROCESS_KEY.equals(processKey)) {
            HashMap<Object, Object> dataMap = Maps.newHashMap();
            dataMap.put("OPERATORURL", remittanceConfig.get("operatorUrl"));
            dataMap.put("AUDITORURL", remittanceConfig.get("auditorUrl"));
            variables.put("dataMap", dataMap);
            variables.put("CMOKAZ", buildRemittanceInfo(req));
        } else {
            variables.put("operatorurl", remittanceConfig.get("operatorUrl"));
            variables.put("auditorurl", remittanceConfig.get("auditorUrl"));
        }
        return variables;
    }

    private String buildRemittanceInfo(RemittanceStartReq req) {
        TaskInfoResp resp = new TaskInfoResp();
        RemittanceTaskInfoBo taskInfoBo = new RemittanceTaskInfoBo();
        taskInfoBo.setRemittanceStartReq(req);
        resp.setRemittanceTaskInfoBoList(Collections.singletonList(taskInfoBo));

        int principalAmount = req
                .getRemittanceOrderBos().stream()
                .mapToInt(e -> ObjectUtils.defaultIfNull(e.getPrincipal(), 0))
                .sum();
        int reversedAmount = req
                .getRemittanceOrderBos().stream()
                .mapToInt(RemittanceOrderBo::getReversedAmount)
                .sum();

        resp.setPrincipalAmount(principalAmount);
        resp.setReverseAmount(reversedAmount);
        resp.setTotalSize(req.getRemittanceOrderBos().size());
        return JSON.toJSONString(resp);
    }

    public ProcessInstanceReq bulidProcessInstanceReq(RefundChargeUpSubmitReq submitReq, Refund refund, List<RefundCompensationBo> compensationBos, boolean noApprovalFlag) {
        RefundConfigBo refundConfig = configs.getRefundConfig();
        LocalDate localDate = new LocalDate();
        LocalDate localDate1 = localDate.plusDays(refundConfig.getDueDate());
        List<String> attachments = buildAttachments(submitReq.getAttachmentNos());
        Date date = localDate1.toDate();
        Map<String, Object> variables = buildRefundVariables(refund, submitReq, compensationBos, noApprovalFlag);
        return ProcessInstanceReq
                .builder()
                .processKey(getRefundProcessKey(submitReq))
                .attachments(attachments)
                .issue(refund.getRefundSecondReasonName() + "-" + refund.getRefundNo())// 任务摘要
                .dueDate(date)// 当前时间加上过期天数
                // 任务描述
                .description(refund.getRefundReasonDetail())
                // 任务简要说明（用于移动端显示）
                .summary(refund.getRefundSecondReasonName() + "-" + refund.getRefundNo())
                .variables(variables)
                .build();
    }

    /**
     * 人员限制,不支持系统提交
     * @param submitReq
     * @param refund
     * @param compensationBos
     * @return
     */
    public ProcessInstanceResp startRefundWorkOrder(RefundChargeUpSubmitReq submitReq, Refund refund, List<RefundCompensationBo> compensationBos, boolean noApprovalFlag) {
        ProcessInstanceReq processInstanceReq = bulidProcessInstanceReq(submitReq, refund, compensationBos, noApprovalFlag);
        return flowplusFeignDelegator.startProcess(processInstanceReq);

    }

    public ProcessInstanceResp startRefundWorkOrderV2(RefundChargeUpSubmitReq submitReq, Refund refund, List<RefundCompensationBo> compensationBos, boolean noApprovalFlag) {
        ProcessInstanceReq processInstanceReq = bulidProcessInstanceReq(submitReq, refund, compensationBos, noApprovalFlag);
        return flowplusFeignDelegator.startProcessV2(processInstanceReq);

    }

    private String getRefundProcessKey(RefundChargeUpSubmitReq submitReq) {
        RefundConfigBo refundConfig = configs.getRefundConfig();
        if (submitReq.getRefundType() == RefundType.SINGLE_REFUND
                || submitReq.getRefundType() == RefundType.BATCH_REFUND) {
            return refundConfig.getProcessKey();
        }
        if (submitReq.getRefundType() == RefundType.COMPENSATION_REFUND) {
            return refundConfig.getCompensationProcessKey();
        }
        throw new CjjClientException(12001, "退款类型异常");
    }

    private List<String> buildAttachments(List<String> attachmentNos) {
        List<String> multipartFileArray = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(attachmentNos)) {
            List<RefundAttachment> attachments = refundRepository.getRefundAttachmentWithAttachmentNos(attachmentNos);
            attachments.forEach(attachment -> {
                InputStream inputStream = fileUploadService.download(attachment.getAttachmentNo(), refundAttachmentService.folderPath());
                MockMultipartFile file;
                try {
                    file = new MockMultipartFile(attachment.getAttachmentName(), attachment.getAttachmentName(), attachment.getContentType(), inputStream);
                    multipartFileArray.add(file.getOriginalFilename() + "," + Base64.getEncoder().encodeToString(file.getBytes()));
                } catch (IOException e) {
                    throw new CjjClientException(12001, "文件打开失败，请核对");
                }
            });
        }
        return multipartFileArray;
    }

    private List<String> buildAttachmentsUpdate(List<String> attachmentNos) {
        List<String> files = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(attachmentNos)) {
            for (String path : attachmentNos) {
                InputStream inputStream = getChargeFileStream(path);
                int i = path.indexOf("_");
                String fileName = path.substring(i++);
                try {
                    byte[] bytes = IOUtils.toByteArray(inputStream);
                    String encode = Base64.getEncoder().encodeToString(bytes);
                    files.add(fileName + "," + encode);
                } catch (IOException e) {
                    log.warn("文件转化Base64失败，path:{}", path);
                    throw new CjjClientException(12001, "文件转化Base64失败!");
                } finally {
                    IOUtils.closeQuietly(inputStream);
                }
            }
        }
        return files;
    }

    /**
     * 下周文件
     * @param fileId 文件id
     * @return stream
     */
    public InputStream getChargeFileStream(String fileId) {
        try {
            InputStream inputStream = fileUploadService.download(fileId, workOrderService.chargeFolderPath());
            return inputStream;
        } catch (Exception ex) {
            log.warn("getChargeFile error:{}", ex.getMessage());
        }
        return null;
    }

    private List<String> buildOfflineAttachments(List<String> attachmentNos) {
        List<String> multipartFileArray = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(attachmentNos)) {
            for (String attachmentNo : attachmentNos) {
                InputStream inputStream = fileUploadService.download(attachmentNo);
                MockMultipartFile file;
                try {
                    file = new MockMultipartFile(UUID.randomUUID().toString(), inputStream);
                    multipartFileArray.add(file.getName().concat(".jpg") + "," + Base64.getEncoder().encodeToString(file.getBytes()));
                } catch (IOException e) {
                    throw new CjjClientException(12001, "文件打开失败，请核对");
                }
            }
        }
        return multipartFileArray;
    }

    private Map<String, Object> buildRefundVariables(Refund refund, RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos, boolean noApprovalFlag) {
        Optional<UserApplyInfoResp> userApplyInfoRespOptional = getUserApplyInfoResp(submitReq, compensationBos);
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.REFUND.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        // 收款信息
        UserApplyInfoResp userApplyInfoResp = userApplyInfoRespOptional.orElse(null);
        buildDataMap(submitReq, variables, noApprovalFlag, userApplyInfoResp, refund);
        if (submitReq.getRefundType() == RefundType.SINGLE_REFUND
                || submitReq.getRefundType() == RefundType.BATCH_REFUND) {
            buildZDataMap(submitReq, variables, refund.getRefundNo());
        }
        if (submitReq.getRefundType() == RefundType.COMPENSATION_REFUND) {
            buildZDataMap4Compensation(submitReq, variables, refund.getRefundNo(), compensationBos);
        }

        return variables;

    }

    /**
     * 查询用户申请信息
     * @param submitReq 提交请求
     * @param compensationBos 退款补偿
     * @return 用户申请信息
     */
    public Optional<UserApplyInfoResp> getUserApplyInfoResp(RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos) {
        try {
            // 获取借款人uid
            Optional<String> uidOptional = getUserApplyInfoRespByBankSerial(submitReq, compensationBos);
            return uidOptional.map(s -> personasFeignClientProxy.findPersonasInfo(s));
        } catch (Exception e) {
            log.warn("submitBy[{}]发起退款工单获取个人信息异常", submitReq.getSubmitBy(), e);
            return Optional.empty();
        }
    }

    private Optional<String> getUserApplyInfoRespByBankSerial(RefundChargeUpSubmitReq submitReq, List<RefundCompensationBo> compensationBos) {
        // 直接获取uid
        if (CollectionUtils.isNotEmpty(compensationBos)) {
            Optional<String> firstUid = compensationBos.stream().map(RefundCompensationBo::getUid).filter(StringUtils::isNotBlank).findFirst();
            if (firstUid.isPresent()) {
                return firstUid;
            }
        }
        // 通过bankSerial1获取uid
        if (Objects.isNull(submitReq) || CollectionUtils.isEmpty(submitReq.getVoucherReqs())) {
            return Optional.empty();
        }
        Optional<String> bankSerialOptional = submitReq.getVoucherReqs().stream().map(RefundVoucherReq::getBankSerial).filter(StringUtils::isNotBlank).findAny();
        return bankSerialOptional.flatMap(s -> Optional.ofNullable(overFlowPaymentService.queryOverFlowPaymentBybankSerial(s)).map(OverFlowPayment::getRepayUid));
    }

    private void buildZDataMap4Compensation(RefundChargeUpSubmitReq submitReq, Map<String, Object> variables, String refundNo, List<RefundCompensationBo> compensationBos) {
        List<JSONObject> innerJsons = Lists.newArrayList();
        List<JSONObject> innerJsons2 = Lists.newArrayList();

        for (RefundCompensationBo compensationBo : compensationBos) {
            RefundCompensationOrderLog orderLog = refundRepository.getRefundCompensationOrderLog(refundNo, compensationBo.getLoanRepaidBo().getOrderNo());
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("REFUNDNO", orderLog.getRefundNo());
            jsonObject.put("ORDERNO", orderLog.getOrderNo());
            jsonObject.put("NAME", orderLog.getName());
            jsonObject.put("IDENTIFICATIONNO", orderLog.getIdentificationNo());
            jsonObject.put("DEBITCARD", AoCardServiceImpl.maskCardNo(orderLog.getDebitCard()));
            jsonObject.put("MOBILE", orderLog.getMobile());
            jsonObject.put("BANK", orderLog.getBank());
            jsonObject.put("BUSINESSTYPE", orderLog.getBusinessType());
            jsonObject.put("REPAIDPRINCIPAL", formatToNumber(orderLog.getRepaidPrincipal()));
            jsonObject.put("REPAIDFEE", formatToNumber(orderLog.getRepaidFee()));
            jsonObject.put("REPAIDWARRANTYFEE", formatToNumber(orderLog.getRepaidWarrantyFee()));
            jsonObject.put("REPAIDAMCFEE", formatToNumber(orderLog.getRepaidAmcFee()));
            jsonObject.put("REPAIDPREPAYMENTFEE", formatToNumber(orderLog.getRepaidPrepaymentFee()));
            jsonObject.put("REPAIDLATEFEE", formatToNumber(orderLog.getRepaidLateFee()));
            jsonObject.put("REPAIDINTEREST", formatToNumber(orderLog.getRepaidInterest()));
            jsonObject.put("REPAYREFUNDEDAMOUNT", formatToNumber(orderLog.getRepayRefundedAmount()));
            jsonObject.put("REBATEREFUNDEDAMOUNT", formatToNumber(orderLog.getRebateRefundedAmount()));
            jsonObject.put("REPAYREFUNDABLEAMOUNT", formatToNumber(orderLog.getRepayRefundableAmount()));
            jsonObject.put("REBATEREFUNDABLEAMOUNT", formatToNumber(orderLog.getRebateRefundableAmount()));
            jsonObject.put("DISCOUNTAMOUNT", formatToNumber(compensationBo.getCouponRefundedAmount()));// 优惠返现已退金额
            jsonObject.put("CASHBACKAMOUNT", formatToNumber(compensationBo.getCouponRefundableAmount()));// 优惠返现可退金额
            jsonObject.put("REFUNDEDTOTALAMOUNT", formatToNumber(orderLog.getRepayRefundedAmount() + orderLog.getRebateRefundedAmount() + compensationBo.getCouponRefundedAmount()));
            jsonObject.put("REFUNDABLETOTALAMOUNT", formatToNumber(orderLog.getRebateRefundableAmount() + orderLog.getRepayRefundableAmount() + compensationBo.getCouponRefundableAmount()));
            innerJsons.add(jsonObject);
        }
        for (RefundAccountReq accountReq : submitReq.getAccountReqs()) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("PAYEENAME", accountReq.getPayeeName());
            String value = new BigDecimal(accountReq.getAmount()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
            jsonObject.put("AMOUNT", value);
            jsonObject.put("BANK", accountReq.getBank());
            jsonObject.put("PAYEEACCOUNT", AoCardServiceImpl.maskCardNo(accountReq.getPayeeAccount()));
            jsonObject.put("REFUNDNO", refundNo);
            innerJsons2.add(jsonObject);
        }

        List<JSONObject> outerJsons = Lists.newArrayList();
        JSONObject outerJson = new JSONObject();
        outerJson.put("BO_EU_ORDER_REPAYMENT", innerJsons);
        outerJson.put("BO_EU_ORDER_RECEIPT", innerJsons2);
        outerJsons.add(outerJson);

//        JSONObject outerJson2 = new JSONObject();
//        outerJson2.put("BO_EU_ORDER_RECEIPT", innerJsons2);
//        outerJsons.add(outerJson2);

        variables.put("zdata", outerJsons);
    }

    private void buildZDataMap(RefundChargeUpSubmitReq submitReq, Map<String, Object> variables, String refundNo) {
        List<RefundVoucherReq> voucherReqs = submitReq.getVoucherReqs();
        if (CollectionUtils.isEmpty(voucherReqs)) {
            throw new CjjClientException(12001, "挂账信息不存在，请核对");
        }
        List<String> bankSerials = voucherReqs.stream().map(RefundVoucherReq::getBankSerial).collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentBybankSerials(bankSerials);
        List<JSONObject> innerJsons = Lists.newArrayList();
        overFlowPayments.forEach(v -> {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("REFUNDNO", refundNo);
            jsonObject.put("BANKSERIAL", v.getBankSerial());
            jsonObject.put("UID", v.getUid());
            String transDate = null;
            String chargeOffDate = null;
            String chargeUpdate = null;
            if (!Objects.isNull(v.getTransDate())) {
                transDate = DateUtil.convert2Str(v.getTransDate(), Constants.DATETIME_FORMAT_SHORT);
            }
            if (!Objects.isNull(v.getChargeOffDate())) {
                chargeOffDate = DateUtil.convert2Str(v.getChargeOffDate(), Constants.DATETIME_FORMAT_SHORT);
            }
            if (!Objects.isNull(v.getChargeUpDate())) {
                chargeUpdate = DateUtil.convert2Str(v.getChargeUpDate(), Constants.DATETIME_FORMAT_SHORT);
            }
            String channelName = channelService.getChannelName(v.getChannel());
            jsonObject.put("TRANSDATE", transDate);
            jsonObject.put("TRANSAMOUNT", formatToNumber(v.getTransAmount()));
            String abstr = v.getAbstr();
            if (v.getTransAmount().compareTo(v.getOverFlowAmount()) > 0) {
                abstr = workOrderCommonService.maskPhone(v.getAbstr());
            }
            jsonObject.put("ABSTR", abstr);
            jsonObject.put("PAYMENTNAME", v.getPaymentName());
            jsonObject.put("PAYMENTACCOUNT", AoCardServiceImpl.maskCardNo(v.getPaymentAccount()));
            jsonObject.put("CHANNEL", StringUtils.isBlank(channelName) ? v.getChannel() : channelName);
            JSONObject statusJson = channelService.getJsonObject();
            Object statusObject = statusJson.get("STATUS");
            JSONObject jsonObject1 = JSONObject.parseObject(statusObject.toString());
            String statusName = null;
            for (Map.Entry<String, Object> entry : jsonObject1.entrySet()) {
                if (v.getStatus().equals(entry.getKey())) {
                    statusName = entry.getValue().toString();
                    break;
                }
            }
            jsonObject.put("STATUS", StringUtils.isBlank(statusName) ? v.getStatus() : statusName);
            jsonObject.put("CHARGEUPDATE", chargeUpdate);
            jsonObject.put("CHARGEUPID", v.getChargeUpId());
            int enterAmount = Objects.isNull(v.getEnterAmount()) ? 0 : v.getEnterAmount();
            jsonObject.put("ENTERAMOUNT", formatToNumber(enterAmount));
            int refundAmount = Objects.isNull(v.getRefundAmount()) ? 0 : v.getRefundAmount();
            jsonObject.put("REFUNDAMOUNT", formatToNumber(refundAmount));
            jsonObject.put("WORKNO", v.getWorkNo());
            jsonObject.put("OVERFLOWAMOUNT", formatToNumber(v.getOverFlowAmount()));
            jsonObject.put("CHARGEOFFDATE", chargeOffDate);
            jsonObject.put("CHARGEOFFID", v.getChargeOffId());
            jsonObject.put("REMARK", v.getRemark());
            innerJsons.add(jsonObject);
        });

        List<JSONObject> innerJsons2 = Lists.newArrayList();
        for (RefundAccountReq accountReq : submitReq.getAccountReqs()) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("PAYEENAME", accountReq.getPayeeName());
            String value = new BigDecimal(accountReq.getAmount()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
            jsonObject.put("AMOUNT", value);
            jsonObject.put("BANK", accountReq.getBank());
            jsonObject.put("PAYEEACCOUNT", AoCardServiceImpl.maskCardNo(accountReq.getPayeeAccount()));
            jsonObject.put("REFUNDNO", refundNo);
            jsonObject.put("ACCOUNTTYPE", RefundAccountTypeEnum.valueOf(accountReq.getPayeeAccountType()).getDesc());
            innerJsons2.add(jsonObject);
        }

        List<JSONObject> outerJsons = Lists.newArrayList();
        JSONObject outerJson = new JSONObject();
        outerJson.put("BO_EU_AO_ACCOUNTS", innerJsons);
        outerJson.put("BO_EU_AO_PAYMENT", innerJsons2);
        outerJsons.add(outerJson);
        variables.put("zdata", outerJsons);
    }

    /**
     * 构建bpm提交请求
     *
     * @param submitReq         submitReq
     * @param variables         variables
     * @param noApprovalFlag    无需审批标识,bpm提交后自动审批通过,发送审批成功消息 0-需要审批,1-无需审批
     * @param userApplyInfoResp userApplyInfoResp
     * @param refund
     */
    private void buildDataMap(RefundChargeUpSubmitReq submitReq, Map<String, Object> variables, boolean noApprovalFlag, UserApplyInfoResp userApplyInfoResp, Refund refund) {
        Map<String, String> dataMap = Maps.newHashMap();
        if (RefundType.SINGLE_REFUND.equals(submitReq.getRefundType()) || RefundType.BATCH_REFUND.equals(submitReq.getRefundType())) {
            List<RefundAccountReq> accountReqs = submitReq.getAccountReqs();
            if (CollectionUtils.isEmpty(accountReqs)) {
                throw new CjjClientException(12001, "收款人信息为空，请核对");
            }
        }
        if (RefundType.COMPENSATION_REFUND.equals(submitReq.getRefundType())) {
            dataMap.put("isComplaint", submitReq.getIsComplaint());
            dataMap.put("compensationWorkOrderNo", submitReq.getCompensationWorkOrderNo());
        }
        dataMap.put("AMOUNT", getMaxAmount(submitReq.getAccountReqs()));
        dataMap.put("REFUNDFIRSTREASONNAME", submitReq.getRefundFirstReason().getDesc());
        dataMap.put("REFUNDSECONDREASONNAME", submitReq.getRefundSecondReason().getDesc());
        dataMap.put("REFUNDREASONDETAIL", submitReq.getRefundReasonDetail());
        dataMap.put("WORKORDERNO", refund.getRefundNo());
        if (noApprovalFlag) {
            dataMap.put("noapproval", BPM_NOT_APPROVAL);
        }
        if (userApplyInfoResp != null) {
            dataMap.put("uid", userApplyInfoResp.getUid());
            dataMap.put("phone", userApplyInfoResp.getMobile());
        }
        variables.put("dataMap", dataMap);
    }

    private String getMaxAmount(List<RefundAccountReq> accountReqs) {
        List<RefundAccountReq> list = accountReqs.stream().sorted(Comparator.comparing(RefundAccountReq::getAmount).reversed()).collect(Collectors.toList());
        return new BigDecimal(list.get(0).getAmount()).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
    }

    private static String formatToNumber(int sourceValue) {
        BigDecimal middleValue = new BigDecimal(sourceValue).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
        DecimalFormat df = new DecimalFormat("#,###.00");
        if (middleValue.compareTo(BigDecimal.ZERO) == 0) {
            return "0.00";
        } else if (middleValue.compareTo(BigDecimal.ZERO) > 0 && middleValue.compareTo(new BigDecimal(1)) < 0) {
            return "0" + df.format(middleValue);
        } else {
            return df.format(middleValue);
        }
    }

    public ProcessInstanceResp startTagProcess(TagWorkOrderStartReq req) {
        Map<String, Object> tagConfig = configs.getTagConfig();
        LocalDate localDate = new LocalDate();
        LocalDate localDate1 = localDate.plusDays(Integer.parseInt(tagConfig.get("dueDate").toString()));
        Date date = localDate1.toDate();
        String issue = "『" + workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()) + "』" + "发起" + "『资产标签工单』";
        String processKey = isOprSystem()
                ? tagConfig.get("processKeyNew").toString()
                : tagConfig.get("processKey").toString();

        Map<String, Object> variables = buildTagVariables(tagConfig, req);
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(issue)// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                        .variables(variables)
                        .build();

        return flowplusFeignDelegator.startProcess(processInstanceReq);

    }

    private Map<String, Object> buildTagVariables(Map<String, Object> tagConfig, TagWorkOrderStartReq req) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
//        TagDetailResp detail = tagWorkOrderProxy.queryTagBatchDetailByBatchNo(req.getBatchNo(), req.getAbsr(), TagBatchDetailStatusEnum.INIT.name());
//        TagDetailResp failDetail = tagWorkOrderProxy.queryTagBatchDetailByBatchNo(req.getBatchNo(), req.getAbsr(), TagBatchDetailStatusEnum.FAILED.name());
        if (isOprSystem()) {
            variables.put("auditorUrl", tagConfig.get("auditorUrlNew"));
            variables.put("operatorUrl", tagConfig.get("operatorUrlNew"));
            variables.put("orderType", WorkOrderTypeEnum.ORDER_TAG_NEW.name());

            Map<String, Object> oprVariables = Maps.newHashMap();
            oprVariables.put("dataMap", variables);
//            oprVariables.put("CMOKAZ", JSON.toJSONString(detail));
//            oprVariables.put("FAILDETAIL", JSON.toJSONString(failDetail));
            return oprVariables;
        } else {
            variables.put("auditorUrl", tagConfig.get("auditorUrl"));
            variables.put("operatorUrl", tagConfig.get("operatorUrl"));
            variables.put("orderType", WorkOrderTypeEnum.ORDER_TAG.name());
//            variables.put("CMOKAZ", JSON.toJSONString(detail));
            return variables;
        }
    }

    public ProcessInstanceResp startRecreateWorkOrder(RecreateSubmitReq submitReq,
                                                      RecreateTicket ticket,
                                                      List<RecreateOrderSnapshot> snapshot) {
        RecreateConfigBo recreateConfigBo = configs.getRecreateConfigBo();
        LocalDate dueDay = new LocalDate().plusDays(recreateConfigBo.getDueDays());
        Map<String, Object> variables = buildRecreateVariables(submitReq, ticket, snapshot);
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(recreateConfigBo.getBpmProcessKey())
                        // 任务摘要
                        .issue(RECREATE_TITLE + ticket.getRecreateNo())
                        // 过期时间
                        .dueDate(dueDay.toDate())
                        // 任务描述
                        .description(ticket.getSubmitComment())
                        // 任务简要说明（用于移动端显示）
                        .summary(RECREATE_TITLE + ticket.getRecreateNo())
                        .variables(variables)
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 启动修改充值单信息工单
     * @param editChargeUpRecordBo 编辑工单信息
     * @return processInstanceResp
     */
    public ProcessInstanceResp startChargeUpWorkOrderInfoUpdate(EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        // 校验是否上传附件
        Checker.checkAndThrowException(CollectionUtils.isEmpty(editChargeUpRecordBo.getAttachmentNos()), "修改备注客户姓名与付方姓名不同，请补充相关凭证附件");
        Map<String, Object> chargeUpConfig = configs.getChargeUpWorkOrderConfig();
        String processKey = chargeUpConfig.get(ChargeUpConstants.ACCOUNTINGOPERATION_CHARGE_UP_INFO_UPDATE).toString();
        LocalDate dueDay = new LocalDate().plusDays(Integer.parseInt(chargeUpConfig.get(ChargeUpConstants.UPDATE_DUE_DATE).toString()));
        Map<String, Object> variables = buildChargeUpUpdateVariables(editChargeUpRecordBo.getWorkOrderNo(), chargeUpConfig, WorkOrderTypeEnum.CHARGE_UP_INFO_UPDATE, editChargeUpRecordBo);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder().processKey(processKey)
                .issue(editChargeUpRecordBo.getWorkOrderNo())// 任务摘要
                .attachments(buildAttachmentsUpdate(editChargeUpRecordBo.getAttachmentNos()))
                .dueDate(dueDay.toDate())// 当前时间加上过期天数
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                .variables(variables)
                .build();
        // ProcessInstanceResp processInstanceResp = new ProcessInstanceResp();
        // processInstanceResp.setOrderNo(UUID.randomUUID().toString());
        // return processInstanceResp;
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    public ProcessInstanceResp startChargeUpWorkOrder(String workOrderNo, ConfirmChargeUpReq req) {
        Map<String, Object> chargeUpConfig = configs.getChargeUpWorkOrderConfig();
        String processKey = chargeUpConfig.get("processKey").toString();
        LocalDate dueDay = new LocalDate().plusDays(Integer.parseInt(chargeUpConfig.get("dueDate").toString()));
        Map<String, Object> variables = buildChargeUpVariables(workOrderNo, chargeUpConfig, WorkOrderTypeEnum.CHARGE_UP, req, null);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder().processKey(processKey)
                .issue(workOrderNo)// 任务摘要
                .attachments(buildAttachments(req.getAttachmentNos()))
                .dueDate(dueDay.toDate())// 当前时间加上过期天数
//                        .description()// 静态htmlPC
//                        .summary()// 手机端
                .variables(variables)
                .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 人工销账bpm工单
     *
     * @return
     */
    public ProcessInstanceResp startManualChargeOffProcess(String workOrderNo, ConfirmChargeOffReq req) {
        Map<String, Object> chargeOffWorkOrderConfig = configs.getChargeOffWorkOrderConfig();
        LocalDate dueDay = new LocalDate().plusDays(Integer.parseInt(chargeOffWorkOrderConfig.get("dueDate").toString()));
        String issue = "『" + workOrderCommonService.getCorrectName(ParameterThreadLocal.getName()) + "』" + "发起" + "『人工销账工单』";
        String processKey = chargeOffWorkOrderConfig.get("processKey").toString();
        Map<String, Object> variables = buildChargeUpVariables(workOrderNo, chargeOffWorkOrderConfig,
                WorkOrderTypeEnum.CHARGE_OFF, null, req);
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .attachments(buildChargeAttachments(req.getAttachmentNos()))
                        .issue(issue)// 任务摘要
                        .dueDate(dueDay.toDate())// 当前时间加上过期天数
                        .variables(variables)
                        .build();

        return flowplusFeignDelegator.startProcess(processInstanceReq);

    }

    private List<String> buildChargeAttachments(List<String> attachmentNos) {
        if (CollectionUtils.isNotEmpty(attachmentNos)) {
            List<TemplateFileBo> fileBos = workOrderService.getFileBo(attachmentNos);
            List<String> multipartFileArray = Lists.newArrayList();
            for (TemplateFileBo fileBo : fileBos) {
                Pair<String, InputStream> chargeOffFileInfo = workOrderService.getChargeFile(fileBo.getKeyName());
                MockMultipartFile file;
                try {
                    file = new MockMultipartFile(fileBo.getFileName(), chargeOffFileInfo.getRight());
                    multipartFileArray.add(fileBo.getFileName() + "," + Base64.getEncoder().encodeToString(file.getBytes()));
                } catch (Exception ex) {
                    throw new CjjClientException(12001, "文件打开失败，请核对");
                }
            }
            return multipartFileArray;
        }
        return Collections.emptyList();
    }

    private Map<String, Object> buildChargeUpVariables(String workOrderNo, Map<String, Object> chargeUpConfig,
                                                       WorkOrderTypeEnum workOrderTypeEnum, ConfirmChargeUpReq chargeUpReq, ConfirmChargeOffReq chargeOffReq) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", workOrderTypeEnum.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        Map<String, Object> dataMap = Maps.newHashMap();
        dataMap.put("AUDITORURL", chargeUpConfig.get("auditorUrl"));
        dataMap.put("OPERATORURL", chargeUpConfig.get("operatorUrl"));
        dataMap.put("WORKORDERNO", workOrderNo);
        variables.put("dataMap", dataMap);
        variables.put("CMOKAZ", buildChargeUpInfo(workOrderTypeEnum, chargeUpReq, chargeOffReq));
        return variables;
    }

    private Map<String, Object> buildChargeUpUpdateVariables(String workOrderNo, Map<String, Object> chargeUpConfig,
                                                             WorkOrderTypeEnum workOrderTypeEnum, EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", workOrderTypeEnum.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        variables.put("operatorUid", ParameterThreadLocal.getUid());
        variables.put("date", DateUtil.conver2Str(new Date()));
        variables.put("dataMap", buildChargeUpInfoUpdate(workOrderTypeEnum, editChargeUpRecordBo));
        return variables;
    }

    private String buildChargeUpInfo(WorkOrderTypeEnum workOrderTypeEnum, ConfirmChargeUpReq chargeUpReq, ConfirmChargeOffReq chargeOffReq) {
        if (WorkOrderTypeEnum.CHARGE_OFF.equals(workOrderTypeEnum)) {
            OverFlowPayment overFlowPayment = overFlowPaymentService.queryOverFlowPaymentBybankSerial(chargeOffReq.getBankSerial());
            String channel = Objects.nonNull(JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(overFlowPayment.getChannel())) ?
                    JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(overFlowPayment.getChannel()).get("NAME").toString() : overFlowPayment.getChannel();

            String status = Objects.nonNull(JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("STATUS").get(overFlowPayment.getStatus())) ?
                    JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("STATUS").get(overFlowPayment.getStatus()).toString() : overFlowPayment.getStatus();

            String chargeOffType = Objects.nonNull(JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("CHARGE_OFF_TYPE").get(chargeOffReq.getChargeOffType())) ?
                    JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("CHARGE_OFF_TYPE").get(chargeOffReq.getChargeOffType()).toString() : chargeOffReq.getChargeOffType();
            ChargeOffWorkOrderDetailResp resp = ChargeOffWorkOrderDetailResp.builder()
                    .transDate(DateUtil.conver2Str(overFlowPayment.getTransDate()))
                    .transTime(DateUtil.convert2Str(overFlowPayment.getTransDate(), HMS))
                    .transAmount(overFlowPayment.getTransAmount())
                    .summary(overFlowPayment.getAbstr())
                    .bankSerial(overFlowPayment.getBankSerial())
                    .paymentName(overFlowPayment.getPaymentName())
                    .paymentAccount(overFlowPayment.getPaymentAccount())
                    .openAccountBank(overFlowPayment.getAccountBank())
                    .repayChannel(channel)
                    .status(status)
                    .chargeUpDate(DateUtil.conver2Str(overFlowPayment.getChargeUpDate()))
                    .chargeUpId(overFlowPayment.getChargeUpId())
                    .incomeAmount(overFlowPayment.getEnterAmount())
                    .refundAmount(overFlowPayment.getRefundAmount())
                    .overflowAmount(overFlowPayment.getOverFlowAmount())
                    .chargeUpRemark(overFlowPayment.getRemark())
                    .chargeOffType(chargeOffType)
                    .chargeOffAmount(chargeOffReq.getChargeOffAmount())
                    .operateDate(DateUtil.conver2Str(new Date()))
                    .chargeOffRemark(chargeOffReq.getRemark())
                    .build();

            if (overFlowPayment.getTransAmount().compareTo(overFlowPayment.getOverFlowAmount()) > 0) {
                resp.setSummary(workOrderCommonService.maskPhone(overFlowPayment.getAbstr()));
            }
            return JSON.toJSONString(resp);
        }
        List<ChargeUpTransLog> transLogs = chargeUpTransLogService.getChargeUpTransLogByBizSerial(chargeUpReq.getBizSerial());
        if (CollectionUtils.isEmpty(transLogs)) {
            log.warn("没有找到该挂账工单的挂帐详情！{}", chargeUpReq.getBizSerial());
            Checker.throwClientException("没有找到该挂账工单的挂帐详情！" + chargeUpReq.getBizSerial());
        }
        List<ChargeUpTransLog> sortTransLogs = transLogs.stream().sorted(Comparator.comparing(ChargeUpTransLog::getTransDate)).collect(Collectors.toList());
        ChargeUpTransLog firstTransLog = sortTransLogs.get(0);
        ChargeUpTransLog lastTransLog = sortTransLogs.get(sortTransLogs.size() - 1);

        ChargeUpWorkOrderDetailResp.ChargeUpWorkOrderDetailRespBuilder builder = ChargeUpWorkOrderDetailResp.builder();
        builder.totalCount(chargeUpReq.getChargeUpCount());
        builder.totalAmount(chargeUpReq.getChargeUpTotalAmount());
        String channel = Objects.nonNull(JSON.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(chargeUpReq.getChannel())) ?
                JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(chargeUpReq.getChannel()).get("NAME").toString() : chargeUpReq.getChannel();
        builder.repayChannel(channel);
        builder.transStartDate(firstTransLog.getTransDate());
        builder.transEndDate(lastTransLog.getTransDate());
        builder.remark("最后一笔流水号:" + lastTransLog.getBankSerial());

        return JSON.toJSONString(builder.build());
    }


    private String buildChargeUpInfoUpdate(WorkOrderTypeEnum workOrderTypeEnum, EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        String matchRemarkType = Optional.ofNullable(editChargeUpRecordBo.getMatchRemarkType()).map(e -> EnumUtil.fromString(MatchRemarkTypeEnum.class, e)).map(MatchRemarkTypeEnum::getDes).orElse(null);
        String newMatchRemarkType = Optional.ofNullable(editChargeUpRecordBo.getNewMatchRemarkType()).map(e -> EnumUtil.fromString(MatchRemarkTypeEnum.class, e)).map(MatchRemarkTypeEnum::getDes).orElse(null);
        ChargeUpUpdateWorkOrderDetailResp chargeUpUpdateWorkOrderDetailResp = new ChargeUpUpdateWorkOrderDetailResp();
        chargeUpUpdateWorkOrderDetailResp.setBankSerial(editChargeUpRecordBo.getBankSerial());
        chargeUpUpdateWorkOrderDetailResp.setTransDate(editChargeUpRecordBo.getTransDate());
        chargeUpUpdateWorkOrderDetailResp.setTransTime(editChargeUpRecordBo.getTransTime());
        chargeUpUpdateWorkOrderDetailResp.setChargeUpDate(editChargeUpRecordBo.getChargeUpDate());
        chargeUpUpdateWorkOrderDetailResp.setPaymentName(editChargeUpRecordBo.getPaymentName());
        chargeUpUpdateWorkOrderDetailResp.setPaymentAccount(editChargeUpRecordBo.getPaymentAccount());
        chargeUpUpdateWorkOrderDetailResp.setTransAmount(BigDecimal.valueOf(AmountUtil.null2Zero(editChargeUpRecordBo.getTransAmount())).divide(new BigDecimal(100), 2, RoundingMode.UP));
        chargeUpUpdateWorkOrderDetailResp.setOverflowAmount(BigDecimal.valueOf(AmountUtil.null2Zero(editChargeUpRecordBo.getOverflowAmount())).divide(new BigDecimal(100), 2, RoundingMode.UP));
        chargeUpUpdateWorkOrderDetailResp.setRepayChannel(editChargeUpRecordBo.getRepayChannel());
        chargeUpUpdateWorkOrderDetailResp.setMatchRemark(editChargeUpRecordBo.getNewMatchRemark());
        chargeUpUpdateWorkOrderDetailResp.setMatchRemarkType(newMatchRemarkType);
        chargeUpUpdateWorkOrderDetailResp.setPreMatchRemark(editChargeUpRecordBo.getMatchRemark());
        chargeUpUpdateWorkOrderDetailResp.setPreMatchRemarkType(matchRemarkType);
        chargeUpUpdateWorkOrderDetailResp.setRepayUid(editChargeUpRecordBo.getNewRepayUid());
        chargeUpUpdateWorkOrderDetailResp.setPreRepayUid(editChargeUpRecordBo.getRepayUid());
        chargeUpUpdateWorkOrderDetailResp.setRepayName(editChargeUpRecordBo.getNewRepayName());
        chargeUpUpdateWorkOrderDetailResp.setPreRepayName(editChargeUpRecordBo.getRepayName());
        chargeUpUpdateWorkOrderDetailResp.setUpdateCount(editChargeUpRecordBo.getUpdateCount());
        chargeUpUpdateWorkOrderDetailResp.setEnterAmount(BigDecimal.valueOf(AmountUtil.null2Zero(editChargeUpRecordBo.getEnterAmount())).divide(new BigDecimal(100), 2, RoundingMode.UP));
        JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(chargeUpUpdateWorkOrderDetailResp));
        jsonObject.put("WORKORDERNO", editChargeUpRecordBo.getWorkOrderNo());
        return jsonObject.toJSONString();
    }

    private Map<String, Object> buildRecreateVariables(RecreateSubmitReq submitReq,
                                                       RecreateTicket ticket, List<RecreateOrderSnapshot> snapshot) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.RECREATE_ORDER.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        buildRecreateDataMap(submitReq, ticket, snapshot, variables);
        buildRecreateZDataMap(submitReq, ticket, snapshot, variables);
        return variables;
    }

    private void buildRecreateDataMap(RecreateSubmitReq submitReq,
                                      RecreateTicket ticket,
                                      List<RecreateOrderSnapshot> snapshot,
                                      Map<String, Object> variables) {
        int totalAmount = snapshot.stream().mapToInt(it -> it.getDockingTotalPrinciple()).sum();
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("TOTALCOUNT", Integer.toString(snapshot.size()));
        dataMap.put("TOTALAMOUNT", formatToNumber(totalAmount));
        dataMap.put("ASSETID", ticket.getAssetId());
        dataMap.put("COMMENT", ticket.getSubmitComment());
        variables.put("dataMap", dataMap);
    }

    private void buildRecreateZDataMap(RecreateSubmitReq submitReq,
                                       RecreateTicket ticket,
                                       List<RecreateOrderSnapshot> snapshot,
                                       Map<String, Object> variables) {

        List<JSONObject> innerJsons = Lists.newArrayList();
        int i = 1;
        for (RecreateOrderSnapshot item : snapshot) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("SEQ", i++);
            jsonObject.put("DOCKINGORDERNO", item.getDockingOrderNo());
            jsonObject.put("DOCKINGBANK", item.getDockingBank());

            jsonObject.put("DOCKINGASSETID", item.getDockingAssetId());
            jsonObject.put("NAME", item.getName());
            jsonObject.put("UID", item.getUid());
            jsonObject.put("DOCKINGTOTALPRINCIPLE", item.getDockingTotalPrinciple());
            jsonObject.put("ORDERSTATUS", item.getOrderStatus());
            jsonObject.put("DOCKINGORDERSTATUS", item.getDockingOrderStatus());
            jsonObject.put("LENDSTATUS", item.getLendStatus());
            jsonObject.put("BANK", item.getBank());
            jsonObject.put("NEWORDERNO", item.getLoanNewOrderNo());
            innerJsons.add(jsonObject);
        }

        List<JSONObject> outerJsons = Lists.newArrayList();
        JSONObject outerJson = new JSONObject();
        outerJson.put("BO_EU_AO_RECREATE_ORDER", innerJsons);
        outerJsons.add(outerJson);
        variables.put("zdata", outerJsons);
    }

    public ProcessInstanceResp startAccountAdjustRuleProcess(Object req, AdjustRuleWorkOrder workOrder, String type) {
        String json = JSON.toJSONString(req);
        List<String> attachments = new ArrayList<>();
        String remark = null;
        if (AdjustConfigOperationTypeEnum.INSERT.name().equals(type)) {
            ReserveAdjustRuleReq adjustRuleReq = JSON.parseObject(json, ReserveAdjustRuleReq.class);
            attachments = getFileBase64Encode(adjustRuleReq.getAnnexPaths());
            remark = adjustRuleReq.getRemark();
        } else if (AdjustConfigOperationTypeEnum.UPDATE.name().equals(type)) {
            ReserveAdjustRuleUpdateReq adjustRuleUpdateReq = JSON.parseObject(json, ReserveAdjustRuleUpdateReq.class);
            attachments = getFileBase64Encode(adjustRuleUpdateReq.getAnnexPaths());
            remark = adjustRuleUpdateReq.getRemark();
        } else if (AdjustConfigOperationTypeEnum.ENABLE_OR_DISABLE.name().equals(type)) {
            attachments = null;
        }
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        Map<String, Object> variables = buildAccountAdjustRuleVariables(workOrder.getWorkOrderNo(), remark);
        String processKey = accountAdjustConfig.get("processRuleKey").toString();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(workOrder.getWorkOrderNo().concat("调账规则配置"))// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
                        .variables(variables)
                        .attachments(attachments)
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    private Map<String, Object> buildAccountAdjustRuleVariables(String workOrderNo, String remark) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.ACCOUNT_ADJUST_CONFIG.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        variables.put("operatorUid", ParameterThreadLocal.getUid());
        Map<String, String> dataMap = Maps.newHashMap();
        variables.put("dataMap", dataMap);
        AdjustConfigOperationLog operationLog = adjustConfigProxy.findLogByWorkOrderNo(workOrderNo);
        dataMap.put("adjustModule", operationLog.getOperationModule());
        dataMap.put("adjustType", operationLog.getOperationType());
        dataMap.put("adjustPre", operationLog.getPreValue());
        dataMap.put("adjustPost", operationLog.getPostValue());
        dataMap.put("remarks", remark);
        dataMap.put("WORKORDERNO", workOrderNo);
        return variables;
    }

    public ProcessInstanceResp startAccountAdjustGroupOrReasonProcess(String workOrderNo) {
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        Map<String, Object> variables = buildAccountAdjustRuleVariables(workOrderNo, null);
        String processKey = accountAdjustConfig.get("processRuleKey").toString();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        .processKey(processKey)
                        .issue(workOrderNo.concat("调账规则配置"))// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
                        .variables(variables)
                        .attachments(null)
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 发起积分工单
     *
     * @return
     */
    public ProcessInstanceResp startPointAdjustProcess(StartWorkOrderBo startWorkOrderBo,
                                                       List<PointAdjustWorkDetail> pointAdjustWorkDetails,
                                                       AccountAdjustTypeEnum accountAdjustTypeEnum) {
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        LocalDate localDate = new LocalDate();
        Date date = localDate.plusDays(Integer.parseInt(accountAdjustConfig.get("dueDate").toString())).toDate();
        Map<String, Object> variables = buildPointVariables(startWorkOrderBo, pointAdjustWorkDetails, accountAdjustTypeEnum);
        ProcessInstanceReq processInstanceReq =
                ProcessInstanceReq
                        .builder()
                        // processPointKey的值一定要在配置rabbit:binding的pattern要一直如：ao_point_adjust.#
                        .processKey(accountAdjustConfig.get("processPointKey").toString())
                        // 文件
                        .attachments(getFileBase64Encode(startWorkOrderBo.getAnnexPaths()))
                        .issue(startWorkOrderBo.getWorkOrderNo().concat("积分调整工单"))// 任务摘要
                        .dueDate(date)// 当前时间加上过期天数
                        // 任务描述
//                        .description(refund.getRefundReasonDetail())
                        // 任务简要说明（用于移动端显示）
//                        .summary(refund.getRefundSecondReasonName() + "-" + refund.getRefundNo())
                        .variables(variables)
                        .build();
        return flowplusFeignDelegator.startProcess(processInstanceReq);
    }

    /**
     * 积分工单数据组装
     *
     * @param startWorkOrderBo
     * @param pointAdjustWorkDetails
     * @return
     */
    private Map<String, Object> buildPointVariables(StartWorkOrderBo startWorkOrderBo,
                                                    List<PointAdjustWorkDetail> pointAdjustWorkDetails,
                                                    AccountAdjustTypeEnum accountAdjustTypeEnum) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("orderType", WorkOrderTypeEnum.POINT_ADJUST.name());
        variables.put("enterprise", ParameterThreadLocal.getEnterprise());
        // 调整原因放在dataMap里面，姓名到积分余额放在zdata里面
        buildPointDataMap(startWorkOrderBo, variables);
        buildPointZDataMap(startWorkOrderBo, pointAdjustWorkDetails, accountAdjustTypeEnum, variables);
        return variables;
    }


    private void buildPointDataMap(StartWorkOrderBo startWorkOrderBo,
                                   Map<String, Object> variables) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put("adjustReason", startWorkOrderBo.getAdjustReason());
        dataMap.put("WORKORDERNO", startWorkOrderBo.getWorkOrderNo());
        variables.put("dataMap", dataMap);
    }

    private void buildPointZDataMap(StartWorkOrderBo startWorkOrderBo,
                                    List<PointAdjustWorkDetail> pointAdjustWorkDetails,
                                    AccountAdjustTypeEnum accountAdjustTypeEnum,
                                    Map<String, Object> variables) {
        List<JSONObject> innerJsons = Lists.newArrayList();
        int i = 1;
        for (PointAdjustWorkDetail item : pointAdjustWorkDetails) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("SEQ", i++);
            jsonObject.put("NAME", item.getName());
            jsonObject.put("CUSTOMERNO", item.getCustomerNo());

            jsonObject.put("UID", item.getUid());
            jsonObject.put("ACTIVITYNAME", startWorkOrderBo.getActivityCode());
            jsonObject.put("POINT", item.getPoint());
            jsonObject.put("ADJUSTDIRECTION", accountAdjustTypeEnum.getName());
            jsonObject.put("ACCOUNTPOINT", item.getAccountPoint());
            innerJsons.add(jsonObject);
        }

        List<JSONObject> outerJsons = Lists.newArrayList();
        JSONObject outerJson = new JSONObject();
        outerJson.put("BO_EU_OS_JFTZMXB", innerJsons);
        outerJsons.add(outerJson);
        variables.put("zdata", outerJsons);
    }

}
