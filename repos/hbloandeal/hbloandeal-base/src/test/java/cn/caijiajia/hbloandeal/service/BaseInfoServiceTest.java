package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.baseinfo.BaseInfoService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountAddUpLimitService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/5/26 4:17 PM
 */
@Slf4j
public class BaseInfoServiceTest extends BaseMockTest {
    @InjectMocks
    private BaseInfoService baseInfoService;

    @Mock
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Mock
    private AccountAddUpLimitService accountAddUpLimitService;

    @Test
    public void queryUserInfo() {
        when(userApplyInfoDelegator.getUserApplyInfo(Mockito.any())).thenReturn(null);
        baseInfoService.queryUserInfo("123");
    }

    @Test
    public void queryAccountByBusinessType() {
        when(accountAddUpLimitService.getBusinessTypeAccount(Mockito.any(), Mockito.any())).thenReturn(null);
        try {
            baseInfoService.queryAccountByBusinessType("123","CASH");
        }catch (Exception e){
            log.info("异常",e);
        }
    }

    @Test
    public void queryAccountByBusinessTypeV2() {
        when(accountAddUpLimitService.getBusinessTypeAccount(Mockito.any(), Mockito.any())).thenReturn(new Account());
        baseInfoService.queryAccountByBusinessType("123","CASH");
    }

}
