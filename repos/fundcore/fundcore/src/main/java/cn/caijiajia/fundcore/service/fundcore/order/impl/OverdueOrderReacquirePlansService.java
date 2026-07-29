package cn.caijiajia.fundcore.service.fundcore.order.impl;

import cn.caijiajia.bankgateway.common.bo.GetOrderInfoBo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetLoanReceiptReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.QueryOrderStatusResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.req.GetStageOrderReqEx;
import cn.caijiajia.fundcore.bo.fundcorebo.req.QueryTradeReqEx;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.IOrderQueryService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * 此服务类适用于逾期订单需要获取资方罚息等金额的情况
 * 逾期订单，调资方分期计划查询接口
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.HRBBCF)
public class OverdueOrderReacquirePlansService extends CommonOrderQueryService implements IOrderQueryService {

    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Override
    public BankStageOrderBo getStageOrder(GetStageOrderReqEx req) {

        StageOrder stageOrder = this.stageOrderService.getStageOrderWithBLOBsByOrderNo(req.getOrderNo());
        if (null == stageOrder) {
            return null;
        }
        List<StagePlan> stagePlans = this.stagePlanService.getStagePlanByStageOrderNo(req.getOrderNo());
        StagePlan minStage = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).min(Comparator.comparing(StagePlan::getStageNo)).orElse(null);
        BankStageOrderBo bankStageOrderBo = orderQueryService.buildBankStageOrderBoByExt(stageOrder,req,orderQueryService.buildBankStageOrderBo(stageOrder));
        if (null == minStage || !stagePlanService.isOverdue(minStage)) {
            return bankStageOrderBo;
        }
        rebuildStagePlansBos(stageOrder,bankStageOrderBo);
        return bankStageOrderBo;
    }

    private void rebuildStagePlansBos(StageOrder stageOrder,BankStageOrderBo bankStageOrderBo) {
        try {
            JSONObject dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.DATA, dataJson);
            reqJson.put(GwParamKeyConstant.TOTAL_STAGE, stageOrder.getTotalStage());
            reqJson.put(GwParamKeyConstant.ORDER_NO, stageOrder.getStageOrderNo());
            reqJson.put(GwParamKeyConstant.FUND_ORDER_NO, stageOrder.getLoanReceiptNo());
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult != null && repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())
                    && repayPlanStoreResult.getPlans().size() == stageOrder.getTotalStage()) {
                bankStageOrderBo.getStagePlans().stream().forEach(stagePlan->{
                    RepayPlanStoreResult.RepayPlan fundRepayPlan = repayPlanStoreResult.getPlans().stream().filter(x -> x.getStageNo().equals(stagePlan.getStageNo())).findFirst().orElse(null);
                    if (null != fundRepayPlan) {
                        stagePlan.setTotalAmount(fundRepayPlan.getRemainAmount());
                    }
                });

                return;
            }
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }


    }

    @Override
    public Map<String, Object> queryTradeStatus(QueryTradeReqEx req) throws Exception {
        return orderQueryService.queryTradeStatus(req);
    }

    @Override
    public BankStageOrderBo getStageOrder(GetLoanReceiptReq loanReceiptReq) {
        StageOrder stageOrder = this.stageOrderService.getStageOrderLoanReceiptNo(loanReceiptReq.getLoanReceiptNo());
        if (null == stageOrder) {
            return null;
        }
        GetStageOrderReq getStageOrderReq = new GetStageOrderReq();
        getStageOrderReq.setBank(loanReceiptReq.getBank());
        getStageOrderReq.setOrderNo(stageOrder.getStageOrderNo());
        getStageOrderReq.setAssetId(stageOrder.getAssetId());
        getStageOrderReq.setUid(stageOrder.getUid());
        GetStageOrderReqEx req = new GetStageOrderReqEx(getStageOrderReq);
        return getStageOrder(req);
    }

    @Override
    public QueryOrderStatusResp getOrderInfos(GetOrderInfoBo getOrderInfoBo) {
        return orderQueryService.getOrderInfos(getOrderInfoBo);
    }

    @Override
    public Map<String, Object> queryLendOrder(String orderNo) {
        return orderQueryService.queryLendOrder(orderNo);
    }
}
