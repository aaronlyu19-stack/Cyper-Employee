package cn.caijiajia.channelcore.test.handler.account;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.account.QueryLimitHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.account.QueryLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.account.QueryLimitResponse;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.reflection.Whitebox;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @author xun.wang
 * @description QueryLimitHandlerService
 * @date 2020/7/17 5:56 下午
 */
@Ignore
public class QueryLimitHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private QueryLimitHandlerService queryLimitHandlerService;
    @Mock
    private IAccountService accountService;
    @Mock
    private UserInfoLocalService userInfoLocalService;
   @Test
    public void handle() throws Exception {
       QueryLimitRequest limitRequest=new QueryLimitRequest();

       AccountsResp accountsResp=new AccountsResp();
       accountsResp.setAvailableLimit(100000);

//       mockStatic(SpringContextHelper.class);//绕过静态类
//       when(SpringContextHelper.class,"getBean",any()).thenReturn(userInfoWrapMapper);//4.预设静态类返回值


       when(userInfoLocalService, "getUserByCuidAndChannel", any(), any()).thenReturn(new UserInfo());


       Whitebox.setInternalState(queryLimitHandlerService, "userInfoLocalService", userInfoLocalService);
//       Whitebox.setInternalState(queryLimitHandlerService, "accountService", accountService);

       when(accountService, "getAccount", any(), any()).thenReturn(accountsResp);


       QueryLimitResponse limitResponse= queryLimitHandlerService.handle(limitRequest);
       System.out.println("--------");
       System.out.println(JSONObject.toJSONString(limitResponse));
    }

}
