package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.CreditAccountResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Service
@Slf4j
public class SmyfundRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    protected CreditInfoService creditInfoService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {

        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());

        //判断是否包含部分还款标志
        boolean isRepayPart = Optional.ofNullable(result.getRepayPart()).orElse(Boolean.FALSE);
        // 如果还款计划全部结清并且为非部分还款，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage()) && !isRepayPart ) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());
        JSONObject reqJson = new JSONObject();
        reqJson.put(GwParamKeyConstant.DATA, dataJson);
        reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
        RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_PLAN_QUERY,
                JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);

        if (repayPlanStoreResult != null && StatusEnum.SUCCESS == repayPlanStoreResult.getStatus()) {
            String syncKey = String.format(PLAN_SYNC_PREFIX, orderNo);
            boolean isLocked = distributedLock.tryLock(syncKey);
            if (isLocked) {
                try {
                    List<RepayPlanStoreResult.RepayPlan> plans = repayPlanStoreResult.getPlans();
                    if (CollectionUtils.isNotEmpty(plans)) {
                        buildStagePlans(plans, orderNo);
                    }
                } finally {
                    distributedLock.unlock(syncKey);
                }
            }
        }
        updateCreditInfo(stageOrder);
    }

    @Override
    public String getBank() {
        return BankEnum.SMYFUND.toString();
    }

    public void buildStagePlans(List<RepayPlanStoreResult.RepayPlan> repayPlanList,
                                String stageOrderNo) {
        for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanList) {
            if (repayPlan.getStageNo() == 0) {
                continue;
            }
            StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, repayPlan.getStageNo());
            //还款日期
            if (repayPlan.getPaidAmount() != 0) {
                stagePlan.setActualAmount(repayPlan.getPaidAmount());
            }
            //手续费
            if (repayPlan.getFee() != 0) {
                stagePlan.setFee(repayPlan.getFee());
            }
            // 罚息
            if (repayPlan.getDamageFee() != 0) {
                stagePlan.setDamageFee(repayPlan.getDamageFee());
            }
            // 资方还款状态
            stagePlan.setFundStatus(repayPlan.getCurrentStatus().toString());
            // 资方还款状态
            stagePlan.setHbStatus(repayPlan.getCurrentStatus().toString());
            // 资方还款状态
            stagePlan.setFundRepaidTime(repayPlan.getRepaySuccessDate());
            stagePlan.setHbRepaidTime(repayPlan.getRepaySuccessDate());
            //对于金额组成成分多的全都放这个字段里
            if (repayPlan.getExtParam() != null) {
                stagePlan.setExtraParam(repayPlan.getExtParam().toJSONString());
            }
            stagePlanService.updateStagePlanSelective(stagePlan);

        }

    }

    public void updateCreditInfo(StageOrder stageOrder) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
        dataJson.put(GwParamKeyConstant.CREDIT_NO, creditInfo.getRsv1());
        CreditAccountResult resp = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.CREDIT_LIMIT_QUERY, JSONObject.toJSONString(dataJson), CreditAccountResult.class);
        if (resp != null && StatusEnum.SUCCESS == resp.getStatus()) {
            CreditInfoWithBLOBs creditInfoWithBLOBs = new CreditInfoWithBLOBs();
            creditInfoWithBLOBs.setCreditAvailableLimit(resp.getCreditAvailableAmount());
            creditInfoWithBLOBs.setCreditLimit(resp.getCreditLimitAmount());
            creditInfoWithBLOBs.setId(creditInfo.getId());
            creditInfoService.updateCreditInfoById(creditInfoWithBLOBs);
        }
    }
}
