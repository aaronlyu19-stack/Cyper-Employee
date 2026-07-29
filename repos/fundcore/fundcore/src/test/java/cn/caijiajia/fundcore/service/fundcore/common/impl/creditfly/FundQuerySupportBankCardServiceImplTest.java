package cn.caijiajia.fundcore.service.fundcore.common.impl.creditfly;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class FundQuerySupportBankCardServiceImplTest extends BaseMockTest {

    @InjectMocks
    FundQuerySupportBankCardServiceImpl service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void querySupportBankResp() {

        SupportBankListResult result = new SupportBankListResult();
        result.setStatus(StatusEnum.SUCCESS);
        QuerySupportBankResp.SupportBank supportBank = new QuerySupportBankResp.SupportBank();
        supportBank.setBankName("SRCBANK");
        result.setSupportBankList(Arrays.asList(supportBank));

        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        QuerySupportBankReq querySupportBankReq = new QuerySupportBankReq();
        CardBo cardBo = new CardBo();
        querySupportBankReq.setCardBos(Arrays.asList(cardBo));
        querySupportBankReq.setBankEnum(BankEnum.SRCBANK);
        service.querySupportBankResp(querySupportBankReq);

    }
}