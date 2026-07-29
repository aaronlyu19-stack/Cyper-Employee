package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 检查是否支持多期逾期还款
 *
 * @Author wangjingyuan
 * @Date 2020/6/19 11:17 上午
 * @Version 1.0
 **/
@Slf4j
@Service
public class CheckMultiOverdueService implements ICommonRepayCheckServiceV2 {

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans,
                           List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (checkItems.contains(RepayCheckEnum.NOT_MULTI_OVERDUE.toString())
                && resultMap.containsKey(RepayCheckEnum.OVERDUE.toString())) {
            if (plans.size() > 1) {
                log.warn("stageOrderNo:{},还款参数:{}, 不能多期逾期还款", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.OVER_DUE_SETTLE_EXCEPTION;
            }
            resultMap.putIfAbsent(RepayCheckEnum.NOT_MULTI_OVERDUE.toString(), 1);
        }
    }
}
