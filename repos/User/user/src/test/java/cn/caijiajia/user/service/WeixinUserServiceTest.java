package cn.caijiajia.user.service;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.wxgateway.feignclient.WxgatewayFeignClient;
import cn.caijiajia.wxgateway.feignclient.resp.InternalAppResp;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;

/**
 * @author : zds
 * @date : 2022/5/17 下午 2:51
 */
@RunWith(MockitoJUnitRunner.class)
public class WeixinUserServiceTest extends BaseTest {

	@InjectMocks
	private WeixinUserService weixinUserService;

	@Mock
	private UserService userService;

	@Mock
	private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

	@Mock
	private Configs configs;

	@Mock
	private WxgatewayFeignClient wxgatewayFeignClient;

	@Mock
	private UserEventsProducer eventsProducer;

	@Test
	public void bind() throws Exception{
		User user = new User();
		user.setUid("xxx");
		Mockito.doReturn(user).when(userService).verifyLoginPwd(any(), any());
		Mockito.doReturn("xxuid").when(userService).generateSessionId(any());
		Mockito.doReturn("user").when(userService).generateLongSessionId(any(), null);

		Mockito.doReturn(0).when(thirdPartyUserGzhProxy).countBindByUidAndBindFrom(any(), any(), any());
		InternalAppResp resp = new InternalAppResp();
		resp.setAppId("11");
		Mockito.doReturn(resp).when(wxgatewayFeignClient).getInternalApp(any());
		Mockito.doNothing().when(eventsProducer).sendWeixinBindAccount(any(), any(), any(),any());

		weixinUserService.bind("1","1", "2", "1", "2");
	}

}
