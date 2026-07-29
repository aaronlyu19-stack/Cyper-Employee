package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.sncfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repay.resolve.IRepayFileResolveService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2022-04-24.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SNCFC)
public class SncfcRepayFileResolveService implements IRepayFileResolveService {

    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public List<StagePlan> getRepayPlans(Date execDt) {
        List<StagePlan> stagePlans = new ArrayList<>();
        // 宽限期
        Integer repayGracePeriod = configs.getFundcoreRepayGracePeriod().get(BankEnum.SNCFC.name());

        RepayRule repayRule = fundConfigService.getRepayRuleConfig(BankEnum.SNCFC.name(), "SNCFC_ZHX");
        // 切扣天数
        Integer gracePeriod = repayRule.getGracePeriod();


        List<StagePlan> compensatoryPlan = queryCompensatoryPlan(execDt, repayGracePeriod, gracePeriod);
        List<String> compensatoryOrderNo = compensatoryPlan.stream().map(StagePlan::getStageOrderNo).distinct().collect(Collectors.toList());
        List<StagePlan> normalRepayPlanList = queryNormalRepayPlan(execDt);
        if (CollectionUtils.isNotEmpty(normalRepayPlanList)) {
            Map<String, List<StagePlan>> planByOrderNo = normalRepayPlanList.stream().collect(Collectors.groupingBy(StagePlan::getStageOrderNo));

            for (Map.Entry<String, List<StagePlan>> entry : planByOrderNo.entrySet()) {
                StagePlan stagePlan = new StagePlan();
                String orderNo = entry.getKey();
                List<StagePlan> plans = entry.getValue();
                plans.sort(Comparator.comparingInt(StagePlan::getStageNo));
                StagePlan plan = plans.get(0);
                // 代偿的订单或者已经在切扣时间后的就不推送了
                if (compensatoryOrderNo.contains(orderNo) || DateUtils.compareDate(plan.getHbRepaidTime(), new DateTime(plan.getRepayDate()).plusDays(gracePeriod).toDate()) > 0) {
                    continue;
                }

                stagePlan.setStageOrderNo(orderNo);
                stagePlan.setStageNo(plan.getStageNo());
                stagePlans.add(stagePlan);
            }
        }
        for (StagePlan stagePlan : compensatoryPlan) {
            StagePlan plan = new StagePlan();
            String tempOrderNo = stagePlan.getStageOrderNo() + "-compensatory";
            plan.setStageOrderNo(tempOrderNo);
            plan.setStageNo(stagePlan.getStageNo());
            stagePlans.add(plan);
        }

        log.info("苏宁还款入账文件明细:{}", JSONObject.toJSONString(stagePlans));


        return stagePlans;
    }

    /**
     * 代偿的订单
     * @param execDt
     * @param repayGracePeriod
     * @return
     */
    private List<StagePlan> queryCompensatoryPlan(Date execDt, Integer repayGracePeriod, Integer gracePeriod) {
        DateTime compensateEndDate = new DateTime(execDt)
                .withTimeAtStartOfDay().minusDays(repayGracePeriod);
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
                    .hbRepaidTimeGreaterOrEqual(new DateTime(execDt).withTimeAtStartOfDay().toDate())
                    .build();
            marginPlanList.addAll(stagePlanService.listByCondition(condition));
        }
        return marginPlanList;
    }


    /**
     * 因为苏宁不支持提前推送，所有提前还当期的订单都到还款日推，也就是在还款日的第二天的文件中
     *
     * @param date
     * @return
     */
    private List<StagePlan> queryNormalRepayPlan(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
                .andRepayDateEqualTo(date)
                .andHbRepaidTimeLessThan(new DateTime(date).plusDays(1).withTimeAtStartOfDay().toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);

        stagePlans.addAll(queryCompensateRepayPlan(date));

        return stagePlans;
    }

    /**
     * 查询宽限期内还款分期
     *
     * @return
     */
    private List<StagePlan> queryCompensateRepayPlan(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name())
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name()).andHbRepaidTimeBetween(new DateTime(date).withTimeAtStartOfDay().toDate(),
                new DateTime(date).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }


}
