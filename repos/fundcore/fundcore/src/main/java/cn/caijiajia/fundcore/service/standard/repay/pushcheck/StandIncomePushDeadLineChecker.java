package cn.caijiajia.fundcore.service.standard.repay.pushcheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.pushcheck.StandPushRepayCheckerContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.repay.pushcheck.StandPushRepayCheckerType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @desc ：截止推送时间检查
 * @auth ：majc
 * @date ：2024/8/8
 **/
@Slf4j
@Service
public class StandIncomePushDeadLineChecker implements BaseStandPushRepayChecker {


    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public boolean support(StandPushRepayCheckerContext context, RepayTransBo repayTransBo) {
        if (context.getStagePlans().size() > 1) {
            return false;
        }
        return true;
    }

    @Override
    public boolean check(StandPushRepayCheckerContext context, RepayTransBo repayTransBo) {
        StagePlan stagePlan = context.getStagePlans().get(0);
        boolean fundPayOff = StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus());
        Integer gracePeriod = context.getIncomePushDeadlineIntervalDays();
        String gracePeriodTime = context.getIncomePushDeadlineTime();
        if (fundPayOff) {
            return true;
        }
        // =============== 满足代偿和回购的，不推送 ==================
        Date repayDate = stagePlan.getRepayDate();
        Date currDate = new Date();
        // 切扣天数 判断
        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate, gracePeriodTime)) {
            log.info("还款入账,代偿不推送信息流{}", JSON.toJSONString(stagePlan));
            return true;
        }
        return false;
    }

    @Override
    public StandPushRepayCheckerType checkerType() {
        return StandPushRepayCheckerType.INCOME_PUSH_DEAD_LINE;
    }

}
