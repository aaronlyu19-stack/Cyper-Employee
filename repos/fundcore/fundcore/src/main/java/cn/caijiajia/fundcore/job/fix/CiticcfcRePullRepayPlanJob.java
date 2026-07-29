package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 中信重新更新还款计划
 * Created by huangshimin on 2020-02-28.
 */
@Slf4j
@JobInfo(jobName = "citiccfcRePullRepayPlanJob")
public class CiticcfcRePullRepayPlanJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StagePlanService stagePlanService;


    @Override
    protected void executeInternal(String orderNos) {
        List<String> orderNoList = Arrays.asList(orderNos.split(","));
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        for (String orderNo : orderNoList) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            JSONObject reqJson = new JSONObject();
            JSONObject data = new JSONObject();
            data.put("loanNo", order.getLoanReceiptNo());
            data.put("orderNo", orderNo);
            reqJson.put("data", data);
            RepayPlanStoreResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            log.info("中信获取的还款计划详情:{}", JSONObject.toJSONString(result));
            if (StatusEnum.SUCCESS == result.getStatus()) {
                List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                if (!CollectionUtils.isEmpty(plans) && plans.size() == order.getTotalStage()) {
                    updateStagePlan(plans, orderNo);
                } else {
                    throw new CjjClientException(ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_CODE, ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_MSG);
                }

            } else {
                throw new CjjClientException(ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_CODE, ErrorResponse.UNITE_RISK_AUDIT_RESULT_NO_FOUND_MSG);
            }
        }

    }

    public void updateStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, String orderNo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        for (StagePlan stagePlan : stagePlans) {
            plans.stream().filter(plan -> {
                if (plan.getStageNo().equals(stagePlan.getStageNo())) {
                    return true;
                }
                return false;
            }).findFirst().ifPresent(plan -> {
                StagePlan newPlan = new StagePlan();
                newPlan.setId(stagePlan.getId());
                newPlan.setPrincipal(plan.getPrincipal());
                newPlan.setInterest(plan.getInterest());
                newPlan.setTotalAmount(plan.getTotalAmount());
                newPlan.setFee(plan.getFee());
                stagePlanService.updateByPrimaryKeySelective(newPlan);
            });

        }
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CITICCFC.name());
        return externalData;
    }
}
