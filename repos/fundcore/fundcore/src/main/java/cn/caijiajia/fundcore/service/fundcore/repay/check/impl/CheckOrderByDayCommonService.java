package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICommonRepayCheckServiceV2;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 说明：检查是否当天存在多次还款， 如果在配置fundcore_pre_repay_check_config中对应资方加入了PART_STAGE_BY_DAY，
 * 在用户发生多次还款，会进行校验，抛出异常。
 */
@Slf4j
@Service
public class CheckOrderByDayCommonService implements ICommonRepayCheckServiceV2 {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void checkRepay(String bank, List<String> checkItems, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans, Map<String, Integer> resultMap, RepayReq repayReq) {

        StagePlan lastStagePlan = stagePlans.get(stagePlans.size() - 1);
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        List<TransLog> transLogs = transLogService.getCurrentDateRepayLog(lastStagePlan.getStageOrderNo(), TransType.REPAY.name(), new DateTime(new Date()).plusDays(1).withTimeAtStartOfDay().toDate(), currentDate);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            if (checkItems.contains(RepayCheckEnum.PART_STAGE_BY_DAY.toString())) {
                log.warn("stageOrderNo:{},还款参数:{}, 不能当天还多期", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                throw CommonExceptionFactory.multiStageRepayException;
            }
            resultMap.putIfAbsent(RepayCheckEnum.PART_STAGE_BY_DAY.toString(), 1);
        } else {
            StagePlan stagePlan = stagePlanService.getLastStagePlan(stagePlans.get(0));
            if (stagePlan != null
                    && stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.toString())
                    && DateUtils.compareDate(currentDate, stagePlan.getHbRepaidTime()) <= 0
                    && stagePlan.getTotalStage().compareTo(stagePlans.stream().map(StagePlan::getStageNo).max(Integer::compareTo).get()) > 0) {
                if (checkItems.contains(RepayCheckEnum.PART_STAGE_BY_DAY.toString())) {
                    log.warn("stageOrderNo:{},还款参数:{}, 不能当天还多期", stagePlans.get(0).getStageOrderNo(), JSONObject.toJSONString(plans));
                    throw CommonExceptionFactory.multiStageRepayException;
                }
            }
            resultMap.putIfAbsent(RepayCheckEnum.PART_STAGE_BY_DAY.toString(), 1);
        }
    }
}