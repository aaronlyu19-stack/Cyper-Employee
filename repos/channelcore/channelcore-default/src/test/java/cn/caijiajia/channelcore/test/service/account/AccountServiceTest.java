package cn.caijiajia.channelcore.test.service.account;

import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class AccountServiceTest extends PowerMockBaseTest {
@InjectMocks
private AccountServiceImpl accountServiceImpl;

    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private LoanDelegator loanDelegator;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void getAccounts() throws Exception {
    accountServiceImpl.getAccounts("",Lists.newArrayList());
    }
    @Test
    public void getAccount() throws Exception {
    accountServiceImpl.getAccount("","");
    }
}

