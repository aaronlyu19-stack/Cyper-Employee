package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 说明：检查是否逾期还款，如果存在逾期还款，则将结果保存在resultMap中
 */

@Service
public class CheckOverdueCommonRepayService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        stagePlans.stream().filter(stagePlan -> stagePlanService.isOverdue(stagePlan)).findFirst()
                .ifPresent(stagePlan -> resultMap.putIfAbsent(RepayCheckEnum.OVERDUE.toString(), 1));
    }

    @Override
    public int priorityOrder() {
        return 0;
    }
}
