package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.constant.BankGatewayRespKey;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXFBANK, supportBanks = {BankEnum.HAIERCFC, BankEnum.ZAFR, BankEnum.ZYXFBANKV4, BankEnum.ZYXJBANK, BankEnum.WXQZC})
public class ZyxfbankOrderQueryService implements IOrderQueryService {


    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    protected BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private CreditInfoService creditInfoService;


    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx getStageOrderReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(getStageOrderReq.getOrderNo());
        if (null == stageOrder) {
            return null;
        }
        // 防超防逻辑
        if (commonOrderQueryService.overLoan(getStageOrderReq, stageOrder)) {
            return commonOrderQueryService.buildOverLoanBankStageOrderBo(stageOrder);
        }
        BankStageOrderBo bankStageOrderBo = buildBankStageOrderBo(stageOrder, true);
        return orderQueryService.buildBankStageOrderBoByExt(stageOrder,getStageOrderReq,bankStageOrderBo);
    }


    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception {
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        BfFlowInfoExample infoExample = new BfFlowInfoExample();
        infoExample.createCriteria().andBizSerialEqualTo(req.getBizSerial());
        List<BfFlowInfo> tasks = bfFlowInfoMapper.selectByExample(infoExample);
        StageOrder stageOrder = stageOrderService.getStageOrderBizSerial(req.getBizSerial());

        Map<String, Object> returnMap = new HashMap<>();

        TransLog transLog = transLogService.selectTransLogByBizSerial(req.getBizSerial());
        if (transLog != null) {
            returnMap.put(BankGatewayRespKey.MESSAGE, transLog.getMessage());
            returnMap.put(CommonConstant.TRANS_SERIAL, req.getBizSerial());
            returnMap.put(CommonConstant.THIRD_INFO, transLog.getRespInfo());
            returnMap.put(CommonConstant.MERCH_SERIAL, transLog.getTransSerial());
            if (StringUtils.isNotEmpty(transLog.getCardNo())) {
                returnMap.put(BankGatewayRespKey.BIND_CARD_NO_KEY, transLog.getCardNo());
            }
        }
        if (CollectionUtils.isEmpty(tasks) && stageOrder == null) {
            resultStatus = TransResultStatus.NOT_FOUND;
            returnMap.put(BankGatewayRespKey.ORDER_STATUS_KEY, resultStatus);
            returnMap.put(CommonConstant.RESULT, resultStatus);
            return returnMap;
        }

        if (CollectionUtils.isNotEmpty(tasks)) {
            BfFlowInfo task = tasks.get(0);
            if (BizFlowStatus.SUCCESS.toString().equals(task.getExecStatus())) {
                if (LOAN_SUCCESS_FLAG.contains(stageOrder.getHbStatus())) {
                    BankStageOrderBo bankStageOrderBo = buildBankStageOrderBo(stageOrder, false);
                    resultStatus = TransResultStatus.SUCCESS;
                    returnMap.put(CommonConstant.BANK_STAGE_ORDER_BO, bankStageOrderBo);
                } else if (StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
                    resultStatus = TransResultStatus.FAILED;
                }
                orderQueryService.sendLendEndMsg(stageOrder, resultStatus);
            } else {
                if (orderQueryService.synchronousLend()) {
                    orderQueryService.dealLendPaused(req, task);
                }
            }
        } else {
            if (!StageOrderStatus.UNKNOWN.name().equals(stageOrder.getHbStatus())) {
                resultStatus = getResultStatusWithHbStatus(stageOrder);
                if (LOAN_SUCCESS_FLAG.contains(stageOrder.getHbStatus())) {
                    returnMap.put(CommonConstant.BANK_STAGE_ORDER_BO, buildBankStageOrderBo(stageOrder, false));
                }
                orderQueryService.sendLendEndMsg(stageOrder, resultStatus);
            }
        }

        returnMap.put(BankGatewayRespKey.ORDER_STATUS_KEY, resultStatus);
        returnMap.put(CommonConstant.RESULT, resultStatus);

        return returnMap;
    }

    private TransResultStatus getResultStatusWithHbStatus(StageOrder stageOrder) {
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;
        if (stageOrder != null && LOAN_SUCCESS_FLAG.contains(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.SUCCESS;
        } else if (stageOrder != null && StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.FAILED;
        }
        return resultStatus;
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
        TransResultStatus resultStatus = TransResultStatus.UNKNOWN;

        Map<String, Object> returnMap = new HashMap<>();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        if (stageOrder == null) {
            return null;
        }
        if (StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus())) {
            BankStageOrderBo bankStageOrderBo = buildBankStageOrderBo(stageOrder, false);
            resultStatus = TransResultStatus.SUCCESS;
            returnMap.put(CommonConstant.BANK_STAGE_ORDER_BO, bankStageOrderBo);
        } else if (StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
            resultStatus = TransResultStatus.FAILED;
        }

        TransLog transLog = transLogService.selectTransLogByBizSerial(stageOrder.getBizSerial());
        if (transLog != null) {
            returnMap.put(BankGatewayRespKey.MESSAGE, transLog.getMessage());
            returnMap.put(CommonConstant.TRANS_SERIAL, stageOrder.getBizSerial());
            returnMap.put(CommonConstant.THIRD_INFO, transLog.getRespInfo());
            returnMap.put(CommonConstant.MERCH_SERIAL, transLog.getTransSerial());
            if (StringUtils.isNotEmpty(transLog.getCardNo())) {
                returnMap.put(BankGatewayRespKey.BIND_CARD_NO_KEY, transLog.getCardNo());
            }
        }
        returnMap.put(BankGatewayRespKey.ORDER_STATUS_KEY, resultStatus.toString());
        returnMap.put(CommonConstant.RESULT, resultStatus.toString());
        returnMap.put("bank", stageOrder.getFund());
        return returnMap;
    }


    public BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder, boolean queryFund) {
        boolean settleUp;

        //查询本地计划
        List<StagePlan> localPlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo));

        //还款计划Bo
        List<BankStagePlanBo> bankStagePlanBos = new ArrayList<>();
        //查询资方计划
        RepayPlanStoreResult repayPlanStoreResult = getRepayPlanStoreResult(stageOrder);
        // 二清逻辑
        commonOrderQueryService.syncLoanStage(stageOrder, true);
        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        fundPlans.sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));

        //订单结清
        settleUp = BankPlanStatusEnum.PAY_OFF.equals(fundPlans.get(fundPlans.size() - 1).getCurrentStatus());
        for (int i = 0; i < fundPlans.size(); i++) {
            bankStagePlanBos.add(buildBankStagePlanBo(localPlans.get(i), fundPlans.get(i)));
        }

        //缩期部分处理
        if (localPlans.size() > fundPlans.size()) {
            for (StagePlan stagePlan : localPlans) {
                if (stagePlan.getStageNo() > fundPlans.size()) {
                    bankStagePlanBos.add(buildBankStagePlanBoByShrink(stagePlan));
                }
            }
        }


        return BankStageOrderBo.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .accountNo(stageOrder.getAccountNo())
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .lendCardNo(stageOrder.getLendCardNo())
                .bankStatus(settleUp ? BankPlanStatusEnum.PAY_OFF.name() : stageOrder.getFundStatus())
                .amount(getTrialAmount(fundPlans, stageOrder))
                .principal(stageOrder.getAmount()) //应还款总本金
                .hbStatus(stageOrder.getHbStatus())
                .totalStage(stageOrder.getTotalStage()) //总期数
                .createdAt(stageOrder.getCreatedAt()) //订单创建时间
                .stagePlans(bankStagePlanBos) //还呗展示的还款计划
                .bizDate(stageOrder.getBizDate())
                .assetId(stageOrder.getAssetId())
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();
    }

    public RepayPlanStoreResult getRepayPlanStoreResult(StageOrder stageOrder) {
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            dataJsonResp.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            dataJsonResp.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid())
                    .bank(stageOrder.getFund()).assetId(stageOrder.getAssetId()).build());
            reqJson.put(GwParamKeyConstant.BANK_ACCOUNT_NO, openId);
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
                return repayPlanStoreResult;
            }
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    /**
     * 获取主动还款明细
     *
     * @param stageOrder
     * @param repayApplyNo
     * @return
     */
    public RepayResult getRepayInfoResult(StageOrder stageOrder, String repayApplyNo) {
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.REPAY_NO, repayApplyNo);
            reqJson.put(GwParamKeyConstant.DATA_JSON, dataJsonResp);
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_CHARGE_QUERY,
                    JSONObject.toJSONString(reqJson), RepayResult.class);
            if (repayResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayResult.getRepayStagePlanList())) {
                return repayResult;
            }
            log.warn("bank={}, 还款明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款明细返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

    private BankStagePlanBo buildBankStagePlanBoByShrink(StagePlan local) {

        List<BankStagePlanBo.BalanceItem> components = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0));

        List<BankStagePlanBo.BalanceItem> realComponents = Lists.newArrayList(new BankStagePlanBo.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new BankStagePlanBo.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0));

        return BankStagePlanBo.builder()
                .id(local.getId())
                .repayStatusEnum(BankPlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(local.getFundStatus()) ? 4 : 1)
                .stageOrderNo(local.getStageOrderNo())
                .stagePlanNo(local.getStagePlanNo())
                .stageNo(local.getStageNo())
                .totalStage(local.getTotalStage())
                .repayDate(local.getRepayDate())
                .principal(0)
                .interest(0)
                .totalAmount(0)
                .components(components)
                .oweComponents(stagePlanService.calcPlanOweComponents(components, realComponents))
                .realComponents(realComponents)
                .hbStatus(local.getHbStatus())
                .realRepayDate(local.getHbRepaidTime())
                .createdAt(local.getCreatedAt())
                .fundStatus(local.getFundStatus())
                .build();
    }

    private BankStagePlanBo buildBankStagePlanBo(StagePlan local, RepayPlanStoreResult.RepayPlan fund) {
        //查询本地分期计划返回
        if (fund == null) {
            List<BankStagePlanBo.BalanceItem> components = null;
            List<BankStagePlanBo.BalanceItem> realComponents = null;
            if (StringUtils.isNotBlank(local.getExtraParam())) {
                BankStagePlanBo bankStagePlanBo = JSON.parseObject(local.getExtraParam(), BankStagePlanBo.class);
                components = bankStagePlanBo.getComponents();
                realComponents = bankStagePlanBo.getRealComponents();
            }
            return BankStagePlanBo.builder()
                    .id(local.getId())
                    .repayStatusEnum(BankPlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(local.getFundStatus()) ? 4 : 1)
                    .stageOrderNo(local.getStageOrderNo())
                    .stagePlanNo(local.getStagePlanNo())
                    .stageNo(local.getStageNo())
                    .totalStage(local.getTotalStage())
                    .repayDate(local.getRepayDate())
                    .principal(local.getPrincipal())
                    .interest(local.getInterest())
                    .totalAmount(local.getTotalAmount())
                    .components(components)
                    .oweComponents(stagePlanService.calcPlanOweComponents(components, realComponents))
                    .realComponents(realComponents)
                    .hbStatus(local.getHbStatus())
                    .realRepayDate(local.getHbRepaidTime())
                    .createdAt(local.getCreatedAt())
                    .fundStatus(local.getFundStatus())
                    .build();
        }


        return BankStagePlanBo.builder()
                .id(local.getId())
                .repayStatusEnum(convertStatus(fund.getCurrentStatus()))
                .stageOrderNo(local.getStageOrderNo())
                .stagePlanNo(local.getStagePlanNo())
                .stageNo(fund.getStageNo())
                .totalStage(local.getTotalStage())
                .repayDate(fund.getRepayDate())
                .principal(fund.getPrincipal())
                .interest(fund.getInterest())
                .totalAmount(fund.getTotalAmount())
                .components(fund.getComponents())
                .oweComponents(stagePlanService.calcPlanOweComponents(fund.getComponents(), fund.getRealComponents()))
                .realComponents(fund.getRealComponents())
                .hbStatus(BankPlanStatusEnum.PAY_OFF.equals(fund.getCurrentStatus()) ? StagePlanStatusEnum.PAY_OFF.toString() : StagePlanStatusEnum.LENDING.toString())
                .realRepayDate(local.getHbRepaidTime())
                .createdAt(local.getCreatedAt())
                .fundStatus(local.getFundStatus())
                .build();
    }

    // 获取提前结清应还款金额
    private Integer getTrialAmount(List<RepayPlanStoreResult.RepayPlan> fundPlans, StageOrder stageOrder) {
        IRepayTrialService concreteService = repayTrialCustomFactory.findConcreteService(stageOrder.getFund());
        return Optional.ofNullable(concreteService).map(service -> service.getRepayTrial(stageOrder, fundPlans))
                .orElseGet(() -> fundPlans.stream().filter(fundPlan -> BankPlanStatusEnum.PAY_OFF != fundPlan.getCurrentStatus() && fundPlan.getRemainAmount() != null)
                        .mapToInt(RepayPlanStoreResult.RepayPlan::getRemainAmount).sum());
    }

    private int convertStatus(BankPlanStatusEnum status) {
        switch (status) {
            case OVERDUE:
                return 2;

            case PART_REPAY:
                return 3;

            case PAY_OFF:
                return 4;
            default:
                return 1;
        }
    }
}