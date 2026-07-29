package cn.caijiajia.feecalculator.service;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.CalFeeConfigElementObject;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.client.loancore.LoanCoreProxy;
import cn.caijiajia.feecalculator.common.bo.config.*;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.util.preconditions.CjjClientPreconditions;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.*;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.OrderExtInfoByScene;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v4.bo.BaseRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.FundWorkShopService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.configs.workshop.AccountBillClientProxy;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleFactory;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.OrderInfoEnhanceService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialFactory;
import cn.caijiajia.fundconfig.common.constant.accountprocess.AlgorithmConfigurationEnum;
import cn.caijiajia.fundconfig.common.constant.accountprocess.SettlementAdvanceTypeEnum;
import cn.caijiajia.fundconfig.common.constant.calfeeconfig.BalanceComponentEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.Indicator;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.StmtQueryClient;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.LoanTermNegotiateItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService.getTrialDeductBos;

/**
 * @author zhangxin
 * @date 2021-01-28 10:57
 */
@Service
@Slf4j
public class OrderInfoService {

    private static final String TRIAL_MODE = "trialMode";
    private static final String PATTERN = "yyyy-MM-dd";
    //回购标示
    private static final String BUY_BACK_FLAG = "1";
    private static final String BANK_SETTLE_STATUS = "PAY_OFF";
    private static final String TEMP_FLAG_XYXJ = "PAYMENT";
    //判断分期表上调账金额是否小于0，小于0返回Y，否则默认返回N
    private static final String PLAN_ADJUST_FLAG = "Y";
    //逾期后状态
    public static final List<String> OVER_DUE_STATUS = Lists.newArrayList("O","T");

    @Setter
    @Autowired
    private TnqBillClientV2 tnqBillClientV2;
    @Setter
    @Autowired
    private StmtQueryClient stmtQueryClient;
    @Autowired
    private FundConfigsService fundConfigsService;
    @Autowired
    private FundWorkShopService fundWorkShopService;
    @Autowired
    @Setter
    private AccountBillClientProxy accountBillClientProxy;
    @Autowired
    private Configs configs;
    @Autowired
    private FeatureHubClient featureHubClient;
    @Autowired
    private RepayTrialFactory repayTrialFactory;
    @Autowired
    @Setter
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private ProductConfigService productConfigService;
    @Setter
    @Autowired
    private LoanCoreProxy loanCoreProxy;
    @Autowired
    private OrderInfoEnhanceService orderInfoEnhanceService;
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * 根据账期查询还款订单分期
     * @param billRepaymentTrialReq
     * @return
     */
    public List<OrderInfoBo> queryOrderByStmtNo(String logId,
                                                BillRepaymentTrialReq billRepaymentTrialReq,
                                                Map<String, OrderConfigsBo> repayTrialConfigsMap) {
        List<String> stmtNos = getStmtNos(billRepaymentTrialReq);

        TNTStmtQueryReqFeign stmtQueryReq = new TNTStmtQueryReqFeign();
        stmtQueryReq.setContrNo(loanCoreProxy.queryContrNo(billRepaymentTrialReq.getUid()));
        stmtQueryReq.setStmtNoList(stmtNos);
        TNTStmtQueryRespFeign resp = stmtQueryClient.tntStmtQueryGroup(stmtQueryReq);

        LogUtil.logBase64(log,configs.getLogFlag().getQueryStmtLog(),LogUtil.logKey("stmt",logId), resp);

        if (resp == null || CollectionUtils.isEmpty(resp.getStmtList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期不存在");
        }

        long count = resp.getStmtList().stream().map(StmtListFeign::getTermList).count();
        if (count == 0) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款账期无待还分期");
        }
        List<OrderInfoBo> orderBos = getOrderInfoBosByStmt(billRepaymentTrialReq.getUid(), resp.getStmtList());
        if (CollectionUtils.isEmpty(orderBos)) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("uid：%s 还款账期无待还分期", billRepaymentTrialReq.getUid()));
        }
        //过滤传入的还款订单
        List<OrderInfoBo> filterRepayOrderByReq = filterAndSetRepayOrderByReq(billRepaymentTrialReq, orderBos);
        List<OrderInfoBo> orderBoInfoList = queryOrderInfo(logId, filterRepayOrderByReq, billRepaymentTrialReq.getRepayDate(), repayTrialConfigsMap, null, billRepaymentTrialReq.getRepayAmount(), billRepaymentTrialReq.getTrialType(), billRepaymentTrialReq.getTrialScene(), null);

        if (CollectionUtils.isEmpty(orderBoInfoList)) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("uid：%s 还款账期无待还分期", billRepaymentTrialReq.getUid()));
        } else {
            orderBoInfoList.forEach(orderBo ->{
                if (CollectionUtils.isEmpty(orderBo.getRepayStagePlanNos())) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("uid：%s，orderNo: %s 还款账期无待还分期", billRepaymentTrialReq.getUid(), orderBo.getOrderNo()));
                }
            });
        }

        return orderBoInfoList;
    }

    private static List<OrderInfoBo> getOrderInfoBosByStmt(String uid, List<StmtListFeign> stmtList) {
        Map<String, OrderInfoBo> orderBoMap = new HashMap<>();
        stmtList.stream()
                .map(StmtListFeign::getTermList)
                .flatMap(Collection::stream)
                // 过滤出让、预出让分期
                .filter(e -> !StringUtils.equals(e.getTagType(), "SOLD") && !StringUtils.equals(e.getTagType(), "PRE_SOLD"))
                .forEach(term -> {
                    OrderInfoBo orderBo = orderBoMap.get(term.getBillNo());
                    if (orderBo == null) {
                        orderBo = new OrderInfoBo();
                        orderBo.setOrderNo(term.getBillNo());
                        orderBo.setRepayStagePlanNos(Collections.singletonList(term.getTermId()));
                        orderBo.setUid(uid);
                        orderBo.setBill(true);
                    } else {
                        List<String> stageNos = new ArrayList<>();
                        stageNos.add(term.getTermId());
                        stageNos.addAll(orderBo.getRepayStagePlanNos());
                        orderBo.setRepayStagePlanNos(stageNos);
                    }
                    orderBoMap.put(term.getBillNo(), orderBo);
                });
        return new ArrayList<>(orderBoMap.values());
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
     * @param logId
     * @param repaymentTrialBo
     * @return
     */
    public List<OrderInfoBo> queryOrderInfoByOrder(String logId,
                                                   BizFlowRepaymentTrialBo repaymentTrialBo) {
        List<OrderInfoBo> orderBos = repaymentTrialBo.getOrderList();
        Date repayDate = repaymentTrialBo.getRepayDate();
        Map<String, OrderConfigsBo> repayTrialConfigsMap = repaymentTrialBo.getRepayTrialConfigsMap();
        Map<String, String> extraInfo = repaymentTrialBo.getExtraInfo();
        Integer repayAmount = repaymentTrialBo.getRepayAmount();
        TrialTypeEnum trialType = repaymentTrialBo.getTrialType();
        queryOrderInfo(logId, orderBos, repayDate, repayTrialConfigsMap, extraInfo, repayAmount, trialType, repaymentTrialBo.getTrialScene(), repaymentTrialBo.getTrialSubType());

        //校验订单还款分期是否有结清
        orderBos.forEach(orderBo -> {
            //非灵活还款校验已结清分期
            if (!isFreeRepay(orderBo)) {
                orderBo.getRepayStagePlanList().forEach(stagePlanBo -> {
                    int leftAmount = stagePlanBo.getComponentAmountMap().values().stream().mapToInt(ComponentAmount::getLeftAmount).sum();
                    if (leftAmount <= 0) {
                        throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "已结清分期不能再次还款");
                    }
                });
            }
        });
        return orderBos;
    }

    public static boolean isFreeRepay(OrderInfoBo orderBo) {
        return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY == orderBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();
    }

    public boolean earlyRepayGray(OrderInfoBo orderInfoBo) {
        List<String> dcpEarlyRepayCurrPlanGrayUidConf;
        if (orderInfoBo.isBill()) {
            dcpEarlyRepayCurrPlanGrayUidConf = configs.getDcpEarlyRepayCurrPlanGrayUidConf();
            if (CollectionUtils.isEmpty(dcpEarlyRepayCurrPlanGrayUidConf)) {
                return false;
            }
        } else {
            Map<String, List<String>> orderGrayMap = configs.getOrderEarlyRepayGrayByAssetId();
            if (MapUtils.isEmpty(orderGrayMap) || !orderGrayMap.containsKey(orderInfoBo.getAssetId())) {
                return false;
            }
            dcpEarlyRepayCurrPlanGrayUidConf = orderGrayMap.get(orderInfoBo.getAssetId());
            // 配空表示全开
            if (CollectionUtils.isEmpty(dcpEarlyRepayCurrPlanGrayUidConf)) {
                return true;
            }
        }
        return dcpEarlyRepayCurrPlanGrayUidConf.stream().anyMatch(orderInfoBo.getUid()::startsWith);
    }

    public TnqBillRespFeignV2 tnqBillByBillNos(List<String> billNos, String range){
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setBillNos(billNos);
        req.setRange(range);
        return tnqBillClientV2.tnqBillV2(req);
    }

    /**
     * 查询订单信息
     *
     * @param orderBos 只有bill_no + list<TermId>，需重新查loancore获取分期明细
     * @param trialScene
     * @param trialSubType
     * @return 构造后的订单信息
     */
    private List<OrderInfoBo> queryOrderInfo(String logId,
                                             List<OrderInfoBo> orderBos,
                                             Date repayDate,
                                             Map<String, OrderConfigsBo> repayTrialConfigsMap,
                                             Map<String, String> extraInfo,
                                             Integer repayAmount,
                                             TrialTypeEnum trialType, String trialScene, String trialSubType) {
        if (repayTrialConfigsMap != null) {
            buildOrderRepayConfig(orderBos, repayTrialConfigsMap);
        }

        //获取回灌标示
        boolean isReChargeFlag = this.getRechargeFlag(extraInfo);
        boolean isShTrial = this.getShTrialFlag(extraInfo);

        List<String> orderNos = orderBos.stream().map(OrderInfoBo::getOrderNo).collect(Collectors.toList());
        //查询订单信息
        Map<String, LoanInfoNewItemFeignV2> orderInfoMap = this.getOrderInfoMap(logId,orderNos);

        orderBos.forEach(orderBo -> {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderInfoMap.get(orderBo.getOrderNo());
            List<StagePlanInfoBo> originalStagePlanList = getStagePlanBos(loanInfoNewItemFeignV2);
            orderBo.setOriginalStagePlanList(originalStagePlanList);
            //构建订单还款相关配置
            if (orderBo.getRepayTrialOrderConfigs() == null) {
                OrderConfigsBo orderConfig = getOrderConfigsBo(loanInfoNewItemFeignV2, orderBo.getUid());
                orderBo.setRepayTrialOrderConfigs(orderConfig);
            }
            //过滤账期中已结清的分期
            List<StagePlanInfoBo> repayPlans = filterPayOffPlans(orderBo);
            orderBo.setRepayStagePlanList(repayPlans);
            if (CollectionUtils.isNotEmpty(repayPlans)) {
                orderBo.setAnnualFeeRate(loanInfoNewItemFeignV2.getInterestRate());
                orderBo.setFirstInterestDate(loanInfoNewItemFeignV2.getWithdrawDate());
                orderBo.setTotalStage(loanInfoNewItemFeignV2.getLoanTerm());
                orderBo.setPrincipal(loanInfoNewItemFeignV2.getLoanPrin());
                orderBo.setBank(loanInfoNewItemFeignV2.getBank());
                orderBo.setRiskFeeRate(loanInfoNewItemFeignV2.getRiskIntRate());
                orderBo.setNegotiateStatus(loanInfoNewItemFeignV2.getNegotiateStatus());
                //退款试算添加字段
                orderBo.setAssetId(loanInfoNewItemFeignV2.getAssetId());
                orderBo.setProductCd(loanInfoNewItemFeignV2.getProductCd());
                orderBo.setCalculatorVersion(loanInfoNewItemFeignV2.getCalculatorVersion());
                orderBo.setSettleConfigs(loanInfoNewItemFeignV2.getSettleConfigs());
                // 试算阶段原始还款模式
                RepayTxnModel origRepayTxnModel = orderBo.getRepayTrialOrderConfigs() != null ? orderBo.getRepayTrialOrderConfigs().getRepayTxnModel() : null;
                // 提前还当期灰度配置
                boolean earlyRepayGrayFlag = earlyRepayGray(orderBo);
                if (earlyRepayGrayFlag || origRepayTxnModel != null) {
                    // 还款模式计算
                    RepayTxnModel.RepayPeriod repayPeriod = calcRepayPeriod(orderBo.getRepayStagePlanList(), loanInfoNewItemFeignV2, repayDate);
                    orderBo.setRepayPeriod(repayPeriod);
                    RepayTxnModel.RepayCount repayCount = calcRepayCount(orderBo.getRepayStagePlanList(), loanInfoNewItemFeignV2);
                    orderBo.setRepayCount(repayCount);
                    //  试算前先默认赋值成全部还清，待试算后再计算精确结果
                    orderBo.setRepayTxnModel(RepayTxnModel.transferTxnModel(repayPeriod, repayCount, RepayTxnModel.RepayResult.FULL));
                    // 记录提交阶段还款模式，防止因灰度变更导致还款流程发生变化
                    orderBo.getRepayTrialOrderConfigs().setRepayTxnModel(orderBo.getRepayTxnModel());
                    if (origRepayTxnModel != null && origRepayTxnModel != orderBo.getRepayTxnModel()) {
                        log.info("前后还款模式发生变更，试算阶段：{}，入账阶段:{}", origRepayTxnModel, orderBo.getRepayTxnModel());
                    }
                }
                if (orderBo.isNegotiateOrder()) {
                    orderBo.setNegotiateRepaymentStagePlanList(loanInfoNewItemFeignV2.getNegotiateStagePlanList().stream().map(e -> {
                        NegotiateRepaymentStagePlan negotiateRepaymentStagePlan = new NegotiateRepaymentStagePlan();
                        BeanCopyUtil.copy(e, negotiateRepaymentStagePlan);
                        return negotiateRepaymentStagePlan;
                    }).collect(Collectors.toList()));
                }

                //计息开始日期-灵活还款
                // 结息日期
                orderBo.setLastSettleDate(this.getLastSettleDate(loanInfoNewItemFeignV2.getLastSettleDate()));
                // 结息后还款金额
                orderBo.setLastSettlePaidInt(loanInfoNewItemFeignV2.getLastSettlePaidInt());
                orderBo.setLastSettlePaidGuarFee(loanInfoNewItemFeignV2.getLastSettlePaidGuarFee());
                //双保费
                orderBo.setSubComponentType(this.getSubComponents(loanInfoNewItemFeignV2.getSubComponentType()));
                orderBo.setWarrantyPointcut(this.getWarrantyPointcut(loanInfoNewItemFeignV2.getLendConfigs(), loanInfoNewItemFeignV2.getBank(), loanInfoNewItemFeignV2.getAssetId()));
                // AMC费用
                orderBo.setWhetherAmc(Indicator.isTrue(loanInfoNewItemFeignV2.getWhetherAmc()));
                orderBo.setAmcFeePointCut(this.getAmcFeePointcut(loanInfoNewItemFeignV2.getLendConfigs(), loanInfoNewItemFeignV2.getBank(), loanInfoNewItemFeignV2.getAssetId()));
                //根据couponId获取优惠券类型（历史遗留问题，loancore返回的couponId字段实际为coupon对象）
                orderBo.setCouponType(this.getCouponType(loanInfoNewItemFeignV2.getCouponId()));
                orderBo.setLoanStatus(loanInfoNewItemFeignV2.getLoanStatus());
                //获取优惠调整标识
                orderBo.setCoupNoRecovery(this.getCoupNoRecovery(orderBo.getRepayStagePlanNos(), loanInfoNewItemFeignV2.getTermList(),orderBo.getRepayTrialOrderConfigs()));
                //免息标识 员工贷需求
                ProductSub productSub = productConfigService.mapProductSubByCode(loanInfoNewItemFeignV2.getProductCd(), loanInfoNewItemFeignV2.getProductSubCd());
                orderBo.setRepayFreeIntInd(productSub.getRepayFreeIntInd().name());
                orderBo.setRetrieveAfterAdvSettle(productSub.getRetrieveAfterAdvSettle());
                orderBo.setRepFreePeriodType(productSub.getRepFreePeriodType());
                orderBo.setRepFreePeriodValue(productSub.getRepFreePeriodValue());
                //入账方向
                orderBo.setIncomeDirection(AdjustDimensionEnum.TRANSVERSE.name());
                // hold账标识
                orderBo.setFundTag(getFundTag(orderBo.getFundTag(), loanInfoNewItemFeignV2.getFundTag()));

                boolean isEarlySettle = BizFlowEarlySettleFactory.isEarlySettleOrder(orderBo, repayDate);
                EarlySettleFeeRuleEnum earlySettleFeeRule = orderBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();

                //获取回灌类型及增强策略
                Pair<RechargeTypeEnum, List<RechargeBankStrategyEnum>> pair = this.getRechargeTypeEnum(isShTrial, isReChargeFlag, orderBo, isEarlySettle, true);
                //sparkling执行策略
                SparklingTrailStrategyEnum strategyEnum = this.getAlgorithmType(pair.getLeft(), orderBo.getBank(), orderBo.getAssetId(), earlySettleFeeRule);
                orderBo.setStrategyEnum(strategyEnum);
                orderBo.setRechargeTypeEnum(pair.getLeft());
                // 分期重算标识
                boolean reCalcFlag = isReCalcFlag(orderBo, earlySettleFeeRule);
                orderBo.setRecalculateStagePlan(reCalcFlag);
                //订单属性增强
                this.enhanceOrderInfo(orderBo, pair.getRight(), repayAmount, earlySettleFeeRule, trialType, trialScene, trialSubType, true);
            }
        });
        return orderBos.stream().filter(e-> CollectionUtils.isNotEmpty(e.getRepayStagePlanNos())).collect(Collectors.toList());
    }

    /**
     *
     * @param inputFundTag      入参（本次交易资金是否hold账）
     * @param loanCoreFundTag   借据当前记录fundTag（订单是否hold过账）
     * @return      订单只要hold过账，就都按hold账处理
     */
    public String getFundTag(String inputFundTag, String loanCoreFundTag) {
        if (Constants.FUND_TAG_HOLD.equals(inputFundTag)) {
            return inputFundTag;
        } else {
            return loanCoreFundTag;
        }
    }

    private static List<StagePlanInfoBo> filterPayOffPlans(OrderInfoBo orderBo) {
        return orderBo.getRepayStagePlanList().stream().filter(repayStagePlan -> {
            int leftAmount = repayStagePlan.getComponentAmountMap().values().stream().mapToInt(ComponentAmount::getLeftAmount).sum();
            return leftAmount > 0;
        }).collect(Collectors.toList());
    }

    private boolean isReCalcFlag(OrderInfoBo orderBo, EarlySettleFeeRuleEnum earlySettleFeeRule) {
        boolean reCalcFlag = false;
        if (EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY == earlySettleFeeRule || EarlyRepayRuleEnum.calcByDayRule().contains(orderBo.getRepayTrialOrderConfigs().getEarlyRepayRule())) {
            reCalcFlag = true;
        }
        return reCalcFlag;
    }

    public static RepayTxnModel.RepayPeriod calcRepayPeriod(List<StagePlanInfoBo> repayStagePlanList, LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2, Date repayDate) {
        RepayTxnModel.RepayPeriod repayPeriod;
        List<LoanTermNewItemFeignV2> loanTermNewItemFeignV2s = loanInfoNewItemFeignV2.getTermList();
        // 当前期
        LoanTermNewItemFeignV2 thisClsTerm = loanTermNewItemFeignV2s.stream()
                .sorted(Comparator.comparing(LoanTermNewItemFeignV2::getPmtDueDate)).filter(clsTerm -> !clsTerm.getPmtDueDate().before(repayDate)).findFirst().orElse(null);
        if (thisClsTerm == null) {
            return RepayTxnModel.RepayPeriod.OVERDUE;
        }
//        int allLeftPrin = repayStagePlanList.stream()
//                .mapToInt(stagePlan -> {
//                    return stagePlan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL).getLeftAmount();
//                }).sum();
//        // 本金还清后再次还款，不再进行提前还提前还当期重算
//        if (allLeftPrin == 0) {
//            return RepayTxnModel.RepayPeriod.REPAY_DAY;
//        }
        // 本次还款首期
        StagePlanInfoBo firstRepayPlan = repayStagePlanList.stream().min(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElseThrow(() -> new CjjClientException(12,"还款首期获取异常"));
        StagePlanInfoBo lastRepayPlan = repayStagePlanList.stream().max(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElseThrow(() -> new CjjClientException(12,"还款最后一期获取异常"));

        if (thisClsTerm.getPmtDueDate().before(firstRepayPlan.getRepaymentDate())) {
            repayPeriod = RepayTxnModel.RepayPeriod.AFTER_EARLY;
        } else if (thisClsTerm.getPmtDueDate().equals(firstRepayPlan.getRepaymentDate())) {
            if (thisClsTerm.getPmtDueDate().equals(repayDate)) {
                repayPeriod = RepayTxnModel.RepayPeriod.REPAY_DAY;
            } else {
                repayPeriod = RepayTxnModel.RepayPeriod.EARLY;
            }
        }else {
            if (thisClsTerm.getPmtDueDate().before(lastRepayPlan.getRepaymentDate())) {
                repayPeriod = RepayTxnModel.RepayPeriod.OVERDUE_EARLY;
            }else {
                repayPeriod = RepayTxnModel.RepayPeriod.OVERDUE;
            }
        }
        return repayPeriod;
    }
    public static RepayTxnModel.RepayCount calcRepayCount(List<StagePlanInfoBo> repayStagePlanList, LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        RepayTxnModel.RepayCount repayCount;
        // 最后一笔未结清分期
        LoanTermNewItemFeignV2 lastTerm = getLastTerm(loanInfoNewItemFeignV2.getTermList());
        boolean containLastStage = repayStagePlanList.stream().anyMatch(stagePlanInfoBo -> stagePlanInfoBo.getStageNo().equals(Integer.valueOf(lastTerm.getTermNo())));
        if (containLastStage) {
            repayCount = RepayTxnModel.RepayCount.SETTLE;
        } else {
            if (repayStagePlanList.size() == 1) {
                repayCount = RepayTxnModel.RepayCount.SINGLE;
            } else {
                repayCount = RepayTxnModel.RepayCount.MULTI;
            }
        }
        return repayCount;
    }

    /**
     * 获取最后一个未结清分期
     * @param termList
     * @return 最大未结清分期
     */
    public static LoanTermNewItemFeignV2 getLastTerm(List<LoanTermNewItemFeignV2> termList) {
        // termNo为String格式，需先转换成int再排序
        return termList.stream()
                .filter(clsTerm -> !Constants.TERM_STATUS_ENUM_LIST.contains(clsTerm.getTermStatus()))
                .max((o1, o2) -> Integer.valueOf(o1.getTermNo()).compareTo(Integer.valueOf(o2.getTermNo())))
                .orElseThrow(() -> new CjjServerException(12, "还款分期异常"));
    }

    /**
     * 获取最后一个未结清分期
     * @param stagePlanInfoBoList
     * @return 最大未结清分期
     */
    public static StagePlanInfoBo getLastStagePlan(List<StagePlanInfoBo> stagePlanInfoBoList) {
        // termNo为String格式，需先转换成int再排序
        return stagePlanInfoBoList.stream()
                .filter(clsTerm -> !Constants.TERM_STATUS_STR_LIST.contains(clsTerm.getTermStatus()))
                .max((o1, o2) -> o1.getStageNo().compareTo(o2.getStageNo()))
                .orElseThrow(() -> new CjjServerException(12, "还款分期异常"));
    }

    /**
     *
     */
    private Integer enhanceRepayAmount(OrderInfoBo infoBo, Integer repayAmount, TrialTypeEnum trialTypeEnum) {
        try {
            if(trialTypeEnum == TrialTypeEnum.BY_ORDER) {
                return infoBo.getRepayStagePlanList().stream().mapToInt(plan->plan.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getLeftAmount)
                        .sum()).sum();
            }
        } catch (Exception e) {
            log.error("byorder还款金额增强异常,bank:{},assetId:{},orderNo:{}", infoBo.getBank(), infoBo.getAssetId(), infoBo.getOrderNo());
        }
        return repayAmount;
    }

    /**
     * 获取双保费切点
     *
     * @param lendConfigs   借款相关配置，生成订单时落
     * @param bank      资方
     * @param assetId   资金包
     * @return          获取双保费切点
     */
    private BigDecimal getWarrantyPointcut(LendConfigs lendConfigs, String bank, String assetId) {
        if (lendConfigs != null && lendConfigs.getDoubleWarrantyPointcut() != null) {
            return lendConfigs.getDoubleWarrantyPointcut();
        }
        LendRule lendRule = fundConfigsService.getLendRule(bank, assetId, null);
        //双保费切点
        if(lendRule !=null && lendRule.getDoubleGuaranteeFeePointcut() != null) {
            return lendRule.getDoubleGuaranteeFeePointcut().divide(new BigDecimal(100));
        }
        return null;
    }

    /**
     * 获取AMC费用切点
     *
     * @param lendConfigs   借款相关配置，生成订单时落
     * @param bank      资方
     * @param assetId   资金包
     * @return          双保费切线
     */
    private BigDecimal getAmcFeePointcut(LendConfigs lendConfigs, String bank, String assetId) {
        if (lendConfigs != null && lendConfigs.getAmcFeePointCut() != null) {
            return lendConfigs.getAmcFeePointCut();
        }
        AccountingConfigBo accountingConfigBo = fundWorkShopService.getAccountingConfig(bank, assetId);
        //双保费切点
        if(accountingConfigBo !=null && accountingConfigBo.getGuaranteeFeePointcut() != null) {
            return accountingConfigBo.getAmcFeePointCut();
        }
        return null;
    }

    /**
     * 获取优惠券类型
     * @param couponInfo
     * @return
     */
    private String getCouponType(String couponInfo) {
        if(StringUtils.isNotEmpty(couponInfo)) {
            Coupon coupon = JSON.parseObject(couponInfo, Coupon.class);
            if(coupon != null && coupon.getCouponTypeEnum() != null) {
                return coupon.getCouponTypeEnum().name();
            }
        }
        return null;
    }

    /**
     * 获取优惠券调整结果
     *
     * @param repayStagePlanNos
     * @param termList
     * @param repayTrialOrderConfigs
     * @return 优惠券是否追回
     */
    private boolean getCoupNoRecovery(List<String> repayStagePlanNos, List<LoanTermNewItemFeignV2> termList, OrderConfigsBo repayTrialOrderConfigs) {
        if(CollectionUtils.isNotEmpty(termList)) {
            // 发生过工单调账
            boolean adjustReduceFlag =  termList.stream().filter(f->repayStagePlanNos.contains(f.getTermId()) && StringUtils.isNotEmpty(f.getTermReduceAdjust()))
                    .anyMatch(f->f.getTermReduceAdjust().equals(PLAN_ADJUST_FLAG));
            // 优惠类型为减免
            boolean couponReduce = repayTrialOrderConfigs != null && CouponEffectiveTypeEnum.REDUCE.name().equals(repayTrialOrderConfigs.getCouponEffectiveType());
            // 存在工单调账，且优惠券类型为减免，则不追回
            return adjustReduceFlag && couponReduce;
        }
        return false;
    }

    /**
     * //第一层：指定试算模式：1.外部传参(trailModel) 2.灵活还款模式
     * //第二层：配置试算模式：1.配置执行条件condition 2.配置回灌执行策略
     *
     * @param isShTrial      外部传参指定数禾试算
     * @param isReChargeFlag 外部传参指定回灌试算
     * @param orderBo
     * @param isEarlySettle  提前结清标示
     * @param checkBuyBack
     * @return
     */
    private Pair<RechargeTypeEnum, List<RechargeBankStrategyEnum>> getRechargeTypeEnum(boolean isShTrial, boolean isReChargeFlag, OrderInfoBo orderBo, boolean isEarlySettle, boolean checkBuyBack) {
        Pair pair = Pair.of(RechargeTypeEnum.NORMAL, new ArrayList<>());
        if(isShTrial) {
            //线下还款会指定试算方式，extraInfo:{trailModel: RechargeTypeEnum }
            pair = Pair.of(RechargeTypeEnum.NORMAL, new ArrayList<>());
        } else if(isReChargeFlag) {
            if(CollectionUtils.isEmpty(orderBo.getOrigBankRepayPlans())) {
                throw new CjjClientException(ErrorCode.ERR_BANK_PLAN_TRAIL_NOT.getCode(), ErrorCode.ERR_BANK_PLAN_TRAIL_NOT.getValue());
            }
            orderBo.setBankRepayPlans(orderBo.getOrigBankRepayPlans());
            pair = Pair.of(RechargeTypeEnum.ALL_RECHARGE, new ArrayList<>());
        } else {
            List<RepayTrialRechargeBank> bankConfigs = configs.getRepayTrialRechargeBankConfig();
            for (RepayTrialRechargeBank bankConfig : bankConfigs) {
                //根据bank+assetId维度判断
                if (bankConfig.getBank().equals(orderBo.getBank())) {
                    //assetId没配置表示全部资金包都支持，配置则只支持指定资金包
                    if(CollectionUtils.isEmpty(bankConfig.getAssetIds()) || bankConfig.getAssetIds().contains(orderBo.getAssetId())) {
                        //回灌执行条件
                        boolean condition = this.rechargeConditionFlag(bankConfig.getConditionEnums(), isEarlySettle, orderBo, checkBuyBack);
                        if (condition) {
                            RechargeTypeEnum recharge = RechargeTypeEnum.ALL_RECHARGE;
                            if(StringUtils.isNotEmpty(bankConfig.getRecharge())) {
                                recharge = RechargeTypeEnum.valueOf(bankConfig.getRecharge());
                            }
                            pair = Pair.of(recharge, bankConfig.getStrategyEnums());
                            break;
                        }
                    }
                }
            }
        }
        return pair;
    }

    /**
     * sparkling试算策略
     *
     * 常规资方 - 非回灌&常规算法
     * 小贷灵活还款 - 非回灌&灵活还款小贷算法
     * 南京灵活还款 - 非回灌/本息回灌&灵活还款南京算法
     * 分润资方/海尔助贷提前结清场景/新网回购前 - 全回灌
     *
     * @param rechargeTypeEnum
     * @param bank
     * @param assetId
     * @return
     */
    private SparklingTrailStrategyEnum getAlgorithmType(RechargeTypeEnum rechargeTypeEnum, String bank, String assetId, EarlySettleFeeRuleEnum earlySettleFeeRule) {
        RepayAlgorithmEnum algorithmEnum = this.getRepayTrialAlgorithm(bank, assetId, earlySettleFeeRule);
        return getSparklingTrailStrategyEnum(rechargeTypeEnum, algorithmEnum);
    }

    /**
     * 获取 sparkling 试算策略
     * @param rechargeTypeEnum  回灌类型
     * @param algorithmEnum     灵活还款算法
     * @return
     */
    private static SparklingTrailStrategyEnum getSparklingTrailStrategyEnum(RechargeTypeEnum rechargeTypeEnum, RepayAlgorithmEnum algorithmEnum) {
        rechargeTypeEnum = ObjectUtils.defaultIfNull(rechargeTypeEnum, RechargeTypeEnum.NORMAL);
        SparklingTrailStrategyEnum strategyEnum = SparklingTrailStrategyEnum.SH_NORMAL;
        switch (rechargeTypeEnum) {
            case ALL_RECHARGE:
                strategyEnum = SparklingTrailStrategyEnum.ALL_RECHARGE;
                break;
            case PF_RECHARGE:
                switch (algorithmEnum) {
                    case NORMAL:
                        strategyEnum = SparklingTrailStrategyEnum.PF_RECHARGE_NORMAL;
                        break;
                    case FREE_PAY_TOW:
                    default:
                        strategyEnum = SparklingTrailStrategyEnum.PF_RECHARGE;
                        break;
                }
                break;
            case NORMAL:
                switch (algorithmEnum) {
                    case FREE_PAY_ONE:
                        strategyEnum = SparklingTrailStrategyEnum.FREE_PAY_ONE;
                        break;
                    case FREE_PAY_TOW:
                        strategyEnum = SparklingTrailStrategyEnum.FREE_PAY_TOW;
                        break;
                    default:
                        break;
                }
                break;
        }
        return strategyEnum;
    }

    /**
     * 获取还款试算算法
     * @return
     */
    private RepayAlgorithmEnum getRepayTrialAlgorithm(String bank, String assetId, EarlySettleFeeRuleEnum earlySettleFeeRule) {
        RepayAlgorithmEnum algorithmType = RepayAlgorithmEnum.NORMAL;
        //灵活还款产品需要判断算法
        if(earlySettleFeeRule.equals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY)) {
            AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(bank, assetId);
            algorithmType = getFreeRepayAlgorithmEnum(accountingProcess);
        }
        return algorithmType;
    }

    /**
     * 获取还款算法
     * @param accountingProcess
     * @return
     */
    private static RepayAlgorithmEnum getFreeRepayAlgorithmEnum(AccountingProcess accountingProcess) {
        RepayAlgorithmEnum algorithmType = RepayAlgorithmEnum.NORMAL;
        if(accountingProcess != null && accountingProcess.getRepayAdvanceConfig() != null) {
            AlgorithmConfigurationEnum algorithmConfig = accountingProcess.getRepayAdvanceConfig().getAlgorithmConfiguration();
            if(algorithmConfig != null) {
                switch (algorithmConfig) {
                    case REPAY_PRINCIPAL_GREATER_THAN_REMAIN_RECALCULATE:
                        algorithmType = RepayAlgorithmEnum.FREE_PAY_ONE;
                        break;
                    case EACH_REPAY_RECALCULATE:
                        algorithmType = RepayAlgorithmEnum.FREE_PAY_TOW;
                        break;
                }
            } else {
                throw new CjjClientException(ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getCode(), "灵活还款产品未配置算法异常");
            }
        }
        return algorithmType;
    }

    /**
     * 订单属性增强
     *
     * @param orderBo
     * @param strategyEnums
     * @param repayAmount
     * @param trialScene
     * @param trialSubType
     * @param checkBuyBack  不再校验订单是否回购，只校验资账是否结清
     */
    private void enhanceOrderInfo(OrderInfoBo orderBo, List<RechargeBankStrategyEnum> strategyEnums, Integer repayAmount, EarlySettleFeeRuleEnum earlySettleFeeRule, TrialTypeEnum trialType, String trialScene, String trialSubType, boolean checkBuyBack) {
        //灵活还款分期号特殊处理
        if (earlySettleFeeRule.equals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY)) {
            if (StringUtils.isBlank(trialSubType) || TrialSubTypeEnum.ORDER.name().equals(trialSubType) || TrialTypeEnum.BY_AMOUNT == trialType) {
                List<String> stagePlanNos = orderBo.getOriginalStagePlanList().stream().map(StagePlanInfoBo::getStagePlanNo).collect(Collectors.toList());
                log.info("灵活还款试算补全订单分期，before:{},after:{}", JSON.toJSONString(orderBo.getRepayStagePlanNos()), JSON.toJSONString(stagePlanNos));
                orderBo.setRepayStagePlanNos(stagePlanNos);
            }
            RepayAlgorithmEnum algorithmEnum = this.getRepayTrialAlgorithm(orderBo.getBank(), orderBo.getAssetId(), earlySettleFeeRule);
            //灵活还款策略二特殊处理
            if (algorithmEnum.equals(SparklingTrailStrategyEnum.FREE_PAY_TOW)) {
                //南京灵活还款，48天回购走灵活还款逻辑，不依赖资方试算
                if (checkBuyBack) {
                    if (this.getBuyBackFlag(orderBo)) {
                        //非回灌需要清空外部传的资方回灌计划
                        orderBo.getBankRepayPlans().clear();
                    }
                }else {
                    if (this.getFundSettleFlag(orderBo)) {
                        //非回灌需要清空外部传的资方回灌计划
                        orderBo.getBankRepayPlans().clear();
                    }
                }
            }
        }
        if (CollectionUtils.isNotEmpty(strategyEnums)) {
            //还款金额增强
            Integer enhRepayAmount = enhanceRepayAmount(orderBo, repayAmount, trialType);
            //回灌计划增强
            strategyEnums.forEach(strategyEnum -> {
                EnhanceOrderInfoStrategy strategyService = repayTrialFactory.getEnhanceStrategyService(strategyEnum);
                strategyService.doStrategy(orderBo, enhRepayAmount, trialScene);
            });
        }
    }

    /**
     * true:数禾计算逻辑
     * @param extraInfo
     * @return
     */
    private boolean getShTrialFlag(Map<String, String> extraInfo) {
        if (extraInfo != null && StringUtils.isNotEmpty(extraInfo.get(TRIAL_MODE))) {
            String trialMode = extraInfo.get(TRIAL_MODE);
            //指定试算方式为SHUHE_TRIAL表示不走回灌逻辑。因是交易维度，对所有订单都生效
            if (Objects.equals(trialMode, TrialModeEnum.SHUHE_TRIAL.name())) {
                return true;
            }
        }
        return false;
    }

    /**
     * true:回灌分润模式
     * @param extraInfo
     * @return
     */
    private boolean getRechargeFlag(Map<String, String> extraInfo) {
        if (extraInfo != null && StringUtils.isNotEmpty(extraInfo.get(TRIAL_MODE))) {
            String trialMode = extraInfo.get(TRIAL_MODE);
            //指定试算方式为SHUHE_TRIAL表示不走回灌逻辑。因是交易维度，对所有订单都生效
            if (Objects.equals(trialMode, TrialModeEnum.RECHARGE_TRIAL.name())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 日期格式转换成yyyy-MM-dd去除时分秒
     * @param lastSettleDate
     * @return
     */
    private Date getLastSettleDate(Date lastSettleDate) {
        if(lastSettleDate == null) {
            return null;
        }
        return DateUtil.convert2Date(DateUtil.convert2Str(lastSettleDate, PATTERN), PATTERN);
    }

    /**
     * 回灌条件判断
     *
     * @param conditionEnums
     * @param isEarlySettle
     * @param checkBuyBack
     * @return
     */
    private boolean rechargeConditionFlag(List<RechargeConditionEnum> conditionEnums, boolean isEarlySettle, OrderInfoBo orderBo, boolean checkBuyBack) {
        boolean condition = true;
        if(CollectionUtils.isEmpty(conditionEnums)) {
            return true;
        }

        for(RechargeConditionEnum conditionEnum : conditionEnums) {
            switch (conditionEnum) {
                case CONDITION_IS_EARLY_SETTLE:
                    //提前结清判断
                    if(!isEarlySettle) { condition = false; }
                    break;
                case CONDITION_IS_PRE_BUY_BACK:
                    if (checkBuyBack) {
                        //回购判断
                        if (this.getBuyBackFlag(orderBo)) {
                            condition = false;
                        }
                    } else {
                        //资账是否结清判断
                        if (this.getFundSettleFlag(orderBo)) {
                            condition = false;
                        }
                    }
                    break;
                case CONDITION_IS_OVER_DUE:
                    //逾期判断
                    if(OVER_DUE_STATUS.contains(orderBo.getLoanStatus())) {
                        condition = false;
                    }
                    break;
                case CONDITION_IS_EARLY_SINGLE:
                    if (orderBo.getRepayTxnModel() == null || !conditionEnum.getKey().equals(orderBo.getRepayTxnModel().name())) {
                        condition = false;
                    }
                    break;
                case CONDITION_IS_NOT_HOLDING:
                    if (Constants.FUND_TAG_HOLD.equals(orderBo.getFundTag())) {
                        condition = false;
                    }
                    break;
            }
        }
        return condition;
    }

    /**
     * 资金账结清判断
     * 只能用户判断是否调用资方试算/回灌
     * @param orderBo
     * @return 资金账是否结清，结清后不再调用资方试算接口
     */
    private boolean getFundSettleFlag(OrderInfoBo orderBo) {
        GetStageOrderReq req = new GetStageOrderReq();
        req.setUid(orderBo.getUid());
        req.setOrderNo(orderBo.getOrderNo());
        req.setBank(orderBo.getBank());
        req.setAssetId(orderBo.getAssetId());
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
        // 兴业消金特殊逻辑
        /*****************************************************************兴业临时代码*************************************************************************/
        if (bankStageOrderBo != null
                && bankStageOrderBo.getDeductFlag() != null
                && TEMP_FLAG_XYXJ.equals(bankStageOrderBo.getDeductFlag())) {
            return true;
        }
        /**************************************************************************************************************************************************/
        //回购判断：bankStatus = PAY_OFF
        return bankStageOrderBo != null && bankStageOrderBo.getBankStatus() != null
                && bankStageOrderBo.getBankStatus().equals(BANK_SETTLE_STATUS);
    }

    /**
     * 获取回购标示
     * @param orderBo
     * @return
     */
    private boolean getBuyBackFlag(OrderInfoBo orderBo) {
        GetStageOrderReq req = new GetStageOrderReq();
        req.setUid(orderBo.getUid());
        req.setOrderNo(orderBo.getOrderNo());
        req.setBank(orderBo.getBank());
        req.setAssetId(orderBo.getAssetId());
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
        //回购判断：bankStatus = PAY_OFF and 判断分期只要有一期fundPreStatus == "1"
        if(bankStageOrderBo != null && bankStageOrderBo.getBankStatus() != null
                && bankStageOrderBo.getBankStatus().equals(BANK_SETTLE_STATUS)) {

            return bankStageOrderBo.getStagePlans().stream()
                    .anyMatch(f->BUY_BACK_FLAG.equals(f.getFundPreStatus()));
        }
        // 兴业消金特殊逻辑，指定订单不调资方试算，临时依赖回购方法处理
        /*****************************************************************兴业临时代码*************************************************************************/
        if (bankStageOrderBo != null
                && bankStageOrderBo.getDeductFlag() != null
                && TEMP_FLAG_XYXJ.equals(bankStageOrderBo.getDeductFlag())) {
            return true;
        }
        /**************************************************************************************************************************************************/
        return false;
    }

    /**
     * 获取子成分对应的主成分
     * @param subComponentType
     * @return
     */
    private List<String> getSubComponents(List<String> subComponentType) {
        List<String> subComponents = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(subComponentType)) {
            subComponentType.forEach(subComp->{
                subComponents.add(Objects.requireNonNull(componentConvert(subComp)).name());
            });
        }
        return subComponents;
    }

    private void buildOrderRepayConfig(List<OrderInfoBo> orderBos, Map<String, OrderConfigsBo> repayTrialConfigsMap) {
        orderBos.forEach(orderBo -> {
            OrderConfigsBo orderConfigs = repayTrialConfigsMap.get(orderBo.getOrderNo());
            if (orderConfigs != null) {
                orderBo.setRepayTrialOrderConfigs(orderConfigs);
            }
        });
    }

    private Map<String, LoanInfoNewItemFeignV2> getOrderInfoMap(String logId,
                                                                List<String> orderNos) {
        TNQBillReqFeign var1 = new TNQBillReqFeign();
        var1.setBillNos(orderNos);
        var1.setRange("T");
        TnqBillRespFeignV2 resp = tnqBillClientV2.tnqBillV2(var1);

        if (resp == null || CollectionUtils.isEmpty(resp.getLoanList())) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款订单不存在");
        }

        LogUtil.logBase64(log, configs.getLogFlag().getQueryContractLog(),
                LogUtil.logKey("contract", logId), resp);

        return resp.getLoanList().stream()
                .collect(Collectors.toMap(LoanInfoNewItemFeignV2::getBillNo, Function.identity()));
    }

    /**
     * 构造分期计划
     *
     * @param loanInfoNewItemFeignV2
     * @return
     */
    private static List<StagePlanInfoBo> getStagePlanBos(LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2) {
        List<StagePlanInfoBo> originalStagePlanList = Lists.newArrayList();

        loanInfoNewItemFeignV2.getTermList().forEach(term -> {
            StagePlanInfoBo planBo = new StagePlanInfoBo();
            planBo.setOrderNo(loanInfoNewItemFeignV2.getBillNo());
            planBo.setTermStatus(term.getTermStatus().name());
            planBo.setStagePlanNo(term.getTermId());
            planBo.setRepaidAt(term.getPaidOutTime());
            planBo.setStageNo(Integer.valueOf(term.getTermNo()));
            planBo.setRepaymentDate(term.getPmtDueDate());
            planBo.setStmtNo(term.getStmtNo());
            planBo.setCouponFee(term.getCoupInt());
            planBo.setCouponGuarFee(term.getCoupGuarFee());
            planBo.setCouponAmcFee(term.getCoupAmcFee());
            //用于辅助判断获取repayTrial资方试算金额的有效性
            planBo.setPayFlag(term.getPayFlag());

            Map<ComponentsEnum, ComponentAmount> componentAmountMap = getComponentsEnumComponentAmountMap(term.getBnpList());
            planBo.setComponentAmountMap(componentAmountMap);

            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = getComponentsEnumAdjustAmountInfoBoMap(componentAmountMap);
            planBo.setAdjustAmountInfoBo(adjustAmountInfoBoMap);
            // 子成分赋值
            buildSubComponents(term.getSubBnpList(), planBo);

            originalStagePlanList.add(planBo);
        });

        return originalStagePlanList.stream()
                .sorted(Comparator.comparing(StagePlanInfoBo::getStageNo))
                .collect(Collectors.toList());
    }

    private static void buildSubComponents(List<LoanSubBnpNewItemFeign> subBnpList, StagePlanInfoBo planBo) {
        if(CollectionUtils.isNotEmpty(subBnpList)) {
            //子成分组装
            Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBoMap = Maps.newHashMap();
            subBnpList.forEach(subBnp->{
                AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
                adjustAmountInfoBo.setPreValue(subBnp.getSchdTotAmt());
                adjustAmountInfoBo.setPostValue(subBnp.getSchdTotAmt());
                adjustAmountInfoBo.setPreLeftValue(subBnp.getUnpaidAmt());
                adjustAmountInfoBo.setPostLeftValue(subBnp.getUnpaidAmt());
                subAdjustAmountInfoBoMap.put(subComponentConvert(subBnp.getBnpType()), adjustAmountInfoBo);
            });
            //双保费优惠赋值
            planBo.setCouponGuarFeeIn(getCouponSubGuarFee(subBnpList, SubComponentsEnum.WARRANTY_FEE_IN));
            planBo.setCouponGuarFeeOut(getCouponSubGuarFee(subBnpList, SubComponentsEnum.WARRANTY_FEE_OUT));
            planBo.setSubAdjustAmountInfoBo(subAdjustAmountInfoBoMap);
        }
    }

    private static Map<ComponentsEnum, AdjustAmountInfoBo> getComponentsEnumAdjustAmountInfoBoMap(Map<ComponentsEnum, ComponentAmount> componentAmountMap) {
        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();
        componentAmountMap.forEach((component, componentAmount) -> {
            AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
            adjustAmountInfoBo.setPreValue(componentAmount.getAmount());
            adjustAmountInfoBo.setPostValue(componentAmount.getAmount());
            adjustAmountInfoBo.setPreLeftValue(componentAmount.getLeftAmount());
            adjustAmountInfoBo.setPostLeftValue(componentAmount.getLeftAmount());
            //新增返现成分金额
            adjustAmountInfoBo.setPreRebateValue(convertIsNull(componentAmount.getSchdTotRebateAmt()));
            adjustAmountInfoBo.setPostRebateValue(convertIsNull(componentAmount.getSchdTotRebateAmt()));

            adjustAmountInfoBoMap.put(component, adjustAmountInfoBo);
        });
        return adjustAmountInfoBoMap;
    }

    private static Map<ComponentsEnum, ComponentAmount> getComponentsEnumComponentAmountMap(List<LoanBnpNewItemFeignV2> bnpList) {
        Map<ComponentsEnum, ComponentAmount> componentAmountMap = Maps.newHashMap();
        bnpList.forEach(bnp -> {
            ComponentAmount componentAmount = ComponentAmount.builder()
                    .amount(bnp.getSchdTotAmt())
                    .leftAmount(bnp.getUnpaidAmt())
                    .schdTotRebateAmt(bnp.getSchdTotRebateAmt())
                    .leftRebateAmt(bnp.getLeftRebateAmt())
                    .build();
            componentAmountMap.put(componentConvert(bnp.getBnpType()), componentAmount);
        });
        return componentAmountMap;
    }

    /**
     * 获取子保费优惠成分
     * @param subBnpList
     * @param subComponentsEnum
     * @return
     */
    private static int getCouponSubGuarFee(List<LoanSubBnpNewItemFeign> subBnpList, SubComponentsEnum subComponentsEnum) {
        if(CollectionUtils.isNotEmpty(subBnpList)) {
            return subBnpList.stream().filter(sub->subComponentsEnum.equals(subComponentConvert(sub.getBnpType())) && sub.getCouponAmt() != null).mapToInt(LoanSubBnpNewItemFeign::getCouponAmt).findFirst().orElse(0);
        }
        return 0;
    }

    public static ComponentsEnum componentConvert(String bnpType) {
        BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(bnpType);

        switch (bnpTypeEnum) {
            case PRINCIPAL:
                return ComponentsEnum.PRINCIPAL;
            case INTEREST:
                return ComponentsEnum.FEE;
            case GUARANTEE_FEE:
                return ComponentsEnum.WARRANTY_FEE;
            case LATE_FEE:
                return ComponentsEnum.LATE_FEE;
            case PENALTY:
                return ComponentsEnum.INTEREST;
            case COMPOUND:
                return ComponentsEnum.COMPOUND_INTEREST;
            case ADV_SETTLE_FEE:
                return ComponentsEnum.EARLY_SETTLE_FEE;
            case AMC_FEE:
                return ComponentsEnum.AMC_FEE;
            default:
                return null;
        }
    }

    /**
     * 子成分转换 loancore -> feecalculator
     * @param bnpType
     * @return
     */
    public static SubComponentsEnum subComponentConvert(String bnpType) {
        SubBnpTypeEnum bnpTypeEnum = SubBnpTypeEnum.valueOf(bnpType);
        switch (bnpTypeEnum) {
            case GUARANTEE_FEE_IN:
                return SubComponentsEnum.WARRANTY_FEE_IN;
            case GUARANTEE_FEE_OUT:
                return SubComponentsEnum.WARRANTY_FEE_OUT;
            default:
                return null;
        }
    }

    /**
     * 查询订单配置
     * - IRR_AND_APR：新分支，只有直销产品、灵活还款产品在用，借款生成借据时读取资金配置中心、产品工厂，将配置存下来(cls_loan_ext),还款时直接使用
     * - ALL_IRR：主流分支，还款时实时读取资金配置中心、产品工厂
     * 待重构
     *
     * @param orderInfo
     * @param uid
     * @return 订单维度配置信息
     */
    private OrderConfigsBo getOrderConfigsBo(LoanInfoNewItemFeignV2 orderInfo, String uid) {
        OrderConfigsBo orderConfig = new OrderConfigsBo();
        LendRule lendRule = fundConfigsService.getLendRule(orderInfo.getBank(), orderInfo.getAssetId(), uid);
        //资金成本
        BigDecimal capitalIrr = getOrderCapitalIrr(lendRule, orderInfo.getFundCostIntRate(), orderInfo.getInterestRate());
        if (capitalIrr == null) {
            capitalIrr = orderInfo.getInterestRate();
        }
        if (isBankExistWarranty(lendRule)) {
            orderConfig.setContainWarranty(true);
        }
        orderConfig.setCapitalIrr(capitalIrr);
        // 回灌类型
        orderConfig.setRechargeType(CalcPlanService.getRechargeType(lendRule));
        //免息券配置
        orderConfig.setAmountItemChangeBo(orderInfo.getSettleConfigs() != null ? orderInfo.getSettleConfigs().getFreeFeeBo() : null);
        //券生效类型
        orderConfig.setCouponEffectiveType(orderInfo.getSettleConfigs() != null ? orderInfo.getSettleConfigs().getCouponEffectiveType() : null);
        AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(orderInfo.getBank(), orderInfo.getAssetId());
        if (CalculatorVersionEnum.IRR_AND_APR == orderInfo.getCalculatorVersion()) {
            SettleConfigs settleConfigs = orderInfo.getSettleConfigs();
            orderConfig.setEarlySettleFeeRule(getEarlySettleFeeRule(settleConfigs.getSettlementCalculationMethod(), uid));
            orderConfig.setHighestIrr(settleConfigs.getConfigCostBaffleRate());
            orderConfig.setEarlySettleJudgeTypeEnum(settleConfigs.getEarlySettleJudgeType());
            orderConfig.setAllowCouponComponents(settleConfigs.getAllowCouponComponents());
            orderConfig.setIncomeOrder(settleConfigs.getIncomeOrder() != null ? settleConfigs.getIncomeOrder() : getDefaultIncomeOrder());
            orderConfig.setPrincipalEarlySettleConfig(configs.getPrincipalEarlySettleConfig());
        } else {
            orderConfig.setEarlySettleFeeRule(getEarlySettleRule(orderInfo.getProductCd(), accountingProcess.getEarlySettleFeeConfig(), orderInfo.getWithdrawDate(), uid));
            orderConfig.setHighestIrr(FundCoreService.getHighestIrr(accountingProcess, orderInfo.getWithdrawDate()));
            orderConfig.setEarlySettleJudgeTypeEnum(getEarlySettleJudgeType(accountingProcess));
            orderConfig.setAllowCouponComponents(getAllowCouponComponents(lendRule));
            orderConfig.setIncomeOrder(getDefaultIncomeOrder());
        }
        RepayAlgorithmEnum algorithmType = RepayAlgorithmEnum.NORMAL;
        if (EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY == orderConfig.getEarlySettleFeeRule()) {
            // 灵活还款算法
            algorithmType = getFreeRepayAlgorithmEnum(accountingProcess);
        }
        orderConfig.setAlgorithmType(algorithmType);
        // 协商还款订单，全部以全收模式计息
        if (NegotiateStatus.S.name().equals(orderInfo.getNegotiateStatus())) {
            orderConfig.setEarlySettleFeeRule(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FULL);
        }
        // 提前还当期相关配置
        CalFeeConfigElementObject calFeeConfigElementObject = accountBillClientProxy.getCalFeeConfig(orderInfo.getAssetId(), orderInfo.getProductCd(), null);
        if (calFeeConfigElementObject != null) {
            orderConfig.setEarlyRepayRule(calFeeConfigElementObject.getEarlyRepayRule());
            orderConfig.setStageLeftFeeCalcRule(calFeeConfigElementObject.getStageLeftFeeCalcRule());
            orderConfig.setEarlyRepayLimitRate(calFeeConfigElementObject.getEarlyRepayLimitRate() != null ?
                    FunctionTools.divide100(calFeeConfigElementObject.getEarlyRepayLimitRate()) : null);
            // 试算及入账相关配置
            if (StringUtils.isNotEmpty(calFeeConfigElementObject.getFundTrialScenes())) {
                orderConfig.setFundTrialScenes(calFeeConfigElementObject.getFundTrialScenes().split(","));
            }
            if (StringUtils.isNotEmpty(calFeeConfigElementObject.getFundIncomeRechargeScenes())) {
                orderConfig.setFundIncomeRechargeScenes(calFeeConfigElementObject.getFundIncomeRechargeScenes().split(","));
            }
        }

        return orderConfig;
    }


    /**
     * 查询资金成本
     */
    public static BigDecimal getOrderCapitalIrr(LendRule lendRule, BigDecimal orderFundRate, BigDecimal annualFeeRate) {
        //资金利率
        BigDecimal capitalIrr = orderFundRate;

        // 兼容逻辑，此时capitalIrr准确含义应为`利息成分利率`，按日计息时，若订单无保费时，以订单利率计算利息，有保费则以资金成本计算
        if (!isBankExistWarranty(lendRule)) {
            capitalIrr = annualFeeRate;
        }
        return capitalIrr;
    }


    /**
     * 资方是否存在保费
     */
    private static boolean isBankExistWarranty(LendRule lendRule) {
        if (lendRule == null || lendRule.getRepayPlanConfig() == null) {
            return false;
        }
        return BooleanUtils.isTrue(lendRule.getRepayPlanConfig().getContainWarrantyFee());
    }

    /**
     * 提前结清规则转换
     *
     * @param settlementCalculationMethod
     * @return
     */
    public EarlySettleFeeRuleEnum getEarlySettleFeeRule(SettlementCalculationMethod settlementCalculationMethod, String uid) {
        //离线标签获取直销标示
        EarlySettleFeeRuleEnum tacFlagEnum = getTacFeeRuleEnum(uid);
        if(tacFlagEnum != null) {
            return tacFlagEnum;
        }

        switch (settlementCalculationMethod) {
            case DAY:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_DAY;
            case DCB:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_HIGHEST_IRR;
            case TER:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_APR;
            case ALL:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FULL;
            case TAC:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_TAC;
            case DAY_FREE:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY;
            default:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FULL;
        }
    }

    /**
     * 查询提前结清计算规则
     */
    public EarlySettleFeeRuleEnum getEarlySettleRule(String productCd, AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig, Date firstInterestDate, String uid) {

        if (isAnyRepay(productCd)) {
            return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_DAY;
        }

        //离线标签获取直销标示
        EarlySettleFeeRuleEnum tacFlagEnum = getTacFeeRuleEnum(uid);
        if(tacFlagEnum != null) {
            return tacFlagEnum;
        }

        if (earlySettleFeeConfig == null) {
            return null;
        }

        List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimeList = earlySettleFeeConfig.getFeeRuleEffectiveTimes();
        AccountingProcess.FeeRuleEffectiveTime effectiveTime = FundCoreService.getEarlySettleFeeConfig(feeRuleEffectiveTimeList, firstInterestDate);
        if(effectiveTime != null){
            return EarlySettleFeeRuleEnum.valueOf(effectiveTime.getFeeRule());
        }

        return EarlySettleFeeRuleEnum.valueOf(earlySettleFeeConfig.getDefaultFeeRule());
    }

    public EarlySettleJudgeTypeEnum getEarlySettleJudgeType(AccountingProcess accountingProcess) {
        if (accountingProcess == null || accountingProcess.getEarlySettleFeeConfig() == null) {
            return EarlySettleJudgeTypeEnum.ALL;
        }

        SettlementAdvanceTypeEnum settlementAdvanceTypeEnum = accountingProcess.getEarlySettleFeeConfig().getSettlementType();
        if (settlementAdvanceTypeEnum == null) {
            return EarlySettleJudgeTypeEnum.ALL;
        }

        switch (settlementAdvanceTypeEnum) {
            case ALL_SETTLE:
                return EarlySettleJudgeTypeEnum.ALL;
            case PRINCIPLE_FEE_SETTLE:
                return EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE;
            case PRINCIPLE_FEE_IN_GUARANTEE_FEE_SETTLE:
                return EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE;
            default:
                return EarlySettleJudgeTypeEnum.ALL;
        }
    }

    private boolean isAnyRepay(String productCd) {
        return Constants.BT_ANY_REPAY_PRODUCT_CD.equals(productCd) || Constants.CH_ANY_REPAY_PRODUCT_CD.equals(productCd);
    }

    public List<OrderedItem<ComponentsEnum>> getDefaultIncomeOrder() {
        CustomerIncomeConfig incomeConfig = configs.getIncomeConfig();
        if (incomeConfig != null && incomeConfig.getDefaultIncomeOrderConfig() != null) {
            return JSONObject.parseObject(incomeConfig.getDefaultIncomeOrderConfig(),
                    new TypeReference<List<OrderedItem<ComponentsEnum>>>() {});
        }
        OrderedItem principalItem = OrderedItem.builder().element(ComponentsEnum.PRINCIPAL).order(0).build();
        OrderedItem feeItem = OrderedItem.builder().element(ComponentsEnum.FEE).order(1).build();
        OrderedItem earlySettleFeeItem = OrderedItem.builder().element(ComponentsEnum.EARLY_SETTLE_FEE).order(2).build();
        OrderedItem warrantyFeeItem = OrderedItem.builder().element(ComponentsEnum.WARRANTY_FEE).order(3).build();
        OrderedItem lateFeeItem = OrderedItem.builder().element(ComponentsEnum.LATE_FEE).order(4).build();
        OrderedItem interestItem = OrderedItem.builder().element(ComponentsEnum.INTEREST).order(5).build();
        return Lists.newArrayList(principalItem, feeItem, earlySettleFeeItem, warrantyFeeItem, lateFeeItem, interestItem);
    }

    public List<ComponentsEnum> getAllowCouponComponents(LendRule lendRule) {
        if (lendRule == null) {
            return null;
        }

        List<BalanceComponentEnum> allowCouponComponents = lendRule.getRepayCouponEffectiveBalance();

        if (CollectionUtils.isEmpty(allowCouponComponents)) {
            return Lists.newArrayList();
        }

        return allowCouponComponents.stream()
                .map(FundCoreService::convertToComponentsEnum)
                .collect(Collectors.toList());
    }

//    /**
//     * 根据还款分期拆分订单
//     *
//     * @param originalOrderBoList
//     * @return
//     */
//    public List<OrderInfoBo> splitOrderByRepayPlan(List<OrderInfoBo> originalOrderBoList) {
//        List<OrderInfoBo> splitOrderBoList = Lists.newArrayList();
//        originalOrderBoList.forEach(originalOrderBo -> {
//            originalOrderBo.getRepayStagePlanList().forEach(originalStagePlanBo -> {
//                OrderInfoBo orderBo = BeanCopyUtil.depthCopy(originalOrderBo, OrderInfoBo.class);
//                orderBo.setRepayStagePlanNos(Lists.newArrayList(originalStagePlanBo.getStagePlanNo()));
//                splitOrderBoList.add(orderBo);
//            });
//        });
//
//        return splitOrderBoList.stream()
//                .sorted(Comparator.comparing((OrderInfoBo orderBo) -> {
//                    StagePlanInfoBo stagePlanBo = orderBo.getRepayStagePlanList().get(0);
//                    return stagePlanBo.getRepaymentDate();
//                }).thenComparing(OrderInfoBo::getOrderNo))
//                .collect(Collectors.toList());
//
//    }

    public List<StagePlanInfoBo> getRepayPlanSortedByRepaymentDate(List<OrderInfoBo> orderInfoBos){
        List<StagePlanInfoBo> stagePlanInfoBos = Lists.newArrayList();

        orderInfoBos.forEach(orderInfoBo -> stagePlanInfoBos.addAll(orderInfoBo.getRepayStagePlanList()));

        return stagePlanInfoBos.stream()
                .sorted(Comparator.comparing(StagePlanInfoBo::getRepaymentDate).thenComparing(StagePlanInfoBo::getStagePlanNo))
                .collect(Collectors.toList());
    }

    private List<OrderInfoBo> filterAndSetRepayOrderByReq(BillRepaymentTrialReq billRepaymentTrialReq, List<OrderInfoBo> orderBos) {
        List<OrderInfoBo> repayOrderBo = Lists.newArrayList();
        List<RepaymentOrderV3> inputRepayOrderList = billRepaymentTrialReq.getOrderList();
        if(CollectionUtils.isNotEmpty(inputRepayOrderList)) {
            //过滤传入的分期
            Map<String, RepaymentOrderV3> inputRepayOrderMap = inputRepayOrderList.stream()
                    .collect(Collectors.toMap(RepaymentOrderV3::getOrderNo, Function.identity()));
            repayOrderBo = orderBos.stream()
                    .filter(orderBo -> inputRepayOrderMap.containsKey(orderBo.getOrderNo()))
                    .collect(Collectors.toList());
            if(CollectionUtils.isEmpty(repayOrderBo)) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "账期中无指定还款订单");
            }

            repayOrderBo.forEach(orderBo -> {
                RepaymentOrderV3 repaymentOrderV3 = inputRepayOrderMap.get(orderBo.getOrderNo());
                List<RepaymentStagePlanV3> inputRepayStagePlanList = repaymentOrderV3.getRepayStagePlanList();
                List<String> inputRepayStagePlanNos = inputRepayStagePlanList.stream()
                        .map(RepaymentStagePlanV3::getStagePlanNo)
                        .collect(Collectors.toList());

                List<String> stagePlanBoList = orderBo.getRepayStagePlanNos()
                        .stream()
                        .filter(inputRepayStagePlanNos::contains)
                        .collect(Collectors.toList());
                if(CollectionUtils.isEmpty(stagePlanBoList)) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "指定订单无还款分期："+ orderBo.getOrderNo());
                }
                // 资方回灌明细赋值 兼容逻辑，若所有资方均切到账务车间分支(orderInfoService.orderInfoEnhanceNew())，此处可删除
                orderBo.setOrigBankRepayPlans(repaymentOrderV3.getBankRepayPlans());
                orderBo.setFundTag(repaymentOrderV3.getFundTag());
                orderBo.setRepayStagePlanNos(stagePlanBoList);
            });
        }else {
            repayOrderBo.addAll(orderBos);
        }
        return repayOrderBo;
    }

    private static Integer convertIsNull(Integer amount) {
        if(amount != null) {
            return amount;
        }
        return 0;
    }

    /**
     * 根据uid获取用户订单的提前结清计算方式
     * tacOpenSwitch：0-不调用，1-调用
     * @param uid
     * @return
     */
    private EarlySettleFeeRuleEnum getTacFeeRuleEnum(String uid) {
        if(StringUtils.isEmpty(uid)) {
            return null;
        }

        boolean flag = isDsUid(uid);
        if (flag) {
            return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_TAC;
        } else {
            return null;
        }
    }

    // 判断是否是直销用户
    public boolean isDsUid(String uid) {
        boolean isGrayUid = false;
        TacEarlySettleConfig tacConfig = configs.getTacEarlySettleConfig();
        for (String grayUid : tacConfig.getGrayUids()) {
            if (uid.startsWith(grayUid)) {
                isGrayUid = true;
                break;
            }
        }

        boolean flag = false;

        //开关打开或灰度中uid调离线标签
        if(tacConfig.getTacOpenSwitch() == 1 || isGrayUid){
            //离线标签获取直销标示
            String tacFlag = featureHubClient.getValue(uid);
            if(StringUtils.isNotEmpty(tacFlag) && tacConfig.getTacEarlySettleFlag().equals(tacFlag)) {
                flag = true;
            }
        }
        return flag;
    }

    /**
     * 计算结息日期：【概念：利息(包括保费)已还到的日期】
     * 是否应该包括保费【待定，资方无保费】
     *
     * 每次还款都应以结息日期开始计算计息
     * - 提前结清按日计息
     * - 提前还当期按日计息
     *
     * 当前日期在结息日期前
     * - 说明利息已还超，本次还款不收利息（发生了提前还款）
     * 当前日期在结息日期后
     * - 收取【结息日期-当前日期】时间段的利息，并记在下一期
     *
     *
     * 本、息、保还款清的最大分期
     * - 逾期，则结息日期等于该期应还款日
     * - 未逾期
     * -- 若按日计息，结息日期等于还款日当天
     * -- 若全收，结息日期等于该期应还款日
     * 若无本、息、保结清的分期，则结息日期不变
     * 跳期试算时，结息日期等于所跳分期最后一期应还款日
     *
     * @param repaymentPlanResults
     * @param orderInfoBo
     * @param repayDate
     * @return
     */
    public Date calcSettleFeeDate(List<RepaymentPlanResult> repaymentPlanResults, OrderInfoBo orderInfoBo, Date repayDate) {
        Date settleFeeDate;
        // 最后一个结息分期-本息保全结清认为结清
        StagePlanInfoBo lastSettleFeePlan = repaymentPlanResults.stream()
                .filter(planResult -> orderInfoBo.getRepayStagePlanNos().contains(planResult.getStagePlanNo()))
                .filter(planResult -> {
                    AdjustAmountInfoBo feeInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.FEE);
                    AdjustAmountInfoBo warrantyFeeInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.WARRANTY_FEE);
                    return (feeInfoBo == null || feeInfoBo.getPostLeftValue() == 0) && (warrantyFeeInfoBo == null || warrantyFeeInfoBo.getPostLeftValue() == 0);
                })
                .map(e -> orderInfoBo.getOriginalStagePlanList().stream().filter(orig -> e.getStageNo().equals(orig.getStageNo())).findFirst().orElseThrow(CjjServerException::new))
                .max(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElse(null);
        if (lastSettleFeePlan == null) {
            StagePlanInfoBo firstRepayStage = orderInfoBo.getRepayStagePlanList().stream().min(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElseThrow(CjjServerException::new);
            // 日期不变，等于本次所还分期前一期应还款日
            StagePlanInfoBo preStagePlan = orderInfoBo.getOriginalStagePlanList().stream().filter(origStagePlan -> origStagePlan.getStageNo().equals(firstRepayStage.getStageNo() - 1)).findFirst().orElse(null);
            settleFeeDate = preStagePlan != null ? preStagePlan.getRepaymentDate() : orderInfoBo.getLastSettleDate();
            log.info("【calcSettleFeeDate 当前结息日期：{}，无结清分期，新结息时间取上一期还款日：{} 】", orderInfoBo.getLastSettleDate(), settleFeeDate);
        } else {
            /*
            提前结清限额拆单部分成功
            - 最后还清分期到期日
            提前结清两笔扣部分成功
            - 还款日;   代码认为无结清分期，不变 策略对
            再次还款
            - 不变
            提前还多期
            - 最后还清分期到期日
            提前还当期限额拆单部分成功
            - 不变
            提前还当期两笔部分成功
            - 还款日
            --再次还款
            --- 不变
            逾期还款
            - 最后还清分期到期日
            部分还款无还清分期
            - 不变
             */
            // 是否逾期
            boolean isOverdue = lastSettleFeePlan.getRepaymentDate().before(repayDate);
            if (isOverdue) {
                settleFeeDate = lastSettleFeePlan.getRepaymentDate();
                log.info("【calcSettleFeeDate 当前结息日期：{}，逾期还款，新结息时间最后一个结清分期应还款日：{} 】", orderInfoBo.getLastSettleDate(), settleFeeDate);
            } else {
                // 提前结清 or 提前结清场景下，还到本金时，才更新结息时间
                int allRepayPrincipal = getAllRepayPrincipal(repaymentPlanResults);
                // TODO 进一步优化
                // 灵活还款算法一（待定）、提前还单期按日计息方式当期结清，结息日期都应该更新为还款日；灵活还款结息日由loancore更新
                OrderConfigsBo repayTrialOrderConfigs = orderInfoBo.getRepayTrialOrderConfigs();
                boolean earlySettle = orderInfoBo.getEarlySettleType() != null && orderInfoBo.getEarlySettleType().isEarlySettle() && repayTrialOrderConfigs != null && EarlySettleFeeRuleEnum.EARLY_SETTLE_FEE_RULE_ENUMS.contains(repayTrialOrderConfigs.getEarlySettleFeeRule());
                boolean earlyRepay = RepayTxnModel.EARLY_SINGLE_FULL == orderInfoBo.getRepayTxnModel() && repayTrialOrderConfigs != null && EarlyRepayRuleEnum.calcByDayRule().contains(repayTrialOrderConfigs.getEarlyRepayRule());
                if (earlySettle || earlyRepay) {
                    if (allRepayPrincipal > 0) {
                        settleFeeDate = repayDate;
                        log.info("【calcSettleFeeDate 当前结息日期：{}，提前结清或提前还当期按日，且还到本金，结息时间取还款日期：{} 】", orderInfoBo.getLastSettleDate(), settleFeeDate);
                    }else{
                        settleFeeDate = orderInfoBo.getLastSettleDate();
                        log.info("【calcSettleFeeDate 当前结息日期：{}，提前结清或提前还当期按日，未还到本金，结息时间不变：{} 】", orderInfoBo.getLastSettleDate(), settleFeeDate);
                    }
                } else {
                    settleFeeDate = lastSettleFeePlan.getRepaymentDate();
                    log.info("【calcSettleFeeDate 当前结息日期：{}，非提前结清或提前还当期按日，新结息时间最后一个结清分期应还款日：{} 】", orderInfoBo.getLastSettleDate(), settleFeeDate);
                }
            }
        }
        if (orderInfoBo.getRecalcSettleFeeDate() != null) {
            // 新逻辑改由HEngine计算结息日期,以HEngine结果为准
            if (settleFeeDate != null && !settleFeeDate.equals(orderInfoBo.getRecalcSettleFeeDate())) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_SETTLE_FEE_DATE_DIFF,
                        String.format("订单：「 %s 」,产品：「 %s 」 结息日期不一致监控，HEngine计算结果：「 %s 」，代码计算结果：「 %s 」",
                                orderInfoBo.getOrderNo(), orderInfoBo.getProductCd(),
                                DateUtil.conver2Str(orderInfoBo.getRecalcSettleFeeDate()), DateUtil.conver2Str(settleFeeDate)),
                                orderInfoBo.getBank(), orderInfoBo.getAssetId());
            }
            settleFeeDate = orderInfoBo.getRecalcSettleFeeDate();
        }
        if (orderInfoBo.getRepayTrialOrderConfigs() != null && EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY == orderInfoBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule()) {
            // TODO 先日志验证，无误后再返回并更新loanCore
            log.info("【订单：{}，灵活还款结息日期计算：{}】", orderInfoBo.getOrderNo(), settleFeeDate);
            settleFeeDate = null;
        }
        return settleFeeDate;
    }

    private static int getAllRepayPrincipal(List<RepaymentPlanResult> repaymentPlanResults) {
        return repaymentPlanResults.stream()
                .filter(planResult -> planResult.getAdjustAmountInfoBo().containsKey(ComponentsEnum.PRINCIPAL))
                .mapToInt(planResult -> planResult.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL).getRepayValue()).sum();
    }

    /**
     * 订单信息补充
     * - loancore数据
     * - 相关配置
     * @param orderBo
     * @param clsLoanInfo
     */
    public void buildOrderInfo(OrderInfoBo orderBo, LoanInfoNewItemFeignV2 clsLoanInfo) {
        List<StagePlanInfoBo> originalStagePlanList = getStagePlanBos(clsLoanInfo);
        orderBo.setOriginalStagePlanList(originalStagePlanList);
        List<StagePlanInfoBo> initOriginalStagePlanList = BeanCopyUtil.listDepthCopy(originalStagePlanList, StagePlanInfoBo.class);
        orderBo.setInitOriginalStagePlanList(initOriginalStagePlanList);
        //过滤账期中已结清的分期
        List<StagePlanInfoBo> repayPlans = filterPayOffPlans(orderBo);
        orderBo.setRepayStagePlanList(repayPlans);
        if (CollectionUtils.isEmpty(repayPlans)) {
            return;
        }
        //构建订单还款相关配置
        if (orderBo.getRepayTrialOrderConfigs() == null) {
            OrderConfigsBo orderConfig = getOrderConfigsBo(clsLoanInfo, orderBo.getUid());
            orderBo.setRepayTrialOrderConfigs(orderConfig);
        }
        orderBo.setOrigFundTag(clsLoanInfo.getFundTag());
        orderBo.setProductCd(clsLoanInfo.getProductCd());
        orderBo.setAnnualFeeRate(clsLoanInfo.getInterestRate());
        orderBo.setFirstInterestDate(clsLoanInfo.getWithdrawDate());
        orderBo.setTotalStage(clsLoanInfo.getLoanTerm());
        orderBo.setPrincipal(clsLoanInfo.getLoanPrin());
        orderBo.setBank(clsLoanInfo.getBank());
        orderBo.setAssetId(clsLoanInfo.getAssetId());
        orderBo.setRiskFeeRate(clsLoanInfo.getRiskIntRate());
        orderBo.setNegotiateStatus(clsLoanInfo.getNegotiateStatus());
        if (orderBo.isNegotiateOrder()) {
            List<NegotiateRepaymentStagePlan> negotiateRepaymentStagePlans = transferNegotiatePlans(clsLoanInfo.getNegotiateStagePlanList());
            orderBo.setNegotiateRepaymentStagePlanList(negotiateRepaymentStagePlans);
        }
        //退款试算添加字段
        orderBo.setCalculatorVersion(clsLoanInfo.getCalculatorVersion());
        orderBo.setSettleConfigs(clsLoanInfo.getSettleConfigs());

        //计息开始日期-灵活还款
        // 结息日期
        orderBo.setLastSettleDate(DateUtil.getStartDateOfDay(clsLoanInfo.getLastSettleDate()));
        orderBo.setInitLastSettleDate(DateUtil.getStartDateOfDay(clsLoanInfo.getLastSettleDate()));
        // 结息后还款金额
        orderBo.setLastSettlePaidInt(clsLoanInfo.getLastSettlePaidInt());
        orderBo.setLastSettlePaidGuarFee(clsLoanInfo.getLastSettlePaidGuarFee());
        //双保费
        orderBo.setSubComponentType(this.getSubComponents(clsLoanInfo.getSubComponentType()));
        orderBo.setWarrantyPointcut(this.getWarrantyPointcut(clsLoanInfo.getLendConfigs(), clsLoanInfo.getBank(), clsLoanInfo.getAssetId()));
        // AMC费用
        orderBo.setWhetherAmc(Indicator.isTrue(clsLoanInfo.getWhetherAmc()));
        orderBo.setAmcFeePointCut(this.getAmcFeePointcut(clsLoanInfo.getLendConfigs(), clsLoanInfo.getBank(), clsLoanInfo.getAssetId()));
        //根据couponId获取优惠券类型（历史遗留问题，loancore返回的couponId字段实际为coupon对象）
        orderBo.setCouponType(this.getCouponType(clsLoanInfo.getCouponId()));
        orderBo.setLoanStatus(clsLoanInfo.getLoanStatus());
        //获取优惠调整标识
        orderBo.setCoupNoRecovery(this.getCoupNoRecovery(orderBo.getRepayStagePlanNos(), clsLoanInfo.getTermList(), orderBo.getRepayTrialOrderConfigs()));
        //免息标识 员工贷需求
        ProductSub productSub = productConfigService.mapProductSubByCode(clsLoanInfo.getProductCd(), clsLoanInfo.getProductSubCd());
        orderBo.setRepayFreeIntInd(productSub.getRepayFreeIntInd().name());
        orderBo.setRetrieveAfterAdvSettle(productSub.getRetrieveAfterAdvSettle());
        orderBo.setRepFreePeriodType(productSub.getRepFreePeriodType());
        orderBo.setRepFreePeriodValue(productSub.getRepFreePeriodValue());
        //入账方向
        orderBo.setIncomeDirection(AdjustDimensionEnum.TRANSVERSE.name());
        // 跳期试算场景数据处理
        jumpStageTrialDeal(orderBo);
    }

    private void jumpStageTrialDeal(OrderInfoBo orderBo) {
        boolean flag = isGrayFlag(orderBo.getUid());
        if (!flag) {
            return;
        }
        // 是否跳期试算
        boolean jumpStageTrial = jumpStageTrial(orderBo.getRepayStagePlanList(), orderBo.getOriginalStagePlanList());
        if (jumpStageTrial) {
            // 借据结息日期改为本次还款分期的上一期到期日
            int minStageNo = orderBo.getRepayStagePlanList().stream().mapToInt(StagePlanInfoBo::getStageNo).min().orElseThrow(RuntimeException::new);
            orderBo.getOriginalStagePlanList().stream().filter(stagePlan -> stagePlan.getStageNo() == minStageNo - 1).findFirst().ifPresent(stagePlan -> {
                orderBo.setLastSettleDate(DateUtil.getStartDateOfDay(stagePlan.getRepaymentDate()));
                orderBo.setInitLastSettleDate(DateUtil.getStartDateOfDay(stagePlan.getRepaymentDate()));
            });
        }
    }

    private boolean isGrayFlag(String uid) {
        List<String> jumpStageTrialGrayUidList = configs.getIncomeConfig().getJumpStageTrialGrayUidList();
        if (jumpStageTrialGrayUidList == null) {
            return false;
        }
        if (CollectionUtils.isEmpty(jumpStageTrialGrayUidList)) {
            return true;
        }
        return jumpStageTrialGrayUidList.stream().anyMatch(uid::startsWith);
    }

    /**
     * 借据是否跳期还款
     * @param repayStagePlanList    本次还款分期对象
     * @param originalStagePlanList 借据总分期对象
     * @return 是否跳期还款
     */
    public static boolean jumpStageTrial(List<StagePlanInfoBo> repayStagePlanList, List<StagePlanInfoBo> originalStagePlanList) {
        OptionalInt minStageNoOpt = repayStagePlanList.stream().mapToInt(StagePlanInfoBo::getStageNo).min();
        if (!minStageNoOpt.isPresent()) {
            return false;
        }
        int minStageNo = minStageNoOpt.getAsInt();
        if (minStageNo == 1) {
            return false;
        }
        int maxSettleStageNo = originalStagePlanList.stream().filter(stagePlan -> TermStatus.valueOf(stagePlan.getTermStatus()).isEnd())
                .mapToInt(StagePlanInfoBo::getStageNo).max().orElse(0);
        return minStageNo > maxSettleStageNo;
    }

    private static List<NegotiateRepaymentStagePlan> transferNegotiatePlans(List<LoanTermNegotiateItemFeign> loanTermNegotiateItemFeigns) {
        return loanTermNegotiateItemFeigns.stream().map(e -> {
            NegotiateRepaymentStagePlan negotiateRepaymentStagePlan = new NegotiateRepaymentStagePlan();
            BeanCopyUtil.copy(e, negotiateRepaymentStagePlan);
            return negotiateRepaymentStagePlan;
        }).collect(Collectors.toList());
    }

    public static RepayTxnModel.RepayPeriod calcRepayPeriod(List<StagePlanInfoBo> repayStagePlanList, List<StagePlanInfoBo> originalStagePlanList, Date repayDate) {
        RepayTxnModel.RepayPeriod repayPeriod;
        // 当前期
        StagePlanInfoBo thisStagePlan = originalStagePlanList.stream()
                .sorted(Comparator.comparing(StagePlanInfoBo::getRepaymentDate)).filter(stagePlan -> !stagePlan.getRepaymentDate().before(repayDate)).findFirst().orElse(null);
        if (thisStagePlan == null) {
            return RepayTxnModel.RepayPeriod.OVERDUE;
        }
        // 本次还款首期
        StagePlanInfoBo firstRepayPlan = repayStagePlanList.stream().min(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElseThrow(() -> new CjjClientException(12,"还款分期异常"));
        if (thisStagePlan.getRepaymentDate().before(firstRepayPlan.getRepaymentDate())) {
            repayPeriod = RepayTxnModel.RepayPeriod.AFTER_EARLY;
        } else if (thisStagePlan.getRepaymentDate().equals(firstRepayPlan.getRepaymentDate())) {
            if (thisStagePlan.getRepaymentDate().equals(repayDate)) {
                repayPeriod = RepayTxnModel.RepayPeriod.REPAY_DAY;
            } else {
                repayPeriod = RepayTxnModel.RepayPeriod.EARLY;
            }
        } else {
            StagePlanInfoBo lastRepayPlan = repayStagePlanList.stream().max(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElseThrow(() -> new CjjClientException(12, "还款分期异常"));
            if (thisStagePlan.getRepaymentDate().before(lastRepayPlan.getRepaymentDate())) {
                repayPeriod = RepayTxnModel.RepayPeriod.OVERDUE_EARLY;
            } else {
                repayPeriod = RepayTxnModel.RepayPeriod.OVERDUE;
            }
        }
        return repayPeriod;
    }

    public static RepayTxnModel.RepayCount calcRepayCount(List<StagePlanInfoBo> repayStagePlanList, List<StagePlanInfoBo> originalStagePlanList) {
        RepayTxnModel.RepayCount repayCount;
        // 最后一笔未结清分期
        StagePlanInfoBo lastStagePlan = getLastStagePlan(originalStagePlanList);
        boolean containLastStage = repayStagePlanList.stream().anyMatch(stagePlanInfoBo -> stagePlanInfoBo.getStageNo().equals(lastStagePlan.getStageNo()));
        if (containLastStage) {
            repayCount = RepayTxnModel.RepayCount.SETTLE;
        } else {
            if (repayStagePlanList.size() == 1) {
                repayCount = RepayTxnModel.RepayCount.SINGLE;
            } else {
                repayCount = RepayTxnModel.RepayCount.MULTI;
            }
        }
        return repayCount;
    }

    /**
     * v4流程兼容历史全回灌资方分支
     * @param orderBo       订单信息
     * @param repayAmount   还款金额
     * @param trialMode     还款模式
     * @param repayDate     还款日期
     * @param trialScene    还款场景
     * @param trialType     试算方式
     */
    public void orderInfoEnhance(OrderInfoBo orderBo, int repayAmount, TrialModeEnum trialMode, Date repayDate, String trialScene, TrialTypeEnum trialType) {
        boolean checkBuyBack = true;
        // 提起结清判断
        boolean isEarlySettle = BizFlowEarlySettleFactory.isEarlySettleOrder(orderBo, repayDate);
        orderBo.setIsEarlySettle(isEarlySettle);
        EarlySettleFeeRuleEnum earlySettleFeeRule = orderBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();
        //获取回灌类型及增强策略
        Pair<RechargeTypeEnum, List<RechargeBankStrategyEnum>> pair = this.getRechargeTypeEnum(TrialModeEnum.SHUHE_TRIAL == trialMode,
                TrialModeEnum.RECHARGE_TRIAL == trialMode, orderBo, isEarlySettle, checkBuyBack);
        //sparkling执行策略
        SparklingTrailStrategyEnum strategyEnum = this.getAlgorithmType(pair.getLeft(), orderBo.getBank(), orderBo.getAssetId(), earlySettleFeeRule);
        orderBo.setStrategyEnum(strategyEnum);
        // 分期重算标识
        boolean reCalcFlag = isReCalcFlag(orderBo, earlySettleFeeRule);
        orderBo.setRecalculateStagePlan(reCalcFlag);

        orderBo.setRechargeTypeEnum(pair.getLeft());
        orderBo.getRepayStagePlanList().forEach(e-> e.setRechargeType(pair.getLeft()));
        this.enhanceOrderInfo(orderBo, pair.getRight(), repayAmount, earlySettleFeeRule, trialType, trialScene, null, checkBuyBack);
        
    }

    /**
     * 入账、试算相关配置账务车间读取灰度
     *
     * 不配置：灰度全关
     * 配空：灰度全开
     * 配值：判断uid前缀
     *
     * @param uid
     * @param assetId
     * @return
     */
    public boolean trialAndIncomeConfigGray(String uid ,String assetId) {
        FundRechargeGrayConfig fundRechargeGrayConfig = configs.getFundRechargeGrayConfig();
        if (fundRechargeGrayConfig == null) {
            return false;
        }
        boolean grayFlag = getGrayFlag(uid, assetId, fundRechargeGrayConfig.getGrayUidMap());
        boolean noGrayFlag = getGrayFlag(uid, assetId, fundRechargeGrayConfig.getNoGrayUidMap());
        return grayFlag && !noGrayFlag;
    }

    private static boolean getGrayFlag(String uid, String assetId, Map<String, List<String>> grayConfig) {
        if (grayConfig == null) {
            return false;
        }
        if (org.apache.commons.collections.MapUtils.isEmpty(grayConfig)) {
            return true;
        }
        if (grayConfig.containsKey(assetId)) {
            List<String> grayUidList = grayConfig.get(assetId);
            if (grayUidList == null) {
                return false;
            }
            if (CollectionUtils.isEmpty(grayUidList)) {
                return true;
            }
            return grayUidList.stream().anyMatch(uid::startsWith);
        }
        return false;
    }

    /**
     * 试算场景：判断是否调用外部试算
     * 入账：是否纵向入账
     *
     * @param contextV4     入账上下文
     * @param orderInfoBo   订单信息
     * @param trialScene    还款场景
     * @param trialMode     试算模式
     */
    public void orderInfoEnhanceNew(BaseRepayBizFlowContextV4 contextV4, OrderInfoBo orderInfoBo, String trialScene, TrialModeEnum trialMode) {
        RepaySceneEnum repaySceneEnum = contextV4.getThisRepaySceneEnum();
        int repayAmount = contextV4.getRepayAmount();
        OrderConfigsBo repayTrialOrderConfigs = orderInfoBo.getRepayTrialOrderConfigs();
        // 本次实际回灌类型
        RechargeTypeEnum rechargeType;
        if (!TrialSceneEnum.INCOME.name().equals(trialScene)) {// 试算场景
            // 是否需要依赖资方试算（/commonRepayTrial）
            boolean fundTrialFlag = isFundTrialFlag(orderInfoBo, repaySceneEnum, trialScene, trialMode);
            // 资账是否结清
            Boolean fundSettleFlag = null;
            if (fundTrialFlag) {
                // 确实需要调用资方试算，才判断资账是否结清，减少对资金依赖
                fundSettleFlag = getFundSettleFlag(orderInfoBo);
                if (!fundSettleFlag) {
                    log.info("开始调用资方试算，订单：{},assetId:{}，productCd:{}，场景：{}", orderInfoBo.getOrderNo(), orderInfoBo.getAssetId(), orderInfoBo.getProductCd(), repaySceneEnum);
                    List<BankStagePlan> bankStagePlans = getFundTrialPlans(repayAmount, orderInfoBo);
                    orderInfoBo.setBankRepayPlans(bankStagePlans);
                }
            }
            // 试算阶段回灌类型
            rechargeType = getTrialSceneRechargeType(orderInfoBo, trialMode, repaySceneEnum, fundSettleFlag);
        } else {// 入账场景
            // 入账阶段优先读取入参，入参为空，则重新判断回灌类型
            rechargeType = getIncomeRechargeType(orderInfoBo, trialMode, repaySceneEnum);
            if (rechargeType != RechargeTypeEnum.NORMAL) {
                // 入账回灌处理
                fundRechargeDeal(orderInfoBo, repaySceneEnum);
            }
            boolean flag = isGray(orderInfoBo, contextV4.getTrialDeducts());
            if (flag) {
                /* 灰度内逻辑：
                 * 1. 判断订单本次还款入账方向 横/纵
                 * 2. 订单全部改成入账全部成分
                 */
                String incomeDirection = getIncomeDirection(orderInfoBo, repaySceneEnum,contextV4.getTrialDeducts());
                orderInfoBo.setIncomeDirection(incomeDirection);
                // 此类资方外部不再传递扣款成分，直接默认入全部
                contextV4.getTrialDeducts().forEach(trialDeductBo -> {
                    trialDeductBo.setTrialComponents(Constants.ALL_COMPONENTS_ENUMS);
                    trialDeductBo.setTrialSubComponents(Constants.ALL_SUB_WARRANTY_COMPONENTS_ENUMS);
                });
            }
        }
        orderInfoBo.getRepayStagePlanList().forEach(e -> e.setRechargeType(rechargeType));
        // 算费策略
        SparklingTrailStrategyEnum strategyEnum = getSparklingTrailStrategyEnum(rechargeType, repayTrialOrderConfigs.getAlgorithmType());
        orderInfoBo.setStrategyEnum(strategyEnum);
        // 提起结清判断
        boolean isEarlySettle = BizFlowEarlySettleFactory.isEarlySettleOrder(orderInfoBo, contextV4.getRepayDate());
        if ((isEarlySettle && RepaySceneEnum.EARLY_SETTLE != repaySceneEnum) || (!isEarlySettle && RepaySceneEnum.EARLY_SETTLE == repaySceneEnum)) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_EARLY_SETTLE_JUDGE_ERR);
        }
        orderInfoBo.setIsEarlySettle(isEarlySettle);
        EarlySettleFeeRuleEnum earlySettleFeeRule = orderInfoBo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();
        // 分期重算标识
        boolean reCalcFlag = isReCalcFlag(orderInfoBo, earlySettleFeeRule);
        orderInfoBo.setRecalculateStagePlan(reCalcFlag);
    }

    /**
     * 纵向入账判断：
     * 同时满足还款场景 & 扣款方式(扣款方式为空则不判断，兼容之前配置)
     *
     * @param orderInfoBo       订单信息
     * @param repaySceneEnum    还款场景
     * @param trialDeducts      扣款信息
     * @return  入账方向
     */
    public String getIncomeDirection(OrderInfoBo orderInfoBo, RepaySceneEnum repaySceneEnum, List<TrialDeductBo> trialDeducts) {
        CustomerIncomeConfig incomeConfig = configs.getIncomeConfig();
        CustomerIncomeConfig.ExtConfig extConfig = incomeConfig.bankExtConfigMap.containsKey(orderInfoBo.getAssetId()) ?
                incomeConfig.bankExtConfigMap.get(orderInfoBo.getAssetId()) : incomeConfig.getLongitudinalIncomeByDeduct();
        // 指定订单纵向入账,用于修数场景-20251217新加
        if(CollectionUtils.isNotEmpty(extConfig.getLongitudinalOrderNoList()) && extConfig.getLongitudinalOrderNoList().contains(orderInfoBo.getOrderNo())){
            return AdjustDimensionEnum.LONGITUDINAL.name();
        }

        String incomeDirection = AdjustDimensionEnum.TRANSVERSE.name();
        // 扣款方式是否满足
        boolean a = CollectionUtils.isEmpty(extConfig.getDeductTypes()) || trialDeducts.stream().anyMatch(trialDeductBo -> extConfig.getDeductTypes().contains(trialDeductBo.getDeductType()));
        // 还款场景是否满足
        boolean b = CollectionUtils.isNotEmpty(extConfig.getLongitudinalScenes()) && extConfig.getLongitudinalScenes().contains(repaySceneEnum);
        if (a & b) {
            incomeDirection = AdjustDimensionEnum.LONGITUDINAL.name();
        }
        return incomeDirection;
    }

    /**
     * 入账增强灰度判断
     * - AMC全部订单
     * - 资金包维度灰度内订单
     *
     * @param orderInfoBo   借据信息
     * @param trialDeducts  本次扣款信息
     * @return 是否灰度内
     */
    public boolean isGray(OrderInfoBo orderInfoBo, List<TrialDeductBo> trialDeducts) {
        if (orderInfoBo.isWhetherAmc()) {
            return true;
        }
        CustomerIncomeConfig incomeConfig = configs.getIncomeConfig();
        // 存在资金包维度配置时，以资金包配置为准
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = incomeConfig.getBankExtConfigMap();
        if (bankExtConfigMap != null && bankExtConfigMap.containsKey(orderInfoBo.getAssetId())) {
            CustomerIncomeConfig.ExtConfig extConfig = bankExtConfigMap.get(orderInfoBo.getAssetId());
            if (CollectionUtils.isEmpty(extConfig.getGrayUidList())) {
                return true;
            }
            return extConfig.getGrayUidList().stream().anyMatch(prefix -> orderInfoBo.getUid().startsWith(prefix));
        }
        // 非标流程，基于扣款单判断本次是否纵向入账
        return isGrayFlagLongitudinalIncomeByDeduct(orderInfoBo.getUid(), trialDeducts, incomeConfig);
    }

    private boolean isGrayFlagLongitudinalIncomeByDeduct(String uid, List<TrialDeductBo> trialDeducts, CustomerIncomeConfig incomeConfig) {
        List<TrialDeductBo> fundPriAndFeeDeducts = getTrialDeductBos(trialDeducts, incomeConfig.getIncomeTypeByDeductMap(), CustomerIncomeConfig.IncomeType.FUND_PRINCIPAL_AND_FEE);
        if (CollectionUtils.isEmpty(fundPriAndFeeDeducts)) {
            return false;
        }
        if (configs.getIncomeConfig().getLongitudinalIncomeByDeduct() == null) {
            return false;
        }
        return GrayUtil.prefixGrayByUid(uid, configs.getIncomeConfig().getLongitudinalIncomeByDeduct().getGrayUidList());
    }

    /**
     * 入账阶段优先判断本次是否hold账，未hold账则优先读取入参，入参为空（主要兼容资方批扣回灌，回灌场景正常情况不该为空），则兜底重新判断回灌类型
     *
     * @param orderInfoBo
     * @param trialMode
     * @param repaySceneEnum
     * @return
     */
    private RechargeTypeEnum getIncomeRechargeType(OrderInfoBo orderInfoBo, TrialModeEnum trialMode, RepaySceneEnum repaySceneEnum) {
        if (Constants.FUND_TAG_HOLD.equals(orderInfoBo.getFundTag())) {
            return RechargeTypeEnum.NORMAL;
        }
        RechargeTypeEnum rechargeType =  RechargeTypeEnum.NORMAL;
        // 入账场景回灌类型直接从入参取
        OrderExtInfoByScene orderExtInfoByScene = orderInfoBo.getRepaySceneExtInfoMap() != null ? orderInfoBo.getRepaySceneExtInfoMap().get(repaySceneEnum) : null;
        if (orderExtInfoByScene != null && orderExtInfoByScene.getRechargeTypeEnum() != null) {
            rechargeType = RechargeTypeEnum.valueOf(orderExtInfoByScene.getRechargeTypeEnum());
        }
        return rechargeType;
        // 不应兜底，资方批扣回灌场景需上游传递明确标识
//        // 兜底重新判断
//        if (rechargeType == null) {
//            // 回购和入账先入资都会导致资账结清，单靠算费无法区分
//            boolean incomeRecharge = isIncomeRecharge(repaySceneEnum, trialMode, orderInfoBo,false);
//            if (incomeRecharge) {
//                rechargeType = orderInfoBo.getRepayTrialOrderConfigs().getRechargeType();
//            }
//        }
    }

    /**
     * 试算阶段回灌类型
     * @param orderInfoBo
     * @param trialMode
     * @param repaySceneEnum
     * @param fundSettleFlag
     * @return
     */
    private RechargeTypeEnum getTrialSceneRechargeType(OrderInfoBo orderInfoBo, TrialModeEnum trialMode, RepaySceneEnum repaySceneEnum, Boolean fundSettleFlag) {
        RechargeTypeEnum rechargeType;
        // 入账是否依赖资方回灌
        boolean incomeRecharge = isIncomeRecharge(repaySceneEnum, trialMode, orderInfoBo, fundSettleFlag);
        if (incomeRecharge) {
            rechargeType = orderInfoBo.getRepayTrialOrderConfigs().getRechargeType();
        } else {
            rechargeType = RechargeTypeEnum.NORMAL;
        }
        return rechargeType;
    }

    private void fundRechargeDeal(OrderInfoBo orderInfoBo, RepaySceneEnum repaySceneEnum) {
        // 入账回灌场景必须回灌资方返回计划
        if (CollectionUtils.isEmpty(orderInfoBo.getOrigBankRepayPlans())) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_RECHARGE_INCOME_BANK_PLANS_DROP,
                    LogMonitorBo.builder().bank(orderInfoBo.getBank()).assetId(orderInfoBo.getAssetId()).productCd(orderInfoBo.getProductCd()).build()
            );
        }
        orderInfoBo.setBankRepayPlans(orderInfoBo.getOrigBankRepayPlans());
    }

    public CustomerIncomeConfig.ExtConfig getFundExtConfig(String assetId) {
        CustomerIncomeConfig config = configs.getIncomeConfig();
        Map<String, CustomerIncomeConfig.ExtConfig> bankExtConfigMap = config.getBankExtConfigMap();
        if (bankExtConfigMap != null && bankExtConfigMap.containsKey(assetId)) {
            return bankExtConfigMap.get(assetId);
        }
        return null;
    }

    private List<BankStagePlan> getFundTrialPlans(int repayAmount, OrderInfoBo orderInfoBo) {
        List<BankStagePlan> bankStagePlans;
        if (CollectionUtils.isNotEmpty(orderInfoBo.getOrigBankRepayPlans())) {
            bankStagePlans = orderInfoBo.getOrigBankRepayPlans();
        } else {
            // 调用资方试算
            bankStagePlans = orderInfoEnhanceService.bankPlanEnhance(orderInfoBo, repayAmount);
        }
        return bankStagePlans;
    }

    private boolean isIncomeRecharge(RepaySceneEnum repaySceneEnum, TrialModeEnum trialMode, OrderInfoBo orderInfoBo, Boolean fundSettleFlag) {
        // 是否hold账
        if (Constants.FUND_TAG_HOLD.equals(orderInfoBo.getFundTag())) {
            return false;
        }
        if (TrialModeEnum.SHUHE_TRIAL == trialMode) {
            return false;
        } else if (TrialModeEnum.RECHARGE_TRIAL == trialMode) {
            return true;
        }
        boolean incomeRecharge = ArrayUtils.contains(orderInfoBo.getRepayTrialOrderConfigs().getFundIncomeRechargeScenes(), repaySceneEnum.name());
        if (incomeRecharge) {
            if (fundSettleFlag == null) {
                // 说明此前未查询资金，重新调用判断资账状态
                fundSettleFlag = getFundSettleFlag(orderInfoBo);
            }
            return !fundSettleFlag;
        }
        return false;
    }

    /**
     * 是否需要依赖资方试算
     * - 指定订单不调用资方试算
     * - 待还分期剩余本息和为0，不调资方试算
     * - 资账结清、hold账等场景，不需要依赖资方试算
     * - 外部指定数禾试算，不需要依赖资方试算
     *
     * @param orderInfoBo
     * @param repaySceneEnum
     * @param trialScene
     * @param trialMode
     * @return
     *  改造后只有分润、回购前老新网、老兴业 等全回灌资方需要调用资方试算，此类资方不切新流程，所有除非新接入新资方，目前此方法返回值均为FALSE
     */
    private boolean isFundTrialFlag(OrderInfoBo orderInfoBo, RepaySceneEnum repaySceneEnum, String trialScene, TrialModeEnum trialMode) {
        // 入账场景均不调用试算
        if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
            return false;
        }
        // 特殊订单号跳过资方试算逻辑
        if (isWhitelistBillNo(orderInfoBo.getOrderNo())){
            return false;
        }
        // 待还分期剩余本息和为0，不调资方试算
        int repayPrincipalAndFee = getAllLeftPrinAndFee(orderInfoBo);
        if (repayPrincipalAndFee == 0) {
            return false;
        }
        // 是否hold账
        boolean fundHold = Constants.FUND_TAG_HOLD.equals(orderInfoBo.getFundTag());
        if (fundHold) {
            return false;
        }
        if (TrialModeEnum.SHUHE_TRIAL == trialMode) {
            return false;
        } else if (TrialModeEnum.RECHARGE_TRIAL == trialMode) {
            return true;
        }
        // 需调资方试算场景
        return ArrayUtils.contains(orderInfoBo.getRepayTrialOrderConfigs().getFundTrialScenes(), repaySceneEnum.name());
    }

    private boolean isWhitelistBillNo(String orderNo) {
        CustomerIncomeConfig config = configs.getIncomeConfig();
        return config.getIgnoreFundBillNos().contains(orderNo);
    }

    private static int getAllLeftPrinAndFee(OrderInfoBo orderInfoBo) {
        return orderInfoBo.getRepayStagePlanList().stream().mapToInt(plan -> {
                    int principalAndFee = 0;
                    Map<ComponentsEnum, ComponentAmount> componentAmountMap = plan.getComponentAmountMap();
                    if (componentAmountMap.containsKey(ComponentsEnum.PRINCIPAL)) {
                        principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.PRINCIPAL).getLeftAmount(), 0);
                    }
                    if (componentAmountMap.containsKey(ComponentsEnum.FEE)) {
                        principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.FEE).getLeftAmount(), 0);
                    }
                    return principalAndFee;
                }).sum();
    }

    /**
     * 订单、分期维度还款模式计算、赋值
     * 灵活还款的非逾期还款，均认为是提前结清
     * @see cn.caijiajia.feecalculator.common.constant.RepayTxnModel 订单维度
     * @see cn.caijiajia.feecalculator.common.constant.RepaySceneEnum 分期维度
     *
     * @param orderBo
     * @param repayDate
     */
    public static void buildRepayTxnModel(OrderInfoBo orderBo, Date repayDate) {
        // 还款模式计算
        RepayTxnModel.RepayPeriod repayPeriod = calcRepayPeriod(orderBo.getRepayStagePlanList(), orderBo.getOriginalStagePlanList(), repayDate);
        RepayTxnModel.RepayCount repayCount = calcRepayCount(orderBo.getRepayStagePlanList(), orderBo.getOriginalStagePlanList());
        // 存在提前结清手续费
        boolean existPreFee = isExistPreFee(orderBo.getRepayStagePlanList());
        if (existPreFee) {
            // 正常还款不会存在提前结清手续费，若存在说明进行过还款冲销（目前还款冲销时不会将应还金额还原，是否合理？）。对此场景，特殊处理，不再按结清处理不重新进行试算
            repayPeriod = RepayTxnModel.OVERDUE_PERIODS.contains(repayPeriod) ? repayPeriod : RepayTxnModel.RepayPeriod.REPAY_DAY;
            repayCount = !RepayTxnModel.RepayCount.SETTLE.equals(repayCount) ? repayCount :
                    orderBo.getRepayStagePlanList().size() > 1 ? RepayTxnModel.RepayCount.MULTI : RepayTxnModel.RepayCount.SINGLE;
        }
        orderBo.setRepayPeriod(repayPeriod);
        orderBo.setRepayCount(repayCount);

        RepayTxnModel repayTxnModel = RepayTxnModel.transferTxnModel(repayPeriod, repayCount, RepayTxnModel.RepayResult.FULL);
        // 试算前先默认赋值成全部还清，待试算后再计算精确结果
        orderBo.setRepayTxnModel(repayTxnModel);
    }

    /**
     *
     * @param stagePlanInfoBos 分期列表
     * @return 是否存在提前结清手续费
     */
    private static boolean isExistPreFee(List<StagePlanInfoBo> stagePlanInfoBos) {
        return stagePlanInfoBos.stream().anyMatch(stagePlanInfoBo ->
                stagePlanInfoBo.getComponentAmountMap().containsKey(ComponentsEnum.EARLY_SETTLE_FEE) && IntegerUtil.compare(stagePlanInfoBo.getComponentAmountMap().get(ComponentsEnum.EARLY_SETTLE_FEE).getLeftAmount(), 0) == 1);
    }

    /**
     * 分期还款模式计算
     *
     * @param repayStagePlans
     * @param originalStagePlanList
     * @param totalStage
     * @param repayDate
     *
     * 逾期还款
     * 提前结清
     * 到期日还款
     * 提前还款
     * 未来期还款
     */
    public static void calcPlanRepayScene(List<StagePlanInfoBo> repayStagePlans, List<StagePlanInfoBo> originalStagePlanList, int totalStage, Date repayDate) {
        // 逾期分期
        List<StagePlanInfoBo> overdueStagePlans = repayStagePlans.stream().filter(stagePlanInfoBo -> stagePlanInfoBo.getRepaymentDate().before(repayDate)).collect(Collectors.toList());
        overdueStagePlans.forEach(e-> e.setRepayScene(RepaySceneEnum.OVERDUE_REPAY));
        // 未逾期分期
        List<StagePlanInfoBo> unOverdueStagePlans = repayStagePlans.stream().filter(stagePlanInfoBo -> !stagePlanInfoBo.getRepaymentDate().before(repayDate)).collect(Collectors.toList());
        boolean existPreFee = isExistPreFee(unOverdueStagePlans);
        if (existPreFee) {// 非逾期且存在提前结清手续费(说明发生过还款冲销)时特殊处理，repayScene设为DUE_REPAY（到期还款），且不再重新试算
            unOverdueStagePlans.forEach(e-> e.setRepayScene(RepaySceneEnum.DUE_REPAY));
            return;
        }
        boolean isEarlySettle = BizFlowEarlySettleFactory.isEarlySettleOrder(unOverdueStagePlans, originalStagePlanList, totalStage, repayDate);
        if (isEarlySettle) {
            unOverdueStagePlans.forEach(e-> e.setRepayScene(RepaySceneEnum.EARLY_SETTLE));
            return;
        }
        // 非提前结清
        // 当期分期
        StagePlanInfoBo thisStagePlan = unOverdueStagePlans.stream().filter(stagePlanInfoBo -> stagePlanInfoBo.getRepaymentDate().equals(repayDate)).findFirst().orElse(null);
        if (thisStagePlan != null) {
            thisStagePlan.setRepayScene(RepaySceneEnum.DUE_REPAY);
        }
        // 提前还款分期
        List<StagePlanInfoBo> earlyStagePlans = unOverdueStagePlans.stream()
                .filter(e-> e.getRepaymentDate().after(repayDate))
                .sorted(Comparator.comparing(StagePlanInfoBo::getStageNo)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(earlyStagePlans)) {
            // 提前还款分期的前一期
            StagePlanInfoBo prePlan = originalStagePlanList.stream().filter(e -> e.getStageNo().equals(earlyStagePlans.get(0).getStageNo() - 1)).findFirst().orElse(null);
            // 还款首期是否为未来期还款
            boolean firstEarlyPlan = prePlan != null && !prePlan.getRepaymentDate().before(repayDate);
            for (int i = 0; i < earlyStagePlans.size(); i++) {
                RepaySceneEnum repayScene;
                if (!firstEarlyPlan && i == 0) {
                    repayScene = RepaySceneEnum.EARLY_REPAY;
                } else {
                    repayScene = RepaySceneEnum.AFTER_EARLY_REPAY;
                }
                earlyStagePlans.get(i).setRepayScene(repayScene);
            }
        }
    }

    /**
     * 订单维度还款模式计算、赋值
     *
     * @param origOrderBos  原始对象
     * @param repayDate     还款日
     * @param trialModeEnum 还款模式
     */
    public void buildRepayModuleAndScene(List<OrderInfoBo> origOrderBos, Date repayDate, TrialModeEnum trialModeEnum) {
        origOrderBos.forEach(orderInfoBo -> {
            // 试算阶段原始还款模式
            RepayTxnModel origRepayTxnModel = orderInfoBo.getRepayTrialOrderConfigs() != null ? orderInfoBo.getRepayTrialOrderConfigs().getRepayTxnModel() : null;
            // 订单总还款模式赋值
            OrderInfoService.buildRepayTxnModel(orderInfoBo, repayDate);
            // 记录提交阶段还款模式，防止因灰度变更导致还款流程发生变化
            orderInfoBo.getRepayTrialOrderConfigs().setRepayTxnModel(orderInfoBo.getRepayTxnModel());
            if (origRepayTxnModel != null && origRepayTxnModel != orderInfoBo.getRepayTxnModel()) {
                log.info("前后还款模式发生变更，试算阶段：{}，入账阶段:{}", origRepayTxnModel, orderInfoBo.getRepayTxnModel());
            }
            // 分期还款场景赋值
            OrderInfoService.calcPlanRepayScene(orderInfoBo.getRepayStagePlanList(), orderInfoBo.getOriginalStagePlanList(), orderInfoBo.getTotalStage(), repayDate);

            // 全回灌资方特殊处理及校验
            allRechargeSceneDeal(trialModeEnum, orderInfoBo);
        });
    }

    private void allRechargeSceneDeal(TrialModeEnum trialModeEnum, OrderInfoBo orderInfoBo) {
        if (RechargeTypeEnum.ALL_RECHARGE == orderInfoBo.getRepayTrialOrderConfigs().getRechargeType()) {
            Set<RepaySceneEnum> repaySceneEnumSet = orderInfoBo.getRepayStagePlanList().stream().map(StagePlanInfoBo::getRepayScene).collect(Collectors.toSet());
            if (repaySceneEnumSet.size() > 1) {
                // 全回灌资方批扣回灌链路，repayScene特殊处理
                if (TrialModeEnum.RECHARGE_TRIAL == trialModeEnum) {
                    RepaySceneEnum repaySceneEnum = orderInfoBo.getRepayStagePlanList().stream().
                            max(Comparator.comparing(StagePlanInfoBo::getStageNo)).orElse(new StagePlanInfoBo()).getRepayScene();
                    orderInfoBo.getRepayStagePlanList().forEach(e -> e.setRepayScene(repaySceneEnum));
                    logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_ALL_RECHARGE_FUND_DEDUCT_MULTI_SCENE, String.format("资方批扣回灌存在多种还款场景：%s", repaySceneEnumSet));
                } else {
                    logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_ALL_RECHARGE_MULTI_SCENE);
                }
            }
        }
    }

    /**
     * 将订单信息按还款模式分组
     *
     * @param origOrderBos
     * @param repayDate
     * @param trialModeEnum
     * @return
     */
    public Map<RepaySceneEnum, List<OrderInfoBo>> getRepayOrderInfoByScene(List<OrderInfoBo> origOrderBos, Date repayDate, TrialModeEnum trialModeEnum) {
        // 订单维度还款模式计算、赋值
        buildRepayModuleAndScene(origOrderBos, repayDate, trialModeEnum);

        // 分组
        Map<String, OrderInfoBo> orderInfoBoMap = origOrderBos.stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));
        // 按分期还款场景分组
        List<StagePlanInfoBo> allRepayPlans = origOrderBos.stream().flatMap(orderInfoBo ->
                        orderInfoBo.getRepayStagePlanList().stream()
                ).collect(Collectors.toList());
        Map<RepaySceneEnum, List<StagePlanInfoBo>> allRepayPlanByRepayScene = allRepayPlans.stream().collect(Collectors.groupingBy(StagePlanInfoBo::getRepayScene));

        return allRepayPlanByRepayScene
                .entrySet().stream().collect(
                        Collectors.toMap(Map.Entry::getKey, repayPlansByScene -> transferOrderInfo(repayPlansByScene.getValue(), orderInfoBoMap)));
    }

    /**
     * 将按还款模式分组后的订单信息重新组合
     *
     * @param orderInfoMapByScene
     * @return
     */
    public List<OrderInfoBo> transferOrderInfoList(Map<RepaySceneEnum, List<OrderInfoBo>> orderInfoMapByScene) {
        List<OrderInfoBo> allOrderInfos = Lists.newArrayList();
        List<OrderInfoBo> orderByScene = orderInfoMapByScene.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        for (OrderInfoBo orderInfo : orderByScene) {
            OrderInfoBo existOrder = allOrderInfos.stream().filter(orderBo -> orderBo.getOrderNo().equals(orderInfo.getOrderNo())).findFirst().orElse(null);
            if (existOrder == null) {
                allOrderInfos.add(orderInfo);
            } else {
                existOrder.getRepayStagePlanList().addAll(orderInfo.getRepayStagePlanList());
            }
        }
        return allOrderInfos;
    }

    private static List<OrderInfoBo> transferOrderInfo(List<StagePlanInfoBo> stagePlanInfoBos, Map<String, OrderInfoBo> orderInfoBoMap) {
        Map<String, List<StagePlanInfoBo>> repayPlansByOrder =
                stagePlanInfoBos.stream().collect(Collectors.groupingBy(StagePlanInfoBo::getOrderNo));
        return repayPlansByOrder.entrySet().stream().map(entry -> {
            OrderInfoBo orderInfoBo = orderInfoBoMap.get(entry.getKey());
            // 不同还款模式新建订单对象，但使用同一套原始值
            OrderInfoBo thisOrder = BeanCopyUtil.depthCopy(orderInfoBo, OrderInfoBo.class);
            thisOrder.setRepayStagePlanList(entry.getValue());
            thisOrder.setOriginalStagePlanList(orderInfoBo.getOriginalStagePlanList());// 保证使用同一套原始值
            return thisOrder;
        }).collect(Collectors.toList());
    }

    /**
     * 本次还款提交总订单明细数据
     *
     * @param repaymentOrderV3s
     * @param repayTrialConfigsMap
     * @return
     */
    public List<OrderInfoBo> getOrigRepayOrderInfo(List<RepaymentOrderV3> repaymentOrderV3s, JSONObject repayTrialConfigsMap) {
        List<OrderInfoBo> orderBos = copyInputRepayOrder(repaymentOrderV3s, repayTrialConfigsMap);
        List<String> orderNos = orderBos.stream().map(OrderInfoBo::getOrderNo).collect(Collectors.toList());
        //查询订单信息
        Map<String, LoanInfoNewItemFeignV2> orderInfoMap = loanCoreProxy.queryClsLoanMapByBillNos(orderNos);
        orderBos.forEach(orderInfoBo -> {
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = orderInfoMap.get(orderInfoBo.getOrderNo());
            // 订单基本信息补充
            buildOrderInfo(orderInfoBo, loanInfoNewItemFeignV2);
        });
        // 过滤空分期订单
        orderBos = orderBos.stream().filter(orderInfoBo -> CollectionUtils.isNotEmpty(orderInfoBo.getRepayStagePlanList())).collect(Collectors.toList());
        CjjClientPreconditions.notEmpty(orderBos, ErrorCode.ERR_REPAY_NOT_TERM);
        return orderBos;
    }

    private static List<OrderInfoBo> copyInputRepayOrder(List<RepaymentOrderV3> repaymentOrderV3s, JSONObject repayTrialConfigsMap) {
        List<OrderInfoBo> orderBos = BeanCopyUtil.listDepthCopy(repaymentOrderV3s, OrderInfoBo.class);
        orderBos.forEach(orderInfoBo -> {
            orderInfoBo.setOrigBankRepayPlans(orderInfoBo.getBankRepayPlans());
            // 入参传入bankRepayPlans先置空，后续入账逻辑再赋值
            orderInfoBo.setBankRepayPlans(null);
            if (repayTrialConfigsMap != null) {
                OrderConfigsBo orderConfigsBo = repayTrialConfigsMap.getObject(orderInfoBo.getOrderNo(), OrderConfigsBo.class);
                orderInfoBo.setRepayTrialOrderConfigs(orderConfigsBo);
            }
        });
        return orderBos;
    }
}
