package cn.caijiajia.fundcore.service.fundcore.batch.zybank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zybank.ZybankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZyBankPushCompServiceTest extends BaseMockTest {

    @InjectMocks
    ZyBankPushCompService service;
    @Mock
    private ZybankRepaySuccessService zybankRepaySuccessService;
    @Mock
    private ClearingRepayService clearingRepayService;
    @Test
    public void execute() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFund("ZYBANK");
        stagePlan.setStageOrderNo("CH111");
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.ZYBANK.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
        when(stagePlanMapper.updateByPrimaryKeySelective(any())).thenReturn(1);

        doNothing().when(zybankRepaySuccessService).newPipelineTask(any(), any());

        doNothing().when(clearingRepayService).markPreActualLabel(anyString(), anyString(), any(), any());

        service.execute(new Date());
    }
}