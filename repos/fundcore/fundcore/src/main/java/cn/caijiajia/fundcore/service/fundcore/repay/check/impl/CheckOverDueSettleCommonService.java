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

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Created by wangzhiwei on 2019/10/15.
 */
@Slf4j
@Service
public class CheckOverDueSettleCommonService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {
        if (!resultMap.containsKey(RepayCheckEnum.OVER_DUE_SETTLE.toString())) {
            if (isOverDueSettle(stagePlans)
                    && (checkItems == null || !checkItems.contains(RepayCheckEnum.OVER_DUE_SETTLE.toString()))) {
                log.warn("stageOrderNo:{},还款参数:{}, 不能逾期结清", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.OVER_DUE_SETTLE_EXCEPTION;
            }
            resultMap.putIfAbsent(RepayCheckEnum.OVER_DUE_SETTLE.toString(), 1);
        }
    }

    private Boolean isOverDueSettle(List<StagePlan> stagePlans) {
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlans.get(0).getStageOrderNo());
        if (stagePlans.size() > 1
                && stagePlans.get(stagePlans.size() - 1).getStageNo().equals(stageOrder.getTotalStage())) {
            return new DateTime(stagePlans.get(stagePlans.size() - 1).getRepayDate()).isBefore(DateTime.now().withTimeAtStartOfDay());
        }
        return false;
    }
}
