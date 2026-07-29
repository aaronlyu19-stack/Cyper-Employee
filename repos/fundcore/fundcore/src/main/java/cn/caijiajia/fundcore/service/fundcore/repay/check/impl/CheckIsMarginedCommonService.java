package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 说明：检查是否为代偿后还款，如果该笔还款分期都已经发起了代偿，则将结果保存在参数传入的resultMap中
 */

@Service
public class CheckIsMarginedCommonService implements ICommonRepayCheckServiceV2 {

    @Override
    public void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        long count = stagePlans.stream().filter(stagePlan -> stagePlan.getIsMargin() != null && stagePlan.getIsMargin()).count();
        if (count > 0) {
            resultMap.putIfAbsent(RepayCheckEnum.IS_MARGINED.toString(), Integer.parseInt(String.valueOf(count)));
        }
    }

    @Override
    public int priorityOrder() {
        return 0;
    }
}
