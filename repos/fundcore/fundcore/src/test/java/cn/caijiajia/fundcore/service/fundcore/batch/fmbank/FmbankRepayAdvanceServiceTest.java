package cn.caijiajia.fundcore.service.fundcore.batch.fmbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class FmbankRepayAdvanceServiceTest extends BaseMockTest {

    @InjectMocks
    private FmbankRepayAdvanceService service;
    @Mock
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Mock
    private LoanIncomeInfoService loanIncomeInfoService;
    @Mock
    private RepayDetailLogService repayDetailLogService;

    @Test
    public void getCount() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void handle() {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUMIN.name());
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        RepayDetailLog repayDetailLog = new RepayDetailLog();
        repayDetailLog.setRepayAmount(110);
        repayDetailLog.setPrepaymentFee(1);
        repayDetailLog.setMerchantFee(1);
        repayDetailLog.setWarrantyFee(1);
        repayDetailLog.setInterest(1);
        repayDetailLog.setPrinciple(100);
        repayDetailLog.setRealRepayAmount(100);
        repayDetailLog.setFee(1);
        when(repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(anyString(),anyInt())).thenReturn(Arrays.asList(repayDetailLog));

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
        service.handle(new Date(), 1, 10);

    }

    @Test
    public void limit() {
    }

    @Test
    public void execute() {
    }
}