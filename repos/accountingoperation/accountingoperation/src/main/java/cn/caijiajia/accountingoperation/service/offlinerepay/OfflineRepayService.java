package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OfflineRepayGrayConfigBo;
import cn.caijiajia.accountingoperation.bo.OfflineRepayOrderConfigBo;
import cn.caijiajia.accountingoperation.bo.OfflineRepayWorkOrderExtendBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.*;
import cn.caijiajia.accountingoperation.common.bo.*;
import cn.caijiajia.accountingoperation.common.bo.kuaiyu.KuaiyuFeeRepayBo;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.*;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.*;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.log.AoLogMonitorEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.suning.RepayResultEnum;
import cn.caijiajia.accountingoperation.constant.offlinerepay.ReQueryEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.delegator.OaPlusFeignDelegator;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.log.LogMonitorUtils;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayWorkOrderMapper;
import cn.caijiajia.accountingoperation.proxy.OfflineRepayProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.*;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffDetailService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.pipeline.offlinerepay.OfflineRepayWorkOrderProcess;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.accountsettlement.common.util.JsonUtil;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.*;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.QueryDeductBillReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.req.assetlabel.LabelInfoCondition;
import cn.caijiajia.standingbook.common.req.assetlabel.QueryAssetLabelListReq;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.caijiajia.standingbook.feignclient.AssetLabelFeignClient;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizCode;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.req.trade.TradeSubmitReq;
import cn.caijiajia.tradeorder.common.resp.trade.ExecutableTradeDom;
import cn.caijiajia.tradeorder.common.resp.trade.TradeSubmitResp;
import cn.caijiajia.tradeorder.feignclient.TradeorderFeignClient;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

/**
 * Date:2019/1/8
 * Time:下午6:06
 *
 * @author:lilongsheng
 */
@Slf4j
@Service
public class OfflineRepayService {
    private static final Set<TradeStatus> NORMAL_STATUS = Sets.newHashSet(TradeStatus.SUCCESS, TradeStatus.PART_SUCCESS, TradeStatus.PROCESSING, TradeStatus.INIT);

    @Autowired
    private Configs configs;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private StageService stageService;

    @Autowired
    private RepaymentService repaymentService;

    @Autowired
    private TransferService transferService;

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;

    @Autowired
    private OfflineRepayWorkOrderProcess offlineRepayWorkOrderProcess;

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private PipelineInfoService pipelineInfoService;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Value("${aws.s3.bucketName.loan}")
    private String bucketName;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private OfflineRepayProxy offlineRepayProxy;

    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;

    @Autowired
    private TradeorderFeignClient tradeorderFeignClient;

    @Autowired
    private RepayFeignClient repayFeignClient;

    @Autowired
    private NewTrialService newTrialService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private OfflineRepayWorkOrderMapper offlineRepayWorkOrderMapper;

    @Autowired
    private ChargeOffDetailService chargeOffDetailService;

    @Autowired
    private OaPlusFeignDelegator oaPlusFeignDelegator;

    @Autowired
    private AssetLabelFeignClient assetLabelFeignClient;

    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClientProxy;

    @Autowired
    private CheckCommonService checkCommonService;

    @Autowired
    private PostLoanService postLoanService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;

    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;

    @Autowired
    private OfflineRepayReserveService reserveService;

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;


    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    private static final List<String> WORK_ORDER_STATUS = Lists.newArrayList(WorkOrderStatusEnum.EXCEPTION.toString(), WorkOrderStatusEnum.FINISHED.toString());

    private static final List<String> FINISHED = Lists.newArrayList(WorkOrderStatusEnum.FINISHED.toString());

    private static final ArrayList<TradeTypeEnum> REPAY_TYPES = Lists.newArrayList(TradeTypeEnum.REPAYMENT, TradeTypeEnum.REPAYMENT_PRINCIPAL,
            TradeTypeEnum.REPAYMENT_FEE, TradeTypeEnum.REPAYMENT_LATE_FEE, TradeTypeEnum.REPAYMENT_INTEREST);

    private static final Set<String> STATUS_LENDING_EXCEED = Sets.newHashSet(StageOrderStatusEnum.LENDING.name(), StageOrderStatusEnum.EXCEED.name());

    private static final ArrayList<WorkOrderStatusEnum> ENDING_STATUSES = Lists.newArrayList(WorkOrderStatusEnum.EXCEPTION, WorkOrderStatusEnum.FINISHED);

    private static final Set<String> ALLOW_APPROVE_STATUSES =
            Sets.newHashSet(WorkOrderStatusEnum.PENDING.toString(), WorkOrderStatusEnum.APPROVING.toString());

    private static final List<String> STATUS_LENDING = Lists.newArrayList(StagePlanStatusEnum.LENDING.name());

    private static final List<String> STATUS_LENDING_THIRD_PAYING = Lists.newArrayList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.THIRD_PAYING.name());

    private static final String NO_ACCOUNT = "NO_ACCOUNT";

    private static final String FOCUS_LOAN_CORE = "FOCUS_LOAN_CORE";

    private static final String FOLDER_NAME = "repayOfflineCertificate";

    private static final String RECEIPT_HANDLE = "ReceiptHandle";

    private static final String FORMAT_TIME_STR = "yyyyMMddhhmmssSSS";

    private static final String FORMAT_TIME_STR2 = "yyyyMMdd";

    private static final String FORMAT_TIME_STR3 = "yyyyMMdd HHmmss";

    private static final Set<String> SOURCE_STATUS1 = Sets.newHashSet(WorkOrderStatusEnum.APPROVING.name(), WorkOrderStatusEnum.PENDING.name(), WorkOrderStatusEnum.REJECTED.name());

    private static final Set<String> SOURCE_STATUS2 = Sets.newHashSet(WorkOrderStatusEnum.PENDING.name());

    private static final Set<String> SOURCE_STATUS3 = Sets.newHashSet(WorkOrderStatusEnum.APPROVING.name(), WorkOrderStatusEnum.PENDING.name());

    private static final String TARGET_STATUS = WorkOrderStatusEnum.CLOSED.name();

    private static final Set<String> CHANGE_GRAY_CHARGE_UP_STATUS = Sets.newHashSet(ChargeUpStatusEnum.CHARGE_UP_EDITING.name(),
            ChargeUpStatusEnum.CHARGE_UP_DOING.name(),
            ChargeUpStatusEnum.CHARGE_OFF_DOING.name());

    /**
     * 历史查询工单
     */
    public OfflineRepayWorkOrderResp getWorkOrder(OfflineRepayWorkOrderReq req) {

        if (req.getOperateDateStart() != null) {
            req.setOperateDateStart(DateUtil.getStartDateTimeOfDay(req.getOperateDateStart()).toDate());
        }
        if (req.getOperateDateEnd() != null) {
            req.setOperateDateEnd(DateUtil.getStartDateTimeOfDay(DateUtils.addDays(req.getOperateDateEnd(), 1)).minusSeconds(1).toDate());
        }
        if (req.getAuditDateStart() != null) {
            req.setAuditDateStart(DateUtil.getStartDateTimeOfDay(req.getAuditDateStart()).toDate());
        }
        if (req.getAuditDateEnd() != null) {
            req.setAuditDateEnd(DateUtil.getStartDateTimeOfDay(DateUtils.addDays(req.getAuditDateEnd(), 1)).minusSeconds(1).toDate());
        }
        if (StringUtils.isNotEmpty(req.getMobile())) {
            String uid = loanRpcService.getCustomerByMobile(req.getMobile());
            CustomerResp customerResp = loanRpcService.getCustomerByUid(uid);
            req.setCustomerNo(customerResp.getCustomerNo());
        }

        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrderWithBLOBsList = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsList(req);
        List<OfflineRepayWorkOrderWithBLOBsDto> repayWorkOrderWithBLOBsDtos = Lists.newArrayList();
        OfflineRepayWorkOrderResp offlineRepayWorkOrderResp = new OfflineRepayWorkOrderResp();
        for (OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs : offlineRepayWorkOrderWithBLOBsList) {
            // 对公账户后续获取途径改变
            offlineRepayWorkOrderWithBLOBs.setCollectionAccount(channelService.getChannelName(offlineRepayWorkOrderWithBLOBs.getCollectionAccount()));

            Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(offlineRepayWorkOrderWithBLOBs.getWorkOrderNo(), (ArrayList<String>) WORK_ORDER_STATUS);

            if (repaymentTotal != null) {
                offlineRepayWorkOrderWithBLOBs.setRepayAmount(repaymentTotal);
            }

            repayWorkOrderWithBLOBsDtos.add(toOfflineRepayWorkOrderWithBLOBsDto(offlineRepayWorkOrderWithBLOBs));
        }
        offlineRepayWorkOrderResp.setRepayWorkOrderWithBLOBsDtos(repayWorkOrderWithBLOBsDtos);
        return offlineRepayWorkOrderResp;
    }

    private static OfflineRepayWorkOrderWithBLOBsDto toOfflineRepayWorkOrderWithBLOBsDto(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        OfflineRepayWorkOrderWithBLOBsDto offlineRepayWorkOrderWithBLOBsDto = new OfflineRepayWorkOrderWithBLOBsDto();
        BeanUtils.copyProperties(offlineRepayWorkOrderWithBLOBs, offlineRepayWorkOrderWithBLOBsDto);
        return offlineRepayWorkOrderWithBLOBsDto;
    }

    /**
     * 挂销账:获取工单金额
     */
    public WorkOrderResp getWorkOrderByWorkOrderNo(String workOrderNo) {
        Integer repaymentTotal = offlineRepayPlanDeductStatusService.getRepaymentTotal(workOrderNo, (ArrayList<String>) FINISHED);
        WorkOrderResp workOrderResp = new WorkOrderResp();
        workOrderResp.setRepayAmount(repaymentTotal);
        return workOrderResp;
    }

    /**
     * 查询工单详情
     */
    public WorkOrderDetailResp getWorkOrderDetail(String workOrderNo) {

        List<OfflineRepayWorkOrderWithBLOBs> workOrderList = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);

        if (CollectionUtils.isEmpty(workOrderList)) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_NOT_EXIST_CODE, ErrorResponseConstants.STAGE_ORDER_NOT_EXIST_MSG);
        }

        String[] stagePlanArrays = getStagePlanArray(workOrderNo, workOrderList.get(0).getStagePlanNos());
        Map<String, List<String>> orderToPlanMap = buildPlanOrderMap(stagePlanArrays);
        List<Map<String, String>> amountList = calOrderBalanceAmount(orderToPlanMap, workOrderNo);
        List<Map<String, String>> workOrderInfo = Lists.newArrayList();

        for (Map<String, String> map : amountList) {
            Map<String, String> resultMap = Maps.newHashMap();
            Map<String, String> orderMap = buildOrderMap(map.get("stageOrderNo"), workOrderList.get(0));
            resultMap.putAll(orderMap);
            resultMap.putAll(map);
            workOrderInfo.add(resultMap);
        }
        WorkOrderDetailResp workOrderDetailResp = new WorkOrderDetailResp();
        workOrderDetailResp.setWorkOrderInfo(workOrderInfo);
        return workOrderDetailResp;
    }

    private String[] getStagePlanArray(String workOrderNo, String stagePlanNos) {
        String[] stagePlanNoArrays;
        if (StringUtils.isNotBlank(stagePlanNos)) {
            stagePlanNoArrays = stagePlanNos.split(",");
        } else {
            List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(offlineRepayOrderInfoBos)) {
                throw new CjjClientException(12001, "根据工单号找不到对应的分期信息");
            }
            stagePlanNoArrays = offlineRepayOrderInfoBos.stream().map(OfflineRepayOrderInfoBo::getStagePlanNo).toArray(String[]::new);
        }

        return stagePlanNoArrays;
    }

    private Map<String, String> buildOrderMap(String stageOrderNo, OfflineRepayWorkOrder workOrder) {
        StageOrderResp stageOrderResp = loanRpcService.getStageOrder(stageOrderNo);

        Map<String, String> orderMap = Maps.newHashMap();
        orderMap.put("stageOrderNo", stageOrderNo);
        orderMap.put("businessType", convertBusinessType(stageOrderResp.getBusinessType()));
        orderMap.put("bank", configs.getBankConfig().valueOf(stageOrderResp.getBank()).getBankName());
        orderMap.put("collectionAccount", channelService.getChannelName(workOrder.getCollectionAccount()));
        orderMap.put("name", workOrder.getName());
        orderMap.put("customerNo", workOrder.getCustomerNo());
        for (TradeTypeEnum typeEnum : REPAY_TYPES) {
            orderMap.put(typeEnum.toString(), "0");
        }
        orderMap.put("balanceFee2", "0");
        return orderMap;
    }

    private static String convertBusinessType(String businessType) {
        if (BusinessTypeEnum.BALANCE_TRANSFER.toString().equals(businessType)) {
            return "余额代偿";
        } else if (BusinessTypeEnum.CREDIT_TRANSACTION.toString().equals(businessType)) {
            return "白条";
        } else {
            return businessType;
        }
    }

    private List<Map<String, String>> calOrderBalanceAmount(Map<String, List<String>> map, String workOrderNo) {
        List<Map<String, String>> list = Lists.newArrayList();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            List<String> planNos = entry.getValue();
            Map<String, String> balanceTotal = offlineRepayPlanDeductStatusService.getBalanceTotal(workOrderNo, planNos, WORK_ORDER_STATUS);
            if (balanceTotal != null) {
                balanceTotal.put("stageOrderNo", entry.getKey());
                list.add(balanceTotal);
            }
        }
        return list;
    }

    private Map<String, List<String>> buildPlanOrderMap(String[] stagePlanNos) {
        HashMap<String, List<String>> map = Maps.newHashMap();

        List<OfflineStagePlanResp> offlineStagePlanResps = loanRpcService.getStagePlan(stagePlanNos, false);

        Set<String> orderNos = offlineStagePlanResps.stream().map(OfflineStagePlanResp::getOrderNo).collect(Collectors.toSet());

        for (final String orderNo : orderNos) {
            List<String> planNos = offlineStagePlanResps.stream().filter(input -> orderNo.equals(input.getOrderNo())).map(OfflineStagePlanResp::getStagePlanNo).collect(Collectors.toList());
            map.put(orderNo, planNos);
        }
        return map;
    }

    public AuditWorkOrderResp getAuditWorkOrder(String workOrderNo) {
        AuditWorkOrderResp auditWorkOrderResp = new AuditWorkOrderResp();
        return auditWorkOrderResp;
    }

    private void resetOverFlowPaymentStatus(List<ChargeUpInfoBo> transferList, String workOrderNo) {
        if (CollectionUtils.isNotEmpty(transferList)) {
            transferList.forEach(chargeUpInfoBo -> overFlowPaymentService.updateStatus(chargeUpInfoBo.getBankSerial(), ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name()));
        } else if (StringUtils.isNotBlank(workOrderNo)) {
            List<OfflineRepayWorkOrderWithBLOBs> workOrderWithBLOBsByWorkOrderNo = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(workOrderWithBLOBsByWorkOrderNo)) {
                log.warn("根据工单号找不到对应工单信息：workorderNo:{}", workOrderNo);
//                throw new CjjClientException(12210, "根据工单号找不到对应工单信息");
                return;
            }
            JSONArray jsonArray = JSONObject.parseArray(workOrderWithBLOBsByWorkOrderNo.get(0).getTransferInformation());
            for (Object aJsonObject : jsonArray) {
                JSONObject jsonObject = (JSONObject) aJsonObject;
                overFlowPaymentService.updateStatus(jsonObject.getString("bankSerial"), ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name());
            }
        }
    }

    private TryRepayPlansBo setTryRepayPlansBo(String workOrderNo, List<StagePlanDto> targetPlanBo) {
        TryRepayPlansBo tryRepayPlansBo = new TryRepayPlansBo();
        // 工单号为lockSerial
        tryRepayPlansBo.setLockSerial(workOrderNo);
        tryRepayPlansBo.setStagePlanNoList(transferService.toStagePlanNos(targetPlanBo));
        tryRepayPlansBo.setDeductType(DeductTypeEnum.OFFLINE_REPAY.name());
        tryRepayPlansBo.setKuaiyuFeeRepayBo(transToKuaiyuFeeRepayBo(targetPlanBo));
        return tryRepayPlansBo;
    }

    //
    private static String returnCertificateString(List<String> list) {
        StringBuilder fileUrl = new StringBuilder();
        if (CollectionUtils.isNotEmpty(list)) {
            for (int i = 0; i < list.size(); i++) {
                fileUrl.append(i == 0 ? "" : ",").append(list.get(i));
            }
        }
        return fileUrl.toString();
    }

    public void newSaveWorkOrder(String workOrderNo, CustomerDto customerDto, ReceiptHandleReq receiptHandleReq) throws Exception {
        // 对公账户在此设置
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = buildTransferInfo(receiptHandleReq);
        offlineRepayWorkOrderWithBLOBs.setWorkOrderNo(workOrderNo);
        // 对公账户在此取消
        offlineRepayWorkOrderWithBLOBs.setCollectionAccount(channelService.getCodeByBizName(receiptHandleReq.getCollectionAccount()));
        offlineRepayWorkOrderWithBLOBs.setCustomerNo(customerDto.getCustomerNo());
        offlineRepayWorkOrderWithBLOBs.setName(customerDto.getName());
        offlineRepayWorkOrderWithBLOBs.setRepayAmount(receiptHandleReq.getRepayPlanAmount());
        offlineRepayWorkOrderWithBLOBs.setBalanceAmount(receiptHandleReq.getSumTransAmount());
        offlineRepayWorkOrderWithBLOBs.setOperator(receiptHandleReq.getOperator());
        offlineRepayWorkOrderWithBLOBs.setOperateDate(new Date());
        offlineRepayWorkOrderWithBLOBs.setStatus(WorkOrderStatusEnum.PENDING.toString());
        offlineRepayWorkOrderWithBLOBs.setAdjust(receiptHandleReq.getAccountAdjust().toString());
        offlineRepayWorkOrderWithBLOBs.setRepayExplain(receiptHandleReq.getRepayExplain());

        searchSkipPlanError(receiptHandleReq.getTargetPlanBo());
        List<String> stagePlanNos = transferService.toStagePlanNos(receiptHandleReq.getTargetPlanBo());
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = transferService.toOfflineRepayOrderInfoBo(stagePlanNos, workOrderNo, receiptHandleReq.getOfflineRepayOrderInfoTotalBos());
        // 分表存放分期
//        offlineRepayWorkOrderWithBLOBs.setStagePlanNos(stagePlanNosStr);
        offlineRepayWorkOrderWithBLOBs.setCertificate(returnCertificateString(receiptHandleReq.getCertificateList()));

        if (determineWorkOrderExisted(workOrderNo)) {
            throw new CjjClientException(12001, "相同工单号已存在请核实");
        }
        String needSupervisorApprove = "no";
        if (receiptHandleReq.getPartialRepay()) {
            needSupervisorApprove = "yes";
        }

        offlineRepayProxy.initOfflineRepay(workOrderNo, stagePlanNos, offlineRepayWorkOrderWithBLOBs, offlineRepayOrderInfoBos);

        ProcessInstanceResp processInstanceResp;

        try {
            UserApplyInfoResp personasInfo = personasFeignClientProxy.findPersonasInfo(customerDto.getUid());

            processInstanceResp = flowplusRpcService.startProcess(workOrderNo, needSupervisorApprove, receiptHandleReq.getCertificateList(), personasInfo);
        } catch (Exception e) {
            log.warn(JSON.toJSONString(e));
            throw new CjjClientException(12001, String.format("调用线下还款工单系统出现异常，工单号%s", workOrderNo));
        }
        String taskNo;
        if (Objects.isNull(processInstanceResp)) {
            throw new CjjClientException(12001, "工单系统没有返回值，请重新发单");
        } else {
            taskNo = processInstanceResp.getOrderNo();
            offlineRepayProxy.updateWorkOrderNo(taskNo, workOrderNo);

        }
        log.info("线下还款工单发单成功，工单号:{},任务号:{}", workOrderNo, taskNo);
    }

    private static void throwFlowEngineError(String message) {
        throw new CjjClientException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE,
                "工单系统返回失败，请联系相应人员查看:" + message);
    }

    public Boolean determineWorkOrderExisted(String workOrderNo) {
        OfflineRepayWorkOrder offlineRepayWorkOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
        return !Objects.isNull(offlineRepayWorkOrder);
    }

    private void searchSkipPlanError(List<StagePlanDto> stagePlanDtos) {
        List<String> planNos = stagePlanDtos.stream().map(StagePlanDto::getStagePlanNo).collect(Collectors.toList());
        Map<String, List<StagePlanDto>> orderMap = stagePlanDtos.stream().collect(Collectors.groupingBy(StagePlanDto::getOrderNo));
        StageOrdersResp orderList = getOrdersInfoResps(new ArrayList<>(orderMap.keySet()));
        Map<String, OrdersInfo> infoMap = orderList.getOrdersInfoList().stream().collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
        orderMap.forEach((k, v) -> {
            StagePlanDto max = v.stream().max(comparing(StagePlanDto::getRepaymentDate)).get();
            infoMap.get(k).getPlanInfoList().stream().filter(s -> (StagePlanStatusEnum.LENDING.name().equals(s.getLendStatus())
                    && !planNos.contains(s.getStagePlanNo()))).forEach(p -> {
                if (p.getRepaymentDate().before(max.getRepaymentDate())) {
                    throw new CjjServerException(12001, "不允许跳单提交");
                } else if (p.getRepaymentDate().equals(max.getRepaymentDate())) {
                    if (max.getStageNo() > p.getStageNo()) {
                        throw new CjjServerException(12001, "不允许跳单提交");
                    }
                }
            });
        });
    }

    /**
     * 构建挂账信息
     */
    private OfflineRepayWorkOrderWithBLOBs buildTransferInfo(ReceiptHandleReq receiptHandleReq) {
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = new OfflineRepayWorkOrderWithBLOBs();
        List<ChargeUpInfoBo> transferList = receiptHandleReq.getTransferList();
        List<JSONObject> jsonObjects = Lists.newArrayList();
        for (ChargeUpInfoBo chargeUpInfoBo : transferList) {
            JSONObject jsonObject = new JSONObject();
            // 与原来线下还款命名不一致
            jsonObject.put("changeGrayFlag", chargeUpInfoBo.getChangeGrayFlag());
            jsonObject.put("paymentName", chargeUpInfoBo.getPaymentName());
            jsonObject.put("paymentAccount", chargeUpInfoBo.getPaymentAccount());
            jsonObject.put("transAmount", chargeUpInfoBo.getTransAmount());
            jsonObject.put("channel", chargeUpInfoBo.getChannel());
            // channel转对公账户
            jsonObject.put("collectionAmount", channelService.getChannelCode(chargeUpInfoBo.getChannel()));
            jsonObject.put("abstr", chargeUpInfoBo.getAbstr());
            jsonObject.put("overFlowAmount", chargeUpInfoBo.getOverFlowAmount());
            jsonObject.put("bankSerial", chargeUpInfoBo.getBankSerial());
            jsonObject.put("transDate", chargeUpInfoBo.getTransDate());
            jsonObject.put("transTime", chargeUpInfoBo.getTransTime());
            jsonObject.put("remark", chargeUpInfoBo.getRemark());
            // 是否部分还款
            jsonObject.put("repaymentStyle", receiptHandleReq.getRepaymentStyle());
            // 缴款类型
            jsonObject.put("paymentType", receiptHandleReq.getPaymentType());
            jsonObjects.add(jsonObject);

            // 更新溢缴款状态（置灰）
            int i = overFlowPaymentService.updateStatus(chargeUpInfoBo.getBankSerial(), ChargeUpStatusEnum.CHARGING_UP.name(), ChargeUpStatusEnum.CHARGE_UP_DOING.name());
            if (i == 0) {
                log.warn("溢缴款锁失败，流水号：{}", chargeUpInfoBo.getBankSerial());
                throw new CjjClientException(12001, "溢缴款锁失败，请核对");
            }

        }
        offlineRepayWorkOrderWithBLOBs.setTransferInformation(JSONObject.toJSONString(jsonObjects));
        return offlineRepayWorkOrderWithBLOBs;
    }

    /**
     * 校验还款金额是否正确
     */
    private void validateDataTruth(ReceiptHandleReq receiptHandleReq, Map<String, OrdersInfo> ordersInfos) {
        List<StagePlanDto> stagePlanDtos = receiptHandleReq.getTargetPlanBo();
        List<OrdersInfo> infoList = ordersInfos.values().stream().collect(Collectors.toList());
        Map<String, OrdersInfo.PlanInfo> planInfoMap = new HashMap<>();
        for (OrdersInfo info : infoList) {
            for (OrdersInfo.PlanInfo planInfo : info.getPlanInfoList()) {
                planInfoMap.put(planInfo.getStagePlanNo(), planInfo);
            }
        }
        for (StagePlanDto stagePlanDto : stagePlanDtos) {
            OrdersInfo.PlanInfo planInfo = planInfoMap.get(stagePlanDto.getStagePlanNo());
            if (!planInfo.getLeftAmount().equals(stagePlanDto.getLeftAmount())) {
                throw new CjjClientException(ErrorResponseConstants.PLAN_LEFT_AMOUNT_ERROR_CODE, ErrorResponseConstants.PLAN_LEFT_AMOUNT_ERROR_MSG);
            }
        }
    }

    private void buildOfflineTrialAmount(String workOrderNo, Map<String, OrdersInfo> ordersInfos, ReceiptHandleReq receiptHandleReq) {
        OfflineRepayTrialReq offlineRepayTrialReq = new OfflineRepayTrialReq();
        List<OfflineRepayTrialBo> offlineRepayTrialBos = Lists.newArrayList();
        receiptHandleReq.getTargetPlanBo().forEach(v -> {
            OfflineRepayTrialBo offlineRepayTrialBo = new OfflineRepayTrialBo();
            BeanUtils.copyProperties(v, offlineRepayTrialBo);
            offlineRepayTrialBos.add(offlineRepayTrialBo);
        });
        offlineRepayTrialReq.setOfflineRepayTrialBos(offlineRepayTrialBos);
        OfflineRepayTrialResp offlineRepayTrialResp = getOfflineRepayTrial(offlineRepayTrialReq);
        checkOfflineRepayTrialAmount(offlineRepayTrialBos, offlineRepayTrialResp);
        List<OfflineRepayOrderInfoTotalBo> offlineRepayOrderInfoTotalBos = Lists.newArrayList();
        offlineRepayTrialResp.getOfflineRepayTrialBos().forEach(v -> {
            OfflineRepayOrderInfoTotalBo offlineRepayOrderInfoTotalBo = new OfflineRepayOrderInfoTotalBo();
            BeanUtils.copyProperties(v, offlineRepayOrderInfoTotalBo);
            offlineRepayOrderInfoTotalBo.setAmount(v.getPlanRepayAmount());
            offlineRepayOrderInfoTotalBo.setWorkOrderNo(workOrderNo);
            offlineRepayOrderInfoTotalBo.setAssetId(ordersInfos.get(v.getOrderNo()).getAssetId());
            OrdersInfo ordersInfo = ordersInfos.get(v.getOrderNo());
            ordersInfo.getPlanInfoList().forEach(p -> {
                if (v.getStagePlanNo().equals(p.getStagePlanNo())) {
                    offlineRepayOrderInfoTotalBo.setExceedStatus(p.getExceedStatus());
                    v.setStageNo(p.getStageNo());
                    return;
                }
            });
            List<AssetLabelDTO> assetLabel = getAssetLabel(ordersInfo.getOrderNo(), ordersInfo.getAssetId(),
                    v.getStageNo(), LabelTypeEnum.OBTAINED);
            if (CollectionUtils.isNotEmpty(assetLabel)) {
                offlineRepayOrderInfoTotalBo.setObtainedLabel(assetLabel.get(0).getObtainedLabel());
            }
            offlineRepayOrderInfoTotalBos.add(offlineRepayOrderInfoTotalBo);
        });
        receiptHandleReq.setOfflineRepayOrderInfoTotalBos(offlineRepayOrderInfoTotalBos);
    }

    private void checkOfflineRepayTrialAmount(List<OfflineRepayTrialBo> offlineRepayTrialBos, OfflineRepayTrialResp offlineRepayTrialResp) {
        offlineRepayTrialResp.getOfflineRepayTrialBos().forEach(v -> {
            offlineRepayTrialBos.forEach(k -> {
                if (v.getStagePlanNo().equals(k.getStagePlanNo())) {
                    if (v.getLeftAmount().intValue() != k.getLeftAmount()) {
                        throw new CjjClientException(ErrorResponseConstants.PLAN_LEFT_AMOUNT_ERROR_CODE, ErrorResponseConstants.PLAN_LEFT_AMOUNT_ERROR_MSG);
                    }
                }
            });
        });
    }

    /**
     * 信托不支持部分还款
     */
    private void partialRepayValidate(ReceiptHandleReq receiptHandleReq, List<OrdersInfo> orderList) {
        if (receiptHandleReq.getPartialRepay()) {
            for (OrdersInfo orderInfo : orderList) {
                if (configs.getAccountingoperationNeedRepayAllBanks().contains(orderInfo.getBank())) {
                    throw new CjjClientException(ErrorResponseConstants.FOTIC_ORDER_PARTIAL_REPAY_REJECT_CODE, ErrorResponseConstants.FOTIC_ORDER_PARTIAL_REPAY_REJECT_MESSAGE);
                }
                if (BankEnum.FENGJR_HEAVY.toString().equals(orderInfo.getBank())) {
                    for (OrdersInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
                        checkCompensated(planInfo.getCompensateStatus());
                    }
                }
            }
        }
    }

    private static void checkCompensated(String compensateStatus) {
        if (isNotCompensated(compensateStatus)) {
            throw new CjjClientException(ErrorResponseConstants.NEED_ALL_REPAY_BEFORE_COMPENSATE_CODE,
                    ErrorResponseConstants.NEED_ALL_REPAY_BEFORE_COMPENSATE_MSG);
        }
    }

    private static boolean isNotCompensated(String compensateStatus) {
        return !(compensateStatus != null
                && CompensatoryStateEnum.COMPENSATED.toString().equals(compensateStatus));
    }

    public void orderInfoValidate(List<OrdersInfo> orderList, ReceiptHandleReq receiptHandleReq) {
        Date date = DateUtil.convert2Date(configs.getNewHfStageOrderTimeLimit(), "yyyy-MM-dd");
        for (OrdersInfo orderInfo : orderList) {
            String bank = orderInfo.getBank();
            if (configs.getCannotOfflineRepayBanks().contains(bank)) {
                throw new CjjClientException(ErrorResponseConstants.INPUT_INFO_ERROR_CODE,
                        String.format("%s的订单%s不允许线下还款", bank, orderInfo.getOrderNo()));
            }
            if (AccountingoperationConstants.HFB.equals(bank) && date.compareTo(orderInfo.getCreatedAt()) < 0) {
                throw new CjjClientException(ErrorResponseConstants.NEW_HF_ORDER_REJECT_CODE, ErrorResponseConstants.NEW_HF_ORDER_REJECT_MESSAGE);
            }
            // 备注：orderInfo中的状态字段是lendStatus,stageOrder状态字段是status
            // 校验核销订单
            stageService.checkDeductOrderStatus(orderInfo.getLendStatus());
            // 校验分期
            for (OrdersInfo.PlanInfo planInfo : orderInfo.getPlanInfoList()) {
                // 提交线下还款的时候只能提交 LENDING 状态的订单
                if (!StagePlanStatusEnum.LENDING.name().equals(planInfo.getLendStatus()) || StagePlanStatusEnum.THIRD_PAYING.name().equals(planInfo.getLendStatus())) {
                    throw new CjjClientException(ErrorResponseConstants.NOLENDING_ORDER_REJECT_CODE, ErrorResponseConstants.NOLENDING_ORDER_REJECT_MESSAGE);
                }
                if (CompanyBodyUtil.collectionAccountMatchUid(orderInfo.getUid(), receiptHandleReq.getCollectionAccount())) {
                    throw new CjjClientException(ErrorResponseConstants.UID_DIF_WITH_OFFLINE_ACCOUNT_CODE, ErrorResponseConstants.UID_DIF_WITH_OFFLINE_ACCOUNT_MSG);
                }
            }
        }
    }

    /**
     * 校验挂账信息
     */
    private static void transInforValidate(ReceiptHandleReq req) {
        List<ChargeUpInfoBo> chargeUpInfoBos = req.getTransferList();
        chargeUpInfoBos.forEach(chargeUpInfoBo -> {
            Preconditions.checkNotNull(chargeUpInfoBo.getTransAmount(), "转账金额不能为空");
            Preconditions.checkNotNull(chargeUpInfoBo.getChannel(), "转账渠道不能为空");
        });
    }

    /**
     * 获取任务详情
     * 备注：新工单的workOrderNo放的是任务号
     */
    public OfflineReceiptHandleResp getCreateObjectByWorkOrderNo(String workOrderNo) {
        OfflineReceiptHandleResp offlineReceiptHandleResp = new OfflineReceiptHandleResp();
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrders;
        if (isOldWorkOrderFlag(workOrderNo)) {
            offlineRepayWorkOrders = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
        } else {
            offlineRepayWorkOrders = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByTaskNo(workOrderNo);
        }
        if (CollectionUtils.isEmpty(offlineRepayWorkOrders)) {
            throw new CjjClientException(12001, "该工单状态异常，若已踢退请忽略!");
        }
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrder = offlineRepayWorkOrders.get(0);

        offlineReceiptHandleResp.setCertificateList(buildCertificationList(offlineRepayWorkOrder));
        offlineReceiptHandleResp.setAccountAdjust(Boolean.parseBoolean(offlineRepayWorkOrder.getAdjust()));
        offlineReceiptHandleResp.setRepayPlanAmount(offlineRepayWorkOrder.getRepayAmount());
        offlineReceiptHandleResp.setSumTransAmount(offlineRepayWorkOrder.getBalanceAmount());

        CustomerResp customerByCustomerNo = loanRpcService.getCustomerByCustomerNo(offlineRepayWorkOrder.getCustomerNo());

        offlineReceiptHandleResp.setCustomer(buildCustomerDto(customerByCustomerNo));
        buildTuominCustomer(offlineReceiptHandleResp);
        offlineReceiptHandleResp.setWorkOrderNo(offlineRepayWorkOrder.getWorkOrderNo());
        offlineReceiptHandleResp.setTargetPlan(buildStagePlanList(offlineRepayWorkOrder));
        offlineReceiptHandleResp.setTransferList(buildTransferList(offlineRepayWorkOrder));
        offlineReceiptHandleResp.setCollectionAccount(channelService.getChannelName(offlineRepayWorkOrder.getCollectionAccount()));

        // 设置缴款类型--苟且方案
        offlineReceiptHandleResp.setPaymentType(CollectionUtils.isNotEmpty(offlineReceiptHandleResp.getTransferList()) ? offlineReceiptHandleResp.getTransferList().get(0).getPaymentType() : StringUtils.EMPTY);

        // 设置部分还款--苟且方案
        offlineReceiptHandleResp.setRepaymentStyle(CollectionUtils.isNotEmpty(offlineReceiptHandleResp.getTransferList()) ? offlineReceiptHandleResp.getTransferList().get(0).getRepaymentStyle() : StringUtils.EMPTY);

        offlineReceiptHandleResp.setRejectReason(offlineRepayWorkOrder.getRejectReason());
        offlineReceiptHandleResp.setRepayExplain(offlineRepayWorkOrder.getRepayExplain());
        return offlineReceiptHandleResp;
    }

    private void buildTuominCustomer(OfflineReceiptHandleResp offlineReceiptHandleResp) {
        CustomerDto customer = offlineReceiptHandleResp.getCustomer();
        customer.setAuditMobile(workOrderCommonService.desensitization(customer.getAuditMobile(), TuominEnum.MOBILE));
        customer.setMobile(workOrderCommonService.desensitization(customer.getMobile(), TuominEnum.MOBILE));
        customer.setIdentificationNo(workOrderCommonService.desensitization(customer.getIdentificationNo(), TuominEnum.IDCARD));
    }

    private List<OfflineStagePlanResp> buildStagePlanList(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrder) {
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(offlineRepayWorkOrder.getWorkOrderNo());
        if (CollectionUtils.isEmpty(offlineRepayOrderInfoBos)) {
            throw new CjjClientException(12001, "根据工单号找不到对应的分期信息");
        }
        boolean flag = true;
        List<String> planNos = new ArrayList<>();
        Set<String> orderNos = new HashSet<>();
        for (OfflineRepayOrderInfoBo orderInfoBo : offlineRepayOrderInfoBos) {
            planNos.add(orderInfoBo.getStagePlanNo());
            String orderNo = orderInfoBo.getOrderNo();
            orderNos.add(orderNo);
            if (StringUtils.isBlank(orderNo)) {
                flag = false;
            }
        }
        if (flag) {
            log.info("获取线下还款工单详情的分期详情新逻辑");
            TNQBillRespFeign coreOrderInfos = loanRpcService.getLoanCoreOrderInfos(new ArrayList<>(orderNos), "T");
            List<LoanInfoNewItemFeign> loanList = coreOrderInfos.getLoanList();
            List<OfflineStagePlanResp> totalPlanResps = new ArrayList<>();
            loanList.forEach(l -> {
                List<AssetLabelDTO> assetLabels = getAssetLabel(l.getBillNo(), l.getAssetId(), null, LabelTypeEnum.OBTAINED);
                Map<Integer, AssetLabelDTO> labelMap = assetLabels.stream().collect(Collectors.toMap(AssetLabelDTO::getStageNo, Function.identity()));
                List<OfflineStagePlanResp> planResps = l.getTermList().stream().filter(p -> planNos.contains(p.getTermId())).map(planInfo -> {
                    int leftAmount = planInfo.getBnpList().stream().mapToInt(b -> b.getUnpaidAmt() == null ? 0 : b.getUnpaidAmt().intValue()).sum();
                    OfflineStagePlanResp planResp = new OfflineStagePlanResp();
                    planResp.setStagePlanNo(planInfo.getTermId());
                    planResp.setOrderNo(l.getBillNo());
                    String payFlag = planInfo.getPayFlag();
                    if ("Y".equalsIgnoreCase(payFlag)) {
                        planResp.setStatus(StagePlanStatus.THIRD_PAYING.name());
                    } else {
                        planResp.setStatus(OrderStatusConverter.termStatus2StagePlanStatus(planInfo));
                    }
                    planResp.setAssetId(l.getAssetId());
                    planResp.setBankName(StringUtils.isBlank(l.getBank()) ? "" : BankEnum.valueOf(l.getBank()).getBankName());
                    planResp.setLeftAmount(leftAmount);
                    planResp.setExceedStatus(planInfo.getExceedStatus());
                    planResp.setRepaymentDate(planInfo.getPmtDueDate());
                    planResp.setStageNo(Integer.valueOf(planInfo.getTermNo()));
                    AssetLabelDTO assetLabelDTO = labelMap.get(Integer.valueOf(planInfo.getTermNo()));
                    String assetLabel = assetLabelDTO != null ? StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel()) ?
                            TagTypeEnum.valueOf(assetLabelDTO.getObtainedLabel()).getDesc() : null : null;
                    planResp.setObtainedLabel(assetLabel);
                    return planResp;
                }).collect(Collectors.toList());
                totalPlanResps.addAll(planResps);
            });
            return totalPlanResps;
        } else {
            String[] stagePlanArray = planNos.toArray(new String[]{});
            List<OfflineStagePlanResp> stagePlans = loanRpcService.getStagePlan(stagePlanArray, true);
            Map<String, List<OfflineStagePlanResp>> stagePlansMap = stagePlans.stream().collect(Collectors.groupingBy(OfflineStagePlanResp::getOrderNo));
            StageOrdersResp orderInfos = loanFeignClientProxy.getOrdersInfo(stagePlans.get(0).getUid(), null, new ArrayList<>(stagePlansMap.keySet()),
                    null, false, false);
            List<OrdersInfo> ordersInfoList = orderInfos.getOrdersInfoList();
            Map<String, OrdersInfo> ordersInfoMap = ordersInfoList.stream().collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
            for (OfflineStagePlanResp stagePlan : stagePlans) {
                OrdersInfo ordersInfo = ordersInfoMap.get(stagePlan.getOrderNo());
                stagePlan.setAssetId(ordersInfo.getAssetId());
                Integer stage = stagePlan.getStage() == null ? stagePlan.getStageNo() == null ? null : stagePlan.getStageNo() : stagePlan.getStage();
                if (stage != null) {
                    List<AssetLabelDTO> assetLabels = getAssetLabel(ordersInfo.getOrderNo(), ordersInfo.getAssetId(), stage, LabelTypeEnum.OBTAINED);
                    if (assetLabels.size() == 1) {
                        String assetLabel = assetLabels.get(0).getObtainedLabel();
                        assetLabel = StringUtils.isNotBlank(assetLabel) ? TagTypeEnum.valueOf(assetLabel).getDesc() : null;
                        stagePlan.setObtainedLabel(assetLabel);
                    }
                }
            }
            return stagePlans;
        }
    }

    private List<OfflineChargeOffResp> buildTransferList(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrder) {
        List<OfflineChargeOffResp> chargeOffForms = Lists.newArrayList();
        JSONArray jsonArray = JSONObject.parseArray(offlineRepayWorkOrder.getTransferInformation());
        for (Object aJsonObject : jsonArray) {
            JSONObject jsonObject = (JSONObject) aJsonObject;
            OfflineChargeOffResp offlineChargeOffResp = new OfflineChargeOffResp();
            buildTuoMinCardAndMobile(jsonObject, offlineChargeOffResp);
            offlineChargeOffResp.setPaymentName(jsonObject.getString("paymentName"));
            offlineChargeOffResp.setTransAmount(jsonObject.getInteger("transAmount"));
            String channel = Objects.nonNull(JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(jsonObject.getString("channel"))) ?
                    JSONObject.parseObject(configs.getChargeConfigsV2().toString()).getJSONObject("SHUHE").getJSONObject(jsonObject.getString("channel")).get("NAME").toString() : jsonObject.getString("channel");
            offlineChargeOffResp.setChannel(channel);
            offlineChargeOffResp.setOverFlowAmount(jsonObject.getInteger("overFlowAmount"));
            offlineChargeOffResp.setBankSerial(jsonObject.getString("bankSerial"));
            offlineChargeOffResp.setTransDate(jsonObject.getString("transDate"));
            offlineChargeOffResp.setTransTime(jsonObject.getString("transTime"));
            offlineChargeOffResp.setRemark(jsonObject.getString("remark"));
            // 对公账户的转换
            offlineChargeOffResp.setCollectionAmount(channelService.getChannelName(jsonObject.getString("collectionAmount")));

            // 缴款类型
            offlineChargeOffResp.setPaymentType(jsonObject.getString("paymentType"));
            // 是否部分还款String
            offlineChargeOffResp.setRepaymentStyle(jsonObject.getString("repaymentStyle"));
            // 摘要手机号脱敏
            if (offlineChargeOffResp.getTransAmount().compareTo(offlineChargeOffResp.getOverFlowAmount()) > 0) {
                offlineChargeOffResp.setAbstr(workOrderCommonService.maskPhone(offlineChargeOffResp.getAbstr()));
            }
            chargeOffForms.add(offlineChargeOffResp);
        }
        return chargeOffForms;
    }

    private void buildTuoMinCardAndMobile(JSONObject jsonObject, OfflineChargeOffResp offlineChargeOffResp) {
        String abstr = jsonObject.getString("abstr");
        String paymentAccount = jsonObject.getString("paymentAccount");

        String targetCardNo = workOrderCommonService.desensitization(paymentAccount, TuominEnum.CARD_NO);
//        String targetAbstr = workOrderCommonService.getStrWithTelnum(abstr);

        if (StringUtils.isNotBlank(targetCardNo)) {
            paymentAccount = targetCardNo;
        }
//        if (StringUtils.isNotBlank(targetAbstr)) {
//            abstr = targetAbstr;
//        }
        offlineChargeOffResp.setAbstr(abstr);
        offlineChargeOffResp.setPaymentAccount(paymentAccount);
    }

    private static List<String> buildCertificationList(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrder) {
        if (StringUtils.isBlank(offlineRepayWorkOrder.getCertificate())) {
            return null;
        }
        String[] certifications = offlineRepayWorkOrder.getCertificate().split(",");
        return Arrays.asList(certifications);
    }

    private static List<OfflineStagePlanResp> buildSourcePlanList(OfflineReceiptHandleResp offlineReceiptHandleResp) {
        List<String> stagePlanNos = offlineReceiptHandleResp.getTargetPlan().stream().map(OfflineStagePlanResp::getStagePlanNo)
                .collect(Collectors.toList());
        List<OfflineStagePlanResp> offlineStagePlanResps = Lists.newArrayList(offlineReceiptHandleResp.getSummaryPlan());
        offlineStagePlanResps.removeIf(o -> stagePlanNos.contains(o.getStagePlanNo()));
        return offlineStagePlanResps;
    }

    private List<OfflineStagePlanResp> buildSummaryPlanList(OfflineReceiptHandleResp offlineReceiptHandleResp) {
        StageOrdersReq getStageOrdersReq = new StageOrdersReq();
        getStageOrdersReq.setIncludePlan(true);
        getStageOrdersReq.setUid(offlineReceiptHandleResp.getCustomer().getUid());
        return transferService.toOfflineStagePlanResp(loanRpcService.getOrdersInfo(getStageOrdersReq));
    }

    private static CustomerDto buildCustomerDto(CustomerResp customerResp) {
        CustomerDto customerDto = new CustomerDto();
        BeanUtils.copyProperties(customerResp, customerDto);
        return customerDto;
    }

    public NeedRepayBankListResp getNeedRepayBankList() {
        NeedRepayBankListResp needRepayBankListResp = new NeedRepayBankListResp();
        needRepayBankListResp.setNeedRepayBankList(configs.getAccountingoperationNeedRepayAllBanks());
        return needRepayBankListResp;
    }

    /**
     * 获取分期计划
     */
    public StageOrderNoByUidResp getStageOrderNoByUid(StageOrderNoByUidReq req) {
        List<GetAccountBo> getAccountBos = getAccountByParam(req);
        if (CollectionUtils.isEmpty(getAccountBos)) {
            log.warn("根据参数找不到对应的分期信息,参数:{}", JSONObject.toJSONString(req));
            return null;
        }
        String enterprise = channelService.getEnterprise();
        switch (enterprise) {
            case Constants.SHUHE:
                getAccountBos.removeIf(v -> DistinguishUtil.isZhiheWithUid(v.getUid()));
                break;
            case Constants.ZHIHE:
                getAccountBos.removeIf(v -> !DistinguishUtil.isZhiheWithUid(v.getUid()));
                break;
            default:
                log.warn("请注意，该用户{}登录属于特殊角色！", enterprise);
                break;
        }
        if (CollectionUtils.isNotEmpty(getAccountBos)) {
            // 获取用户的name
            CustomerResp customerByUid = loanRpcService.getCustomerByUid(getAccountBos.get(0).getUid());
            List<OrdersInfo> ordersInfos = getAllStageOrderByUid(getAccountBos);
            filterStageOrder(ordersInfos.iterator(), configs.getOfflineRepayOrderConfigBo());
            List<OfflineStagePlanResp> offlineStagePlanResps = Lists.newArrayList();
            for (OrdersInfo ordersInfo : ordersInfos) {
                // 获取lending和third_paying的分期
                List<OrdersInfo.PlanInfo> planInfoList = ordersInfo.getPlanInfoList().stream().filter(input ->
                        STATUS_LENDING_THIRD_PAYING.contains(input.getLendStatus())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(planInfoList)) {
                    // 按repayment_date排序asc
                    planInfoList.sort(comparing(OrdersInfo.PlanInfo::getRepaymentDate));
                    List<AssetLabelDTO> assetLabelDTOS = getAssetLabel(ordersInfo.getOrderNo(), ordersInfo.getAssetId(),
                            null, LabelTypeEnum.OBTAINED);
                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        OfflineStagePlanResp offlineStagePlanResp = new OfflineStagePlanResp();
                        BeanUtils.copyProperties(planInfo, offlineStagePlanResp);
                        offlineStagePlanResp.setStatus(planInfo.getLendStatus());
                        offlineStagePlanResp.setUid(ordersInfo.getUid());
                        offlineStagePlanResp.setOrderNo(ordersInfo.getOrderNo());
                        if (STATUS_LENDING.contains(planInfo.getLendStatus())) {
                            offlineStagePlanResp.setIsGrayFlag(false);
                        } else {
                            offlineStagePlanResp.setIsGrayFlag(true);
                        }
                        offlineStagePlanResp.setBank(ordersInfo.getBank());
                        offlineStagePlanResp.setBankName(getBankName(ordersInfo.getBank()));
                        offlineStagePlanResp.setAssetId(ordersInfo.getAssetId());
                        assetLabelDTOS.forEach(a -> {
                            if (planInfo.getStageNo().equals(a.getStageNo())) {
                                String obtainedLabel = StringUtils.isNotBlank(a.getObtainedLabel()) ?
                                        TagTypeEnum.valueOf(a.getObtainedLabel()) == null ? a.getObtainedLabel() :
                                                TagTypeEnum.valueOf(a.getObtainedLabel()).getDesc() : null;
                                offlineStagePlanResp.setObtainedLabel(obtainedLabel);
                                return;
                            }
                        });
                        offlineStagePlanResps.add(offlineStagePlanResp);
                    }
                }
            }
            // 按repaymentDate排序然后按分期号排序
            orderByRepaymentDateAndPlanNo(offlineStagePlanResps);
            StageOrderNoByUidResp stageOrderNoByUidResp = new StageOrderNoByUidResp();
            stageOrderNoByUidResp.setStageList(offlineStagePlanResps);
            stageOrderNoByUidResp.setName(customerByUid.getName());
            return stageOrderNoByUidResp;
        }
        throw new CjjClientException(12001, "请核对用户所属机构，谢谢");
    }

    public List<AssetLabelDTO> getAssetLabel(String orderNo, String assetId, Integer stageNo, LabelTypeEnum labelTypeEnum) {
        QueryAssetLabelListReq listReq = new QueryAssetLabelListReq();
        listReq.setOrderNo(orderNo);
        listReq.setAssetId(assetId);
        listReq.setStageNo(stageNo);
        LabelInfoCondition labelInfoCondition = new LabelInfoCondition();
        labelInfoCondition.setLabelType(labelTypeEnum);
        listReq.setLabelInfoConditions(Arrays.asList(labelInfoCondition));
        listReq.setPageSize(Integer.MAX_VALUE);
        PagingResult<AssetLabelDTO> result = assetLabelFeignClient.queryAssetLabelList(listReq);
        List<AssetLabelDTO> assetLabelDTOS = new ArrayList<>();
        if (result != null && CollectionUtils.isNotEmpty(result.getRecords())) {
            assetLabelDTOS = result.getRecords();
        }
        return assetLabelDTOS;
    }

    private void orderByRepaymentDateAndPlanNo(List<OfflineStagePlanResp> offlineStagePlanResps) {
        offlineStagePlanResps.sort(comparing(OfflineStagePlanResp::getRepaymentDate).thenComparing(OfflineStagePlanResp::getStagePlanNo));
    }

    /**
     * 获取指定状态的分期
     */
    private StageOrdersResp getOrdersInfoResps(List<String> orders) {
        StageOrdersReq ordersReq = new StageOrdersReq();
        ordersReq.setIncludePlan(true);
        ordersReq.setOrderNo(orders);
        StageOrdersResp ordersInfo = loanRpcService.getOrdersInfo(ordersReq);
        return ordersInfo;
    }

    private static List<Object> buildReturnConstruct(List<OrdersInfo> stageOrderDtos, List<OfflineStagePlanResp> offlineStagePlanResps) {
        List<Object> stageList = Lists.newArrayList();
        stageList.add(stageOrderDtos);
        stageList.add(offlineStagePlanResps);
        return stageList;
    }

    private static String getBankName(String bankName) {
        try {
            bankName = BankEnum.valueOf(bankName).getBankName();
        } catch (Exception e) {
        }
        return bankName;
    }

    private List<OrdersInfo> getAllStageOrderByUid(List<GetAccountBo> getAccountBos) {
        StageOrdersReq stageOrdersReq = transToStageOrdersReq(getAccountBos);
        StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
        List<OrdersInfo> ordersInfoList = stageOrdersResp.getOrdersInfoList();
        ordersInfoList.removeIf(ordersInfo -> !STATUS_LENDING_EXCEED.contains(ordersInfo.getLendStatus()));
        ordersInfoList.removeIf(ordersInfo -> FOCUS_LOAN_CORE.equals(ordersInfo.getBank()));
        return ordersInfoList;
    }

    private static List<StageOrderDto> transToStageOrderDto(List<OrdersInfo> ordersInfoList) {
        List<StageOrderDto> stageOrderDtos = Lists.newArrayList();
        for (OrdersInfo ordersInfo : ordersInfoList) {
            // 两个系统属性不一样
            StageOrderDto stageOrderDto = new StageOrderDto();
            BeanUtils.copyProperties(ordersInfo, stageOrderDto);
            stageOrderDto.setStatus(ordersInfo.getLendStatus());
            stageOrderDtos.add(stageOrderDto);
        }
        return stageOrderDtos;
    }

    private StageOrdersReq transToStageOrdersReq(List<GetAccountBo> getAccountBos) {
        return StageOrdersReq.builder().uid(getAccountBos.get(0).getUid()).includePlan(true).build();
    }

    private static void filterStageOrder(Iterator<OrdersInfo> iterator, OfflineRepayOrderConfigBo offlineRepayOrderConfigBo) {
        List<OfflineRepayOrderConfigBo.FilterCriteria> filterCriteriaList = offlineRepayOrderConfigBo.getFilterCriteriaList();
        List<String> filterBankList = offlineRepayOrderConfigBo.getFilterBankList();
        // 过滤 TRAFFIC_TRANSFER,TT_CASH
        List<String> filterBizTypeList = offlineRepayOrderConfigBo.getFilterBizTypeList();
        while (iterator.hasNext()) {
            OrdersInfo ordersInfo = iterator.next();
            if (filterBankList.contains(ordersInfo.getBank())) {
                iterator.remove();
                continue;
            }
            if (filterBizTypeList.contains(ordersInfo.getBusinessType())) {
                iterator.remove();
                continue;
            }
            for (OfflineRepayOrderConfigBo.FilterCriteria filterCriteria : filterCriteriaList) {
                if (filterCriteria.getBank().equals(ordersInfo.getBank()) && filterCriteria.getBusinessType().equals(ordersInfo.getBusinessType())) {
                    iterator.remove();
                }
            }
        }
    }

    /*
     * 苟且方案，添加一个uid框
     * */
    private List<GetAccountBo> getAccountByParam(StageOrderNoByUidReq req) {
        AccountDto accountDto = req.getAccountDto();
        checkParams(accountDto);
        List<GetAccountBo> getAccountBos = Lists.newArrayList();

        if (StringUtils.isNotBlank(accountDto.getUid())) {
            GetAccountBo getAccountBo = new GetAccountBo();
            getAccountBo.setUid(accountDto.getUid());
            getAccountBos.add(getAccountBo);
            return getAccountBos;
        }

        if (StringUtils.isNotBlank(accountDto.getMobile())) {
            String uid = loanRpcService.getCustomerByMobile(accountDto.getMobile());
            GetAccountBo getAccountBo = new GetAccountBo();
            getAccountBo.setUid(uid);
            getAccountBos.add(getAccountBo);
            return getAccountBos;
        }

        if (StringUtils.isNotBlank(accountDto.getCustomerNo())) {
            CustomerResp customerResp = loanRpcService.getByCustomerNo(accountDto.getCustomerNo());
            String uid = Optional.ofNullable(customerResp).map(CustomerResp::getUid).orElseThrow(() -> new CjjClientException(10001, "通过客户号，未找到响应uid"));
            GetAccountBo getAccountBo = new GetAccountBo();
            getAccountBo.setUid(uid);
            getAccountBos.add(getAccountBo);
        }
        if (CollectionUtils.isEmpty(getAccountBos)) {
            throw new CjjClientException(10002, "输入的条件不能找到对应信息(uid)，请核对");
        }
        return getAccountBos;

    }

    private static void checkParams(AccountDto accountDto) {
        if (StringUtils.isBlank(accountDto.getUid()) && StringUtils.isBlank(accountDto.getMobile()) && StringUtils.isBlank(accountDto.getCustomerNo())) {
            throw new CjjClientException(11111, "用户uid，手机号，客户号，不能全为空，请核对");
        }
    }

    private static void checkRepayAmountEnough(List<OfflineStagePlanResp> stagePlans, OfflineRepayWorkOrder workOrder) {
        Integer leftAmountTotal = getLeftAmountTotal(stagePlans);
        if (leftAmountTotal > workOrder.getRepayAmount()) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    "冲账金额小于分期计划总金额，不予进行冲账");
        }
    }

    private void checkPlanAheadRepay(List<OfflineStagePlanResp> stagePlans) {
        Map<String, String> orderNoBank = Maps.newHashMap();
        for (OfflineStagePlanResp stagePlan : stagePlans) {
            String orderNo = stagePlan.getOrderNo();
            if (!orderNoBank.containsKey(orderNo)) {
                orderNoBank.put(orderNo, stagePlan.getBank());
            }
            repaymentService.checkPlansAheadRepay(orderNoBank.get(orderNo), transferService.toStagePlanDto(Lists.newArrayList(stagePlan)));
        }
    }

    private static Integer getLeftAmountTotal(List<OfflineStagePlanResp> stagePlans) {
        Integer leftAmountTotal = 0;
        for (OfflineStagePlanResp stagePlan : stagePlans) {
            leftAmountTotal += stagePlan.getLeftAmount();
        }
        return leftAmountTotal;
    }

    private boolean isWorkOrderNotExists(String workOrderNo, OfflineRepayWorkOrder workOrder) {
        if (workOrder == null) {
            log.warn("不存在工单，{}", workOrderNo);
            return true;
        }
        return false;
    }

    @Transactional(transactionManager = "transactionManager0")
    public RecoveryLimitSwitchDto repayOfflineRepayWorkOrderPlans(OfflineRepayWorkOrderWithBLOBs workOrder) {
        String[] stagePlanArray = getStagePlanArray(workOrder.getWorkOrderNo(), workOrder.getStagePlanNos());
        List<OfflineStagePlanResp> stagePlanResps = loanRpcService.getStagePlan(stagePlanArray, false);
        checkPlanStatusesNotContainThirdPaying(workOrder.getWorkOrderNo(), stagePlanResps);
        RecoveryLimitSwitchDto recoveryLimitSwitchDto;
        try {
            recoveryLimitSwitchDto = offlineRepayPlans(workOrder, stagePlanResps);
        } catch (Exception e) {
            // 不支持冲账出错解锁
//            loanRpcService.cancelRepayPlans(workOrderNo);
            offlineRepayWorkOrderService.updateStatusByWorkOrderNo(workOrder.getWorkOrderNo(), WorkOrderStatusEnum.HALTED);
            log.error("冲账出错, 工单号", workOrder.getWorkOrderNo(), e);
            throw new CjjServerException(e);
        }

        updateOfflineRepayFinalStatus(workOrder.getWorkOrderNo());
        return recoveryLimitSwitchDto;
    }

    /**
     * 新的冲账逻辑
     * @param workOrder 冲账工单
     * @param newMatchChargeUpLogSwitch 是否开启新的匹配冲账开关
     * @return 结果
     */
    @Transactional(transactionManager = "transactionManager0")
    public boolean newRepayOfflineRepayWorkOrderPlans(OfflineRepayWorkOrderWithBLOBs workOrder, boolean newMatchChargeUpLogSwitch) {
        if (newMatchChargeUpLogSwitch) {
            return newRepayOfflineRepayWorkOrderPlansNew(workOrder);
        }
        return newRepayOfflineRepayWorkOrderPlansOld(workOrder);

    }

    private boolean newRepayOfflineRepayWorkOrderPlansOld(OfflineRepayWorkOrderWithBLOBs workOrder) {
        QueryDeductBillResp billResp = queryDeductBill(workOrder);
        if (billResp == null) {
            return false;
        }
        List<OfflineRepayOrderInfoBo> orderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrder.getWorkOrderNo());
        for (DeductBillVo billVo : billResp.getDeductBillVoList()) {
            List<RepayDetailBo.RepayDetailPlan> repayDetailList = billVo.getRepayDetailList();
            if (billVo.getDeductStatus() != DeductStatus.RECORD_SUCCESS || CollectionUtils.isEmpty(repayDetailList)) {
                return false;
            }
            repayDetailList.forEach(it -> offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), it));
            if (repayDetailList.size() < orderInfoBos.size()) {
                Set<String> planNos = repayDetailList.stream().map(RepayDetailBo.RepayDetailPlan::getStagePlanNo).collect(Collectors.toSet());
                List<String> stagePlanNos = orderInfoBos.stream()
                        .filter(it -> AmountUtil.null2Zero(it.getAmount()) == 0 && !planNos.contains(it.getStagePlanNo()))
                        .map(OfflineRepayOrderInfoBo::getStagePlanNo).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stagePlanNos)) {
                    offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), stagePlanNos);
                }
            }
        }
        return updateOfflineRepayFinalStatus(workOrder.getWorkOrderNo());
    }

    private boolean newRepayOfflineRepayWorkOrderPlansNew(OfflineRepayWorkOrderWithBLOBs workOrder) {
        QueryDeductBillResp billResp = queryDeductBill(workOrder);
        if (billResp == null) {
            return false;
        }
        List<OfflineRepayOrderInfoBo> orderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrder.getWorkOrderNo());
        List<DeductBillVo> deductBillVos = billResp.getDeductBillVoList().stream()
                .filter(it -> it.getDeductStatus() == DeductStatus.RECORD_SUCCESS
                        && CollectionUtils.isNotEmpty(it.getRepayDetailList())).collect(Collectors.toList());
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlans = deductBillVos.stream().map(DeductBillVo::getRepayDetailList)
                .flatMap(Collection::stream).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayDetailPlans)) {
            return false;
        }
        // 将不同扣款单下的同一分期合并
        Map<String, List<RepayDetailBo.RepayDetailPlan>> stageRepayDetailMap = repayDetailPlans.stream()
                .collect(Collectors.groupingBy(RepayDetailBo.RepayDetailPlan::getStagePlanNo));
        List<RepayDetailBo.RepayDetailPlan> mergeRepayDetailPlans = stageRepayDetailMap.entrySet().stream()
                .map(this::mergeRepayDetailPlan).collect(Collectors.toList());
        // 更新扣款详情
        mergeRepayDetailPlans.forEach(it -> offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), it));
        if (mergeRepayDetailPlans.size() < orderInfoBos.size()) {
            Set<String> planNos = mergeRepayDetailPlans.stream().map(RepayDetailBo.RepayDetailPlan::getStagePlanNo).collect(Collectors.toSet());
            List<String> stagePlanNos = orderInfoBos.stream()
                    .filter(it -> AmountUtil.null2Zero(it.getAmount()) == 0 && !planNos.contains(it.getStagePlanNo()))
                    .map(OfflineRepayOrderInfoBo::getStagePlanNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(stagePlanNos)) {
                offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), stagePlanNos);
            }
        }
        return updateOfflineRepayFinalStatus(workOrder.getWorkOrderNo());
    }

    private RepayDetailBo.RepayDetailPlan mergeRepayDetailPlan(Map.Entry<String, List<RepayDetailBo.RepayDetailPlan>> entry) {
        String stage = entry.getKey();
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlans = entry.getValue();
        RepayDetailBo.RepayDetailPlan repayDetailPlan = new RepayDetailBo.RepayDetailPlan();
        repayDetailPlan.setStagePlanNo(stage);
        Integer repayAmount = 0;
        Integer repayPrinciple = 0;
        Integer repayFee = 0;
        Integer repayLateFee = 0;
        Integer repayInterest = 0;
        Integer repayWarrantyFee = 0;
        Integer repayAmcFee = 0;
        for (RepayDetailBo.RepayDetailPlan repayDetail : repayDetailPlans) {
            repayAmount += AmountUtil.null2Zero(repayDetail.getRealRepayAmount());
            repayPrinciple += AmountUtil.null2Zero(repayDetail.getPrinciple());
            repayFee += AmountUtil.null2Zero(repayDetail.getFee());
            repayLateFee += AmountUtil.null2Zero(repayDetail.getLateFee());
            repayInterest += AmountUtil.null2Zero(repayDetail.getInterest());
            repayWarrantyFee += AmountUtil.null2Zero(repayDetail.getWarrantyFee());
            repayAmcFee += AmountUtil.null2Zero(repayDetail.getAmcFee());
        }
        repayDetailPlan.setRealRepayAmount(repayAmount);
        repayDetailPlan.setPrinciple(repayPrinciple);
        repayDetailPlan.setFee(repayFee);
        repayDetailPlan.setLateFee(repayLateFee);
        repayDetailPlan.setInterest(repayInterest);
        repayDetailPlan.setWarrantyFee(repayWarrantyFee);
        repayDetailPlan.setAmcFee(repayAmcFee);
        return repayDetailPlan;
    }

    private boolean updateOfflineRepayFinalStatus(String workOrderNo) {
        int totalSize = countPlanDeductStatuses(workOrderNo, null);
        int finishedPlanDeductCount = countPlanDeductStatuses(workOrderNo, WorkOrderStatusEnum.FINISHED);
        int exceptionCount = countPlanDeductStatuses(workOrderNo, WorkOrderStatusEnum.EXCEPTION);
        int repaidCount = finishedPlanDeductCount + exceptionCount;
        if (repaidCount == totalSize) {
            updateWorkOrderRepaid(workOrderNo, exceptionCount > 0 ? WorkOrderStatusEnum.EXCEPTION : WorkOrderStatusEnum.FINISHED);
            return true;
        } else {
            updateWorkOrderRepaid(workOrderNo, WorkOrderStatusEnum.EXCEPTION);
            return false;
        }
    }

    private void updateWorkOrderRepaid(String workOrderNo, WorkOrderStatusEnum orderStatus) {
        Preconditions.checkArgument(ENDING_STATUSES.contains(orderStatus));

        offlineRepayWorkOrderService.updateStatusAndBalanceDateByWorkOrderNo(workOrderNo, orderStatus);

    }


    private int countPlanDeductStatuses(String workOrderNo, WorkOrderStatusEnum orderStatus) {
        return offlineRepayPlanDeductStatusService.countByWorkOrderNoAndStatus(workOrderNo, orderStatus);
    }

    private void checkPlanStatusesNotContainThirdPaying(String workOrderNo, List<OfflineStagePlanResp> stagePlans) {

        List<StagePlanStatusEnum> stagePlanStatuses = getStagePlanStatuses(stagePlans);

        if (stagePlanStatuses.stream().distinct().collect(Collectors.toList()).size() != 1) {
            throw new CjjServerException(GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE, String.format("分期计划存在非锁定的状态，请查看详情, 工单号：%s，分期号：%s", workOrderNo, JSONObject.toJSONString(stagePlans)));
        }

        for (StagePlanStatusEnum stagePlanStatus : stagePlanStatuses) {
            // 校验核销订单
            stageService.checkDeductStagePlanStatus(stagePlanStatus.toString());
        }

    }

    private static List<StagePlanStatusEnum> getStagePlanStatuses(List<OfflineStagePlanResp> stagePlans) {
        return stagePlans.stream().map(plan -> StagePlanStatusEnum.valueOf(plan.getStatus())).collect(Collectors.toList());
    }

    private RecoveryLimitSwitchDto offlineRepayPlans(final OfflineRepayWorkOrderWithBLOBs workOrder, List<OfflineStagePlanResp> inputStagePlans) throws Exception {

        // Integer balanceAmount = workOrder.getBalanceAmount();
        final String lockSerial = workOrder.getWorkOrderNo();
        ConfirmRepayPlanBo confirmRepayPlanBo = setConfirmRepayPlanBo(workOrder, inputStagePlans, DeductChannelEnum.OFFLINE_REPAY.toString(), lockSerial);
        Boolean ignoreLimit = configs.getRecoveryLimitWayConfig();
        ConfirmRepayPlanResp confirmRepayPlanResp = loanRpcService.confirmRepayPlans(confirmRepayPlanBo, ignoreLimit);
        switch (confirmRepayPlanResp.getRepayStatus()) {
            // partly repay
            case PARTIAL_REPAYING:
                // no repay amount
            case CREATED:
                resetOverFlowPaymentStatus(null, workOrder.getWorkOrderNo());
                break;
            default:
                break;
        }
        loanRpcService.cancelRepayPlans(lockSerial);
        confirmRepayPlanResp.getRepayDetailBo().getRepayDetailPlanList().forEach(it -> {
            offlineRepayPlanDeductStatusService.updateDeductPlan(
                    workOrder.getWorkOrderNo(), it);
        });
        RecoveryLimitSwitchDto recoveryLimitSwitchDto = new RecoveryLimitSwitchDto();
        recoveryLimitSwitchDto.setConfirmRepayPlanResp(confirmRepayPlanResp);
        recoveryLimitSwitchDto.setIgnoreLimit(ignoreLimit);
        return recoveryLimitSwitchDto;
    }

    private static ConfirmRepayPlanBo setConfirmRepayPlanBo(OfflineRepayWorkOrderWithBLOBs workOrder, List<OfflineStagePlanResp> inputStagePlans, String channel, String incomeSerial) {

        if (StringUtils.isBlank(incomeSerial)) {
            incomeSerial = workOrder.getWorkOrderNo();
        }

        final ConfirmRepayPlanBo confirmRepayPlanBo = new ConfirmRepayPlanBo();
        confirmRepayPlanBo.setIncomeSerial(incomeSerial);
        confirmRepayPlanBo.setAmount(workOrder.getBalanceAmount());
        confirmRepayPlanBo.setLockSerial(workOrder.getWorkOrderNo());
        confirmRepayPlanBo.setUid(checkStagePlanUid(inputStagePlans));
        confirmRepayPlanBo.setChannel(channel);
        confirmRepayPlanBo.setWorkOrderType(getWorkOrderNo(workOrder));
        return confirmRepayPlanBo;
    }

    private static String getWorkOrderNo(OfflineRepayWorkOrderWithBLOBs workOrder) {
        String transferInformation = workOrder.getTransferInformation();
        ArrayList<ChargeUpInfoBo> chargeUpInfoBos = JSON.parseObject(transferInformation, new TypeReference<ArrayList<ChargeUpInfoBo>>() {
        });
        if (CollectionUtils.isNotEmpty(chargeUpInfoBos)) {
            return chargeUpInfoBos.get(0).getPaymentType();
        }
        return null;
    }

    /**
     * 校验分期订单是否来自同一uid
     *
     * @param stagePlans
     */
    private static String checkStagePlanUid(List<OfflineStagePlanResp> stagePlans) {
        if (CollectionUtils.isEmpty(stagePlans)) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_PLAN_NOT_EXIST_CODE, ErrorResponseConstants.STAGE_PLAN_NOT_EXIST_MSG);
        }
        Set<String> uidSet = stagePlans.stream().map(OfflineStagePlanResp::getUid).collect(Collectors.toSet());
        if (uidSet.size() > 1) {
            throw new CjjClientException(ErrorResponseConstants.ERROR_STAGE_PLAN_UID_CODE, ErrorResponseConstants.ERROR_STAGE_PLAN_UID_MSG);
        }
        return uidSet.iterator().next();
    }

    //    /**
//     * 通过工单审核方法，在一个审核流程中，可能会有多级的审核，所以调用这个方法也可能有多次
//     *
//     * @param req
//     */
//    public void approveWorkOrder(WorkOrderReq req) {
//        String workOrderNo = req.getWorkOrderNo();
//        String taskId = req.getTaskId();
//        String auditor = req.getAuditor();
//        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
//
//        if (Objects.isNull(workOrder) || !ALLOW_APPROVE_STATUSES.contains(workOrder.getStatus())) {
//            log.warn("该工单已被结案处理:{}", workOrderNo);
//            throw new CjjClientException(12001, "该工单已被结案处理，请核对");
//        }
//
//        if (new DateTime(workOrder.getCreatedAt()).getDayOfYear() != new DateTime().getDayOfYear()) {
//            throw new CjjClientException(ErrorResponseConstants.WORK_ORDER_OVER_DUE_CODE, ErrorResponseConstants.WORK_ORDER_OVER_DUE_MSG);
//        }
//
//        String[] stagePlanArray = getStagePlanArray(workOrderNo, workOrder.getStagePlanNos());
//        List<OfflineStagePlanResp> offlineStagePlanResps = loanRpcService.getStagePlan(stagePlanArray, false);
//
//        Preconditions.checkArgument(offlineStagePlanResps.size() > 0, "审核工单的分期不存在");
//
//        offlineStagePlanResps.sort(comparing(OfflineStagePlanResp::getRepaymentDate));
//
//        List<StagePlanStatusEnum> statusEnumList = offlineStagePlanResps.stream().map(offlineStagePlanResp -> StagePlanStatusEnum.valueOf(offlineStagePlanResp.getStatus())).collect(Collectors.toList());
//
//        checkPlanStatuses(statusEnumList);
//
//        checkRepayAmountEnough(offlineStagePlanResps, workOrder);
//
//        checkPlanAheadRepay(offlineStagePlanResps);
//
//        WorkOrderStatusEnum originalStatus = WorkOrderStatusEnum.valueOf(workOrder.getStatus());
//
//        updateWorkOrderStatus(workOrderNo, auditor, WorkOrderStatusEnum.APPROVING, StringUtils.EMPTY);
//
//        SubmitTaskReq submitTaskReq = SubmitTaskReq.builder()
//                .businessType(WorkOrderTypeEnum.OFFLINE_REPAY.toString())
//                .orderNo(workOrderNo)
//                .taskId(taskId)
//                .starter(auditor)
//                .build();
//
//        DealWithTaskBo dealWithTaskBo = null;
//        String message = null;
//        try {
//            dealWithTaskBo = delegatorBuildService.submitTask(submitTaskReq);
//        } catch (Exception e) {
//            if (StringUtils.equals("该工单已被处理", e.getMessage())) {
//                return;
//            }
//            log.error("工单系统审核工单异常:{}", JSONObject.toJSON(req), e.getMessage());
//            message = e.getMessage();
//
//            if (isHandled(message)) {
//                throw new CjjClientException(12001, "该工单已被处理");
//            }
//        }
//
//        if (Objects.isNull(dealWithTaskBo) || !isExecutionSuccess(dealWithTaskBo.getCode())) {
//            updateWorkOrderStatus(workOrderNo, StringUtils.EMPTY, originalStatus, StringUtils.EMPTY);
//            throwFlowEngineError(Objects.isNull(dealWithTaskBo) ? message : dealWithTaskBo.getMessage());
//        }
//    }
    private boolean isHandled(String message) {
        try {
            JSONObject jsonObject = JSONObject.parseObject(message, JSONObject.class);
            if ("该工单已被处理".equals(jsonObject.getString("message"))) {
                return true;
            }
        } catch (Exception e) {
            log.warn("错误信息解析失败{}", e.getMessage());
        }
        return false;
    }

    private void updateWorkOrderStatus(String workOrderNo, String auditor, WorkOrderStatusEnum status, String rejectReason) {
        OfflineRepayWorkOrderBo offlineRepayWorkOrderBo = new OfflineRepayWorkOrderBo();
        offlineRepayWorkOrderBo.setStatus(status);
        if (StringUtils.isNotBlank(auditor)) {
            offlineRepayWorkOrderBo.setAuditor(auditor);
        }
        offlineRepayWorkOrderBo.setWorkOrderNo(workOrderNo);
        offlineRepayWorkOrderBo.setAuditDate(new Date());
        if (StringUtils.isNotBlank(rejectReason)) {
            offlineRepayWorkOrderBo.setRejectReason(rejectReason);
        }
        offlineRepayWorkOrderService.updateWorkOrderByWorkOrderNo(offlineRepayWorkOrderBo);
    }

    private void checkPlanStatuses(List<StagePlanStatusEnum> planStatuses) {
        if (planStatuses.contains(StagePlanStatusEnum.PAY_OFF)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    "该批次分期计划中包含已经「结清」的分期计划，不允许通过审核，请进行踢退");
        }

        if (planStatuses.contains(StagePlanStatusEnum.LENDING)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    "该批次分期计划中包含没有锁分期的的分期计划，不允许通过审核，请进行踢退");
        }

        // 校验核销订单
        for (StagePlanStatusEnum stagePlanStatus : planStatuses) {
            stageService.checkDeductStagePlanStatus(stagePlanStatus.toString());
        }
    }

    /**
     * 踢退工单
     *
     * @param req
     */
//    public void rejectWorkOrder(WorkOrderReq req) {
//        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(req.getWorkOrderNo());
//
//        if (Objects.isNull(workOrder) ||
//                !ALLOW_APPROVE_STATUSES.contains(workOrder.getStatus())) {
//            return;
//        }
//
//        RejectTaskReq.CommentVo commentVo = new RejectTaskReq.CommentVo();
//        commentVo.setContent(req.getRejectReason());
//        commentVo.setCreateTime(new Date());
//        commentVo.setType("REJECT");
//        List<RejectTaskReq.CommentVo> commentList = Lists.newArrayList();
//        commentList.add(commentVo);
//
//        RejectTaskReq rejectTaskReq = RejectTaskReq.builder()
//                .businessType(WorkOrderTypeEnum.OFFLINE_REPAY.toString())
//                .orderNo(req.getWorkOrderNo())
//                .taskId(req.getTaskId())
//                .commentList(commentList)
//                .starter(req.getAuditor())
//                .build();
//        DealWithTaskBo dealWithTaskBo = null;
//        String message = null;
//        try {
//            dealWithTaskBo = delegatorBuildService.rejectTask(rejectTaskReq);
//        } catch (Exception e) {
//            log.error("工单系统踢退工单异常:{}", JSONObject.toJSON(req), e);
//            message = e.getMessage();
//            if (isHandled(message)) {
//                throw new CjjClientException(12001, "该工单已被处理");
//            }
//        }
//
//        if (Objects.isNull(dealWithTaskBo) || !isExecutionSuccess(dealWithTaskBo.getCode())) {
////            loanRpcService.cancelRepayPlans(req.getWorkOrderNo());
////            // 恢复溢缴款置灰状态
////            resetOverFlowPaymentStatus(null, req.getWorkOrderNo());
//            throwFlowEngineError(Objects.isNull(dealWithTaskBo) ? message : dealWithTaskBo.getMessage());
//        } else {
//            updateWorkOrderStatus(req.getWorkOrderNo(), req.getAuditor(), WorkOrderStatusEnum.REJECTED, req.getRejectReason());
//        }
//    }

    /**
     * 关闭工单
     *
     * @param req
     */
//    public void close(WorkOrderReq req) {
//
//        String workOrderNo = req.getWorkOrderNo();
//        String taskId = req.getTaskId();
//        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);
//
//        if (Objects.isNull(workOrder) || ObjectUtils.notEqual(WorkOrderStatusEnum.REJECTED.toString(), workOrder.getStatus())) {
//            log.warn("不存在工单，或者工单状态不为 REJECTED, {}", workOrderNo);
//            return;
//        }
//
//        updateWorkOrderStatus(workOrderNo, StringUtils.EMPTY, WorkOrderStatusEnum.CLOSED, StringUtils.EMPTY);
//
//        CloseTaskReq closeTaskReq = CloseTaskReq.builder()
//                .orderNo(workOrderNo)
//                .taskId(taskId)
//                .operator(workOrder.getOperator())
//                .businessType(WorkOrderTypeEnum.OFFLINE_REPAY.toString())
//                .build();
//        try {
//            delegatorBuildService.closeTask(closeTaskReq);
//
//        } catch (Exception e) {
//            log.error("工单系统关闭工单异常:{}", JSONObject.toJSONString(workOrder), e);
//            updateWorkOrderStatus(workOrderNo, StringUtils.EMPTY, WorkOrderStatusEnum.valueOf(workOrder.getStatus()), StringUtils.EMPTY);
//        } finally {
//            loanRpcService.cancelRepayPlans(workOrderNo);
//            // 恢复溢缴款置灰状态
//            resetOverFlowPaymentStatus(null, workOrderNo);
//        }
//    }

    /**
     * 接受工单系统消息，获知工单状态
     *
     * @param workOrderNo
     */
    @Transactional(transactionManager = "transactionManager0")
    public void onReceiveWorkOrderApprovedMsg(String workOrderNo) {
        // 验证批扣黑暗期在loan做
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByWorkOrderNo(workOrderNo);

        if (isWorkOrderNotExists(workOrderNo, workOrder)) {
            log.info("该消息不在当前系统accountingoperation处理及入账，workOrderNo:{}", workOrderNo);
            return;
        }

        String[] stagePlanArray = getStagePlanArray(workOrderNo, workOrder.getStagePlanNos());

        List<OfflineStagePlanResp> offlineStagePlanResps = loanRpcService.getStagePlan(stagePlanArray, false);

        // checkRepayAmountEnough(offlineStagePlanResps, workOrder);

        checkPlanAheadRepay(offlineStagePlanResps);

        pipelineTaskFactory.newPipelineTask(workOrderNo, PipelineTaskEnum.OFFLINE_REPAY_WORK_ORDER.toString(), offlineRepayWorkOrderProcess, workOrderNo);
    }

    public static boolean isExecutionSuccess(Integer code) {
        return code == 0;
    }

    /**
     * 单个图片上传
     * 返回图片上传后的S3地址
     *
     * @param multipartFile
     * @return
     */
    public String singleUploadFile(MultipartFile multipartFile) {
        String originalFilename = multipartFile.getOriginalFilename();
        String timeStr = DateTransUtil.localDateTimeToString(DateTransUtil.dateToLocalDateTime(new Date()), FORMAT_TIME_STR);
        try {
            boolean uploadFlag = s3Service.uploadFile(bucketName, FOLDER_NAME, RECEIPT_HANDLE + timeStr, multipartFile.getInputStream(), null);
            if (uploadFlag) {
                return FOLDER_NAME + "/" + RECEIPT_HANDLE + timeStr;
            } else {
                return "文件上传失败!";
            }
        } catch (IOException e) {
            log.warn("文件上传失败:{}", originalFilename);
            throw new CjjClientException(12001, "文件上传失败，文件名为");
        }
    }

    /**
     * 下载图片
     *
     * @param path
     * @param response
     * @throws IOException
     */
    public void getImages(String path, HttpServletResponse response) throws IOException {
        InputStream input = null;
        try {
            // 设置响应的类型格式为图片格式
            response.setContentType("image/jpeg");
            // 禁止图像缓存。
            response.setHeader("Pragma", "no-cache");
            response.setHeader("Cache-Control", "no-cache");
            response.setDateHeader("Expires", 0);
            input = s3Service.downloadFile(bucketName, path);
            IOUtils.copy(input, response.getOutputStream());
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.FILE_NOT_EXIST_CODE, ErrorResponseConstants.FILE_NOT_EXIST_MSG);
        } finally {
            if (null != input) {
                input.close();
            }
        }
    }

    public EnterAmountLogResp getEnterAmountLog(String workOrderNo, String bankSerial) {
        EnterAmountLogResp enterAmountLogResp = new EnterAmountLogResp();
        if (StringUtils.isBlank(workOrderNo)) {
            return null;
        }
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderService.queryRecord(workOrderNo, WorkOrderStatusEnum.FINISHED.name());
        SimpleDateFormat sf1 = new SimpleDateFormat(FORMAT_TIME_STR3);
        SimpleDateFormat sf2 = new SimpleDateFormat(FORMAT_TIME_STR2);
        if (Objects.isNull(offlineRepayWorkOrderWithBLOBs)) {
            // 冲销工单号+流水号
            List<ChargeOffTransLog> chargeOffTransLogs = chargeOffTransLogService.getChargeOffLogsWithBankSerial(workOrderNo, bankSerial);
            if (CollectionUtils.isEmpty(chargeOffTransLogs)) {
                return null;
            }
            List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = workOrderRepayReverseRepository.selectRecordByWorkOrderNo(workOrderNo);
            if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
                return null;
            }
            WorkOrderRepayReverseWithBLOBs repayReverseTable = workOrderRepayReverseWithBLOBs.get(0);

            enterAmountLogResp.setEnterAmountTime(sf1.format(repayReverseTable.getUpdatedAt()));
            enterAmountLogResp.setWorkOrderNo(workOrderNo);
            enterAmountLogResp.setStatus(repayReverseTable.getStatus());

            enterAmountLogResp.setStartWorkOrderDate(sf2.format(repayReverseTable.getOperateDate()));
            enterAmountLogResp.setStartWorkOrderId(repayReverseTable.getOperator());
            enterAmountLogResp.setEnterAmount(chargeOffTransLogs.stream().mapToInt(ChargeOffTransLog::getAmount).sum());

        } else {
            enterAmountLogResp.setEnterAmount(offlineRepayWorkOrderWithBLOBs.getRepayAmount());
            enterAmountLogResp.setEnterAmountTime(sf1.format(offlineRepayWorkOrderWithBLOBs.getUpdatedAt()));
            enterAmountLogResp.setWorkOrderNo(offlineRepayWorkOrderWithBLOBs.getWorkOrderNo());
            enterAmountLogResp.setStatus(offlineRepayWorkOrderWithBLOBs.getStatus());

            enterAmountLogResp.setStartWorkOrderDate(sf2.format(offlineRepayWorkOrderWithBLOBs.getOperateDate()));
            enterAmountLogResp.setStartWorkOrderId(offlineRepayWorkOrderWithBLOBs.getOperator());
        }
        enterAmountLogResp.setDeptInfo("");
        enterAmountLogResp.setRemark("");
        return enterAmountLogResp;
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void onReceiveExpiredMessage(String workOrderNo) {
        try {
            int i = offlineRepayWorkOrderService.updateStatus(workOrderNo, SOURCE_STATUS1, TARGET_STATUS);
            int j = offlineRepayPlanDeductStatusService.updateStatus(workOrderNo, SOURCE_STATUS2, TARGET_STATUS);
            if (i == 0 || j == 0) {
                log.info("工单信息已被关闭处理");
                return;
            }
            List<OfflineRepayWorkOrderWithBLOBs> records = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
            cancelRepayPlans(records);
            // 恢复溢缴款置灰状态
            resetOverFlowPaymentStatus(null, workOrderNo);
            pipelineInfoService.updateOverdueTask(workOrderNo);
            log.info("工单正常关闭:{}", workOrderNo);
        } catch (Exception e) {
            log.error("过期工单关闭异常，请查看详情：wordOrderNo,{}", workOrderNo, e);
            throw new CjjClientException(10012, "过期工单关闭异常", e.getMessage());
        }
    }

    /**
     * 新工单系统发起工单
     *
     * @param receiptHandleReq
     */
    public void startWorkOrder(ReceiptHandleReq receiptHandleReq, Map<String, OrdersInfo> ordersInfos) {
        // 先try分期,后校验
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.OFFLINE_REPAY);
        TryRepayPlansBo tryRepayPlansBo = setTryRepayPlansBo(workOrderNo, receiptHandleReq.getTargetPlanBo());
        workOrderCommonService.checkKuaiyuFee(tryRepayPlansBo.getKuaiyuFeeRepayBo());
        List<OrdersInfo> orderList = ordersInfos.values().stream().collect(Collectors.toList());
        // 所有发生的异常都必须cancel
        try {
            loanRpcService.tryRepayPlans(tryRepayPlansBo);
            // 校验挂账信息
            transInforValidate(receiptHandleReq);
            // 校验订单信息
            orderInfoValidate(orderList, receiptHandleReq);
            // 信托不支持部分还款
            partialRepayValidate(receiptHandleReq, orderList);
            // 校验还款金额是否正确
            validateDataTruth(receiptHandleReq, ordersInfos);

            List<StagePlanDto> stagePlanDtos = receiptHandleReq.getTargetPlanBo();

            CustomerResp customerResp = loanRpcService.getCustomerByUid(stagePlanDtos.get(0).getUid());

            CustomerDto customerDto = transferService.toCustomerDto(customerResp);

            newSaveWorkOrder(workOrderNo, customerDto, receiptHandleReq);
        } catch (Exception e) {
            // 所有异常都要cancel
            loanRpcService.cancelRepayPlans(workOrderNo);
            // 恢复溢缴款置灰状态
            resetOverFlowPaymentStatus(receiptHandleReq.getTransferList(), workOrderNo);
            updateWorkOrderStatus(workOrderNo, receiptHandleReq.getOperator(), WorkOrderStatusEnum.EXCEPTION, "发单校验失败");
            log.warn("分期，挂账流水均已释放");
            throw new CjjClientException(e);
        }
    }

    private KuaiyuFeeRepayBo transToKuaiyuFeeRepayBo(List<StagePlanDto> targetPlanBo) {
        KuaiyuFeeRepayBo kuaiyuFeeRepayBo = new KuaiyuFeeRepayBo();
        List<Integer> stageNos = targetPlanBo.stream().map(StagePlanDto::getStageNo).collect(Collectors.toList());
        kuaiyuFeeRepayBo.setStageNos(stageNos);
        kuaiyuFeeRepayBo.setUid(targetPlanBo.get(0).getUid());
        kuaiyuFeeRepayBo.setOrderNo(targetPlanBo.get(0).getOrderNo());
        return kuaiyuFeeRepayBo;
    }

    /**
     * 线下还款工单处理
     * @param callbackFlowplusReq       工单信息
     */
    public void callback(CallbackFlowplusReq callbackFlowplusReq) {
        String workOrderNo = callbackFlowplusReq.getWorkOrderNo();
        try {
            distributedLock.lock(Constants.OFFLINE_REPAY_LOCK_PRE + workOrderNo);
            String status = callbackFlowplusReq.getStatus();
            WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(status);
            List<OfflineRepayWorkOrderWithBLOBs> records = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
            checkWorkOrderExceptionStatus(workOrderNo, records);
            if (!pipelineInfoService.selectRecordEmptyBySerial(workOrderNo)) {
                log.info("该工单{}已存在与pipeline中，无须再次处理", workOrderNo);
                return;
            }
            switch (workOrderStatusEnum) {
                case SUCCESS:
                    updateWorkOrderStatus(workOrderNo, null, workOrderStatusEnum, null);
                    log.info("工单已成功结案，工单号:{}", workOrderNo);
                    // 如果RE与AO的解偶开关开打了，且审批通过，才发起treadorder还款
                    // 直接提交re
                    repayEngineSubmit(records.get(0));
                    // 流程处理
                    startAccountEntry(callbackFlowplusReq);
                    break;
                case EXPIRED:
                case REJECTED:
                    log.info("工单已非成功结案，工单号:{}", workOrderNo);
                    resetStatus(callbackFlowplusReq.getRejectReason(), callbackFlowplusReq.getOperator(), workOrderStatusEnum, workOrderNo);
                    break;
                default:
                    break;
            }
        } finally {
            distributedLock.unlock(Constants.OFFLINE_REPAY_LOCK_PRE + workOrderNo);
        }
    }

    private void repayEngineSubmit(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        try {
            log.info("工单审批流程通过，开始提交还款操作");
            boolean isEarlyRepay = false;
            Integer id = offlineRepayWorkOrderWithBLOBs.getId();
            String workOrderNo = offlineRepayWorkOrderWithBLOBs.getWorkOrderNo();
            String extendStr = offlineRepayWorkOrderWithBLOBs.getExtend();
            String redisKey = String.format(Constants.OFFLINE_REPAY_REQ_KEY, workOrderNo);

            // 获取第一提交时试算的应还金额
            List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrderNo);
            int amount = offlineRepayOrderInfoBos.stream().mapToInt(OfflineRepayOrderInfoBo::getAmount).sum();
            // 获取扩展参数
            OfflineRepayWorkOrderExtendBo offlineRepayWorkOrderExtendBo = JSON.parseObject(extendStr, OfflineRepayWorkOrderExtendBo.class);
            if (offlineRepayWorkOrderExtendBo != null) {
                isEarlyRepay = offlineRepayWorkOrderExtendBo.getIsEarlyRepay();
                log.info("isEarlyRepay = {}", isEarlyRepay);
            }
            // 从redis中获取请求参数
            ReceiptHandleReq receiptHandleReq = null;
            boolean exists = cacheService.exists(redisKey);
            if (exists) {
                String receiptHandleReqStr = cacheService.get(redisKey);
                receiptHandleReq = JSON.parseObject(receiptHandleReqStr, ReceiptHandleReq.class);
            } else {
                log.warn("key = {}, 查询redis不存在", redisKey);
                throw new CjjClientException(9999, "调用tradeOrder发起线下还款处理异常：redisKey不存在");
            }

            // 不存在的分期会剔除掉
            Map<String, OrdersInfo> ordersInfos = orderInfos(receiptHandleReq);
            List<OrdersInfo> orderList = new ArrayList<>(ordersInfos.values());
            // 根据挂帐金额试算各个分期实还金额
            RepayTrialResp offlineRepayTrialResp = newTrialService.submitRepayTrial(orderList.get(0).getUid(),
                    orderList,
                    receiptHandleReq.getSumTransAmount());
            // 两次试算结果比较
            Checker.checkAndThrowException(amount != offlineRepayTrialResp.getRepayAmount(), "2次试算结果不一致，分期发生了变化");
            log.info("线下还款提交时试算的分期结果 {} ", JsonUtil.toJSONString(offlineRepayTrialResp.getPlanRepayTrialList()));
            buildRepayOrderInfo(ordersInfos, offlineRepayTrialResp, receiptHandleReq);
            // 组装请求参数
            RepayApplySubmitReq submitReq = submitRepay(receiptHandleReq, offlineRepayTrialResp, workOrderNo);
            log.info("Trade submit {} size={}", workOrderNo, CollectionUtils.size(receiptHandleReq.getOfflineRepayOrderInfoTotalBos()));
            // 提交repayengine
            RepayApplySubmitResp submitResp = repayFeignClientProxy.repayApply(submitReq);
            log.info("Trade submit {} result{}", workOrderNo, submitResp);
            // 校验返回结果
            reserveService.checkRepayApplySubmitResp(submitResp);
            // 重新更新extend
            OfflineRepayWorkOrderExtendBo extendBo = buildExtend(submitResp, isEarlyRepay);
            String extend = JSON.toJSONString(extendBo);
            offlineRepayWorkOrderService.updateExtendById(id, extend);
            // 删除请求参数缓存
            cacheService.delete(redisKey);
        } catch (Exception e) {
            log.warn("线下还款工单，审批通过，处理RE还款异常", e);
            LogMonitorUtils.logMonitor(AoLogMonitorEnum.OLD_OFFLINE_REPAY_SUBMIT_RE_FAIL);
            throw new CjjClientException(9999, "线下还款工单，审批通过，处理RE还款异常");
        }
    }

    /**
     * 订单制-组装RE请求参数对象
     *
     * @param receiptHandleReq
     * @param repayTrialResp
     * @param workOrderNo
     * @return
     */
    private RepayApplySubmitReq submitRepay(ReceiptHandleReq receiptHandleReq, RepayTrialResp repayTrialResp, String workOrderNo) {
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayTrialResp.StageRepayTrial stageRepayTrial : repayTrialResp.getPlanRepayTrialList()) {
            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.AO_OFFLINE_PAY);
            // 分期试算金额
            Integer amount = stageRepayTrial.getPlanRepayAmount();
            stagePlanItem.setAmount(amount);
            stagePlanItem.setStageOrderNo(stageRepayTrial.getStageOrderNo());
            stagePlanItem.setOrderNo(stageRepayTrial.getStageOrderNo());
            stagePlanItem.setStagePlanNo(stageRepayTrial.getStagePlanNo());
            stagePlanItem.setStageNo(stageRepayTrial.getStageNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += Optional.ofNullable(amount).orElse(0);
        }

        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.AO_OFFLINE_PAY);
        payItem.setPayAmount(repayAmount);
        payItem.setPayInstrumentNo(workOrderNo);

        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        payItems.add(payItem);
        // 增加还款渠道channel和workOrderType
        Map<String, String> extentMap = new HashMap<>();
        extentMap.put("extRepayType", PaymentTypeEnum.OFFLINE.getBizName());
        // 线下还款短信场景码
        extentMap.put("sceneCode", Constants.OFF_AUT_REP);

        // 试算标识
        List<String> orders = repayTrialResp.getPlanRepayTrialList().stream()
                .map(RepayTrialResp.StageRepayTrial::getStageOrderNo).distinct().collect(Collectors.toList());
        TNQBillRespFeign tnqBillRespFeign = tnqBillClientProxy.findByBills(orders, RangeType.T);
        String trialMode = checkCommonService.getTrialMode(tnqBillRespFeign);
        extentMap.put(Constants.OFFLINE_APPLY_TRIAL_MODE, trialMode);

        RepayApplySubmitReq submitReq = RepayApplySubmitReq.builder()
                .uid(repayTrialResp.getUid())
                .bizSerial(workOrderNo)
                .requestSource(Constants.SYSTEMNAME)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.AO_OFFLINE)
                .repayAmount(repayAmount)
                .stagePlanItemList(stagePlanItems)
                .payItemList(payItems)
                .extInfoMap(extentMap)
                .build();
        List<OffLineRepayInfo> offLineRepayList = reserveService.createOffLineRepayInfos(receiptHandleReq, workOrderNo, stagePlanItems);
        submitReq.setOffLineRepayList(offLineRepayList);
        return submitReq;
    }

    private boolean getGraySwitch(String customerNo) {
        if (StringUtils.isEmpty(customerNo)) {
            return false;
        }
        String uid = personasFeignClientProxy.findCustomerByCustomerNo(customerNo).getUid();
        return overFlowPaymentService.getMatchChargeUpLogSwitch(uid);

    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void resetStatus(String rejectReason, String operator, WorkOrderStatusEnum workOrderStatusEnum, String workOrderNo) {
        List<OfflineRepayWorkOrderWithBLOBs> records = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
        String redisKey = String.format(Constants.OFFLINE_REPAY_REQ_KEY, workOrderNo);
        if (records.isEmpty()) {
            log.warn("工单记录不存在");
        } else {
            if (!Constants.NOT_FINISHED_OFFLINE_WORK_ORDER_STATUS.contains(records.get(0).getStatus())) {
                throw new CjjClientException(12001, "工单处于终态");
            }
        }
        // 如果是老的线下还款工单，因为先等工单审批通过后才去调用RE还款锁单
        if (!cacheService.exists(redisKey)) {
            log.info("redisKey = {}, 不存在，调用loancore解锁还款分期", redisKey);
            // 解锁还款分期
            cancelRepayPlans(records);
        }
        updateWorkOrderStatus(workOrderNo, operator, workOrderStatusEnum, rejectReason);
        updateOfflineRepayDeductStatus(workOrderNo, workOrderStatusEnum);
        // 恢复溢缴款置灰状态
        resetOverFlowPaymentStatus(null, workOrderNo);
        pipelineInfoService.updateOverdueTask(workOrderNo);
        log.info("重置工单状态成功,工单号:{}", workOrderNo);
        deletePostLoanQueryCache(workOrderNo);
        cacheService.delete(redisKey);
    }

    public void deletePostLoanQueryCache(String workOrderNo) {
        try {
            List<OfflineRepayOrderInfo> offlineRepayOrderInfos = offlineRepayOrderInfoService.selectByWorkOrderNos(Collections.singletonList(workOrderNo));
            OfflineRepayOrderInfo offlineRepayOrderInfo = offlineRepayOrderInfos.get(0);
            String uid = offlineRepayOrderInfo.getUid();
            postLoanService.deletePostLoanQueryCache(Collections.singletonList(uid));
        } catch (Exception e) {
            log.warn("销账后清除贷后金额查询缓存异常！{}", workOrderNo);
        }
    }

    /**
     * 老流程需要调用loan
     * @param records
     */
    private void cancelRepayPlans(List<OfflineRepayWorkOrderWithBLOBs> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        OfflineRepayWorkOrderWithBLOBs order = records.get(0);
        if (!offlineRepayWorkOrderService.isCallREWorkOrder(order)) {
            // 还款分期解锁
            loanRpcService.cancelRepayPlans(order.getWorkOrderNo());
        }
    }

    private void updateOfflineRepayDeductStatus(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum) {
        offlineRepayPlanDeductStatusService.updateStatus(workOrderNo, SOURCE_STATUS2, workOrderStatusEnum.toString());
    }

    private static void checkWorkOrderExceptionStatus(String workOrderNo, List<OfflineRepayWorkOrderWithBLOBs> records) {
        if (CollectionUtils.isEmpty(records)) {
            throw new CjjClientException(12001, "请核对工单号信息");
        }
        if (!Constants.NOT_FINISHED_WORK_ORDER_STATUS.contains(records.get(0).getStatus())) {
            log.warn("工单已被处理，工单号：{}", workOrderNo);
            throw new CjjClientException(12001, "工单已被处理，请核对");
        }
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void resetStatusCharge(String rejectReason, String operator, WorkOrderStatusEnum workOrderStatusEnum, String workOrderNo) {
        List<OfflineRepayWorkOrderWithBLOBs> records = offlineRepayWorkOrderService.getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(workOrderNo);
        if (records.isEmpty()) {
            log.warn("工单记录不存在");
        } else {
            if (!Constants.NOT_FINISHED_OFFLINE_WORK_ORDER_STATUS.contains(records.get(0).getStatus())) {
                throw new CjjClientException(12001, "工单处于终态");
            }
        }
        updateWorkOrderStatus(workOrderNo, operator, workOrderStatusEnum, rejectReason);
        updateOfflineRepayDeductStatus(workOrderNo, workOrderStatusEnum);
        // 恢复溢缴款置灰状态
        resetOverFlowPaymentStatus(null, workOrderNo);
        log.info("重置工单状态成功,工单号:{}", workOrderNo);
    }

    public void startAccountEntry(CallbackFlowplusReq callbackFlowplusReq) {
        pipelineTaskFactory.newPipelineTask(callbackFlowplusReq.getWorkOrderNo(), PipelineTaskEnum.OFFLINE_REPAY_WORK_ORDER.toString(), offlineRepayWorkOrderProcess, callbackFlowplusReq.getWorkOrderNo());

    }

    /**
     * 走新匹配流程
     * @param workOrderNo workOrderNo
     * @return boolean
     */
    public boolean getNewMatchChargeUpLogSwitch(String workOrderNo) {
        List<OfflineRepayChargeRelation> offlineRepayChargeRelation = offlineRepayChargeRelationRepository.findAllByWorkOrder(workOrderNo, null);
        return CollectionUtil.isNotEmpty(offlineRepayChargeRelation);
    }

    public void onReceiveFlowplusMessage(FlowplusWorkOrderMsg flowplusWorkOrderMsg) {
        CallbackFlowplusReq req = workOrderCommonService.transToCallbackFlowplusReq(flowplusWorkOrderMsg);
        callback(req);
    }

    public void newApproveWorkOrder(WorkOrderReq req) {
        offlineRepayApproveCheck(req);
        String taskId = req.getTaskId();
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "yes");
        try {
            flowplusRpcService.completeTask(taskId, variables);
        } catch (HttpClientException e) {
            Map map = JSONObject.parseObject(e.getErrorBody(), Map.class);
            String message = map.get("message").toString();
            if ("操作失败，该任务已被处理".equals(message)) {
                throw new CjjClientException(12001, "该工单已被处理,工单号");
            } else {
                log.warn("工单系统审核异常，工单号：{}", req.getWorkOrderNo(), e);
                throw new CjjClientException(12001, "工单系统审核异常,请稍后重试");
            }
        } catch (Exception e) {
            log.warn("工单系统审核异常，工单号：{}", req.getWorkOrderNo(), e);
            throw new CjjClientException(12001, "工单系统审核异常,请稍后重试");
        }

        offlineRepayWorkOrderService.updateAuditorByWorkOrderNo(req.getWorkOrderNo(), ParameterThreadLocal.getName());

    }

    public void offlineRepayApproveCheck(WorkOrderReq req) {
        String auditor = ParameterThreadLocal.getName();
        // 用的是任务号taskNo
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByTaskNo(req.getWorkOrderNo());
        if (Objects.isNull(workOrder) || !ALLOW_APPROVE_STATUSES.contains(workOrder.getStatus())) {
            throw new CjjClientException(12001, "该工单异常，不应审核，请踢退！");
        }
        offlineRepayWorkOrderCheck(workOrder, auditor);
    }

    private void offlineRepayWorkOrderCheck(OfflineRepayWorkOrder workOrder, String auditor) {
        if (new DateTime(workOrder.getCreatedAt()).getDayOfYear() != new DateTime().getDayOfYear()) {
            throw new CjjClientException(ErrorResponseConstants.WORK_ORDER_OVER_DUE_CODE, ErrorResponseConstants.WORK_ORDER_OVER_DUE_MSG);
        }
        Boolean orderWaySwitch = configs.getApprovedQueryOrderWaySwitch();
        // 因AO与RE解偶改造，将提交RE后置到BPM审批通过，所以在bpm审批校验时，需要跳过锁分期校验
        String redisKey = String.format(Constants.OFFLINE_REPAY_REQ_KEY, workOrder.getWorkOrderNo());
        boolean exists = cacheService.exists(redisKey);

        if (orderWaySwitch) {
            List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrder.getWorkOrderNo());
            if (CollectionUtils.isEmpty(offlineRepayOrderInfoBos)) {
                throw new CjjClientException(12001, "根据工单号找不到对应的分期信息");
            }
            List<String> orders = offlineRepayOrderInfoBos.stream().map(OfflineRepayOrderInfoBo::getOrderNo).distinct().collect(Collectors.toList());
            TNQBillRespFeign coreOrderInfos = loanRpcService.getLoanCoreOrderInfos(orders, "T");
            Map<String, Map<String, LoanTermNewItemFeign>> planMap = coreOrderInfos.getLoanList().stream().collect(Collectors
                    .toMap(LoanInfoNewItemFeign::getBillNo, v -> v.getTermList().stream()
                            .collect(Collectors.toMap(LoanTermNewItemFeign::getTermId, Function.identity()))));
            Map<String, String> numMap = offlineRepayOrderInfoBos.stream().collect(Collectors.toMap(OfflineRepayOrderInfoBo::getStagePlanNo, OfflineRepayOrderInfoBo::getOrderNo));
            numMap.forEach((k, v) -> {
                LoanTermNewItemFeign loanTermNewItemFeign = planMap.get(v).get(k);
                String status = OrderStatusConverter.termStatus2StagePlanStatus(loanTermNewItemFeign);
                if (StagePlanStatusEnum.PAY_OFF.name().equals(status)) {
                    throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                            "该批次分期计划中包含已经「结清」的分期计划，不允许通过审核，请进行踢退");
                }
                if (!"Y".equals(loanTermNewItemFeign.getPayFlag()) && !exists) {
                    throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                            "该批次分期计划中包含没有锁分期的的分期计划，不允许通过审核，请进行踢退");
                }
                stageService.checkDeductStagePlanStatus(status);
            });
        } else {
            String[] stagePlanArray = getStagePlanArray(workOrder.getWorkOrderNo(), workOrder.getStagePlanNos());
            List<OfflineStagePlanResp> offlineStagePlanResps = loanRpcService.getStagePlan(stagePlanArray, false);

            Preconditions.checkArgument(offlineStagePlanResps.size() > 0, "审核工单的分期不存在");

            offlineStagePlanResps.sort(comparing(OfflineStagePlanResp::getRepaymentDate));

            List<StagePlanStatusEnum> statusEnumList = offlineStagePlanResps.stream().map(offlineStagePlanResp -> StagePlanStatusEnum.valueOf(offlineStagePlanResp.getStatus())).collect(Collectors.toList());

            checkPlanStatuses(statusEnumList);

            // checkRepayAmountEnough(offlineStagePlanResps, workOrder);

            checkPlanAheadRepay(offlineStagePlanResps);
        }
    }

    public void newRejectWorkOrder(WorkOrderReq req) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "no");
        variables.put("rejectReason", req.getRejectReason());
        // 用的是任务号
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByTaskNo(req.getWorkOrderNo());
        if (Objects.isNull(workOrder)) {
            // AO与工单系统同步状态使用。
            flowplusRpcService.rejectWorkOrder(req.getTaskId(), variables);
            log.info("AO与工单系统踢退同步状态成功，请核对");
            return;
        }
        try {
            flowplusRpcService.rejectWorkOrder(req.getTaskId(), variables);
        } catch (Exception e) {
            log.warn("踢退异常，工单号:{}", workOrder.getWorkOrderNo());
            throw new CjjClientException(12001, "踢退工单异常，请稍后重试");
        }
        OfflineRepayWorkOrderBo bo = new OfflineRepayWorkOrderBo();
        bo.setWorkOrderNo(workOrder.getWorkOrderNo());
        bo.setRejectReason(req.getRejectReason());
        offlineRepayWorkOrderService.updateWorkOrderByWorkOrderNo(bo);
    }

    /**
     * 新老工单选择
     *
     * @param req 发单参数
     */
    public void routeStartWorkOrderChoice(ReceiptHandleReq req) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(req.getTargetPlanBo()), "线下还款分期订单不能为空！");
        Map<String, OrdersInfo> ordersInfos = orderInfos(req);
        checkOffline(req, ordersInfos);
        newStartWorkOrder(req, ordersInfos, false);
    }


    /**
     * 单笔提前结清,符合灰度的订单走新逻辑.
     */
    public boolean offlineRepayGray(ReceiptHandleReq req, Map<String, OrdersInfo> ordersInfos) {
        // 灰度总开关
        if (!configs.getOfflineRepayConfig().isOpenEarlyPay()) {
            log.info("Offline repay workOrderNo={} openEarlyPay={}", req.getWorkOrderNo(), configs.getOfflineRepayConfig().isOpenEarlyPay());
            return false;
        }
        List<String> earlyPayBanks = configs.getOfflineRepayConfig().getOpenEarlyPayBanks();
        // 资方开关
        if (CollectionUtils.isNotEmpty(earlyPayBanks)) {
            for (OrdersInfo info : ordersInfos.values()) {
                if (!earlyPayBanks.contains(info.getBank())) {
                    log.info("Offline repay workOrderNo={} not in bank gray", req.getWorkOrderNo());
                    return false;
                }
            }
        }
        // 提前结清
        boolean earlyOrCcicbank = earlyRepay(req, ordersInfos);
        log.info("Offline repay workOrderNo={} early={}", req.getWorkOrderNo(), earlyOrCcicbank);
        if (earlyOrCcicbank) {
            boolean inGray = inGray(req.getWorkOrderNo(), ordersInfos);
            log.info("Offline repay workOrderNo={} inGray={}", req.getWorkOrderNo(), inGray);
            if (inGray) {
                Checker.checkArgument(CollectionUtils.size(convertOrder(req)) <= 1, "不支持多笔试算");
                return true;
            }
        }
        return false;
    }


    private boolean inGray(String workOrder, Map<String, OrdersInfo> ordersInfos) {
        OfflineRepayGrayConfigBo configBo = configs.getOfflineRepayGrayConfigBo();
        if (MapUtils.isNotEmpty(configBo.getAssetBank())) {
            for (OrdersInfo info : ordersInfos.values()) {
                boolean earlyRepayEngineGray = earlyRepayEngineGray(configBo, info);
                log.info("Offline repay workOrderNo={} bank={} order={} earlyRepayEngineGray={}", workOrder, info.getBank(), info.getOrderNo(), earlyRepayEngineGray);
                if (earlyRepayEngineGray) {
                    // 需要通知资方 但是不满足提前结清的灰度
                    if (CollectionUtils.isNotEmpty(configs.getOfflineRepayNeedNoticeBanks())
                            && configs.getOfflineRepayNeedNoticeBanks().contains(info.getBank())
                            && CollectionUtils.isNotEmpty(configs.getOfflineRepayNeedNoticeBanksGray())
                            && !configs.getOfflineRepayNeedNoticeBanksGray().contains(info.getBank())) {
                        log.info("Offline repay workOrderNo={} bank={} order={} not in gray", workOrder, info.getBank(), info.getOrderNo());
                        return false;
                    }
                    return true;
                }
            }
        }
        return false;
    }

    private boolean earlyRepayEngineGray(OfflineRepayGrayConfigBo configBo, OrdersInfo info) {
        Map<String, List<String>> assetBank = configBo.getAssetBank();
        List<String> uids = configBo.getAssetBank().get(info.getBank());
        // 资方存在
        if (assetBank.containsKey(info.getBank())) {
            // uid没有配置（全量）
            if (CollectionUtils.isEmpty(uids)) {
                return true;
            }
            // uid配置了
            for (String uid : uids) {
                if (info.getUid().startsWith(uid)) {
                    return true;
                }
            }
        }
        return false;
    }


    private Set<String> convertOrder(ReceiptHandleReq req) {
        if (CollectionUtils.isEmpty(req.getTargetPlanBo())) {
            return Sets.newHashSet();
        }
        return req.getTargetPlanBo().stream().map(it -> it.getOrderNo()).collect(Collectors.toSet());
    }

    /***
     * 不存在的分期会剔除掉.
     */
    public Map<String, OrdersInfo> orderInfos(ReceiptHandleReq req) {
        Set<String> orders = req.getTargetPlanBo().stream().map(it -> it.getOrderNo()).collect(Collectors.toSet());
        StageOrdersReq ordersReq = new StageOrdersReq();
        ordersReq.setIncludePlan(true);
        ordersReq.setOrderNo(Lists.newArrayList(orders));
        StageOrdersResp ordersInfo = loanRpcService.getOrdersInfo(ordersReq);
        Checker.checkAndThrowException(ordersInfo == null || CollectionUtils.isEmpty(ordersInfo.getOrdersInfoList()), "订单信息不存在！");
        Checker.checkAndThrowException(ordersInfo.getOrdersInfoList().size() != orders.size(), "部分订单信息不存在！");
        Set<String> plans = req.getTargetPlanBo().stream().map(it -> it.getStagePlanNo()).collect(Collectors.toSet());
        ordersInfo.getOrdersInfoList().forEach(item -> item.getPlanInfoList().removeIf(it -> !plans.contains(it.getStagePlanNo())));
        return ordersInfo.getOrdersInfoList().stream().collect(Collectors.toMap(it -> it.getOrderNo(), Function.identity()));
    }

    /***
     *发起的订单包含最后一期且是LENDING状态，则是提前结清.
     */
    private boolean earlyRepay(ReceiptHandleReq req, Map<String, OrdersInfo> ordersInfo) {
        Map<String, List<StagePlanDto>> map = req.getTargetPlanBo().stream()
                .collect(Collectors.groupingBy(StagePlanDto::getOrderNo));
        for (String order : map.keySet()) {
            List<StagePlanDto> stagePlanDtos = map.get(order);
            StagePlanDto stagePlanDto = stagePlanDtos.stream().max(comparing(StagePlanDto::getStageNo)).get();
            if (ordersInfo.containsKey(order)) {
                OrdersInfo info = ordersInfo.get(order);
                OrdersInfo.PlanInfo planInfo = info.getPlanInfoList().stream().max(comparing(OrdersInfo.PlanInfo::getStageNo)).get();
                if (newTrialService.isEarlySettlementFlag(info) && newTrialService.isNewTrial(info.getUid(), info)
                        && planInfo.getLendStatus().equals(LoanStatusEnum.LENDING.name()) && stagePlanDto.getStagePlanNo().equals(planInfo.getStagePlanNo())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 新老工单选择
     *
     * @param req 审核工单参数
     */
    public void routeApproveWorkOrderChoice(WorkOrderReq req) {
        if (isOldWorkOrderFlag(req.getWorkOrderNo())) {
//            approveWorkOrder(req);

        } else {
            newApproveWorkOrder(req);

        }
    }

    /**
     * 新老工单选择
     *
     * @param req 踢退工单参数
     */
    public void routeRejectWorkOrderChoice(WorkOrderReq req) {
        if (isOldWorkOrderFlag(req.getWorkOrderNo())) {

//            rejectWorkOrder(req);
        } else {
            newRejectWorkOrder(req);
        }

    }

    private Boolean isOldWorkOrderFlag(String workOrderNo) {
        String str = workOrderNo.split("_")[0];
        return Constants.OFFLINE.equals(str);
    }

    private TradeSubmitReq buildTradeSubmitReq(ReceiptHandleReq receiptHandleReq, RepayTrialResp repayTrialResp, String workOrderNo) {
        List<StagePlanDto> targetPlanBo = receiptHandleReq.getTargetPlanBo();
        String uid = targetPlanBo.get(0).getUid();
        int repayAmount = 0;
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayTrialResp.StageRepayTrial stageRepayTrial : repayTrialResp.getPlanRepayTrialList()) {
            RepayApplySubmitReq.StagePlanItem stagePlanItem = new RepayApplySubmitReq.StagePlanItem();
            stagePlanItem.setPayType(PayType.AO_OFFLINE_PAY);
            // 分期试算金额
            Integer amount = stageRepayTrial.getPlanRepayAmount();
            stagePlanItem.setAmount(amount);
            stagePlanItem.setStageOrderNo(stageRepayTrial.getStageOrderNo());
            stagePlanItem.setOrderNo(stageRepayTrial.getStageOrderNo());
            stagePlanItem.setStagePlanNo(stageRepayTrial.getStagePlanNo());
            stagePlanItem.setStageNo(stageRepayTrial.getStageNo());
            stagePlanItems.add(stagePlanItem);
            repayAmount += Optional.ofNullable(amount).orElse(0);
        }
        RepayApplySubmitReq.PayItem payItem = new RepayApplySubmitReq.PayItem();
        payItem.setPayType(PayType.AO_OFFLINE_PAY);
        payItem.setPayAmount(repayAmount);
        payItem.setPayInstrumentNo(workOrderNo);

        List<RepayApplySubmitReq.PayItem> payItems = Lists.newArrayList();
        payItems.add(payItem);
        // 增加还款渠道channel和workOrderType
        Map<String, String> extentMap = new HashMap();
        extentMap.put("extRepayType", receiptHandleReq.getPaymentType());
        RepayApplySubmitReq repayApplySubmitReq = RepayApplySubmitReq.builder()
                .uid(uid)
                .bizSerial(workOrderNo)
                .requestSource(Constants.SYSTEMNAME)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayWay(RepayWay.AO_OFFLINE)
                .repayAmount(repayAmount)
                .stagePlanItemList(stagePlanItems)
                .payItemList(payItems)
                .extInfoMap(extentMap)
                .build();
        TradeSubmitReq tradeSubmitReq = new TradeSubmitReq();
        tradeSubmitReq.setUid(uid);
        tradeSubmitReq.setBizSerial(workOrderNo);
        tradeSubmitReq.setFrontBizNo(workOrderNo);
        tradeSubmitReq.setTradeBizType(TradeBizType.REPAY);
        tradeSubmitReq.setRequestSource(Constants.SYSTEMNAME);
        tradeSubmitReq.setTradeBizCode(TradeBizCode.REPAY_AO_OFFLINE);
        tradeSubmitReq.setAmount(repayAmount);
        tradeSubmitReq.setTradeInfo(JSONObject.toJSONString(repayApplySubmitReq));
        return tradeSubmitReq;
    }

    public void newStartWorkOrder(ReceiptHandleReq receiptHandleReq, Map<String, OrdersInfo> ordersInfos, Boolean isEarlyRepay) {
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.OFFLINE_REPAY);
        if (!receiptHandleReq.getPartialRepay()) {
            int sumOverflowAmt = receiptHandleReq.getTransferList().stream().mapToInt(it -> it.getOverFlowAmount()).sum();
            Checker.checkArgument(receiptHandleReq.getRepayPlanAmount() <= sumOverflowAmt, "溢缴款小于提前结清请核对");
        }
        List<OrdersInfo> orderList = ordersInfos.values().stream().collect(Collectors.toList());
        TryRepayPlansBo tryRepayPlansBo = setTryRepayPlansBo(workOrderNo, receiptHandleReq.getTargetPlanBo());
        workOrderCommonService.checkKuaiyuFee(tryRepayPlansBo.getKuaiyuFeeRepayBo());
        // 校验挂账信息
        transInforValidate(receiptHandleReq);
        orderInfoValidate(orderList, receiptHandleReq);
        // 信托不支持部分还款
        partialRepayValidate(receiptHandleReq, orderList);
        // 跳单提交
        searchSkipPlanError(receiptHandleReq.getTargetPlanBo());
        // 再次试算
        buildOfflineTrialAmount(workOrderNo, ordersInfos, receiptHandleReq);
        newTrialService.haiErBankCheck(orderList);
        // 根据挂帐金额试算各个分期实还金额
        RepayTrialResp offlineRepayTrialResp = newTrialService.submitRepayTrial(orderList.get(0).getUid(), orderList, receiptHandleReq.getSumTransAmount());
        log.info("线下还款提交时试算的分期结果 {} ", JsonUtil.toJSONString(offlineRepayTrialResp.getPlanRepayTrialList()));
        buildRepayOrderInfo(ordersInfos, offlineRepayTrialResp, receiptHandleReq);
        // 发起工单
        startCheckOrderInfo(receiptHandleReq, workOrderNo, null, isEarlyRepay);
        // 为了方便，将请求参数直接放到redis中，在审批通过后调用treadOrder会用到
        String redisKey = String.format(Constants.OFFLINE_REPAY_REQ_KEY, workOrderNo);
        cacheService.set(redisKey, JSON.toJSONString(receiptHandleReq), Constants.OFFLINE_REPAY_REQ_KEY_TTL, TimeUnit.HOURS);
    }

    private void buildRepayOrderInfo(Map<String, OrdersInfo> ordersInfos, RepayTrialResp offlineRepayTrialResp, ReceiptHandleReq receiptHandleReq) {
        List<OfflineRepayOrderInfoTotalBo> totalBos = receiptHandleReq.getOfflineRepayOrderInfoTotalBos();
        Map<String, RepayTrialResp.StageRepayTrial> trialMap = offlineRepayTrialResp.getPlanRepayTrialList().stream().collect(Collectors.toMap(RepayTrialResp.StageRepayTrial::getStagePlanNo, Function.identity()));
        OfflineRepayOrderInfoExtentBo extentBo = new OfflineRepayOrderInfoExtentBo();
        for (OfflineRepayOrderInfoTotalBo totalBo : totalBos) {
            RepayTrialResp.StageRepayTrial repayTrial = trialMap.get(totalBo.getStagePlanNo());
            totalBo.setAmount(repayTrial != null ? Optional.ofNullable(repayTrial.getPlanRepayAmount()).orElse(0) : 0);
            totalBo.setFee(repayTrial != null ? Optional.ofNullable(repayTrial.getFee()).orElse(0) : 0);
            totalBo.setPrincipal(repayTrial != null ? Optional.ofNullable(repayTrial.getPrincipal()).orElse(0) : 0);
            totalBo.setLateFee(repayTrial != null ? Optional.ofNullable(repayTrial.getLateFee()).orElse(0) : 0);
            totalBo.setWarrantyFee(repayTrial != null ? Optional.ofNullable(repayTrial.getWarrantyFee()).orElse(0) : 0);
            totalBo.setEarlySettleFee(repayTrial != null ? Optional.ofNullable(repayTrial.getEarlySettleFee()).orElse(0) : 0);
            totalBo.setInterest(repayTrial != null ? Optional.ofNullable(repayTrial.getInterest()).orElse(0) : 0);
            totalBo.setAmcFee(repayTrial != null ? Optional.ofNullable(repayTrial.getAmcFee()).orElse(0) : 0);
            OrdersInfo ordersInfo = ordersInfos.get(totalBo.getOrderNo());
            extentBo.setBusinessType(ordersInfo.getBusinessType());
            extentBo.setChannel(ordersInfo.getChannel());
            totalBo.setExtend(JSON.toJSONString(extentBo));
        }
    }

    private void checkSubmitResp(TradeSubmitResp tradeSubmitResp) {
        Checker.checkArgument(tradeSubmitResp != null, "tradeOrder返回为空，请稍后重试");
        Checker.checkArgument(tradeSubmitResp.getHandleStatus() != null, "tradeOrder返回状态为空，请稍后重试");
        Checker.checkArgument(NORMAL_STATUS.contains(tradeSubmitResp.getHandleStatus()),
                String.format("tradeOrder返回状态%s，请稍后重试", tradeSubmitResp.getHandleStatus()));
        Checker.checkArgument(StringUtils.isNotBlank(tradeSubmitResp.getSubmitTradeNo()), "tradeOrder返回订单号为空，请稍后重试");
        Checker.checkArgument(CollectionUtils.isNotEmpty(tradeSubmitResp.getExecutableTrades()), "tradeOrder调用结果为空，请稍后重试");
    }


    private void startCheckOrderInfo(ReceiptHandleReq receiptHandleReq,
                                     String workOrderNo,
                                     TradeSubmitResp tradeSubmitResp,
                                     Boolean isEarlyRepay) {
        try {
            List<StagePlanDto> stagePlanDtos = receiptHandleReq.getTargetPlanBo();
            CustomerResp customerResp = loanRpcService.getCustomerByUid(stagePlanDtos.get(0).getUid());
            CustomerDto customerDto = transferService.toCustomerDto(customerResp);
            // 创建工单
            newSaveWorkOrder(workOrderNo, customerDto, receiptHandleReq, tradeSubmitResp, isEarlyRepay);
            // 走审批流
            String needSupervisorApprove = receiptHandleReq.getPartialRepay() ? "yes" : "no";
            ProcessInstanceResp processInstanceResp;
            try {
                UserApplyInfoResp personasInfo = personasFeignClientProxy.findPersonasInfo(customerDto.getUid());
                processInstanceResp = flowplusRpcService.startProcess(workOrderNo, needSupervisorApprove, receiptHandleReq.getCertificateList(), personasInfo);
            } catch (Exception e) {
                log.warn(JSON.toJSONString(e));
                throw new CjjClientException(12001, String.format("调用线下还款工单系统出现异常，工单号%s", workOrderNo));
            }
            String taskNo;
            if (Objects.isNull(processInstanceResp) || StringUtils.isBlank(processInstanceResp.getOrderNo())) {
                throw new CjjClientException(12001, "工单系统没有返回值，请重新发单");
            } else {
                taskNo = processInstanceResp.getOrderNo();
                offlineRepayProxy.updateWorkOrderNo(taskNo, workOrderNo);
            }
            log.info("线下还款工单发单成功，工单号:{},任务号:{}", workOrderNo, taskNo);
        } catch (Exception e) {
            log.info("线下还款工单发单失败，工单号:" + workOrderNo, e);
            offlineRepayProxy.resetExceptionRecord("发单异常", receiptHandleReq.getOperator(),
                    WorkOrderStatusEnum.EXCEPTION, workOrderNo, receiptHandleReq.getTransferList());
            deletePostLoanQueryCache(workOrderNo);
            throw new CjjClientException(e);
        }
    }

    public void newSaveWorkOrder(String workOrderNo, CustomerDto customerDto, ReceiptHandleReq receiptHandleReq,
                                 TradeSubmitResp tradeSubmitResp, Boolean isEarlyRepay) throws Exception {
        // 对公账户在此设置
        OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = buildTransferInfo(receiptHandleReq);
        offlineRepayWorkOrderWithBLOBs.setWorkOrderNo(workOrderNo);
        // 对公账户在此取消
        offlineRepayWorkOrderWithBLOBs.setCollectionAccount(channelService.getCodeByBizName(receiptHandleReq.getCollectionAccount()));
        offlineRepayWorkOrderWithBLOBs.setCustomerNo(customerDto.getCustomerNo());
        offlineRepayWorkOrderWithBLOBs.setName(customerDto.getName());
        offlineRepayWorkOrderWithBLOBs.setRepayAmount(receiptHandleReq.getRepayPlanAmount());
        offlineRepayWorkOrderWithBLOBs.setBalanceAmount(receiptHandleReq.getSumTransAmount());
        offlineRepayWorkOrderWithBLOBs.setOperator(receiptHandleReq.getOperator());
        offlineRepayWorkOrderWithBLOBs.setOperateDate(new Date());
        offlineRepayWorkOrderWithBLOBs.setStatus(WorkOrderStatusEnum.PENDING.toString());
        offlineRepayWorkOrderWithBLOBs.setAdjust(receiptHandleReq.getAccountAdjust().toString());
        offlineRepayWorkOrderWithBLOBs.setRepayExplain(receiptHandleReq.getRepayExplain());
        OfflineRepayWorkOrderExtendBo extend = buildExtend(tradeSubmitResp, isEarlyRepay);
        offlineRepayWorkOrderWithBLOBs.setExtend(JSON.toJSONString(extend));
        List<String> stagePlanNos = transferService.toStagePlanNos(receiptHandleReq.getTargetPlanBo());
        log.info("Before {}", JSON.toJSONString(receiptHandleReq.getOfflineRepayOrderInfoTotalBos()));
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = transferService.toOfflineRepayOrderInfoBo(stagePlanNos,
                workOrderNo, receiptHandleReq.getOfflineRepayOrderInfoTotalBos());
        Checker.checkArgument(CollectionUtils.isNotEmpty(offlineRepayOrderInfoBos), "订单试算结果为空");
        log.info("After {}", JSON.toJSONString(offlineRepayOrderInfoBos));
        offlineRepayWorkOrderWithBLOBs.setCertificate(returnCertificateString(receiptHandleReq.getCertificateList()));

        if (determineWorkOrderExisted(workOrderNo)) {
            throw new CjjClientException(12001, "相同工单号已存在请核实");
        }
        offlineRepayProxy.initOfflineRepay(workOrderNo, stagePlanNos, offlineRepayWorkOrderWithBLOBs, offlineRepayOrderInfoBos);
    }

    private OfflineRepayWorkOrderExtendBo buildExtend(TradeSubmitResp tradeSubmitResp, Boolean isEarlyRepay) throws Exception {
        OfflineRepayWorkOrderExtendBo extendBo = new OfflineRepayWorkOrderExtendBo();
        if (tradeSubmitResp != null) {
            extendBo.setSubmitTradeNo(tradeSubmitResp.getSubmitTradeNo());
            List<ExecutableTradeDom> executableTrades = tradeSubmitResp.getExecutableTrades();
            extendBo.setReTransSerial(executableTrades.get(0).getBackendBizNo());
        }
        extendBo.setIsEarlyRepay(isEarlyRepay);
        return extendBo;
    }

    private OfflineRepayWorkOrderExtendBo buildExtend(RepayApplySubmitResp submitResp, Boolean isEarlyRepay) throws Exception {
        OfflineRepayWorkOrderExtendBo extendBo = new OfflineRepayWorkOrderExtendBo();
        if (submitResp != null) {
            extendBo.setSubmitTradeNo(submitResp.getRepayApplyNo());
            extendBo.setReTransSerial(submitResp.getRepayApplyNo());
        }
        extendBo.setIsEarlyRepay(isEarlyRepay);
        return extendBo;
    }

    public QueryDeductBillResp queryDeductBill(OfflineRepayWorkOrderWithBLOBs workOrder) {
        OfflineRepayWorkOrderExtendBo extendBo = JSON.parseObject(workOrder.getExtend(), OfflineRepayWorkOrderExtendBo.class);
        if (extendBo == null || StringUtils.isBlank(extendBo.getReTransSerial())) {
            log.warn("ReTransSerial is blank");
            return null;
        }
        QueryDeductBillReq billReq = new QueryDeductBillReq();
        billReq.setRepayApplyNo(extendBo.getReTransSerial());
        billReq.setPageNum(1);
        billReq.setPageSize(1000);
        log.info("Query deduct bill {} {}", workOrder.getWorkOrderNo(), extendBo.getReTransSerial());
        QueryDeductBillResp res = repayFeignClient.queryDeductBillForDataManage(billReq);
        log.info("Query deduct bill result {}", JSON.toJSONString(res));
        return res;
    }

    /**
     * 查询RE还款是否成功
     *
     * @param workOrder 工单
     * @param newMatchChargeUpLogSwitch 开关
     * @return 结果
     */
    public ReQueryEnum queryDeductBillBySuccess(OfflineRepayWorkOrderWithBLOBs workOrder, boolean newMatchChargeUpLogSwitch) {
        QueryDeductBillResp queryDeductBillResp = queryDeductBill(workOrder);

        if (!newMatchChargeUpLogSwitch) {
            return getReQueryEnumOld(workOrder, queryDeductBillResp);
        } else {
            return getReQueryEnumNew(workOrder, queryDeductBillResp);
        }

    }

    private ReQueryEnum getReQueryEnumNew(OfflineRepayWorkOrderWithBLOBs workOrder, QueryDeductBillResp queryDeductBillResp) {
        if (null == queryDeductBillResp || CollectionUtils.isEmpty(queryDeductBillResp.getDeductBillVoList())) {
            log.warn("workOrderNo:{},queryDeductBillResp is null ", workOrder.getWorkOrderNo());
            return ReQueryEnum.OTHER;
        }
        List<DeductBillVo> deductBillVoList = queryDeductBillResp.getDeductBillVoList();
        List<DeductStatus> statusList = deductBillVoList.stream().map(DeductBillVo::getDeductStatus).collect(Collectors.toList());
        List<DeductStatus> finalDeductStatusList = Arrays.asList(DeductStatus.RECORD_SUCCESS, DeductStatus.RECORD_FAILED, DeductStatus.ABORTED);
        boolean notAllFinish = statusList.stream().anyMatch(status -> !finalDeductStatusList.contains(status));
        if (notAllFinish) {
            log.info("workOrderNo:{},查询RE还款结果为【处理中】", workOrder.getWorkOrderNo());
            return ReQueryEnum.OTHER;
        }
        // 更新扣款流水表状态
        deductBillVoList.forEach(deductBillVo -> updateDeductStatus(deductBillVo, workOrder.getWorkOrderNo()));
        ReQueryEnum currentStatus;
        boolean repaySuccess = statusList.stream().anyMatch(DeductStatus.RECORD_SUCCESS::equals);
        if (repaySuccess) {
            log.info("workOrderNo:{},查询RE还款结果为【成功】", workOrder.getWorkOrderNo());
            currentStatus = ReQueryEnum.SUCCESS;
        } else {
            log.warn("workOrderNo:{},查询RE还款结果为【失败】", workOrder.getWorkOrderNo());
            currentStatus = ReQueryEnum.FAIL;
        }
        return currentStatus;

    }

    private void updateDeductStatus(DeductBillVo deductBillVo, String workOrderNo) {
        String deductBillNo = deductBillVo.getDeductBillNo();
        DeductStatus deductStatus = deductBillVo.getDeductStatus();
        RepayResultEnum repayResultEnum = convertDeductStatus(deductStatus);
        OfflineRepayChargeRelation offlineRepayChargeRelation = new OfflineRepayChargeRelation();
        offlineRepayChargeRelation.setStatus(repayResultEnum.name());
        offlineRepayChargeRelationRepository.updateRelationInfo(workOrderNo, deductBillNo, offlineRepayChargeRelation);
    }

    private RepayResultEnum convertDeductStatus(DeductStatus deductStatus) {
        switch (deductStatus) {
            case RECORD_SUCCESS:
                return RepayResultEnum.SUCCESS;
            case RECORD_FAILED:
                return RepayResultEnum.FAIL;
            case ABORTED:
                return RepayResultEnum.FAIL;
            default:
                return RepayResultEnum.PROCESSING;
        }
    }

    private ReQueryEnum getReQueryEnumOld(OfflineRepayWorkOrderWithBLOBs workOrder, QueryDeductBillResp queryDeductBillResp) {
        if (null == queryDeductBillResp || CollectionUtils.isEmpty(queryDeductBillResp.getDeductBillVoList())) {
            log.warn("workOrderNo:{},queryDeductBillResp is null ", workOrder.getWorkOrderNo());
            return ReQueryEnum.OTHER;
        }
        DeductBillVo deductBillVo = queryDeductBillResp.getDeductBillVoList().get(0);
        String status = deductBillVo.getDeductStatus().name();
        log.warn("workOrderNo:{},查询RE还款结果为 = {}", workOrder.getWorkOrderNo(), status);
        if (DeductStatus.RECORD_SUCCESS.name().equals(status)) {
            return ReQueryEnum.SUCCESS;
        }
        if (DeductStatus.RECORD_FAILED.name().equals(status)) {
            return ReQueryEnum.FAIL;
        }
        return ReQueryEnum.OTHER;
    }


    /**
     * 线下还款调用人工扣款试算
     *
     * @param offlineRepayTrialReq
     * @return
     */
    @Deprecated
    public OfflineRepayTrialResp getOfflineRepayTrial(OfflineRepayTrialReq offlineRepayTrialReq) {
        List<OfflineRepayTrialBo> souceBos = offlineRepayTrialReq.getOfflineRepayTrialBos();
        Checker.checkAndThrowException(CollectionUtils.isEmpty(souceBos), "订单信息为空，请核对订单信息！");
        ReceiptHandleReq receiptHandleReq = new ReceiptHandleReq();
        List<StagePlanDto> stagePlanDtos = souceBos.stream().map(v -> {
            StagePlanDto stagePlanDto = new StagePlanDto();
            BeanUtils.copyProperties(v, stagePlanDto);
            return stagePlanDto;
        }).collect(Collectors.toList());
        receiptHandleReq.setTargetPlanBo(stagePlanDtos);
        Map<String, OrdersInfo> ordersInfos = orderInfos(receiptHandleReq);
        List<String> bankList = ordersInfos.values().stream().map(OrdersInfo::getBank).collect(Collectors.toList());
        boolean isEarlySettle = earlyRepay(receiptHandleReq, ordersInfos);
        log.info("线下还款试算是否是提前结清：{}", isEarlySettle);
        if (isEarlySettle || bankList.contains(BankEnum.CCICBANK.name())) {
            Checker.checkArgument(CollectionUtils.size(convertOrder(receiptHandleReq)) <= 1, "提前结清不支持多订单同时还款");
        }
        boolean isCallRe = isCallRe(souceBos.get(0).getUid(), ordersInfos);
        log.info("线下还款试算是否在直接走re灰度={}", isCallRe);
        // 线下还款走re的新灰度
        if (isCallLoan(ordersInfos) || (!offlineRepayGray(receiptHandleReq, ordersInfos) && !isCallRe)) {
            log.info("getOfflineRepayTrial not in gray");
            return OfflineRepayTrialResp.builder().offlineRepayTrialBos(souceBos).build();
        }
        List<RepayTrialResp> repayTrialResps = Lists.newArrayList();
        Map<String, List<OfflineRepayTrialBo>> orderNoMap = souceBos.stream().collect(Collectors.groupingBy(OfflineRepayTrialBo::getOrderNo));

        orderNoMap.forEach((k, v) -> {
            List<String> stagePlanNos = v.stream().map(OfflineRepayTrialBo::getStagePlanNo).collect(Collectors.toList());
            String uid = v.get(0).getUid();
            StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(StageOrdersReq.builder()
                    .uid(uid)
                    .orderNo(Lists.newArrayList(k))
                    .includePlan(true)
                    .build());
            if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
                throw new CjjClientException(12001, String.format("订单信息为空%s", k));
            }
            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);

            ordersInfo.getPlanInfoList().removeIf(p -> !stagePlanNos.contains(p.getStagePlanNo()));
            RepayTrialResp repayTrialResp = newTrialService.repayTrial(uid, ordersInfo);
            if (!Objects.isNull(repayTrialResp)) {
                repayTrialResps.add(repayTrialResp);
            }
        });

        log.info("getOfflineRepayTrial repayTrialResps size={} ", repayTrialResps.size());
        if (CollectionUtils.isEmpty(repayTrialResps)) {
            return OfflineRepayTrialResp.builder().offlineRepayTrialBos(souceBos).build();
        }
        return buildOfflineRepayTrialResp(souceBos, repayTrialResps, isEarlySettle);
    }

    public boolean isCallLoan(Map<String, OrdersInfo> ordersInfos) {
        List<String> callLoanOrders = configs.getOfflineRepayCallLoanOrderGray();
        if (CollectionUtils.isNotEmpty(callLoanOrders)) {
            for (String orderNo : callLoanOrders) {
                if (ordersInfos.keySet().contains(orderNo)) {
                    log.info("是否在线下还款直接走loan订单灰度内:true");
                    return true;
                }
            }
        }
        log.info("是否在线下还款直接走loan订单灰度内:false");
        return false;
    }

    private boolean isCallRe(String uid, Map<String, OrdersInfo> ordersInfos) {
        List<String> offlineRepayCallReBanks = configs.getOfflineRepayCallReBanks();
        boolean isBankGray = false;
        for (OrdersInfo ordersInfo : ordersInfos.values()) {
            if (offlineRepayCallReBanks.contains(ordersInfo.getBank())) {
                isBankGray = true;
                break;
            }
        }
        log.info("该资方是否在直接走re灰度={}", isBankGray);
        return FunSwitchSmartGrayConfig.isSwitchOn(FunSwitchWithUidGrayConfigEnum.OFFLINE_REPAY_CALL_RE_GRAY_SWITCH,
                configs.getFunSwitchSmartGrayConfig(), uid) || isBankGray;
    }

    private OfflineRepayTrialResp buildOfflineRepayTrialResp(List<OfflineRepayTrialBo> sourceBos,
                                                             List<RepayTrialResp> repayTrialResps,
                                                             boolean isEarlySettle) {

        Map<String, OfflineRepayTrialBo> map = sourceBos.stream().collect(Collectors.toMap(OfflineRepayTrialBo::getStagePlanNo, Function.identity()));
        List<OfflineRepayTrialBo> targetBos = Lists.newArrayList();
        List<RepayTrialResp> result = Lists.newArrayList();
        // 过滤前端未选择分期
        for (RepayTrialResp repayTrialResp : repayTrialResps) {
            List<RepayTrialResp.StageRepayTrial> stageRepayTrials = repayTrialResp.getPlanRepayTrialList().stream().filter(
                    e -> map.get(e.getStagePlanNo()) != null
            ).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(stageRepayTrials)) {
                repayTrialResp.setPlanRepayTrialList(stageRepayTrials);
                result.add(repayTrialResp);
            }
        }
        result.forEach(v -> v.getPlanRepayTrialList().forEach(k -> {
            OfflineRepayTrialBo offlineRepayTrialBo = new OfflineRepayTrialBo();
            BeanUtils.copyProperties(k, offlineRepayTrialBo);
            if (isEarlySettle) {
                offlineRepayTrialBo.setEarlySettleFlag(true);
            }
            offlineRepayTrialBo.setLeftAmount(k.getPlanRepayAmount());
            offlineRepayTrialBo.setStagePlanNo(k.getStagePlanNo());
            offlineRepayTrialBo.setAmount(k.getPlanRepayAmount());
            OfflineRepayTrialBo item = map.get(k.getStagePlanNo());

            offlineRepayTrialBo.setStageNo(k.getStageNo());
            offlineRepayTrialBo.setUid(item.getUid());
            offlineRepayTrialBo.setRepaymentDate(item.getRepaymentDate());
            offlineRepayTrialBo.setBankName(item.getBankName());
            offlineRepayTrialBo.setOrderNo(item.getOrderNo());
            offlineRepayTrialBo.setStatus(item.getStatus());
            offlineRepayTrialBo.setNewTrialFlag(true);

            log.info("线下还款订单号{}试算后的金额{}", offlineRepayTrialBo.getStagePlanNo(), offlineRepayTrialBo.getLeftAmount());
            targetBos.add(offlineRepayTrialBo);
        }));


        List<String> trialStagePlanNos = targetBos.stream().map(OfflineRepayTrialBo::getStagePlanNo).collect(Collectors.toList());
        sourceBos.removeIf(v -> trialStagePlanNos.contains(v.getStagePlanNo()));
        sourceBos.addAll(targetBos);
        return OfflineRepayTrialResp.builder().offlineRepayTrialBos(sourceBos).build();
    }

    public void bpmWorkOrderApprove(OfflineBpmWorkOrderApproveReq bpmWorkOrderApproveReq) {
        log.info("执行线下还款bpm工单审批：{}", bpmWorkOrderApproveReq.getWorkOrderNo());
        // 用的是任务号taskNo
        OfflineRepayWorkOrder workOrder = offlineRepayWorkOrderService.selectByTaskNo(bpmWorkOrderApproveReq.getWorkOrderNo());
        if ("同意".equals(bpmWorkOrderApproveReq.getActionName())) {
            if (Objects.isNull(workOrder) || !ALLOW_APPROVE_STATUSES.contains(workOrder.getStatus())) {
                throw new CjjClientException(12001, "该工单异常，不应审核，请踢退！");
            }
            // 校验
            offlineRepayWorkOrderCheck(workOrder, ParameterThreadLocal.getUid());
        }
        Map<String, Object> offlineRepayCommonConfig = configs.getOfflineRepayCommonConfig();
        String uid = ParameterThreadLocal.getUid();
        Map<String, String> param = new HashMap<>();
        param.put("submitUid", uid); // 审批人（摩卡系统uuid和下面的p_u相同）
        param.put("processKey", offlineRepayCommonConfig.get("processKey").toString()); // processKey
        param.put("taskInstId", bpmWorkOrderApproveReq.getTaskInstId()); // 任务实例ID
        param.put("processInstId", bpmWorkOrderApproveReq.getProcessInstId()); // e流程实例ID
        param.put("actionName", bpmWorkOrderApproveReq.getActionName()); // 审核动作（默认为同意/不同意）
        param.put("commentMsg", bpmWorkOrderApproveReq.getCommentMsg()); // 审批意见/留言
        oaPlusFeignDelegator.completeTask(param);
        OfflineRepayWorkOrderBo bo = new OfflineRepayWorkOrderBo();
        bo.setWorkOrderNo(workOrder.getWorkOrderNo());
        bo.setAuditDate(new Date());
        bo.setAuditor(bpmWorkOrderApproveReq.getAuditor());
        if (!"同意".equals(bpmWorkOrderApproveReq.getActionName())) {
            bo.setRejectReason(bpmWorkOrderApproveReq.getCommentMsg());
        }
        offlineRepayWorkOrderService.updateWorkOrderByWorkOrderNo(bo);
    }

    public boolean shouldNotifyDocking(String workOrder) {
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrder);
        List<OfflineStagePlanResp> planResps = loanRpcService.getStagePlan(new String[]{offlineRepayOrderInfoBos.get(0).getStagePlanNo()}, false);
        return configs.getOfflineRepayNeedNoticeBanks().contains(planResps.get(0).getBank());
    }

    public void checkOffline(ReceiptHandleReq req, Map<String, OrdersInfo> orders) {
        List<StagePlanDto> stagePlanDtos = req.getTargetPlanBo();
        if (CollectionUtils.isEmpty(req.getTransferList())) {
            throw new CjjClientException(12001, "线下还款的挂帐不能为空！");
        }
        List<String> bankSerialList = req.getTransferList().stream().map(ChargeUpInfoBo::getBankSerial).distinct().collect(Collectors.toList());
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(bankSerialList);
        if (CollectionUtils.isEmpty(overFlowPayments)) {
            throw new CjjClientException(12002, "挂帐信息不匹配");
        }
        String uid = stagePlanDtos.get(0).getUid();
        CustomerResp customerByUid = loanRpcService.getCustomerByUid(uid);
        for (OverFlowPayment overFlowPayment : overFlowPayments) {
            if (CHANGE_GRAY_CHARGE_UP_STATUS.contains(overFlowPayment.getStatus())) {
                throw new CjjClientException(12003, "存在锁定的挂帐流水");
            }
            String paymentName = overFlowPayment.getPaymentName();
            if (!customerByUid.getName().equals(paymentName) && StringUtils.isEmpty(req.getRepayExplain())) {
                throw new CjjClientException(12002, "还款人的姓名和挂帐人的姓名不一致时,还款说明不能为空！");
            }
        }
        if (configs.getOfflineRepayCheckBusinessType()) {
            // 线下还款多订单根据businessType来check
            checkBusinessType(orders);
        }
        // 是否在调账中进行校验
        accountAdjustCheck(new ArrayList<>(orders.keySet()), stagePlanDtos);

        List<OrdersInfo> orderList = orders.values().stream().collect(Collectors.toList());
        RepayTrialResp trialResp = newTrialService.submitRepayTrial(uid, orderList, req.getSumTransAmount());
        int sum = orderList.stream().mapToInt(o -> o.getPlanInfoList().size()).sum();
        int different = sum - trialResp.getPlanRepayTrialList().size();
        Checker.checkAndThrowException(different > 0, String.format("已勾选还款计划中存在%d个分期未分配到还款金额，请重选后再提交！", different));

        OfflineRepayConfig offlineRepayConfig = configs.getOfflineRepayConfig();
        // 特殊资方校验
        checkByBank(orderList, offlineRepayConfig);
        List<OrdersInfo> checkOrders = CollectionUtils.isEmpty(offlineRepayConfig.getCheckSameWithOnlineBanks()) ? null
                : orderList.stream().filter(it -> offlineRepayConfig.getCheckSameWithOnlineBanks().contains(it.getBank())
        ).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(checkOrders)) {
            log.info("checkOffline no check");
            return;
        }
        List<RepayOrderVo> repayOrderVos = checkCommonService.partialRepaymentCheck(orders, req.getSumTransAmount(),
                offlineRepayConfig.getCheckSameWithOnlineBanks(), RepayWay.AO_OFFLINE);
        for (RepayOrderVo orderVo : repayOrderVos) {
            // 华夏特殊校验第一个对客还款日以前不支持提前结清
            if (offlineRepayConfig.getCheckUseDockingBanks().contains(orderVo.getBank())) {
                log.info("checkOffline docking check {} {}", orderVo.getOrderNo(), orderVo.getBank());
                OrdersInfo info = orders.get(orderVo.getOrderNo());
                boolean earlySettlementFlag = newTrialService.isEarlySettlementFlag(info);
                log.info("checkOffline docking check {} {}", orderVo.getOrderNo(), earlySettlementFlag);
                if (earlySettlementFlag) {
                    try {
                        if (CollectionUtils.isNotEmpty(offlineRepayConfig.getIgnoreCallRepayTrailList()) && offlineRepayConfig.getIgnoreCallRepayTrailList().contains(orderVo.getOrderNo())) {
                            return;
                        }
                        bankGatewayProxyService.preRepay(buildPreRepayReq(orderVo, orders, req));
                    } catch (Exception ex) {
                        throw new CjjClientException(12001, ex.getMessage(), ex);
                    }
                }
            }
        }
    }

    private void checkByBank(List<OrdersInfo> orderList, OfflineRepayConfig offlineRepayConfig) {
        orderList.forEach(ordersInfo -> {
            List<String> notAllowOffLineRepayBanks = offlineRepayConfig.getNotAllowOffLineRepayBanks();
            boolean allowApply = !CollectionUtils.isEmpty(notAllowOffLineRepayBanks) && !notAllowOffLineRepayBanks.contains(ordersInfo.getBank());
            CjjClientPreconditions.checkArgument(allowApply, String.format("订单：%s ，资方：%s 不允许发起线下还款工单",
                    ordersInfo.getOrderNo(), ordersInfo.getBank()));
        });
    }

    private void checkBusinessType(Map<String, OrdersInfo> orders) {
        Set<String> set = orders.values().stream().map(OrdersInfo::getBusinessType).collect(Collectors.toSet());
        if (set.size() > 1 && (set.contains(BusinessTypeEnum.HB_IMPREST.name()) || set.contains(BusinessTypeEnum.HUGE_LOAN.name()))) {
            throw new CjjClientException(12001, "不支持大额贷和备用金和其他类型这三者中的两者或多者订单混合还款！");
        }
    }

    public void accountAdjustCheck(List<String> orderNos, List<StagePlanDto> stagePlanDtos) {
        List<String> status = Arrays.asList(WorkOrderStatusEnum.PENDING.name(), WorkOrderStatusEnum.APPROVING.name(),
                WorkOrderStatusEnum.SUCCESS.name());
        List<AccountAdjustWorkOrder> tAccountAdjustWorkOrders = accountAdjustWorkOrderRepository
                .queryWorkOrderRecordByOrderNoAndStatus(orderNos, status);
        if (CollectionUtils.isNotEmpty(tAccountAdjustWorkOrders)) {
            AccountAdjustWorkOrder tAccountAdjustWorkOrder = tAccountAdjustWorkOrders.get(0);
            String orderNo = tAccountAdjustWorkOrder.getOrderNo();
            String workOrderNo = tAccountAdjustWorkOrder.getWorkOrderNo();
            log.warn("{}该订单正在调账中，不能进行线下还款！调账工单：{}", orderNo, workOrderNo);
            Checker.throwClientException(orderNo + "该订单正在调账中,不能进行线下还款！请稍后重试");
        }
        List<String> stagePlanNos = stagePlanDtos.stream().map(StagePlanDto::getStagePlanNo).collect(Collectors.toList());
        List<AccountAdjustTransLog> transLogs = accountAdjustTransLogRepository.queryRecordByStagePlanNos(stagePlanNos);
        List<AccountAdjustTransLog> collect = transLogs.stream().filter(v -> WorkOrderLockEnum.DOING.name()
                .equals(v.getStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            log.warn("{}分期正在调账中，不能进行线下还款！调账工单：{}", collect.get(0).getStagePlanNo());
            Checker.throwClientException(collect.get(0).getStagePlanNo() + "分期正在调账中,不能进行线下还款！请稍后重试");
        }
    }

    private PreRepayReq buildPreRepayReq(RepayOrderVo orderVo, Map<String, OrdersInfo> orders, ReceiptHandleReq req) {
        OrdersInfo ordersInfo = orders.get(orderVo.getOrderNo());
        Checker.checkArgument(ordersInfo != null, "订单信息不存在");
        List<String> planNoList = orderVo.getStagePlanVos().stream().map(StagePlanVo::getPlanNo).collect(Collectors.toList());
        List<OrdersInfo.PlanInfo> finalPlanInfo = ordersInfo.getPlanInfoList().stream().filter(item -> planNoList.contains(item.getStagePlanNo())).collect(Collectors.toList());
        CustomerResp customer = loanCustomerFeignClientProxy.getCustomerByUid(orderVo.getUid());
        Checker.checkArgument((customer != null && StringUtils.isNotBlank(customer.getDefaultDebitCard())), "客户默认卡信息不存在");
        String cardNo = queryDebitCardNo(customer.getDefaultDebitCard());
        Checker.checkArgument(StringUtils.isNotBlank(cardNo), "客户默认卡不存在卡系统");
        List<RepayReq.StagePlanBo> planBoList = new ArrayList<>();
        for (OrdersInfo.PlanInfo plan : finalPlanInfo) {
            planBoList.add(RepayReq.StagePlanBo.builder()
                    .fee(plan.getFee())
                    .interest(plan.getInterest())
                    .lateFee(plan.getLateFee())
                    .principal(plan.getPrincipal())
                    .stage(plan.getStageNo())
                    .totalStage(ordersInfo.getStage())
                    .stageOrderNo(orderVo.getOrderNo())
                    .totalAmount(plan.getAmount())
                    .build());
        }
        return PreRepayReq.builder()
                .bank(orderVo.getBank())
                .cardNo(cardNo)
                .repayTotal(req.getRepayPlanAmount())
                .repayTypeEnum(cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE)
                .stagePlans(planBoList)
                .uid(orderVo.getUid())
                .build();
    }

    private String queryDebitCardNo(String cardId) {
        CardBo cardBo = adFunctions.getCardsByCardId(cardId);
        return cardBo == null ? null : cardBo.getCardNo();
    }

    @Transactional(transactionManager = "transactionManager0")
    public void offlineRepaySupplementData(OfflineRepayWorkOrderWithBLOBs workOrder) {
        String workOrderNo = workOrder.getWorkOrderNo();
        offlineRepayPlanDeductStatusService.initializationRecordByWorkOrderNo(workOrderNo);
        QueryDeductBillResp billResp = queryDeductBill(workOrder);
        if (billResp == null) {
            log.info("从re查询的入账结果为空！！workOrderNo:{}", workOrderNo);
            throw new CjjClientException(21001, "从re查询的入账结果为空！！");
        }
        List<OfflineRepayOrderInfoBo> orderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrder.getWorkOrderNo());
        for (DeductBillVo billVo : billResp.getDeductBillVoList()) {
            List<RepayDetailBo.RepayDetailPlan> repayDetailList = billVo.getRepayDetailList();
            if (billVo.getDeductStatus() != DeductStatus.RECORD_SUCCESS || CollectionUtils.isEmpty(repayDetailList)) {
                log.info("查询的详情为空或入账状态不是入账成功！");
                throw new CjjClientException(21001, "从re获取入账结果状态异常！！");
            }
            repayDetailList.forEach(it -> {
                offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), it);
            });
            if (repayDetailList.size() < orderInfoBos.size()) {
                Set<String> planNos = repayDetailList.stream().map(it -> it.getStagePlanNo()).collect(Collectors.toSet());
                List<String> stagePlanNos = orderInfoBos.stream()
                        .filter(it -> AmountUtil.null2Zero(it.getAmount()) == 0 && !planNos.contains(it.getStagePlanNo()))
                        .map(it -> it.getStagePlanNo()).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stagePlanNos)) {
                    offlineRepayPlanDeductStatusService.updateDeductPlan(workOrder.getWorkOrderNo(), stagePlanNos);
                }
            }
        }
        updateWorkOrder(workOrder);
    }


    @Transactional(transactionManager = "transactionManager0")
    public void offlineRepaySupplementDataNew(OfflineRepayWorkOrderWithBLOBs workOrder) {
        String workOrderNo = workOrder.getWorkOrderNo();
        boolean grayFlag = offlineRepayService.getNewMatchChargeUpLogSwitch(workOrderNo);
        if (grayFlag) {
            // 只有RE查询了AO才能去查询RE，或者主动查询RE结果已经还款成功
            ReQueryEnum reQueryEnum = offlineRepayService.queryDeductBillBySuccess(workOrder, true);
            if (!ReQueryEnum.SUCCESS.matches(reQueryEnum)) {
                log.info("查询的详情为空或入账状态不是入账成功！");
                throw new CjjClientException(21001, "从re获取入账结果状态异常！！");
            }
        }
        log.info("IncomeProcess invoke new logic {}.", workOrderNo);
        if (!offlineRepayService.newRepayOfflineRepayWorkOrderPlans(workOrder, grayFlag)) {
            log.info("IncomeProcess invoke new logic retry {}  ", workOrderNo);
            // 没有入账成功则重试
            throw new CjjClientException(21001, "没有入账成功！！");
        }
    }

    public void updateWorkOrder(OfflineRepayWorkOrderWithBLOBs workOrder) {
        String workOrderNo = workOrder.getWorkOrderNo();
        int totalSize = countPlanDeductStatuses(workOrderNo, null);
        int finishedPlanDeductCount = countPlanDeductStatuses(workOrderNo, WorkOrderStatusEnum.FINISHED);
        int exceptionCount = countPlanDeductStatuses(workOrderNo, WorkOrderStatusEnum.EXCEPTION);
        int repaidCount = finishedPlanDeductCount + exceptionCount;
        OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        if (repaidCount == totalSize) {
            WorkOrderStatusEnum orderStatus = exceptionCount > 0 ? WorkOrderStatusEnum.EXCEPTION : WorkOrderStatusEnum.FINISHED;
            updateRecord.setStatus(orderStatus.toString());
        } else {
            updateRecord.setStatus(WorkOrderStatusEnum.EXCEPTION.toString());
        }
        updateRecord.setBalanceDate(workOrder.getAuditDate());
        updateRecord.setRejectReason("");
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    public GetPlanIncomeInfoResp getPlanIncomeInfo(GetPlanIncomeInfoReq planIncomeInfoReq) {
        JSONObject jsonObject = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        JSONObject shuHe = jsonObject.getJSONObject(Constants.SHUHE.toUpperCase());
        String workOrderNo = planIncomeInfoReq.getWorkOrderNo();
        List<TChargeOffDetail> chargeOffDetails = chargeOffDetailService.getChargeOffDetailByWorkOrderNo(workOrderNo);
        if (CollectionUtils.isEmpty(chargeOffDetails)) {
            log.warn("没有找到这个工单的订单的销帐信息！！{}", planIncomeInfoReq.getWorkOrderNo());
            return GetPlanIncomeInfoResp.builder().chargeUpRecordRepayInfos(new ArrayList<>()).build();
        }
        List<String> distinctPlanNo = chargeOffDetails.stream().map(TChargeOffDetail::getStagePlanNo).distinct().collect(Collectors.toList());
        List<StagePlanResp> stagePlanResps = new ArrayList<>();
        for (String planNo : distinctPlanNo) {
            StagePlanResp repayInfoStagePlan = loanOrderFeignClientProxy.getRepayInfoStagePlan(planNo);
            Checker.checkArgument(repayInfoStagePlan != null, "没有查询到分期信息！！");
            stagePlanResps.add(repayInfoStagePlan);
        }
        if (StringUtils.isNotBlank(planIncomeInfoReq.getOrderNo())) {
            Map<String, List<String>> collect = stagePlanResps.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo,
                    Collectors.mapping(StagePlanResp::getStagePlanNo, Collectors.toList())));
            List<String> planNos = collect.get(planIncomeInfoReq.getOrderNo());
            if (CollectionUtils.isEmpty(planNos)) {
                log.warn("在这个工单里没有找到这个订单的还款信息！{}", planIncomeInfoReq.getOrderNo());
                return GetPlanIncomeInfoResp.builder().chargeUpRecordRepayInfos(new ArrayList<>()).build();
            }
            chargeOffDetails.removeIf(c -> !planNos.contains(c.getStagePlanNo()));
        }
        Map<String, StagePlanResp> stagePlanRespMap = stagePlanResps.stream().collect(Collectors.toMap(StagePlanResp::getStagePlanNo, Function.identity()));
        Map<String, List<TChargeOffDetail>> detailMap = chargeOffDetails.stream().collect(Collectors.groupingBy(TChargeOffDetail::getBankSerial));
        List<OverFlowPayment> overFlowPayments = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(new ArrayList<>(detailMap.keySet()));
        Map<String, String> typeChannel = overFlowPayments.stream().collect(Collectors.toMap(OverFlowPayment::getBankSerial, OverFlowPayment::getChannel));
        List<ChargeUpRecordRepayInfo> recordRepayInfos = new ArrayList<>();
        detailMap.forEach((k, v) -> {
            ChargeUpRecordRepayInfo recordRepayInfo = new ChargeUpRecordRepayInfo();
            recordRepayInfo.setBankSerial(k);
            recordRepayInfo.setChannel(typeChannel.get(k));
            JSONObject channel = shuHe.getJSONObject(typeChannel.get(k));
            String type = channel != null ? channel.getString("TYPE") : null;
            log.info("bankSerial:{},channel:{},type:{}", k, typeChannel.get(k), type);
            recordRepayInfo.setIsLine(type == null ? null : type.equals(RepayTypeEnum.OFFLINE.name()) ? false : true);
            List<PlanRepayInfo> planRepayInfoList = v.stream().map(d -> {
                StagePlanResp repayInfoStagePlan = stagePlanRespMap.get(d.getStagePlanNo());
                String orderNo = repayInfoStagePlan.getOrderNo();
                Integer stageNo = repayInfoStagePlan.getStageNo();
                return PlanRepayInfo.builder().planNo(d.getStagePlanNo()).orderNo(orderNo).planNum(stageNo).repayAmount(d.getAmount()).build();
            }).collect(Collectors.toList());
            recordRepayInfo.setPlanRepayInfos(planRepayInfoList);
            recordRepayInfos.add(recordRepayInfo);
        });
        return GetPlanIncomeInfoResp.builder().chargeUpRecordRepayInfos(recordRepayInfos).build();
    }

    /**
     * 调用tradeOrder发起线下还款（老线下还款）
     * @param offlineRepayWorkOrderWithBLOBs
     */
    private void tradeOrderSubmit(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        try {
            log.info("工单审批流程通过，开始提交还款操作");
            boolean isEarlyRepay = false;
            Integer id = offlineRepayWorkOrderWithBLOBs.getId();
            String workOrderNo = offlineRepayWorkOrderWithBLOBs.getWorkOrderNo();
            String extendStr = offlineRepayWorkOrderWithBLOBs.getExtend();
            String redisKey = String.format(Constants.OFFLINE_REPAY_REQ_KEY, workOrderNo);

            // 获取第一提交时试算的应还金额
            List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = offlineRepayOrderInfoService.selectByWorkOrderNo(workOrderNo);
            int amount = offlineRepayOrderInfoBos.stream().mapToInt(OfflineRepayOrderInfoBo::getAmount).sum();
            // 获取扩展参数
            OfflineRepayWorkOrderExtendBo offlineRepayWorkOrderExtendBo = JSON.parseObject(extendStr, OfflineRepayWorkOrderExtendBo.class);
            if (offlineRepayWorkOrderExtendBo != null) {
                isEarlyRepay = offlineRepayWorkOrderExtendBo.getIsEarlyRepay();
                log.info("isEarlyRepay = {}", isEarlyRepay);
            }
            // 从redis中获取请求参数
            ReceiptHandleReq receiptHandleReq = null;
            boolean exists = cacheService.exists(redisKey);
            if (exists) {
                String receiptHandleReqStr = cacheService.get(redisKey);
                receiptHandleReq = JSON.parseObject(receiptHandleReqStr, ReceiptHandleReq.class);
            } else {
                log.warn("key = {}, 查询redis不存在", redisKey);
                throw new CjjClientException(9999, "调用tradeOrder发起线下还款处理异常：redisKey不存在");
            }

            // 不存在的分期会剔除掉
            Map<String, OrdersInfo> ordersInfos = orderInfos(receiptHandleReq);
            List<OrdersInfo> orderList = new ArrayList<>(ordersInfos.values());
            // 根据挂帐金额试算各个分期实还金额
            RepayTrialResp offlineRepayTrialResp = newTrialService.submitRepayTrial(orderList.get(0).getUid(),
                    orderList,
                    receiptHandleReq.getSumTransAmount());
            // 两次试算结果比较
            Checker.checkAndThrowException(amount != offlineRepayTrialResp.getRepayAmount(), "2次试算结果不一致，分期发生了变化");
            log.info("线下还款提交时试算的分期结果 {} ", JsonUtil.toJSONString(offlineRepayTrialResp.getPlanRepayTrialList()));
            buildRepayOrderInfo(ordersInfos, offlineRepayTrialResp, receiptHandleReq);
            // 组装请求参数
            TradeSubmitReq tradeSubmitReq = buildTradeSubmitReq(receiptHandleReq, offlineRepayTrialResp, workOrderNo);
            log.info("Trade submit {} size={}", workOrderNo, CollectionUtils.size(receiptHandleReq.getOfflineRepayOrderInfoTotalBos()));
            TradeSubmitResp tradeSubmitResp = tradeorderFeignClient.tradeSubmit(tradeSubmitReq);
            log.info("Trade submit {} result{}", workOrderNo, tradeSubmitResp);
            // 校验返回结果
            checkSubmitResp(tradeSubmitResp);
            // 重新更新extend
            OfflineRepayWorkOrderExtendBo extendBo = buildExtend(tradeSubmitResp, isEarlyRepay);
            String extend = JSON.toJSONString(extendBo);
            offlineRepayWorkOrderService.updateExtendById(id, extend);
            // 删除请求参数缓存
            cacheService.delete(redisKey);
        } catch (Exception e) {
            log.warn("线下还款工单，审批通过，处理RE还款异常", e);
            LogMonitorUtils.logMonitor(AoLogMonitorEnum.OLD_OFFLINE_REPAY_SUBMIT_RE_FAIL);
            throw new CjjClientException(9999, "线下还款工单，审批通过，处理RE还款异常");
        }
    }

    private List<String> getWorkOrderIncomeSerials(String offlineWorkOrderNo, String incomeSerial) {
        List<String> incomeSerialsByWorkOrderNo = Lists.newArrayList();
        if (StringUtils.isNotBlank(offlineWorkOrderNo)) {
            OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderService.selectWithBLOBsByWorkOrderNo(offlineWorkOrderNo);
            Checker.checkAndThrowException(offlineRepayWorkOrderWithBLOBs == null, "根据工单号找不到对应工单信息：workorderNo:" + offlineWorkOrderNo);
            incomeSerialsByWorkOrderNo = getIncomeSerialsByWorkOrderNo(offlineWorkOrderNo);
            if (StringUtils.isNotBlank(incomeSerial)) {
                Checker.checkAndThrowException(!incomeSerialsByWorkOrderNo.contains(incomeSerial), "线下还款工单号：" + offlineWorkOrderNo + "，扣款流水号：" + incomeSerial + "不匹配");
            }
            return incomeSerialsByWorkOrderNo;
        }
        if (StringUtils.isNotBlank(incomeSerial)) {
            String offlineWorkOrderNoByIncomeSerial = getOfflineWorkOrderNoByIncomeSerial(incomeSerial);
            return getIncomeSerialsByWorkOrderNo(offlineWorkOrderNoByIncomeSerial);
        }
        return incomeSerialsByWorkOrderNo;
    }

    /**
     * 新的流程从关系表中获取流水号，没取到就返回扣款流水号
     * @param offlineWorkOrderNo 工单号
     * @return 扣款流水号
     */
    public List<String> getIncomeSerialsByWorkOrderNo(String offlineWorkOrderNo) {
        List<OfflineRepayChargeRelation> offlineRepayChargeRelation = offlineRepayChargeRelationRepository.findAllByWorkOrder(offlineWorkOrderNo, RepayResultEnum.SUCCESS.name());
        List<String> collectIncomeSerialsByWorkOrderNo = offlineRepayChargeRelation.stream().map(OfflineRepayChargeRelation::getDeductNo).distinct().collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(collectIncomeSerialsByWorkOrderNo)) {
            return collectIncomeSerialsByWorkOrderNo;
        }
        return Lists.newArrayList(offlineWorkOrderNo);
    }

    /**
     * 找不到工单可能就是线上流水或者老流程
     * @param incomeSerial 入账流水
     * @return 线下还款工单号
     */
    public String getOfflineWorkOrderNoByIncomeSerial(String incomeSerial) {
        OfflineRepayChargeRelation offlineRepayChargeRelation = offlineRepayChargeRelationRepository.findOneByDeductNo(incomeSerial);
        return Optional.ofNullable(offlineRepayChargeRelation).map(OfflineRepayChargeRelation::getWorkOrderNo).orElse(incomeSerial);
    }

}
