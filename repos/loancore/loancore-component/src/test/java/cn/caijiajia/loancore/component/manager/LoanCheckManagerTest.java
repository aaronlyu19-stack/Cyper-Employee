package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/11 6:38 PM
 */
public class LoanCheckManagerTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanCheckManager loanCheckManager;
    @Spy
    private LogMonitorService logMonitorService;
    @Spy
    private ConfigsProxy configs;


    @Test
    public void checkLoan() {
        ReflectionTestUtils.setField(loanCheckManager, "logMonitorService", logMonitorService);
        ReflectionTestUtils.setField(logMonitorService, "configs", configs);

        LoanDO loanDO = new LoanDO();
        List<TermDO> termDOList = Lists.newArrayList();
        loanDO.setBillNo("CH2013213123");
        loanDO.setLoanTerm(3);
        loanDO.setLoanPrin(30000);
        loanDO.setSchdTotalAmt(33300);
        loanDO.setPaidAmt(26700);
        loanDO.setUnpaidAmt(6600);
        loanDO.setWithdrawDate(LocalDate.now());
        for (int i = 0; i < 3; i++) {
            TermDO termDO = new TermDO();
            termDO.setTermNo(i + 1);
            termDO.setTermId(loanDO.getBillNo() + "_" + i);
            termDO.setOrigSchdPrin(10000);
            termDO.setSchdTotalPrin(10000);
            termDO.setPaidPrin(8000);
            termDO.setUnpaidPrin(2000);

            termDO.setOrigSchdInt(1000);
            termDO.setSchdTotalInt(800);
            termDO.setPaidInt(800);
            termDO.setAdjInt(150);
            termDO.setCoupInt(50);

            termDO.setOrigSchdGuarFee(100);
            termDO.setSchdTotalGuarFee(100);
            termDO.setUnpaidGuarFee(100);

            termDO.setOrigSchdPen(100);
            termDO.setSchdTotalPen(100);
            termDO.setPaidPen(100);

            termDO.setOrigSchdComp(100);
            termDO.setSchdTotalComp(100);
            termDO.setUnpaidComp(100);

            termDO.setOrigSchdLateFee(100);
            termDO.setAdjLateFee(100);
            termDOList.add(termDO);

            termDO.setOrigSchdAmt(11400);
            termDO.setSchdTotalAmt(11100);
            termDO.setAdjAmt(250);
            termDO.setCoupAmt(50);
            termDO.setPaidAmt(8900);
            termDO.setUnpaidAmt(2200);

            termDO.setPmtDueDate(loanDO.getWithdrawDate().plusMonths(i+1));
        }
        loanCheckManager.checkLoan(loanDO, termDOList);
    }

    @Test
    public void checkLoanBO() {
    }
}