package cn.caijiajia.feecalculator.service.v3.repaytrial;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleFactory;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.ContractClient;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.model.tnq.LoanInfoItemFeign;
import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.Setter;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-01 17:53
 */
@Service
@Deprecated
public class OrderService {

    @Setter
    @Autowired
    private ContractClient contractClient;

    @Setter
    @Autowired
    private StmtQueryClient stmtQueryClient;

    @Autowired
    private FundConfigsService fundConfigsService;

    @Autowired
    private Configs configs;

    @Autowired
    @Setter
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private LoanCoreProxy loanCoreProxy;

    /**
     * 根据账期查询还款订单分期
     * @param billRepaymentTrialReq
     * @return
     */
    @Deprecated
    public List<OrderBo> queryOrderByStmtNo(BillRepaymentTrialReq billRepaymentTrialReq) {
        List<String> stmtNos = getStmtNos(billRepaymentTrialReq);

        TNTStmtQueryReqFeign stmtQueryReq = new TNTStmtQueryReqFeign();
        stmtQueryReq.setContrNo(loanCoreProxy.queryContrNo(billRepaymentTrialReq.getUid()));
        stmtQueryReq.setStmtNoList(stmtNos);
        TNTStmtQueryRespFeign resp = stmtQueryClient.tntStmtQueryGroup(stmtQueryReq);

        if (resp == null || CollectionUtils.isEmpty(resp.getStmtList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期不存在");
        }

        long count = resp.getStmtList().stream().map(StmtListFeign::getTermList).count();
        if (count == 0) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期无待还分期");
        }

        Map<String, OrderBo> orderBoMap = new HashMap<>();
        resp.getStmtList().stream()
                .map(StmtListFeign::getTermList)
                .flatMap(Collection::stream)
                .forEach(term -> {
                    OrderBo orderBo = orderBoMap.get(term.getBillNo());
                    if(orderBo == null){
                        orderBo = new OrderBo();
                        orderBo.setOrderNo(term.getBillNo());
                        StagePlanBo stagePlanBo = StagePlanBo.builder()
                                .stagePlanNo(term.getTermId())
                                .build();
                        orderBo.setRepayStagePlanList(Lists.newArrayList(stagePlanBo));
                        orderBoMap.put(term.getBillNo(), orderBo);
                    } else {
                        StagePlanBo stagePlanBo = StagePlanBo.builder()
                                .stagePlanNo(term.getTermId())
                                .build();
                        orderBo.getRepayStagePlanList().add(stagePlanBo);
                        orderBoMap.put(term.getBillNo(), orderBo);
                    }
                });
        List<OrderBo> orderBos = new ArrayList<>(orderBoMap.values());

        List<OrderBo> orderBoInfoList = queryOrderInfo(orderBos, billRepaymentTrialReq.getRepayDate(), billRepaymentTrialReq.getRepayTrialConfigsMap());
        //过滤账期中已结清的分期、订单
        List<OrderBo> repayOrderBo = filterPayOffPlan(orderBoInfoList);

        if(CollectionUtils.isEmpty(repayOrderBo)) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期无待还分期");
        }

        //过滤传入的还款订单
        return filterRepayOrder(billRepaymentTrialReq, repayOrderBo);
    }

    /**
     * 获取账期号
     * @param billRepaymentTrialReq
     * @return
     */
    private List<String> getStmtNos(BillRepaymentTrialReq billRepaymentTrialReq) {
        List<String> stmtNos = new ArrayList<>();
        if(StringUtils.isNotEmpty(billRepaymentTrialReq.getStmtNo())) {
            stmtNos.add(billRepaymentTrialReq.getStmtNo());
        }
        if(CollectionUtils.isNotEmpty(billRepaymentTrialReq.getStmtNos())){
            stmtNos = billRepaymentTrialReq.getStmtNos();
        }

        if(CollectionUtils.isEmpty(stmtNos)) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期号不能为空");
        }

        return stmtNos;
    }

    /**
     * 订单制查询订单详情
     * @param orderBos
     * @param repayDate
     * @param repayTrialConfigsMap
     * @return
     */
    public List<OrderBo> queryOrderInfoByOrder(List<OrderBo> orderBos, Date repayDate, JSONObject repayTrialConfigsMap) {
        orderBos = queryOrderInfo(orderBos, repayDate, repayTrialConfigsMap);

        //校验订单还款分期是否有结清
        orderBos.forEach(orderBo -> {
            orderBo.getRepayStagePlanList().forEach(stagePlanBo -> {
                int leftAmount = stagePlanBo.getComponentAmountMap().values().stream().mapToInt(ComponentAmount::getLeftAmount).sum();
                if (leftAmount <= 0) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "已结清分期不能再次还款");
                }
            });
        });
        return orderBos;
    }

    /**
     * 查询订单信息
     *
     * @param orderBos order
     * @return 构造后的订单信息
     */
    @Deprecated
    private List<OrderBo> queryOrderInfo(List<OrderBo> orderBos, Date repayDate, JSONObject repayTrialConfigsMap) {
        if (repayTrialConfigsMap != null) {
            buildOrderRepayConfig(orderBos, repayTrialConfigsMap);
        }

        List<String> orderNos = orderBos.stream()
                .map(OrderBo::getOrderNo)
                .collect(Collectors.toList());
        //查询订单信息
        Map<String, LoanInfoItemFeign> orderInfoMap = getOrderInfoMap(orderNos);

        orderBos.forEach(orderBo -> {
            LoanInfoItemFeign orderInfo = orderInfoMap.get(orderBo.getOrderNo());

            orderBo.setAnnualFeeRate(orderInfo.getInterestRate());
            orderBo.setFirstInterestDate(orderInfo.getWithdrawDate());
            orderBo.setTotalStage(orderInfo.getLoanTerm());
            orderBo.setPrincipal(orderInfo.getLoanPrin());
            orderBo.setBank(orderInfo.getBank());

            List<StagePlanBo> originalStagePlanList = getStagePlanBos(orderInfo);
            orderBo.setOriginalStagePlanList(originalStagePlanList);

            List<String> repayStageNos = orderBo.getRepayStagePlanList()
                    .stream()
                    .map(StagePlanBo::getStagePlanNo)
                    .collect(Collectors.toList());

            List<StagePlanBo> repayStagePlanList = originalStagePlanList.stream()
                    .filter(stagePlanBo -> repayStageNos.contains(stagePlanBo.getStagePlanNo()))
                    .sorted(Comparator.comparing(StagePlanBo::getStageNo))
                    .collect(Collectors.toList());
            orderBo.setRepayStagePlanList(repayStagePlanList);

            //构建订单还款相关配置
            if (orderBo.getRepayTrialOrderConfigs() == null) {
                OrderConfigsBo orderConfig = getOrderConfigsBo(orderInfo, orderBo.getUid());
                if (EarlySettleFactory.isEarlySettleOrder(orderBo, repayDate) && isNeedBankGatewayTrial(orderBo, orderInfo.getBank())) {
                    //需要调用资方试算
                    BankEarlySettleInfo bankEarlySettleInfo = bankTrial(orderBo, orderInfo);
                    orderConfig.setBankEarlySettleInfo(bankEarlySettleInfo);

                }
                orderBo.setRepayTrialOrderConfigs(orderConfig);
            }

        });

        return orderBos;
    }

    /**
     * 构造分期计划
     *
     * @param orderInfo
     * @return
     */
    private List<StagePlanBo> getStagePlanBos(LoanInfoItemFeign orderInfo) {
        List<StagePlanBo> originalStagePlanList = Lists.newArrayList();

        orderInfo.getTermList().forEach(term -> {
            StagePlanBo planBo = new StagePlanBo();
            planBo.setStagePlanNo(term.getTermId());
            planBo.setStmtNo(term.getStmtNo());
            planBo.setStageNo(Integer.valueOf(term.getTermNo()));
            planBo.setRepaymentDate(term.getPmtDueDate());

            Map<ComponentsEnum, ComponentAmount> componentAmountMap = Maps.newHashMap();
            term.getBnpList().forEach(bnp -> {
                ComponentAmount componentAmount = ComponentAmount.builder()
                        .amount(bnp.getSchdTotAmt())
                        .leftAmount(bnp.getUnpaidAmt())
                        .build();
                componentAmountMap.put(orderInfoService.componentConvert(bnp.getBnpType()), componentAmount);
            });

            planBo.setComponentAmountMap(componentAmountMap);

            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();

            componentAmountMap.forEach((component, componentAmount) -> {
                AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
                adjustAmountInfoBo.setPreValue(componentAmount.getAmount());
                adjustAmountInfoBo.setPostValue(componentAmount.getAmount());
                adjustAmountInfoBo.setPreLeftValue(componentAmount.getLeftAmount());
                adjustAmountInfoBo.setPostLeftValue(componentAmount.getLeftAmount());

                adjustAmountInfoBoMap.put(component, adjustAmountInfoBo);
            });
            planBo.setAdjustAmountInfoBo(adjustAmountInfoBoMap);

            List<ComponentsEnum> notRepayComponents = Arrays.stream(ComponentsEnum.values())
                    .filter(componentsEnum -> ComponentsEnum.AMOUNT != componentsEnum)
                    .collect(Collectors.toList());
            planBo.setNotRepayComponents(notRepayComponents);

            originalStagePlanList.add(planBo);
        });
        return originalStagePlanList.stream()
                .sorted(Comparator.comparing(StagePlanBo::getStageNo))
                .collect(Collectors.toList());
    }

    private Map<String, LoanInfoItemFeign> getOrderInfoMap(List<String> orderNos) {
        TNQContractReqFeign reqFeign = new TNQContractReqFeign();
        reqFeign.setBillNos(orderNos);
        reqFeign.setRange("B");
        TNQContractRespFeign resp = contractClient.tnqContract(reqFeign);

        if (resp == null || CollectionUtils.isEmpty(resp.getContrList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款订单不存在");
        }

        List<LoanInfoItemFeign> orderInfoList = Lists.newArrayList();

        resp.getContrList().forEach(contractInfoFeign -> {
            if (!contractInfoFeign.getLoanList().isEmpty()) {
                orderInfoList.addAll(contractInfoFeign.getLoanList());
            }
        });

        return orderInfoList.stream()
                .collect(Collectors.toMap(LoanInfoItemFeign::getBillNo, Function.identity()));
    }

    /**
     * 查询订单配置
     */
    @Deprecated
    private OrderConfigsBo getOrderConfigsBo(LoanInfoItemFeign orderInfo, String uid) {
        OrderConfigsBo orderConfig = new OrderConfigsBo();
        LendRule lendRule = fundConfigsService.getLendRule(orderInfo.getBank(), orderInfo.getAssetId(), uid);
        //资金成本
        BigDecimal capitalIrr = orderInfoService.getOrderCapitalIrr(lendRule, orderInfo.getFundCostIntRate(), orderInfo.getInterestRate());
        if (capitalIrr == null) {
            capitalIrr = orderInfo.getInterestRate();
        }
        orderConfig.setCapitalIrr(capitalIrr);
        if (CalculatorVersionEnum.IRR_AND_APR == orderInfo.getCalculatorVersion()) {
            SettleConfigs settleConfigs = orderInfo.getSettleConfigs();
            orderConfig.setEarlySettleFeeRule(orderInfoService.getEarlySettleFeeRule(settleConfigs.getSettlementCalculationMethod(), uid));
            orderConfig.setHighestIrr(settleConfigs.getConfigCostBaffleRate());
            orderConfig.setEarlySettleJudgeTypeEnum(settleConfigs.getEarlySettleJudgeType());
            orderConfig.setAllowCouponComponents(settleConfigs.getAllowCouponComponents());
            orderConfig.setIncomeOrder(settleConfigs.getIncomeOrder() != null ? settleConfigs.getIncomeOrder() : orderInfoService.getDefaultIncomeOrder());
            orderConfig.setPrincipalEarlySettleConfig(configs.getPrincipalEarlySettleConfig());
            orderConfig.setAmountItemChangeBo(settleConfigs.getFreeFeeBo());
        } else {
            AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(orderInfo.getBank(), orderInfo.getAssetId());
            orderConfig.setEarlySettleFeeRule(orderInfoService.getEarlySettleRule(orderInfo.getProductCd(), accountingProcess.getEarlySettleFeeConfig(), orderInfo.getWithdrawDate(), uid));
            orderConfig.setHighestIrr(FundCoreService.getHighestIrr(accountingProcess, orderInfo.getWithdrawDate()));
            orderConfig.setEarlySettleJudgeTypeEnum(orderInfoService.getEarlySettleJudgeType(accountingProcess));
            orderConfig.setAllowCouponComponents(orderInfoService.getAllowCouponComponents(lendRule));
            orderConfig.setIncomeOrder(orderInfoService.getDefaultIncomeOrder());
            orderConfig.setAmountItemChangeBo(orderInfo.getSettleConfigs() != null ? orderInfo.getSettleConfigs().getFreeFeeBo() : null);
        }
        return orderConfig;
    }

    /**
     * 根据还款分期拆分订单
     *
     * @param originalOrderBoList
     * @return
     */
    public List<OrderBo> splitOrderByRepayPlan(List<OrderBo> originalOrderBoList) {
        List<OrderBo> splitOrderBoList = Lists.newArrayList();
        originalOrderBoList.forEach(originalOrderBo -> {
            originalOrderBo.getRepayStagePlanList().forEach(originalStagePlanBo -> {
                OrderBo orderBo = BeanCopyUtil.depthCopy(originalOrderBo, OrderBo.class);
                StagePlanBo stagePlanBo = BeanCopyUtil.depthCopy(originalStagePlanBo, StagePlanBo.class);
                orderBo.setRepayStagePlanList(Lists.newArrayList(stagePlanBo));

                splitOrderBoList.add(orderBo);
            });
        });

        return splitOrderBoList.stream()
                .sorted(Comparator.comparing((OrderBo orderBo) -> {
                    StagePlanBo stagePlanBo = orderBo.getRepayStagePlanList().get(0);
                    return stagePlanBo.getRepaymentDate();
                }).thenComparing(OrderBo::getOrderNo))
                .collect(Collectors.toList());

    }


    //构造成分变动明细
    public static AdjustAmountInfoBo buildAdjustAmountInfo(AdjustAmountInfoBo adjustAmountInfo, int couponReduceValue
            , int reduceValue, int repayAmount) {
        if (adjustAmountInfo == null) {
            adjustAmountInfo = new AdjustAmountInfoBo(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0);
        }

        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(adjustAmountInfo.getPreValue());
        adjustAmountInfoBo.setPostValue(adjustAmountInfo.getPostValue() - couponReduceValue - reduceValue);
        adjustAmountInfoBo.setChangeValue(adjustAmountInfoBo.getPostValue() - adjustAmountInfoBo.getPreValue());

        adjustAmountInfoBo.setPreLeftValue(adjustAmountInfo.getPreLeftValue());
        adjustAmountInfoBo.setPostLeftValue(adjustAmountInfo.getPostLeftValue() - couponReduceValue - reduceValue - repayAmount);
        adjustAmountInfoBo.setChangeLeftValue(adjustAmountInfoBo.getPostLeftValue() - adjustAmountInfoBo.getPreLeftValue());

        adjustAmountInfoBo.setRepayCouponDownValue(adjustAmountInfo.getRepayCouponDownValue() + couponReduceValue);
        adjustAmountInfoBo.setReduceValue(adjustAmountInfo.getReduceValue() + reduceValue);
        adjustAmountInfoBo.setRepayValue(adjustAmountInfo.getRepayValue() + repayAmount);

        //用本次调整后的金额赋值给原始成分，作为下一次入账的初始原始值,入账试算逻辑
        adjustAmountInfo.setPreValue(adjustAmountInfoBo.getPostValue());
        adjustAmountInfo.setPostValue(adjustAmountInfoBo.getPostValue());
        adjustAmountInfo.setPreLeftValue(adjustAmountInfoBo.getPostLeftValue());
        adjustAmountInfo.setPostLeftValue(adjustAmountInfoBo.getPostLeftValue());
        return adjustAmountInfoBo;
    }

    public static void updateAdjustAmountInfo(AdjustAmountInfoBo adjustAmountInfo, int couponReduceValue
            , int reduceValue, int repayAmount) {
//        adjustAmountInfo.setPreValue(adjustAmountInfo.getPreValue());
        adjustAmountInfo.setPostValue(adjustAmountInfo.getPostValue() - couponReduceValue - reduceValue);
        adjustAmountInfo.setChangeValue(adjustAmountInfo.getPostValue() - adjustAmountInfo.getPreValue());

//        adjustAmountInfo.setPreLeftValue(adjustAmountInfo.getPreLeftValue());
        adjustAmountInfo.setPostLeftValue(adjustAmountInfo.getPostLeftValue() - couponReduceValue - reduceValue - repayAmount);
        adjustAmountInfo.setChangeLeftValue(adjustAmountInfo.getPostLeftValue() - adjustAmountInfo.getPreLeftValue());

        adjustAmountInfo.setRepayCouponDownValue(adjustAmountInfo.getRepayCouponDownValue() + couponReduceValue);
        adjustAmountInfo.setReduceValue(adjustAmountInfo.getReduceValue() + reduceValue);
        adjustAmountInfo.setRepayValue(adjustAmountInfo.getRepayValue() + repayAmount);
    }

    private BankEarlySettleInfo bankTrial(OrderBo orderBo, LoanInfoItemFeign orderInfo) {
        Integer bankRepayTrialAmount = bankGateWayClient.repayTrial(orderBo.getOrderNo(), BankEnum.valueOf(orderInfo.getBank()));
        if (bankRepayTrialAmount != null) {
            int leftPrincipal = orderBo.getOriginalStagePlanList()
                    .stream()
                    .mapToInt(plan -> plan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL) == null
                            ? 0 : ObjectUtils.defaultIfNull(plan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL).getLeftAmount(), 0))
                    .sum();
            int fee = bankRepayTrialAmount - leftPrincipal;
            if(fee < 0) {
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR,"资方试算金额小于核心剩余总本金",orderInfo.getBank(),orderInfo.getAssetId());
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "资方试算利息为负");
            }

            BankEarlySettleInfo bankEarlySettleInfo = new BankEarlySettleInfo();
            bankEarlySettleInfo.setBankEarlySettle(true);

            Map<ComponentsEnum, Integer> bankAdjustedComponents = Maps.newConcurrentMap();
            bankAdjustedComponents.put(ComponentsEnum.FEE, fee);
            bankAdjustedComponents.put(ComponentsEnum.AMOUNT, bankRepayTrialAmount);

            bankEarlySettleInfo.setBankAdjustedComponents(bankAdjustedComponents);

            return bankEarlySettleInfo;
        }
        return null;
    }

    private boolean isNeedBankGatewayTrial(OrderBo orderBo, String bank) {
        // 特殊订单号跳过资方试算逻辑
        if(configs.getIgnoreFundTrial().contains(orderBo.getOrderNo())){
            return false;
        }
        int repayPrincipalAndFee = orderBo.getRepayStagePlanList()
                .stream()
                .mapToInt(plan -> {
                    int principalAndFee = 0;
                    Map<ComponentsEnum, ComponentAmount> componentAmountMap = plan.getComponentAmountMap();
                    if (componentAmountMap.containsKey(ComponentsEnum.PRINCIPAL)) {
                        principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.PRINCIPAL).getLeftAmount(), 0);
                    }

                    if (componentAmountMap.containsKey(ComponentsEnum.FEE)) {
                        principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.FEE).getLeftAmount(), 0);
                    }
                    return principalAndFee;
                })
                .sum();
        if (repayPrincipalAndFee == 0) {
            return false;
        }

        List<String> needBankGatewayTrialBank = configs.getEarlySettleFundCoreTrialBank();
        return needBankGatewayTrialBank.contains(bank);
    }

    private void buildOrderRepayConfig(List<OrderBo> orderBos, JSONObject repayTrialConfigsMap) {
        orderBos.forEach(orderBo -> {
            JSONObject orderConfigParam = repayTrialConfigsMap.getJSONObject(orderBo.getOrderNo());
            if (orderConfigParam != null) {
                OrderConfigsBo orderConfigs = JSON.parseObject(orderConfigParam.toJSONString(), OrderConfigsBo.class);
                orderBo.setRepayTrialOrderConfigs(orderConfigs);
            }
        });
    }

    private List<OrderBo> filterRepayOrder(BillRepaymentTrialReq billRepaymentTrialReq, List<OrderBo> orderBos) {
        List<OrderBo> repayOrderBo = Lists.newArrayList();
        List<RepaymentOrderV3> repayOrderList = billRepaymentTrialReq.getOrderList();
        if(CollectionUtils.isNotEmpty(repayOrderList)) {
            //过滤传入的分期
            Map<String, RepaymentOrderV3> repayOrderMap = repayOrderList.stream()
                    .collect(Collectors.toMap(RepaymentOrderV3::getOrderNo, Function.identity()));
            repayOrderBo = orderBos.stream()
                    .filter(orderBo -> repayOrderMap.containsKey(orderBo.getOrderNo()))
                    .collect(Collectors.toList());
            if(CollectionUtils.isEmpty(repayOrderBo)) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "账期中无指定还款订单");
            }

            repayOrderBo.forEach(orderBo -> {
                List<RepaymentStagePlanV3> repayStagePlanList = repayOrderMap.get(orderBo.getOrderNo()).getRepayStagePlanList();
                List<String> repayStagePlanNos = repayStagePlanList.stream()
                        .map(RepaymentStagePlanV3::getStagePlanNo)
                        .collect(Collectors.toList());

                List<StagePlanBo> stagePlanBoList = orderBo.getRepayStagePlanList()
                        .stream()
                        .filter(stagePlanBo -> repayStagePlanNos.contains(stagePlanBo.getStagePlanNo()))
                        .collect(Collectors.toList());
                if(CollectionUtils.isEmpty(stagePlanBoList)) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "订单无还款分期");
                }
                orderBo.setRepayStagePlanList(stagePlanBoList);
            });
        }else {
            repayOrderBo.addAll(orderBos);
        }
        return repayOrderBo;
    }

    private List<OrderBo> filterPayOffPlan(List<OrderBo> orderBoList) {
        List<OrderBo> repayOrderBos = Lists.newArrayList();

        orderBoList.forEach(orderBo -> {
            List<StagePlanBo> repayPlans = Lists.newArrayList();
            orderBo.getRepayStagePlanList().forEach(stagePlanBo -> {
                int leftAmount = stagePlanBo.getComponentAmountMap().values().stream().mapToInt(ComponentAmount::getLeftAmount).sum();
                if (leftAmount > 0) {
                    repayPlans.add(stagePlanBo);
                }
            });
            if(CollectionUtils.isNotEmpty(repayPlans)) {
                orderBo.setRepayStagePlanList(repayPlans);
                repayOrderBos.add(orderBo);
            }
        });

        return repayOrderBos;
    }

}
