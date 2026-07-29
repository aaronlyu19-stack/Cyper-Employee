package cn.caijiajia.fundcore.service.fundcore.common.impl.xwbank;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * @author liuchenglong
 * @date 2022/07/05/14:04
 */
public class XwbankQuerySupportBankCardServiceTest extends BaseMockTest {

    @InjectMocks
    private XwbankQuerySupportBankCardServiceImpl xwbankQuerySupportBankCardServiceImpl;

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void querySupportBankResp() {
        SupportBankListResult result = new SupportBankListResult();
        result.setStatus(StatusEnum.SUCCESS);
        QuerySupportBankResp.SupportBank supportBank = new QuerySupportBankResp.SupportBank();
        supportBank.setBankName("工商银行");
        result.setSupportBankList(Collections.singletonList(supportBank));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(result);


        QuerySupportBankReq querySupportBankReq = new QuerySupportBankReq();
        CardBo cardBo = new CardBo();
        cardBo.setBankName("工商银行");
        cardBo.setCardType(CardType.DEBIT);
        querySupportBankReq.setCardBos(Collections.singletonList(cardBo));
        querySupportBankReq.setBankEnum(BankEnum.XWBANK);

        QuerySupportBankResp resp = xwbankQuerySupportBankCardServiceImpl.querySupportBankResp(querySupportBankReq);

        Assert.assertEquals(resp.getSupportBanks().size(), 1);
        Assert.assertEquals(resp.getSupportBanks().get(0).getBankName(), "工商银行");
        Assert.assertEquals(resp.getSupportBanks().get(0).getIsSupport(), true);
    }
}
