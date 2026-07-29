package cn.caijiajia.repayfront.client;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/19 15:00
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AccountBalanceClientTest {

    @InjectMocks
    private AccountBalanceClient accountBalanceClient;
    @Mock
    private AccountBalanceFeignClient accountbalancefeignclient;

    @Test
    public void jTest() {
        Mockito.when(accountbalancefeignclient.listBalances(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(null);
        accountBalanceClient.getAccount("", AccountTypeEnum.DEBIT, Lists.newArrayList());

        Mockito.when(accountbalancefeignclient.listBalances(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(GetBalanceResp.builder().build()));
        accountBalanceClient.getAccount("", AccountTypeEnum.DEBIT, Lists.newArrayList());

    }


}
