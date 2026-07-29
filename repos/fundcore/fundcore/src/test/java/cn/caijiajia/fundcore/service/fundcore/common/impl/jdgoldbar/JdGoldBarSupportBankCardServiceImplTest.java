package cn.caijiajia.fundcore.service.fundcore.common.impl.jdgoldbar;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class JdGoldBarSupportBankCardServiceImplTest extends BaseMockTest {
    @InjectMocks
    JdGoldBarSupportBankCardServiceImpl service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private CreditAccessService creditAccessService;

    @Test
    public void querySupportBankResp() {

        CreditPreInfo creditPreInfo = new CreditPreInfo();
        when(creditAccessService.selectLatestRecordByBank(anyString())).thenReturn(creditPreInfo);


        SupportBankListResult result = new SupportBankListResult();
        result.setStatus(StatusEnum.SUCCESS);
        QuerySupportBankResp.SupportBank supportBank = new QuerySupportBankResp.SupportBank();
        supportBank.setBankName("SRCBANK");
        result.setSupportBankList(Arrays.asList(supportBank));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);

        QuerySupportBankReq querySupportBankReq = new QuerySupportBankReq();
        querySupportBankReq.setBankEnum(BankEnum.AIBANK);
        CardBo cardBo = new CardBo();
        querySupportBankReq.setCardBos(Arrays.asList(cardBo));
        service.querySupportBankResp(querySupportBankReq);
    }
}