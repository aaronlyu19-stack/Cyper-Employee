package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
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
 * 检查是否支持逾期多期时，还款单期的场景, 默认支持，配置后不支持
 * SETTLE_ALL_OVERDUE_STAGE
 */
@Slf4j
@Service
public class CheckOverduePartRepayService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (checkItems == null || checkItems.contains(RepayCheckEnum.SETTLE_ALL_OVERDUE_STAGE.toString()) && resultMap.containsKey(RepayCheckEnum.OVERDUE.toString())) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stagePlans.get(0).getStageOrderNo());
            long count = stagePlanList.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())
                    && stagePlanService.isOverdue(stagePlan)).count();
            if (count > 0 && count > plans.size()) {
                log.warn("stageOrderNo:{},还款参数:{}, 请先将逾期分期全部结清", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.settleAllOverdueStageException;
            }
        }
    }
}
