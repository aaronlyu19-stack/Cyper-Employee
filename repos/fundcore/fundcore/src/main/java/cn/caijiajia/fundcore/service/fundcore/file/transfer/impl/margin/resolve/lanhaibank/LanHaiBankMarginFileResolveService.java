package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve.lanhaibank;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve.IMarginFileResolveService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.lanhaibank.LanHaiBankRepayFileResolveService.LANHAIBANK_ASSET_ID;

/**
 * @Author wuhw
 * @Date 2022-05-04 14:23
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(BankEnum.LANHAIBANK)
public class LanHaiBankMarginFileResolveService implements IMarginFileResolveService {

    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public List<StagePlan> getMarginPlans(String bank, Date execDt) {


        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(bank, LANHAIBANK_ASSET_ID);
        String incomePushDeadlineTime = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime();
        Integer incomePushDeadlineIntervalDays = fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays();
        // 获取截止推送天数，也就是 D-1-截止推送天数 的日期
        DateTime compensateEndDate = new DateTime(execDt)
                .withTimeAtStartOfDay().minusDays(incomePushDeadlineIntervalDays);

        List<StagePlan> marginPlanList = new ArrayList<>();
        // 防止漏推，多往前拉取几天
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {

            // 获取还款日在截止推送天数当天，仍然处于 LENDING 的分期
            StagePlanCondition condition = StagePlanCondition.builder()
                    .hbStatus(StagePlanStatusEnum.LENDING.name())
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .repayDate(compensateEndDate.minusDays(i).toDate())
                    .build();

            marginPlanList.addAll(stagePlanService.listByCondition(condition));

            // 获取还款日在截止推送天数当天，对客结清的分期，然后过滤出时间上截止推送那一天符合代偿的分期
            condition = StagePlanCondition.builder()
                    .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .repayDate(compensateEndDate.minusDays(i).toDate())
                    .build();
            List<StagePlan> stagePlans = stagePlanService.listByCondition(condition);

            marginPlanList.addAll(stagePlans);
        }

        return marginPlanList;
    }

}
