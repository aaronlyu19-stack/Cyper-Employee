package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.StagePlanComponentType;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.order.SyncLoanStageService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler.REDIS_KEY;

/**
 * 轻资产需要查询资方最新的还款计划，来展示在页面上
 * 通用逻辑，可以配置SupportBank(supportBanks = {BankEnum.PSBCXJ,...})
 *
 * @author huanghonggui
 * @date 2024/10/22
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.PSBCXJ, supportBanks = {BankEnum.QHJT, BankEnum.TCQZC, BankEnum.BILIBAO, BankEnum.PPDAIFUND,BankEnum.FENQILEFUND,
        BankEnum.WLSKFUND, BankEnum.HBXJBANK, BankEnum.SMYFUND,BankEnum.DUXIAOMAN,BankEnum.JDGOLDBAR,BankEnum.CREDITFLY,BankEnum.YQGFUND, BankEnum.SGFQ,BankEnum.JRFUND,BankEnum.ORANGEFUND,
        BankEnum.XYFUND, BankEnum.XYFUNDV2, BankEnum.XHQB, BankEnum.YXHFUND,BankEnum.QMQB,BankEnum.HXHFUND,BankEnum.ORANGEFUNDJJFF,BankEnum.BRQXL,BankEnum.BRFUND,BankEnum.HAOFENQI,BankEnum.HLFUND,BankEnum.YINGXIAOHUA,
        BankEnum.HAIERGXJ,BankEnum.XHYFUND,BankEnum.GOMEFUND,BankEnum.ZHONGANDAI,BankEnum.XIAOHUIFU,BankEnum.LXJFUND,BankEnum.SMYFUNDV2,BankEnum.YIZHIFU})
public class CommonOrderQueryService implements IOrderQueryService {
    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SyncLoanStageService syncLoanStageService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;

    @Autowired
    private RedisSerivce redisSerivce;

    @Resource
    private CreditInfoService creditInfoService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    private static final String THIRD_PAYING = "THIRD_PAYING";

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 获取订单信息
     *
     * @param getStageOrderReq 请求参数
     * @return 订单Bo对象
     */
    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx getStageOrderReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(getStageOrderReq.getOrderNo());
        if (null == stageOrder || FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.GET_STAGE_ORDER_OFFLINE_FUND, getStageOrderReq.getBank(), configs.getFunGrayConfig())) {
            return null;
        }
        // 防超防逻辑
        if (overLoan(getStageOrderReq, stageOrder)) {
            return buildOverLoanBankStageOrderBo(stageOrder);
        }

        try {
            return buildBankStageOrderBo(stageOrder);
        } catch (Exception e) {
            // 查询网关报文降级配置
            if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.LIGHT_ASSET_GET_STAGE_ORDER_DOWN_STRATEGY, getStageOrderReq.getBank(), configs.getFunGrayConfig())) {
                log.warn("获取订单信息异常，熔断降级！{}", getStageOrderReq.getOrderNo());
                return orderQueryService.getStageOrder(getStageOrderReq);
            }
            throw e;
        }
    }

    /**
     * 创建超放订单bo
     *
     * @param stageOrder 订单对象
     * @return 订单Bo
     */
    public BankStageOrderBo buildOverLoanBankStageOrderBo(StageOrder stageOrder) {
        //这里仅用于内部系统防超放逻辑，不展示客户端
        Integer remainingPrincipal = 0;
        List<BankStagePlanBo> stagePlans = getOverLoanStagePlanBo(stageOrder.getStageOrderNo());
        for (BankStagePlanBo stagePlan : stagePlans) {
            if (StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getHbStatus())) {
                remainingPrincipal += stagePlan.getPrincipal();
            }
        }
        //提前还款手续费 = 剩余本金 * 2% ，单笔100元封顶
        Integer earlySettleFee = new BigDecimal(remainingPrincipal)
                .multiply(new BigDecimal("0.02"))
                .setScale(0, BigDecimal.ROUND_HALF_UP)
                .intValue();
        return BankStageOrderBo.builder()
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .accountNo(stageOrder.getAccountNo())
                .bankStatus(stageOrder.getFundStatus())
                .businessType(stageOrder.getBizType())
                .hbStatus(stageOrder.getHbStatus())
                .createdAt(stageOrder.getCreatedAt())
                .orderNo(stageOrder.getStageOrderNo())
                .amount(stageOrder.getAmount())
                .totalStage(stageOrder.getTotalStage())
                .principal(stageOrder.getAmount())
                .bank(stageOrder.getFund())
                .stagePlans(stagePlans)
                .earlySettleFee(earlySettleFee)
                .assetId(stageOrder.getAssetId())
                .bizDate(stageOrder.getBizDate())
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .build();
    }

    /**
     * 获取超放还款计划Bo
     *
     * @param stageOrderNo 订单号
     * @return 还款计划列表
     */
    private List<BankStagePlanBo> getOverLoanStagePlanBo(String stageOrderNo) {
        //查询订单还款相关的transLog数据，后面组装装分期列表信息，订单维度一次性数据库取数
        List<TransLog> transLogList = getRepayTransLogList(stageOrderNo);
        //获取超放还款计划
        List<StagePlan> stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrderNo);
        List<Integer> stageNoLists = getRepayingStageList(transLogList);
        List<BankStagePlanBo> bankStageOrderBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            for (StagePlan stagePlan : stagePlans) {
                List<BankStagePlanBo.BalanceItem> components = buildDefaultsBalanceItem();
                List<BankStagePlanBo.BalanceItem> oweComponents = buildDefaultsBalanceItem();
                List<BankStagePlanBo.BalanceItem> realComponents = buildDefaultsBalanceItem();
                try {
                    if (StringUtils.isNotBlank(stagePlan.getExtraParam())) {
                        JSONObject jsonObject = JSONObject.parseObject(stagePlan.getExtraParam());
                        realComponents = jsonObject.containsKey("realComponents") ?
                                jsonObject.getJSONArray("realComponents").toJavaList(BankStagePlanBo.BalanceItem.class) : buildDefaultsBalanceItem();

                        components = StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? realComponents : jsonObject.containsKey("components") ?
                                jsonObject.getJSONArray("components").toJavaList(BankStagePlanBo.BalanceItem.class) : buildDefaultsBalanceItem();

                        oweComponents = jsonObject.containsKey("oweComponents") ?
                                jsonObject.getJSONArray("oweComponents").toJavaList(BankStagePlanBo.BalanceItem.class) : buildOweBalanceItem(components, realComponents);
                    }
                } catch (Exception e) {
                    log.warn("本地还款计划扩展字段转换异常:{}", stageOrderNo, e);
                }
                Integer interest = (null == stagePlan.getInterest()) ? 0 : stagePlan.getInterest();
                Integer fee = (null == stagePlan.getFee()) ? 0 : stagePlan.getFee();
                String deductStatus = StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus()) ? null : getDeductStatus(stagePlan, transLogList);

                bankStageOrderBos.add(BankStagePlanBo.builder()
                        .createdAt(stagePlan.getCreatedAt())
                        .interest(interest + fee)
                        .principal(stagePlan.getPrincipal())
                        .repayDate(stagePlan.getRepayDate())
                        .stageNo(stagePlan.getStageNo())
                        .hbStatus(stageNoLists.contains(stagePlan.getStageNo()) &&
                                !StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus()) ?
                                THIRD_PAYING : stagePlan.getHbStatus())
                        .stageOrderNo(stagePlan.getStageOrderNo())
                        .stagePlanNo(stagePlan.getStagePlanNo())
                        .totalAmount(stagePlan.getTotalAmount())
                        .totalStage(stagePlan.getTotalStage())
                        .realRepayDate(stagePlan.getHbRepaidTime() == null ?
                                (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getHbStatus()) ?
                                        stagePlan.getRepayDate() : null) : stagePlan.getHbRepaidTime())
                        .components(components)
                        .oweComponents(oweComponents)
                        .realComponents(realComponents)
                        .fundStatus(stagePlan.getFundStatus())
                        .deductStatus(deductStatus)
                        .build());
            }
        }
        return bankStageOrderBos;
    }

    /**
     * 构造剩余未还成分，用应还 - 实还，可能会产生负数也可能正好为0
     *
     * @param components     应还成分
     * @param realComponents 已还成分
     * @return 成分列表
     */
    private List<BankStagePlanBo.BalanceItem> buildOweBalanceItem(List<BankStagePlanBo.BalanceItem> components, List<BankStagePlanBo.BalanceItem> realComponents) {
        List<BankStagePlanBo.BalanceItem> oweComponents = Lists.newArrayList();
        components.forEach(componentItem -> {
            realComponents.forEach(realComponentItem -> {
                if (componentItem.getType().equals(realComponentItem.getType())) {
                    oweComponents.add(BankStagePlanBo.BalanceItem.builder()
                            .type(realComponentItem.getType())
                            .amount(componentItem.getAmount() - realComponentItem.getAmount())
                            .build());
                }
            });
        });
        return oweComponents;
    }

    /**
     * 构建默认的还款成分项
     *
     * @return 成分列表
     */
    private List<BankStagePlanBo.BalanceItem> buildDefaultsBalanceItem() {
        return Lists.newArrayList(BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.PRINCIPAL.name())
                        .amount(BigDecimal.ZERO.intValue())
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.FEE.name())
                        .amount(BigDecimal.ZERO.intValue())
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.WARRANTY_FEE.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.INTEREST.name())
                        .amount(BigDecimal.ZERO.intValue())
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.COMPOUND_INTEREST.name())
                        .amount(0)
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(cn.caijiajia.productconfig.common.constant.ComponentsEnum.EARLY_SETTLE_FEE.name())
                        .amount(BigDecimal.ZERO.intValue())
                        .build(),
                BankStagePlanBo.BalanceItem.builder()
                        .type(ComponentsEnum.AMOUNT.name())
                        .amount(BigDecimal.ZERO.intValue())
                        .build());
    }

    /**
     * 放超放逻辑判断
     *
     * @param getStageOrderReq 订单请求req
     * @param stageOrder       订单
     * @return boolean
     */
    public Boolean overLoan(GetStageOrderReq getStageOrderReq, StageOrder stageOrder) {
        Boolean isOverLoan = false;
        if (getStageOrderReq.getQueryBank() != null && !getStageOrderReq.getQueryBank()) {
            isOverLoan = true;
        }
        if (StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus()) ||
                StageOrderStatus.UNKNOWN.toString().equals(stageOrder.getHbStatus()) ||
                StageOrderStatus.CREATED.toString().equals(stageOrder.getHbStatus())) {
            isOverLoan = true;
        }
        return isOverLoan;
    }

    /**
     * 获取资方的还款计划
     *
     * @param stageOrder 订单信息
     * @return BankStageOrderBo
     */
    public BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder) {
        RepayPlanStoreResult repayPlanStoreResult = getRepayPlanStoreResult(stageOrder);
        syncLoanStage(stageOrder, true);
        return buildBankStageOrderBo(stageOrder, repayPlanStoreResult);
    }

    public void syncBankStageOrderBo(StageOrder stageOrder) {
        syncLoanStageService.syncLoanStage(stageOrder, true);
    }

    /**
     * 获取资方的还款计划
     *
     * @param stageOrder 订单信息
     * @return BankStageOrderBo
     */
    public RepayPlanStoreResult getRepayPlanStoreResult(StageOrder stageOrder) {
        try {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
            JSONObject dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.TOTAL_STAGE, stageOrder.getTotalStage());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());
            String bankAccountNo = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, bankAccountNo);
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, stageOrder.getLoanReceiptNo());
            String creditNo = creditInfo == null ? null : creditInfo.getCreditNo();
            reqJson.put(GwParamKeyConstant.CREDIT_NO, creditNo);
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if ((repayPlanStoreResult != null && repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())
                    && repayPlanStoreResult.getPlans().size() == stageOrder.getTotalStage())
                    || (configs.getCodeList().containsKey(stageOrder.getFund())
                    && configs.getCodeList().getJSONArray(stageOrder.getFund()).contains(repayPlanStoreResult != null ? repayPlanStoreResult.getRetCode() : ""))) {
                try {
                    //新增newLateFee字段处理，上游使用newLateFee(罚息+滞纳金)
                    Optional.ofNullable(repayPlanStoreResult).map(RepayPlanStoreResult::getPlans).ifPresent(this::handleNewLateFee);
                } catch (Exception ex) {
                    log.error("handleNewLateFee error,bank={}, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), ex);
                }
                return repayPlanStoreResult;
            }
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), JSONObject.toJSONString(repayPlanStoreResult));
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    /**
     * 处理新罚息数据字段
     *
     * @param repayPlanList 还款计划列表
     */
    private void handleNewLateFee(List<RepayPlanStoreResult.RepayPlan> repayPlanList) {
        //应还成分
        repayPlanList.forEach(plan -> calcNewLateFee(plan.getComponents()));
        //已还成分
        repayPlanList.forEach(plan -> calcNewLateFee(plan.getRealComponents()));
        //待还成分
        repayPlanList.forEach(plan -> calcNewLateFee(plan.getOweComponents()));
    }

    /**
     * 新字段计算（new_late_fee: 罚息+滞纳金）
     *
     * @param components 还款成分
     */
    private void calcNewLateFee(List<BankStagePlanBo.BalanceItem> components) {
        if (CollectionUtils.isEmpty(components)) {
            return;
        }
        //罚息+滞纳金
        int newLateFee = components.stream()
                .filter(component -> StagePlanComponentType.INTEREST.name().equals(component.getType()) || StagePlanComponentType.LATE_FEE.name().equals(component.getType()))
                .mapToInt(BankStagePlanBo.BalanceItem::getAmount)
                .sum();
        components.add(BankStagePlanBo.BalanceItem.builder().type(StagePlanComponentType.NEW_LATE_FEE.name()).amount(newLateFee).build());
    }


    /**
     * 构建资方订单bo对象
     *
     * @param stageOrder           订单
     * @param repayPlanStoreResult 还款计划
     * @return 资方订单bo
     */
    protected BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder, RepayPlanStoreResult repayPlanStoreResult) {
        JSONArray codeLists = configs.getCodeList().getJSONArray(stageOrder.getFund());
        if (codeLists != null && codeLists.contains(repayPlanStoreResult.getRetCode())) {
            return orderQueryService.buildBankStageOrderBo(stageOrder);
        }
        boolean settleUpFlag = false;
        if (repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
            settleUpFlag = true;
        }
        List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        fundPlans.sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));
        return BankStageOrderBo.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .accountNo(stageOrder.getAccountNo())
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .lendCardNo(stageOrder.getLendCardNo())
                .bankStatus(settleUpFlag ? StagePlanStatusEnum.PAY_OFF.toString() : stageOrder.getFundStatus())
                .earlySettleFee(0) //提前结清手续费
                .amount(getTrialAmount(fundPlans, stageOrder))
                .principal(stageOrder.getAmount()) //应还款总本金
                .hbStatus(settleUpFlag ? StagePlanStatusEnum.PAY_OFF.toString() : stageOrder.getFundStatus())
                .totalStage(stageOrder.getTotalStage()) //总期数
                .createdAt(stageOrder.getCreatedAt()) //订单创建时间
                .stagePlans(buildBankStagePlanBos(localPlans, fundPlans, stageOrder)) //还呗展示的还款计划
                .businessType(stageOrder.getBizType())
                .assetId(stageOrder.getAssetId())
                .bizDate(stageOrder.getBizDate())
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .build();
    }

    /**
     * 获取提前结清应还款金额
     *
     * @param fundPlans  还款计划
     * @param stageOrder 订单
     * @return 应还款金额
     */
    private Integer getTrialAmount(List<RepayPlanStoreResult.RepayPlan> fundPlans, StageOrder stageOrder) {
        IRepayTrialService concreteService = repayTrialCustomFactory.findConcreteService(stageOrder.getFund());
        return Optional.ofNullable(concreteService).map(service -> service.getRepayTrial(stageOrder, fundPlans))
                .orElseGet(() -> fundPlans.stream().filter(fundPlan -> BankPlanStatusEnum.PAY_OFF != fundPlan.getCurrentStatus())
                        .mapToInt(RepayPlanStoreResult.RepayPlan::getRemainAmount).sum());
    }

    /**
     * 同步还款信息业务流流
     *
     * @param stageOrder           订单
     * @param flag                 是否设置缓存
     */
    public void syncLoanStage(StageOrder stageOrder, boolean flag) {
        String redisKey = String.format(REDIS_KEY, stageOrder.getFund(), BizSupportEnum.SYNC_LOAN.toString(), stageOrder.getStageOrderNo());
        if (flag) {
            if (!redisSerivce.cacheContain(redisKey)) {
                syncLoanStageService.syncLoanStage(stageOrder, false);
                redisSerivce.setCache(redisKey, stageOrder);
            }
        } else {
            syncLoanStageService.syncLoanStage(stageOrder, true);
        }
    }

    /**
     * 构建资方还款计划Bo列表
     *
     * @param localPlans 本地计划
     * @param fundPlans  资方计划
     * @param stageOrder 订单
     * @return 列表
     */
    protected List<BankStagePlanBo> buildBankStagePlanBos(List<StagePlan> localPlans, List<RepayPlanStoreResult.RepayPlan> fundPlans, StageOrder stageOrder) {
        if (CollectionUtils.isNotEmpty(localPlans)) {
            localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
        }
        // 组装还款计划列表（还呗用于展示）
        List<BankStagePlanBo> bankStagePlanBos = new ArrayList<>();

        //查询订单还款相关的transLog数据，后面组装装分期列表信息，订单维度一次性数据库取数
        List<TransLog> transLogList = getRepayTransLogList(stageOrder.getStageOrderNo());

        for (int i = 0; i < fundPlans.size(); i++) {
            bankStagePlanBos.add(buildBankStagePlanBo(localPlans, fundPlans, i, stageOrder, transLogList));
        }
        return bankStagePlanBos;
    }

    /**
     * 获取订单还款相关的transLog列表
     *
     * @param stageOrderNo 订单号
     * @return transLog列表
     */
    private List<TransLog> getRepayTransLogList(String stageOrderNo){
        return transLogService.selectTransLogListByOrderNoAndTransType(stageOrderNo, TransType.REPAY.toString());
    }

    /**
     * 构建资方还款计划Bo
     *
     * @param stagePlans   还款计划
     * @param fundPlans    资方计划
     * @param stageIndex   期次列表索引
     * @param stageOrder   订单
     * @param repayTransLogList 还款交易列表
     * @return 还款计划Bo对象
     */
    protected BankStagePlanBo buildBankStagePlanBo(List<StagePlan> stagePlans, List<RepayPlanStoreResult.RepayPlan> fundPlans,
                                                   int stageIndex, StageOrder stageOrder, List<TransLog> repayTransLogList) {
        Integer repayStatus;
        RepayPlanStoreResult.RepayPlan repayPlan = fundPlans.get(stageIndex);
        StagePlan localPlan = stagePlans.get(stageIndex);
        // 获取当期计划状态
        repayStatus = getRepayStatus(repayPlan);

        //逾期天数计算
        Integer exceedDays = repayPlan.getCurrentStatus() == BankPlanStatusEnum.OVERDUE
                ? (int) (DateUtils.betweenDays(new Date(), localPlan.getRepayDate())) : 0;

        //获取还款中的期数
        List<Integer> stageNoLists = getRepayingStageList(repayTransLogList);

        Integer principal = repayPlan.getPrincipal();
        Integer interest = repayPlan.getInterest();
        Integer totalAmount = getTotalAmount(stagePlans, fundPlans, stageIndex);
        Integer damageFee = repayPlan.getDamageFee();

        // 判断是否有已还的成分，有已还的成分，下面用剩余未还的成分
        boolean haveRealComponents = CollectionUtils.isNotEmpty(repayPlan.getRealComponents()) && repayPlan.getRealComponents().stream().anyMatch(realCom -> realCom.getAmount() > 0);

        if (repayStatus != 4 && haveRealComponents && configs.getBankAssetidList().containsKey("getStageOrder-OweComponents")
                && configs.getBankAssetidList().get("getStageOrder-OweComponents").contains(stageOrder.getFund())
                && CollectionUtils.isNotEmpty(repayPlan.getOweComponents())) {
            for (BankStagePlanBo.BalanceItem oweComponent : repayPlan.getOweComponents()) {
                String type = oweComponent.getType();
                switch (type) {
                    case "PRINCIPAL":// 未还本金
                        principal = oweComponent.getAmount();
                        break;
                    case "FEE":// 未还利息
                        interest = oweComponent.getAmount();
                        break;
                    case "INTEREST":// 未还罚息
                        damageFee = oweComponent.getAmount();
                        break;
                    case "AMOUNT":// 未还总额
                        totalAmount = oweComponent.getAmount();
                        break;
                    default:
                        break;
                }
            }
        }

        //获取分期的还款状态
        String deductStatus = repayStatus == 4 ? null : getDeductStatus(localPlan, repayTransLogList);

        return BankStagePlanBo.builder()
                .id(localPlan.getId())
                .repayStatusEnum(repayStatus)
                .stageOrderNo(localPlan.getStageOrderNo())
                .stagePlanNo(localPlan.getStagePlanNo())
                .stageNo(localPlan.getStageNo())
                .totalStage(localPlan.getTotalStage())
                .repayDate(repayPlan.getRepayDate())
                .principal(principal)
                .interest(interest)
                .totalAmount(totalAmount)
                .hbStatus(getRepayPlanHbStatus(repayStatus, repayPlan, localPlan, stageNoLists, stageOrder))
                .fundStatus(repayPlan.getCurrentStatus().name())
                .realRepayDate(localPlan.getHbRepaidTime() != null ? localPlan.getHbRepaidTime() : (repayStatus == 4 ? localPlan.getRepayDate() : null))
                .createdAt(localPlan.getCreatedAt())
                .exceedDays(exceedDays)
                .damageFee(damageFee)
                .components(CollectionUtils.isNotEmpty(repayPlan.getComponents()) ? repayPlan.getComponents() : null)
                .realComponents(CollectionUtils.isNotEmpty(repayPlan.getRealComponents()) ? repayPlan.getRealComponents() : null)
                .oweComponents(CollectionUtils.isNotEmpty(repayPlan.getOweComponents()) ? repayPlan.getOweComponents() : null)
                .deductStatus(deductStatus)
                .build();

    }

    /**
     * 获取还款状态
     * @param repayPlan  repayPlan数据
     * @return 还款状态
     */
    private Integer getRepayStatus(RepayPlanStoreResult.RepayPlan repayPlan){
        int repayStatus;
        // 当期的贷款状态，1代表未还，2代表逾期,3代表部分还款，4代表结清
        switch (repayPlan.getCurrentStatus()) {
            case OVERDUE:
                repayStatus = 2;
                break;
            case PART_REPAY:
                repayStatus = 3;
                break;
            case PAY_OFF:
                repayStatus = 4;
                break;
            default:
                repayStatus = 1;
                break;
        }
        return repayStatus;
    }

    /**
     * todo 待删除
     * 获取还款状态
     *
     * @param localPlan 还款计划
     * @return 还款状态
     */
    @Deprecated
    private String getDeductStatus(StagePlan localPlan) {

        try {
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(localPlan.getStageOrderNo(), localPlan.getStageNo(), TransType.REPAY.name());
            if (transLog != null && TransResultStatus.UNKNOWN.name().equals(transLog.getResult())) {
                return TransResultStatus.PROCESSING.name();
            }
        } catch (Exception e) {
            log.warn("CommonOrderQueryService.getDeductStatus,error,{}", JSONObject.toJSONString(localPlan), e);
        }
        return null;

    }

    /**
     * 获取还款状态
     *
     * @param localPlan         还款计划
     * @param repayTransLogList 还款交易列表
     * @return 状态
     */
    private String getDeductStatus(StagePlan localPlan, List<TransLog> repayTransLogList) {
        TransLog transLog = repayTransLogList.stream().filter(log -> localPlan.getStageNo() >= log.getBeginStage() && localPlan.getStageNo() <= log.getEndStage()).max(Comparator.comparing(TransLog::getId)).orElse(null);
        return Optional.ofNullable(transLog).map(log -> {
            if (TransResultStatus.UNKNOWN.name().equals(log.getResult())) {
                return TransResultStatus.PROCESSING.name();
            }
            return null;
        }).orElse(null);
    }


    /**
     * 获取还款计划的还呗状态
     *
     * @param repayStatus  还款状态
     * @param fundPlans    资方计划
     * @param localPlan    本地计划
     * @param stageNoLists 还款中的期数列表
     * @param stageOrder   订单
     * @return 还呗侧状态
     */
    private String getRepayPlanHbStatus(Integer repayStatus, RepayPlanStoreResult.RepayPlan fundPlans,
                                        StagePlan localPlan, List<Integer> stageNoLists, StageOrder stageOrder) {
        if (fundConfigService.ifLightAsset(stageOrder.getFund(), stageOrder.getAssetId())) {
            return BankPlanStatusEnum.PAY_OFF.equals(fundPlans.getCurrentStatus()) ?
                    StagePlanStatusEnum.PAY_OFF.toString() : StagePlanStatusEnum.LENDING.toString();
        }
        return repayStatus == 4 ? StagePlanStatusEnum.PAY_OFF.toString() : stageNoLists.contains(localPlan.getStageNo()) &&
                !StagePlanStatusEnum.PAY_OFF.toString().equals(localPlan.getHbStatus()) ?
                THIRD_PAYING : localPlan.getHbStatus();
    }

    /**
     * 获取总金额
     * 如果当期是已结清，显示已结清金额，如果是未结清，则显示待还金额
     *
     * @param stagePlans 计划
     * @param fundPlans  资方计划
     * @param i          期次
     * @return 整数
     */
    private Integer getTotalAmount(List<StagePlan> stagePlans, List<RepayPlanStoreResult.RepayPlan> fundPlans, int i) {
        RepayPlanStoreResult.RepayPlan repayPlan = fundPlans.get(i);
        StagePlan stagePlan = stagePlans.get(i);
        if (BankPlanStatusEnum.PAY_OFF == repayPlan.getCurrentStatus()) {
            if (repayPlan.getTotalAmount() == 0) {
                return stagePlan.getPrincipal();
            } else {
                long count = fundPlans.stream().filter(fundPlan -> fundPlan.getTotalAmount() == 0).count();
                if (count > 0 && stagePlan.getTotalStage() - count == stagePlan.getStageNo()) {
                    // 剩余本金
                    Integer remainPricipal = stagePlans.stream().filter(plan -> plan.getStageNo() > stagePlan.getStageNo()).mapToInt(StagePlan::getPrincipal).sum();
                    return repayPlan.getPaidAmount() > remainPricipal ? repayPlan.getPaidAmount() - remainPricipal : stagePlan.getActualAmount() != null ? stagePlan.getActualAmount() : stagePlan.getPrincipal();
                }
            }
            return repayPlan.getPaidAmount();
        } else {
            return repayPlan.getRemainAmount();
        }
    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception {
        return orderQueryService.queryTradeStatus(req);
    }

    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq) {
        return orderQueryService.getStageOrder(loanReceiptReq);
    }

    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return orderQueryService.getOrderInfos(getOrderInfoBo);
    }

    @Override
    public Map<String, Object> queryLendOrder(String orderNo) {
        return orderQueryService.queryLendOrder(orderNo);
    }


    /**
     * todo 待删除
     * 查询处于还款中的期数
     * @param stageOrderNo 订单号
     * @return 期次列表
     */
    @Deprecated
    public List<Integer> getRepayingStageList(String stageOrderNo) {
        List<Integer> stageLists = Lists.newArrayList();
        List<TransLog> transLogs = transLogService.getLogByOrderNoAndTypeAndResult(stageOrderNo, TransType.REPAY.toString(), TransResultStatus.UNKNOWN.toString(), "created_at desc limit 1");
        if (CollectionUtils.isEmpty(transLogs)) {
            return stageLists;
        } else {
            Integer beginStage = transLogs.get(0).getBeginStage();
            Integer endStage = transLogs.get(0).getEndStage();
            if (beginStage != null && endStage != null) {
                for (int i = beginStage; i <= endStage; i++) {
                    stageLists.add(i);
                }
            }
            return stageLists;
        }
    }

    /**
     * 获取还款中的分期列表
     *
     * @param repayTransLogList 还款的交易列表
     * @return list<期数>
     */
    private  List<Integer> getRepayingStageList(List<TransLog>  repayTransLogList){
        //最近一笔还款中的交易流水
        TransLog transLog =  repayTransLogList.stream().filter(log -> TransResultStatus.UNKNOWN.name().equals(log.getResult())).max(Comparator.comparing(TransLog::getCreatedAt)).orElse(null);
        //返回订单最近一笔还款中交易的期次列表
        return Optional.ofNullable(transLog).map(log -> IntStream.rangeClosed(log.getBeginStage(), log.getEndStage())
                .boxed()
                .collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /***
     * 查询还款计划通用逻辑增加接口异常处理的方法,比如MSFUND已经结清的情况下无法调用还款计划查询接口,
     * @param stageOrder
     * @return
     */
    public RepayPlanStoreResult getRepayPlanStoreResultUnException(StageOrder stageOrder) {
        try {
            JSONObject dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.TOTAL_STAGE, stageOrder.getTotalStage());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());
            String bankAccountNo = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, bankAccountNo);
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, stageOrder.getLoanReceiptNo());
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if ((repayPlanStoreResult != null && repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())
                    && repayPlanStoreResult.getPlans().size() == stageOrder.getTotalStage())
                    || (configs.getCodeList().containsKey(stageOrder.getFund())
                    && configs.getCodeList().getJSONArray(stageOrder.getFund()).contains(repayPlanStoreResult != null ? repayPlanStoreResult.getRetCode() : ""))) {
                return repayPlanStoreResult;
            }
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},返回空数据", stageOrder.getFund(), JSONObject.toJSONString(repayPlanStoreResult));
            if (StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                return new RepayPlanStoreResult();
            }
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},返回空数据", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            if (StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                return new RepayPlanStoreResult();
            }
            throw CommonExceptionFactory.systemException;
        }
    }
}
