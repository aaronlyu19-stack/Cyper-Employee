package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static java.util.stream.Collectors.toList;

/**
 * 检查是否有跳期还款
 *
 * @Author wangjingyuan
 * @Date 2020-04-16 10:57
 * @Version 1.0
 **/
@Slf4j
@Service
public class CheckNoSkipPlanService implements ICommonRepayCheckServiceV2 {

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 跳期还款验证
     *
     * @param bank
     * @param checkItems
     * @param stagePlans
     * @param plans
     * @param resultMap
     * @param repayReq
     */
    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        // 配置了禁止跳期还款参数
        if (checkItems.contains(RepayCheckEnum.NO_SKIP_PLAN.toString())) {
            isCheckOk(plans, stagePlans);
        }
        if (checkItems.contains(RepayCheckEnum.NO_SKIP_PLAN_WHEN_ADVANCE.toString())) {
            if (stagePlanService.settleAdvance(stagePlans)) {
                isCheckOk(plans, stagePlans);
            }
        }
    }

    /**
     * 是否可跳期判断
     *
     * @param plans
     * @param stagePlans
     */
    private void isCheckOk(List<RepayReq.StagePlanBo> plans, List<StagePlan> stagePlans) {
        int minStageNo = plans.stream().mapToInt(RepayReq.StagePlanBo::getStage).min().orElse(0);
        List<Integer> beforeStageNo = IntStream.range(1, minStageNo)
                .boxed()
                .collect(toList());
        // 存在小于当前还款期号的还款计划，且资方还款状态未PAY_OFF，认定为跳期还款
        if (beforeStageNo.size() > 0 &&
                !stagePlanService.isStagePlanFundPayOff(stagePlans.get(0).getStageOrderNo(), beforeStageNo)) {
            throw CommonExceptionFactory.skipPlanException;
        }
    }
}
