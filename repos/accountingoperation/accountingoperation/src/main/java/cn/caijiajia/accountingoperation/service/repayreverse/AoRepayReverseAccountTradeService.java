package cn.caijiajia.accountingoperation.service.repayreverse;

import cn.caijiajia.accountbalance.common.constant.AccountTradeTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.RepayReverseStageStatusEnum;
import cn.caijiajia.accountingoperation.common.req.IncomeTradeQueryReq;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.service.order.orderinfo.StageOrderService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.proxy.InnerQueryProxy;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.feignclient.util.CommonUtils;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TFCRepayReq;
import cn.caijiajia.loanutil.enums.TradeDirectionEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.standingbook.common.resp.ClearingBookFundInfo;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 调用loancore获取还款数据
 * (loan代码复制改造)
 * create date: 2020/10/15
 * @author yuzhimin
 */
@Slf4j
@Component
public class AoRepayReverseAccountTradeService {

    @Autowired
    private LoanCoreFeignClient loanCoreFeignClient;

    @Autowired
    private OrderClient orderClient;

    @Autowired
    private TnqBillClient tnqBillClient;

    @Autowired
    private InnerQueryProxy innerQueryProxy;

    @Autowired
    private StageOrderInfoService stageOrderInfoService;

    @Autowired
    private StandingBookFeignClient standingBookFeignClient;

    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;

    @Autowired
    private StageOrderService stageOrderService;

    public List<RepayReverseAccountTradResp> selectRepayAccountTrade(IncomeTradeQueryReq req, boolean isFilter) {
        TNQOrderRespFeign tnqOrderResp = getTnqOrderRespFeign(req);
        List<String> billNoList;

        List<LoanOrderItemFeign> orderList = tnqOrderResp.getOrderList().stream()
                .filter(order -> StringUtils.isNotEmpty(order.getExBizOrderId()))
                .filter(order -> req.getIncomeDateFrom() == null
                        || (req.getIncomeDateFrom() != null
                        && DateUtil.compareDate(req.getIncomeDateFrom(), order.getDealTime()) <= 0))
                .filter(order -> req.getIncomeDateTo() == null
                        || (req.getIncomeDateTo() != null
                        && DateUtil.compareDate(req.getIncomeDateTo(), order.getDealTime()) >= 0))
                .collect(Collectors.toList());

        if (StringUtils.isNotEmpty(req.getStagePlanNo())) {
            orderList = orderList.stream()
                    .filter(order -> StringUtils.isNotEmpty(req.getStagePlanNo())
                            && getLockTerms(order).contains(req.getStagePlanNo()))
                    .collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(orderList)) {
            return Lists.newArrayList();
        }

        List<String> stagePlans;
        if (StringUtils.isNotEmpty(req.getStagePlanNo())) {
            billNoList = Lists.newArrayList(req.getStagePlanNo().substring(0, req.getStagePlanNo().length() - 4));
            stagePlans = Lists.newArrayList(req.getStagePlanNo());
        } else {
            billNoList = orderList.stream().map(LoanOrderItemFeign::getBillNo).distinct().collect(Collectors.toList());
            Set<String> plans = Sets.newHashSet();
            orderList.forEach(order -> plans.addAll(getLockTerms(order)));
            stagePlans = Lists.newArrayList(plans);
        }

        Map<String, String> termStatusMap = stageOrderService.getRepaymentStatusMap(billNoList);
        //订单号对应台账状态分期列表
        Map<String, List<ClearingBookFundInfo>> orderClearBookMap = getOrderClearBookMap(billNoList);

        List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                                                                                                  .uid(orderList.get(0).getUid())
                                                                                                  .orderNos(billNoList)
                                                                                                  .stagePlanNos(stagePlans)
                                                                                                  .includeStagePlan(true)
                                                                                                  .build(), loanCoreFeignClient);
        Map<String, StageOrderInfo> orderMap = Maps.newHashMap();
        Map<String, StageOrderInfo.PlanInfo> planMap = Maps.newHashMap();
        stageOrderInfos.forEach(stageOrderInfo -> orderMap.put(stageOrderInfo.getOrderNo(), stageOrderInfo));
        stageOrderInfos.forEach(stageOrderInfo -> stageOrderInfo.getPlanInfoList()
                .forEach(planInfo -> planMap.put(planInfo.getStagePlanNo(), planInfo)));
        List<RepayReverseAccountTradResp> accountTradeRespList = Lists.newArrayList();
        orderList.forEach(order -> {
            if (orderMap.get(order.getBillNo()) == null) {
               return;
            }
            String accountNo = innerQueryProxy.getAccountNo(order.getUid(),
                                                            orderMap.get(order.getBillNo()).getBusinessType());
            String customerNo = innerQueryProxy.getCustomerByUid(order.getUid()).getCustomerNo();
            TFCRepayReq.TFCIncomeOrderTrial tfcIncomeOrderTrial =
                    JSON.parseObject(order.getRepayInfo(), TFCRepayReq.TFCIncomeOrderTrial.class);
            List<TFCRepayReq.TFCIncomePlanTrial> incomePlanTrialList = tfcIncomeOrderTrial.getIncomePlanTrialList();

            if (CollectionUtils.isNotEmpty(incomePlanTrialList) && StringUtils.isNotEmpty(req.getStagePlanNo())) {
                incomePlanTrialList = incomePlanTrialList.stream()
                        .filter(incomePlanTrial -> req.getStagePlanNo().equals(incomePlanTrial.getTermId()))
                        .sorted(Comparator.comparing(TFCRepayReq.TFCIncomePlanTrial::getTermId))
                        .collect(Collectors.toList());
            }

            //获取还款冲销完成的列表
            Set<String> finishPlanList = new HashSet<>();
            if (isFilter) {
                List<WorkOrderRepayReverseWithBLOBs> finishedAndApprovingRepayReverseList =
                        workOrderRepayReverseRepository.selectApprovingAndFinishedRepayReverseList(order.getExBizOrderId());
                finishPlanList = finishedAndApprovingRepayReverseList.stream()
                        .map(WorkOrderRepayReverseWithBLOBs::getStagePlanNo)
                        .collect(Collectors.toSet());
            }

            Set<String> finalFinishPlanList = finishPlanList;
            incomePlanTrialList.forEach(incomePlanTrial -> {

                for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : incomePlanTrial.getAdjustAmountInfoMap().entrySet()) {

                    if (entry.getValue().getRepayValue() == 0 || finalFinishPlanList.contains(incomePlanTrial.getTermId())) {
                        continue;
                    }

                    Integer stageNo = planMap.get(incomePlanTrial.getTermId()).getStageNo();
                    String clearingStatus = getStageClearStatus(orderClearBookMap.get(order.getBillNo()), stageNo);

                    RepayReverseAccountTradResp accountTradeResp = RepayReverseAccountTradResp.builder()
                            .stageOrderNo(order.getBillNo())
                            .stageNo(stageNo)
                            .stagePlanNo(incomePlanTrial.getTermId())
                            .deductType(order.getOrderType().name())
                            .uid(order.getUid())
                            .accountNo(accountNo)
                            .customerNo(customerNo)
                            .totalStage(orderMap.get(order.getBillNo()).getStage())
                            .product(orderMap.get(order.getBillNo()).getProduct())
                            .rsv1(order.getChannel())
                            .rsv2(order.getExBizOrderId())
                            .rsv3(order.getExBizOrderId())
                            .payChannel(order.getPayChannel())
                            .clearingStatus(clearingStatus)
                            .amount(entry.getValue().getRepayValue())
                            .direction(TradeDirectionEnum.CREDIT_SIDE.name())
                            .tradeType(AccountTradeTypeEnum.NN.name())
                            .fundSource(orderMap.get(order.getBillNo()).getBank())
                            .accountTradeId(System.currentTimeMillis())
                            .status(termStatusMap.get(incomePlanTrial.getTermId()))
                            .tradeAt(order.getDealTime())
                            .cutDay(order.getDealTime())
                            .createdAt(order.getDealTime())
                            .build();
                    switch (entry.getKey()) {
                        case AMOUNT:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.AMOUNT) + 1);
                            break;
                        case PRINCIPAL:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_PRINCIPAL.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_PRINCIPAL.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_PRINCIPAL.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.PRINCIPAL) + 2);
                            break;
                        case FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.FEE) + 3);
                            break;
                        case LATE_FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_LATE_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_LATE_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_LATE_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.LATE_FEE) + 4);
                            break;
                        case MERCHANT_FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_MERCHANT_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_MERCHANT_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_MERCHANT_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.MERCHANT_FEE) + 5);
                            break;
                        case WARRANTY_FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_WARRANTY_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_WARRANTY_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_WARRANTY_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.WARRANTY_FEE) + 6);
                            break;
                        case INTEREST:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_INTEREST.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_INTEREST.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_INTEREST.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.INTEREST) + 7);
                            break;
                        case COMPOUND_INTEREST:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_COMPOUND_INTEREST.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_COMPOUND_INTEREST.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_COMPOUND_INTEREST.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.COMPOUND_INTEREST) + 8);
                            break;
                        case EARLY_SETTLE_FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_PREPAYMENT_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_PREPAYMENT_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_PREPAYMENT_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.EARLY_SETTLE_FEE) + 9);
                            break;
                        case AMC_FEE:
                            accountTradeResp.setTcCode(TradeTypeEnum.REPAYMENT_AMC_FEE.getTcCode());
                            accountTradeResp.setRemark(TradeTypeEnum.REPAYMENT_AMC_FEE.getRemark());
                            accountTradeResp.setType(TradeTypeEnum.REPAYMENT_AMC_FEE.name());
                            accountTradeResp.setAccountTradeId(CommonUtils.md5s(incomePlanTrial.getTermId() + ComponentsEnum.AMC_FEE) + 10);
                            break;
                        default:
                            break;
                    }
                    accountTradeRespList.add(accountTradeResp);
                }
            });
        });
        return accountTradeRespList;
    }

    /**
     * 获取订单
     * @param req req
     * @return feign
     */
    public TNQOrderRespFeign getTnqOrderRespFeign(IncomeTradeQueryReq req) {
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();

        List<String> billNoList = Lists.newArrayList();
        if (StringUtils.isNotEmpty(req.getStageOrderNo())) {
            billNoList.add(req.getStageOrderNo());
        }

        if (StringUtils.isNotEmpty(req.getIncomeSerial())) {
            tnqOrderReq.setExBizOrderId(req.getIncomeSerial());
        }

        if (StringUtils.isNotEmpty(req.getStagePlanNo())) {
            billNoList.add(req.getStagePlanNo().substring(0, req.getStagePlanNo().length() - 4));
        }

        if (CollectionUtils.isNotEmpty(billNoList)) {
            tnqOrderReq.setBillNoList(billNoList);
        }
        List<OrderType> orderTypeList = Arrays.stream(OrderType.values()).filter(OrderType::isRepay)
                .collect(Collectors.toList());
        tnqOrderReq.setOrderType(orderTypeList);
        TNQOrderRespFeign tnqOrderResp = orderClient.tnqOrder(tnqOrderReq);
        return tnqOrderResp;
    }

    /**
     * 获取分期结清状态
     * @param bookFundInfoList
     * @param stageNo
     * @return
     */
    private String getStageClearStatus(List<ClearingBookFundInfo> bookFundInfoList, Integer stageNo) {
        if (bookFundInfoList == null) {
            return "";
        }
        Optional<ClearingBookFundInfo> fundInfoOptional = bookFundInfoList.stream()
                .filter(e-> e.getStageNo().equals(stageNo)).findFirst();

        if (!fundInfoOptional.isPresent() || fundInfoOptional.get().getCompensatoryFlag() == null ) {
            return "";
        }

        return RepayReverseStageStatusEnum
                .valueOf(fundInfoOptional.get().getCompensatoryFlag()).getDesc();

    }

    /**
     * 获取订单台账map
     * @param orderNoList
     * @return
     */
    private Map<String, List<ClearingBookFundInfo>> getOrderClearBookMap(List<String> orderNoList) {
        Map<String, List<ClearingBookFundInfo>> orderClearBookMap = Maps.newHashMap();
        orderNoList.forEach(orderNo -> {
            List<ClearingBookFundInfo> clearingBookFundInfoList = null;
            try {
                clearingBookFundInfoList = standingBookFeignClient.listClearingBookFundInfo(orderNo);
            } catch (Exception e) {
                log.error("调用台账错误", e);
            }

            if (CollectionUtils.isNotEmpty(clearingBookFundInfoList)) {
                orderClearBookMap.put(orderNo, clearingBookFundInfoList);
            }
        });
        return orderClearBookMap;
    }

    /**
     * 获取分期对应对余额成分
     * @param billNoList
     * @return
     */
    public Map<String, List<LoanBnpNewItemFeign>> getTermFeeMap(List<String> billNoList) {
        TNQBillReqFeign tnqBillQueryReq = new TNQBillReqFeign();
        tnqBillQueryReq.setBillNos(billNoList);
        tnqBillQueryReq.setRange("T");

        TNQBillRespFeign tnqBillResp = null;
        try {
            tnqBillResp = tnqBillClient.tnqBill(tnqBillQueryReq);
        } catch (Exception e) {
            log.error("调用loancore 异常", e);
        }

        if (tnqBillResp == null || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            return Maps.newHashMap();
        }

        Map<String, List<LoanBnpNewItemFeign>> termBnpListMap = Maps.newHashMap();
        tnqBillResp.getLoanList().forEach(loan -> {
            if (CollectionUtils.isNotEmpty(loan.getTermList())) {
                loan.getTermList().forEach(term-> termBnpListMap.put(term.getTermId(), term.getBnpList()));
            }
        });

        return termBnpListMap;
    }

    private List<String> getLockTerms(LoanOrderItemFeign order) {
        String repayInfo = order.getRepayInfo();
        if (StringUtils.isNotEmpty(repayInfo)) {
            TFCRepayReq.TFCIncomeOrderTrial tfcIncomeOrderTrial = JSON.parseObject(order.getRepayInfo(), TFCRepayReq.TFCIncomeOrderTrial.class);
            return tfcIncomeOrderTrial.getIncomePlanTrialList().stream().map(TFCRepayReq.TFCIncomePlanTrial::getTermId).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }
}
