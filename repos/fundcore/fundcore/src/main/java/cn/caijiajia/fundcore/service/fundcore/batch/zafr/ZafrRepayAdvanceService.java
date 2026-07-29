package cn.caijiajia.fundcore.service.fundcore.batch.zafr;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.LimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.zafr.ZafrIncomeNotifyService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ZafrRepayAdvanceService extends LimitQueryService {
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private ZafrIncomeNotifyService zafrIncomeNotifyService;
    @Autowired
    private TransLogService transLogService;

    @Override
    public Integer getCount(Date date) {
        return stagePlanMapper.countByExample(createStagePlanExample(date));
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        StagePlanExample stagePlanExample = createStagePlanExample(date);
        stagePlanExample.setOrderByClause("id limit " + begin + "," + limit);
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        stagePlans.forEach(this::incomeNotify);
    }

    @Override
    public Integer limit() {
        return 500;
    }

    public void execute(Date date) {
        execute0(date);
    }

    private StagePlanExample createStagePlanExample(Date date) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateEqualTo(date)
                .andHbRepaidTimeLessThan(date)
                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.toString())
                .andHbPreStatusEqualTo(RepayCheckEnum.REPAY_ADVANCE.name())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }

    private void incomeNotify(StagePlan stagePlan) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stagePlan.getStageOrderNo())
                .andBeginStageGreaterThanOrEqualTo(stagePlan.getStageNo())
                .andEndStageLessThanOrEqualTo(stagePlan.getStageNo())
                .andTransTypeEqualTo(RepayCheckEnum.REPAY_ADVANCE.toString());
        List<TransLog> transLogList = transLogService.selectTransLogs(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogList)) {
            TransLog transLog = transLogList.get(0);
            if (transLog.getRespInfo() != null) {
                IncomeNotify incomeNotify = buildIncomeNotify(stagePlan, transLog.getRespInfo());
                log.info("众安分润提前还款推送ZafrRepayAdvanceService-incomeNotify:{}", JSONObject.toJSONString(incomeNotify));
                if (incomeNotify != null) {
                    zafrIncomeNotifyService.incomeNotify(incomeNotify);
                }
            }
        }
    }

    private IncomeNotify buildIncomeNotify(StagePlan stagePlan, String respInfo) {
        IncomeNotify incomeNotify = JSONObject.parseObject(respInfo, IncomeNotify.class);
        List<Integer> planNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
        if (planNos.size() == 1) {
            if (planNos.get(0).equals(stagePlan.getStageNo())) {
                return incomeNotify;
            }
        }
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        Integer repayAmt = 0;
        for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
            if (stagePlan.getStageNo().equals(notifyPlan.getStageNo())) {
                notifyPlans.add(notifyPlan);
                repayAmt += notifyPlan.getRealRepayAmount();
            }
        }

        if (CollectionUtils.isNotEmpty(notifyPlans)) {
            incomeNotify.setNotifyPlans(notifyPlans);
            incomeNotify.setShuheAmount(repayAmt);
            incomeNotify.setBankAmount(repayAmt);
            return incomeNotify;
        }
        return null;
    }
}
