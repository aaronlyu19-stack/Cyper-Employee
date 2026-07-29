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
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.CcicbankSyncStagePlanAnalysisService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.constant.BankGatewayRespKey;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author 胡彪
 * @date 2019-11-20
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CCICBANK)
public class CcicbankOrderQueryService implements IOrderQueryService {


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
        if (CollectionUtils.isEmpty(tasks)) {
            resultStatus = TransResultStatus.NOT_FOUND;
            returnMap.put(BankGatewayRespKey.ORDER_STATUS_KEY, resultStatus);
            returnMap.put(CommonConstant.RESULT, resultStatus);
            return returnMap;
        }

        BfFlowInfo task = tasks.get(0);
        if (BizFlowStatus.SUCCESS.toString().equals(task.getExecStatus())) {
            StageOrder stageOrder = stageOrderService.getStageOrderBizSerial(req.getBizSerial());
            if (LOAN_SUCCESS_FLAG.contains(stageOrder.getHbStatus())) {
                BankStageOrderBo bankStageOrderBo = buildBankStageOrderBo(stageOrder, false);
                resultStatus = TransResultStatus.SUCCESS;
                returnMap.put(CommonConstant.BANK_STAGE_ORDER_BO, bankStageOrderBo);
            } else if (StageOrderStatus.FAILED.toString().equals(stageOrder.getHbStatus())) {
                resultStatus = TransResultStatus.FAILED;
            }
            orderQueryService.sendLendEndMsg(stageOrder, resultStatus);
        }

        if (orderQueryService.synchronousLend()) {
            orderQueryService.dealLendPaused(req, task);
        }

        returnMap.put(BankGatewayRespKey.ORDER_STATUS_KEY, resultStatus);
        returnMap.put(CommonConstant.RESULT, resultStatus);

        return returnMap;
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
        if(stageOrder==null){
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
        returnMap.put("bank",stageOrder.getFund());
        return returnMap;
    }


    public BankStageOrderBo buildBankStageOrderBo(StageOrder stageOrder, boolean queryFund) {
        final boolean isClaim;
        boolean settleUp;

        //查询本地计划
        List<StagePlan> localPlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo));

        //还款计划Bo
        List<BankStagePlanBo> bankStagePlanBos = new ArrayList<>();

        boolean queryFromDb = !queryFund || BankPlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(stageOrder.getFundStatus());
        if (queryFromDb) {
            isClaim = localPlans.stream().anyMatch(stagePlan -> CcicbankSyncStagePlanAnalysisService.CLAIM.equals(stagePlan.getFundPreStatus()));
            settleUp = BankPlanStatusEnum.PAY_OFF.name().equalsIgnoreCase(stageOrder.getFundStatus());
            localPlans.forEach(stagePlan -> {
                if (stagePlan.getTotalAmount() > 0) {
                    bankStagePlanBos.add(buildBankStagePlanBo(stagePlan, null, isClaim));
                }
            });

        } else {
            //查询资方计划
            RepayPlanStoreResult repayPlanStoreResult = getRepayPlanStoreResult(stageOrder);

            List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
            fundPlans.sort(Comparator.comparingInt(RepayPlanStoreResult.RepayPlan::getStageNo));

            //订单理赔
            isClaim = repayPlanStoreResult.getIsClaim() != null && repayPlanStoreResult.getIsClaim();
            //订单结清
            settleUp = BankPlanStatusEnum.PAY_OFF.equals(fundPlans.get(fundPlans.size() - 1).getCurrentStatus());
            for (int i = 0; i < fundPlans.size(); i++) {
                bankStagePlanBos.add(buildBankStagePlanBo(localPlans.get(i), fundPlans.get(i), isClaim));
            }
        }


        return BankStageOrderBo.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .accountNo(stageOrder.getAccountNo())
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .bankStatus(settleUp ? BankPlanStatusEnum.PAY_OFF.name() : stageOrder.getFundStatus())
                .hbStatus(stageOrder.getHbStatus())
                .totalStage(stageOrder.getTotalStage()) //总期数
                .isClaim(isClaim)
                .createdAt(stageOrder.getCreatedAt()) //订单创建时间
                .stagePlans(bankStagePlanBos) //还呗展示的还款计划
                .bizDate(stageOrder.getBizDate())
                .fundInterestRate(stageOrder.getFundInterestRate())
                .uid(stageOrder.getUid())
                .guaranteeModel(stageOrder.getGuaranteeModel())
                .guaranteeFeePointcut(stageOrder.getGuaranteeFeePointcut())
                .build();
    }

    private RepayPlanStoreResult getRepayPlanStoreResult(StageOrder stageOrder) {
        try {
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.STAGE_ORDER, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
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

    private BankStagePlanBo buildBankStagePlanBo(StagePlan local, RepayPlanStoreResult.RepayPlan fund, boolean isClaim) {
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
                    .isClaim(isClaim)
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
                .isClaim(isClaim && !BankPlanStatusEnum.PAY_OFF.equals(fund.getCurrentStatus()))
                .hbStatus(BankPlanStatusEnum.PAY_OFF.equals(fund.getCurrentStatus()) ? StagePlanStatusEnum.PAY_OFF.toString() : StagePlanStatusEnum.LENDING.toString())
                .realRepayDate(local.getHbRepaidTime())
                .createdAt(local.getCreatedAt())
                .fundStatus(local.getFundStatus())
                .build();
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
