package cn.caijiajia.user.service;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.UserRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

/**
 * 单测
 * @author : zds
 * @date : 2024/7/11 15:47
 */
@RunWith(MockitoJUnitRunner.class)
public class UserRegistryServiceTest extends BaseTest {
	@InjectMocks
	private UserRegistryService userRegistryService;

	@Mock
	private UserRegistryDao userRegistryDao;

	@Test
	public void getUserRegistryTest(){
		Mockito.when(userRegistryDao.getOneByUid("111")).thenReturn(new UserRegistry());
		userRegistryService.getUserRegistry("111");
	}

}
