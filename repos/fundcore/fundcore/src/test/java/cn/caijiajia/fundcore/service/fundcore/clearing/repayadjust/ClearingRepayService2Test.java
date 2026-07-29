package cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

@Ignore
public class ClearingRepayService2Test extends BaseTest {

    @Autowired
    ClearingRepayService service;

    @Test
    public void repayStatusAdjust() {
        IncomeNotify incomeNotify = new IncomeNotify();
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMFR.name());
        incomeNotify.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        incomeNotify.setStageOrderNo("CH202306021000004");
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setStageNo(1);
        notifyPlan.setLeftAmount(10);
        notifyPlan.setStatus(StagePlanStatusEnum.LENDING.name());

        notifyPlans.add(notifyPlan);
        incomeNotify.setNotifyPlans(notifyPlans);
        service.repayStatusAdjust(incomeNotify);

    }

    @Test
    public void markPreActualLabel() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMFR.name());

        StagePlan stagePlan = new StagePlan();
        stagePlan.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlan.setStageOrderNo("CH202306021000004");
        stagePlan.setStageNo(1);
        service.markPreActualLabel(stagePlan, ClearingRepayLabelEnum.BUYBACK);

    }
}
