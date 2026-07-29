package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayChannelCustom;
import cn.caijiajia.fundcore.util.StagePlanStatusHelper;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class HrbbcfRepayChannelCustom implements IRepayChannelCustom {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private Configs configs;

    @Override
    public RepayChannelEnum getRepayChannel(PreRepayReq preRepayReq, Map<String, Integer> resultMap) {
        List<RepayReq.StagePlanBo> plans = preRepayReq.getStagePlans();
        if (plans.size() > 1) {
            plans.sort(Comparator.comparingInt(RepayReq.StagePlanBo::getStage));
        }
        try {
            List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(plans.get(0).getStageOrderNo());
            stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
            List<Integer> stageNos = Lists.transform(plans, RepayReq.StagePlanBo::getStage);
            boolean preStageIsPaid = preStageIsPaid(plans.get(0).getStageOrderNo(), plans.get(0).getStage());
            if (preStageIsPaid) {
                if (checkRepayableStageIsLending(stageNos, stagePlans)) {
                    StagePlan firstPlan = stagePlans.get(plans.get(0).getStage() - 1);
                    Integer overdueResult = specialOverdueHandle(resultMap, firstPlan);
                    // current time before grace days
                    if (overdueResult == null) {
                        return RepayChannelEnum.PAYMENT_SPLIT_ACCOUNT;
                    }
                }
                return RepayChannelEnum.PAYMENT_SPLIT_ACCOUNT;
            }
            throw CommonExceptionFactory.existUnSyncRepayInfoException;
        } catch (Exception ex) {
            log.warn("preRepay返回异常，req{}", JSONObject.toJSONString(preRepayReq), ex);
            throw ex;
        }
    }


    // check if previous stage have been paid
    private boolean preStageIsPaid(String orderNo, Integer stageNo) {
        if (stageNo.intValue() == 1) {
            return true;
        }
        StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, stageNo - 1);
        return Optional.ofNullable(stagePlan).map(plan -> {
            StagePlanStatusHelper helper = StagePlanStatusHelper.valueOf(plan);
            return helper.fundSettle() && helper.hbSettle();
        }).orElse(false);
    }


    private Integer getGraceDay() {
        return configs.getFundcoreRepayGracePeriod().getOrDefault(DbKeyThreadlocalStore.getBankThreadLocal(), 0);
    }

    // check hb status and fund status of repayable stage is LENDING
    private boolean checkRepayableStageIsLending(List<Integer> stageNos, List<StagePlan> stagePlans) {
        List<StagePlan> collect = stagePlans.stream().filter(plan -> {
            if (stageNos.contains(plan.getStageNo())) {
                StagePlanStatusHelper helper = StagePlanStatusHelper.valueOf(plan);
                return helper.fundUnPaid() && helper.hbUnPaid();
            }
            return false;
        }).collect(Collectors.toList());
        return collect.size() == stageNos.size();
    }

    // check overdue, a little special, if in the grace period, considered to be normal repayment
    public Integer specialOverdueHandle(Map<String, Integer> resultMap, StagePlan stagePlan) {
        if (resultMap.containsKey(RepayCheckEnum.OVERDUE.name())) {
            // if map contains overdue, whether the grace period has been exceeded
            if (beforeGraceDay(stagePlan)) {
                resultMap.remove(RepayCheckEnum.OVERDUE.name());
            } else {
                return 0;
            }
        }
        return null;
    }

    private boolean beforeGraceDay(StagePlan stagePlan) {
        return DateTimeComparator.getInstance().compare(stagePlan.getRepayDate(), DateTime.now().plusDays(-1 - getGraceDay())) >= 0;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.HRBBCF;
    }
}
