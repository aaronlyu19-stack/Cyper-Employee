package cn.caijiajia.user.service;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.common.req.WeixinRegisterReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserWeixinInfo;
import cn.caijiajia.user.mapper.UserWeixinInfoMapper;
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
 * @date : 2023/1/6 下午 5:37
 */
@RunWith(MockitoJUnitRunner.class)
public class WeixinUserLoginServiceTest extends BaseTest {

	@InjectMocks
	private WeixinUserLoginService weixinUserLoginService;

	@Mock
	private UserWeixinInfoMapper userWeixinInfoMapper;

	@Mock
	private UserService userService;

	@Mock
	private UserDao userDao;

	@Test
	public void getWeixinUserInfo(){
		List<UserWeixinInfo> userWeixinInfos = new ArrayList<>();
		UserWeixinInfo info = new UserWeixinInfo();
		info.setBindStatus(true);
		userWeixinInfos.add(info);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfos);
		weixinUserLoginService.getWeixinUserInfo("1", "1");
	}
	@Test
	public void getWeixinUserInfos(){
		List<UserWeixinInfo> userWeixinInfos = new ArrayList<>();
		UserWeixinInfo info = new UserWeixinInfo();
		info.setBindStatus(true);
		userWeixinInfos.add(info);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfos);
		weixinUserLoginService.getWeixinUserInfos("1");
	}
	@Test
	public void getHbUserInfo(){
		List<UserWeixinInfo> userWeixinInfos = new ArrayList<>();
		UserWeixinInfo info = new UserWeixinInfo();
		info.setBindStatus(true);
		userWeixinInfos.add(info);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfos);
		Mockito.doReturn(null).when(userService).getUserInfo(ArgumentMatchers.any());
		weixinUserLoginService.getHbUserInfo("1");
	}
	@Test
	public void registerWeixinUser() throws Exception{
		Mockito.when(userService.getUserInfoByMobile(ArgumentMatchers.any())).thenReturn(null);
		UserVo userVo = new UserVo();
		userVo.setUid("111");
		Mockito.when(userService.register(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(userVo);
		Mockito.doNothing().when(userService).updateUserProfileNoToken(ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any(), ArgumentMatchers.any());
		List<UserWeixinInfo> userWeixinInfo = new ArrayList<>();
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfo);
		Mockito.doReturn(0).when(userWeixinInfoMapper).insertSelective(ArgumentMatchers.any());
		WeixinRegisterReq weixinRegisterReq = new WeixinRegisterReq();
		weixinRegisterReq.setUnionId("1");
		weixinUserLoginService.registerWeixinUser(weixinRegisterReq);
		UserWeixinInfo userWeixinInfo1 = new UserWeixinInfo();
		userWeixinInfo1.setBindStatus(false);
		userWeixinInfo.add(userWeixinInfo1);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfo);
		weixinUserLoginService.registerWeixinUser(weixinRegisterReq);
	}
	@Test
	public void unbind(){
		Mockito.when(userWeixinInfoMapper.updateByExampleSelective(ArgumentMatchers.any(), ArgumentMatchers.any())).thenReturn(1);
		weixinUserLoginService.unbind("1");
	}
	@Test
	public void weixinLogin() throws Exception{
		List<UserWeixinInfo> userWeixinInfos = new ArrayList<>();
		UserWeixinInfo info = new UserWeixinInfo();
		info.setBindStatus(true);
		userWeixinInfos.add(info);
		Mockito.when(userWeixinInfoMapper.selectByExample(ArgumentMatchers.any())).thenReturn(userWeixinInfos);
		weixinUserLoginService.getWeixinUserInfo("1", "1");
		Mockito.when(userDao.findOneByUid(ArgumentMatchers.any())).thenReturn(new User());
		weixinUserLoginService.weixinLogin("1", ArgumentMatchers.any(), ArgumentMatchers.any());
	}

}
