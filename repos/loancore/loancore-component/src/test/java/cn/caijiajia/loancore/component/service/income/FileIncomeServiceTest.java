package cn.caijiajia.loancore.component.service.income;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.dal.dao.ILoanRechargeTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRechargeTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanRechargeTaskDaoImpl;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * 账务文件入账单测
 *
 * @author wangzhicheng
 **/
public class FileIncomeServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private FileIncomeService fileIncomeService;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private ZHXLoanRechargeTaskDaoImpl zhxLoanRechargeTaskDao;

    /**
     * 账务文件批次清理单测
     */
    @Test
    public void scheduleRetryFailFileTest(){
        // 账务文件重置任务状态
        List<LoanRechargeTaskDO> loanRechargeTaskDOS = readFileList("income/loan_recharge_task.json", LoanRechargeTaskDO.class);
        Mockito.when(daoFactory.getDao(ILoanRechargeTaskDao.class)).thenReturn(zhxLoanRechargeTaskDao);
        Mockito.when(zhxLoanRechargeTaskDao.findRechargeTaskList(Mockito.anyString(), Mockito.anyList())).thenReturn(loanRechargeTaskDOS);
        Mockito.doNothing().when(zhxLoanRechargeTaskDao).updateHandleStatus(Mockito.anyList(), Mockito.anyString());
        fileIncomeService.scheduleRetryFailFile("RD_JSYH_20250916_0", "N", "SUCCESS");
        List<LoanRechargeTaskDO> rechargeTaskList = zhxLoanRechargeTaskDao.findRechargeTaskList("RD_JSYH_20250916_0", Collections.singletonList("READY"));
        Assert.assertEquals(1, rechargeTaskList.size());
        Assert.assertEquals("READY", rechargeTaskList.get(0).getHandleStatus());
    }
}
