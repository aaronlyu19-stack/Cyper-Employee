package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.margin.resolve;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 默认实现类
 *
 * @Author wuhw
 * @Date 2022-05-13 09:17
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultMarginFileResolveService implements IMarginFileResolveService {

    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<StagePlan> getMarginPlans(String bank, Date execDt) {
        DateTime compensateEndDate = new DateTime(execDt)
                .withTimeAtStartOfDay().minusDays(configs.getFundcoreRepayGracePeriod().get(bank));
        List<StagePlan> marginPlanList = new ArrayList<>();
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {

            StagePlanCondition condition = StagePlanCondition.builder()
                    .hbStatus(StagePlanStatusEnum.LENDING.name())
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .repayDate(compensateEndDate.minusDays(i).toDate())
                    .build();

            marginPlanList.addAll(stagePlanService.listByCondition(condition));
            condition = StagePlanCondition.builder()
                    .hbStatus(StagePlanStatusEnum.PAY_OFF.name())
                    .fundStatus(StagePlanStatusEnum.LENDING.name())
                    .repayDate(compensateEndDate.minusDays(i).toDate())
                    .hbRepaidTimeGreaterOrEqual(new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().toDate())
                    .build();
            //TODO 注意这里的时间是减了一天的，应该为当天的job执行时间
            marginPlanList.addAll(stagePlanService.listByCondition(condition));
        }

        if (BankEnum.YGXJCFC.name().equals(bank)) {
            if (!CollectionUtils.isEmpty(marginPlanList)) {
                List<Integer> idLists = Lists.transform(marginPlanList, StagePlan::getId);
                updateIsMargin(idLists);
            }
        }

        return marginPlanList;
    }

    /**
     * 为了后续的代偿后推送还款明细，先打代偿标
     *
     * @param idLists
     */
    private void updateIsMargin(List<Integer> idLists) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andIdIn(idLists)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setIsMargin(true);
        stagePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.name());
        stagePlanService.updateByExampleSelective(stagePlan, stagePlanExample);
    }
}
