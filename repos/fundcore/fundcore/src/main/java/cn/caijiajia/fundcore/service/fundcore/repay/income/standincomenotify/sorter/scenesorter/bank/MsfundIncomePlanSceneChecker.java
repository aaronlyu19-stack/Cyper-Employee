package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.bank;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyCommonMethodsService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.CommIncomePlanSceneChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class MsfundIncomePlanSceneChecker extends CommIncomePlanSceneChecker {


    @Autowired
    private TransLogService transLogService;

    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
        return super.checkAbleIncomeByOrder(context);
    }

    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context) {
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        StagePlan stagePlan = stage2PlanMap.get(stageIncomePlanBo.getStageNo());
        Pair<Boolean, Boolean> fundPayOff2DebtRepay = standIncomeHelper.checkFundPayOff2DebtRepay(stagePlan, context.getIncomeRule());
        Boolean fundNotPayOff = !fundPayOff2DebtRepay.getLeft();
        if (fundNotPayOff) {
            try {
                StageOrder order = context.getStageOrder();
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria()
                        .andStageOrderNoEqualTo(order.getStageOrderNo())
                        .andTransTypeIn(Arrays.asList(TransType.REPAY.name(), TransType.INCOME.name()));
                List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
                if (CollectionUtils.isNotEmpty(transLogs)) {
                    fundNotPayOff = transLogs.stream().noneMatch(v -> {
                        if (TransResultStatus.UNKNOWN.name().equals(v.getResult()) || (TransResultStatus.SUCCESS.name().equals(v.getResult()))) {
                            Integer stageNo = stageIncomePlanBo.getStageNo();
                            return v.getBeginStage() <= stageNo && stageNo <= v.getEndStage();
                        }
                        return false;
                    });
                }
            } catch (Exception e) {
                log.warn("StandIncomeNotifyHandler,资方【{}】校验transLog分期异常,{}", context.getBank(),JSONObject.toJSONString(stageIncomePlanBo));
            }
        }
        return Pair.of(fundNotPayOff, fundPayOff2DebtRepay.getRight());
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        List<String> banks = new ArrayList<>();
        banks.add(BankEnum.MSFUND.name());
        banks.add(BankEnum.SJBANK.name());
        return banks.contains(context.getBank());
    }
}
