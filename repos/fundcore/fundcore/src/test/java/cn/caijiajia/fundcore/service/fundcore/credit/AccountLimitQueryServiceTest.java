package cn.caijiajia.fundcore.service.fundcore.credit;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.credit.AccountInfoResp;
import cn.caijiajia.fundcore.bo.lend.FundLendParamResp;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AccountLimitQueryServiceTest extends BaseMockTest {

    @InjectMocks
    AccountLimitQueryService service;
    @Mock
    private IObtainDataService obtainDataService;
    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Mock
    private LightAssetCreditService lightAssetCreditService;
    @Mock
    CreditAccessService creditAccessService;

    @Test
    public void getAccountInfo() {

        when(obtainDataService.obtainDate(any(), any(), any())).thenReturn(new JSONObject());

        CreditPreInfo creditPreInfo = new CreditPreInfo();
        creditPreInfo.setApplyNo("CH11111");
        when(creditAccessService.selectLatestRecord(anyString(), anyString())).thenReturn(creditPreInfo);

        AccountInfoResp accountInfoResp = new AccountInfoResp();
        accountInfoResp.setStatus(StatusEnum.SUCCESS);
        accountInfoResp.setAvailAmount(100);
        accountInfoResp.setRetCode("0000");
        accountInfoResp.setApproveAmount(100);
        accountInfoResp.setFundInterestRate(new BigDecimal("0.111"));
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(accountInfoResp);

        doNothing().when(creditInfoService).updateByPrimaryKeySelective(any());

        Map<String, List<String>> stringListMap = new HashMap<>();
        List<String> deniedCodeList = new ArrayList<>();
        deniedCodeList.add("0000");
        stringListMap.put(BankEnum.JDGOLDBAR.name(), deniedCodeList);
        when(configs.getCreditStatusDeniedCode()).thenReturn(stringListMap);

        CreditInfo creditInfo = new CreditInfo();
        creditInfo.setChannel(BankEnum.JDGOLDBAR.name());
        creditInfo.setUid("111111");
        service.getAccountInfo(creditInfo);
    }

    @Test
    public void saveRateLog() {
    }
}