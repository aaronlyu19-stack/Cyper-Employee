package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.hbloandeal.bo.repay.RepayStatsInfo;
import cn.caijiajia.hbloandeal.cms.PendingRepayInfo;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.mainpage.UserRepayInfoHandler;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;


public class CMSPendingRepayInfoServiceTest extends BaseMockTest {

    @InjectMocks
    private CMSPendingRepayInfoService cmsPendingRepayInfoService;

    @Mock
    private UserRepayInfoHandler userRepayInfoHandler;

    @Test
    public void getPendingRepayInfo() {
        RepayStatsInfo repayStatsInfo = RepayStatsInfo.builder().hasPendingRepay(true).exceeded(true).exceededAmount(59999).build();
        when(userRepayInfoHandler.getRepayStatsInfoFromTradeOrder(Mockito.any())).thenReturn(repayStatsInfo);
        PendingRepayInfo repayInfo = cmsPendingRepayInfoService.getPendingRepayInfo("uid",2);
        Assert.assertEquals(repayInfo.getTitle(), "逾期待还");
    }

}