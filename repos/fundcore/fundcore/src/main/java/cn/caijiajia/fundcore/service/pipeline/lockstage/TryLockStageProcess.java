package cn.caijiajia.fundcore.service.pipeline.lockstage;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.feignclient.LoanOrderFeignClient;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class TryLockStageProcess extends AutoNameProcess<SyncLoanStageBo> {

    @Autowired
    private CommonService commonService;

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private LoanOrderFeignClient loanOrderFeignClient;

    @Override
    protected ProcessResult doProcess(ProcessContext<SyncLoanStageBo> processContext, SyncLoanStageBo syncLoanStageBo) {

        if (commonService.isDarkness("DEFAULT", "LOCKSTAGE")) {
            return pause("当前正处于锁订单黑暗期");
        }
        List<String> loanStagePlanNos = getLoanStagePlanNos(syncLoanStageBo.getAffectPlans(), syncLoanStageBo.getStageOrderNo());
        if (CollectionUtils.isEmpty(loanStagePlanNos)) {
            processContext.addFact(DecisionInputConstant.FACT_NEED_SYNC_LOAN_STAGE, StatusEnum.FAIL);
            return next();
        }
        try {
            loanFeignClient.lockPlans(buildLockPlanReq(loanStagePlanNos, syncLoanStageBo));
        } catch (Exception e) {
            log.warn("bank={}, bizSerial={},loanStagePlanNos={}, 锁订单分期发生异常", syncLoanStageBo.getBank(), syncLoanStageBo.getBizSerial(), JSONObject.toJSONString(loanStagePlanNos), e);
        }
        processContext.addFact(DecisionInputConstant.FACT_NEED_SYNC_LOAN_STAGE, StatusEnum.SUCCESS);
        return next();
    }

    private LockPlanReq buildLockPlanReq(List<String> loanStagePlanNos, SyncLoanStageBo syncLoanStageBo) {
        return LockPlanReq.builder()
                .lockSerial(syncLoanStageBo.getBizSerial())
                .stagePlanNoList(loanStagePlanNos)
                .uid(syncLoanStageBo.getUid())
                .build();
    }

    public List<String> getLoanStagePlanNos(List<StagePlan> affectPlans, String orderNo) {
        List<Integer> stageNoList = Lists.newArrayList();
        affectPlans.forEach(affectPlan -> stageNoList.add(affectPlan.getStageNo()));
        List<StagePlanResp> stagePlans = loanOrderFeignClient.getStagePlans(orderNo);
        stagePlans.sort(Comparator.comparing(StagePlanResp::getStageNo));
        // 得到需要同步的分期号
        List<Integer> collect = stagePlans.stream().filter(loanPlan -> !StagePlanStatus.PAY_OFF.toString().equals(loanPlan.getStatus()) &&
                !StagePlanStatus.THIRD_PAYING.toString().equals(loanPlan.getStatus()) &&
                stageNoList.contains(loanPlan.getStageNo())).map(StagePlanResp::getStageNo).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(collect)) {
            // 移除不需要的affectPlan
            Iterator<StagePlan> iterator = affectPlans.iterator();
            while(iterator.hasNext()) {
                StagePlan localPlan = iterator.next();
                if (!collect.contains(localPlan.getStageNo())) {
                    iterator.remove();
                }
            }
            // 统计锁订单的分期
            List<String> stagePlanNoList = stagePlans.stream().filter(loanPlan -> collect.contains(loanPlan.getStageNo()))
                    .map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
            return stagePlanNoList;
        }
        return null;
    }
}
