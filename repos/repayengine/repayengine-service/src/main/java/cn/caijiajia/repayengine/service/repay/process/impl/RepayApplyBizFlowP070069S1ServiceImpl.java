package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.sunline.cls.param.sdk.ProductFactoryManager;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
@Service
public class RepayApplyBizFlowP070069S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final String KEY_NTHREAD = "nThread";
    private static final String REPAYENGINE_REFUND_ERROR = "repayengine_refund_error";
    private static final String REPAY_APPLY_NO = "repayApplyNo";
    private static final String REFUND_MSG = "refundMsg";
    private static final int MAX_WAIT_TASK_COUNT = 500;
    private static final String startedDateTime = "1970-01-01 00:00:01";
    private static final String endedDateTime = "2099-12-31 23:59:59";

    @Autowired
    private AccountClient accountClient;
    @Autowired
    private CardClient cardClient;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private IRepaymentBillService repaymentBillService;
    @Autowired
    private LoanClient loanClient;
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
    private IDeductBillService deductBillService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070069S1;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayRefund(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        repayFlowTraceProxy.repayRefund(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        //根据loan的结清列表获取本次还款所有结清订单的详细信息
        //如果上游没有传入结清的订单编号(如扣款失败时)，此处则需要拦截，否则传入payOffStageOrderList为空时会查询出所有已结清订单并对订单进行退款
        List<StageOrderWrapper> payOffStageOrderList = null;
        try {
            List<String> payOffStageOrderNoList = repayContext.getBo().getStagePlanItemList().stream()
                    .filter(stagePlanItem -> StageOrderStatus.PAY_OFF.name().equals(stagePlanItem.getOrderStatus()))
                    .map(StagePlanItem::getStageOrderNo)
                    .distinct()
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(payOffStageOrderNoList)) {
                return createPausedProcessResult(ErrorCode.PAY_OFF_STAGE_ORDER_NOT_FOUND_BY_REPAY.getMsg());
            }
            payOffStageOrderList = loanClient.getOrderDetailByConditions(repayContext.getUid(), null, payOffStageOrderNoList, Lists.newArrayList(StageOrderStatus.PAY_OFF.name()));
            if (CollectionUtils.isEmpty(payOffStageOrderList)) {
                return createPausedProcessResult(ErrorCode.PAY_OFF_STAGE_ORDER_NOT_FOUND_FOR_REFUND.getMsg());
            }
        } catch (Exception e) {
            return createPausedProcessResult(ErrorCode.PAY_OFF_STAGE_ORDER_NOT_FOUND_BY_REPAY.getMsg());
        }


        //执行本次用户还款已结清订单预退款（批量），返回退款失败原因
        String refundMsg = doPreRefunds(repayContext.getUid(), repayContext.getBo(), payOffStageOrderList);

        if (StringUtils.isNotEmpty(refundMsg)) {
            String retMsg = new StringBuffer(String.format("预退款异常,repayApplyNo=%s:", repayContext.getBo().getRepayApplyNo())).append(refundMsg).toString();
            String refundMsgStr = retMsg.substring(0, Math.min(refundMsg.length(), 216));
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(REPAY_APPLY_NO,repayContext.getBo().getRepayApplyNo());
            jsonObject.put(REFUND_MSG, refundMsgStr);
            MetricsLogger.logJson(REPAYENGINE_REFUND_ERROR,jsonObject);
            return createPausedProcessResult(refundMsgStr);
        }
        return createSuccessProcessResult();
    }

    private String doPreRefunds(String uid, RepayApplyBo repayApplyBo, List<StageOrderWrapper> payOffStageOrderList) {

        String repayCardNo = null;
        //在灰度配置内，使用当前还款卡作为返现卡。
        if(configFunctions.checkRepayCardRefundGaryConf(repayApplyBo.getRepayWay(),repayApplyBo.getUid())){
            List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
            if(CollectionUtils.isNotEmpty(deductBillList) ){
                repayCardNo = deductBillList.stream().filter(item -> PayType.isCard(item.getPayType())).findFirst().orElse(DeductBill.builder().build()).getPayInstrumentNo();
            }
        }
        StringBuilder refundMsg = new StringBuilder();
        //事务：退款试算结果保存,并且生产Event事件
        String finalRepayCardNo = repayCardNo;
        payOffStageOrderList.stream().forEach(item -> {
            String retMsg = doPreRefund(uid, repayApplyBo.getRepayApplyNo(), item, finalRepayCardNo);
            refundMsg.append(ObjectUtils.defaultIfNull(retMsg, ""));
        });
        return refundMsg.toString();
    }

    /**
     * 退款预处理事件
     *
     * @param uid
     * @param repayApplyNo
     * @param item
     * @return 预处理失败原因
     */
    private String doPreRefund(String uid, String repayApplyNo,StageOrderWrapper item,String repayCardNo) {
        try {
            initRefundBill(uid, repayApplyNo,item,repayCardNo);
        } catch (CjjClientException | CjjServerException e) {
            log.error("预退款处理异常:repayApplyNo=" + repayApplyNo, e);
            return String.format("%s[%s]|", item.getOrderNo(), e.getMessage());
        }
        return null;
    }


    private void initRefundBill(String uid, String repayApplyNo,StageOrderWrapper stageOrder,String repayCardNo) {
        //获取当前订单资金配置中心退款配置
//        AccountingProcess.MulRefundConfigV2 mulRefundConfig = getMulRefundConfig(stageOrder);

        //订单退款幂等处理
        checkStageOrderRefund(stageOrder);

        //调用feecalculatord打包退款试算
        HashMap<String, RefundTrialOrderResp> refundTrialMap = invokerRefundTrail(repayApplyNo, stageOrder);

        //构造退款单信息
        RefundBill refundBill = buildRefundBill(uid, repayApplyNo, stageOrder, refundTrialMap);

        //更新还款单编号
        refreshRefundBill(repayApplyNo, stageOrder.getOrderNo(), refundBill);

        //根据资金配置中心更新退款单信息
        refreshRefundBill( refundBill, stageOrder, refundTrialMap);

        //更新退款卡信息
        fetchRefundAccountInfo(stageOrder, refundBill,repayCardNo);

        //事务保存退款事件
        refundBillService.initRefundBillEvent(refundBill);

        //添加还款视图埋点
        repayFlowTraceProxy.refundBill(FlowTraceBo.builder().uid(uid).repayLifeToken(repayApplyNo).build());

        //通知账单更新应退款金额
        notifyRefundInfo2Loan(stageOrder.getOrderNo(), refundBill,repayApplyNo);

    }

    private void checkStageOrderRefund(StageOrderWrapper stageOrder) {
        if (refundBillService.isStageOrderRefunded(stageOrder)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_REFUND_REPEATED);
        }
    }


    private void refreshRefundBill(String repayApplyNo, String stageOrderNo, RefundBill refundBill) {
        TRepaymentStagePlanItem repaymentStagePlanItem = repaymentBillService.getRepaymentStagePlanItemByRepayApplyNoAndStageOrderNo(repayApplyNo, stageOrderNo);
        if (repaymentStagePlanItem == null || repaymentStagePlanItem.getRepaymentBillNo() == null) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_NOT_PAYED_BY_CURRENT_REPAY);
        }
        refundBill.setRepayentBillNo(repaymentStagePlanItem.getRepaymentBillNo());
    }


    private void notifyRefundInfo2Loan(String stageOrderNo, RefundBill refundBill,String repayApplyNo) {
        if (!RefundStatus.INIT.equals(refundBill.getRefundStatus())) {
            return;
        }
        try {
            RefundIncomeReq refundIncomeReq = RefundIncomeReq
                    .builder()
                    .requestSerial(UUID.randomUUID().toString())
                    .orderNo(stageOrderNo)
                    .refundAmount(refundBill.getRefundAmount())
                    .requestType(RefundIncomeReq.RequestEnum.APPLY)
                    //DEBIT-溢缴款 DEBIT_CARD-银行卡
                    .refundChannel(refundBill.getPayType())
                    .repaySerNo(repayApplyNo)
                    .build();
            loanClient.orderRefundIncome(refundIncomeReq);
        } catch (CjjException cee) {
            log.warn(String.format("退款单推送退款信息到loan异常，推送失败，忽略本次推送（不重试）,状态=%s, refundBillNo=%s", refundBill.getRefundStatus().name(), refundBill.getRefundBillNo()), cee);
        }
    }

    private RefundBill buildRefundBill(String uid, String repayApplyNo, StageOrderWrapper item, HashMap<String, RefundTrialOrderResp> refundTrialMap) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(CommonConst.LOAN_SUBJECT,CommonConst.LOAN_SUBJECT_DEFAULT);

        return RefundBill.builder()
                .refundXamount(refundTrialMap.get(item.getOrderNo()).getThroughInterestRefundAmount())
                .refundYamount(refundTrialMap.get(item.getOrderNo()).getNotThroughInterestRefundAmount())
                .repayApplyNo(repayApplyNo)
                .refundBillNo(UUID.randomUUID().toString())
                .uid(uid)
                .stageOrderNo(item.getOrderNo())
                .assetBank(item.getBank().name())
                .assetId(item.getAssetId())
                .refundType("REPAY_REFUND")
                .refundDesc("还款返现")
                .extInfo(jsonObject.toJSONString())
                .createBy(CommonConst.REPAY_ENGINE)
                .updateBy(CommonConst.REPAY_ENGINE)
                .build();
    }

    private HashMap<String, RefundTrialOrderResp> invokerRefundTrail(String repayApplyNo, StageOrderWrapper stageOrder) {

        RefundTrialOrderV2 refundTrialOrder = new RefundTrialOrderV2();
        refundTrialOrder.setOrderNo(stageOrder.getOrderNo());
        refundTrialOrder.setAnnualFeeRate(NumberUtils.divide100(stageOrder.getAnnualFeeRate()));
        refundTrialOrder.setFirstInterestDate(stageOrder.getFirstInterestDate());
        refundTrialOrder.setRepayDate(stageOrder.getPayOffDate() == null ? DateUtil.toDate(LocalDateTime.now()) : stageOrder.getPayOffDate());
        refundTrialOrder.setTotalStage(stageOrder.getTotalStage());
        refundTrialOrder.setPrincipal(stageOrder.getPrincipal());
        refundTrialOrder.setBank(stageOrder.getBank().name());
        refundTrialOrder.setAssetId(stageOrder.getAssetId());
        if (stageOrder.getProductCd() != null) {
            refundTrialOrder.setIsBill(productFactoryManager.isBillingByProductCd(stageOrder.getProductCd()));
            refundTrialOrder.setProductCd(stageOrder.getProductCd());
        }
        if (refundTrialOrder.getIsBill() == null) {
            refundTrialOrder.setIsBill(BusinessTypeEnum.ENJOY_PAY.equals(stageOrder.getBusinessType()) || BusinessTypeEnum.FUN_PAY.equals(stageOrder.getBusinessType()) ? Boolean.TRUE : Boolean.FALSE);
            ProductMapping productMapping = productMappingService.mapByBusinessTypeAndProduct(stageOrder.getBusinessType(),
                    stageOrder.getProduct() == null ? null : stageOrder.getProduct().name());
            refundTrialOrder.setProductCd(productMapping.getProductCd());
        }

        refundTrialOrder.setOriginalStagePlans(ConvertUtils.convertByMapper(stageOrder.getPlanInfoList(), RepayStagePlanBo.class, modelMapper));
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
        refundTrialOrder.setCalculatorVersion(stageOrder.getCalculatorVersion());
        refundTrialOrder.setSettleConfigs(stageOrder.getSettleConfigs());
        /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
        refundTrialOrder.setRefundedAmount(stageOrder.getCompensateRefundedAmount());
        //调用退款试算
        RefundTrialReqV2 refundTrialReq = new RefundTrialReqV2();
        refundTrialReq.setRepaySerial(repayApplyNo);
        refundTrialReq.setRepayStageOrders(Lists.newArrayList(refundTrialOrder));
        RefundTrialRespV2 refundTrialResp = feecalculatorClient.refundTrialV2(refundTrialReq);
        //重组退款试算结果
        return (HashMap<String, RefundTrialOrderResp>) refundTrialResp.getOrderRespList()
                .stream().collect(Collectors.toMap(RefundTrialOrderResp::getOrderNo, Function.identity()));
    }



    private void refreshRefundBill( RefundBill refundBill, StageOrderWrapper stageOrder, HashMap<String, RefundTrialOrderResp> refundTrialMap) {
        //如果按照时间配置的规则没有被击中，则需要采用默认配置
        refundBill.setRefundAmount(refundTrialMap.get(stageOrder.getOrderNo()).getRefundAmount());

        //根据资金配置中心配置金额相关自动
        refundBill.setRefundSwitch(refundTrialMap.get(stageOrder.getOrderNo()).getRefundFlag().toString());
        if (Boolean.TRUE.toString().equalsIgnoreCase(refundBill.getRefundSwitch())) {
            refundBill.setRefundStatus(RefundStatus.INIT);
        } else {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("资金配置中心退款开关配置为关闭");
        }
        if (RefundStatus.INIT.equals(refundBill.getRefundStatus()) &&
                IntegerUtil.valueof(refundBill.getRefundAmount()) <= 0) {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("应退款金额不合法，退款单自动废弃");
        }
        //退款金额不能小于资金配置中心的下限
        if (RefundStatus.INIT.equals(refundBill.getRefundStatus())
                && IntegerUtil.add(refundBill.getRefundAmount(),
                -1 * refundTrialMap.get(stageOrder.getOrderNo()).getMinRefundLimit()) < 0) {
            refundBill.setRefundStatus(RefundStatus.ABORTED);
            refundBill.setRefundDesc("退款金额小于资金配置中心可退款金额下限");
        }
    }



    private void fetchRefundAccountInfo(StageOrderWrapper stageOrder, RefundBill refundBill,String repayCardNo) {
        switch (stageOrder.getBusinessType()) {
            case FUN_PAY:
            case ENJOY_PAY:
                fetchRefundOverAcctInfo(refundBill);
                break;
            default:
                fetchRefundCardInfo(stageOrder, refundBill,repayCardNo);
                break;
        }

    }

    private void fetchRefundCardInfo(StageOrderWrapper stageOrder, RefundBill refundBill,String repayCardNo) {
        //退款方向：暂时作为采用默认还款卡作为退款卡
        refundBill.setPayType(PayType.DEBIT_CARD.name());
        String defaultRefundCardNo = getDefaultRefundCard(stageOrder,repayCardNo);
        refundBill.setCardNo(StringUtils.isEmpty(defaultRefundCardNo) ? "" : defaultRefundCardNo);
        if (StringUtils.isEmpty(refundBill.getCardNo())) {
            refundBill.setCardNo("");
        }
    }

    private void fetchRefundOverAcctInfo(RefundBill refundBill) {
        refundBill.setPayType(AccountTypeEnum.DEBIT.name());
        List<AccountWrapper> accountWrapperList =
                accountClient.getAccount(refundBill.getUid(),
                        AccountTypeEnum.DEBIT, null);
        if (accountWrapperList == null || accountWrapperList.isEmpty()) {
            refundBill.setCardNo("");
            return;
        }
        AccountWrapper accountWrapper = accountWrapperList.stream()
                .filter(account -> BusinessTypeEnum.ENJOY_PAY.name().equals(account.getBusinessType()) || BusinessTypeEnum.FUN_PAY.name().equals(account.getBusinessType()))
                .collect(Collectors.toList()).get(0);

        if (!ObjectUtils.allNotNull(accountWrapper)) {
            refundBill.setCardNo("");
            return;
        }
        //退款方向：溢缴款账户作为退款账户
        refundBill.setPayType(accountWrapper.getAccountType().name());
        refundBill.setCardNo(StringUtils.isEmpty(accountWrapper.getAccountNo()) ? "" : accountWrapper.getAccountNo());
        if (StringUtils.isEmpty(refundBill.getCardNo())) {
            refundBill.setCardNo("");
        }
    }


    /**
     * 获取默认退款卡
     * 1、API订单直接获取API渠道绑定卡
     * 2、优先使用还款卡作为返现卡
     * 3、其次取默认卡
     * 4、最后随机取一张已绑卡
     */

    private String getDefaultRefundCard(StageOrderWrapper stageOrder,String repayCardNo) {
        if (BusinessTypeEnum.API_ASSET.name().equals(stageOrder.getBusinessType().name())) {
            return getRefundCardNo(stageOrder.getUid(),stageOrder.getChannel());
        }
        if(StringUtils.isNotBlank(repayCardNo)){
            return repayCardNo;
        }
        DefaultDebitCardResp defaultDebitCardResp = getDefaultCardFromCardEngine(stageOrder.getUid(), stageOrder.getBusinessType().name(), stageOrder.getBank());
        if(defaultDebitCardResp != null && StringUtils.isNotBlank(defaultDebitCardResp.getCardNo())){
            return defaultDebitCardResp.getCardNo();
        }
        if(configFunctions.checkRepayCardRefundGaryConf(null,stageOrder.getUid())){
            return getRefundCardNo(stageOrder.getUid(), cn.caijiajia.card.common.constant.Function.BALANCE_TRANSFER.name());
        }
        return null;

    }

    private String getRefundCardNo(String uid,String channel) {
        List<CardVo> cardVoList = cardClient.getCardListByUid(uid, channel);
        if(CollectionUtils.isNotEmpty(cardVoList)){
            return cardVoList.get(0).getCardNo();
        }
        return null;
    }

    private DefaultDebitCardResp getDefaultCardFromCardEngine(String uid, String accountType, BankEnum bankEnum) {
        DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
        if (BizTypeCode.isJxd(accountType)) {
            req.setSystemNo(SystemNoCode.LANSHAN);
        } else {
            req.setSystemNo(SystemNoCode.HB);
        }
        req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(accountType));
        req.setRequestSource(CommonConst.REPAY_ENGINE);
        req.setUid(uid);
        req.setAssetBank(bankEnum);
        return signDebitCardFeignClient.fetchDefaultDebitCard(TradeUtils.toMap(JSON.toJSONString(req)));
    }
}
