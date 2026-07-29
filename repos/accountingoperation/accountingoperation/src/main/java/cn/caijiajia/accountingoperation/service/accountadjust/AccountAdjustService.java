package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.bo.AccountAdjustTransLogExtend;
import cn.caijiajia.accountingoperation.bo.ExternalData;
import cn.caijiajia.accountingoperation.bo.adjust.*;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.dto.AccountAdjustPlanInfoDto;
import cn.caijiajia.accountingoperation.common.msg.AccountAdjustSmsMsg;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.AccountAdjustWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.OperatorGroupEnum;
import cn.caijiajia.accountingoperation.converter.OrderStatusConverter;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.proxy.AccountAdjustProxy;
import cn.caijiajia.accountingoperation.service.*;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.accountingoperation.util.*;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.constant.AdjustDimensionEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderCalculateReq;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.accountregulation.AccountRegulationRuleEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.accountregulation.AccountRegulation;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.accountregulation.AccountRegulationDetail;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.feignclient.constant.TxnAdjResultEnum;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.riskaccountengine.common.constant.BlockCodeEnum;
import cn.caijiajia.riskaccountengine.common.req.RiskAccountReq;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.FocusIncomeBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.FocusRepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeTermBo;
import cn.sunline.cls.param.enums.FocusDeductSourceEnum;
import cn.sunline.cls.param.enums.PayOffFlagEnum;
import cn.sunline.cls.param.enums.RepayInterfaceTypeEnum;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.AccountingClient;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.gateway.common.constant.TransResultStatus;
import cn.sunline.gateway.common.req.CipherRequest;
import cn.sunline.gateway.common.resp.RepayResp;
import cn.sunline.gateway.proxy.FocusLoanCoreGatewayProxyService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum.OBTAINED;

/**
 * date 2019/6/6
 * time 上午11:03
 *
 * @author lilongsheng
 */

@Service
@Slf4j
public class AccountAdjustService {

    @Autowired
    private LoanRpcService loanRpcService;

    @Autowired
    private StageService stageService;

    @Autowired
    private Configs configs;

    @Autowired
    private AccountAdjustProxy accountAdjustProxy;

    @Autowired
    private FlowplusRpcService flowplusRpcService;

    @Autowired
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;

    @Autowired
    private WorkOrderCommonService workOrderCommonService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private AdjustOrderFeignClient adjustOrderFeignClient;
    @Autowired
    private ProductConfigService productConfigService;

    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    @Setter
    private TnqBillClient tnqBillClient;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Autowired
    private FileUploadService fileUploadService;
    @Autowired
    private TnqBillClientProxy billClientProxy;
    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private FocusLoanCoreGatewayProxyService focusLoanCoreGatewayProxyService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanCoreAdjustService loanCoreAdjustService;
    @Autowired
    private AdjustCommonService adjustCommonService;
    @Autowired
    private AccountingOperationProducer accountingOperationProducer;

    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;

    @Autowired
    private AccountingClient accountingClient;


    private static final String FORMAT_MESSAGE1 = "输入分期计划号有误，请确认再试，分期计划号: %s";
    private static final String FORMAT_MESSAGE2 = "输入订单号有误，找不到对应订单，请确认再试，订单号: %s";
    private static final String FORMAT_MESSAGE3 = "手续费不允许调减, 订单号:";
    private static final String CODE = "CODE";
    private static final String NAME = "NAME";
    private static final String BIZ_NAME = "BIZ_NAME";
    private static final String ACCOUNT_ADJUST_DIRECTION = "DIRECTION";
    private static final String ACCOUNT_ADJUST_REASON = "REASON";
    private static final String AFTER = "after";
    private static final String BEFORE = "before";
    private static final String FOLDER_NAME = "AdjustAccountCertificate";
    private static final Map<ComponentsEnum, BnpTypeEnum> ingredientEnum = new HashMap<>();
    private static final String FOCUS_LOAN_CHANNEL_ZHX = "ZHONGHEXIN";
    private static final String ACCOUNT_ADJUST = "ACCOUNT_ADJUST_";

    static {
        ingredientEnum.put(ComponentsEnum.FEE, BnpTypeEnum.INTEREST);
        ingredientEnum.put(ComponentsEnum.INTEREST, BnpTypeEnum.PENALTY);
        ingredientEnum.put(ComponentsEnum.LATE_FEE, BnpTypeEnum.LATE_FEE);
        ingredientEnum.put(ComponentsEnum.EARLY_SETTLE_FEE, BnpTypeEnum.ADV_SETTLE_FEE);
        ingredientEnum.put(ComponentsEnum.WARRANTY_FEE, BnpTypeEnum.GUARANTEE_FEE);
        ingredientEnum.put(ComponentsEnum.AMC_FEE, BnpTypeEnum.AMC_FEE);
    }

    /**
     * 发起账务调整试算
     *
     * @param accountAdjustTrialReq
     */
    public AdjustOrderCalculateResp trialCalculation(AccountAdjustTrialReq accountAdjustTrialReq) {
        int totalAdjust = accountAdjustTrialReq.getTotalAdjustFee() + accountAdjustTrialReq.getTotalAdjustLateFee() + accountAdjustTrialReq.getTotalAdjustWarrantyFee() +
                accountAdjustTrialReq.getTotalAdjustInterest() + accountAdjustTrialReq.getTotalAdjustEarlySettle();
        Checker.checkAndThrowException(totalAdjust <= 0, "调账总金额合计不能为0！");
        LoanInfoNewItemFeign loanInfoNewItemFeign = getLoanCoreOrderInfoOfPayOff(accountAdjustTrialReq.getStageOrderNo(), "T");
        if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(accountAdjustTrialReq.getAdjustDirection())) {
            Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustFee() > accountAdjustTrialReq.getTotalLeftFee(), "利息的调减金额不能大于其剩余应还金额");
            Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustInterest() > accountAdjustTrialReq.getTotalLeftInterest(), "罚息的调减金额不能大于其剩余应还金额");
            Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustLateFee() > accountAdjustTrialReq.getTotalLeftLateFee(), "违约金的调减金额不能大于其剩余应还金额");
            Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustWarrantyFee() > accountAdjustTrialReq.getTotalLeftWarrantyFee(), "担保费的调减金额不能大于其剩余应还金额");
            Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustEarlySettle() > accountAdjustTrialReq.getTotalLeftEarlySettle(), "提前结清手续费的调减金额不能大于其剩余应还金额");
        } else {
            checkAdjustUpTotalAmount(accountAdjustTrialReq, loanInfoNewItemFeign);
        }
        // 调用算费系统
        AdjustOrderCalculateResp stagePlanFeeDetails = getStagePlanFeeDetails(accountAdjustTrialReq, loanInfoNewItemFeign);
        // 检查调整手续费，调整滞纳金，调整罚息，调整担保费的合理性
        checkAdjustAccountResult(stagePlanFeeDetails, loanInfoNewItemFeign, accountAdjustTrialReq);
        return stagePlanFeeDetails;
    }

    private void checkAdjustUpTotalAmount(AccountAdjustTrialReq accountAdjustTrialReq, LoanInfoNewItemFeign loanInfoNewItemFeign) {
        Map<BnpTypeEnum, Integer> componentsMap = getComponentsReducedAmount(loanInfoNewItemFeign);
        int feeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
        int interestDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
        int lateFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        int earlySettleDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        int warrantyFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
        Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustFee() > feeDown, "利息的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustInterest() > interestDown, "罚息的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustLateFee() > lateFeeDown, "违约金的调增金额不能大于其列进调减的金额");
        Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustEarlySettle() > earlySettleDown, "提前结清手续费的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(accountAdjustTrialReq.getTotalAdjustWarrantyFee() > warrantyFeeDown, "担保费的调增金额不能大于其累计调减的金额");
    }

    public Map<ComponentsEnum, Integer> checkAdjustUpTotalAmount(AccountAdjustOrderReq accountAdjustOrderReq, LoanInfoNewItemFeignV2 loanInfoNewItemFeign) {
        Map<BnpTypeEnum, Integer> componentsMap = getComponentsReducedAmount(loanInfoNewItemFeign);
        int feeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
        int interestDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
        int lateFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        int earlySettleDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        int warrantyFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);

        // 分期要调增的累计成分
        Map<ComponentsEnum, Integer> bnpTypeEnumIntegerMap = getBnpTypeEnumInteger(accountAdjustOrderReq);

        log.info("bnpTypeEnumIntegerMap = {}, componentsMap = {}", JSON.toJSONString(bnpTypeEnumIntegerMap), JSON.toJSONString(componentsMap));
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(bnpTypeEnumIntegerMap.get(ComponentsEnum.FEE)) > feeDown, "利息的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(bnpTypeEnumIntegerMap.get(ComponentsEnum.INTEREST)) > interestDown, "罚息的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(bnpTypeEnumIntegerMap.get(ComponentsEnum.LATE_FEE)) > lateFeeDown, "违约金的调增金额不能大于其列进调减的金额");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(bnpTypeEnumIntegerMap.get(ComponentsEnum.EARLY_SETTLE_FEE)) > earlySettleDown, "提前结清手续费的调增金额不能大于其累计调减的金额");
        Checker.checkAndThrowException(IntegerUtil.nullToZeroInt(bnpTypeEnumIntegerMap.get(ComponentsEnum.WARRANTY_FEE)) > warrantyFeeDown, "担保费的调增金额不能大于其累计调减的金额");
        return bnpTypeEnumIntegerMap;
    }

    /**
     * 分期要调增的累计成分
     *
     * @param accountAdjustOrderReq
     * @return
     */
    public Map<ComponentsEnum, Integer> getBnpTypeEnumInteger(AccountAdjustOrderReq accountAdjustOrderReq) {
        List<AccountAdjustOrderReq.AdjustPlan> planList = accountAdjustOrderReq.getPlanList();
        // 分期要调增的累计成分
        Map<ComponentsEnum, Integer> bnpTypeEnumIntegerMap = new HashMap<>();
        for (AccountAdjustOrderReq.AdjustPlan adjustPlan : planList) {
            List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = adjustPlan.getAdjustDetails();
            for (AccountAdjustOrderReq.AdjustDetail adjustDetail : adjustDetails) {
                ComponentsEnum components = adjustDetail.getComponents();
                int amount = IntegerUtil.nullToZeroInt(adjustDetail.getAmount());
                int total = (bnpTypeEnumIntegerMap.get(components) == null ? 0 : bnpTypeEnumIntegerMap.get(components)) + amount;
                bnpTypeEnumIntegerMap.put(components, total);
            }
        }
        return bnpTypeEnumIntegerMap;
    }


    public Map<BnpTypeEnum, Integer> getComponentsReducedAmount(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        List<LoanTermNewItemFeign> termList = loanInfoNewItemFeign.getTermList();
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (LoanTermNewItemFeign item : termList) {
            for (LoanBnpNewItemFeign ingredient : item.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = Optional.ofNullable(ingredient.getAdjAmt()).orElse(BigDecimal.ZERO).intValue();
                amount = Math.max(amount, 0);
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        return componentsMap;
    }


    public Map<BnpTypeEnum, Integer> getComponentsReducedAmount(LoanInfoNewItemFeignV2 loanInfoNewItemFeign) {
        List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeign.getTermList();
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (LoanTermNewItemFeignV2 item : termList) {
            for (LoanBnpNewItemFeignV2 ingredient : item.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = IntegerUtil.nullToZeroInt(ingredient.getAdjAmt());
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        return componentsMap;
    }

    /**
     * 获取成分的未还金额
     *
     * @param loanInfoNewItemFeign
     * @return
     */
    public Map<BnpTypeEnum, Integer> getComponentsUnpaidAmt(LoanInfoNewItemFeignV2 loanInfoNewItemFeign) {
        List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeign.getTermList();
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (LoanTermNewItemFeignV2 item : termList) {
            for (LoanBnpNewItemFeignV2 ingredient : item.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = IntegerUtil.nullToZeroInt(ingredient.getUnpaidAmt());
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        return componentsMap;
    }


    public LoanInfoNewItemFeign getLoanCoreOrderInfoOfPayOff(String stageOrderNo, String type) {
        LoanInfoNewItemFeign loanCoreOrderInfos = getLoanCoreOrderInfos(stageOrderNo, type);
        loanCoreOrderInfos.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                OrderStatusConverter.termStatus2StagePlanStatus(v)));
        if (CollectionUtils.isEmpty(loanCoreOrderInfos.getTermList())) {
            log.error("查找不到需要调整的分期");
            throw new CjjClientException(12001, "查找不到需要调整的分期，请核对分期状态");
        }
        return loanCoreOrderInfos;
    }

    public LoanInfoNewItemFeign getLoanCoreOrderInfos(String stageOrderNo, String type) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(Arrays.asList(stageOrderNo));
        tnqBillReqFeign.setRange(type);
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.error("根据订单拿不到对应订单信息，订单号:{}", stageOrderNo);
            Checker.throwClientException("根据订单拿不到对应订单信息，请核对");
        }
        return tnqBillRespFeign.getLoanList().get(0);
    }

    public List<LoanInfoNewItemFeign> getLoanCoreOrderInfoOfPayOff(List<String> stageOrderNo, String type) {
        List<LoanInfoNewItemFeign> loanCoreOrderInfos = getLoanCoreOrderInfos(stageOrderNo, type);
        loanCoreOrderInfos.forEach(info->info.getTermList().removeIf(v -> StringUtils.equals(StagePlanStatusEnum.PAY_OFF.name(),
                OrderStatusConverter.termStatus2StagePlanStatus(v))));
        loanCoreOrderInfos.removeIf(loanInfoNewItemFeign -> CollectionUtils.isEmpty(loanInfoNewItemFeign.getTermList()));
        if (CollectionUtils.isEmpty(loanCoreOrderInfos)) {
            log.error("查找不到需要调整的分期");
            throw new CjjClientException(12001, "查找不到需要调整的分期，请核对分期状态");
        }
        return loanCoreOrderInfos;
    }

    public List<LoanInfoNewItemFeign> getLoanCoreOrderInfos(List<String> stageOrderNos, String type) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(stageOrderNos);
        tnqBillReqFeign.setRange(type);
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.error("根据订单拿不到对应订单信息，订单号:{}", JSON.toJSONString(stageOrderNos));
            Checker.throwClientException("根据订单拿不到对应订单信息，请核对");
        }
        return tnqBillRespFeign.getLoanList();
    }

    /**
     * 发起账务调整工单
     *
     * @param workOrderReq
     */
    public String startWorkOrderV1(AccountAdjustWorkOrderReq workOrderReq,
                                   List<LoanInfoNewItemFeign> ordersInfos,
                                   String approveCode,
                                   Integer maxOverDueDays) {
        String key = ACCOUNT_ADJUST + workOrderReq.getStageOrderNo();
        String uid = ordersInfos.get(0).getUid();
        AccountAdjustBo accountAdjustBo;
        // 客户最大逾期天数
        if (maxOverDueDays == null) {
            maxOverDueDays = billClientProxy.getMaxOverDueDays(uid, RangeType.L);
            log.info("查询客户最大逾期天数 = {}", maxOverDueDays);
        }

        // 调账维度
        AdjustDimensionEnum adjustDimensionEnum = AdjustDimensionEnum.valueOf(workOrderReq.getAdjustDimension());
        try {
            distributedLock.lock(key);
            accountAdjustCheck(ordersInfos);
            int totalLeftPrincipal = ordersInfos.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(Collection::stream)
                    .mapToInt(it -> billClientProxy.unpaidAmt(billClientProxy.bnpMap(it), BnpTypeEnum.PRINCIPAL)).sum();
            // 组装新增工单的字段参数
            AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = buildAccountAdjustWorkOrderExtBO(maxOverDueDays, adjustDimensionEnum, AdjustSourceEnum.OFFINE_REAPY, null);
            //创建工单数据（所有的分期）
            accountAdjustBo = buildAccountAdjustBo(workOrderReq, ordersInfos, totalLeftPrincipal, accountAdjustWorkOrderExtBO);
            // 调用工单系统前插入记录
            accountAdjustProxy.saveAccountAdjustRecord(accountAdjustBo);
        } finally {
            distributedLock.unlock(key);
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        String workOrderNo = workOrderInfo.getWorkOrderNo();
        log.info("预约线下还款的调账工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
        // 调用工单系统：发起工单
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startAccountAdjustProcessV1(accountAdjustBo, workOrderReq, approveCode, ordersInfos);
            Checker.checkAndThrowException(processInstanceResp == null || StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "bpm审批流返回值异常！");
        } catch (Exception e) {
            accountAdjustProxy.updateRecord(null, accountAdjustBo, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        accountAdjustProxy.updateRecord(processInstanceResp.getOrderNo(), accountAdjustBo, WorkOrderStatusEnum.APPROVING);
        log.info("预约线下还款的调账工单创建成功！workOrderNo:{},taskNo:{}", workOrderInfo, processInstanceResp.getOrderNo());
        return workOrderNo;
    }

    /**
     * 发起账务调整工单
     *
     * @param workOrderReq
     */
    public void startWorkOrder(AccountAdjustWorkOrderReq workOrderReq) {
        // 调账维度
        AdjustDimensionEnum adjustDimensionEnum = AdjustDimensionEnum.valueOf(workOrderReq.getAdjustDimension());
        // 约定期内（天）未还款自动调增
        Integer expireDayAutoAdjust = workOrderReq.getExpireDayAutoAdjust();
        String key = ACCOUNT_ADJUST + workOrderReq.getStageOrderNo();
        AccountAdjustBo accountAdjustBo;
        try {
            distributedLock.lock(key);
            checkReqParameter(workOrderReq);
            LoanInfoNewItemFeign ordersInfo = getLoanCoreOrderInfoOfPayOff(workOrderReq.getStageOrderNo(), "T");
            // 客户最大逾期天数
            int maxOverDueDays = billClientProxy.getMaxOverDueDays(ordersInfo.getUid(), RangeType.L);
            // 横向调账需要对提交的数据进行处理
            if (AdjustDimensionEnum.TRANSVERSE.name().equals(workOrderReq.getAdjustDimension())) {
                handleTransverseAdjustData(workOrderReq, ordersInfo);
            }
            // 校验是否被诈骗客户
            checkCheatedUsers(workOrderReq, ordersInfo);
            // 前端提交的数据校验（感觉没意义，都是拿前端的）
            checkPlanAdjustAmount(workOrderReq);
            // 校验该订单是不是调账中
            accountAdjustCheck(workOrderReq.getStageOrderNo(), ordersInfo);
            // 不允许调账的资方
            checkByBank(ordersInfo);
            // 校验订单状态（已结清不能调账）
            checkOrderStatus(ordersInfo);
            //校验订单分期金额数据有没有变化
            int totalLeftPrincipal = checkOrderLeftAmount(workOrderReq, ordersInfo);
            List<AccountAdjustPlanInfoDto> planInfoDtos = workOrderReq.getPlanInfos();
            List<AccountAdjustPlanInfoDto> adjustPlanInfoDtos = planInfoDtos.stream().filter(p ->
                    p.getAdjustComponentInfos().stream().mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum() > 0
            ).collect(Collectors.toList());
            //调账的系统规则校验（只需校验有调账的分期）
            checkAdjustAccountSubmitData(adjustPlanInfoDtos, ordersInfo.getTermList(), workOrderReq.getAdjustDirection());
            workOrderReq.setPlanInfos(adjustPlanInfoDtos);
            //资金配置中心校验（只需校验有调账的分期）
            checkCapitalAllocationCenterRule(workOrderReq, ordersInfo);
            workOrderReq.setPlanInfos(planInfoDtos);
            // 过滤提交的分期
            filterPlan(workOrderReq, ordersInfo);
            // 组装新增工单的字段参数
            AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = buildAccountAdjustWorkOrderExtBO(maxOverDueDays, adjustDimensionEnum, AdjustSourceEnum.ADJUST_WORK, expireDayAutoAdjust);
            //创建工单数据（所有的分期）
            accountAdjustBo = buildAccountAdjustBo(workOrderReq, Arrays.asList(ordersInfo), totalLeftPrincipal, accountAdjustWorkOrderExtBO);
            // 调用工单系统前插入记录
            accountAdjustProxy.saveAccountAdjustRecord(accountAdjustBo);
        } finally {
            distributedLock.unlock(key);
        }
        AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
        String workOrderNo = workOrderInfo.getWorkOrderNo();
        log.info("调账工单创建成功！开始发起审批流！workOrderNo{}", workOrderNo);
        // 调用工单系统：发起工单
        ProcessInstanceResp processInstanceResp;
        try {
            processInstanceResp = flowplusRpcService.startAccountAdjustProcess(accountAdjustBo);
            Checker.checkAndThrowException(processInstanceResp == null || StringUtils.isEmpty(processInstanceResp.getOrderNo()),
                    "bpm审批流返回值异常！");
        } catch (Exception e) {
            accountAdjustProxy.updateRecord(null, accountAdjustBo, WorkOrderStatusEnum.EXCEPTION);
            log.error("调用BPM审批流异常!", e);
            throw new CjjClientException(12001, "调用BPM审批流异常！", e);
        }
        accountAdjustProxy.updateRecord(processInstanceResp.getOrderNo(), accountAdjustBo, WorkOrderStatusEnum.APPROVING);
        log.info("调账工单发单成功！workOrderNo:{},taskNo:{}", workOrderInfo, processInstanceResp.getOrderNo());
    }

    private void checkByBank(LoanInfoNewItemFeign ordersInfo) {
        // 不允许调账的资方
        List<String> banks = configs.getNotAllowAdjustBanks();
        Checker.checkAndThrowException(banks.contains(ordersInfo.getBank()), String.format("%s资方不允许调账!", ordersInfo.getBank()));
    }

    /**
     * 不允许调账的资方-客户维度
     *
     * @param byUidBillsV2
     * @param isThrowCjjException 是否要往外层抛出异常，查询场景只需要过滤
     */
    public void checkByBank(TnqBillRespFeignV2 byUidBillsV2, boolean isThrowCjjException) {
        // 不允许调账的资方
        List<String> banks = configs.getNotAllowAdjustBanks();
        List<String> banksCollect = byUidBillsV2.getLoanList()
                .stream().map(LoanInfoNewItemFeignV2::getBank)
                .filter(banks::contains)
                .distinct().collect(Collectors.toList());
        if (isThrowCjjException) {
            Checker.checkAndThrowException(CollectionUtils.isNotEmpty(banksCollect),
                    String.format("【%s】资方不允许调账!", String.join(",", banksCollect)));
        } else {
            if (CollectionUtils.isNotEmpty(banks)) {
                log.info("过滤不允许调账的资方 = {}", JSON.toJSONString(banks));
                byUidBillsV2.getLoanList().removeIf(infoNewItemFeignV2 -> banks.contains(infoNewItemFeignV2.getBank()));
            }
        }
    }

    public void checkReqParameter(AccountAdjustWorkOrderReq workOrderReq) {
        // 校验枚举
        AccountAdjustOrderDirectionEnum.valueOf(workOrderReq.getAdjustDirection());
    }

    public void checkStmt(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        List<String> plans = workOrderReq.getPlanInfos().stream().map(AccountAdjustPlanInfoDto::getStagePlanNo).collect(Collectors.toList());
        Set<String> stmts = ordersInfo.getTermList().stream()
                .filter(it -> StringUtils.isNotBlank(it.getStmtNo()) && plans.contains(it.getTermId()))
                .map(LoanTermNewItemFeign::getStmtNo).collect(Collectors.toSet());
        log.info("checkStmt {} {}", JSON.toJSONString(plans), JSON.toJSONString(stmts));
        Checker.checkArgument(stmts.size() <= 1, "暂未支持还享花订单多账期预约还款");
    }

    public void checkCheatedUsers(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        checkCheatedUsersByCustomer(workOrderReq.getAdjustType(), ordersInfo.getUid());
    }

    /**
     * 校验-被诈骗客户
     */
    public void checkCheatedUsersByCustomer(String adjustReason, String uid) {
        if ("被诈骗客户".equals(adjustReason)) {
            List<BlockCodeQueryResp> queryResps = blockCodeFeignClient.listBlockCodes(uid, null, false);
            if (CollectionUtils.isNotEmpty(queryResps)) {
                for (BlockCodeQueryResp queryResp : queryResps) {
                    BlockCodeEnum blockCode = queryResp.getBlockCode();
                    if (BlockCodeEnum.Z.equals(blockCode)) {
                        return;
                    }
                }
            }
            Checker.throwClientException("该客户不是被诈骗客户，不能提交！");
        }
    }

    /**
     * 前端提交的数据校验
     *
     * @param workOrderReq
     */
    public void checkPlanAdjustAmount(AccountAdjustWorkOrderReq workOrderReq) {
        int totalAdjust = workOrderReq.getTotalAdjustFee() + workOrderReq.getTotalAdjustInterest() + workOrderReq.getTotalAdjustLateFee() +
                workOrderReq.getTotalAdjustWarrantyFee() + workOrderReq.getTotalAdjustEarlySettle() + workOrderReq.getTotalAdjustAmcFee();
        Checker.checkAndThrowException(totalAdjust <= 0, "调账总金额合计不能为0！");
        int totalAdjustFee = 0;
        int totalAdjustInterest = 0;
        int totalAdjustLateFee = 0;
        int totalAdjustWarrantyFee = 0;
        int totalAdjustAmcFee = 0;
        int totalAdjustPrepaymentFee = 0;
        for (AccountAdjustPlanInfoDto planInfo : workOrderReq.getPlanInfos()) {
            Map<ComponentsEnum, Integer> collect = planInfo.getAdjustComponentInfos().stream().collect(Collectors
                    .toMap(AccountAdjustPlanInfoDto.AdjustComponentInfo::getComponents, s -> s.getAdjustAmount() == null ? 0 : s.getAdjustAmount()));
            totalAdjustFee += collect.get(ComponentsEnum.FEE);
            totalAdjustInterest += collect.get(ComponentsEnum.INTEREST);
            totalAdjustLateFee += collect.get(ComponentsEnum.LATE_FEE);
            totalAdjustWarrantyFee += collect.get(ComponentsEnum.WARRANTY_FEE);
            totalAdjustPrepaymentFee += collect.get(ComponentsEnum.EARLY_SETTLE_FEE);
            totalAdjustAmcFee += AmountUtil.null2Zero(collect.get(ComponentsEnum.AMC_FEE));
        }
        Checker.checkAndThrowException(totalAdjustFee != workOrderReq.getTotalAdjustFee(), "利息-调整总金额不等于调整金额！");
        Checker.checkAndThrowException(totalAdjustInterest != workOrderReq.getTotalAdjustInterest(), "罚息-调整总金额不等于调整金额！");
        Checker.checkAndThrowException(totalAdjustLateFee != workOrderReq.getTotalAdjustLateFee(), "违约金-调整总金额不等于调整金额！");
        Checker.checkAndThrowException(totalAdjustWarrantyFee != workOrderReq.getTotalAdjustWarrantyFee(), "担保费-调整总金额不等于调整金额！");
        Checker.checkAndThrowException(totalAdjustPrepaymentFee != workOrderReq.getTotalAdjustEarlySettle(), "提前结清手续费-调整总金额不等于调整金额！");
        Checker.checkAndThrowException(totalAdjustAmcFee != workOrderReq.getTotalAdjustAmcFee(), "资产管理咨询费-调整总金额不等于调整金额！");
    }

    /**
     * 校验订单分期金额数据有没有变化（校验前端提交的调整前的各个成分的分期总金额和后端查询的分期总金额）
     *
     * @param workOrderReq
     * @param ordersInfo
     * @return
     */
    public int checkOrderLeftAmount(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        int totalLeftPrincipal = amountCheck(workOrderReq, ordersInfo);
        return totalLeftPrincipal;
    }

    public int amountCheck(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        // 线下还款二期允许横向调账时（分期调账）进行部分分期的提交，所以将提交的分期数量和原有分期数量的比对校验逻辑修改
        int terms = ordersInfo.getTermList().size();
        if (!AdjustDimensionEnum.TRANSVERSE.name().equals(workOrderReq.getAdjustDimension())) {
            Checker.checkAndThrowException(workOrderReq.getPlanInfos().size() != ordersInfo.getTermList().size(), "订单分期状态发生变化,请重新发单试算！");
        } else {
            Checker.checkAndThrowException(workOrderReq.getPlanInfos().size() > ordersInfo.getTermList().size(), "订单分期状态发生变化,请重新发单试算！");
            terms = workOrderReq.getPlanInfos().size();
        }
        Map<BnpTypeEnum, Integer> componentsMap = getBnpTypeEnumIntegerMap(ordersInfo, terms);
        return componentAmountCheck(workOrderReq, componentsMap);
    }

    /**
     * 部分分期调整场景
     * @param workOrderReq
     * @param ordersInfo
     * @return
     */
    public void totalLeftAmountCheck(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        // 线下还款二期允许横向调账时（分期调账）进行部分分期的提交，所以将提交的分期数量和原有分期数量的比对校验逻辑修改
        List<String> adjustPlans = workOrderReq.getPlanInfos().stream().map(AccountAdjustPlanInfoDto::getStagePlanNo).collect(Collectors.toList());
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (LoanTermNewItemFeign itemFeign : ordersInfo.getTermList()) {
            if(!adjustPlans.contains(itemFeign.getTermId())) {
                continue;
            }
            for (LoanBnpNewItemFeign ingredient : itemFeign.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = Optional.ofNullable(ingredient.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue();
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        componentAmountCheck(workOrderReq, componentsMap);
    }

    /**
     * 校验提交的金额
     *
     * @return
     */
    public int amountCheckByCustomer(StartWorkOrderReq startWorkOrderReq, TnqBillRespFeignV2 byUidBillsV2) {
        Map<String, StartWorkOrderReq.AccountAdjustTrial> accountAdjustTrialMap = startWorkOrderReq.getOrderInfoList().stream()
                .collect(Collectors.toMap(StartWorkOrderReq.AccountAdjustTrial::getOrderNo, Function.identity()));
        int totalLeftPrincipal = 0;
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : byUidBillsV2.getLoanList()) {
            StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial = accountAdjustTrialMap.get(loanInfoNewItemFeignV2.getBillNo());
            String stageOrderNo = accountAdjustTrial.getOrderNo();
            // 订单成分剩余应还
            Map<BnpTypeEnum, Integer> componentsMap = getBnpTypeEnumIntegerMapByCustomer(loanInfoNewItemFeignV2);

            int totalLeftFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
            int totalLeftInterest = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
            int totalLeftLateFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
            int totalLeftWarrantyFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
            int totalLeftPrepaymentFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
            int totalLeftAmcFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.AMC_FEE)).orElse(0);
            totalLeftPrincipal += Optional.ofNullable(componentsMap.get(BnpTypeEnum.PRINCIPAL)).orElse(0);

            log.info("订单 = {},剩余应还成分金额： totalLeftFee = {}， totalLeftInterest= {}, totalLeftLateFee = {}, totalLeftPrepaymentFee = {}, totalLeftWarrantyFee ={}",
                    stageOrderNo, totalLeftFee, totalLeftInterest, totalLeftLateFee, totalLeftPrepaymentFee, totalLeftWarrantyFee);
            Checker.checkAndThrowException(totalLeftFee != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftFee()),
                    String.format("订单 %s, 利息的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
            Checker.checkAndThrowException(totalLeftInterest != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftInterest()),
                    String.format("订单 %s, 罚息的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
            Checker.checkAndThrowException(totalLeftLateFee != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftLateFee()),
                    String.format("订单 %s, 违约金的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
            Checker.checkAndThrowException(totalLeftPrepaymentFee != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftEarlySettle()),
                    String.format("订单 %s, 提前结清手续费的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
            Checker.checkAndThrowException(totalLeftWarrantyFee != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftWarrantyFee()),
                    String.format("订单 %s, 担保费的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
            Checker.checkAndThrowException(totalLeftAmcFee != IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftAmcFee()),
                    String.format("订单 %s, 资产管理咨询费的剩余应还金额发生了变化,请重新试算发单！", stageOrderNo));
        }
        return totalLeftPrincipal;
    }

    /**
     * 金额校验
     *
     * @param workOrderReq
     * @param componentsMap
     * @return
     */
    public int componentAmountCheck(AccountAdjustWorkOrderReq workOrderReq, Map<BnpTypeEnum, Integer> componentsMap) {
        int totalLeftFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
        int totalLeftInterest = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
        int totalLeftLateFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        int totalLeftWarrantyFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
        int totalLeftPrepaymentFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        int totalLeftPrincipal = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PRINCIPAL)).orElse(0);
        int totalLeftAmcFee = Optional.ofNullable(componentsMap.get(BnpTypeEnum.AMC_FEE)).orElse(0);
        Checker.checkAndThrowException(totalLeftFee != workOrderReq.getTotalLeftFee(), "利息的剩余应还金额发生了变化,请重新试算发单！");
        Checker.checkAndThrowException(totalLeftInterest != workOrderReq.getTotalLeftInterest(), "罚息的剩余应还金额发生了变化,请重新试算发单！");
        Checker.checkAndThrowException(totalLeftLateFee != workOrderReq.getTotalLeftLateFee(), "违约金的剩余应还金额发生了变化，请重新试算发单！");
        Checker.checkAndThrowException(totalLeftPrepaymentFee != workOrderReq.getTotalLeftEarlySettle(), "提前结清手续费的剩余应还金额发生了变化，请重新试算发单！");
        Checker.checkAndThrowException(totalLeftWarrantyFee != workOrderReq.getTotalLeftWarrantyFee(), "担保费的剩余应还金额发生了变化，请重新试算发单！");
        Checker.checkAndThrowException(totalLeftAmcFee != workOrderReq.getTotalLeftAmcFee(), "资产管理咨询费的剩余应还金额发生了变化，请重新试算发单！");
        return totalLeftPrincipal;
    }


    /**
     * 调增金额校验
     *
     * @param accountAdjustTrialReq
     * @param loanInfoNewItemFeign
     */
    public void checkAdjustUpTotalAmountUp(ReserveAccountAdjustTrialReq accountAdjustTrialReq, LoanInfoNewItemFeign loanInfoNewItemFeign) {
        // 调整总金额
        int totalAmount = accountAdjustTrialReq.getTotalAmount();

        Map<BnpTypeEnum, Integer> componentsMap = getComponentsReducedAmount(loanInfoNewItemFeign);
        int feeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
        int interestDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
        int lateFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        int earlySettleDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        int warrantyFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
        // 总调减金额
        int sumAmount = feeDown + interestDown + lateFeeDown + earlySettleDown + warrantyFeeDown;
        Checker.checkAndThrowException(totalAmount > sumAmount, "调增总金额不能大于累计调减金额");
    }

    /**
     * 调增金额校验-客户维度
     */
    public void checkAdjustUpTotalAmountUpByCustomer(Integer totalAmount, LoanInfoNewItemFeignV2 infoNewItemFeignV2) {
        Map<BnpTypeEnum, Integer> componentsMap = getComponentsReducedAmount(infoNewItemFeignV2);
        int feeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.INTEREST)).orElse(0);
        int interestDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.PENALTY)).orElse(0);
        int lateFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        int earlySettleDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        int warrantyFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
        int amcFeeDown = Optional.ofNullable(componentsMap.get(BnpTypeEnum.AMC_FEE)).orElse(0);
        // 总调减金额
        int sumAmount = feeDown + interestDown + lateFeeDown + earlySettleDown + warrantyFeeDown + amcFeeDown;
        Checker.checkAndThrowException(totalAmount > sumAmount, "调增总金额不能大于累计调减金额");
    }

    public Map<BnpTypeEnum, Integer> getBnpTypeEnumIntegerMap(LoanInfoNewItemFeign ordersInfo, int terms) {
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (int i = 0; i < terms; i++) {
            LoanTermNewItemFeign itemFeign = ordersInfo.getTermList().get(i);
            for (LoanBnpNewItemFeign ingredient : itemFeign.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = Optional.ofNullable(ingredient.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue();
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        return componentsMap;
    }

    /**
     * 订单的剩余应未还-客户维度
     *
     * @return
     */
    public Map<BnpTypeEnum, Integer> getBnpTypeEnumIntegerMapByCustomer(LoanInfoNewItemFeignV2 ordersInfo) {
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        for (int i = 0; i < ordersInfo.getTermList().size(); i++) {
            LoanTermNewItemFeignV2 itemFeign = ordersInfo.getTermList().get(i);
            for (LoanBnpNewItemFeignV2 ingredient : itemFeign.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(ingredient.getBnpType());
                int amount = IntegerUtil.nullToZeroInt(ingredient.getUnpaidAmt());
                int total = (componentsMap.get(bnpTypeEnum) == null ? 0 : componentsMap.get(bnpTypeEnum)) + amount;
                componentsMap.put(bnpTypeEnum, total);
            }
        }
        return componentsMap;
    }

    /**
     * 订单的各个成分的应还金额-客户维度
     *
     * @return
     */
    public Map<BnpTypeEnum, Integer> getScheduledAmtBnpTypeEnumIntegerMapByOrder(LoanInfoNewItemFeignV2 ordersInfo) {
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        Map<String, List<LoanBnpNewItemFeignV2>> collectMap = ordersInfo.getTermList().stream().map(LoanTermNewItemFeignV2::getBnpList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(LoanBnpNewItemFeignV2::getBnpType));
        collectMap.forEach((bnpType, loanBnpNewItemFeignV2List) ->{
            BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(bnpType);
            int amount = loanBnpNewItemFeignV2List.stream().mapToInt(e-> IntegerUtil.nullToZeroInt(e.getSchdTotAmt())).sum();
            componentsMap.put(bnpTypeEnum, amount);
        });
        return componentsMap;
    }

    public void accountAdjustCheck(List<LoanInfoNewItemFeign> ordersInfos) {
        // 检查分期是否正在调整处理中
        List<String> planNos = ordersInfos.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(Collection::stream).map(LoanTermNewItemFeign::getTermId).collect(Collectors.toList());
        checkStagePlanDoing(planNos);
    }

    public void accountAdjustCheck(String orderNo, LoanInfoNewItemFeign ordersInfo) {
        List<String> status = Arrays.asList(WorkOrderStatusEnum.PENDING.name(), WorkOrderStatusEnum.APPROVING.name(),
                WorkOrderStatusEnum.SUCCESS.name());
        List<AccountAdjustWorkOrder> tAccountAdjustWorkOrders = accountAdjustWorkOrderRepository
                .queryWorkOrderRecordByOrderNoAndStatus(Arrays.asList(orderNo), status);
        if (CollectionUtils.isNotEmpty(tAccountAdjustWorkOrders)) {
            AccountAdjustWorkOrder tAccountAdjustWorkOrder = tAccountAdjustWorkOrders.get(0);
            String workOrderNo = tAccountAdjustWorkOrder.getWorkOrderNo();
            log.error("{}该订单正在调账中，不能再进行调账！调账工单：{}", orderNo, workOrderNo);
            Checker.throwClientException(orderNo + "该订单正在调账中，不能再进行调账！");
        }
        // 检查分期是否正在调整处理中
        List<String> planNos = ordersInfo.getTermList().stream().map(LoanTermNewItemFeign::getTermId).collect(Collectors.toList());
        checkStagePlanDoing(planNos);
    }


    /**
     * 校验订单是否有调账中-客户维度
     *
     * @param isThrowCjjException 是否要往外层抛出异常，查询场景只需要过滤
     */
    public void accountAdjustCheckByCustomer(TnqBillRespFeignV2 byUidBillsV2, boolean isThrowCjjException) {
        List<String> orderNoCollect = byUidBillsV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getBillNo).distinct().collect(Collectors.toList());
        // 调账明细
        List<AccountAdjustTransLog> accountAdjustTransLog = accountAdjustTransLogRepository.getAccountAdjustTransLog(orderNoCollect);
        List<String> orders = accountAdjustTransLog.stream().filter(o -> WorkOrderLockEnum.DOING.getBizName().equals(o.getStatus()))
                .map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
        if (isThrowCjjException) {
            if (CollectionUtils.isNotEmpty(orders)) {
                String orderStr = String.join(",", orders);
                log.error("{}该订单正在调账中，不能再进行调账！调账工单：{}", orderStr, accountAdjustTransLog.get(0).getWorkOrderNo());
                Checker.throwClientException(orderStr + ",该订单正在调账中，不能再进行调账！");
            }
        } else {
            if (CollectionUtils.isNotEmpty(orders)) {
                byUidBillsV2.getLoanList().removeIf(infoNewItemFeignV2 -> orders.contains(infoNewItemFeignV2.getBillNo()));
                log.info("过滤调账中的订单， {}", JSON.toJSONString(orders));
            }
        }

    }


    /**
     * 资金配置中心及产品工厂相关校验
     *
     * @param workOrderReq
     * @param ordersInfo
     */
    public void checkCapitalAllocationCenterRule(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        boolean flag = isAdjustFlag(ordersInfo.getBillNo(), ordersInfo.getProductCd());
        if (!flag) {
            Checker.throwClientException(String.format("灵活还款产品不允许调账,%s", ordersInfo.getBillNo()));
        }

        Map<String, AccountRegulation> accountRegulationMap = configs.getAccountRegulationMap();
        String key = ordersInfo.getBank() + "-" + ordersInfo.getAssetId();
        log.info("调账的资金配置中心校验的key：{}", key);
        Map<String, AccountRegulationRuleEnum> capitalAllocation = getCapitalAllocation(accountRegulationMap, key);
        if (capitalAllocation != null) {
            log.info("调账开始资金配置中心校验！{}", key);
            List<AssetLabelDTO> assetLabel = adjustCommonService.getAssetLabel(ordersInfo.getBillNo(), ordersInfo.getAssetId(), null, OBTAINED);
            Map<Integer, AssetLabelDTO> assetLabelMap = assetLabel.stream().collect(Collectors
                    .toMap(AssetLabelDTO::getStageNo, Function.identity()));
            Map<String, String> termNoMap = ordersInfo.getTermList().stream().collect(Collectors
                    .toMap(LoanTermNewItemFeign::getTermId, LoanTermNewItemFeign::getTermNo));
            for (AccountAdjustPlanInfoDto planInfo : workOrderReq.getPlanInfos()) {
                String termNo = termNoMap.get(planInfo.getStagePlanNo());
                AssetLabelDTO assetLabelDTO = assetLabelMap.get(Integer.valueOf(termNo));
                String type = (assetLabelDTO != null && StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel()) && assetLabelDTO
                        .getObtainedLabelAt() != null) ? AFTER : BEFORE;
                List<AccountAdjustPlanInfoDto.AdjustComponentInfo> adjustComponentInfos = planInfo.getAdjustComponentInfos()
                        .stream().filter(c -> c.getAdjustAmount() != null && c.getAdjustAmount() > 0).collect(Collectors.toList());
                for (AccountAdjustPlanInfoDto.AdjustComponentInfo adjustComponentInfo : adjustComponentInfos) {
                    ComponentsEnum components = adjustComponentInfo.getComponents();
                    AccountRegulationRuleEnum ruleEnum = capitalAllocation.get(components.name() + type);
                    if (ruleEnum != null) {
                        accountAdjustRuleCheck(ruleEnum, type, workOrderReq.getAdjustDirection(), planInfo.getStagePlanNo(), adjustComponentInfo);
                    }
                }
            }
        }
    }

    /**
     * 灵活还款产品是否可以调账
     * 灵活还款产品不可以调账,可配置白名单
     * @param orderNo
     * @param productCd
     * @return
     */
    private boolean isAdjustFlag(String orderNo, String productCd) {
        boolean flag = productConfigService.isFreeRepayProduct(productCd);
        if(flag) {
            List<String> withList = configs.getFreeRepayAdjustWhiteList();
            //白名单内可调账
            if(withList.contains(orderNo)) {
                return true;
            }
            return false;
        }
        return true;
    }

    /**
     * 资金配置中心校验
     */
    public void checkCapitalRulByCustomer(StartWorkOrderReq startWorkOrderReq, TnqBillRespFeignV2 byUidBillsV2) {
        // 校验资金配置中心规则，找出不能调账的分期成分
        CapitalRuleReqBo capitalRuleReqBo = buildCapitalRuleReqBo(startWorkOrderReq, byUidBillsV2);
        CapitalRuleRespBo capitalRuleRespBo = filterCapitalRuleByCustomer(capitalRuleReqBo);
        StringBuffer sb = new StringBuffer();
        if (Objects.nonNull(capitalRuleRespBo)) {
            // 订单
            List<CapitalRuleRespBo.AdjustOrder> adjustOrderCollect = capitalRuleRespBo.getOrderList().stream()
                    .filter(v -> CollectionUtils.isNotEmpty(v.getAdjustPlanList())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(adjustOrderCollect)) {
                for (CapitalRuleRespBo.AdjustOrder adjustOrder : adjustOrderCollect) {
                    if (CollectionUtils.isEmpty(adjustOrder.getAdjustPlanList())) {
                        continue;
                    }
                    for (CapitalRuleRespBo.AdjustOrder.AdjustPlan adjustPlan : adjustOrder.getAdjustPlanList()) {
                        if (CollectionUtils.isEmpty(adjustPlan.getAdjustComponentList())) {
                            continue;
                        }
                        for (CapitalRuleRespBo.AdjustOrder.AdjustComponent adjustComponent : adjustPlan.getAdjustComponentList()) {
                            Boolean capitalRuleNotAdjust = adjustComponent.getCapitalRuleNotAdjust();
                            String msg = adjustComponent.getMsg();
                            if(Objects.nonNull(capitalRuleNotAdjust) && capitalRuleNotAdjust){
                                // 不能调账的成分
                                if(sb.length() > 1){
                                    sb.append(",");
                                }
                                sb.append(msg);
                            }
                        }
                    }
                }
            }
        }
        Checker.checkAndThrowException(sb.length() > 1, JSON.toJSONString(sb));
    }


    /**
     * 查询阶段，组装参数，资金规则需要
     *
     * @param respFeign
     * @param directionEnum
     * @return
     */
    public CapitalRuleReqBo buildCapitalRuleReqBo(TnqBillRespFeignV2 respFeign, DirectionEnum directionEnum) {
        List<LoanInfoNewItemFeignV2> loanList = respFeign.getLoanList();
        if (CollectionUtils.isEmpty(loanList)) {
            log.warn("组装参数buildCapitalRuleReqBo，respFeign.getLoanList()为空");
            return null;
        }
        // 调账成分
        List<ComponentsEnum> adjustComponentsList = Lists.newArrayList(ComponentsEnum.FEE, ComponentsEnum.WARRANTY_FEE,
                ComponentsEnum.LATE_FEE, ComponentsEnum.INTEREST, ComponentsEnum.MERCHANT_FEE, ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.AMC_FEE);
        CapitalRuleReqBo capitalRuleReqBo = new CapitalRuleReqBo();
        // 调整的订单列表
        List<CapitalRuleReqBo.AdjustOrder> orderInfoList = Lists.newArrayList();

        for (LoanInfoNewItemFeignV2 itemFeignV2 : loanList) {
            CapitalRuleReqBo.AdjustOrder adjustOrder = new CapitalRuleReqBo.AdjustOrder();
            adjustOrder.setOrderNo(itemFeignV2.getBillNo());
            adjustOrder.setAdjustDirection(directionEnum);
            adjustOrder.setBank(itemFeignV2.getBank());
            adjustOrder.setAssetId(itemFeignV2.getAssetId());

            // 调整的分期信息
            List<CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo> adjustPlanInfoList = Lists.newArrayList();
            for (LoanTermNewItemFeignV2 termNewItemFeignV2 : itemFeignV2.getTermList()) {
                CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo adjustPlanInfo = new CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo();
                adjustPlanInfo.setStagePlanNo(termNewItemFeignV2.getTermId());
                adjustPlanInfo.setTermNo(termNewItemFeignV2.getTermNo());
                adjustPlanInfo.setExceedStatus(termNewItemFeignV2.getExceedStatus());
                // 调整成分列表
                List<CapitalRuleReqBo.AdjustOrder.AdjustComponent> adjustComponentList = Lists.newArrayList();
                for (ComponentsEnum componentsEnum : adjustComponentsList) {
                    CapitalRuleReqBo.AdjustOrder.AdjustComponent adjustComponent = new CapitalRuleReqBo.AdjustOrder.AdjustComponent();
                    adjustComponent.setComponents(componentsEnum);
                    // 每个成分模拟调账1分钱
                    adjustComponent.setAmount(1);
                    adjustComponentList.add(adjustComponent);
                }
                adjustPlanInfo.setAdjustComponentList(adjustComponentList);
                adjustPlanInfoList.add(adjustPlanInfo);
            }
            adjustOrder.setAdjustPlanInfoList(adjustPlanInfoList);
            orderInfoList.add(adjustOrder);
        }
        capitalRuleReqBo.setOrderInfoList(orderInfoList);
        return capitalRuleReqBo;
    }


    /**
     * 工单发起阶段，组装参数-客户纬度
     *
     * @param startWorkOrderReq
     * @param byUidBillsV2
     * @return
     */
    public CapitalRuleReqBo buildCapitalRuleReqBo(StartWorkOrderReq startWorkOrderReq, TnqBillRespFeignV2 byUidBillsV2) {
        Map<String, List<LoanInfoNewItemFeignV2>> map = byUidBillsV2.getLoanList().stream().collect(Collectors.groupingBy(LoanInfoNewItemFeignV2::getBillNo));
        if (MapUtils.isEmpty(map)) {
            log.info("buildCapitalRuleReqBo map is null");
            return null;
        }
        CapitalRuleReqBo capitalRuleReqBo = new CapitalRuleReqBo();
        // 订单
        List<CapitalRuleReqBo.AdjustOrder> orderInfoList = Lists.newArrayList();
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            String orderNo = accountAdjustTrial.getOrderNo();
            if (Objects.isNull(map.get(orderNo)) || CollectionUtils.isEmpty(accountAdjustTrial.getStagePlanInfoList())) {
                continue;
            }
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = map.get(orderNo).get(0);
            Map<String, List<LoanTermNewItemFeignV2>> planMap = loanInfoNewItemFeignV2.getTermList().stream().collect(Collectors.groupingBy(LoanTermNewItemFeignV2::getTermId));

            CapitalRuleReqBo.AdjustOrder adjustOrder = new CapitalRuleReqBo.AdjustOrder();
            adjustOrder.setOrderNo(orderNo);
            adjustOrder.setAdjustDirection(startWorkOrderReq.getAdjustDirection());
            adjustOrder.setBank(loanInfoNewItemFeignV2.getBank());
            adjustOrder.setAssetId(loanInfoNewItemFeignV2.getAssetId());

            if (MapUtils.isEmpty(planMap)) {
                continue;
            }
            // 调整的分期信息
            List<CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo> adjustPlanInfoList = Lists.newArrayList();
            for (StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfos : accountAdjustTrial.getStagePlanInfoList()) {
                String stagePlanNo = planInfos.getStagePlanNo();
                List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = planMap.get(stagePlanNo);
                if (CollectionUtils.isEmpty(loanTermNewItemFeignV2s)) {
                    continue;
                }
                String termNo = loanTermNewItemFeignV2s.get(0).getTermNo();

                CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo adjustPlanInfo = new CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo();
                adjustPlanInfo.setStagePlanNo(stagePlanNo);
                adjustPlanInfo.setTermNo(termNo);
                adjustPlanInfo.setExceedStatus(planInfos.getExceedStatus());
                // 调整成分列表
                List<CapitalRuleReqBo.AdjustOrder.AdjustComponent> adjustComponentList = Lists.newArrayList();
                for (StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo adjustComponentInfo : planInfos.getAdjustComponentInfos()) {
                    CapitalRuleReqBo.AdjustOrder.AdjustComponent adjustComponent = new CapitalRuleReqBo.AdjustOrder.AdjustComponent();
                    adjustComponent.setComponents(adjustComponentInfo.getComponents());
                    adjustComponent.setAmount(adjustComponentInfo.getAmount());
                    adjustComponentList.add(adjustComponent);
                }
                adjustPlanInfo.setAdjustComponentList(adjustComponentList);
                adjustPlanInfoList.add(adjustPlanInfo);
            }
            adjustOrder.setAdjustPlanInfoList(adjustPlanInfoList);
            orderInfoList.add(adjustOrder);
        }
        capitalRuleReqBo.setOrderInfoList(orderInfoList);
        return capitalRuleReqBo;
    }


    /**
     * 校验资金配置中心规则-客户纬度
     * 找出不能调账的分期成分
     */
    public CapitalRuleRespBo filterCapitalRuleByCustomer(CapitalRuleReqBo capitalRuleReqBo) {
        log.info("校验资金配置中心规则-客户纬度, capitalRuleReqBo = {}", JSON.toJSONString(capitalRuleReqBo));
        if (Objects.isNull(capitalRuleReqBo)) {
            log.warn("filterCapitalRuleByCustomer capitalRuleReqBo is null");
            return null;
        }
        Map<String, AccountRegulation> accountRegulationMap = configs.getAccountRegulationMap();
        List<CapitalRuleReqBo.AdjustOrder> orderInfoList = capitalRuleReqBo.getOrderInfoList();
        if (CollectionUtils.isEmpty(orderInfoList)) {
            log.warn("filterCapitalRuleByCustomer orderInfoList is null");
            return null;
        }
        CapitalRuleRespBo capitalRuleRespBo = new CapitalRuleRespBo();
        List<CapitalRuleRespBo.AdjustOrder> orderList = Lists.newArrayList();
        for (CapitalRuleReqBo.AdjustOrder adjustOrder : orderInfoList) {
            if (CollectionUtils.isEmpty(adjustOrder.getAdjustPlanInfoList())) {
                continue;
            }
            String orderNo = adjustOrder.getOrderNo();
            String assetId = adjustOrder.getAssetId();
            CapitalRuleRespBo.AdjustOrder adjustOrder1 = new CapitalRuleRespBo.AdjustOrder();
            // 返回调整的分期
            List<CapitalRuleRespBo.AdjustOrder.AdjustPlan> adjustPlanList = Lists.newArrayList();

            String key = adjustOrder.getBank() + "-" + assetId;
            log.info("调账的资金配置中心校验的key：{}", key);
            Map<String, AccountRegulationRuleEnum> capitalAllocation = getCapitalAllocation(accountRegulationMap, key);
            if (capitalAllocation != null) {
                log.info("调账开始资金配置中心校验！{}", key);
                // 标签
                List<AssetLabelDTO> assetLabel = adjustCommonService.getAssetLabel(orderNo, assetId, null, OBTAINED);
                Map<Integer, AssetLabelDTO> assetLabelMap = assetLabel.stream().collect(Collectors
                        .toMap(AssetLabelDTO::getStageNo, Function.identity()));
                // 分期-期号
                Map<String, String> termNoMap = adjustOrder.getAdjustPlanInfoList().stream()
                        .collect(Collectors
                                .toMap(CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo::getStagePlanNo,
                                        CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo::getTermNo));
                for (CapitalRuleReqBo.AdjustOrder.AdjustPlanInfo adjustPlanInfo : adjustOrder.getAdjustPlanInfoList()) {
                    String stagePlanNo = adjustPlanInfo.getStagePlanNo();
                    String termNo = termNoMap.get(stagePlanNo);
                    if (StringUtils.isBlank(termNo) || CollectionUtils.isEmpty(adjustPlanInfo.getAdjustComponentList())) {
                        log.info("adjustComponent.getStagePlanNo()  = {}, termNo = {}", stagePlanNo, termNo);
                        continue;
                    }
                    // 返回的分期
                    CapitalRuleRespBo.AdjustOrder.AdjustPlan adjustPlan = new CapitalRuleRespBo.AdjustOrder.AdjustPlan();
                    adjustPlan.setStagePlanNo(stagePlanNo);
                    adjustPlan.setExceedStatus(adjustPlanInfo.getExceedStatus());
                    // 返回的成分
                    List<CapitalRuleRespBo.AdjustOrder.AdjustComponent> adjustComponentList = Lists.newArrayList();

                    AssetLabelDTO assetLabelDTO = assetLabelMap.get(Integer.valueOf(termNo));
                    String type = (assetLabelDTO != null && StringUtils.isNotBlank(assetLabelDTO.getObtainedLabel()) && assetLabelDTO
                            .getObtainedLabelAt() != null) ? AFTER : BEFORE;
                    List<CapitalRuleReqBo.AdjustOrder.AdjustComponent> adjustComponentInfos = adjustPlanInfo.getAdjustComponentList()
                            .stream().filter(c -> IntegerUtil.nullToZeroInt(c.getAmount()) > 0).collect(Collectors.toList());
                    if (CollectionUtils.isEmpty(adjustComponentInfos)) {
                        continue;
                    }
                    for (CapitalRuleReqBo.AdjustOrder.AdjustComponent adjustComponentInfo : adjustComponentInfos) {
                        ComponentsEnum components = adjustComponentInfo.getComponents();
                        AccountRegulationRuleEnum ruleEnum = capitalAllocation.get(components.name() + type);
                        if (ruleEnum != null) {
                            StringBuffer errorMsg = new StringBuffer();
                            // 调账校验资金配置中心-客户维度
                            boolean flag = accountAdjustRuleCheckByCustomer(ruleEnum, type, adjustOrder.getAdjustDirection().name(),
                                    adjustPlanInfo.getStagePlanNo(), adjustComponentInfo, errorMsg);
                            // 被资金规则拦截的成分
                            if (flag) {
                                CapitalRuleRespBo.AdjustOrder.AdjustComponent adjustComponent = new CapitalRuleRespBo.AdjustOrder.AdjustComponent();
                                adjustComponent.setCapitalRuleNotAdjust(flag);
                                adjustComponent.setComponents(components);
                                adjustComponent.setMsg(errorMsg.toString());
                                adjustComponentList.add(adjustComponent);
                            }
                        }
                    }
                    adjustPlan.setAdjustComponentList(adjustComponentList);
                    adjustPlanList.add(adjustPlan);
                }
                if(CollectionUtils.isEmpty(adjustPlanList)){
                    continue;
                }
                adjustOrder1.setOrderNo(orderNo);
                adjustOrder1.setAdjustPlanList(adjustPlanList);
            }
            if(CollectionUtils.isNotEmpty(adjustOrder1.getAdjustPlanList())) {
                orderList.add(adjustOrder1);
            }
        }
        capitalRuleRespBo.setOrderList(orderList);
        log.info("filterCapitalRuleByCustomer(), 资金不支持调账的分期-成分 = {}", JSON.toJSONString(capitalRuleRespBo));
        return capitalRuleRespBo;
    }


    /**
     * 校验灵活还款产品，不允许调账
     * 白名单内,允许调账
     * @param isThrowCjjException 是否要往外层抛出异常，查询场景只需要过滤
     */
    public void checkSupportAnyRepayIndByCustomer(TnqBillRespFeignV2 byUidBillsV2, boolean isThrowCjjException) {
        List<String> orderNos = new ArrayList<>();
        for (LoanInfoNewItemFeignV2 order : byUidBillsV2.getLoanList()) {
            String billNo = order.getBillNo();
            //灵活还款调账白名单,白名单内直接返回,允许调账
            List<String> whiteList = configs.getFreeRepayAdjustWhiteList();
            if(whiteList.contains(billNo)) {
                continue;
            }
            if (productConfigService.isFreeRepayProduct(order.getProductCd())) {
                if(isThrowCjjException) {
                    Checker.throwClientException(String.format("灵活还款产品不允许调账,%s", billNo));
                } else {
                    log.info("过滤灵活还款产品 = {}", JSON.toJSONString(order));
                    orderNos.add(billNo);
                }
            }
        }
        byUidBillsV2.getLoanList().removeIf(bill->orderNos.contains(bill.getBillNo()));
    }


    private Map<String, AccountRegulationRuleEnum> getCapitalAllocation(Map<String, AccountRegulation> accountRegulationMap, String key) {
        AccountRegulation accountRegulation = accountRegulationMap.get(key);
        if (accountRegulation != null && accountRegulation.getAccountRegulations() != null) {
            AccountRegulationDetail detail = accountRegulation.getAccountRegulations().get("OFFLINE");
            if (detail != null) {
                Map<String, AccountRegulationRuleEnum> map = new HashMap<>();
                map.put(ComponentsEnum.FEE.name() + BEFORE, detail.getInterestRegulateBeforeDebtTransfer());
                map.put(ComponentsEnum.FEE.name() + AFTER, detail.getInterestRegulateAfterDebtTransfer());
                map.put(ComponentsEnum.LATE_FEE.name() + BEFORE, detail.getLateFeeRegulateBeforeDebtTransfer());
                map.put(ComponentsEnum.LATE_FEE.name() + AFTER, detail.getLateFeeRegulateAfterDebtTransfer());
                map.put(ComponentsEnum.WARRANTY_FEE.name() + BEFORE, detail.getWarrantyFeeRegulateBeforeDebtTransfer());
                map.put(ComponentsEnum.WARRANTY_FEE.name() + AFTER, detail.getWarrantyFeeRegulateAfterDebtTransfer());
                map.put(ComponentsEnum.EARLY_SETTLE_FEE.name() + BEFORE, detail.getPrepaymentFeeRegulateBeforeDebtTransfer());
                map.put(ComponentsEnum.EARLY_SETTLE_FEE.name() + AFTER, detail.getPrepaymentFeeRegulateAfterDebtTransfer());
                map.put(ComponentsEnum.INTEREST.name() + BEFORE, detail.getBeforeDebtTransferAdjustmentOfPenaltyInterest());
                map.put(ComponentsEnum.INTEREST.name() + AFTER, detail.getAfterDebtTransferAdjustmentOfPenaltyInterest());
                return map;
            } else {
                log.warn("本次调账在资金配置中心没有找到该资方校验的线下调账配置：{}", key);
            }
        } else {
            log.warn("本次调账在资金配置中心没有找到该资方校验的配置：{}", key);
        }
        return null;
    }

    private void accountAdjustRuleCheck(AccountRegulationRuleEnum debtTransfer, String position, String adjustDirection,
                                        String planNo, AccountAdjustPlanInfoDto.AdjustComponentInfo adjustComponentInfo) {
        String component = adjustComponentInfo.getComponents().getDesc();
        Integer adjustAmount = adjustComponentInfo.getAdjustAmount();
        if (AccountRegulationRuleEnum.ALL_UNSUPPORTED.equals(debtTransfer)) {
            log.error("资金配置中心调账规则不允许债转{}的分期对{}调账！{}:{}:{}", position, component, planNo, adjustDirection, adjustAmount);
            Checker.throwClientException(String.format("资金配置中心调账规则不允许债转%s的分期对%s调账！分期:%s", position, component, planNo));
        }
        if (AccountRegulationRuleEnum.ONLY_ADD.equals(debtTransfer) && DirectionEnum.DOWN.name().equals(adjustDirection)) {
            log.error("资金配置中心调账规则不允许债转{}的分期对{}调减！{}:{}:{}", position, component, planNo, adjustDirection, adjustAmount);
            Checker.throwClientException(String.format("资金配置中心调账规则不允许债转%s的分期对%s调减！分期:%s", position, component, planNo));
        }
        if (AccountRegulationRuleEnum.ONLY_SUB.equals(debtTransfer) && DirectionEnum.UP.name().equals(adjustDirection)) {
            log.error("资金配置中心调账规则不允许债转{}的分期对{}调增！{}:{}:{}", position, component, planNo, adjustDirection, adjustAmount);
            Checker.throwClientException(String.format("资金配置中心调账规则不允许债转%s的分期对%s调增！分期:%s", position, component, planNo));
        }
    }

    /**
     * 调账校验资金配置中心-客户维度
     *
     * @param debtTransfer
     * @param position
     * @param adjustDirection
     * @param planNo
     * @param adjustComponentInfo
     */
    private boolean accountAdjustRuleCheckByCustomer(AccountRegulationRuleEnum debtTransfer,
                                                     String position, String adjustDirection,
                                                     String planNo,
                                                     CapitalRuleReqBo.AdjustOrder.AdjustComponent adjustComponentInfo,
                                                     StringBuffer errorMsg) {
        String component = adjustComponentInfo.getComponents().getDesc();

        if (AccountRegulationRuleEnum.ALL_UNSUPPORTED.equals(debtTransfer)) {
            errorMsg.append(String.format("资金配置中心调账规则不允许债转%s的分期对%s调账！分期:%s", position, component, planNo));
            log.warn("{}",errorMsg);
            return true;
        }
        if (AccountRegulationRuleEnum.ONLY_ADD.equals(debtTransfer) && DirectionEnum.DOWN.name().equals(adjustDirection)) {
            errorMsg.append(String.format("资金配置中心调账规则不允许债转%s的分期对%s调减！分期:%s", position, component, planNo));
            log.warn("{}",errorMsg);
            return true;
        }
        if (AccountRegulationRuleEnum.ONLY_SUB.equals(debtTransfer) && DirectionEnum.UP.name().equals(adjustDirection)) {
            errorMsg.append(String.format("资金配置中心调账规则不允许债转%s的分期对%s调增！分期:%s", position, component, planNo));
            log.warn("{}",errorMsg);
            return true;
        }
        return false;
    }


    public AdjustOrderCalculateResp getStagePlanFeeDetails(AccountAdjustTrialReq accountAdjustTrialReq, LoanInfoNewItemFeign loanInfoNewItemFeign) {
        AdjustOrderCalculateReq adjustOrderCalculateReq = transToAdjustOrderCalculateReq(accountAdjustTrialReq, loanInfoNewItemFeign);
        AdjustOrderCalculateResp adjustOrderCalculateResp = adjustOrderFeignClient.adjustOrderCalculate(adjustOrderCalculateReq);
        boolean flag = adjustOrderCalculateReq == null || CollectionUtils.isEmpty(adjustOrderCalculateReq.getPlanInfos());
        Checker.checkAndThrowException(flag, "调账试算结果异常!!");
        return adjustOrderCalculateResp;
    }

    private AdjustOrderCalculateReq transToAdjustOrderCalculateReq(AccountAdjustTrialReq accountAdjustTrialReq, LoanInfoNewItemFeign loanInfoNewItemFeign) {
        AdjustOrderCalculateReq adjustOrderCalculateReq = new AdjustOrderCalculateReq();
        List<AdjustOrderCalculateReq.PlanInfo> planInfos = Lists.newArrayList();
        List<AdjustComponentDetail> adjustComponentDetails = Lists.newArrayList();
        // 方便后续扩展使用
        String adjustDirection = accountAdjustTrialReq.getAdjustDirection();
        buildAccountAdjustTotal(ComponentsEnum.FEE, accountAdjustTrialReq.getTotalAdjustFee(), adjustDirection, adjustComponentDetails);
        buildAccountAdjustTotal(ComponentsEnum.LATE_FEE, accountAdjustTrialReq.getTotalAdjustLateFee(), adjustDirection, adjustComponentDetails);
        buildAccountAdjustTotal(ComponentsEnum.INTEREST, accountAdjustTrialReq.getTotalAdjustInterest(), adjustDirection, adjustComponentDetails);
        buildAccountAdjustTotal(ComponentsEnum.WARRANTY_FEE, accountAdjustTrialReq.getTotalAdjustWarrantyFee(), adjustDirection, adjustComponentDetails);
        buildAccountAdjustTotal(ComponentsEnum.EARLY_SETTLE_FEE, accountAdjustTrialReq.getTotalAdjustEarlySettle(), adjustDirection, adjustComponentDetails);
        List<LoanTermNewItemFeign> termList = loanInfoNewItemFeign.getTermList();
        if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(accountAdjustTrialReq.getAdjustDirection())) {
            termList = termList.stream().sorted(Comparator.comparing(LoanTermNewItemFeign::getTermId)).collect(Collectors.toList());
        } else {
            termList = termList.stream().sorted(Comparator.comparing(LoanTermNewItemFeign::getTermId).reversed()).collect(Collectors.toList());
        }
        for (LoanTermNewItemFeign p : termList) {
            AdjustOrderCalculateReq.PlanInfo planInfo = new AdjustOrderCalculateReq.PlanInfo();
            planInfo.setStagePlanNo(p.getTermId());
            Map<String, LoanBnpNewItemFeign> collect = p.getBnpList().stream().collect(Collectors
                    .toMap(LoanBnpNewItemFeign::getBnpType, Function.identity()));
            LoanBnpNewItemFeign fee = collect.get(BnpTypeEnum.INTEREST.name());
            LoanBnpNewItemFeign interest = collect.get(BnpTypeEnum.PENALTY.name());
            LoanBnpNewItemFeign lateFee = collect.get(BnpTypeEnum.LATE_FEE.name());
            LoanBnpNewItemFeign warrantyFee = collect.get(BnpTypeEnum.GUARANTEE_FEE.name());
            LoanBnpNewItemFeign prepaymentFee = collect.get(BnpTypeEnum.ADV_SETTLE_FEE.name());

            planInfo.setFee(getIngredientUnPayAmt(fee));
            planInfo.setAdjustDownTotalFee(getIngredientAdjustAmt(fee));

            planInfo.setInterest(getIngredientUnPayAmt(interest));
            planInfo.setAdjustDownTotalInterest(getIngredientAdjustAmt(interest));

            planInfo.setLateFee(getIngredientUnPayAmt(lateFee));
            planInfo.setAdjustDownTotalLateFee(getIngredientAdjustAmt(lateFee));

            planInfo.setWarrantyFee(getIngredientUnPayAmt(warrantyFee));
            planInfo.setAdjustDownTotalWarrantyFee(getIngredientAdjustAmt(warrantyFee));

            planInfo.setEarlySettleFee(getIngredientUnPayAmt(prepaymentFee));
            planInfo.setAdjustDownTotalEarlySettleFee(getIngredientAdjustAmt(prepaymentFee));

            planInfos.add(planInfo);
        }
        adjustOrderCalculateReq.setPlanInfos(planInfos);
        adjustOrderCalculateReq.setComponentDetails(adjustComponentDetails);
        adjustOrderCalculateReq.setOrderNo(loanInfoNewItemFeign.getBillNo());
        return adjustOrderCalculateReq;
    }

    private int getIngredientUnPayAmt(LoanBnpNewItemFeign ingredient) {
        return ingredient.getUnpaidAmt() != null ? ingredient.getUnpaidAmt().intValue() : 0;
    }

    private int getIngredientAdjustAmt(LoanBnpNewItemFeign ingredient) {
        return ingredient.getAdjAmt() != null ? (ingredient.getAdjAmt().intValue() > 0 ? ingredient.getAdjAmt().intValue() : 0) : 0;
    }

    private void buildAccountAdjustTotal(ComponentsEnum componentsEnum, Integer amount, String
            direction, List<AdjustComponentDetail> adjustComponentDetails) {
        if (amount <= 0) {
            return;
        }
        AdjustComponentDetail adjustComponentDetail = new AdjustComponentDetail();
        adjustComponentDetail.setComponents(componentsEnum);
        adjustComponentDetail.setDirection(EnumUtils.getEnum(DirectionEnum.class, direction));
        adjustComponentDetail.setAmount(amount);
        adjustComponentDetails.add(adjustComponentDetail);
    }

    private void checkStagePlanDoing(List<String> planNos) {
        List<AccountAdjustTransLog> transLogs = accountAdjustTransLogRepository.queryRecordByStagePlanNos(planNos);
        List<AccountAdjustTransLog> adjustTransDoing = transLogs.stream().filter(v -> WorkOrderLockEnum.DOING.name()
                .equals(v.getStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(adjustTransDoing)) {
            log.info("{}分期正在调整处理中", adjustTransDoing.get(0).getStagePlanNo());
            throw new CjjClientException(12001, "{}分期正在调整处理中，请稍后重试", adjustTransDoing.get(0).getStagePlanNo());
        }
    }

    /**
     * 参数组装
     *
     * @param workOrderReq                请求参数
     * @param ordersInfos                  订单信息
     * @param totalLeftPrincipal          本金
     * @param accountAdjustWorkOrderExtBO 调账扩展字段BO
     * @return
     */
    private AccountAdjustBo buildAccountAdjustBo(AccountAdjustWorkOrderReq workOrderReq,
                                                 List<LoanInfoNewItemFeign> ordersInfos,
                                                 int totalLeftPrincipal,
                                                 AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO) {
        AccountAdjustBo bo = new AccountAdjustBo();
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST);
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = buildAccountAdjustWorkOrderInfo(workOrderReq, ordersInfos.get(0).getUid(), totalLeftPrincipal, workOrderNo, accountAdjustWorkOrderExtBO);
        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = buildAccountAdjustTransLogInfos(workOrderReq, ordersInfos, workOrderNo);
        List<AccountAdjustBo.AccountAdjustFeeAccountInfo> feeAccountInfos = buildAccountAdjustFeeAccountInfos(ordersInfos, accountAdjustTransLogInfos);
        bo.setAccountAdjustTransLogInfos(accountAdjustTransLogInfos);
        bo.setAccountAdjustFeeAccountInfos(feeAccountInfos);
        bo.setAccountAdjustWorkOrderInfo(accountAdjustWorkOrderInfo);
        bo.setOrderNo(accountAdjustWorkOrderInfo.getStageOrderNo());
        return bo;
    }

    /**
     * 调账入库前参数组装-客户维度
     *
     * @param startWorkOrderReq           请求参数
     * @param byUidBillsV2                订单信息
     * @param totalLeftPrincipal          本金
     * @param accountAdjustWorkOrderExtBO 调账扩展字段BO
     * @return
     */
    public AccountAdjustBo buildAccountAdjustBoByCustomer(StartWorkOrderReq startWorkOrderReq,
                                                          TnqBillRespFeignV2 byUidBillsV2,
                                                          int totalLeftPrincipal,
                                                          AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO) {
        AccountAdjustBo bo = new AccountAdjustBo();
        String workOrderNo = workOrderNoProduceUtil.getWorkOrderNo(WorkOrderTypeEnum.ACCOUNT_ADJUST);
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = buildAccountAdjustWorkOrderInfoByCustomer(startWorkOrderReq,
                byUidBillsV2, totalLeftPrincipal, workOrderNo, accountAdjustWorkOrderExtBO);
        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = buildAccountAdjustTransLogInfosByCustomer(startWorkOrderReq,
                byUidBillsV2, workOrderNo);
        bo.setAccountAdjustTransLogInfos(accountAdjustTransLogInfos);
        bo.setAccountAdjustWorkOrderInfo(accountAdjustWorkOrderInfo);
        bo.setOrderNo(accountAdjustWorkOrderInfo.getStageOrderNo());
        return bo;
    }

    public List<AccountAdjustBo.AccountAdjustFeeAccountInfo> buildAccountAdjustFeeAccountInfos(List<LoanInfoNewItemFeign> ordersInfos,
                                                                                               List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos) {
        List<AccountAdjustBo.AccountAdjustFeeAccountInfo> allFeeAccountInfos = new ArrayList<>();
        Map<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> orderGroup = accountAdjustTransLogInfos.stream().collect(Collectors.groupingBy(a->a.getStageOrderNo()));
        for (LoanInfoNewItemFeign ordersInfo : ordersInfos) {
            List<AccountAdjustBo.AccountAdjustFeeAccountInfo> feeAccountInfos = new ArrayList<>();
            List<AccountAdjustBo.AccountAdjustTransLogInfo> adjustTransLogs = orderGroup.get(ordersInfo.getBillNo());
            Map<String, AccountAdjustBo.AccountAdjustTransLogInfo> transLogInfoMap = adjustTransLogs.stream()
                    .collect(Collectors.toMap(a -> a.getStagePlanNo(), Function.identity()));
            List<String> allPlanNos = new ArrayList<>(transLogInfoMap.keySet());
            feeAccountInfos.addAll(accountAdjustProxy.queryFeeRecordByStagePlanNos(allPlanNos));
            //原来就有的数据,直接更新
            feeAccountInfos.forEach(v -> {
                allPlanNos.remove(v.getStagePlanNo());
                AccountAdjustBo.AccountAdjustTransLogInfo logInfo = transLogInfoMap.get(v.getStagePlanNo());
                if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(logInfo.getFeeDirection())) {
                    v.setFee(v.getFee() + logInfo.getFee());
                    v.setLateFee(v.getLateFee() + logInfo.getLateFee());
                    v.setInterest(v.getInterest() + logInfo.getInterest());
                    v.setWarrantyFee(v.getWarrantyFee() + logInfo.getWarrantyFee());
                    v.setAmcFee(AmountUtil.null2Zero(v.getAmcFee()) + AmountUtil.null2Zero(logInfo.getAmcFee()));
                    v.setEarlySettle(v.getEarlySettle() + logInfo.getEarlySettle());
                } else {
                    v.setFee(v.getFee() - logInfo.getFee());
                    v.setLateFee(v.getLateFee() - logInfo.getLateFee());
                    v.setInterest(v.getInterest() - logInfo.getInterest());
                    v.setWarrantyFee(v.getWarrantyFee() - logInfo.getWarrantyFee());
                    v.setAmcFee(AmountUtil.null2Zero(v.getAmcFee()) - AmountUtil.null2Zero(logInfo.getAmcFee()));
                    v.setEarlySettle(v.getEarlySettle() - logInfo.getEarlySettle());
                }
            });
            RiskAccountReq riskAccountReq = new RiskAccountReq();
            riskAccountReq.setBusinessTypes(Arrays.asList(ordersInfo.getBusinessType()));
            riskAccountReq.setUid(ordersInfo.getUid());
            List<RiskAccountResp> riskAccountResps = creditAccountFeignClient.riskAccountList(riskAccountReq);
            String accountNo = null;
            if (CollectionUtils.isNotEmpty(riskAccountResps)) {
                accountNo = riskAccountResps.get(0).getAccountNo();
            }
            String finalAccountNo = accountNo;
            //新的 直接插入
            allPlanNos.forEach(v -> {
                AccountAdjustBo.AccountAdjustTransLogInfo logInfo = transLogInfoMap.get(v);
                AccountAdjustBo.AccountAdjustFeeAccountInfo accountAdjustFeeAccountInfo = new AccountAdjustBo.AccountAdjustFeeAccountInfo();
                if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(logInfo.getFeeDirection())) {
                    accountAdjustFeeAccountInfo.setFee(logInfo.getFee());
                    accountAdjustFeeAccountInfo.setLateFee(logInfo.getLateFee());
                    accountAdjustFeeAccountInfo.setInterest(logInfo.getInterest());
                    accountAdjustFeeAccountInfo.setWarrantyFee(logInfo.getWarrantyFee());
                    accountAdjustFeeAccountInfo.setAmcFee(logInfo.getAmcFee());
                    accountAdjustFeeAccountInfo.setEarlySettle(logInfo.getEarlySettle());
                } else {
                    accountAdjustFeeAccountInfo.setFee(-logInfo.getFee());
                    accountAdjustFeeAccountInfo.setLateFee(-logInfo.getLateFee());
                    accountAdjustFeeAccountInfo.setInterest(-logInfo.getInterest());
                    accountAdjustFeeAccountInfo.setWarrantyFee(-logInfo.getWarrantyFee());
                    accountAdjustFeeAccountInfo.setAmcFee(-AmountUtil.null2Zero(logInfo.getWarrantyFee()));
                    accountAdjustFeeAccountInfo.setEarlySettle(-logInfo.getEarlySettle());
                }
                accountAdjustFeeAccountInfo.setStagePlanNo(v);
                accountAdjustFeeAccountInfo.setStageOrderNo(logInfo.getStageOrderNo());
                accountAdjustFeeAccountInfo.setUid(logInfo.getUid());
                accountAdjustFeeAccountInfo.setAccountNo(finalAccountNo);
                accountAdjustFeeAccountInfo.setBankName(BankEnum.valueOf(ordersInfo.getBank()).getBankName());
                feeAccountInfos.add(accountAdjustFeeAccountInfo);
            });
            allFeeAccountInfos.addAll(feeAccountInfos);
        }
        return allFeeAccountInfos;
    }


    public List<AccountAdjustBo.AccountAdjustFeeAccountInfo> buildAccountAdjustFeeAccountInfos(LoanInfoNewItemFeignV2 ordersInfo,
                                                                                               List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos) {
        Map<String, AccountAdjustBo.AccountAdjustTransLogInfo> transLogInfoMap = accountAdjustTransLogInfos.stream()
                .collect(Collectors.toMap(a -> a.getStagePlanNo(), Function.identity()));
        List<String> allPlanNos = new ArrayList<>(transLogInfoMap.keySet());
        List<AccountAdjustBo.AccountAdjustFeeAccountInfo> feeAccountInfos = new ArrayList<>();
        feeAccountInfos.addAll(accountAdjustProxy.queryFeeRecordByStagePlanNos(allPlanNos));
        //原来就有的数据,直接更新
        feeAccountInfos.forEach(v -> {
            allPlanNos.remove(v.getStagePlanNo());
            AccountAdjustBo.AccountAdjustTransLogInfo logInfo = transLogInfoMap.get(v.getStagePlanNo());
            if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(logInfo.getFeeDirection())) {
                v.setFee(v.getFee() + logInfo.getFee());
                v.setLateFee(v.getLateFee() + logInfo.getLateFee());
                v.setInterest(v.getInterest() + logInfo.getInterest());
                v.setWarrantyFee(v.getWarrantyFee() + logInfo.getWarrantyFee());
                v.setEarlySettle(v.getEarlySettle() + logInfo.getEarlySettle());
            } else {
                v.setFee(v.getFee() - logInfo.getFee());
                v.setLateFee(v.getLateFee() - logInfo.getLateFee());
                v.setInterest(v.getInterest() - logInfo.getInterest());
                v.setWarrantyFee(v.getWarrantyFee() - logInfo.getWarrantyFee());
                v.setEarlySettle(v.getEarlySettle() - logInfo.getEarlySettle());
            }
        });
        RiskAccountReq riskAccountReq = new RiskAccountReq();
        riskAccountReq.setBusinessTypes(Arrays.asList(ordersInfo.getBusinessType()));
        riskAccountReq.setUid(ordersInfo.getUid());
        List<RiskAccountResp> riskAccountResps = creditAccountFeignClient.riskAccountList(riskAccountReq);
        String accountNo = null;
        if (CollectionUtils.isNotEmpty(riskAccountResps)) {
            accountNo = riskAccountResps.get(0).getAccountNo();
        }
        String finalAccountNo = accountNo;
        //新的 直接插入
        allPlanNos.forEach(v -> {
            AccountAdjustBo.AccountAdjustTransLogInfo logInfo = transLogInfoMap.get(v);
            AccountAdjustBo.AccountAdjustFeeAccountInfo accountAdjustFeeAccountInfo = new AccountAdjustBo.AccountAdjustFeeAccountInfo();
            if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(logInfo.getFeeDirection())) {
                accountAdjustFeeAccountInfo.setFee(logInfo.getFee());
                accountAdjustFeeAccountInfo.setLateFee(logInfo.getLateFee());
                accountAdjustFeeAccountInfo.setInterest(logInfo.getInterest());
                accountAdjustFeeAccountInfo.setWarrantyFee(logInfo.getWarrantyFee());
                accountAdjustFeeAccountInfo.setEarlySettle(logInfo.getEarlySettle());
            } else {
                accountAdjustFeeAccountInfo.setFee(-logInfo.getFee());
                accountAdjustFeeAccountInfo.setLateFee(-logInfo.getLateFee());
                accountAdjustFeeAccountInfo.setInterest(-logInfo.getInterest());
                accountAdjustFeeAccountInfo.setWarrantyFee(-logInfo.getWarrantyFee());
                accountAdjustFeeAccountInfo.setEarlySettle(-logInfo.getEarlySettle());
            }
            accountAdjustFeeAccountInfo.setStagePlanNo(v);
            accountAdjustFeeAccountInfo.setStageOrderNo(logInfo.getStageOrderNo());
            accountAdjustFeeAccountInfo.setUid(logInfo.getUid());
            accountAdjustFeeAccountInfo.setAccountNo(finalAccountNo);
            accountAdjustFeeAccountInfo.setBankName(BankEnum.valueOf(ordersInfo.getBank()).getBankName());
            feeAccountInfos.add(accountAdjustFeeAccountInfo);
        });
        return feeAccountInfos;
    }


    private List<AccountAdjustBo.AccountAdjustTransLogInfo> buildAccountAdjustTransLogInfos(AccountAdjustWorkOrderReq workOrderReq,
                                                                                            List<LoanInfoNewItemFeign> ordersInfos,
                                                                                            String workOrderNo) {
        Map<String, LoanInfoNewItemFeign> orderMap = new HashMap<>();
        ordersInfos.forEach(order-> order.getTermList().forEach(term-> orderMap.put(term.getTermId(), order)));
        // 成分
        Map<String, Map<String, LoanBnpNewItemFeign>> planInfoMap = ordersInfos.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(Collection::stream).collect(Collectors
                .toMap(LoanTermNewItemFeign::getTermId, t -> t.getBnpList().stream().collect(Collectors
                        .toMap(LoanBnpNewItemFeign::getBnpType, Function.identity()))));
        // 分期
        Map<String, LoanTermNewItemFeign> planMap = ordersInfos.stream().map(LoanInfoNewItemFeign::getTermList).flatMap(Collection::stream).collect(Collectors.toMap(LoanTermNewItemFeign::getTermId, Function.identity()));
        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = Lists.newArrayList();
        for (AccountAdjustPlanInfoDto planInfo : workOrderReq.getPlanInfos()) {
            Map<ComponentsEnum, AccountAdjustPlanInfoDto.AdjustComponentInfo> ingredientMap = planInfo.getAdjustComponentInfos().stream()
                    .collect(Collectors.toMap(AccountAdjustPlanInfoDto.AdjustComponentInfo::getComponents, Function.identity()));
            Map<String, LoanBnpNewItemFeign> itemFeignMap = planInfoMap.get(planInfo.getStagePlanNo());
            LoanTermNewItemFeign termNewItemFeign = planMap.get(planInfo.getStagePlanNo());

            AccountAdjustTransLogExtend extend = new AccountAdjustTransLogExtend();
            extend.setExceedStatus(planInfo.getExceedStatus());
            extend.setObtainedLabel(planInfo.getObtainedLabel());
            int adjustWarrantyFee = ingredientMap.get(ComponentsEnum.WARRANTY_FEE).getAdjustAmount();
            //双保费计算
            List<LoanSubBnpNewItemFeign> subComponents = termNewItemFeign.getSubBnpList();
            if (CollectionUtils.isNotEmpty(subComponents) && adjustWarrantyFee > 0) {
                accountAdjustTransLogRepository.getSubWarrantyFeeAdjustDetail(adjustWarrantyFee, extend, workOrderReq.getAdjustDirection(), subComponents);
            }

            LoanInfoNewItemFeign orderInfo = orderMap.get(planInfo.getStagePlanNo());
            // 逾期天数
            Integer OverdueDays = DateUtil.differenceDay(termNewItemFeign.getPmtDueDate().getTime());
            AccountAdjustBo.AccountAdjustTransLogInfo accountAdjustTransLogInfo = AccountAdjustBo.AccountAdjustTransLogInfo
                    .builder()
                    .workOrderLockEnum(WorkOrderLockEnum.DOING)
                    .workOrderNo(workOrderNo)
                    .uid(orderInfo.getUid())
                    .feeDirection(workOrderReq.getAdjustDirection())
                    .interestDirection(workOrderReq.getAdjustDirection())
                    .lateFeeDirection(workOrderReq.getAdjustDirection())
                    .warrantyFeeDirection(workOrderReq.getAdjustDirection())
                    .amcFeeDirection(workOrderReq.getAdjustDirection())
                    .principalDirection(workOrderReq.getAdjustDirection())
                    .fee(ingredientMap.get(ComponentsEnum.FEE).getAdjustAmount())
                    .interest(ingredientMap.get(ComponentsEnum.INTEREST).getAdjustAmount())
                    .lateFee(ingredientMap.get(ComponentsEnum.LATE_FEE).getAdjustAmount())
                    .warrantyFee(adjustWarrantyFee)
                    .amcFee(ingredientMap.get(ComponentsEnum.AMC_FEE) != null ? ingredientMap.get(ComponentsEnum.AMC_FEE).getAdjustAmount() : 0)
                    .earlySettle(ingredientMap.get(ComponentsEnum.EARLY_SETTLE_FEE).getAdjustAmount())
                    .principal(0)
                    .rawFee(ingredientMap.get(ComponentsEnum.FEE).getLeftAmount())
                    .rawInterest(ingredientMap.get(ComponentsEnum.INTEREST).getLeftAmount())
                    .rawLateFee(ingredientMap.get(ComponentsEnum.LATE_FEE).getLeftAmount())
                    .rawWarrantyFee(ingredientMap.get(ComponentsEnum.WARRANTY_FEE).getLeftAmount())
                    .rawAmcFee(ingredientMap.get(ComponentsEnum.AMC_FEE) != null ? ingredientMap.get(ComponentsEnum.AMC_FEE).getLeftAmount() : 0)
                    .rawEarlySettle(ingredientMap.get(ComponentsEnum.EARLY_SETTLE_FEE).getLeftAmount())
                    //已调减金额为正，调增为负
                    .downFee(getDownAmount(itemFeignMap, ComponentsEnum.FEE))
                    .downInterest(getDownAmount(itemFeignMap, ComponentsEnum.INTEREST))
                    .downLateFee(getDownAmount(itemFeignMap, ComponentsEnum.LATE_FEE))
                    .downWarrantyFee(getDownAmount(itemFeignMap, ComponentsEnum.WARRANTY_FEE))
                    .downEarlySettle(getDownAmount(itemFeignMap, ComponentsEnum.EARLY_SETTLE_FEE))
                    .downAmcFee(getDownAmount(itemFeignMap, ComponentsEnum.AMC_FEE))
                    .stageOrderNo(orderInfo.getBillNo())
                    .stagePlanNo(planInfo.getStagePlanNo())
                    .extend(JSON.toJSONString(extend))
                    .stageOverdueDays(OverdueDays)
                    .build();
            accountAdjustTransLogInfos.add(accountAdjustTransLogInfo);
        }
        return accountAdjustTransLogInfos;
    }

    /**
     * 客户维度
     */
    private List<AccountAdjustBo.AccountAdjustTransLogInfo> buildAccountAdjustTransLogInfosByCustomer(StartWorkOrderReq startWorkOrderReq,
                                                                                                      TnqBillRespFeignV2 byUidBillsV2,
                                                                                                      String workOrderNo) {
        String uid = byUidBillsV2.getLoanList().get(0).getUid();
        String adjustDirection = startWorkOrderReq.getAdjustDirection().name();
        // 成分
        Map<String, Map<String, Map<String, LoanBnpNewItemFeignV2>>> orderMap = byUidBillsV2.getLoanList().stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, t -> t.getTermList().stream()
                        .collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermId,
                                t1 -> t1.getBnpList().stream().collect(Collectors.toMap(LoanBnpNewItemFeignV2::getBnpType, Function.identity()))))));

        // 分期
        Map<String, LoanTermNewItemFeignV2> planMap = Maps.newHashMap();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : byUidBillsV2.getLoanList()) {
            for (LoanTermNewItemFeignV2 termNewItemFeignV2 : loanInfoNewItemFeignV2.getTermList()) {
                planMap.put(termNewItemFeignV2.getTermId(), termNewItemFeignV2);
            }
        }

        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = Lists.newArrayList();
        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            String stageOrderNo = accountAdjustTrial.getOrderNo();
            Map<String, Map<String, LoanBnpNewItemFeignV2>> planInfoMap = orderMap.get(stageOrderNo);
            for (StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfo : accountAdjustTrial.getStagePlanInfoList()) {
                Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> ingredientMap = planInfo.getAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo::getComponents, Function.identity()));

                Map<String, LoanBnpNewItemFeignV2> itemFeignMap = planInfoMap.get(planInfo.getStagePlanNo());
                LoanTermNewItemFeignV2 termNewItemFeign = planMap.get(planInfo.getStagePlanNo());
                // 逾期天数
                Integer OverdueDays = DateUtil.differenceDay(termNewItemFeign.getPmtDueDate().getTime());
                //扩展字段
                AccountAdjustTransLogExtend extend = new AccountAdjustTransLogExtend();
                extend.setExceedStatus(planInfo.getExceedStatus());
                extend.setObtainedLabel(planInfo.getObtainedLabel());
                int adjustWarrantyFee = getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.WARRANTY_FEE);
                //双保费计算
                List<LoanSubBnpNewItemFeign> subComponents = termNewItemFeign.getSubBnpList();
                if (CollectionUtils.isNotEmpty(subComponents) && adjustWarrantyFee > 0) {
                    accountAdjustTransLogRepository.getSubWarrantyFeeAdjustDetail(adjustWarrantyFee, extend, startWorkOrderReq.getAdjustDirection().name(), subComponents);
                }

                AccountAdjustBo.AccountAdjustTransLogInfo accountAdjustTransLogInfo = AccountAdjustBo.AccountAdjustTransLogInfo
                        .builder()
                        .workOrderLockEnum(WorkOrderLockEnum.DOING)
                        .workOrderNo(workOrderNo)
                        .uid(uid)
                        .feeDirection(adjustDirection)
                        .interestDirection(adjustDirection)
                        .lateFeeDirection(adjustDirection)
                        .warrantyFeeDirection(adjustDirection)
                        .amcFeeDirection(adjustDirection)
                        .principalDirection(adjustDirection)
                        .fee(getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.FEE))
                        .interest(getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.INTEREST))
                        .lateFee(getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.LATE_FEE))
                        .warrantyFee(adjustWarrantyFee)
                        .amcFee(getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.AMC_FEE))
                        .earlySettle(getComponentsEnumAdjustAmount(ingredientMap, ComponentsEnum.EARLY_SETTLE_FEE))
                        .principal(0)
                        .rawFee(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.FEE))
                        .rawInterest(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.INTEREST))
                        .rawLateFee(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.LATE_FEE))
                        .rawWarrantyFee(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.WARRANTY_FEE))
                        .rawAmcFee(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.AMC_FEE))
                        .rawEarlySettle(getComponentsEnumLeftAmount(ingredientMap, ComponentsEnum.EARLY_SETTLE_FEE))
                        //已调减金额为正，调增为负
                        .downFee(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.FEE))
                        .downInterest(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.INTEREST))
                        .downLateFee(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.LATE_FEE))
                        .downWarrantyFee(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.WARRANTY_FEE))
                        .downAmcFee(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.AMC_FEE))
                        .downEarlySettle(getDownAmountByCustomer(itemFeignMap, ComponentsEnum.EARLY_SETTLE_FEE))
                        .stageOrderNo(stageOrderNo)
                        .stagePlanNo(planInfo.getStagePlanNo())
                        .extend(JSON.toJSONString(extend))
                        .stageOverdueDays(OverdueDays)
                        .build();
                accountAdjustTransLogInfos.add(accountAdjustTransLogInfo);
            }
        }
        return accountAdjustTransLogInfos;
    }

    private int getComponentsEnumAdjustAmount(Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> ingredientMap, ComponentsEnum componentsEnum) {
        if (Objects.isNull(ingredientMap.get(componentsEnum))) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(ingredientMap.get(componentsEnum).getAmount());
    }

    private int getComponentsEnumLeftAmount(Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> ingredientMap, ComponentsEnum componentsEnum) {
        if (Objects.isNull(ingredientMap.get(componentsEnum))) {
            return 0;
        }
        return ingredientMap.get(componentsEnum).getLeftAmount();
    }

    private AccountAdjustBo.AccountAdjustWorkOrderInfo buildAccountAdjustWorkOrderInfo(AccountAdjustWorkOrderReq workOrderReq,
                                                                                       String uid,
                                                                                       int totalLeftPrincipal,
                                                                                       String workOrderNo,
                                                                                       AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO) {
        CustomerInfoRes customerInfo = personasFeignClientProxy.findCustomer(uid);
        JSONObject extend = new JSONObject();
        extend.put(Constants.NAME, customerInfo.getName());
        extend.put(Constants.IDENTIFICATION_NO, customerInfo.getIdentificationNo());
        extend.put(Constants.MOBILE, customerInfo.getMobile());
/*      多订单调账不记录订单维度信息
        extend.put(Constants.BANK_NAME, ordersInfo.getBank());
        extend.put(Constants.EXCEED_STATUS, ordersInfo.getExceedStatus());
        extend.put(Constants.ASSET_ID, ordersInfo.getAssetId());
*/
        extend.put(Constants.CUSTOMER_NO, customerInfo.getCustomerNo());
        extend.put(Constants.UID, uid);
        List<String> annexPaths = workOrderReq.getAnnexPaths();
        extend.put(Constants.ANNEX_PATH, getAppendPath(annexPaths).toString());
        return AccountAdjustBo.AccountAdjustWorkOrderInfo
                .builder()
                .stageOrderNo(workOrderReq.getStageOrderNo())
                .orderReason(workOrderReq.getDescription())
                .workOrderNo(workOrderNo)
                .workOrderStatusEnum(WorkOrderStatusEnum.PENDING)
                .operator(ParameterThreadLocal.getName())
                .operatorDate(new Date())
                .reason(workOrderReq.getAdjustType() + "_" + workOrderReq.getAdjustReason())
                .adjustDirection(workOrderReq.getAdjustDirection())
                .fee(workOrderReq.getTotalAdjustFee())
                .interest(workOrderReq.getTotalAdjustInterest())
                .lateFee(workOrderReq.getTotalAdjustLateFee())
                .warrantyFee(workOrderReq.getTotalAdjustWarrantyFee())
                .amcFee(workOrderReq.getTotalAdjustAmcFee())
                .earlySettle(workOrderReq.getTotalAdjustEarlySettle())
                .principal(0)
                .rawFee(workOrderReq.getTotalLeftFee())
                .rawLateFee(workOrderReq.getTotalLeftLateFee())
                .rawInterest(workOrderReq.getTotalLeftInterest())
                .rawWarrantyFee(workOrderReq.getTotalLeftWarrantyFee())
                .rawAmcFee(workOrderReq.getTotalLeftAmcFee())
                .rawEarlySettle(workOrderReq.getTotalLeftEarlySettle())
                .rawPrincipal(totalLeftPrincipal)
                .extend(extend.toJSONString())
                .overdueDays(accountAdjustWorkOrderExtBO.getOverdueDays())
                .expireDayAutoAdjust(accountAdjustWorkOrderExtBO.getExpireDayAutoAdjust())
                .adjustDimension(accountAdjustWorkOrderExtBO.getAdjustDimension())
                .adjustSource(accountAdjustWorkOrderExtBO.getAdjustSource())
                .build();
    }


    /**
     * 客户维度
     */
    private AccountAdjustBo.AccountAdjustWorkOrderInfo buildAccountAdjustWorkOrderInfoByCustomer(StartWorkOrderReq startWorkOrderReq,
                                                                                                 TnqBillRespFeignV2 byUidBillsV2,
                                                                                                 int totalLeftPrincipal,
                                                                                                 String workOrderNo,
                                                                                                 AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO) {
        // 调整总手续费变化量,调整总滞纳金变化量,调整总罚息变化量,调整总担保费变化量, 调整总资产管理咨询费变化量, 调整总提前结清手续费
        int fee = 0, lateFee = 0, interest = 0, warrantyFee = 0, amcFee = 0, earlySettle = 0;
        // 剩余应还利息,剩余应还滞纳金,剩余应还罚息, 剩余应还担保金, 剩余应还资产管理咨询费, 剩余应还提前结清手续费
        int rawFee = 0, rawLateFee = 0, rawInterest = 0, rawWarrantyFee = 0, rawAmcFee = 0, rawEarlySettle = 0;

        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            rawFee += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftFee());
            rawLateFee += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftLateFee());
            rawInterest += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftInterest());
            rawWarrantyFee += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftWarrantyFee());
            rawEarlySettle += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftEarlySettle());
            rawAmcFee += IntegerUtil.nullToZeroInt(accountAdjustTrial.getTotalLeftAmcFee());

            // 汇总订单每个成分的调账金额
            for (StartWorkOrderReq.AccountAdjustTrial.PlanInfos planInfos : accountAdjustTrial.getStagePlanInfoList()) {
                Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> bnpMap = planInfos.getAdjustComponentInfos().stream()
                        .collect(Collectors.toMap(StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo::getComponents, Function.identity()));
                fee += getAdjustAmount(bnpMap, ComponentsEnum.FEE);
                lateFee += getAdjustAmount(bnpMap, ComponentsEnum.LATE_FEE);
                interest += getAdjustAmount(bnpMap, ComponentsEnum.INTEREST);
                warrantyFee += getAdjustAmount(bnpMap, ComponentsEnum.WARRANTY_FEE);
                amcFee += getAdjustAmount(bnpMap, ComponentsEnum.AMC_FEE);
                earlySettle += getAdjustAmount(bnpMap, ComponentsEnum.EARLY_SETTLE_FEE);
            }
        }
        // 获取客户信息
        CustomerInfoRes customerInfo = personasFeignClientProxy.findCustomer(byUidBillsV2.getLoanList().get(0).getUid());
        JSONObject extend = new JSONObject();

        // 客户名称
        extend.put(Constants.NAME, customerInfo.getName());
        extend.put(Constants.IDENTIFICATION_NO, customerInfo.getIdentificationNo());
        extend.put(Constants.MOBILE, customerInfo.getMobile());
//        extend.put(Constants.EXCEED_STATUS, ordersInfo.getExceedStatus());
//        extend.put(Constants.ASSET_ID, ordersInfo.getAssetId());
        // bank
//        extend.put(Constants.BANK_NAME, ordersInfo.getBank());
        extend.put(Constants.CUSTOMER_NO, customerInfo.getCustomerNo());
        extend.put(Constants.UID, byUidBillsV2.getLoanList().get(0).getUid());
        List<String> annexPaths = startWorkOrderReq.getAnnexPaths();
        extend.put(Constants.ANNEX_PATH, getAppendPath(annexPaths).toString());
        extend.put(Constants.ANNEX_SOURCE, startWorkOrderReq.getAnnexSource());
        String operator = StringUtils.isNotEmpty(startWorkOrderReq.getOperator())?startWorkOrderReq.getOperator():ParameterThreadLocal.getName();
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = AccountAdjustBo.AccountAdjustWorkOrderInfo
                .builder()
                .orderReason(startWorkOrderReq.getDescription())
                .workOrderNo(workOrderNo)
                .workOrderStatusEnum(WorkOrderStatusEnum.PENDING)
                .operator(operator)
                .operatorDate(new Date())
                .reason(startWorkOrderReq.getAdjustType() + "_" + startWorkOrderReq.getAdjustReason())
                .adjustDirection(startWorkOrderReq.getAdjustDirection().name())
                .fee(fee)
                .interest(interest)
                .lateFee(lateFee)
                .warrantyFee(warrantyFee)
                .amcFee(amcFee)
                .earlySettle(earlySettle)
                .principal(0)
                .rawFee(rawFee)
                .rawLateFee(rawLateFee)
                .rawInterest(rawInterest)
                .rawWarrantyFee(rawWarrantyFee)
                .rawAmcFee(rawAmcFee)
                .rawEarlySettle(rawEarlySettle)
                .rawPrincipal(totalLeftPrincipal)
                .extend(extend.toJSONString())
                .overdueDays(accountAdjustWorkOrderExtBO.getOverdueDays())
                .expireDayAutoAdjust(accountAdjustWorkOrderExtBO.getExpireDayAutoAdjust())
                .adjustDimension(accountAdjustWorkOrderExtBO.getAdjustDimension())
                .adjustSource(accountAdjustWorkOrderExtBO.getAdjustSource())
                .systemSource(startWorkOrderReq.getRequestType().getValue())
                .uid(accountAdjustWorkOrderExtBO.getUid())
                .realOperator(startWorkOrderReq.getRealOperator())
                .bizSerial(startWorkOrderReq.getBizSerial())
                .build();
        if (Objects.nonNull(accountAdjustWorkOrderExtBO.getConfirmScenceEnum()))
            accountAdjustWorkOrderInfo.setBusiType(accountAdjustWorkOrderExtBO.getConfirmScenceEnum().name());

        return accountAdjustWorkOrderInfo;
    }

    public int getAdjustAmount(Map<ComponentsEnum, StartWorkOrderReq.AccountAdjustTrial.AdjustComponentInfo> bnpMap, ComponentsEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(bnpMap.get(bnpTypeEnum).getAmount());
    }


    private int getDownAmount(Map<String, LoanBnpNewItemFeign> itemFeignMap, ComponentsEnum components) {
        LoanBnpNewItemFeign loanBnpNewItemFeign = itemFeignMap.get(ingredientEnum.get(components).name());
        if(loanBnpNewItemFeign == null){
            return 0;
        }
        BigDecimal adjAmt = loanBnpNewItemFeign.getAdjAmt();
        return adjAmt == null ? 0 : adjAmt.intValue();
    }

    /**
     * 客户维度
     *
     * @param itemFeignMap
     * @param components
     * @return
     */
    private int getDownAmountByCustomer(Map<String, LoanBnpNewItemFeignV2> itemFeignMap, ComponentsEnum components) {
        LoanBnpNewItemFeignV2 loanBnpNewItemFeignV2 = itemFeignMap.get(ingredientEnum.get(components).name());
        if(loanBnpNewItemFeignV2 == null){
            return 0;
        }
        return IntegerUtil.nullToZeroInt(loanBnpNewItemFeignV2.getAdjAmt());
    }

    private StringBuilder getAppendPath(List<String> annexPaths) {
        StringBuilder stringBuilder = new StringBuilder();
        if (CollectionUtils.isNotEmpty(annexPaths)) {
            for (int i = 0; i < annexPaths.size(); i++) {
                stringBuilder.append(annexPaths.get(i));
                if (i != annexPaths.size() - 1) {
                    stringBuilder.append(",");
                }
            }
        }
        return stringBuilder;
    }

    public void checkOrderStatus(LoanInfoNewItemFeign newOrder) {
        checkStagePlanStatus(newOrder);
        String orderStatus = OrderStatusConverter.loanCore2LoanOrderStatus(newOrder);
        if (stageService.isWriteOffStageOrder(orderStatus)) {
            StageOrderStatusEnum orderStatusEnum = StageOrderStatusEnum.valueOf(orderStatus);
            Checker.throwClientException("当前订单已" + orderStatusEnum.getDescribe() + ",不能调账!");
        }
        newOrder.getTermList().forEach(v -> stageService.checkDeductStagePlanStatus(OrderStatusConverter.termStatus2StagePlanStatus(v)));
    }

    /**
     * 校验订单分期状态（出让，核消，核销处理中不能调账）-客户维度
     *
     * @param isThrowCjjException 是否要往外层抛出异常，查询场景只需要过滤
     */
    public void checkOrderPlanStatusByCustomer(TnqBillRespFeignV2 byUidBillsV2, boolean isThrowCjjException) {
        if (isThrowCjjException) {
            byUidBillsV2.getLoanList().forEach(infoNewItemFeignV2 -> {
                if (CollectionUtils.isNotEmpty(infoNewItemFeignV2.getTermList())) {
                    infoNewItemFeignV2.getTermList().forEach(loanTermNewItemFeignV2 -> {
                        String orderStatus = OrderStatusConverter.termStatus2StagePlanStatusV2(loanTermNewItemFeignV2);
                        if (stageService.isWriteOffStagePlan(orderStatus)) {
                            StageOrderStatusEnum orderStatusEnum = StageOrderStatusEnum.valueOf(orderStatus);
                            Checker.throwClientException(String.format("当前订单 %s,分期 %s, 已%s, 不能调账!", infoNewItemFeignV2.getBillNo(),
                                    loanTermNewItemFeignV2.getTermId(), orderStatusEnum.getDescribe()));
                        }
                    });
                }
            });
        } else {
            byUidBillsV2.getLoanList().forEach(infoNewItemFeignV2 -> {
                if (CollectionUtils.isNotEmpty(infoNewItemFeignV2.getTermList())) {
                    infoNewItemFeignV2.getTermList().removeIf(itemFeignV2 -> {
                        String orderStatus = OrderStatusConverter.termStatus2StagePlanStatusV2(itemFeignV2);
                        boolean writeOffStagePlan = stageService.isWriteOffStagePlan(orderStatus);
                        if (writeOffStagePlan) {
                            log.info("分期号 = {}, 出让，核消，核销处理中，被过滤", itemFeignV2.getTermId());
                        }
                        return writeOffStagePlan;
                    });
                }
            });
            byUidBillsV2.getLoanList()
                    .removeIf(infoNewItemFeignV2 -> CollectionUtils.isEmpty(infoNewItemFeignV2.getTermList()));
        }

    }

    public void approveWorkOrder(AccountAdjustReq accountAdjustReq) {
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustProxy.queryWorkOrderRecoredByTaskNo(accountAdjustReq.getTaskNo());
        if (Objects.isNull(accountAdjustWorkOrderInfo)) {
            log.warn("根据任务号{}找不到对应工单信息", accountAdjustReq.getTaskNo());
            throw new CjjClientException(12001, "任务号不存在，请踢退或者联系开发人员");
        }
        checkWorkOrderStatus(accountAdjustWorkOrderInfo);
        checkStageOrderOrStagePlanStatus(accountAdjustWorkOrderInfo);
        String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
        List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustProxy.queryTransLogRecoredByWorkOrderNo(workOrderNo);
        checkAccountAdjustTransLogInfo(accountAdjustTransLogInfos, workOrderNo);
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("message", "yes");
        flowplusRpcService.completeTask(accountAdjustReq.getTaskId(), variables);
    }

    private void checkWorkOrderStatus(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        switch (accountAdjustWorkOrderInfo.getWorkOrderStatusEnum()) {
            case APPROVING:
                return;
            default:
                log.warn("调账工单状态异常，工单号:{}，工单状态:{}", accountAdjustWorkOrderInfo.getWorkOrderNo(), accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name());
                throw new CjjClientException(12001, "调账工单状态异常，请踢退");
        }
    }

    private void checkStageOrderOrStagePlanStatus(AccountAdjustBo.AccountAdjustWorkOrderInfo
                                                          accountAdjustWorkOrderInfo) {
        String stagePlanNo = accountAdjustWorkOrderInfo.getStagePlanNo();
        if (StringUtils.isNotBlank(stagePlanNo)) {
            List<OfflineStagePlanResp> stagePlanResps = loanRpcService.getStagePlan(new String[]{stagePlanNo}, false);
            if (CollectionUtils.isEmpty(stagePlanResps)) {
                log.warn("根据分期号找不到对应的分期信息，分期号", stagePlanNo);
                throw new CjjClientException(12001, "根据分期号找不到对应的分期信息，请踢退！");
            }
            if (!"LENDING".equals(stagePlanResps.get(0).getStatus())) {
                log.warn("分期状态不满足审核状态，分期号：{}", stagePlanNo);
                throw new CjjClientException(12001, "分期状态不满足审核状态，请踢退!");
            }
        } else {
            String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
            List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos = accountAdjustProxy.queryTransLogRecoredByWorkOrderNo(workOrderNo);
            List<String> stagePlanNos = accountAdjustTransLogInfos.stream().map(AccountAdjustBo.AccountAdjustTransLogInfo::getStagePlanNo).collect(Collectors.toList());

            StageOrdersReq stageOrdersReq = trnasToStageOrdersReq(accountAdjustWorkOrderInfo.getStageOrderNo());
            StageOrdersResp stageOrdersResp = loanRpcService.getOrdersInfo(stageOrdersReq);
            if (Objects.isNull(stageOrdersResp)) {
                log.warn("根据订单拿不到对应订单信息，订单号:{}", accountAdjustWorkOrderInfo.getStageOrderNo());
                throw new CjjClientException(12001, "根据订单拿不到对应订单信息，请核对");
            }
            OrdersInfo ordersInfo = stageOrdersResp.getOrdersInfoList().get(0);
            ordersInfo.getPlanInfoList().forEach(v -> {
                if (stagePlanNos.contains(v.getStagePlanNo()) && !"LENDING".equals(v.getLendStatus())) {
                    log.warn("分期状态不满足审核状态，分期号：{}", stagePlanNo);
                    throw new CjjClientException(12001, "分期状态不满足审核状态，请踢退!");
                }
            });
        }
    }

    private void verifyOrderInfoWhenAccountAdjustPass(AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo1,
                                                      List<AccountAdjustBo.AccountAdjustTransLogInfo> transLogInfosList) {
        Map<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> transLogInfoMap = transLogInfosList.stream()
                .collect(Collectors.groupingBy(AccountAdjustBo.AccountAdjustTransLogInfo::getStageOrderNo));
        transLogInfoMap.forEach((orderNo, transLogInfos) -> {
            LoanInfoNewItemFeign ordersInfo = getLoanCoreOrderInfoOfPayOff(orderNo, "T");
            String orderStatus = OrderStatusConverter.loanCore2LoanOrderStatus(ordersInfo);
            if (StageOrderStatus.SOLD.name().equals(orderStatus)) {
                log.warn("该订单已出让,不能调账！orderNo:{}", ordersInfo.getBillNo());
                Checker.throwClientException("当前订单已出让，不能调账！");
            }
            List<LoanTermNewItemFeign> termList = ordersInfo.getTermList();
            termList.forEach(t -> {
                if ("Y".equals(t.getPayFlag())) {
                    log.warn("{}分期在还款处理中，请稍后再试！", t.getTermId());
                    throw new CjjClientException(12001, String.format("%s分期在还款处理中，请稍后再试!", t.getTermId()));
                }
            });
            ArrayList<PlanInfo> planInfos = new ArrayList<>();
            for (AccountAdjustBo.AccountAdjustTransLogInfo logInfo : transLogInfos) {
                int sum = IntegerUtil.nullToZeroInt(logInfo.getFee()) +
                        IntegerUtil.nullToZeroInt(logInfo.getLateFee()) +
                        IntegerUtil.nullToZeroInt(logInfo.getEarlySettle()) +
                        IntegerUtil.nullToZeroInt(logInfo.getWarrantyFee()) +
                        IntegerUtil.nullToZeroInt(logInfo.getInterest());
                if (sum > 0) {
                    PlanInfo planInfo = new PlanInfo();
                    planInfo.setStagePlanNo(logInfo.getStagePlanNo());
                    List<AdjustComponentDetail> componentDetails = new ArrayList<>();
                    buildComponentDetail(componentDetails, logInfo.getFee(), ComponentsEnum.FEE);
                    buildComponentDetail(componentDetails, logInfo.getInterest(), ComponentsEnum.INTEREST);
                    buildComponentDetail(componentDetails, logInfo.getLateFee(), ComponentsEnum.LATE_FEE);
                    buildComponentDetail(componentDetails, logInfo.getWarrantyFee(), ComponentsEnum.WARRANTY_FEE);
                    buildComponentDetail(componentDetails, logInfo.getEarlySettle(), ComponentsEnum.EARLY_SETTLE_FEE);
                    planInfo.setAdjustComponentDetails(componentDetails);
                    planInfos.add(planInfo);
                } else {
                    termList.removeIf(s -> s.getTermId().equals(logInfo.getStagePlanNo()));
                }
            }
            termList.forEach(t -> {
                String s = OrderStatusConverter.termStatus2StagePlanStatus(t);
                if (!StagePlanStatus.LENDING.name().equals(s)) {
                    String statusName = StringUtils.isNotBlank(s) ? StagePlanStatus.valueOf(s).getDescription() : "未知";
                    log.warn("该分期状态为{}不满足审核状态，分期号：{}", statusName, t.getTermId());
                    throw new CjjClientException(12001, String.format("第%s期状态为%s,不能调账!", t.getTermNo(), statusName));
                }
            });
            String adjustDirection = workOrderInfo1.getAdjustDirection();
            adjustDirection = StringUtils.isBlank(adjustDirection) ? transLogInfos.get(0).getFeeDirection() : adjustDirection;
            checkAdjustAccountData(planInfos, termList, adjustDirection);
        });
    }

    private void buildComponentDetail(List<AdjustComponentDetail> componentDetails, Integer adjustAmount, ComponentsEnum components) {
        AdjustComponentDetail earlySettleComponent = new AdjustComponentDetail();
        earlySettleComponent.setAmount(Optional.ofNullable(adjustAmount).orElse(0));
        earlySettleComponent.setComponents(components);
        componentDetails.add(earlySettleComponent);
    }

    private void checkAccountAdjustTransLogInfo
            (List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos, String workOrderNo) {
        if (CollectionUtils.isEmpty(accountAdjustTransLogInfos)) {
            log.warn("没有找到调账订单详情，工单号{}", workOrderNo);
            throw new CjjClientException(12001, "没有找到调账订单详情，请踢退或者联系开发人员");
        }
        accountAdjustTransLogInfos.forEach(v -> {
            if (!StringUtils.equals(WorkOrderLockEnum.DOING.name(), v.getWorkOrderLockEnum().name())) {
                log.warn("调账订单详情处于异常状态,工单{}", workOrderNo);
                throw new CjjClientException(12001, "调账订单详情处于异常状态，请踢退或者联系开发人员");
            }
        });
    }

    public GetOrderAndUserInfoResp getStagePlanInfo(String stageOrderNo) {
        // 订单分期信息
        LoanInfoNewItemFeign ordersInfo = getLoanCoreOrderInfoOfPayOff(stageOrderNo, "T");
        // 部门名称
        String name = manualDeductCommonService.getUserOrg(ReqTypeEnum.ADJUST);
        // 获取获取约定期内（天）未还款自动调增信息话术和是否勾选
        ExpireDayAutoAdjustResp expireDayAutoAdjustResp = getExpireDayAutoAdjustResp(stageOrderNo, name);

        StagePlanInfoResp stagePlanInfoResp = buildStagePlanInfoResp(ordersInfo);
        return GetOrderAndUserInfoResp.builder()
                .stagePlanInfoResp(stagePlanInfoResp)
                .expireDayAutoAdjustResp(expireDayAutoAdjustResp)
                .operatorGroup(name)
                .build();
    }

    private StagePlanInfoResp buildStagePlanInfoResp(LoanInfoNewItemFeign ordersInfo) {
        String orderStatus = OrderStatusConverter.loanCore2LoanOrderStatus(ordersInfo);
        Checker.checkAndThrowException(StageOrderStatus.SOLD.name().equals(orderStatus), "当前订单已出让,不能调账!");
        // 协商还款中订单不支持调账
        Checker.checkAndThrowException(negotiateRepayService.checkOrderNegotiating(ordersInfo.getBillNo()), "当前订单协商还款中,不能调账!");
        StagePlanInfoResp stagePlanInfoResp = new StagePlanInfoResp();
        List<AccountAdjustPlanInfoDto> stagePlanInfos = Lists.newArrayList();
        Integer totalLeftFee = 0;
        Integer totalLeftInterest = 0;
        Integer totalLeftLateFee = 0;
        Integer totalLeftWarrantyFee = 0;
        Integer totalLeftPrepaymentFee = 0;
        Integer totalLeftPrincipal = 0;
        for (LoanTermNewItemFeign l : ordersInfo.getTermList()) {
            AccountAdjustPlanInfoDto.AccountAdjustPlanInfoDtoBuilder builder = AccountAdjustPlanInfoDto.builder();
            List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = new ArrayList<>();
            builder.stagePlanNo(l.getTermId());
            builder.exceedStatus(l.getExceedStatus());
            for (LoanBnpNewItemFeign component : l.getBnpList()) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(component.getBnpType());
                int amount = Optional.ofNullable(component.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue();
                int adjustDownAmount = Optional.ofNullable(component.getAdjAmt()).orElse(BigDecimal.ZERO).intValue();
                adjustDownAmount = Math.max(adjustDownAmount, 0);
                ComponentsEnum componentsEnum = null;
                switch (bnpTypeEnum) {
                    case INTEREST:
                        componentsEnum = ComponentsEnum.FEE;
                        totalLeftFee += amount;
                        break;
                    case PENALTY:
                        componentsEnum = ComponentsEnum.INTEREST;
                        totalLeftInterest += amount;
                        break;
                    case LATE_FEE:
                        componentsEnum = ComponentsEnum.LATE_FEE;
                        totalLeftLateFee += amount;
                        break;
                    case ADV_SETTLE_FEE:
                        componentsEnum = ComponentsEnum.EARLY_SETTLE_FEE;
                        totalLeftPrepaymentFee += amount;
                        break;
                    case GUARANTEE_FEE:
                        componentsEnum = ComponentsEnum.WARRANTY_FEE;
                        totalLeftWarrantyFee += amount;
                        break;
                    case PRINCIPAL:
                        componentsEnum = ComponentsEnum.PRINCIPAL;
                        totalLeftPrincipal += amount;
                        break;
                    default:
                        break;
                }
                if (componentsEnum != null) {
                    AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo = AccountAdjustPlanInfoDto.AdjustComponentInfo
                            .builder().leftAmount(amount).components(componentsEnum).downAmount(adjustDownAmount).build();
                    componentInfos.add(componentInfo);
                }
            }
            builder.adjustComponentInfos(componentInfos);
            if (StringUtils.isNotBlank(l.getTermNo())) {
                List<AssetLabelDTO> assetLabels = adjustCommonService.getAssetLabel(ordersInfo.getBillNo(), ordersInfo.getAssetId(),
                        Integer.valueOf(l.getTermNo()), OBTAINED);
                if (assetLabels.size() == 1 && StringUtils.isNotBlank(assetLabels.get(0).getObtainedLabel())) {
                    builder.obtainedLabel(TagTypeEnum.valueOf(assetLabels.get(0).getObtainedLabel()).getDesc());
                }
            }
            stagePlanInfos.add(builder.build());
        }
        stagePlanInfoResp.setTotalLeftFee(totalLeftFee);
        stagePlanInfoResp.setTotalLeftInterest(totalLeftInterest);
        stagePlanInfoResp.setTotalLeftLateFee(totalLeftLateFee);
        stagePlanInfoResp.setTotalLeftWarrantyFee(totalLeftWarrantyFee);
        stagePlanInfoResp.setTotalLeftPrepaymentFee(totalLeftPrepaymentFee);
        stagePlanInfoResp.setTotalLeftPrincipal(totalLeftPrincipal);
        stagePlanInfoResp.setStagePlanInfoList(stagePlanInfos);
        CustomerResp customerByUid = loanRpcService.getCustomerByUid(ordersInfo.getUid());
        stagePlanInfoResp.setBankName(BankEnum.valueOf(ordersInfo.getBank()).getBankName());
        stagePlanInfoResp.setOrderNo(ordersInfo.getBillNo());
        stagePlanInfoResp.setUid(ordersInfo.getUid());
        stagePlanInfoResp.setAssetId(ordersInfo.getAssetId());
        stagePlanInfoResp.setCustomerNo(customerByUid.getCustomerNo());
        stagePlanInfoResp.setName(customerByUid.getName());
        return stagePlanInfoResp;
    }


    private static StageOrdersReq trnasToStageOrdersReq(String stageOrderNo) {
        return StageOrdersReq.builder()
                .includePlan(true)
                .orderNo(Lists.newArrayList(stageOrderNo))
                .build();
    }

    private void checkStagePlanStatus(LoanInfoNewItemFeign loanInfoNewItemFeign) {
        List<LoanTermNewItemFeign> collect = loanInfoNewItemFeign.getTermList().stream()
                .filter(v -> "Y".equalsIgnoreCase(v.getPayFlag())).collect(Collectors.toList());
        Checker.checkAndThrowException(CollectionUtils.isNotEmpty(collect), String.format("%s有正在还款的分期，不允许账务调整，请稍后重试！", loanInfoNewItemFeign.getBillNo()));
    }

    /**
     * 还款中不允许账务调整-客户维度
     *
     * @param byUidBillsV2
     * @param isThrowCjjException 是否要往外层抛出异常，查询场景只需要过滤
     */
    public void checkStagePlanStatusByCustomer(TnqBillRespFeignV2 byUidBillsV2, boolean isThrowCjjException) {
        List<LoanTermNewItemFeignV2> collect1 = new ArrayList<>();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : byUidBillsV2.getLoanList()) {
            List<LoanTermNewItemFeignV2> termList = loanInfoNewItemFeignV2.getTermList();
            if (CollectionUtils.isNotEmpty(termList)) {
                for (LoanTermNewItemFeignV2 v : termList) {
                    if (cn.caijiajia.accountingoperation.constant.Constants.EFFECT_Y.equalsIgnoreCase(v.getPayFlag())) {
                        collect1.add(v);
                    }
                }
            }
        }
        if (isThrowCjjException) {
            if (CollectionUtils.isNotEmpty(collect1)) {
                List<String> termCollect = collect1.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
                Checker.throwClientException(String.format("【%s】,该分期正在还款中，不允许账务调整，请稍后重试！", String.join(",", termCollect)));
            }
        } else {
            // 过滤还款中的订单
            if (CollectionUtils.isNotEmpty(collect1)) {
                List<String> termCollect = collect1.stream().map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
                byUidBillsV2.getLoanList().forEach(infoNewItemFeignV2 -> {
                    infoNewItemFeignV2.getTermList().removeIf(itemFeignV2 -> termCollect.contains(itemFeignV2.getTermId()));
                });
                byUidBillsV2.getLoanList().removeIf(infoNewItemFeignV2 -> CollectionUtils.isEmpty(infoNewItemFeignV2.getTermList()));
                log.info("还款中不允许账务调整, {}", JSON.toJSONString(termCollect));
            }

        }

    }

    public void checkAdjustAccountResult(AdjustOrderCalculateResp stagePlanFeeDetails, LoanInfoNewItemFeign loanInfoNewItemFeign,
                                         AccountAdjustTrialReq accountAdjustTrialReq) {
        List<PlanInfo> planInfos = stagePlanFeeDetails.getPlanInfos();
        List<LoanTermNewItemFeign> termList = loanInfoNewItemFeign.getTermList();
        Checker.checkAndThrowException(planInfos.size() != termList.size(), "调账试算前后数据不一致！！");
        String adjustDirection = accountAdjustTrialReq.getAdjustDirection();
        checkAdjustAccountData(planInfos, termList, adjustDirection);
    }

    public void checkAdjustAccountSubmitData(List<AccountAdjustPlanInfoDto> planInfoDtos, List<LoanTermNewItemFeign> termList,
                                             String adjustDirection) {
        List<PlanInfo> planInfos = planInfoDtos.stream().map(p -> {
            PlanInfo planInfo = new PlanInfo();
            planInfo.setStagePlanNo(p.getStagePlanNo());
            List<AdjustComponentDetail> componentDetails = p.getAdjustComponentInfos().stream().map(a -> {
                AdjustComponentDetail adjustComponentDetail = new AdjustComponentDetail();
                adjustComponentDetail.setAmount(a.getAdjustAmount() == null ? 0 : a.getAdjustAmount());
                adjustComponentDetail.setComponents(a.getComponents());
                return adjustComponentDetail;
            }).collect(Collectors.toList());
            planInfo.setAdjustComponentDetails(componentDetails);
            return planInfo;
        }).collect(Collectors.toList());
        checkAdjustAccountData(planInfos, termList, adjustDirection);
    }


    /**
     * 校验分期-客户纬度
     */
    public void checkAdjustAccountSubmitDataByCustomer(StartWorkOrderReq startWorkOrderReq,
                                                       TnqBillRespFeignV2 byUidBillsV2,
                                                       DirectionEnum adjustDirection) {

        Map<String, List<LoanTermNewItemFeignV2>> map = Maps.newHashMap();
        for (LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 : byUidBillsV2.getLoanList()) {
            map.put(loanInfoNewItemFeignV2.getBillNo(), loanInfoNewItemFeignV2.getTermList());
        }

        for (StartWorkOrderReq.AccountAdjustTrial accountAdjustTrial : startWorkOrderReq.getOrderInfoList()) {
            List<PlanInfo> planInfos = accountAdjustTrial.getStagePlanInfoList().stream().map(p -> {
                PlanInfo planInfo = new PlanInfo();
                planInfo.setStagePlanNo(p.getStagePlanNo());
                List<AdjustComponentDetail> componentDetails = p.getAdjustComponentInfos().stream().map(a -> {
                    AdjustComponentDetail adjustComponentDetail = new AdjustComponentDetail();
                    adjustComponentDetail.setAmount(IntegerUtil.nullToZeroInt(a.getAmount()));
                    adjustComponentDetail.setComponents(a.getComponents());
                    return adjustComponentDetail;
                }).collect(Collectors.toList());
                planInfo.setAdjustComponentDetails(componentDetails);
                return planInfo;
            }).collect(Collectors.toList());
            checkAdjustAccountDataByCustomer(planInfos, map.get(accountAdjustTrial.getOrderNo()),
                    adjustDirection.name());
        }
    }


    private void checkAdjustAccountData(List<PlanInfo> planInfos, List<LoanTermNewItemFeign> termList,
                                        String adjustDirection) {
        Map<String, Map<BnpTypeEnum, AdjustComponentDetail>> trialMap = planInfos.stream().collect(Collectors
                .toMap(PlanInfo::getStagePlanNo, a ->
                        a.getAdjustComponentDetails().stream().collect(Collectors.toMap(c -> ingredientEnum.get(c.getComponents()), Function.identity()))));

        Map<String, Map<String, LoanBnpNewItemFeign>> planInfoMap = termList.stream().collect(Collectors
                .toMap(LoanTermNewItemFeign::getTermId, t -> t.getBnpList().stream().collect(Collectors
                        .toMap(LoanBnpNewItemFeign::getBnpType, Function.identity()))));
        trialMap.forEach((k, v) -> {
            Map<String, LoanBnpNewItemFeign> itemFeignMap = planInfoMap.get(k);
            Checker.checkAndThrowException(MapUtils.isEmpty(itemFeignMap), "分期" + k + "已结清,请踢腿重新发单！");
            v.forEach((m, n) -> {
                String stageNum = k.substring(k.length() - 2);
                LoanBnpNewItemFeign itemFeign = itemFeignMap.get(m.name());
                int amount = IntegerUtil.nullToZeroInt(n.getAmount());
                if (amount > 0) {
                    if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection)) {
                        int unpaidAmt = Optional.ofNullable(itemFeign.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue();
                        if (amount > unpaidAmt) {
                            log.warn("{}分期的{}调减金额大于剩余应还金额！", k, m.getBnpName());
                            Checker.throwClientException(String.format("第%s期的%s调减金额大于剩余应还金额！", stageNum, m.getBnpName()));
                        }
                    } else {
                        //调账金额正的为调减，负的为调增
                        int adjustDownAmt = Optional.ofNullable(itemFeign.getAdjAmt()).orElse(BigDecimal.ZERO).intValue();
                        if (amount > adjustDownAmt) {
                            log.warn("{}分期的{}调增金额大于累计调减金额！", k, m.getBnpName());
                            Checker.throwClientException(String.format("第%s期的%s调增金额大于累计调减金额！", stageNum, m.getBnpName()));
                        }
                    }
                }
            });
        });
    }


    /**
     * 客户维度
     *
     * @param planInfos
     * @param termList
     * @param adjustDirection
     */
    private void checkAdjustAccountDataByCustomer(List<PlanInfo> planInfos, List<LoanTermNewItemFeignV2> termList,
                                                  String adjustDirection) {
        Map<String, Map<BnpTypeEnum, AdjustComponentDetail>> trialMap = planInfos.stream().collect(Collectors
                .toMap(PlanInfo::getStagePlanNo, a ->
                        a.getAdjustComponentDetails().stream().collect(Collectors.toMap(c -> ingredientEnum.get(c.getComponents()), Function.identity()))));

        Map<String, Map<String, LoanBnpNewItemFeignV2>> planInfoMap = termList.stream().collect(Collectors
                .toMap(LoanTermNewItemFeignV2::getTermId, t -> t.getBnpList().stream().collect(Collectors
                        .toMap(LoanBnpNewItemFeignV2::getBnpType, Function.identity()))));
        trialMap.forEach((k, v) -> {
            Map<String, LoanBnpNewItemFeignV2> itemFeignMap = planInfoMap.get(k);
            Checker.checkAndThrowException(MapUtils.isEmpty(itemFeignMap), "分期" + k + "已结清,请踢腿重新发单！");
            v.forEach((m, n) -> {
                String stageNum = k.substring(k.length() - 2);
                LoanBnpNewItemFeignV2 itemFeign = itemFeignMap.get(m.name());
                int amount = IntegerUtil.nullToZeroInt(n.getAmount());
                if (amount > 0) {
                    if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection)) {
                        int unpaidAmt = IntegerUtil.nullToZeroInt(itemFeign.getUnpaidAmt());
                        if (amount > unpaidAmt) {
                            log.warn("{}分期的{}调减金额大于剩余应还金额！", k, m.getBnpName());
                            Checker.throwClientException(String.format("分期[%s]的%s调减金额大于剩余应还金额！", k, m.getBnpName()));
                        }
                    } else {
                        //调账金额正的为调减，负的为调增
                        int adjustDownAmt = IntegerUtil.nullToZeroInt(itemFeign.getAdjAmt());
                        if (amount > adjustDownAmt) {
                            log.warn("{}分期的{}调增金额大于累计调减金额！", k, m.getBnpName());
                            Checker.throwClientException(String.format("第%s期的%s调增金额大于累计调减金额！", stageNum, m.getBnpName()));
                        }
                    }
                }
            });
        });
    }


    /**
     * 1.如果按分期调账；直接判断分期是不是已经代偿 ，未代偿分期进行调账时，工单提交时报错，报错话术“手续费不允许调减”
     * 2.如果按订单调账；比较调账金额与已代偿分期的手续费之和，调减金额小于等于已代偿分期的手续费之和，允许调账；
     * 3.调减金额大于已代偿分期的手续费之和，提交工单时报错提醒，提醒话术“调减金额超过允许范围，请确认！”
     * <p>
     * 调增逻辑不限于以上三点
     */
    private void checkCompensate(LoanInfoNewItemFeign loanInfoNewItemFeign, String stagePlanNo, int adjustFee) {
        if (!configs.getNotFeeAllowAdjustBeforeCompensateBanks().contains(loanInfoNewItemFeign.getBank())) {
            return;
        }
    }

    public JSONObject getDropDownConfig() {
        JSONObject jsonObject = new JSONObject();
        List<JSONObject> jsonObject1s = buildJSONObjects(AccountAdjustTypeEnum.class);
        List<JSONObject> jsonObject2s = buildJSONObjects(AccountAdjustReasonEnum.class);
        jsonObject.put(ACCOUNT_ADJUST_DIRECTION, jsonObject1s);
        jsonObject.put(ACCOUNT_ADJUST_REASON, jsonObject2s);
        return jsonObject;
    }

    private List<JSONObject> buildJSONObjects(Class<? extends Enum> enumClass) {
        List<JSONObject> jsonObjects = Lists.newArrayList();
        try {
            @SuppressWarnings("unchecked")
            List<?> enumList = EnumUtils.getEnumList(enumClass);
            Method codeMethod = enumClass.getMethod("getCode");
            Method codeName = enumClass.getMethod("getName");
            Method codeBizName = enumClass.getMethod("getBizName");
            for (Object v : enumList) {
                JSONObject jsonObject = new JSONObject();
                String code = (String) codeMethod.invoke(v);
                String name = (String) codeName.invoke(v);
                String bizName = (String) codeBizName.invoke(v);
                jsonObject.put(CODE, code);
                jsonObject.put(NAME, name);
                jsonObject.put(BIZ_NAME, bizName);
                jsonObjects.add(jsonObject);
            }

        } catch (Exception e) {
            log.warn("枚举设置异常", e.getMessage());
        }
        return jsonObjects;
    }

    public void callback(CallbackFlowplusReq callbackFlowplusReq) {
        WorkOrderStatusEnum workOrderStatusEnum = workOrderCommonService.transToWorkOrderStatus(callbackFlowplusReq.getStatus());
        String workOrderNo = callbackFlowplusReq.getWorkOrderNo();
        distributedLock.lock(cn.caijiajia.accountingoperation.constant.Constants.ACCOUNT_ADJUST_LOCK_PRE + workOrderNo);
        try {
            AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustProxy.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
            if (Objects.isNull(accountAdjustWorkOrderInfo)) {
                log.warn("调账工单不存在记录，workOrderNo:{}", workOrderNo);
                return;
            }
            if (!cn.caijiajia.accountingoperation.constant.Constants.NOT_FINISHED_WORK_ORDER_STATUS
                    .contains(accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name())) {
                log.info("调账工单状态已经是入账结束状态，请核对");
                return;
            }

            switch (workOrderStatusEnum) {
                case EXPIRED:
                    log.info("调账工单过期结案，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    //审批拒绝,调loancore解锁
                    unlockOrder(accountAdjustWorkOrderInfo);
                    accountAdjustProxy.expireWorkOrder(workOrderNo, callbackFlowplusReq.getOperator(), "工单过期");
                    sendBpmApproveMsg2Ares(accountAdjustWorkOrderInfo, WorkOrderStatusEnum.EXPIRED.getBizName());
                    break;
                case REJECTED:
                    log.info("调账工单踢退结案，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    //审批拒绝,调loancore解锁
                    unlockOrder(accountAdjustWorkOrderInfo);
                    accountAdjustProxy.rejectWorkOrder(workOrderNo, callbackFlowplusReq.getOperator(), callbackFlowplusReq.getRejectReason());
                    sendBpmApproveMsg2Ares(accountAdjustWorkOrderInfo, WorkOrderStatusEnum.REJECTED.getBizName());
                    break;
                case SUCCESS:
                    log.info("调账工单审批通过，工单号:{}", callbackFlowplusReq.getWorkOrderNo());
                    accountAdjustProxy.updateAccountAdjustWorkOrderWithSuccess(callbackFlowplusReq.getWorkOrderNo(), callbackFlowplusReq.getOperator(), workOrderStatusEnum);
                    sendBpmApproveMsg2Ares(accountAdjustWorkOrderInfo, workOrderStatusEnum.getBizName());
                    // 调用外部确认
                    if (outerConfirm(accountAdjustWorkOrderInfo)) {
                        accountAdjustProxy.updateAccountAdjustWorkOrderWithCallbackFlowplusReq(workOrderNo, callbackFlowplusReq);
                        break;
                    }
                    // 调账处理
                    handleAdjust(callbackFlowplusReq, accountAdjustWorkOrderInfo);
                    break;
                default:
                    break;
            }
        } finally {
            distributedLock.unlock(cn.caijiajia.accountingoperation.constant.Constants.ACCOUNT_ADJUST_LOCK_PRE + workOrderNo);
        }
    }

    /**
     * 调用loancore解锁
     * busiType 不为空要解锁
     * @param accountAdjustWorkOrderInfo
     */
    public void unlockOrder(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        String busiType = accountAdjustWorkOrderInfo.getBusiType();
        String bizSerial = accountAdjustWorkOrderInfo.getBizSerial();
        String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
        if (StringUtils.isNotEmpty(busiType)) {
            if (busiType.equals(ConfirmScenceEnum.FPN_CONFIRM.name())) {
                // 解锁
                log.info("调账工单发起解锁，workOrderNo:{}, bizSerial:{}", workOrderNo, bizSerial);
                AccountingCancelReq accountingCancelReq = new AccountingCancelReq();
                accountingCancelReq.setBizSerial(bizSerial);
                accountingClient.cancel(accountingCancelReq);

            }
        }
    }


    private boolean outerConfirm(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        String busiType = accountAdjustWorkOrderInfo.getBusiType();
        String bizSerial = accountAdjustWorkOrderInfo.getBizSerial();
        String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
        if (StringUtils.isNotEmpty(busiType)) {
            if (busiType.equals(ConfirmScenceEnum.FPN_CONFIRM.name())) {
                log.info("调账工单调用富强公证认证，workOrderNo:{}, bizSerial:{}", workOrderNo, bizSerial);
                return true;
            }
        }
        return false;
    }



    /**
     * 发送账务调整bpm审批消息
     * @param workOrderInfo
     */
    public void sendBpmApproveMsg2Ares(AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo, String workOrderStatus) {
        String source = workOrderInfo.getSystemSource();
        if(RequestTypeEnum.RD.name().equals(source)) {
            AccountAdjustSmsMsg accountAdjustSmsMsg = new AccountAdjustSmsMsg();
            accountAdjustSmsMsg.setUid(workOrderInfo.getUid());
            accountAdjustSmsMsg.setWorkOrderNo(workOrderInfo.getWorkOrderNo());
            accountAdjustSmsMsg.setBizSerial(workOrderInfo.getBizSerial());
            accountAdjustSmsMsg.setStatus(workOrderStatus);
            accountingOperationProducer.sendAccountAdjustSms2RDMsg(accountAdjustSmsMsg);
        }
    }

    /**
     * BPM审批通过,调账
     * @param callbackFlowplusReq
     * @param accountAdjustWorkOrderInfo
     */
    public void handleAdjust(CallbackFlowplusReq callbackFlowplusReq,
                             AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
        String adjustSerial = callbackFlowplusReq.getWorkOrderNo();
        // 调账成功金额
        int adjustSuccessAmt = 0;
        // 调账成功的订单分期
        List<AccountAdjustTransLog> successAccountAdjustTransLog = Lists.newArrayList();
        // 查询工单调账的明细，多订单调账，一笔一笔调
        Map<String, List<AccountAdjustTransLog>> accountAdjustTransLogMap = getAccountAdjustTransLogs(workOrderNo);
        StringBuffer sb = new StringBuffer();
        String errorMsg = "";
        accountAdjustTransLogMap.forEach((orderNo, transLogs) -> {
            AccountAdjustOrderResultBo accountAdjustOrderResp = null;
            try {
                // 直接调用核心调账
                accountAdjustOrderResp =  startAccountAdjust(callbackFlowplusReq, AdjustSourceEnum.ADJUST_WORK, transLogs, adjustSerial, accountAdjustWorkOrderInfo.getBizSerial());

            } catch (Exception e) {
                log.warn("执行调账异常，请联系相关开发人员，工单= {} 订单  = {}", workOrderNo, orderNo, e);
                setErrorMsg(sb, orderNo);
                accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.DOING, WorkOrderLockEnum.FAIL, orderNo);
            }
            if (Objects.nonNull(accountAdjustOrderResp) && "SUCCESS".equals(accountAdjustOrderResp.getResult())) {
                log.info("执行调账成功！，工单 = {}, 订单 = {}", workOrderNo, orderNo);
                // 调账成功的订单分期
                successAccountAdjustTransLog.addAll(transLogs);
                // 更新调整流水表，更新工单明细表状态
                accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.DOING, WorkOrderLockEnum.SUCCESS, orderNo);
                // 调小贷账
                callFocusLoanCoreForAdjustAccount(orderNo, adjustSerial, transLogs);
                // 如果是调账结清，需要推送资金组
                AccountAdjustWorkOrder accountAdjustWorkOrder = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
                adjustSettleSendBankgateway(orderNo, adjustSerial, accountAdjustWorkOrder, transLogs);
            } else {
                // 更新调整流水表，更新工单状态，恢复算费值
                log.warn("执行调账失败！，工单 = {}, 订单 = {}", workOrderNo, orderNo);
                setErrorMsg(sb, orderNo);
                accountAdjustTransLogRepository.updateRecord(workOrderNo, WorkOrderLockEnum.DOING, WorkOrderLockEnum.FAIL, orderNo);
            }
        });
        if (sb.length() > 0) {
            errorMsg = String.format("订单号：%s, 执行调账失败，请联系相关开发人员", sb);
            log.warn("{}", errorMsg);
        }
        // 调账状态转换
        WorkOrderStatusEnum workOrderStatusEnum = convertWorkOrderStatus(accountAdjustTransLogMap, successAccountAdjustTransLog);
        log.info("工单号 = {}, 调账状态转换 = {}", workOrderNo, workOrderStatusEnum.getBizName());

        // 调账成功金额
        if (CollectionUtils.isNotEmpty(successAccountAdjustTransLog)) {
            adjustSuccessAmt = loanCoreAdjustService.adjustAmount(successAccountAdjustTransLog);
            log.info("工单号 = {}，本次调账成功金额: {}", workOrderNo, adjustSuccessAmt);
        }

        accountAdjustProxy.updateAccountAdjustFinished(workOrderNo,
                WorkOrderStatusEnum.SUCCESS.getBizName(), workOrderStatusEnum, adjustSuccessAmt, errorMsg);
        // 调用loancore解锁
        unlockOrder(accountAdjustWorkOrderInfo);
        //发送调账完成消息
        sendWorkAdjustResultSms2RDMsg(accountAdjustWorkOrderInfo, workOrderStatusEnum.getBizName());
    }

    /**
     * 发送账务调整消息
     * @param workOrderInfo
     */
    private void sendWorkAdjustResultSms2RDMsg(AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo, String workOrderStatus) {
        String source = workOrderInfo.getSystemSource();
        if(RequestTypeEnum.RD.name().equals(source)) {
            AccountAdjustSmsMsg accountAdjustSmsMsg = new AccountAdjustSmsMsg();
            accountAdjustSmsMsg.setUid(workOrderInfo.getUid());
            accountAdjustSmsMsg.setWorkOrderNo(workOrderInfo.getWorkOrderNo());
            accountAdjustSmsMsg.setBizSerial(workOrderInfo.getBizSerial());
            accountAdjustSmsMsg.setStatus(workOrderStatus);
            //成功订单笔数,失败订单笔数
            List<AccountAdjustTransLog> transLogs = accountAdjustTransLogRepository.queryTransLogRecoredByWorkOrderNo(workOrderInfo.getWorkOrderNo());
            if(transLogs != null) {
                List<String> succOrderNos = transLogs.stream().filter(f->WorkOrderLockEnum.SUCCESS.name().equals(f.getStatus())).map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
                accountAdjustSmsMsg.setSuccOrderNos(succOrderNos);
                List<String> failOrderNos = transLogs.stream().filter(f->WorkOrderLockEnum.FAIL.name().equals(f.getStatus())).map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList());
                accountAdjustSmsMsg.setSuccOrderNos(failOrderNos);
            }
            accountingOperationProducer.sendWorkAdjustResultSms2RDMsg(accountAdjustSmsMsg);
        }
    }

    public void setErrorMsg(StringBuffer stringBuffer, String errorMsg) {
        if (stringBuffer.length() > 0) {
            stringBuffer.append(",");
        }
        stringBuffer.append(errorMsg);
    }


    /**
     * 调账状态转换
     *
     * @param accountAdjustTransLogMap
     * @param successAccountAdjustTransLog
     * @return
     */
    private WorkOrderStatusEnum convertWorkOrderStatus(Map<String, List<AccountAdjustTransLog>> accountAdjustTransLogMap,
                                                       List<AccountAdjustTransLog> successAccountAdjustTransLog) {
        if (CollectionUtils.isEmpty(successAccountAdjustTransLog)) {
            return WorkOrderStatusEnum.EXCEPTION;
        }
        int oldSize = accountAdjustTransLogMap.size();
        int successSize = successAccountAdjustTransLog.stream().map(AccountAdjustTransLog::getStageOrderNo).distinct().collect(Collectors.toList()).size();
        if (oldSize == successSize) {
            return WorkOrderStatusEnum.FINISHED;
        }
        if (oldSize > successSize) {
            return WorkOrderStatusEnum.PART_FINISHED;
        }
        return WorkOrderStatusEnum.SUCCESS;
    }


    /**
     * 查询工单调账的明细
     *
     * @param workOrderNo
     * @return
     */
    private Map<String, List<AccountAdjustTransLog>> getAccountAdjustTransLogs(String workOrderNo) {
        // 查询工单调账的明细
        List<AccountAdjustTransLog> accountAdjustTransLogs = accountAdjustTransLogRepository.queryAccountAdjustTransLog(Collections.singletonList(workOrderNo),
                Collections.singletonList(WorkOrderLockEnum.DOING.getBizName()));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(accountAdjustTransLogs), "工单下没有可调账分期明细");
        return accountAdjustTransLogs.stream().collect(Collectors.groupingBy(AccountAdjustTransLog::getStageOrderNo));
    }

    public AccountAdjustOrderResultBo startAccountAdjust(CallbackFlowplusReq callbackFlowplusReq,
                                                         AdjustSourceEnum adjustSourceEnum,
                                                         List<AccountAdjustTransLog> accountAdjustTransLogs, String adjustSerial, String bizSerial) {
        log.info("直接调用核心调账");
        AccountAdjustOrderResultBo accountAdjustOrderResp = null;
        try {

            accountAdjustOrderResp = loanCoreAdjustService.accountAdjustOrder(callbackFlowplusReq, adjustSourceEnum, accountAdjustTransLogs, adjustSerial, bizSerial);

        } catch (Throwable e) {
            log.warn("直接调用核心调账异常：", e);
            accountAdjustOrderResp = new AccountAdjustOrderResultBo();
            accountAdjustOrderResp.setResult(TxnAdjResultEnum.FAIL.getResult());
            accountAdjustOrderResp.setMessage("调账异常，请联系开发人员");
        }
        return accountAdjustOrderResp;
    }

    /**
     * 调小贷账
     */
    public void callFocusLoanCoreForAdjustAccount(String orderNo, String adjustSerial, List<AccountAdjustTransLog> transLogs) {
        LoanInfoNewItemFeign loanInfoNewItemFeign = getLoanCoreOrderInfos(orderNo, "T");
        if (loanInfoNewItemFeign == null) {
            log.info("loanInfoNewItemFeign == null");
            return;
        }
        String assetId = loanInfoNewItemFeign.getAssetId();
        Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
        List<AdjustFocusLoanCoreBO> focusLoanCoreAdjustConfig = JSON.parseObject(accountAdjustConfig.get("focusLoanCoreAdjust").toString(), new TypeReference<List<AdjustFocusLoanCoreBO>>() {
        });
        List<String> assetIdCollect = focusLoanCoreAdjustConfig.stream().map(AdjustFocusLoanCoreBO::getAssetId).collect(Collectors.toList());
        log.info("assetId = {}, focusLoanCoreAdjustConfig = {}", assetId, JSON.toJSONString(focusLoanCoreAdjustConfig));
        // FocusLoanAssetEnum.FOCUS_LOAN_ZHX
        if (!assetIdCollect.contains(assetId)) {
            log.info("不调小贷账");
            return;
        }

        String channel = "";
        Optional<AdjustFocusLoanCoreBO> any = focusLoanCoreAdjustConfig.stream().filter(o -> o.getAssetId().equals(assetId)).findAny();
        if (any.isPresent()) {
            channel = any.get().getChannel();
        }
        Map<String, LoanTermNewItemFeign> termInfoMap = loanInfoNewItemFeign.getTermList().stream().collect(Collectors.toMap(LoanTermNewItemFeign::getTermId, Function.identity(), (key1, key2) -> key2));
        Set<LoanTermNewItemFeign> adjustPayOffStagePlanSet = new HashSet<>();
        transLogs.forEach(item -> {
            if (TermStatus.S.equals(termInfoMap.get(item.getStagePlanNo()).getTermStatus())) {
                adjustPayOffStagePlanSet.add(termInfoMap.get(item.getStagePlanNo()));
            }
        });

        if (CollectionUtils.isNotEmpty(adjustPayOffStagePlanSet)) {
            CipherRequest cipherRequest = new CipherRequest();
            cipherRequest.setBank(loanInfoNewItemFeign.getBank());
            cipherRequest.setBizCode(RepayInterfaceTypeEnum.ADJUST.name());
            cipherRequest.setVersion("1.0.0");
            cipherRequest.setContext(JSON.toJSONString(buildAdjustForFocusReq(loanInfoNewItemFeign, adjustPayOffStagePlanSet, adjustSerial, channel)));
            RepayResp repayResp = focusLoanCoreGatewayProxyService.repay(cipherRequest);
            if (repayResp == null || !TransResultStatus.SUCCESS.toString().equals(repayResp.getTransResult())) {
                throw new CjjClientException(12001, "调整工单调小贷账应用异常,请联系相关开发人员");
            }
        }

    }

    private FocusRepayIncomeReq buildAdjustForFocusReq(LoanInfoNewItemFeign loanInfoNewItemFeign,
                                                       Set<LoanTermNewItemFeign> adjustPayOffStagePlanSet,
                                                       String adjustSerial,
                                                       String channel) {
        FocusRepayIncomeReq repayIncomeReq = new FocusRepayIncomeReq();
        repayIncomeReq.setUid(loanInfoNewItemFeign.getUid());
        repayIncomeReq.setBizSerial(adjustSerial);
        repayIncomeReq.setRepayDate(new Date());
        repayIncomeReq.setRepayInterfaceType(RepayInterfaceTypeEnum.ADJUST.name());
        BigDecimal totalAmount = adjustPayOffStagePlanSet.stream().map(LoanTermNewItemFeign::getSchdAmt).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<IncomeTermBo> incomeTermBos = adjustPayOffStagePlanSet.stream().map(item -> {
            return IncomeTermBo.builder()
                    .billNo(loanInfoNewItemFeign.getBillNo())
                    .termId(item.getTermId())
                    .bank(loanInfoNewItemFeign.getBank())
                    .assetId(loanInfoNewItemFeign.getAssetId())
                    .repayAmount(item.getSchdAmt().intValue())
                    .payOffFlag(PayOffFlagEnum.Y.name()).build();
        }).collect(Collectors.toList());
        FocusIncomeBo focusIncomeBo = FocusIncomeBo.builder()
                .channel(channel)
                .extBizOrderId(adjustSerial)
                .totalAmount(totalAmount.intValue())
                .incomeOrderTrialList(incomeTermBos)
                .focusDeductSource(FocusDeductSourceEnum.SELF)
                .incomeOrder(1)
                .build();

        List<FocusIncomeBo> focusRepayIncomeReqs = new ArrayList<>();
        focusRepayIncomeReqs.add(focusIncomeBo);
        repayIncomeReq.setRepayFocusIncomeBos(focusRepayIncomeReqs);

        return repayIncomeReq;
    }


    /**
     * 接受工单系统消息
     *
     * @param message 消息体内容
     */
    public void onReceiveFlowPlusMessage(FlowplusWorkOrderMsg message) {
        CallbackFlowplusReq req = workOrderCommonService.transToCallbackFlowplusReq(message);
        callback(req);
    }

    /**
     * 订单纬度
     *
     * @param accountAdjustBo
     * @return
     */
    public AccountAdjustDetailResp getWorkOrderDetail(AccountAdjustBo accountAdjustBo) {
        return getWorkOrderDetailByCustomer(accountAdjustBo).get(0);
    }

    /**
     * 客户维度
     *
     * @param accountAdjustBo
     * @return
     */
    public List<AccountAdjustDetailResp> getWorkOrderDetailByCustomer(AccountAdjustBo accountAdjustBo) {
        List<AccountAdjustDetailResp> respList = Lists.newArrayList();
        // 拆分成订单维度
        Map<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> orderCollect = accountAdjustBo.getAccountAdjustTransLogInfos().stream()
                .collect(Collectors.groupingBy(AccountAdjustBo.AccountAdjustTransLogInfo::getStageOrderNo));
        orderCollect.forEach((orderNo, accountAdjustTransLogInfos) -> {
            AccountAdjustDetailResp detailResp = new AccountAdjustDetailResp();
            AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo = accountAdjustBo.getAccountAdjustWorkOrderInfo();
            // 组装工单-订单信息
            encapsulateRespdata(detailResp, workOrderInfo, accountAdjustTransLogInfos);
            //处理分期的成分信息
            List<AccountAdjustPlanInfoDto> planInfoList = new ArrayList<>();
            String adjustDirection = detailResp.getAdjustDirection();
            int downTotalFee = 0;
            int downTotalInterest = 0;
            int downTotalLateFee = 0;
            int downTotalWarrantyFee = 0;
            int downTotalAmcFee = 0;
            int downTotalEarlySettle = 0;
            for (AccountAdjustBo.AccountAdjustTransLogInfo a : accountAdjustTransLogInfos) {
                AccountAdjustTransLogExtend planExtend = JSONObject.parseObject(a.getExtend(), AccountAdjustTransLogExtend.class);
                AccountAdjustPlanInfoDto planInfoDto = new AccountAdjustPlanInfoDto();
                planInfoDto.setStagePlanNo(a.getStagePlanNo());
                planInfoDto.setExceedStatus(planExtend.getExceedStatus());
                planInfoDto.setObtainedLabel(planExtend.getObtainedLabel());
                List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = new ArrayList<>();
                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.FEE, a.getRawFee(), a.getFee(), a.getDownFee(),
                        adjustDirection));
                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.INTEREST, a.getRawInterest(), a.getInterest(),
                        a.getDownInterest(), adjustDirection));
                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.LATE_FEE, a.getRawLateFee(), a.getLateFee(),
                        a.getDownLateFee(), adjustDirection));
                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.WARRANTY_FEE, a.getRawWarrantyFee(),
                        a.getWarrantyFee(), a.getDownWarrantyFee(), adjustDirection));

                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.AMC_FEE, a.getRawAmcFee(),
                        a.getAmcFee(), a.getDownAmcFee(), adjustDirection));

                componentInfos.add(getReturnComponentsInfo(ComponentsEnum.EARLY_SETTLE_FEE, a.getRawEarlySettle(),
                        a.getEarlySettle(), a.getDownEarlySettle(), adjustDirection));
                planInfoDto.setAdjustComponentInfos(componentInfos);
                planInfoList.add(planInfoDto);
                downTotalFee += getTotalDownFee(a.getDownFee());
                downTotalInterest += getTotalDownFee(a.getDownInterest());
                downTotalLateFee += getTotalDownFee(a.getDownLateFee());
                downTotalWarrantyFee += getTotalDownFee(a.getDownWarrantyFee());
                downTotalAmcFee += getTotalDownFee(a.getDownAmcFee());
                downTotalEarlySettle += getTotalDownFee(a.getDownEarlySettle());
            }
            Map<ComponentsEnum, List<Integer>> componentsMap = new LinkedHashMap<>();
            //校验调账的数据是否符合系统调账规则
            boolean result = verifyComplianceOfAdjustAccount(detailResp, planInfoList, componentsMap, downTotalFee, downTotalInterest,
                    downTotalLateFee, downTotalWarrantyFee,downTotalAmcFee, downTotalEarlySettle);
            //标红不符合系统调账的数据
            markNotComplianceData(planInfoList, componentsMap, result);
            detailResp.setPlanInfos(planInfoList);
            respList.add(detailResp);
        });
        return respList;
    }

    private int getTotalDownFee(Integer downFee) {
        return downFee != null ? downFee > 0 ? downFee : 0 : 0;
    }

    public void encapsulateRespdata(AccountAdjustDetailResp detailResp,
                                    AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo,
                                    List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos) {

        // 调整手续费
        // 调整罚息
        // 调整滞纳金
        // 调整担保费
        // 调整资产管理咨询费
        // 调整的提前结清手续费
        int fee = 0, interest = 0, lateFee = 0, warrantyFee = 0, amcFee = 0, earlySettle = 0;

        // 调整前手续费金额总和
        // 调整前滞纳金金额总和
        // 调整前罚息金额
        // 调整前担保费总和
        // 调整前资产管理咨询费总和
        // 调整前提前结清手续费总和
        int rawFee = 0, rawLateFee = 0, rawInterest = 0, rawWarrantyFee = 0,rawAmcFee = 0, rawEarlySettle = 0;
        for (AccountAdjustBo.AccountAdjustTransLogInfo accountAdjustTransLogInfo : accountAdjustTransLogInfos) {
            fee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getFee());
            interest += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getInterest());
            lateFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getLateFee());
            warrantyFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getWarrantyFee());
            amcFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getAmcFee());
            earlySettle += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getEarlySettle());

            rawFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawFee());
            rawLateFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawLateFee());
            rawInterest += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawInterest());
            rawWarrantyFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawWarrantyFee());
            rawAmcFee += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawAmcFee());
            rawEarlySettle += IntegerUtil.nullToZeroInt(accountAdjustTransLogInfo.getRawEarlySettle());
        }

        detailResp.setTotalAdjustFee(fee);
        detailResp.setTotalAdjustInterest(interest);
        detailResp.setTotalAdjustLateFee(lateFee);
        detailResp.setTotalAdjustWarrantyFee(warrantyFee);
        detailResp.setTotalAdjustAmcFee(amcFee);
        detailResp.setTotalAdjustEarlySettle(earlySettle);

        detailResp.setTotalLeftFee(rawFee);
        detailResp.setTotalLeftLateFee(rawLateFee);
        detailResp.setTotalLeftInterest(rawInterest);
        detailResp.setTotalLeftWarrantyFee(rawWarrantyFee);
        detailResp.setTotalLeftAmcFee(rawAmcFee);
        detailResp.setTotalLeftEarlySettle(rawEarlySettle);
        String[] s = workOrderInfo.getReason().split("_");
        detailResp.setAdjustType(s[0]);
        detailResp.setAdjustReason(s[1]);
        detailResp.setStageOrderNo(accountAdjustTransLogInfos.get(0).getStageOrderNo());
        detailResp.setAdjustRemark(workOrderInfo.getOrderReason());
        detailResp.setRejectReason(workOrderInfo.getRejectReason());
        JSONObject extend = JSONObject.parseObject(workOrderInfo.getExtend());
        detailResp.setName(extend.getString(Constants.NAME));
        detailResp.setCustomerNo(extend.getString(Constants.CUSTOMER_NO));
        detailResp.setBankName(extend.getString(Constants.BANK_NAME));
        detailResp.setAssetId(extend.getString(Constants.ASSET_ID));
        detailResp.setUid(extend.getString(Constants.UID));
        if (StringUtils.isNotBlank(workOrderInfo.getAdjustDirection())) {
            detailResp.setAdjustDirection(workOrderInfo.getAdjustDirection());
        } else {
            detailResp.setAdjustDirection(extend.getString(Constants.FEE_DIRECTION));
        }
        String paths = extend.getString(Constants.ANNEX_PATH);
        if (StringUtils.isNotBlank(paths)) {
            detailResp.setAnnexPaths(Arrays.asList(paths.split(",")));
        }
    }

    private void markNotComplianceData(List<AccountAdjustPlanInfoDto> planInfoList, Map<ComponentsEnum, List<Integer>> componentsMap, boolean showRed) {
        for (AccountAdjustPlanInfoDto planInfoDto : planInfoList) {
            List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = planInfoDto.getAdjustComponentInfos();
            int sum = componentInfos.stream().mapToInt(c -> Optional.ofNullable(c.getAdjustAmount()).orElse(0)).sum();
            if (sum <= 0) {
                componentInfos.forEach(p -> {
                    ComponentsEnum components = p.getComponents();
                    p.setShowColor("GRAY");
                });
            }
        }
        if (showRed) {
            ListIterator<Map.Entry<ComponentsEnum, List<Integer>>> listIterator = new ArrayList<>(componentsMap.entrySet())
                    .listIterator(componentsMap.size());
            while (listIterator.hasPrevious()) {
                Map.Entry<ComponentsEnum, List<Integer>> previous = listIterator.previous();
                List<Integer> value = previous.getValue();
                if (value.get(0) > 0) {
                    break;
                }
                componentsMap.remove(previous.getKey());
            }
            for (AccountAdjustPlanInfoDto planInfoDto : planInfoList) {
                List<AccountAdjustPlanInfoDto.AdjustComponentInfo> componentInfos = planInfoDto.getAdjustComponentInfos();
                int sum = componentInfos.stream().mapToInt(c -> Optional.ofNullable(c.getAdjustAmount()).orElse(0)).sum();
                if (sum > 0) {
                    componentInfos.forEach(p -> {
                        ComponentsEnum components = p.getComponents();
                        if (componentsMap.containsKey(components)) {
                            p.setShowColor("RED");
                        }
                    });
                }
            }
        }
    }

    private boolean verifyComplianceOfAdjustAccount(AccountAdjustDetailResp detailResp, List<AccountAdjustPlanInfoDto> planInfoList,
                                                    Map<ComponentsEnum, List<Integer>> componentsMap, int downTotalFee,
                                                    int downTotalInterest, int downTotalLateFee,
                                                    int downTotalWarrantyFee, int downTotalAmcFee, int downTotalEarlySettle) {
        boolean warn;
        int totalAdjustAmount = detailResp.getTotalAdjustFee() + detailResp.getTotalAdjustInterest() +
                detailResp.getTotalAdjustLateFee() + detailResp.getTotalAdjustEarlySettle() + detailResp.getTotalAdjustWarrantyFee() + AmountUtil.null2Zero(detailResp.getTotalAdjustAmcFee());
        if (AccountAdjustOrderDirectionEnum.DOWN.name().equals(detailResp.getAdjustDirection())) {
            //下面的put的是按系统顺序不能动
            componentsMap.put(ComponentsEnum.INTEREST, getList(detailResp.getTotalAdjustInterest(), detailResp.getTotalLeftInterest()));
            componentsMap.put(ComponentsEnum.LATE_FEE, getList(detailResp.getTotalAdjustLateFee(), detailResp.getTotalLeftLateFee()));
            componentsMap.put(ComponentsEnum.EARLY_SETTLE_FEE, getList(detailResp.getTotalAdjustEarlySettle(), detailResp.getTotalLeftEarlySettle()));
            componentsMap.put(ComponentsEnum.AMC_FEE, getList(AmountUtil.null2Zero(detailResp.getTotalAdjustAmcFee()), AmountUtil.null2Zero(detailResp.getTotalLeftAmcFee())));
            componentsMap.put(ComponentsEnum.WARRANTY_FEE, getList(detailResp.getTotalAdjustWarrantyFee(), detailResp.getTotalLeftWarrantyFee()));
            componentsMap.put(ComponentsEnum.FEE, getList(detailResp.getTotalAdjustFee(), detailResp.getTotalLeftFee()));
            //先横向判断是否符合规则
            warn = checkSystemTransverseAdjustRules(componentsMap, totalAdjustAmount, "{}不符合系统横向调减规则");
            if (!warn) {
                //按订单号升序
                planInfoList = planInfoList.stream().sorted(Comparator.comparing(AccountAdjustPlanInfoDto::getStagePlanNo))
                        .collect(Collectors.toList());
                //纵向判断是否符合系统调张规则
                warn = checkSystemVerticalAdjustRules(planInfoList, componentsMap, AccountAdjustOrderDirectionEnum.DOWN);
            }
        } else {//调增
            //下面的put的是按系统顺序不能动
            componentsMap.put(ComponentsEnum.FEE, getList(detailResp.getTotalAdjustFee(), downTotalFee));
            componentsMap.put(ComponentsEnum.WARRANTY_FEE, getList(detailResp.getTotalAdjustWarrantyFee(), downTotalWarrantyFee));
            componentsMap.put(ComponentsEnum.AMC_FEE, getList(AmountUtil.null2Zero(detailResp.getTotalAdjustAmcFee()), AmountUtil.null2Zero(downTotalAmcFee)));
            componentsMap.put(ComponentsEnum.EARLY_SETTLE_FEE, getList(detailResp.getTotalAdjustEarlySettle(), downTotalEarlySettle));
            componentsMap.put(ComponentsEnum.LATE_FEE, getList(detailResp.getTotalAdjustLateFee(), downTotalLateFee));
            componentsMap.put(ComponentsEnum.INTEREST, getList(detailResp.getTotalAdjustInterest(), downTotalInterest));
            //先横向判断是否符合规则
            warn = checkSystemTransverseAdjustRules(componentsMap, totalAdjustAmount, "{}不符合系统横向调增规则");
            //再纵向判断是否符合系统调张规则
            if (!warn) {
                //先按订单号降序
                planInfoList = planInfoList.stream().sorted(Comparator.comparing(AccountAdjustPlanInfoDto::getStagePlanNo)
                        .reversed()).collect(Collectors.toList());
                //纵向判断是否符合系统调张规则
                warn = checkSystemVerticalAdjustRules(planInfoList, componentsMap, AccountAdjustOrderDirectionEnum.UP);
            }
        }
        return warn;
    }

    private boolean checkSystemVerticalAdjustRules(List<AccountAdjustPlanInfoDto> planList,
                                                   Map<ComponentsEnum, List<Integer>> componentsMap,
                                                   AccountAdjustOrderDirectionEnum adjustDirection) {
        for (Map.Entry<ComponentsEnum, List<Integer>> entry : componentsMap.entrySet()) {
            ComponentsEnum componentsEnum = entry.getKey();
            //该成份的所有订单的总调账金额
            Integer total = entry.getValue().get(0);
            for (AccountAdjustPlanInfoDto planInfoDto : planList) {
                Map<ComponentsEnum, AccountAdjustPlanInfoDto.AdjustComponentInfo> componentMap = planInfoDto
                        .getAdjustComponentInfos().stream().collect(Collectors.toMap(AccountAdjustPlanInfoDto
                                .AdjustComponentInfo::getComponents, Function.identity()));
                AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo = componentMap.get(componentsEnum);
                //最大可调金额
                Integer maxAmount = AccountAdjustOrderDirectionEnum.DOWN.equals(adjustDirection) ?
                        AmountUtil.null2Zero(componentInfo.getLeftAmount()) : AmountUtil.null2Zero(componentInfo.getDownAmount());
                //实际调金额
                Integer adjustAmount = componentInfo.getAdjustAmount() == null ? 0 : componentInfo.getAdjustAmount();
                total -= adjustAmount;
                if (maxAmount > adjustAmount && total > 0) {
                    //说明在该成份的总调账金额充足的情况下，但这个分期的成分没有还完，就还下面的分期，不符合系统调账规则
                    log.info("{}分期的{}成份{}不符合纵向系统调账规则", planInfoDto.getStagePlanNo(), componentsEnum.getDesc(), adjustDirection.getDesc());
                    return true;
                }
            }
        }
        return false;
    }

    private boolean checkSystemTransverseAdjustRules(Map<ComponentsEnum, List<Integer>> componentsMap, int remainAdjustAmount, String msg) {
        for (Map.Entry<ComponentsEnum, List<Integer>> entry : componentsMap.entrySet()) {
            ComponentsEnum componentsEnum = entry.getKey();
            remainAdjustAmount -= entry.getValue().get(0);
            if (entry.getValue().get(1) > entry.getValue().get(0) && remainAdjustAmount > 0) {
                log.info(msg, componentsEnum.getDesc());
                return true;
            }
        }
        return false;
    }

    private List<Integer> getList(Integer firstAmount, Integer secondAmount) {
        List<Integer> list = new ArrayList<>();
        list.add(firstAmount);
        list.add(secondAmount);
        return list;
    }

    private int getPlanTotalAdjustAmount(AccountAdjustBo.AccountAdjustTransLogInfo logInfo) {
        return Optional.ofNullable(logInfo.getFee()).orElse(0) +
                Optional.ofNullable(logInfo.getInterest()).orElse(0) +
                Optional.ofNullable(logInfo.getLateFee()).orElse(0) +
                Optional.ofNullable(logInfo.getWarrantyFee()).orElse(0) +
                Optional.ofNullable(logInfo.getAmcFee()).orElse(0) +
                Optional.ofNullable(logInfo.getEarlySettle()).orElse(0);
    }

    private AccountAdjustPlanInfoDto.AdjustComponentInfo getReturnComponentsInfo(ComponentsEnum componentsEnum, Integer leftAmount,
                                                                                 Integer adjustAmount, Integer downAmount, String adjustDirection) {
        AccountAdjustPlanInfoDto.AdjustComponentInfo componentInfo = new AccountAdjustPlanInfoDto.AdjustComponentInfo();
        componentInfo.setComponents(componentsEnum);
        componentInfo.setLeftAmount(leftAmount);
        componentInfo.setAdjustAmount(adjustAmount == null ? 0 : adjustAmount);
        int afterAmount = AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection) ? Optional.ofNullable(leftAmount).orElse(0)
                - Optional.ofNullable(adjustAmount).orElse(0) : Optional.ofNullable(leftAmount).orElse(0)
                + Optional.ofNullable(adjustAmount).orElse(0);
        componentInfo.setAfterLeftAmount(afterAmount);
        componentInfo.setDownAmount(getTotalDownFee(downAmount));
        return componentInfo;
    }


    public void abortAccountAdjust(String workOrderNos) {
        String[] splits = workOrderNos.split(",");
        List<String> workOrderNoList = new ArrayList<>(Arrays.asList(splits));
        workOrderNoList.forEach(v -> {
            accountAdjustProxy.rejectWorkOrder(v, null, "废弃Job触发踢退功能");
            log.info("废弃工单job手动触发完成，工单号:{}", v);
        });
    }

    public CheckAdjustUpMoreThanTotalDownAmountResp checkAdjustUpAdjustDownAmount(AccountAdjustBo.AccountAdjustWorkOrderInfo workOrderInfo1) {
        String adjustDirection = workOrderInfo1.getAdjustDirection();
        JSONObject jsonObject = JSONObject.parseObject(workOrderInfo1.getExtend());
        adjustDirection = StringUtils.isBlank(adjustDirection) ? jsonObject.getString(Constants.FEE_DIRECTION) : adjustDirection;
        boolean flag = false;
        if (DirectionEnum.UP.name().equals(adjustDirection)) {
            List<AccountAdjustBo.AccountAdjustTransLogInfo> logInfos1 = accountAdjustProxy.queryTransLogRecoredByWorkOrderNo(workOrderInfo1.getWorkOrderNo());
            Map<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> transLogInfoMap = logInfos1.stream()
                    .collect(Collectors.groupingBy(AccountAdjustBo.AccountAdjustTransLogInfo::getWorkOrderNo));
            for (Map.Entry<String, List<AccountAdjustBo.AccountAdjustTransLogInfo>> stringListEntry : transLogInfoMap.entrySet()) {
                if (flag) {
                    break;
                }
                String orderNo = stringListEntry.getKey();
                List<AccountAdjustBo.AccountAdjustTransLogInfo> logInfos = stringListEntry.getValue();

                Map<String, AccountAdjustBo.AccountAdjustTransLogInfo> collect = logInfos.stream()
                        .filter(s -> getPlanTotalAdjustAmount(s) > 0).collect(Collectors.toMap(AccountAdjustBo
                                .AccountAdjustTransLogInfo::getStagePlanNo, Function.identity()));
                List<AccountAdjustBo.AccountAdjustFeeAccountInfo> accountInfos = accountAdjustProxy
                        .queryFeeRecordByStagePlanNos(new ArrayList<>(collect.keySet()));
                StringBuilder stringBuffer = new StringBuilder();
                for (AccountAdjustBo.AccountAdjustFeeAccountInfo accountInfo : accountInfos) {
                    String stagePlanNo = accountInfo.getStagePlanNo();
                    AccountAdjustBo.AccountAdjustTransLogInfo logInfo = collect.get(stagePlanNo);
                    if (IntegerUtil.nullToZeroInt(logInfo.getFee()) > 0 &&
                            IntegerUtil.nullToZeroInt(accountInfo.getFee()) < 0) {
                        stringBuffer.append("利息、");
                    }
                    if (IntegerUtil.nullToZeroInt(logInfo.getWarrantyFee()) > 0 &&
                            IntegerUtil.nullToZeroInt(accountInfo.getWarrantyFee()) < 0) {
                        stringBuffer.append("担保费、");
                    }
                    if (IntegerUtil.nullToZeroInt(logInfo.getEarlySettle()) > 0 &&
                            IntegerUtil.nullToZeroInt(accountInfo.getEarlySettle()) < 0) {
                        stringBuffer.append("提前结清手续费、");
                    }
                    if (IntegerUtil.nullToZeroInt(logInfo.getLateFee()) > 0 &&
                            IntegerUtil.nullToZeroInt(accountInfo.getLateFee()) < 0) {
                        stringBuffer.append("违约金、");
                    }
                    if (IntegerUtil.nullToZeroInt(logInfo.getInterest()) > 0 &&
                            IntegerUtil.nullToZeroInt(accountInfo.getInterest()) < 0) {
                        stringBuffer.append("罚息");
                    }
                    if (stringBuffer.length() > 0) {
                        flag = true;
                        log.info("{}的{}的{}成份的调增金额大于该成份的累计调减金额！", orderNo, stagePlanNo, stringBuffer);
                        break;
                    }
                }
            }
        }
        return CheckAdjustUpMoreThanTotalDownAmountResp.builder().flag(flag).build();
    }


    public CheckAdjustUpMoreThanTotalDownAmountResp bpmApprovedCheck(String taskNo) {
        AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo = accountAdjustProxy.queryWorkOrderRecoredByTaskNo(taskNo);
        if (Objects.isNull(accountAdjustWorkOrderInfo)) {
            log.warn("根据任务号{}找不到对应调账工单信息", taskNo);
            throw new CjjClientException(12001, "调账工单不存在，请踢退或者联系开发人员");
        }
        checkWorkOrderStatus(accountAdjustWorkOrderInfo);
        String workOrderNo = accountAdjustWorkOrderInfo.getWorkOrderNo();
        List<AccountAdjustBo.AccountAdjustTransLogInfo> transLogInfos = accountAdjustProxy.queryTransLogRecoredByWorkOrderNo(workOrderNo);
        checkAccountAdjustTransLogInfo(transLogInfos, workOrderNo);
        verifyOrderInfoWhenAccountAdjustPass(accountAdjustWorkOrderInfo, transLogInfos);
        return checkAdjustUpAdjustDownAmount(accountAdjustWorkOrderInfo);
    }

    public String uploadFile(MultipartFile multipartFile) {
        String originalFilename = multipartFile.getOriginalFilename();
        String timeStr = DateTransUtil.localDateTimeToString(DateTransUtil.dateToLocalDateTime(new Date()), "yyyyMMddhhmmssSSS");
        String id = timeStr + "_" + originalFilename;
        fileUploadService.upload(id, FOLDER_NAME, multipartFile);
        return FOLDER_NAME + "/" + id;
    }

    /**
     * 过滤提交的分期
     *
     * @param ordersInfo
     */
    public void filterPlan(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        List<String> planList = workOrderReq.getPlanInfos().stream()
                .map(AccountAdjustPlanInfoDto::getStagePlanNo)
                .distinct()
                .collect(Collectors.toList());
        // 过滤提交的分期
        ordersInfo.getTermList().removeIf(o -> !planList.contains(o.getTermId()));
        Checker.checkAndThrowException(CollectionUtils.isEmpty(ordersInfo.getTermList()), "提交的分期发生了变化，请重新查询订单试算");
    }

    /**
     * 横向调账需要对提交的数据进行处理（因为提交的是部分分期，但是提交的调整总和都是按照订单提交的，所以要重新计算）
     *
     * @param workOrderReq 前端请求数据
     * @param ordersInfo   后端保存的订单数据
     */
    public void handleTransverseAdjustData(AccountAdjustWorkOrderReq workOrderReq, LoanInfoNewItemFeign ordersInfo) {
        // 1. 判断分期数是否一致：如果前端提交的为全分期，不需要进行特殊处理
        List<AccountAdjustPlanInfoDto> planInfos = workOrderReq.getPlanInfos();
        int planInfosSize = planInfos.size();
        List<LoanTermNewItemFeign> termList = ordersInfo.getTermList();
        if (planInfosSize == termList.size()) {
            return;
        }
        // 部分分期调整
        // 2. 对后续分期进行补全（调账后的成分金额和原来一直）
//    for (int i = planInfosSize; i < termList.size(); i++) {
//      LoanTermNewItemFeign termInfo = termList.get(i);
//      AccountAdjustPlanInfoDto planInfoDto = convertLoanTermToAdjustPlan(termInfo);
//      planInfos.add(planInfoDto);
//    }

        // 3. 重新计算前端传回的成分总额
        // 调账金额相关成分属性
        int totalAdjustAmount = 0;
        int totalAdjustFee = 0;
        int totalAdjustEarlySettle = 0;
        int totalAdjustInterest = 0;
        int totalAdjustLateFee = 0;
        int totalAdjustWarrantyFee = 0;
        int totalAdjustAmcFee = 0;
        // 原金额相关成分属性
        int totalLeftAmount = 0;
        int totalLeftFee = 0;
        int totalLeftEarlySettle = 0;
        int totalLeftInterest = 0;
        int totalLeftLateFee = 0;
        int totalLeftPrinciple = 0;
        int totalLeftWarrantyFee = 0;
        int totalLeftAmcFee = 0;
        //
        for (int i = 0; i < planInfosSize; i++) {
            AccountAdjustPlanInfoDto planInfo = planInfos.get(i);
            LoanTermNewItemFeign termInfo = termList.get(i);
            Checker.checkAndThrowException(!planInfo.getStagePlanNo().equals(termInfo.getTermId()), "提交分期错误");
            totalAdjustAmount += planInfo.getAdjustComponentInfos().stream().mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustEarlySettle += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.EARLY_SETTLE_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustInterest += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.INTEREST.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustLateFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.LATE_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustWarrantyFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.WARRANTY_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();
            totalAdjustAmcFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.AMC_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getAdjustAmount).sum();

            totalLeftAmount += planInfo.getAdjustComponentInfos().stream().mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftInterest += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.INTEREST.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftEarlySettle += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.EARLY_SETTLE_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftWarrantyFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.WARRANTY_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftPrinciple += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.PRINCIPAL.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftLateFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.LATE_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
            totalLeftAmcFee += planInfo.getAdjustComponentInfos().stream().filter(x -> ComponentsEnum.AMC_FEE.equals(x.getComponents())).mapToInt(AccountAdjustPlanInfoDto.AdjustComponentInfo::getLeftAmount).sum();
        }
        // 设置值
        workOrderReq.setTotalAdjustAmount(totalAdjustAmount);
        workOrderReq.setTotalAdjustInterest(totalAdjustInterest);
        workOrderReq.setTotalAdjustFee(totalAdjustFee);
        workOrderReq.setTotalAdjustEarlySettle(totalAdjustEarlySettle);
        workOrderReq.setTotalAdjustLateFee(totalAdjustLateFee);
        workOrderReq.setTotalAdjustWarrantyFee(totalAdjustWarrantyFee);
        workOrderReq.setTotalAdjustAmcFee(totalAdjustAmcFee);

//    totalLeftAmount = totalLeftInterest + totalLeftLateFee + totalLeftFee + totalLeftPrinciple + totalLeftWarrantyFee + totalLeftEarlySettle;
        workOrderReq.setTotalLeftAmount(totalLeftAmount);
        workOrderReq.setTotalLeftInterest(totalLeftInterest);
        workOrderReq.setTotalLeftFee(totalLeftFee);
        workOrderReq.setTotalLeftEarlySettle(totalLeftEarlySettle);
        workOrderReq.setTotalLeftWarrantyFee(totalLeftWarrantyFee);
        workOrderReq.setTotalLeftPrinciple(totalLeftPrinciple);
        workOrderReq.setTotalLeftLateFee(totalLeftLateFee);
        workOrderReq.setTotalLeftAmcFee(totalLeftAmcFee);
    }


    /**
     * 组装新增工单的字段参数
     *
     * @param overdueDays         客户最大逾期天数
     * @param adjustDimensionEnum
     * @param adjustSourceEnum
     * @param expireDayAutoAdjust 约定期内（天）未还款自动调增
     * @return
     */
    public AccountAdjustWorkOrderExtBO buildAccountAdjustWorkOrderExtBO(Integer overdueDays,
                                                                        AdjustDimensionEnum adjustDimensionEnum,
                                                                        AdjustSourceEnum adjustSourceEnum,
                                                                        Integer expireDayAutoAdjust) {
        log.info("overdueDays = {}, adjustDimensionEnum = {}, adjustSourceEnum = {}, expireDayAutoAdjust = {}",
                overdueDays, adjustDimensionEnum, adjustSourceEnum, expireDayAutoAdjust);
        return buildAccountAdjustWorkOrderExtBO(overdueDays,
                adjustDimensionEnum,
                adjustSourceEnum,
                expireDayAutoAdjust, null, null);
    }

    /**
     * 组装新增工单的字段参数
     *
     * @param overdueDays         客户最大逾期天数
     * @param adjustDimensionEnum
     * @param adjustSourceEnum
     * @param expireDayAutoAdjust 约定期内（天）未还款自动调增
     * @return
     */
    public AccountAdjustWorkOrderExtBO buildAccountAdjustWorkOrderExtBO(Integer overdueDays,
                                                                        AdjustDimensionEnum adjustDimensionEnum,
                                                                        AdjustSourceEnum adjustSourceEnum,
                                                                        Integer expireDayAutoAdjust,
                                                                        String uid, ConfirmScenceEnum confirmScenceEnum) {
        log.info("overdueDays = {}, adjustDimensionEnum = {}, adjustSourceEnum = {}, expireDayAutoAdjust = {}, uid = {}, confirmScence = {}",
                overdueDays, adjustDimensionEnum, adjustSourceEnum, expireDayAutoAdjust, uid, JSON.toJSONString(confirmScenceEnum));
        AccountAdjustWorkOrderExtBO accountAdjustWorkOrderExtBO = new AccountAdjustWorkOrderExtBO();
        accountAdjustWorkOrderExtBO.setOverdueDays(overdueDays);
        accountAdjustWorkOrderExtBO.setExpireDayAutoAdjust(expireDayAutoAdjust);
        accountAdjustWorkOrderExtBO.setAdjustDimension(adjustDimensionEnum != null ? adjustDimensionEnum.name() : null);
        accountAdjustWorkOrderExtBO.setAdjustSource(adjustSourceEnum != null ? adjustSourceEnum.getValue() : null);
        accountAdjustWorkOrderExtBO.setUid(uid);
        accountAdjustWorkOrderExtBO.setConfirmScenceEnum(confirmScenceEnum);
        return accountAdjustWorkOrderExtBO;
    }

    /**
     * 获取约定期内（天）未还款自动调增信息
     *
     * @return
     */
    private ExpireDayAutoAdjustResp getExpireDayAutoAdjustResp(String stageOrderNo, String departmentName) {
        String expireDayAutoAdjustSwitch = configs.getRepayReserveConfigBo().getExpireDayAutoAdjustSwitch();
        List<String> expireDayAutoAdjustOrders = configs.getRepayReserveConfigBo().getExpireDayAutoAdjustOrders();
        log.info("expireDayAutoAdjustSwitch = {}", expireDayAutoAdjustSwitch);
        // 开关
        if (cn.caijiajia.accountingoperation.constant.Constants.CLOSE.equals(expireDayAutoAdjustSwitch)) {
            log.info("开关关闭状态");
            return null;
        }
        // 指定订单
        if (CollectionUtils.isNotEmpty(expireDayAutoAdjustOrders) && !expireDayAutoAdjustOrders.contains(stageOrderNo)) {
            log.info("expireDayAutoAdjustOrders = {}", JSON.toJSONString(expireDayAutoAdjustOrders));
            return null;
        }
        Integer expireDayAutoAdjust = configs.getRepayReserveConfigBo().getExpireDayAutoAdjust();
        log.info("expireDayAutoAdjust = {}", expireDayAutoAdjust);
        ExpireDayAutoAdjustResp expireDayAutoAdjustResp = null;
        if (expireDayAutoAdjust != null) {
            // 展现页面的话术
            String expireDayAutoAdjustDes = String.format(cn.caijiajia.accountingoperation.constant.Constants.EXPIRE_DAY_AUTO_ADJUST_DES, expireDayAutoAdjust);
            // 贷后部门默认勾选
            String isCheckBox = cn.caijiajia.accountingoperation.constant.Constants.N;
            if (OperatorGroupEnum.collection.name().equals(departmentName)) {
                isCheckBox = cn.caijiajia.accountingoperation.constant.Constants.Y;
            }

            expireDayAutoAdjustResp = new ExpireDayAutoAdjustResp();
            expireDayAutoAdjustResp.setExpireDayAutoAdjust(expireDayAutoAdjust);
            expireDayAutoAdjustResp.setExpireDayAutoAdjustDes(expireDayAutoAdjustDes);
            expireDayAutoAdjustResp.setIsCheckBox(isCheckBox);
        }
        return expireDayAutoAdjustResp;
    }

    /**
     * 调账结清，推送到资金组
     * @param orderNo
     * @param adjustSerial
     * @param accountAdjustWorkOrder
     * @param accountAdjustTransLogs
     */
    public void adjustSettleSendBankgateway(String orderNo,
                                            String adjustSerial,
                                            AccountAdjustWorkOrder accountAdjustWorkOrder,
                                            List<AccountAdjustTransLog> accountAdjustTransLogs) {
        log.info("开始处理是否调账结清, adjustSettleSendBankgateway , workOrderNo = {}, orderNo = {}", accountAdjustWorkOrder.getWorkOrderNo(), orderNo);
        try {
            Map<String, Object> accountAdjustConfig = configs.getAccountAdjustConfig();
            // 推送资金组开关，open-打开，close-关闭
            String isOpen = accountAdjustConfig.get("sendBankGateway") == null ?
                    cn.caijiajia.accountingoperation.constant.Constants.CLOSE : String.valueOf(accountAdjustConfig.get("sendBankGateway"));
            log.info("isOpen = {}", isOpen);
            if (!cn.caijiajia.accountingoperation.constant.Constants.OPEN.equals(isOpen)) {
                log.info("!isOpen");
                return;
            }
            // 本次是否调减方向
            String adjustDirection = accountAdjustWorkOrder.getAdjustDirection();
            boolean isDown = AccountAdjustOrderDirectionEnum.DOWN.name().equals(adjustDirection);
            log.info("调账方向 adjustDirection = {} ", adjustDirection);
            if (!isDown) {
                log.info("本次调账方向非调减");
                return;
            }

            TNQBillRespFeign byBills = billClientProxy.findByBills(Collections.singletonList(orderNo), RangeType.T);
            LoanInfoNewItemFeign loanInfoNewItemFeign = byBills.getLoanList().get(0);

            Map<String, LoanTermNewItemFeign> termCollect = loanInfoNewItemFeign.getTermList().stream().collect(Collectors.toMap(LoanTermNewItemFeign::getTermId, Function.identity()));

            // 本次结清的分期
            List<AccountAdjustTransLog> AccountAdjustTransLogCollect = accountAdjustTransLogs.stream()
                    .filter(o -> termCollect.get(o.getStagePlanNo()) != null
                            && TermStatus.S.name().equals(termCollect.get(o.getStagePlanNo()).getTermStatus().name()))
                    .collect(Collectors.toList());
            log.info("本次调账结清的分期 = {}", JSON.toJSONString(AccountAdjustTransLogCollect));
            if (CollectionUtils.isEmpty(AccountAdjustTransLogCollect)) {
                log.info("本次没有调账结清的分期");
                return;
            }

            IncomeNotify incomeNotify = buildIncomeNotify(adjustSerial,
                    loanInfoNewItemFeign,
                    AccountAdjustTransLogCollect,
                    orderNo,
                    termCollect);
            log.info("调账结清，推送到资金组参数 = {}", JSON.toJSONString(incomeNotify));
            bankGatewayProxyService.incomeNotify(incomeNotify);
        } catch (Exception e) {
            log.error("调账结清，推送到资金组异常，订单号 = {}", orderNo, e);
        }
    }

    private IncomeNotify buildIncomeNotify(String adjustSerial,
                                           LoanInfoNewItemFeign loanInfoNewItemFeign,
                                           List<AccountAdjustTransLog> accountAdjustTransLogs,
                                           String orderNo,
                                           Map<String, LoanTermNewItemFeign> termCollect) {

        int defaultNum = 0;
        // 约定默认值
        Map<String, Object> ext = new HashMap<>();
        ext.put("online", Boolean.FALSE);
        ext.put("payFinishTime", DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL));
        ext.put("settle", "S".equals(loanInfoNewItemFeign.getLoanStatus()));
        ext.put("multiShare", Boolean.FALSE);

        IncomeNotify incomeNotify = new IncomeNotify();
        incomeNotify.setStageOrderNo(orderNo);
        incomeNotify.setBank(loanInfoNewItemFeign.getBank());
        incomeNotify.setBizSerial(adjustSerial + "_" + orderNo);
        incomeNotify.setDeductChannel("PAYMENT");
        incomeNotify.setUid(loanInfoNewItemFeign.getUid());
        incomeNotify.setExt(JSON.toJSONString(ext));
        // 分期信息
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        for (AccountAdjustTransLog accountAdjustTransLog : accountAdjustTransLogs) {
            LoanTermNewItemFeign termNewItemFeign = termCollect.get(accountAdjustTransLog.getStagePlanNo());
            // 取调账分期结清的paidOutTime
            incomeNotify.setRepaymentDate(termNewItemFeign.getPaidOutTime());

            IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
            notifyPlan.setStageOrderNo(orderNo);
            notifyPlan.setStageNo(Integer.parseInt(termNewItemFeign.getTermNo()));
            // 因订单已经结清，本次分期调账后实还的字段都为0
            notifyPlan.setTotalAmount(defaultNum);
            notifyPlan.setRealRepayAmount(defaultNum);
            notifyPlan.setLeftAmount(defaultNum);
            notifyPlan.setPrinciple(defaultNum);
            notifyPlan.setFee(defaultNum);
            notifyPlan.setWarrantyFee(defaultNum);
            notifyPlan.setInterest(defaultNum);
            notifyPlan.setLateFee(defaultNum);
            notifyPlan.setMerchantFee(defaultNum);
            notifyPlan.setPrepaymentFee(defaultNum);
            notifyPlan.setLeftPrinciple(defaultNum);
            notifyPlan.setLeftFee(defaultNum);
            notifyPlan.setLeftInterest(defaultNum);
            // 当期还款状态
            notifyPlan.setStatus(StagePlanStatusEnum.PAY_OFF.name());
            // 取到期还款日
            notifyPlan.setRepayDate(termNewItemFeign.getPmtDueDate());
            // 本次调账利息减免
            notifyPlan.setFeeFree(IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee()));
            // 本次调账担保费减免
            notifyPlan.setWarrantyFeeFree(IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee()));
            // 本次调账提前结清手续费减免
            notifyPlan.setPrepaymentFeeFree(IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle()));
            // 本次调账罚息减免
            notifyPlan.setInterestFree(IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest()));
            // 本次调账违约金减免
            notifyPlan.setPenaltyFree(IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee()));
            // 本次调账服务费减免
            notifyPlan.setServiceChargeFree(defaultNum);
            // 本次调账其他减免费用
            notifyPlan.setOtherFree(defaultNum);

            notifyPlans.add(notifyPlan);
        }
        incomeNotify.setNotifyPlans(notifyPlans);
        return incomeNotify;
    }


    /**
     * 账务调整fpn解锁
     * @param externalData
     */
    public void fpnAdjustCancel(String externalData) {
        ExternalData data = new ExternalData();
        if (StringUtils.isNotBlank(externalData)) {
            data = new Gson().fromJson(externalData, ExternalData.class);
        }
        Integer limit = Objects.nonNull(data.getLimit()) ? data.getLimit() : AdjustConstants.CANCEL_LIMIT;
        Integer startId = AdjustConstants.CANCEL_START_ID;
        Integer successCount = 0;
        Integer failCount = 0;
        Integer total = 0;

        while (true) {
            List<AccountAdjustWorkOrder> records = accountAdjustWorkOrderRepository.queryByStatus(WorkOrderStatusEnum.SUCCESS, limit, startId);
            if (CollectionUtils.isEmpty(records)) {
                log.info("批量解锁完成,总数{},成功数{}, 失败数{}",total, successCount, failCount);
                break;
            }
            int size = records.size();
            startId = records.get(size-1).getId();
            total += size;
            for (AccountAdjustWorkOrder record : records) {
                // 解锁
                boolean result = fpnAdjustCancel(record);
                if (result) {
                    successCount++;
                }else {
                    failCount++;
                }
            }

        }

    }

    /**
     * 富强公证过期自动取消
     * @param record
     * @return
     */
    public boolean fpnAdjustCancel(AccountAdjustWorkOrder record) {
        try {
            AccountAdjustBo.AccountAdjustWorkOrderInfo adjustWorkOrderInfo = AccountAdjustBo.AccountAdjustWorkOrderInfo
                    .builder()
                    .busiType(record.getBusiType())
                    .bizSerial(record.getBizSerial())
                    .workOrderNo(record.getWorkOrderNo()).build();
            // 1. 调用loancore解锁 可直接调用
            unlockOrder(adjustWorkOrderInfo);
            // 2. 工单失效
            accountAdjustProxy.endWorkOrder(record.getWorkOrderNo(), WorkOrderStatusEnum.SUCCESS.getBizName(), WorkOrderStatusEnum.FAIL, "富强公证过期自动取消");
            return true;
        } catch (Exception e) {
            log.warn("富强公证过期自动取消失败，工单号：{}", record.getWorkOrderNo(), e);
            return false;
        }
    }


}
