package cn.caijiajia.user.service;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserLockRegister;
import cn.caijiajia.user.domain.UserWeixinInfo;
import cn.caijiajia.user.mapper.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : zds
 * @date : 2023/1/6 下午 5:07
 */
@RunWith(MockitoJUnitRunner.class)
public class UserDeleteServiceTest extends BaseTest {

	@InjectMocks
	private UserDeleteService userDeleteService;

	@Mock
	private UserDao userDao;

	@Mock
	private UserAuthorizedDeviceMapper userAuthorizedDeviceMapper;

	@Mock
	private UserExtendInfoMapper userExtendInfoMapper;

	@Mock
	private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

	@Mock
	private UserLockRegisterMapper userLockRegisterMapper;

	@Mock
	private UserLoginRecordMapper userLoginRecordMapper;

	@Mock
	private UserMobileHashMapper userMobileHashMapper;

	@Mock
	private UserWeixinInfoMapper userWeixinInfoMapper;

	@Mock
	private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

	@Mock
	private SessionMapper sessionMapper;

	@Mock
	private LongSessionMapper longSessionMapper;


	@Test
	public void deleteUser(){
		Mockito.when(userDao.findOneByUid(ArgumentMatchers.any())).thenReturn(new User());
		Mockito.doNothing().when(userAuthorizedDeviceMapper).deleteAuthorizedDevice(ArgumentMatchers.any());
		Mockito.doReturn(0).when(userExtendInfoMapper).deleteByUid(ArgumentMatchers.any());
		Mockito.doReturn(0).when(userFirstLoginRecordMapper).deleteByUid(ArgumentMatchers.any());
		List<UserLockRegister> userLockRegisterList = new ArrayList<>();
		UserLockRegister register = new UserLockRegister();
		userLockRegisterList.add(register);
		Mockito.when(userLockRegisterMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userLockRegisterList);
		Mockito.doReturn(0).when(userLockRegisterMapper).deleteByPrimaryKey(ArgumentMatchers.any());
		Mockito.doReturn(0).when(userLoginRecordMapper).deleteByUid(ArgumentMatchers.any());
		Mockito.doReturn(0).when(userMobileHashMapper).deleteByUid(ArgumentMatchers.any());
		List<UserWeixinInfo> weixinInfoList = new ArrayList<>();
		UserWeixinInfo info = new UserWeixinInfo();
		weixinInfoList.add(info);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(weixinInfoList);
		Mockito.doReturn(0).when(userWeixinInfoMapper).deleteByPrimaryKey(ArgumentMatchers.any());
		Mockito.doReturn(0).when(thirdPartyUserGzhProxy).delWechatData(ArgumentMatchers.any());
		Mockito.doNothing().when(sessionMapper).deleteSessionByUid(ArgumentMatchers.any());
		Mockito.doReturn(0).when(longSessionMapper).deleteByUid(ArgumentMatchers.any());
		userDeleteService.deleteUser("1","");
	}

}
