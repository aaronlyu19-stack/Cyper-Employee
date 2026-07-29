package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 说明：检查是否多订单还款，如果包含多笔订单一起还，直接抛出异常。
 */

@Slf4j
@Service
public class CheckMultiOrderCommonService implements ICommonRepayCheckServiceV2 {
    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (plans.stream().collect(Collectors.groupingBy(RepayReq.StagePlanBo::getStageOrderNo)).size() > 1) {
            log.warn("stageOrderNo:{},还款参数:{}, 不能多订单一起还", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
            throw CommonExceptionFactory.multiOrderRepayException;
        }
    }

    @Override
    public int priorityOrder() {
        return 0;
    }
}
