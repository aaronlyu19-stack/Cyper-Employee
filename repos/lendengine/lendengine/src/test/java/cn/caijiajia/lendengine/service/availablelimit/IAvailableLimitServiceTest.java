package cn.caijiajia.lendengine.service.availablelimit;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.common.req.LimitDetailReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class IAvailableLimitServiceTest extends BaseMockTest {

    @InjectMocks
    private AvailableLimitServiceImpl availableLimitService;

    @Mock
    private LoanWrapperService loanWrapperService;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private LendengineFunctions lendengineFunctions;

    @Mock
    private Configs configs;

    @Test
    public void test() {

        LimitDetailReq req = LimitDetailReq.builder().uid("abc").build();
        Mockito.when(loanWrapperService.getCustomerByUid(Mockito.anyString())).thenReturn(null);

        List<Account> accounts = Lists.newArrayList();
        ArrayList<String> businessTypes = Lists.newArrayList(PayBusinessTypeEnum.BALANCE_TRANSFER.name(),
                PayBusinessTypeEnum.TRAFFIC_TRANSFER.name(),
                PayBusinessTypeEnum.CASH.name(),
                PayBusinessTypeEnum.TT_CASH.name(),
                PayBusinessTypeEnum.CREDIT_TRANSACTION.name(),
                PayBusinessTypeEnum.HUGE_LOAN.name(),
                PayBusinessTypeEnum.ENJOY_PAY.name(),
                PayBusinessTypeEnum.BUSINESS_LOAN.name());
        for (String businessType : businessTypes) {
            Account account = new Account();
            account.setAvailableLimit(10000);
            account.setLimit(1000);
            account.setBusinessType(businessType);
            account.setCreatedAt(new Date());
            account.setCustomerNo("abc");
            account.setMobile("110");
            account.setName("高富帅");
            account.setUid("abc");
            account.setIdentificationNo("3422221");
            account.setFeeRateInfoList(Lists.newArrayList());
            accounts.add(account);
        }
        Mockito.when(safetyRpc.getAccounts(Mockito.anyString(), Mockito.any())).thenReturn(accounts);


//        LimitDetailOutput output = availableLimitService.calcLimitDetail(req);
//        Assert.assertNotNull(output);


        businessTypes.add(BusinessTypeEnum.API_ASSET.name());
        AvailableLimitInput input = new AvailableLimitInput();
        input.setAvailableLimit(1000);
        input.setAccountType(BusinessTypeEnum.API_ASSET.name());
        input.setUid("abc");
        input.setAssetBank(BankEnum.SGFQ.name());
        input.setAssetProductId(BankEnum.SGFQ.name());
        input.setBizType(BizTypeCode.API_ASSET);
        Mockito.when(configs.getQueryAccountBizType()).thenReturn(Lists.newArrayList(BusinessTypeEnum.API_ASSET.name()));
        Mockito.when(lendengineFunctions.isQueryAccountBizType(BusinessTypeEnum.API_ASSET.name())).thenReturn(true);
        availableLimitService.calcAvailableLimit(input);


    }
}
