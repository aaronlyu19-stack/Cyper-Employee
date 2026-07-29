package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundrecon.utils.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDate;

/**
 * 平安的特殊处理逻辑，走资方扣款成功后，还需要调用资方的入账接口，此时资方的状态已经payoff，需要过滤掉已经过了宽限期的分期。再推送资方
 *
 * Created by huangshimin on 2023-01-05.
 */
@Slf4j
@Service
@SupportBank(BankEnum.PACFC)
public class PacfcIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {


    @Override
    public void filterIsMarginPlanPersonalizedHandler(List<StagePlan> stagePlans, Integer gracePeriod, IncomeNotify incomeNotify) {
        List<Integer> integerList = stagePlans.stream().filter(plan -> isMargin(plan, gracePeriod, incomeNotify.getRepaymentDate())).map(StagePlan::getStageNo).collect(Collectors.toList());
        log.info("{}平安剔除已过切扣日的分期:{}", incomeNotify.getStageOrderNo(), JSONObject.toJSONString(integerList));
        incomeNotify.getNotifyPlans().removeIf(p -> integerList.contains(p.getStageNo()));
    }

    public boolean isMargin(StagePlan stagePlan, int gracePeriodOrRepo, Date repaymentDate) {
        // 应还款日
        LocalDate repayDate = date2LocalDate(stagePlan.getRepayDate());
        // 1.还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        // 2.还款时间+回购天数，回购当天过后，开始回购
        LocalDateTime lastRepayDateTime = LocalDateTime.of(repayDate.plusDays(gracePeriodOrRepo), LocalTime.MAX);
        // 代偿或回购，无需通知资方
        //这里的时间从当前时间now -> 改为取RE通知资金用户的还款时间
        return LocalDateUtils.dateToLocalDateTime(repaymentDate).isAfter(lastRepayDateTime);
    }
}
