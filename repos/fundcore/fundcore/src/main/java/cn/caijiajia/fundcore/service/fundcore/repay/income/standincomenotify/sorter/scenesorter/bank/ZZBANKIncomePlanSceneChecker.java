package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.bank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyCommonMethodsService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.CommIncomePlanSceneChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;
import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;

/**
 * 郑州银行入账检查器
 *
 * @author huchen
 * @date 2025/12/23
 */
@Slf4j
@Component
public class ZZBANKIncomePlanSceneChecker extends CommIncomePlanSceneChecker {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    IncomeNotifyCommonMethodsService commonMethodsService;

    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
        recordTransLog(context.getIncomeNotify(), context.getStageOrder());
        return Pair.of(false, false);
    }

    /**
     * 记录传输日志
     *
     * @param incomeNotify incomeNotify
     * @param order 订单
     */
    public void recordTransLog(IncomeNotify incomeNotify, StageOrder order) {
        boolean onlineByChannel = commonMethodsService.isOnlineByChannel(incomeNotify);
        // 线上有repay 记录 无需记录income
        if (!onlineByChannel) {
            TransLog transLog = new TransLog();
            transLog.setCardNo(Objects.isNull(incomeNotify.getCardNo()) ? order.getLendCardNo() : incomeNotify.getCardNo());
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(incomeNotify.getBizSerial());
            transLog.setTransType(TransType.INCOME.toString());
            transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
            transLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
            transLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
            transLog.setResult(TransResultStatus.SUCCESS.name());
            transLog.setUid(incomeNotify.getUid());
            transLog.setAmount(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
            transLog.setBank(incomeNotify.getBank());
            transLog.setDeductChannel(incomeNotify.getDeductChannel());
            transLog.setRespInfo(JSON.toJSONString(incomeNotify));
            transLog.setAssetId(order.getAssetId());
            transLog.setSubTransType(OFFLINE.name());
            transLog.setCreatedAt(incomeNotify.getRepaymentDate() != null ? incomeNotify.getRepaymentDate() : new Date());
            transLogService.insertSelective(transLog);
        }

    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        List<String> banks = new ArrayList<>();
        banks.add(BankEnum.ZZBANK.name());
        return banks.contains(context.getBank());
    }
}
