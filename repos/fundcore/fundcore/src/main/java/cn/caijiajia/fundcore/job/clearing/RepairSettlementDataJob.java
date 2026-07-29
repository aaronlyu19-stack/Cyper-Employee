package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.bankgateway.common.req.FindRepayPlanReq;
import cn.caijiajia.bankgateway.common.req.FixRepayPlanReq;
import cn.caijiajia.bankgateway.common.resp.FindRepayPlanResp;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingDataFixService;
import cn.caijiajia.fundcore.service.fundcore.clearing.query.ClearingRepayQueryService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * 修复repay_plan_snapshot settlement事件
 * 通过读取confplus配置的订单和分期信息，模拟摩卡功能调用/fixRepayPlan功能
 *
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "repairSettlementDataJob")
public class RepairSettlementDataJob extends JobExecutor {

    @Autowired
    private ClearingConfigs clearingConfigs;

    @Autowired
    private ClearingRepayQueryService clearingRepayQueryService;

    @Autowired
    private ClearingDataFixService clearingDataFixService;

    @Override
    public JobResult execute(String externalData) {

        Map<String, List<Map<String, Object>>> fixRepairStageOrders = clearingConfigs.getFixRepairStageOrders();
        if (CollectionUtils.isEmpty(fixRepairStageOrders)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        fixRepairStageOrders.forEach((bank, stageOrders) -> {
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                stageOrders.forEach(stageOrderMap -> fixData(bank, stageOrderMap.get("stageOrderNo").toString(), Integer.parseInt(stageOrderMap.get("stageNo").toString())));
            } catch (Exception e) {
                log.warn("fix repay plan data error.", bank, e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
            }
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void fixData(String bank, String stageOrderNo, Integer stageNo) {
        FindRepayPlanReq findRepayPlanReq = new FindRepayPlanReq();
        findRepayPlanReq.setBank(bank);
        findRepayPlanReq.setStageOrderNo(stageOrderNo);
        findRepayPlanReq.setStageNo(stageNo);
        FindRepayPlanResp repayPlanResp = clearingRepayQueryService.findRepayPlan(findRepayPlanReq);
        List<FindRepayPlanResp.FindRepayPlanBo> findRepayPlanBoList = repayPlanResp.getFindRepayPlanBoList();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(findRepayPlanBoList)) {
            log.info("FixClearingDataService findRepayPlan查询失败，bank:{}, stageOrderNo:{}, stageNo:{}", bank, stageOrderNo, stageNo);
            return;
        }

        FindRepayPlanResp.FindRepayPlanBo findRepayPlanBo = findRepayPlanBoList.get(0);
        FixRepayPlanReq fixRepayPlanReq = new FixRepayPlanReq();
        BeanUtils.copyProperties(findRepayPlanBo, fixRepayPlanReq);
        fixRepayPlanReq.setBank(bank);
        fixRepayPlanReq.setStageOrderNo(stageOrderNo);

        if(Strings.isNullOrEmpty(fixRepayPlanReq.getDeductChannel())) {
            fixRepayPlanReq.setDeductChannel("PAYMENT");
        }
        clearingDataFixService.fixRepayPlan(fixRepayPlanReq);
    }
}
