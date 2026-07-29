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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ClosedUserUpdateCloseTimeJob单元测试
 *
 * @author : claude
 * @date : 2025/11/12
 */
@RunWith(MockitoJUnitRunner.class)
public class ClosedUserUpdateCloseTimeJobTest extends BaseTest {

	@InjectMocks
	private ClosedUserUpdateCloseTimeJob job;

	@Mock
	private SwitchConfig switchConfig;

	@Mock
	private ChannelUserDao channelUserDao;

	private MigrationJobConfig jobConfig;

	@Before
	public void setUp() {
		jobConfig = new MigrationJobConfig();
		jobConfig.setJobName("ClosedUserUpdateCloseTimeJob");

	}

	/**
	 * 测试开关检查处理器 - 开关开启
	 */
	@Test
	public void testGetSwitchProcessor_SwitchOn() {
		// given
		when(switchConfig.getUpdateClosedUserTimeSwitch()).thenReturn(1);

		// when
		OssStreamReaderResumeService.SwitchProcessor processor = job.getSwitchProcessor(jobConfig);
	}

	/**
	 * 测试开关检查处理器 - 开关关闭
	 */
	@Test
	public void testGetSwitchProcessor_SwitchOff() {
		// given
		when(switchConfig.getUpdateClosedUserTimeSwitch()).thenReturn(0);

		// when
		OssStreamReaderResumeService.SwitchProcessor processor = job.getSwitchProcessor(jobConfig);
	}

	/**
	 * 测试正常流程 - 更新SHHB渠道和其他渠道已注销用户的closeAt
	 */
	@Test
	public void testGetLineProcessor_Success() throws Exception {
		// given
		String line = "test-uid,2025-11-12 10:00:00";

		ChannelUser shhbUser = createChannelUser("SHHB", "test-uid", "CLOSED", new Date());
		ChannelUser otherUser = createChannelUser("OTHER", "test-uid", "CLOSED", new Date());

		List<ChannelUser> allUsers = new ArrayList<>();
		allUsers.add(shhbUser);
		allUsers.add(otherUser);

		when(channelUserDao.getOneByChannelAndUid("SHHB", "test-uid")).thenReturn(shhbUser);
		when(channelUserDao.getByUid("test-uid")).thenReturn(allUsers);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "test-uid");
		verify(channelUserDao, times(1)).getByUid("test-uid");
		verify(channelUserDao, times(2)).updateCloseAtByChannelAndUid(
			anyString(), eq("test-uid"), any(Date.class), any(Date.class));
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
	 * 测试uid为空
	 */
	@Test
	public void testGetLineProcessor_UidIsBlank() throws Exception {
		// given
		String line = ",2025-11-12 10:00:00";

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, never()).getOneByChannelAndUid(anyString(), anyString());
	}

	/**
	 * 测试SHHB渠道用户不存在
	 */
	@Test
	public void testGetLineProcessor_ShhbUserNotExist() throws Exception {
		// given
		String line = "test-uid,2025-11-12 10:00:00";
		when(channelUserDao.getOneByChannelAndUid("SHHB", "test-uid")).thenReturn(null);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "test-uid");
		verify(channelUserDao, never()).updateCloseAtByChannelAndUid(
			anyString(), anyString(), any(Date.class), any(Date.class));
	}

	/**
	 * 测试SHHB渠道用户未注销
	 */
	@Test
	public void testGetLineProcessor_ShhbUserNotClosed() throws Exception {
		// given
		String line = "test-uid,2025-11-12 10:00:00";
		ChannelUser shhbUser = createChannelUser("SHHB", "test-uid", "NORMAL", new Date());

		when(channelUserDao.getOneByChannelAndUid("SHHB", "test-uid")).thenReturn(shhbUser);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, times(1)).getOneByChannelAndUid("SHHB", "test-uid");
		verify(channelUserDao, never()).updateCloseAtByChannelAndUid(
			anyString(), anyString(), any(Date.class), any(Date.class));
	}

	/**
	 * 测试时间格式解析失败
	 */
	@Test
	public void testGetLineProcessor_DateParseError() throws Exception {
		// given
		String line = "test-uid,invalid-date";

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		verify(channelUserDao, never()).updateCloseAtByChannelAndUid(
			anyString(), anyString(), any(Date.class), any(Date.class));
	}

	/**
	 * 测试只更新已注销状态的其他渠道用户
	 */
	@Test
	public void testGetLineProcessor_OnlyUpdateClosedUsers() throws Exception {
		// given
		String line = "test-uid,2025-11-12 10:00:00";

		ChannelUser shhbUser = createChannelUser("SHHB", "test-uid", "CLOSED", new Date());
		ChannelUser closedUser = createChannelUser("OTHER1", "test-uid", "CLOSED", new Date());
		ChannelUser normalUser = createChannelUser("OTHER2", "test-uid", "NORMAL", new Date());

		List<ChannelUser> allUsers = new ArrayList<>();
		allUsers.add(shhbUser);
		allUsers.add(closedUser);
		allUsers.add(normalUser);

		when(channelUserDao.getOneByChannelAndUid("SHHB", "test-uid")).thenReturn(shhbUser);
		when(channelUserDao.getByUid("test-uid")).thenReturn(allUsers);

		// when
		OssStreamReaderResumeService.LineProcessor processor = job.getLineProcessor(jobConfig);
		processor.processLine(line);

		// then
		// 只更新SHHB和OTHER1(CLOSED状态),不更新OTHER2(NORMAL状态)
		verify(channelUserDao, times(2)).updateCloseAtByChannelAndUid(
			anyString(), eq("test-uid"), any(Date.class), any(Date.class));
	}

	/**
	 * 创建测试用的ChannelUser对象
	 */
	private ChannelUser createChannelUser(String channel, String uid, String status, Date updatedAt) {
		ChannelUser user = new ChannelUser();
		user.setChannel(channel);
		user.setUid(uid);
		user.setStatus(status);
		user.setMobile("13800138000");
		user.setUpdatedAt(updatedAt);
		user.setCreatedAt(new Date());
		return user;
	}
}
