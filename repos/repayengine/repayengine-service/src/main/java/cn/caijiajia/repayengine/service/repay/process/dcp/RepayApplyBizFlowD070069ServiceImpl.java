package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feignclient.CardFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.SmartFunSwitchCode;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.impl.function.ConfigSmartFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.*;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.cls.param.sdk.ProductFactoryManager;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * fork from P070069S2
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD070069ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private AccountClient accountClient;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private IRepaymentBillService repaymentBillService;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private IRefundBillService refundBillService;
    @Autowired
    private RepayEngineProducer repayEngineProducer;
    @Autowired
    private Configs configs;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ProductMappingService productMappingService;

    @Autowired
    private ProductFactoryManager productFactoryManager;

    @Autowired
    private ConfigSmartFunctions configSmartFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D070069;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        // 根据loan的结清列表获取本次还款所有结清订单的详细信息
        // 如果上游没有传入结清的订单编号(如扣款失败时)，此处则需要拦截，否则传入payOffStageOrderList为空时会查询出所有已结清订单并对订单进行退款
        List<StageOrderWrapper> payOffStageOrderList;
        try {
            List<String> payOffStageOrderNoList = repayContext.getStageOrderWrapperList().stream()
                    .filter(stageOrderWrapper -> StageOrderStatus.PAY_OFF.name().equals(stageOrderWrapper.getOrderStatus()))
                    .map(StageOrderWrapper::getStageOrderNo)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(payOffStageOrderNoList)) {
                return createSuccessProcessResult();
            }
            payOffStageOrderList = loanCoreQueryService.listStageOrderWrapper(repayContext.getUid(), payOffStageOrderNoList, null,
                    ContractQueryRangeEnum.BNP.getRange(), Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()), null, Lists.newArrayList(StageOrderStatus.PAY_OFF));

        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("D070069对已结清订单发起退款出现异常", repayContext.getBo().getBizSerial()));
            return createPausedProcessResult("D070069对已结清订单发起退款出现异常");
        }

        Map<String, String> repaymentBillNoByOrderNoMap = Maps.newHashMap();
        for (RepaymentBillHandleForDcp repaymentBillHandleForDcp : repayContext.getBo().getRepaymentBillHandleForDcpList()) {
            repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getStagePlanRepayComponentList().forEach(stagePlanRepayComponent -> {
                repaymentBillNoByOrderNoMap.put(stagePlanRepayComponent.getStageOrderNo(), repaymentBillHandleForDcp.getRepaymentBillNo());
            });
        }
        // 执行本次用户还款已结清订单预退款（批量），返回退款失败原因
        String refundMsg = doPreRefunds(repayContext.getUid(), repayContext.getBo().getRepayApplyNo(), payOffStageOrderList, repaymentBillNoByOrderNoMap);

        if (StringUtils.isNotEmpty(refundMsg)) {
            String retMsg = String.format("预退款异常,repayApplyNo=%s:", repayContext.getBo().getRepayApplyNo()) + refundMsg;
            return createPausedProcessResult(StringUtils.left(retMsg, 216));
        }
        return createSuccessProcessResult();
    }

    private String doPreRefunds(String uid, String repayApplyNo, List<StageOrderWrapper> payOffStageOrderList, Map<String, String> repaymentBillNoByOrderNoMap) {
        StringBuilder refundMsg = new StringBuilder();
        // 事务：退款试算结果保存,并且生产Event事件
        payOffStageOrderList.forEach(item -> {
            String retMsg = doPreRefund(uid, repayApplyNo, item, repaymentBillNoByOrderNoMap);
            refundMsg.append(ObjectUtils.defaultIfNull(retMsg, ""));
        });
        return refundMsg.toString();
    }

    /**
     * 退款预处理事件
     *
     * @return 预处理失败原因
     */
    private String doPreRefund(String uid, String repayApplyNo, StageOrderWrapper item, Map<String, String> repaymentBillNoByOrderNoMap) {
        try {
            initRefundBill(uid, repayApplyNo, item, repaymentBillNoByOrderNoMap);
        } catch (CjjClientException | CjjServerException e) {
            RE_LOG.error(e, LogPayLoad.of("D070069预退款处理异常:repayApplyNo=" + repayApplyNo, item.getStageOrderNo()));
            return String.format("%s[%s]|", item.getStageOrderNo(), e.getMessage());
        }
        return null;
    }

    private void initRefundBill(String uid, String repayApplyNo, StageOrderWrapper stageOrder, Map<String, String> repaymentBillNoByOrderNoMap) {
        // 调用 feeCalculator 打包退款试算
        Map<String, RefundTrialOrderResp> refundTrialMap = invokerRefundTrail(repayApplyNo, stageOrder);

        // 订单退款幂等处理
        checkStageOrderRefund(stageOrder);

        // 构造退款单信息
        RefundBill refundBill = buildRefundBill(uid, repayApplyNo, stageOrder, refundTrialMap);

        // 更新还款单编号
        refreshRefundBill(stageOrder.getStageOrderNo(), refundBill, repaymentBillNoByOrderNoMap);

        // 根据资金配置中心更新退款单信息
        refreshRefundBillByFundConfig(refundBill, stageOrder, refundTrialMap);

        // 更新退款卡信息
        fetchRefundOverAcctInfo(refundBill);

        // 事务保存退款事件
        refundBillService.initRefundBillEvent(refundBill);

        // 通知账单更新应退款金额
        notifyRefundInfo2Loan(stageOrder.getStageOrderNo(), refundBill);


    }

    private void checkStageOrderRefund(StageOrderWrapper stageOrder) {
        if (refundBillService.isStageOrderRefunded(stageOrder)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_REFUND_REPEATED);
        }
    }


    private void refreshRefundBill(String stageOrderNo, RefundBill refundBill, Map<String, String> repaymentBillNoByOrderNoMap) {
        String repaymentBillNo = repaymentBillNoByOrderNoMap.get(stageOrderNo);
        if (StringUtils.isBlank(repaymentBillNo)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_NOT_PAYED_BY_CURRENT_REPAY);
        }
        refundBill.setRepayentBillNo(repaymentBillNo);
    }

    private void notifyRefundInfo2Loan(String stageOrderNo, RefundBill refundBill) {
        if (RefundStatus.INIT != refundBill.getRefundStatus()) {
//            log.warn(String.format("退款单状态%s不支持推送退款信息到loan.refundBillNo=%s", refundBill.getRefundStatus().name(), refundBill.getRefundBillNo()));
            return;
        }
        try {
            RefundIncomeReq refundIncomeReq = RefundIncomeReq.builder()
                    .requestSerial(UUID.randomUUID().toString())
                    .orderNo(stageOrderNo)
                    .refundAmount(refundBill.getRefundAmount())
                    .requestType(RefundIncomeReq.RequestEnum.APPLY)
                    // DEBIT-溢缴款 DEBIT_CARD-银行卡
                    .refundChannel(refundBill.getPayType())
                    .build();
            loanCoreRepayService.orderRefundIncome(refundIncomeReq);
        } catch (CjjException cee) {
            log.warn(String.format("退款单推送退款信息到loan异常，推送失败，忽略本次推送（不重试）,状态=%s, refundBillNo=%s",
                    refundBill.getRefundStatus().name(), refundBill.getRefundBillNo()), cee);
        }
    }

    private RefundBill buildRefundBill(String uid, String repayApplyNo, StageOrderWrapper item, Map<String, RefundTrialOrderResp> refundTrialMap) {
        return RefundBill.builder()
                .refundXamount(refundTrialMap.get(item.getStageOrderNo()).getThroughInterestRefundAmount())
                .refundYamount(refundTrialMap.get(item.getStageOrderNo()).getNotThroughInterestRefundAmount())
                .repayApplyNo(repayApplyNo)
                .refundBillNo(UUID.randomUUID().toString())
                .uid(uid)
                .stageOrderNo(item.getStageOrderNo())
                .assetBank(item.getBank().name())
                .assetId(item.getAssetId())
                .refundType("REPAY_REFUND")
                .refundDesc("还款返现")
                .createBy(CommonConst.REPAY_ENGINE)
                .updateBy(CommonConst.REPAY_ENGINE)
                .build();
    }

    private Map<String, RefundTrialOrderResp> invokerRefundTrail(String repayApplyNo, StageOrderWrapper stageOrder) {

        RefundTrialOrderV2 refundTrialOrder = new RefundTrialOrderV2();
        // refundTrialOrder.setFundFeeRateLimit(new BigDecimalBuilder(fundFeeRateLimit).divide(100).valueof());
        refundTrialOrder.setOrderNo(stageOrder.getStageOrderNo());
        refundTrialOrder.setAnnualFeeRate(NumberUtils.divide100(stageOrder.getAnnualFeeRate()));
        refundTrialOrder.setFirstInterestDate(stageOrder.getFirstInterestDate());
        refundTrialOrder.setRepayDate(stageOrder.getPayOffDate() == null ? DateUtil.toDate(LocalDateTime.now()) : stageOrder.getPayOffDate());
        refundTrialOrder.setTotalStage(stageOrder.getTotalStage());
        refundTrialOrder.setPrincipal(stageOrder.getPrincipal());
        refundTrialOrder.setBank(stageOrder.getBank().name());
        refundTrialOrder.setAssetId(stageOrder.getAssetId());

        if(stageOrder.getProductCd() != null){
            refundTrialOrder.setIsBill(productFactoryManager.isBillingByProductCd(stageOrder.getProductCd()));
            refundTrialOrder.setProductCd(stageOrder.getProductCd());
        }
        if(refundTrialOrder.getIsBill() == null){
            if(configSmartFunctions.isSwitchOn(SmartFunSwitchCode.PRODUCT_FACTORY_IS_BILL_FAILED)){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("uid",stageOrder.getUid());
                jsonObject.put("orderNo",stageOrder.getStageOrderNo());
                jsonObject.put("product",stageOrder.getProduct());
                MetricsLogger.logJson(SmartFunSwitchCode.PRODUCT_FACTORY_IS_BILL_FAILED.getFunSwitch().getFunName(),jsonObject);
            }

            refundTrialOrder.setIsBill(BusinessTypeEnum.ENJOY_PAY.equals(stageOrder.getBusinessType()) || BusinessTypeEnum.FUN_PAY.equals(stageOrder.getBusinessType()) ? Boolean.TRUE : Boolean.FALSE);
            ProductMapping productMapping = productMappingService.mapByBusinessTypeAndProduct(stageOrder.getBusinessType(),
                    stageOrder.getProduct() == null ? null : stageOrder.getProduct().name());
            refundTrialOrder.setProductCd(productMapping.getProductCd());
        }

        // ProductSubMapping productSubMapping = productMappingService.mapByStage(productMapping,
        // stageOrder.getTotalStage());
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
        refundTrialOrder.setCalculatorVersion(stageOrder.getCalculatorVersion());
        refundTrialOrder.setSettleConfigs(stageOrder.getSettleConfigs());
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/

        refundTrialOrder.setOriginalStagePlans(ConvertUtils.convertByMapper(stageOrder.getPlanInfoList(), RepayStagePlanBo.class, modelMapper));
        // 调用退款试算
        RefundTrialReqV2 refundTrialReq = new RefundTrialReqV2();
        refundTrialReq.setRepaySerial(repayApplyNo);
        refundTrialReq.setRepayStageOrders(Lists.newArrayList(refundTrialOrder));
        RefundTrialRespV2 refundTrialResp = feecalculatorClient.refundTrialV2(refundTrialReq);
        // 重组退款试算结果
        return refundTrialResp.getOrderRespList().stream().collect(Collectors.toMap(RefundTrialOrderResp::getOrderNo, Function.identity()));
    }

    private void refreshRefundBillByFundConfig(RefundBill refundBill, StageOrderWrapper stageOrder, Map<String, RefundTrialOrderResp> refundTrialMap) {
        RefundTrialOrderResp refundTrialOrderResp = refundTrialMap.get(stageOrder.getStageOrderNo());
        // 如果按照时间配置的规则没有被击中，则需要采用默认配置
        refundBill.setRefundAmount(refundTrialOrderResp.getRefundAmount());

        // 根据资金配置中心配置金额相关自动
        refundBill.setRefundSwitch(refundTrialOrderResp.getRefundFlag().toString());
        if (Boolean.TRUE.toString().equalsIgnoreCase(refundBill.getRefundSwitch())) {
            refundBill.setRefundStatus(RefundStatus.INIT);
        } else {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("资金配置中心退款开关配置为关闭");
        }
        if (RefundStatus.INIT.equals(refundBill.getRefundStatus()) && IntegerUtil.valueof(refundBill.getRefundAmount()) <= 0) {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("应退款金额不合法，退款单自动废弃");
        }
        // 退款金额不能小于资金配置中心的下限
        if (RefundStatus.INIT.equals(refundBill.getRefundStatus()) && IntegerUtil.add(refundBill.getRefundAmount(),
                -1 * refundTrialOrderResp.getMinRefundLimit()) < 0) {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("退款金额小于资金配置中心可退款金额下限");
        }
    }

    private void fetchRefundOverAcctInfo(RefundBill refundBill) {
        refundBill.setPayType(AccountTypeEnum.DEBIT.name());
        List<AccountWrapper> accountWrapperList = accountClient.getAccount(refundBill.getUid(), AccountTypeEnum.DEBIT, null);
        if (accountWrapperList == null || accountWrapperList.isEmpty()) {
            refundBill.setCardNo("");
            return;
        }
        Optional<AccountWrapper> accountWrapperOpt = accountWrapperList.stream()
                .filter(account -> BusinessTypeEnum.ENJOY_PAY.name().equals(account.getBusinessType()))
                .findFirst();

        if (!accountWrapperOpt.isPresent()) {
            refundBill.setCardNo("");
            return;
        }
        // 退款方向：溢缴款账户作为退款账户
        AccountWrapper accountWrapper = accountWrapperOpt.get();
        refundBill.setPayType(accountWrapper.getAccountType().name());
        refundBill.setCardNo(StringUtils.isEmpty(accountWrapper.getAccountNo()) ? "" : accountWrapper.getAccountNo());
        if (StringUtils.isEmpty(refundBill.getCardNo())) {
            refundBill.setCardNo("");
        }
    }
}
