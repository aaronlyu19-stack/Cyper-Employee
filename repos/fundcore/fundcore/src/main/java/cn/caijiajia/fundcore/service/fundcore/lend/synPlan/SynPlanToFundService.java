package cn.caijiajia.fundcore.service.fundcore.lend.synPlan;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 对客还款计划推送
 **/
@Slf4j
@Component
public class SynPlanToFundService {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    public void synPlanToFund(StageOrder order, List<RepayPlanStoreResult.RepayPlan> repayPlans, String syncRepayPlanBizKey) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.STAGE_ORDER, order.getStageOrderNo());
        jsonObject.put(GwParamKeyConstant.APPLY_NO, order.getTransSerial());
        jsonObject.put(GwParamKeyConstant.BANK, order.getFund());
        jsonObject.put(GwParamKeyConstant.REPAY_PLANS, repayPlans);
        jsonObject.put(GwParamKeyConstant.LOAN_NO, order.getLoanReceiptNo());
        jsonObject.put(GwParamKeyConstant.LOAN_START_DATE, order.getBizDate());
        String bizSerial = String.join("_", order.getBizSerial(), order.getFund(), BizFlowFactsConstants.SYNC_PLAN_TO_FUND);
        bizFlowFactory.runBizFlow(order.getFund(), syncRepayPlanBizKey, bizSerial, Maps.newHashMap(), jsonObject);
    }
}
