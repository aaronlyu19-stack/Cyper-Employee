package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @desc ：标准入账通用 检查器
 * @auth ：majc
 * @date ：2023/9/18
 **/
@Slf4j
@Component
public class StandIncomeChecker {

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StagePlanService stagePlanService;


    public static boolean checkBoolean(Boolean v1) {
        return Optional.ofNullable(v1).orElse(Boolean.FALSE).equals(Boolean.TRUE);
    }


    public boolean support(IncomeNotify incomeNotify) {
        Map<String, List<String>> grayIncomeNotifyBanks = repayConfigs.getGrayIncomeNotifyBanks();
        if (grayIncomeNotifyBanks.containsKey(incomeNotify.getBank())) {
            if (CollectionUtils.isNotEmpty(grayIncomeNotifyBanks.get(incomeNotify.getBank()))) {
                return grayIncomeNotifyBanks.get(incomeNotify.getBank()).stream().anyMatch(v -> incomeNotify.getUid().indexOf(v) == 0);
            }
            return true;
        }
        return false;
    }

    /**
     * 跨期提前还款校验逻辑
     *
     * 第一期不校验，最后一期还款也不校验。其他需要校验是否在当前账期日内提前还
     *
     * @param stagePlan
     * @return
     */
    public boolean checkInterTemporalRepayAdvance(StagePlan stagePlan, StagePlan prePlan) {
        if (!Objects.equals(1, stagePlan.getStageNo()) && !Objects.equals(stagePlan.getTotalStage(), stagePlan.getStageNo())) {
            StagePlan stagePlanByStage = prePlan == null ? stagePlanService.getStagePlanByStage(stagePlan.getStageOrderNo(), stagePlan.getStageNo() - 1) : prePlan;
            if (DateUtils.compareDate(new Date(), stagePlanByStage.getRepayDate()) <= 0) {
                log.warn("订单号:{},分期:{}, 属于跨期还款", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
                return true;
            }
        }
        return false;
    }

    /**
     * 放款日D+X日可提交提前还款入账推送逻辑
     *
     *    校验首期即可
     * @param bizDate
     * @param earlyRepayIntervalDaysAfterLendDate
     * @return
     */
    public boolean checkEarlyRepayPushIntervalDaysAfterLendDate(StagePlan stagePlan, Date bizDate, Integer earlyRepayIntervalDaysAfterLendDate) {
        if (Objects.equals(1, stagePlan.getStageNo()) && earlyRepayIntervalDaysAfterLendDate != null) {
            Date supportRepayDate = DateUtils.addDay(bizDate, earlyRepayIntervalDaysAfterLendDate);
            return DateUtils.compareDate(new Date(), supportRepayDate) < 0;
        }
        return false;
    }

}
