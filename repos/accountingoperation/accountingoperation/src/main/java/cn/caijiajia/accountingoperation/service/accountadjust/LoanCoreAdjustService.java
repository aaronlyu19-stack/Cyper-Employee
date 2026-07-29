package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.bo.AccountAdjustTransLogExtend;
import cn.caijiajia.accountingoperation.bo.adjust.AccountAdjustOrderResultBo;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.req.CallbackFlowplusReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.LoanCoreAdjustRegReq;
import cn.caijiajia.accountingoperation.common.req.accountadjust.LoanCoreAdjustRegResp;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveAccountAdjustTrialReq;
import cn.caijiajia.accountingoperation.common.resp.loancore.BaseLoanCoreResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.SubTxnCodeEnum;
import cn.caijiajia.accountingoperation.constant.TxnCodeEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TfbTxnAdjRegClientProxy;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustBizEnum;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.msg.OrderChangeMsg;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.bo.UserExceedBO;
import cn.caijiajia.loan.feignclient.constant.TxnAdjResultEnum;
import cn.caijiajia.loan.feignclient.delegator.LoanCoreDelegator;
import cn.caijiajia.loan.feignclient.producer.LoanCoreProducer;
import cn.caijiajia.loan.feignclient.proxy.InnerQueryProxy;
import cn.caijiajia.loan.feignclient.service.AccountEnhanceService;
import cn.caijiajia.loan.feignclient.service.AccountSettlementEnhanceService;
import cn.caijiajia.loan.feignclient.service.ProxyCommonService;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bfd.util.MD5Utils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: loancore-调账
 * @author: xiajiyun
 * @createDate: 2022-07-12 3:09 下午
 */
@Service
@Slf4j
public class LoanCoreAdjustService {

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;
    @Autowired
    private StageOrderInfoService stageOrderInfoService;
    @Resource
    private LoanCoreDelegator loanCoreDelegator;
    @Autowired
    private InnerQueryProxy innerQueryProxy;
    @Autowired
    private AccountEnhanceService accountEnhanceService;
    @Autowired
    private ProxyCommonService proxyCommonService;
    @Autowired
    private LoanCoreProducer loanCoreProducer;
    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;
    @Autowired
    private AccountSettlementEnhanceService accountSettlementEnhanceService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private AccountAdjustV1Service accountAdjustV1Service;
    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;
    @Autowired
    private Configs configs;
    @Autowired
    private TfbTxnAdjRegClientProxy tfbTxnAdjRegClientProxy;

    private static final String ACCOUNT_ADJUST_REASON = "系统异常";

    public AccountAdjustOrderResultBo accountAdjustOrder(CallbackFlowplusReq callbackFlowplusReq, AdjustSourceEnum adjustSourceEnum,
                                                         List<AccountAdjustTransLog> accountAdjustTransLogs, String adjustSerial, String bizSerial) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(accountAdjustTransLogs), "调账明细不能为空");
        String stageOrderNo = accountAdjustTransLogs.get(0).getStageOrderNo();
        log.info("stageOrderNo = {},accountAdjustOrderReq = {}, callbackFlowplusReq = {}, adjustSourceEnum = {}", stageOrderNo, JSON.toJSONString(accountAdjustTransLogs), JSON.toJSONString(callbackFlowplusReq), JSON.toJSONString(adjustSourceEnum));

        Set<String> adjustPlanNos = new HashSet<>();
        LoanCoreAdjustRegReq loanCoreAdjustRegReq = new LoanCoreAdjustRegReq();
        loanCoreAdjustRegReq.setBillNo(stageOrderNo);
        // 客户纬度，保证每个订单调账请求流水唯一
        loanCoreAdjustRegReq.setExTxnSeq(adjustSerial + "_" + stageOrderNo);
        loanCoreAdjustRegReq.setLockSerial(bizSerial);
        List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> loanCoreAdjustDetails = Lists.newArrayList();
        //双保费兜底逻辑,原逻辑会调试算接口获取,修改后提交时落表
        LoanInfoNewItemFeignV2 itemFeignV2 = tnqBillClientProxy.findByBillsV2(Lists.newArrayList(stageOrderNo), RangeType.T).getLoanList().get(0);
        Map<String, LoanTermNewItemFeignV2> planMap = itemFeignV2.getTermList().stream().collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermId, Function.identity()));
        //构建分期调账明细
        for (AccountAdjustTransLog transLog : accountAdjustTransLogs) {
            List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> details = buildTxnAdjDetails(transLog, planMap);
            if(CollectionUtils.isNotEmpty(details)) {
                adjustPlanNos.add(transLog.getStagePlanNo());
                loanCoreAdjustDetails.addAll(details);
            }
        }
        //催收发起调账工单且调账原因不为"还款异常"，自动将未结清分期计划上返现金额清零
        if(checkCollection(callbackFlowplusReq.getWorkOrderNo()) && CollectionUtils.isNotEmpty(loanCoreAdjustDetails)){
            log.info("工单号：{} 息费调整返现金额调整",callbackFlowplusReq.getWorkOrderNo());
            List<String> adjustTermIdList = loanCoreAdjustDetails.stream().map(LoanCoreAdjustRegReq.LoanCoreAdjustDetail::getTermId).distinct().collect(Collectors.toList());
            List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> adjDetails = buildAdjustDetailByCollectionV2(stageOrderNo, adjustTermIdList);
            loanCoreAdjustDetails.addAll(adjDetails);
        }
        loanCoreAdjustRegReq.setTxnAdjList(loanCoreAdjustDetails);
        //调整前获取订单中未结清的分期号
        List<String> preAdjUnPaidPlanNos = getUnPaidPlan(stageOrderNo, adjustPlanNos);
        LoanCoreAdjustRegResp loanCoreAdjustRegResp = tfbTxnAdjRegClientProxy.tfbTxnAdjReg(loanCoreAdjustRegReq);
        if (BaseLoanCoreResp.SUC_CODE.equals(loanCoreAdjustRegResp.getRespCode()) && TxnAdjResultEnum.SUCCESS.getStatus().equals(loanCoreAdjustRegResp.getStatus())) {
            //调整结束,处理核心订单状态
            dealAdjustResult(stageOrderNo, preAdjUnPaidPlanNos, adjustSerial);
        }
        //结果处理
        AccountAdjustOrderResultBo adjustOrderResp = new AccountAdjustOrderResultBo();
        adjustOrderResp.setAdjustSerial(adjustSerial);
        TxnAdjResultEnum txnAdjResult = TxnAdjResultEnum.getTxnAdjResult(loanCoreAdjustRegResp.getStatus());
        Optional.ofNullable(txnAdjResult).ifPresent(txnAdjResultEnum -> {
            adjustOrderResp.setResult(txnAdjResultEnum.getResult());
            adjustOrderResp.setMessage(txnAdjResultEnum.getMessage());
        });
        return adjustOrderResp;
    }

    /**
     * 调整结束,处理核心订单状态
     * @param orderNo
     * @param preAdjUnPaidPlanNos
     * @param adjustSerial
     */
    public void dealAdjustResult(String orderNo, List<String> preAdjUnPaidPlanNos, String adjustSerial) {
        // 调账成功之后查询未结清分期是否已结清
        StageOrderInfoQueryReq infoQueryReq = StageOrderInfoQueryReq.builder().orderNos(Lists.newArrayList(orderNo)).includeStagePlan(true).build();
        List<StageOrderInfo> orderInfos = stageOrderInfoService.queryStageOrderInfos(infoQueryReq, loanCoreFeignClient);
        for (StageOrderInfo orderInfo : orderInfos) {
            String uid = orderInfo.getUid();
            List<StageOrderInfo.PlanInfo> payOffPlans = orderInfo.getPlanInfoList().stream()
                    .filter(planInfo -> preAdjUnPaidPlanNos.contains(planInfo.getStagePlanNo()))
                    .filter(planInfo -> StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus()))
                    .collect(Collectors.toList());
            // 存在已结清情况发送通知消息
            if (CollectionUtils.isNotEmpty(payOffPlans)) {
                CustomerResp customerByUid = innerQueryProxy.getCustomerByUid(uid);
                payOffPlans.forEach(planInfo -> {
                    loanCoreProducer.sendRepaySuccessInfo(uid, orderNo, Lists.newArrayList(planInfo.getStageNo()), orderInfo.getBank(), orderInfo.getProduct(), orderInfo.getBusinessType());
                    String transSerial = getAmqueTransSerial(adjustSerial, planInfo.getStagePlanNo());
                    loanCoreProducer.sendSuccessMsgForAmque(uid, Optional.ofNullable(customerByUid).map(CustomerResp::getCustomerNo).orElse(null),
                            transSerial, orderNo, String.valueOf(planInfo.getStageNo()), planInfo.getLeftAmount());
                });
            }

            // 判断订单分期是否全部结清
            List<StageOrderInfo.PlanInfo> unPayOffOrderPlans = orderInfo.getPlanInfoList().stream()
                    .filter(planInfo -> !StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(unPayOffOrderPlans)) {
                List<GetLimitResp> accounts = accountEnhanceService.getAccounLimits(Sets.newHashSet(uid));
                String accountNo = proxyCommonService.getAccountNo(uid, orderInfo.getBusinessType(), orderInfo.getChannel(), accounts);
                // 订单全部结清,发送订单更新消息
                OrderChangeMsg orderChangeMsg = OrderChangeMsg.builder().orderNo(orderInfo.getOrderNo()).uid(uid).accountNo(accountNo).bank(orderInfo.getBank()).businessType(orderInfo.getBusinessType()).build();
                orderChangeMsg.setOrderStatus(StageOrderStatus.PAY_OFF.name());
                loanCoreProducer.sendOrderChangeMsg(orderChangeMsg);
            }

            //校验逾期状态
            StageOrderInfoQueryReq queryUserOrderReq = StageOrderInfoQueryReq.builder().uid(uid).includeLightAsset(true).build();
            List<StageOrderInfo> userAllOrders = stageOrderInfoService.queryStageOrderInfos(queryUserOrderReq, loanCoreFeignClient);
            if (CollectionUtils.isNotEmpty(userAllOrders)) {
                List<StageOrderInfo> userExceedOrders = userAllOrders.stream()
                        .filter(stageOrderInfo -> StageOrderStatus.EXCEED.name().equals(stageOrderInfo.getLendStatus()))
                        .collect(Collectors.toList());
                loanCoreProducer.sendUserExceedMsg(UserExceedBO.builder().uid(uid).needUpdateBlkCode(false).isOverdue(CollectionUtils.isNotEmpty(userExceedOrders)).build());
            }
            accountSettlementEnhanceService.accountSettlement(uid, payOffPlans.stream().map(StageOrderInfo.PlanInfo::getStagePlanNo).collect(Collectors.toList()), loanCoreFeignClient);
        }
    }

    /**
     * 查询订单中未结清的分期
     * @param orderNo
     * @param adjustPlans
     * @return
     */
    public List<String> getUnPaidPlan(String orderNo, Set<String> adjustPlans) {
        StageOrderInfoQueryReq orderInfoQueryReq = StageOrderInfoQueryReq.builder().orderNos(Lists.newArrayList(orderNo)).stagePlanNos(new ArrayList<>(adjustPlans)).includeStagePlan(true).build();
        List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(orderInfoQueryReq, loanCoreFeignClient);
        List<String> unPayOffPlans = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(stageOrderInfos)) {
            unPayOffPlans = stageOrderInfos.stream()
                    .map(StageOrderInfo::getPlanInfoList)
                    .filter(CollectionUtils::isNotEmpty)
                    .flatMap(Collection::stream)
                    .filter(planInfo -> !StagePlanStatus.PAY_OFF.name().equals(planInfo.getLendStatus()))
                    .map(StageOrderInfo.PlanInfo::getStagePlanNo)
                    .collect(Collectors.toList());
        }
        return unPayOffPlans;
    }

    /**
     * 双保费构建
     * @param txnAdjDetails
     * @param transLog
     */
    private void convertSubTxnAdjDetail(List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> txnAdjDetails, AccountAdjustTransLog transLog, Map<String, LoanTermNewItemFeignV2> planMap) {
        AccountAdjustTransLogExtend planExtend = JSONObject.parseObject(transLog.getExtend(), AccountAdjustTransLogExtend.class);
        String warrantyFeeDirection = transLog.getWarrantyFeeDirection();
        String planNo = transLog.getStagePlanNo();
        //兜底逻辑,系统切换会出现双保费无值情况
        if(planExtend.getWarrantyFeeIn()==null && planExtend.getWarrantyFeeOut()==null) {
            log.info("触发兜底，重算子保费分配明细，workOrderNo:{}", transLog.getWorkOrderNo());
            LoanTermNewItemFeignV2 item = planMap.get(planNo);
            if(CollectionUtils.isNotEmpty(item.getSubBnpList())) {
                accountAdjustTransLogRepository.getSubWarrantyFeeAdjustDetail(transLog.getWarrantyFee(), planExtend, warrantyFeeDirection, item.getSubBnpList());
            }
        }
        if(planExtend.getWarrantyFeeOut() != null && planExtend.getWarrantyFeeOut() > 0) {
            txnAdjDetails.add(covertTxnAdjDetail(planExtend.getWarrantyFeeOut(), warrantyFeeDirection, planNo, SubComponentsEnum.WARRANTY_FEE_OUT));
        }
        if(planExtend.getWarrantyFeeIn() != null && planExtend.getWarrantyFeeIn() > 0) {
            txnAdjDetails.add(covertTxnAdjDetail(planExtend.getWarrantyFeeIn(), warrantyFeeDirection, planNo, SubComponentsEnum.WARRANTY_FEE_IN));
        }
    }



    private LoanCoreAdjustRegReq.LoanCoreAdjustDetail covertTxnAdjDetail(Integer adjustAmount, String direction, String stagePlanNo, SubComponentsEnum subComponentsEnum) {
        LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = new LoanCoreAdjustRegReq.LoanCoreAdjustDetail();
        txnAdjDetail.setTermId(stagePlanNo);
        txnAdjDetail.setTxnAmt(adjustAmount);
        DirectionEnum directionEnum = DirectionEnum.valueOf(direction);
        if (DirectionEnum.DOWN.equals(directionEnum)) {
            // 贷调，金额传负值
            txnAdjDetail.setTxnAmt(BigDecimal.valueOf(adjustAmount).negate().intValue());
        }
        SubTxnCodeEnum subTxnCodeEnum = SubTxnCodeEnum.getSubTxnCode(subComponentsEnum, directionEnum, AccountAdjustBizEnum.NORMAL);
        Optional.ofNullable(subTxnCodeEnum).ifPresent(txnCodeEnum1 -> {
            txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
            txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
            txnAdjDetail.setAuditMemo(txnCodeEnum1.getComment());
        });
        txnAdjDetail.setAuditResult(AuditResult.S);
        return txnAdjDetail;
    }

    private void convertTxnAdjDetail(List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> txnAdjDetails, Set<String> adjustPlans, AccountAdjustOrderReq.AdjustPlan plan, AccountAdjustOrderReq.AdjustDetail adjustDetail) {
        if (adjustDetail.getAmount() != null) {
            LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = new LoanCoreAdjustRegReq.LoanCoreAdjustDetail();
            txnAdjDetail.setTermId(plan.getStagePlanNo());
            txnAdjDetail.setTxnAmt(adjustDetail.getAmount());
            if (AccountAdjustOrderDirectionEnum.DOWN.equals(adjustDetail.getDirection())) {
                // 贷调，金额传负值
                txnAdjDetail.setTxnAmt(BigDecimal.valueOf(adjustDetail.getAmount()).negate().intValue());
            }
            TxnCodeEnum txnCodeEnum = TxnCodeEnum.getTxnCode(adjustDetail.getComponents(), adjustDetail.getDirection(), AccountAdjustBizEnum.NORMAL);
            Optional.ofNullable(txnCodeEnum).ifPresent(txnCodeEnum1 -> {
                txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
                txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
            });
            txnAdjDetail.setAuditResult(AuditResult.S);
            txnAdjDetail.setAuditMemo(adjustDetail.getComponents().getDesc() + adjustDetail.getDirection().getDesc());
            txnAdjDetails.add(txnAdjDetail);
            adjustPlans.add(plan.getStagePlanNo());
        }
        if(adjustDetail.getRebateAmt() != null){
            LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = new LoanCoreAdjustRegReq.LoanCoreAdjustDetail();
            txnAdjDetail.setTermId(plan.getStagePlanNo());
            txnAdjDetail.setTxnAmt(adjustDetail.getRebateAmt());
            if (AccountAdjustOrderDirectionEnum.DOWN.equals(adjustDetail.getDirection())) {
                // 贷调，金额传负值
                txnAdjDetail.setTxnAmt(BigDecimal.valueOf(adjustDetail.getRebateAmt()).negate().intValue());
            }
            TxnCodeEnum txnCodeEnum = TxnCodeEnum.getTxnCode(adjustDetail.getComponents(), adjustDetail.getDirection(),AccountAdjustBizEnum.REBATE);
            Optional.ofNullable(txnCodeEnum).ifPresent(txnCodeEnum1 -> {
                txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
                txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
            });
            txnAdjDetail.setAuditResult(AuditResult.S);
            txnAdjDetail.setAuditMemo("返现"+ adjustDetail.getComponents().getDesc() + adjustDetail.getDirection().getDesc());
            txnAdjDetails.add(txnAdjDetail);
            adjustPlans.add(plan.getStagePlanNo());

        }
    }

    /**
     * 构建loancore调整明细
     * @param transLog
     * @param planMap
     * @return
     */
    private List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> buildTxnAdjDetails(AccountAdjustTransLog transLog, Map<String, LoanTermNewItemFeignV2> planMap) {
        String planNo = transLog.getStagePlanNo();
        List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> txnAdjDetails = new ArrayList<>();
        if(transLog.getFee() > 0) {
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getFee(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getFeeDirection()), ComponentsEnum.FEE));
        }
        if(transLog.getWarrantyFee() > 0) {
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getWarrantyFee(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getWarrantyFeeDirection()), ComponentsEnum.WARRANTY_FEE));
            //双保费子成分
            convertSubTxnAdjDetail(txnAdjDetails, transLog, planMap);
        }

        if(transLog.getAmcFee() > 0) {
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getAmcFee(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getAmcFeeDirection()), ComponentsEnum.AMC_FEE));
        }

        if(transLog.getEarlySettle() > 0) {
            // TODO 数据库未记录提前结清手续费调整方向，且当前无不同成分调整方向不一致的场景；这次先取保费调整方向
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getEarlySettle(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getWarrantyFeeDirection()), ComponentsEnum.EARLY_SETTLE_FEE));
        }
        if(transLog.getInterest() > 0) {
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getInterest(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getInterestDirection()), ComponentsEnum.INTEREST));
        }
        if(transLog.getLateFee() > 0) {
            txnAdjDetails.add(buildTxnAdjDetail(planNo, transLog.getLateFee(), AccountAdjustOrderDirectionEnum.valueOf(transLog.getLateFeeDirection()), ComponentsEnum.LATE_FEE));
        }
        return txnAdjDetails;
    }

    private LoanCoreAdjustRegReq.LoanCoreAdjustDetail buildTxnAdjDetail(String planNo, int adjustAmount, AccountAdjustOrderDirectionEnum direction, ComponentsEnum componentsEnum) {
        LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = new LoanCoreAdjustRegReq.LoanCoreAdjustDetail();
        txnAdjDetail.setTermId(planNo);
        txnAdjDetail.setTxnAmt(adjustAmount);
        if (AccountAdjustOrderDirectionEnum.DOWN.equals(direction)) {
            // 贷调，金额传负值
            txnAdjDetail.setTxnAmt(BigDecimal.valueOf(adjustAmount).negate().intValue());
        }
        TxnCodeEnum txnCodeEnum = TxnCodeEnum.getTxnCode(componentsEnum, direction, AccountAdjustBizEnum.NORMAL);
        Optional.ofNullable(txnCodeEnum).ifPresent(txnCodeEnum1 -> {
            txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
            txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
        });
        txnAdjDetail.setAuditResult(AuditResult.S);
        txnAdjDetail.setAuditMemo(componentsEnum.getDesc() + direction.getDesc());
        return txnAdjDetail;
    }

    private AdjustOrderCalculateResp getAdjustOrderCalculateResp(String operatorUid, AdjustSourceEnum adjustSourceEnum, List<AccountAdjustOrderReq.AdjustPlan> planList, AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo, ReserveAccountAdjustTrialReq reserveReq) {
        //查询订单
        LoanInfoNewItemFeign itemFeign = tnqBillClientProxy
                .findByBills(org.assertj.core.util.Lists.newArrayList(accountAdjustWorkOrderInfo.getStageOrderNo()), RangeType.T)
                .getLoanList().get(0);
        // 调账分期列表
        List<String> stagePlanNoCollect = planList.stream().map(AccountAdjustOrderReq.AdjustPlan::getStagePlanNo).distinct().collect(Collectors.toList());
        //只过滤本次要调账的分期
        itemFeign.getTermList().removeIf(loanTermNewItemFeign -> !stagePlanNoCollect.contains(loanTermNewItemFeign.getTermId()));
        AdjustOrderCalculateResp adjustOrderCalculateResp = null;
        log.info("adjustDirection = {}", accountAdjustWorkOrderInfo.getAdjustDirection());
        // 特殊处理，如果是系统调增，只需要调用调增试算
        if(!AdjustSourceEnum.AUTO_UP.matches(adjustSourceEnum.getValue())){
            // 重新试算拿子成分
            if(AccountAdjustOrderDirectionEnum.DOWN.name().equals(accountAdjustWorkOrderInfo.getAdjustDirection())){
                log.info("调减");
                // 调减
                adjustOrderCalculateResp = accountAdjustV1Service.adjustV1(operatorUid,
                        reserveReq,
                        itemFeign,
                        accountAdjustWorkOrderInfo.getOverdueDays()
                        );
            }else {
                log.info("调增");
                // 调增
                adjustOrderCalculateResp = accountAdjustV1Service.adjustV1(reserveReq, itemFeign);
            }
        }else {
            log.info("系统自动调增");
            reserveReq.setAdjustDirection(DirectionEnum.UP.name());
            // 调增
            adjustOrderCalculateResp = accountAdjustV1Service.adjustV1(reserveReq, itemFeign);
        }

        log.info("adjustOrderCalculateResp = {}", JSON.toJSONString(adjustOrderCalculateResp));
        return adjustOrderCalculateResp;
    }

    private ReserveAccountAdjustTrialReq buildReserveReq(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo, int amount) {
        ReserveAccountAdjustTrialReq reserveReq = new ReserveAccountAdjustTrialReq();
        reserveReq.setStageOrderNo(accountAdjustWorkOrderInfo.getStageOrderNo());
        reserveReq.setAdjustDimension(accountAdjustWorkOrderInfo.getAdjustDimension());
        reserveReq.setAdjustReason(accountAdjustWorkOrderInfo.getReason());
        reserveReq.setAdjustDirection(accountAdjustWorkOrderInfo.getAdjustDirection());

        String adjustType = !accountAdjustWorkOrderInfo.getReason().contains("_") ? accountAdjustWorkOrderInfo.getReason()
                : accountAdjustWorkOrderInfo.getReason().substring(0, accountAdjustWorkOrderInfo.getReason().indexOf("_"));
        reserveReq.setAdjustType(adjustType);

        reserveReq.setTotalAmount(amount);
        return reserveReq;
    }

    private String getAmqueTransSerial(String incomeSerial, String stagePlanNo) {
        return MD5Utils.genMd5(incomeSerial + stagePlanNo);
    }

    /**
     * 是否调整返现金额
     * @param workOrderNo 工单号
     * @return boolean
     */
    public boolean checkCollection(String workOrderNo){
        AccountAdjustWorkOrder order = accountAdjustWorkOrderRepository.queryWorkOrderRecoredByWorkOrderNo(workOrderNo);
        List<String> withList = configs.getRebateAdjustWhiteList();
        //白名单内可调账
        boolean flag = withList.stream().anyMatch(item -> order.getReason().contains(item));
        return !flag;
    }
    private List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> buildAdjustDetailByCollectionV2(String adjustOrderNo, List<String> adjustTermIdList){
        List<LoanCoreAdjustRegReq.LoanCoreAdjustDetail> txnAdjDetails = new ArrayList<>();
        LoanInfoNewItemFeignV2 itemFeignV2 = tnqBillClientProxy.findByBillsV2(Lists.newArrayList(adjustOrderNo), RangeType.T).getLoanList().get(0);
        List<String> termIdList = itemFeignV2.getTermList().stream().filter(term-> !TermStatus.S.equals(term.getTermStatus()) && !TermStatus.A.equals(term.getTermStatus()))
                .map(LoanTermNewItemFeignV2::getTermId).collect(Collectors.toList());
        List<String> canAdjustTermIdList = termIdList.stream().filter(adjustTermIdList::contains).collect(Collectors.toList());
        for (String termId : canAdjustTermIdList) {
            Optional<LoanTermNewItemFeignV2> optional = itemFeignV2.getTermList().stream().filter(item -> item.getTermId().equals(termId)).findFirst();
            LoanTermNewItemFeignV2 term = optional.orElseGet(LoanTermNewItemFeignV2::new);
            //应返现
            Integer interestRebateAmt = LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.INTEREST, term);
            Integer warrantyFeeRebateAmt = LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.GUARANTEE_FEE, term);
            Integer amcFeeRebateAmt = LoanInfoMapping.getBnpSchdTotRebateAmt(BnpTypeEnum.AMC_FEE, term);
            //实返现
            Integer interestRebatedAmt = LoanInfoMapping.getBnpRebatedAmt(BnpTypeEnum.INTEREST, term);
            Integer warrantyFeeRebatedAmt = LoanInfoMapping.getBnpRebatedAmt(BnpTypeEnum.GUARANTEE_FEE, term);
            Integer amcFeeRebatedAmt = LoanInfoMapping.getBnpRebatedAmt(BnpTypeEnum.AMC_FEE, term);

            int interestAmt = AmountUtil.null2ZeroSub(interestRebateAmt, interestRebatedAmt);
            int warrantyAmt = AmountUtil.null2ZeroSub(warrantyFeeRebateAmt, warrantyFeeRebatedAmt);
            int amcAmt = AmountUtil.null2ZeroSub(amcFeeRebateAmt, amcFeeRebatedAmt);

            if (interestAmt != 0){
                LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = buildTxnAdjDetail(termId, interestAmt, TxnCodeEnum.REBATE_FEE_DOWN);
                txnAdjDetails.add(txnAdjDetail);
            }
            if (warrantyAmt != 0){
                LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = buildTxnAdjDetail(termId, warrantyAmt, TxnCodeEnum.REBATE_WARRANTY_FEE_DOWN);
                txnAdjDetails.add(txnAdjDetail);
            }
            if (amcAmt != 0){
                LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = buildTxnAdjDetail(termId, amcAmt, TxnCodeEnum.REBATE_AMC_FEE_DOWN);
                txnAdjDetails.add(txnAdjDetail);
            }
        }
        log.info("txnAdjDetails:{}", JSON.toJSONString(txnAdjDetails));
        return txnAdjDetails;
    }
    private LoanCoreAdjustRegReq.LoanCoreAdjustDetail buildTxnAdjDetail(String termId, int txnAmt, TxnCodeEnum txnCodeEnum){
        LoanCoreAdjustRegReq.LoanCoreAdjustDetail txnAdjDetail = new LoanCoreAdjustRegReq.LoanCoreAdjustDetail();
        txnAdjDetail.setTermId(termId);
        txnAdjDetail.setTxnAmt(BigDecimal.valueOf(txnAmt).negate().intValue());
        txnAdjDetail.setBnpType(txnCodeEnum.getBnpType());
        txnAdjDetail.setTxnCode(txnCodeEnum.getTxnCode());
        txnAdjDetail.setAuditResult(AuditResult.S);
        txnAdjDetail.setAuditMemo("返现"+ txnCodeEnum.getComponentsEnum().getDesc() + AccountAdjustOrderDirectionEnum.DOWN.getDesc());
        return txnAdjDetail;
    }

    /**
     * 调账金额
     * @param accountAdjustTransLogs
     * @return
     */
    public int adjustAmount(List<AccountAdjustTransLog> accountAdjustTransLogs){
        // 调整总金额
        int amount = 0;
        for (AccountAdjustTransLog accountAdjustTransLog: accountAdjustTransLogs) {
            // 调整总手续费变化量,调整总滞纳金变化量,调整总罚息变化量,调整总担保费变化量, 调整总提前结清手续费
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee());
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee());
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest());
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee());
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getAmcFee());
            amount += IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle());
        }
        return amount;
    }
}
