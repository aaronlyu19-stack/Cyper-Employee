package cn.caijiajia.fundcore.service.buyback;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.fundcorebo.BuybackBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class BuybackServiceTest extends BaseMockTest {
    @InjectMocks
    BuybackService buybackService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Test
    public void buybackApply() {

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(null);
        BuybackBo buybackBo = new BuybackBo();
        buybackBo.setBank(BankEnum.PSBCXJ.name());
        buybackService.buybackApply(buybackBo);

    }

    @Test
    public void buybackQuery() {

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(null);
        BuybackBo buybackBo = new BuybackBo();
        buybackBo.setBank(BankEnum.PSBCXJ.name());
        buybackService.buybackQuery(buybackBo);

    }
}