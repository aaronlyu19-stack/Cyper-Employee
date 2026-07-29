package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.bo.common.SupportCardInfoBo;
import cn.caijiajia.fundcore.bo.common.SupportCardListResultBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class DuxiaomanCardServiceImplTest extends BaseMockTest {

    @InjectMocks
    DuxiaomanCardServiceImpl service;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Test
    public void querySupportBankResp() {
        SupportCardListResultBo resultBo = new SupportCardListResultBo();
        List<SupportCardInfoBo> usableBanks = new ArrayList<>();
        usableBanks.add(SupportCardInfoBo.build().setBankName("SRCBANK"));
        resultBo.setUsableBanks(usableBanks);
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(resultBo);
        SupportBankListResult result = new SupportBankListResult();
        result.setStatus(StatusEnum.SUCCESS);
        QuerySupportBankResp.SupportBank supportBank = new QuerySupportBankResp.SupportBank();
        supportBank.setBankName("SRCBANK");
        result.setSupportBankList(Arrays.asList(supportBank));


        QuerySupportBankReq querySupportBankReq = new QuerySupportBankReq();
        CardBo cardBo = new CardBo();
        cardBo.setBankName("SRCBNKA");
        querySupportBankReq.setCardBos(Arrays.asList(cardBo));
        querySupportBankReq.setBankEnum(BankEnum.SRCBANK);

        service.querySupportBankResp(querySupportBankReq);

    }
}