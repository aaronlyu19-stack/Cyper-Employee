package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class AllSupportBankCardServiceTest extends BaseMockTest {

    @InjectMocks
    AllSupportBankCardService service;

    @Test
    public void querySupportBankResp() {
        JSONArray supportBankCard = new JSONArray();
        supportBankCard.add("SRCBANK");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("SRCBANK", supportBankCard);
        when( configs.getCardSupportBanks()).thenReturn(jsonObject);
        SupportBankListResult result = new SupportBankListResult();
        result.setStatus(StatusEnum.SUCCESS);
        QuerySupportBankResp.SupportBank supportBank = new QuerySupportBankResp.SupportBank();
        supportBank.setBankName("SRCBANK");
        result.setSupportBankList(Arrays.asList(supportBank));


        QuerySupportBankReq querySupportBankReq = new QuerySupportBankReq();
        CardBo cardBo = new CardBo();
        querySupportBankReq.setCardBos(Arrays.asList(cardBo));
        querySupportBankReq.setBankEnum(BankEnum.SRCBANK);

        service.querySupportBankResp(querySupportBankReq);

    }
}