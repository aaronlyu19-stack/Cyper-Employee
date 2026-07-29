package cn.caijiajia.fundcore.service.fundcore.batch.xishbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank.XishbankRepaySuccessService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * @author 胡彪
 * @date 2020-07-17
 */
public class XishbankOfflineRepayServiceTest extends BaseMockTest {
    @InjectMocks
    private XishbankOfflineRepayService xishbankOfflineRepayService;
    @Mock
    private XishbankRepaySuccessService xishbankRepaySuccessService;

    @Test
    public void testNewPipelineTask(){

        DbKeyThreadlocalStore.setBankThreadLocal("AIBANK");
        Mockito.doReturn(new StageOrder()).when(stageOrderService).getStageOrderByStageOrderNo(Mockito.anyString());
        Mockito.doNothing().when(xishbankRepaySuccessService).doAfterStagePlanPayOff(Mockito.any(RepaySuccessInfo.class));
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("12");
        xishbankOfflineRepayService.newPipelineTask(stagePlan);
        Mockito.verify(xishbankRepaySuccessService,Mockito.times(1)).doAfterStagePlanPayOff(Mockito.any(RepaySuccessInfo.class));
        Mockito.verify(stageOrderService,Mockito.times(1)).getStageOrderByStageOrderNo(Mockito.anyString());
    }
}
