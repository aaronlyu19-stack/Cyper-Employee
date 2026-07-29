package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 说明：检查是否存在逾期和非逾期一起还款， 如果在配置fundcore_pre_repay_check_config中对应资方加入了OVERDUE_MIX，
 *      在用户发生逾期和非逾期一起还款，会进行校验，并将结果保存在参数传入的resultMap中，如果没有配置，则在逾期和非逾期一起还款时，抛出异常。
 *      如果发生在宽限期内代偿和逾期的一起还，当两者的还款渠道不一致时，需要抛出异常，如果还款渠道一致，则在配置中加入OVERDUE_MARGINED_MIX
 */

@Slf4j
@Service
public class CheckOverdueMixCommonService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void checkRepay(String bank,List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        long count = stagePlans.stream().filter(stagePlan -> stagePlanService.isOverdue(stagePlan)).count();
        if (count > 0 && plans.size() > count) {
            if (checkItems == null || !checkItems.contains(RepayCheckEnum.OVERDUE_MIX.toString())) {
                log.warn("stageOrderNo:{},还款参数:{}, 不能逾期和非逾期一起还款", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.overdueMixRepayException;
            }
            resultMap.putIfAbsent(RepayCheckEnum.OVERDUE_MIX.toString(), 1);
        }
        final boolean existIsMargined = resultMap.containsKey(RepayCheckEnum.IS_MARGINED.toString());
        if (plans.size() == count && existIsMargined && resultMap.get(RepayCheckEnum.IS_MARGINED.toString()).intValue() < count && !checkItems.contains(RepayCheckEnum.OVERDUE_MARGINED_MIX.toString())) {
            throw CommonExceptionFactory.overdueMarginedMixRepayException;
        }
    }
}
