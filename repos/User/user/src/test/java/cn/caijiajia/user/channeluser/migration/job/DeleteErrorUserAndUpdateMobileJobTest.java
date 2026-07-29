package cn.caijiajia.user.channeluser.migration.job;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.channeluser.migration.config.MigrationJobConfig;
import cn.caijiajia.user.channeluser.migration.service.OssStreamReaderResumeService;
import cn.caijiajia.user.configuration.SwitchConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * DeleteErrorUserAndUpdateMobileJob单元测试
 *
 * @author : claude
 * @date : 2025/11/12
 */
@RunWith(MockitoJUnitRunner.class)
public class DeleteErrorUserAndUpdateMobileJobTest extends BaseTest {

	@InjectMocks
	private DeleteErrorUserAndUpdateMobileJob job;

	@Mock
	private SwitchConfig switchConfig;

	@Mock
	private ChannelUserDao channelUserDao;

	private MigrationJobConfig jobConfig;

	@Before
	public void setUp() {
		jobConfig = new MigrationJobConfig();
		jobConfig.setJobName("DeleteErrorUserAndUpdateMobileJob");
	}

	/**
	 * 测试开关检查处理器 - 开关开启
	 */
	@Test
	public void testGetSwitchProcessor_SwitchOn() {
		// given
		when(switchConfig.getDeleteErrorUserAndUpdateMobileSwitch()).thenReturn(1);

		// when
		OssStreamReaderResumeService.SwitchProcessor processor = job.getSwitchProcessor(jobConfig);
	}

	/**
	 * 测试开关检查处理器 - 开关关闭
	 */
	@Test
	public void testGetSwitchProcessor_SwitchOff() {
		// given
		when(switchConfig.getDeleteErrorUserAndUpdateMobileSwitch()).thenReturn(0);

		// when
		OssStreamReaderResumeService.SwitchProcessor processor = job.getSwitchProcessor(jobConfig);
	}

	/**
	 * 测试正常流程 - 更新手机号并删除错误用户
	 */
	@Test
	public void testGetLineProcessor_Success() throws Exception {
		// given
		String line = "uid-1,uid-2,uid-3";

		ChannelUser firstUser = createChannelUser("uid-1", "13800138000", new Date(1000));
		ChannelUser secondUser = createChannelUser("uid-2", "13900139000", new Date(3000));
		ChannelUser thirdUser = createChannelUser("uid-3", "13700137000", new Date(2000));

		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-1")).thenReturn(firstUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-2")).thenReturn(secondUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-3")).thenReturn(thirdUser);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-1");
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-2");
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-3");
		// 应该用最新创建时间的用户手机号(secondUser)更新正常用户
		verify(channelUserDao, times(1)).updateMobileWithoutUpdatingTime(
			eq("SHHB"), eq("uid-1"), eq("13900139000"), any(Date.class));
		// 删除两个异常用户
		verify(channelUserDao, times(1)).deleteByChannelAndUid("SHHB", "uid-2");
		verify(channelUserDao, times(1)).deleteByChannelAndUid("SHHB", "uid-3");
	}

	/**
	 * 测试CSV行解析失败
	 */
	@Test
	public void testGetLineProcessor_ParseFailed() throws Exception {
		// given
		String invalidLine = "invalid";

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(invalidLine);

		// then
		verify(channelUserDao, never()).getOneByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试正常uid为空
	 */
	@Test
	public void testGetLineProcessor_UidIsBlank() throws Exception {
		// given
		String line = ",uid-2,uid-3";

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, never()).getOneByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试正常用户不存在
	 */
	@Test
	public void testGetLineProcessor_FirstUserNotExist() throws Exception {
		// given
		String line = "uid-1,uid-2,uid-3";
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-1")).thenReturn(null);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-1");
		verify(channelUserDao, never()).updateMobileWithoutUpdatingTime(
			anyString(), anyString(), anyString(), any(Date.class));
		verify(channelUserDao, never()).deleteByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试异常用户都不存在
	 */
	@Test
	public void testGetLineProcessor_ErrorUsersNotExist() throws Exception {
		// given
		String line = "uid-1,uid-2,uid-3";

		ChannelUser firstUser = createChannelUser("uid-1", "13800138000", new Date(1000));

		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-1")).thenReturn(firstUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-2")).thenReturn(null);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-3")).thenReturn(null);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, never()).updateMobileWithoutUpdatingTime(
			anyString(), anyString(), anyString(), any(Date.class));
		verify(channelUserDao, never()).deleteByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试只有一个异常用户存在
	 */
	@Test
	public void testGetLineProcessor_OnlyOneErrorUser() throws Exception {
		// given
		String line = "uid-1,uid-2,";

		ChannelUser firstUser = createChannelUser("uid-1", "13800138000", new Date(1000));
		ChannelUser secondUser = createChannelUser("uid-2", "13900139000", new Date(3000));

		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-1")).thenReturn(firstUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-2")).thenReturn(secondUser);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-1");
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "uid-2");
		// 应该用secondUser的手机号更新正常用户
		verify(channelUserDao, times(1)).updateMobileWithoutUpdatingTime(
			eq("SHHB"), eq("uid-1"), eq("13900139000"), any(Date.class));
		// 只删除一个异常用户
		verify(channelUserDao, times(1)).deleteByChannelAndUid("SHHB", "uid-2");
	}

	/**
	 * 测试异常用户手机号为空
	 */
	@Test
	public void testGetLineProcessor_ErrorUserMobileIsBlank() throws Exception {
		// given
		String line = "uid-1,uid-2,uid-3";

		ChannelUser firstUser = createChannelUser("uid-1", "13800138000", new Date(1000));
		ChannelUser secondUser = createChannelUser("uid-2", "", new Date(3000));
		ChannelUser thirdUser = createChannelUser("uid-3", null, new Date(2000));

		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-1")).thenReturn(firstUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-2")).thenReturn(secondUser);
		when(channelUserDao.getOneByChannelAndUid("SHHB", "uid-3")).thenReturn(thirdUser);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, never()).updateMobileWithoutUpdatingTime(
			anyString(), anyString(), anyString(), any(Date.class));
		verify(channelUserDao, never()).deleteByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试getLatestUser方法 - 都为null
	 */
	@Test
	public void testGetLatestUser_BothNull() {
		// when - 通过反射调用private方法
		ChannelUser result = invokeGetLatestUser(null, null);

		// then
		assertNull("两个用户都为null时应返回null", result);
	}

	/**
	 * 测试getLatestUser方法 - 只有第一个用户
	 */
	@Test
	public void testGetLatestUser_OnlyFirstUser() {
		// given
		ChannelUser user1 = createChannelUser("uid-1", "13800138000", new Date(1000));

		// when
		ChannelUser result = invokeGetLatestUser(user1, null);

		// then
		assertEquals("只有第一个用户时应返回第一个用户", user1, result);
	}

	/**
	 * 测试getLatestUser方法 - 只有第二个用户
	 */
	@Test
	public void testGetLatestUser_OnlySecondUser() {
		// given
		ChannelUser user2 = createChannelUser("uid-2", "13900139000", new Date(2000));

		// when
		ChannelUser result = invokeGetLatestUser(null, user2);

		// then
		assertEquals("只有第二个用户时应返回第二个用户", user2, result);
	}

	/**
	 * 测试getLatestUser方法 - 第一个用户创建时间更晚
	 */
	@Test
	public void testGetLatestUser_FirstUserIsLater() {
		// given
		ChannelUser user1 = createChannelUser("uid-1", "13800138000", new Date(3000));
		ChannelUser user2 = createChannelUser("uid-2", "13900139000", new Date(2000));

		// when
		ChannelUser result = invokeGetLatestUser(user1, user2);

		// then
		assertEquals("第一个用户创建时间更晚时应返回第一个用户", user1, result);
	}

	/**
	 * 测试getLatestUser方法 - 第二个用户创建时间更晚
	 */
	@Test
	public void testGetLatestUser_SecondUserIsLater() {
		// given
		ChannelUser user1 = createChannelUser("uid-1", "13800138000", new Date(2000));
		ChannelUser user2 = createChannelUser("uid-2", "13900139000", new Date(3000));

		// when
		ChannelUser result = invokeGetLatestUser(user1, user2);

		// then
		assertEquals("第二个用户创建时间更晚时应返回第二个用户", user2, result);
	}

	/**
	 * 测试getLatestUser方法 - 第一个用户创建时间为null
	 */
	@Test
	public void testGetLatestUser_FirstUserCreatedAtNull() {
		// given
		ChannelUser user1 = createChannelUser("uid-1", "13800138000", null);
		ChannelUser user2 = createChannelUser("uid-2", "13900139000", new Date(3000));

		// when
		ChannelUser result = invokeGetLatestUser(user1, user2);

		// then
		assertEquals("第一个用户创建时间为null时应返回第二个用户", user2, result);
	}

	/**
	 * 创建测试用的ChannelUser对象
	 */
	private ChannelUser createChannelUser(String uid, String mobile, Date createdAt) {
		ChannelUser user = new ChannelUser();
		user.setChannel("SHHB");
		user.setUid(uid);
		user.setMobile(mobile);
		user.setCreatedAt(createdAt);
		user.setUpdatedAt(new Date());
		return user;
	}

	/**
	 * 通过反射调用getLatestUser私有方法
	 */
	private ChannelUser invokeGetLatestUser(ChannelUser user1, ChannelUser user2) {
		try {
			java.lang.reflect.Method method = DeleteErrorUserAndUpdateMobileJob.class
				.getDeclaredMethod("getLatestUser", ChannelUser.class, ChannelUser.class);
			method.setAccessible(true);
			return (ChannelUser) method.invoke(job, user1, user2);
		} catch (Exception e) {
			throw new RuntimeException("反射调用失败", e);
		}
	}
}
