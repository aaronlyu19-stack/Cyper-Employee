package cn.caijiajia.user.service;

import cn.caijiajia.user.bo.WhiteListAccountConfig;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.mapper.LongSessionMapper;
import cn.caijiajia.user.mapper.SessionMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import junit.framework.TestCase;
import org.dozer.Mapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.Executor;

/**
 * @author : zds
 * @date : 2022/5/16 下午 4:02
 */
@RunWith(MockitoJUnitRunner.class)
public class LoginServiceTest extends TestCase {

	@InjectMocks
	private UserService userService;

	@Mock
	private UserDao userDao;

	@Mock
	private SessionMapper sessionMapper;

	@Mock
	private LongSessionMapper longSessionMapper;

	@Mock
	private Configs configs;

	@Mock
	private Mapper dozerMapper;

	@Mock
	private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

	@Mock
	private UserEventsProducer userEventsProducer;

	@Mock
	private Executor taskExecutor;

	@Test
	public void registAndLoginByMobile() {
		String mobile = "18546958482";
		User user = new User();
		user.setStatus(Meta.Status.NO_PASSWORD);
		user.setUid("xxxxxxuid");
		Mockito.when(userDao.findOneByMobileWithAllStatus(mobile)).thenReturn(user);
		Mockito.when(userDao.findOneByUid("xxxxxxuid")).thenReturn(user);
		Mockito.doNothing().when(sessionMapper).saveSession(ArgumentMatchers.any());
		Mockito.doReturn(0).when(configs).getUserTokenPwdKmsSwitch();
		Mockito.doReturn("nkbxj5e8hbOdH1cxLFgBxIBYDsg+JT1k").when(configs).getUserTokenPwd();
		Mockito.doReturn("nkbxj5e8hbOdH1cxLFgBxIBYDsg+JT1k").when(configs).getTrustTokenPwd();
		WhiteListAccountConfig config = new WhiteListAccountConfig();
		config.setAppSet(new HashSet<>());
		config.setUidSet(new HashSet<>());
		Mockito.doReturn(config).when(configs).getWhiteListAccountConfig();
		Mockito.doReturn(0).when(configs).getTrustDeviceSwitch();

		Mockito.doNothing().when(longSessionMapper).saveSession(ArgumentMatchers.any());

		UserVo userVo = new UserVo();
		Mockito.doReturn(userVo).when(dozerMapper).map(user, UserVo.class);
		Mockito.doReturn(new ArrayList<>()).when(thirdPartyUserGzhProxy).getBindFromByUid("xxxxxxuid", Meta.BindStatus.BIND.getCode());
		Mockito.doNothing().when(userEventsProducer).sendLoginMsg(ArgumentMatchers.any());
		Mockito.doNothing().when(taskExecutor).execute(ArgumentMatchers.any());
		try {
			userService.register(mobile, new DeviceInfo(), null);
			userService.loginByUid("xxxxxxuid", new DeviceInfo(), "xx", null);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


}
