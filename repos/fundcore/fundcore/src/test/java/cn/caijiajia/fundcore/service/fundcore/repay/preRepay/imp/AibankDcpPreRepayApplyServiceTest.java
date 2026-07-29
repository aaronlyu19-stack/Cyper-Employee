package cn.caijiajia.fundcore.service.fundcore.repay.preRepay.imp;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.PreRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.when;



/**
 * @author machi
 */
public class AibankDcpPreRepayApplyServiceTest extends BaseMockTest {

    @InjectMocks
    private AibankDcpPreRepayApplyService service;

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void testPreRepayApply() {
        when(fundGatewayAdaptor.sendMsg(BankEnum.HRBANK.name(), TransCodeEnum.PRE_REPAY_APPLY,
                "", PreRepayResult.class)).thenReturn(PreRepayResult.builder().build());
        PreRepayResult repayResult = service.preRepayApply(RepayTransBo.builder().bank(BankEnum.HRBANK.name()).build());

        Assert.assertEquals(StatusEnum.SUCCESS, repayResult.getStatus());
    }
}