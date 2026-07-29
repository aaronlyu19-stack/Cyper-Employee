package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.loanutil.enums.BankEnum;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

public class MibankRepayTrialChannelCustomTest extends BaseMockTest {

    @InjectMocks
    private MibankRepayTrialChannelCustom custom;
    @Mock
    private CommonRepayTrialService commonRepayTrialService;

    @Test
    public void testGetRepayTrial() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("fund");
        stageOrder.setLoanReceiptNo("test");
        stageOrder.setUid("uid");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayTransBo transBo = mock(RepayTransBo.class);

        RepayTrialResp repayTrialResp = new RepayTrialResp();
        repayTrialResp.setStatus(StatusEnum.SUCCESS);
        repayTrialResp.setTrialAmount(new BigDecimal(100));

        try {
            custom.getRepayTrial(anyString());
        }catch (Exception e){
        }

        RepayTransBo bo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .settle(true)
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .build();
        when(commonRepayTrialService.repayTrialV2(bo)).thenReturn(repayTrialResp);
        custom.getRepayTrial(anyString());
    }

    @Test
    public void testGetBank() {
        BankEnum bank = custom.getBank();
        Assert.assertEquals(bank,BankEnum.MIBANK);
    }
}