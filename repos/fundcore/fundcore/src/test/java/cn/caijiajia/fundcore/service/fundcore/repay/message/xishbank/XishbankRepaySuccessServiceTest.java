package cn.caijiajia.fundcore.service.fundcore.repay.message.xishbank;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @author 胡彪
 * @date 2020-07-13
 */
public class XishbankRepaySuccessServiceTest extends BaseMockTest {

    @InjectMocks
    private XishbankRepaySuccessService xishbankRepaySuccessService;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private BizFlowFactory bizFlowFactory;


    @Test
    public void testStagePlanIsNull() {
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("1");
        repaySuccessInfo.setBank(BankEnum.XISHBANK);
        repaySuccessInfo.setStageList(Lists.newArrayList(1));

        Mockito.doReturn(null).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(0)).getFundcoreRepayGracePeriod();
    }

    @Test
    public void testStagePlanAllIsMargin() {
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("1");
        repaySuccessInfo.setBank(BankEnum.XISHBANK);
        repaySuccessInfo.setStageList(Lists.newArrayList(1));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), -3));
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);

        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);
        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stageOrderMapper, Mockito.times(0)).selectByOrderNo(Mockito.anyString());
    }


    @Test
    public void testStagePlanEarlyRepay() {
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("1");
        repaySuccessInfo.setBank(BankEnum.XISHBANK);
        repaySuccessInfo.setStageList(Lists.newArrayList(1));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 1));
        stagePlan.setTotalStage(6);
        stagePlan.setStageNo(1);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);

        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();

        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
        Mockito.verify(stagePlanService, Mockito.times(1)).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.verify(configs, Mockito.times(1)).getFundcoreRepayGracePeriod();
        Mockito.verify(stageOrderMapper, Mockito.times(0)).selectByOrderNo(Mockito.anyString());
    }

    @Test
    public void testStagePlanSettle() {

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHBANK.name());
        RepaySuccessInfo repaySuccessInfo = new RepaySuccessInfo();
        repaySuccessInfo.setOrderNo("1");
        repaySuccessInfo.setBank(BankEnum.XISHBANK);
        repaySuccessInfo.setStageList(Lists.newArrayList(1));

        StagePlan stagePlan = new StagePlan();
        stagePlan.setRepayDate(DateUtils.addDay(new Date(), 1));
        stagePlan.setTotalStage(6);
        stagePlan.setStageNo(6);
        List<StagePlan> stagePlans = Lists.newArrayList(stagePlan);

        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        Map hashMap = new HashMap();
        hashMap.put("XISHBANK", 1);
        Mockito.doReturn(hashMap).when(configs).getFundcoreRepayGracePeriod();
        Mockito.doReturn(stagePlans).when(stagePlanMapper).selectByExample(Mockito.any(StagePlanExample.class));
        Mockito.doReturn(stagePlans).when(stagePlanService).getStagePlans(Mockito.anyString(), Mockito.anyList());
        Mockito.doReturn(new StageOrder()).when(stageOrderMapper).selectByOrderNo(Mockito.anyString());

        Map hashMap1 = new HashMap();
        hashMap1.put("XISHBANK", "12");
        Mockito.doReturn(hashMap1).when(repayConfigs).getRepayBizkey();
        Mockito.doNothing().when(bizFlowFactory).createBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.anyMap(), Mockito.any(RepayTransBo.class));

        xishbankRepaySuccessService.doAfterStagePlanPayOff(repaySuccessInfo);
    }
}
