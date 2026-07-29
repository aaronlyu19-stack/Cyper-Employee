package cn.caijiajia.channelcore.test.handler.account;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.account.QueryLimitHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.account.QueryLimitRequest;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:39
 */
@Ignore
public class QueryLimitTest extends PowerMockBaseTest {
    @InjectMocks
    private QueryLimitHandlerService queryLimitHandlerService;

    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private IAccountService iAccountService;
    @Test
    public void handle() throws Exception {
        when(userInfoLocalService, "getUserByCuidAndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "getUserMd5AndChannel" ,any(),any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "insert" ,any()).thenReturn(1);
        when(userInfoLocalService, "insertSelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "selectByPrimaryKey" ,any()).thenReturn(new Object());
        when(userInfoLocalService, "updateByPrimaryKeySelective" ,any()).thenReturn(1);
        when(userInfoLocalService, "updateByPrimaryKey" ,any()).thenReturn(1);
        when(iAccountService, "getAccount" ,any(),any()).thenReturn(new AccountsResp());
        when(iAccountService, "getAccounts" ,any(),any()).thenReturn(Lists.newArrayList());
        queryLimitHandlerService.handle(new QueryLimitRequest());
    }
}

