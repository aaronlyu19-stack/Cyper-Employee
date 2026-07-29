package cn.caijiajia.user.service;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.passplus.common.resp.PasswordVerificationResp;
import cn.caijiajia.passplus.feignclient.PassplusServiceFeignClient;
import cn.caijiajia.securityservice.common.req.LoginPasswordReq;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.feignDelegate.SecurityserviceFeignDelegator;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.security.GeneralSecurityException;

/**
 * @author : zds
 * @date : 2023/1/6 下午 6:15
 */
@RunWith(MockitoJUnitRunner.class)
public class LoginPasswordServiceTest extends BaseTest {
	@Mock
	private PassplusServiceFeignClient passplusServiceFeignClient;
	@Mock
	private SecurityserviceFeignDelegator securityserviceFeignDelegator;
	@Mock
	private Configs configs;
	@InjectMocks
	private LoginPasswordService loginPasswordService;

	@Test
	public void verifyLoginPassword(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.verifyLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			PasswordVerificationResp resp = new PasswordVerificationResp();
			resp.setCode(200);
			Mockito.when(passplusServiceFeignClient.verifyPassword(ArgumentMatchers.any())).thenReturn(resp);
			loginPasswordService.verifyLoginPassword(new LoginPasswordReq());
			Mockito.when(passplusServiceFeignClient.verifyPassword(ArgumentMatchers.any())).thenThrow(new HttpClientException(""));
			loginPasswordService.verifyLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}


	}
	@Test
	public void verifyLoginPasswordHttpClientException(){
		try {
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.when(passplusServiceFeignClient.verifyPassword(ArgumentMatchers.any())).thenThrow(new HttpClientException(""));
			loginPasswordService.verifyLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void verifyLoginPasswordGeneralSecurityException(){
		try {
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.when(passplusServiceFeignClient.verifyPassword(ArgumentMatchers.any())).thenThrow(new GeneralSecurityException(""));
			loginPasswordService.verifyLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void setLoginPassword(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void setLoginPasswordHttpClientException(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new HttpClientException("")).when(passplusServiceFeignClient).setPassword(ArgumentMatchers.any());
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void setLoginPasswordGeneralSecurityException(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new GeneralSecurityException("")).when(passplusServiceFeignClient).setPassword(ArgumentMatchers.any());
			loginPasswordService.setLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}

	@Test
	public void resetLoginPassword(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void resetLoginPasswordHttpClientException(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new HttpClientException("")).when(passplusServiceFeignClient).resetPassword(ArgumentMatchers.any());
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void resetLoginPasswordGeneralSecurityException(){

		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new GeneralSecurityException("")).when(passplusServiceFeignClient).resetPassword(ArgumentMatchers.any());
			loginPasswordService.resetLoginPassword(new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void modifyLoginPassword(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
		}catch (Exception e){
		    e.printStackTrace();
		}

	}
	@Test
	public void modifyLoginPasswordHttpClientException(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new HttpClientException("")).when(passplusServiceFeignClient).modifyPassword(ArgumentMatchers.any());
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
		}catch (Exception e){
			e.printStackTrace();
		}
	}
	@Test
	public void modifyLoginPasswordGeneralSecurityException(){
		try {
			PowerMockito.doReturn(0).when(configs).getPwdServiceMovePassplusSwitch();
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
			PowerMockito.doReturn(1).when(configs).getPwdServiceMovePassplusSwitch();
			Mockito.doThrow(new GeneralSecurityException("")).when(passplusServiceFeignClient).modifyPassword(ArgumentMatchers.any());
			loginPasswordService.modifyLoginPassword(new LoginPasswordReq(),new LoginPasswordReq());
		}catch (Exception e){
			e.printStackTrace();
		}
	}
}
