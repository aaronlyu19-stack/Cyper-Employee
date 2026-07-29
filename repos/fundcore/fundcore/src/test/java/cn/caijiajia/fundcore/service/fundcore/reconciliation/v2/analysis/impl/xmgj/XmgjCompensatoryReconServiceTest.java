package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj;

import cn.caijiajia.bankgateway.common.constant.ReconType;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class XmgjCompensatoryReconServiceTest extends BaseMockTest {

    @InjectMocks
    private XmgjCompensatoryReconService xmgjCompensatoryReconService;

    @Test
    public void testGetBank() {
        xmgjCompensatoryReconService.getBank();
    }

    @Test
    public void testGetFreeFeeDays() {
        Map<String,Integer> map = new HashMap<>();
        map.put(BankEnum.XMGJBANK.name(),3);
        Mockito.doReturn(map).when(configs).getFundcoreRepayGracePeriod();
        Integer res = xmgjCompensatoryReconService.getFreeFeeDays();
        Assert.assertEquals(res,new Integer(3));

        Mockito.doReturn(null).when(configs).getFundcoreRepayGracePeriod();
        Integer res1 = xmgjCompensatoryReconService.getFreeFeeDays();
        Assert.assertEquals(res1,new Integer(3));
    }

    @Test
    public void testGetHbNeedCompensatoryAmount() {
        StagePlan stagePlan = new StagePlan();
        stagePlan.setActualAmount(100);
//        Mockito.doReturn(100).when(xmgjCompensatoryReconService).getHbNeedCompensatoryAmount(stagePlan);
        Integer amount = xmgjCompensatoryReconService.getHbNeedCompensatoryAmount(stagePlan);
        Assert.assertEquals(amount,new Integer(100));
    }

    @Test
    public void testAssembFileName(){
        xmgjCompensatoryReconService.assembFileName("20210111", ReconType.LOAN.name());
    }

}