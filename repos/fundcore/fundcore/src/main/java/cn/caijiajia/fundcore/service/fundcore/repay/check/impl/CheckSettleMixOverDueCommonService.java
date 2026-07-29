package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by wangzhiwei on 2019/10/15.
 */
@Slf4j
@Service
public class CheckSettleMixOverDueCommonService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (!resultMap.containsKey(RepayCheckEnum.SETTLE_MIX_OVER_DUE.toString())) {
            if (settleMixOverDue(stagePlans)
                    && (checkItems == null || !checkItems.contains(RepayCheckEnum.SETTLE_MIX_OVER_DUE.toString()))) {
                log.warn("stageOrderNo:{},还款参数:{}, 结清不能包含逾期分期", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.SETTLE_MIX_OVER_DUE;
            }
            resultMap.putIfAbsent(RepayCheckEnum.SETTLE_MIX_OVER_DUE.toString(), 1);
        }
    }

    private Boolean settleMixOverDue(List<StagePlan> stagePlans) {
        Boolean mixOverDue = false;
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlans.get(0).getStageOrderNo());
        stagePlans.sort((o1, o2) -> o1.getStageNo() - o2.getStageNo());
        if (stagePlans.size() > 1
                && stagePlans.get(stagePlans.size() - 1).getStageNo().equals(stageOrder.getTotalStage())) {
            for (StagePlan stagePlan : stagePlans) {
                mixOverDue = new DateTime(stagePlan.getRepayDate()).withTimeAtStartOfDay().isBefore(DateTime.now().withTimeAtStartOfDay());
            }
        }
        return mixOverDue;
    }
}
