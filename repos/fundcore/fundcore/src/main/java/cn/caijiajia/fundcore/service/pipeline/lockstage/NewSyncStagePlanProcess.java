package cn.caijiajia.fundcore.service.pipeline.lockstage;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feignclient.LoanOrderFeignClient;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.LightAssetsLimitService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class NewSyncStagePlanProcess extends AutoNameProcess<SyncLoanStageBo> {

    @Autowired
    private CommonService commonService;

    @Autowired
    private LightAssetsLimitService lightAssetsLimitService;

    @Autowired
    private LoanOrderFeignClient loanOrderFeignClient;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    protected ProcessResult doProcess(ProcessContext<SyncLoanStageBo> processContext, SyncLoanStageBo syncLoanStageBo) {
        if (commonService.isDarkness("DEFAULT", "LOCKSTAGE")) {
            return pause("当前正处于锁订单黑暗期");
        }
        try {

            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(syncLoanStageBo.getStageOrderNo());

            List<StagePlan> stageplanList =  filterStagePlan(syncLoanStageBo.getAffectPlans().stream().map(StagePlan::getStagePlanNo).collect(Collectors.toList()), syncLoanStageBo.getStageOrderNo());
            if (CollectionUtils.isEmpty(stageplanList)) {
                log.info("stageOrderNo:{},与本地比较后无需同步还款计划",syncLoanStageBo.getStageOrderNo());
                return next();
            }

            lightAssetsLimitService.limitSubmit(stageOrder);
            log.info("uid:{}额度写入正常完成",stageOrder.getUid());
        } catch (Exception e) {
            log.warn("bank={}, bizSerial={},stageOrderNo={}, 订单同步分期确认异常", syncLoanStageBo.getBank(), syncLoanStageBo.getBizSerial(), syncLoanStageBo.getStageOrderNo(), e);
            processContext.addFact(DecisionInputConstant.FACT_UNLOCK_SYNC_LOAN_STAGE, StatusEnum.SUCCESS);
        }
        return next();
    }

    private List<StagePlan> filterStagePlan(List<String> loanStagePlanNos,String stageOrderNo) {

        List<StagePlan> stagePlan = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        if (null == stagePlan) {
            log.warn("未查询到对应的还款计划，stageOrderNo：{}",stageOrderNo);
            throw new RuntimeException("未查询到对应的还款计划");
        }
        return stagePlan.stream().filter(x -> loanStagePlanNos.contains(x.getStagePlanNo())).collect(Collectors.toList());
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
