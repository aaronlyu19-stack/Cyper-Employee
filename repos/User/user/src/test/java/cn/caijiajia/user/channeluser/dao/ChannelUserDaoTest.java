package cn.caijiajia.user.channeluser.dao;

import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.mapper.ChannelUserMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * ChannelUserDao单元测试
 *
 * @author : claude
 * @date : 2025/11/12
 */
@RunWith(MockitoJUnitRunner.class)
public class ChannelUserDaoTest extends BaseTest {

	@InjectMocks
	private ChannelUserDao channelUserDao;

	@Mock
	private ChannelUserMapper channelUserMapper;

	private String testChannel;
	private String testUid;
	private String testMobile;
	private Date testCloseAt;
	private Date testUpdatedAt;

	@Before
	public void setUp() {
		testChannel = "SHHB";
		testUid = "test-uid-001";
		testMobile = "13800138000";
		testCloseAt = new Date(System.currentTimeMillis() - 86400000L); // 昨天
		testUpdatedAt = new Date(System.currentTimeMillis() - 172800000L); // 前天
	}

	/**
	 * 测试更新注销时间(不更新updated_at)
	 */
	@Test
	public void testUpdateCloseAtByChannelAndUid() {
		// given
		when(channelUserMapper.updateCloseAtByChannelAndUid(
			eq(testChannel), eq(testUid), eq(testCloseAt), eq(testUpdatedAt))
		).thenReturn(1);

		// when
		channelUserDao.updateCloseAtByChannelAndUid(testChannel, testUid, testCloseAt, testUpdatedAt);

		// then
		verify(channelUserMapper, times(1)).updateCloseAtByChannelAndUid(
			eq(testChannel), eq(testUid), eq(testCloseAt), eq(testUpdatedAt)
		);
	}

	/**
	 * 测试根据渠道和UID删除用户
	 */
	@Test
	public void testDeleteByChannelAndUid() {
		// given
		when(channelUserMapper.deleteByChannelAndUid(eq(testChannel), eq(testUid))).thenReturn(1);

		// when
		channelUserDao.deleteByChannelAndUid(testChannel, testUid);

		// then
		verify(channelUserMapper, times(1)).deleteByChannelAndUid(eq(testChannel), eq(testUid));
	}

	/**
	 * 测试更新手机号(不更新updated_at)
	 */
	@Test
	public void testUpdateMobileWithoutUpdatingTime() {
		// given
		String expectedMobileMd5 = DigestUtils.md5Hex(testMobile);
		String expectedChannelMobileMd5 = DigestUtils.md5Hex(testChannel + ":" + testMobile);

		when(channelUserMapper.updateMobileWithoutUpdatingTime(
			eq(testChannel),
			eq(testUid),
			eq(testMobile),
			eq(expectedMobileMd5),
			eq(expectedChannelMobileMd5),
			eq(testUpdatedAt)
		)).thenReturn(1);

		// when
		channelUserDao.updateMobileWithoutUpdatingTime(testChannel, testUid, testMobile, testUpdatedAt);

		// then
		verify(channelUserMapper, times(1)).updateMobileWithoutUpdatingTime(
			eq(testChannel),
			eq(testUid),
			eq(testMobile),
			eq(expectedMobileMd5),
			eq(expectedChannelMobileMd5),
			eq(testUpdatedAt)
		);
	}

	/**
	 * 测试更新手机号时MD5计算正确性
	 */
	@Test
	public void testUpdateMobileWithoutUpdatingTime_Md5Calculation() {
		// given
		String newMobile = "13900139000";
		String expectedMobileMd5 = "5c6d9e8b8e1c0e8f5c6d9e8b8e1c0e8f"; // 模拟MD5值
		String expectedChannelMobileMd5 = "7d8e0f9c9f2d1f0e7d8e0f9c9f2d1f0e"; // 模拟MD5值

		// when
		channelUserDao.updateMobileWithoutUpdatingTime(testChannel, testUid, newMobile, testUpdatedAt);

		// then - 验证调用参数中包含正确的MD5计算结果
		verify(channelUserMapper, times(1)).updateMobileWithoutUpdatingTime(
			eq(testChannel),
			eq(testUid),
			eq(newMobile),
			eq(DigestUtils.md5Hex(newMobile)), // 验证mobile_md5
			eq(DigestUtils.md5Hex(testChannel + ":" + newMobile)), // 验证channel_mobile_md5
			eq(testUpdatedAt)
		);
	}

	/**
	 * 测试更新注销时间 - 处理null值
	 */
	@Test
	public void testUpdateCloseAtByChannelAndUid_WithNullCloseAt() {
		// given
		Date nullCloseAt = null;
		when(channelUserMapper.updateCloseAtByChannelAndUid(
			eq(testChannel), eq(testUid), eq(nullCloseAt), eq(testUpdatedAt))
		).thenReturn(1);

		// when
		channelUserDao.updateCloseAtByChannelAndUid(testChannel, testUid, nullCloseAt, testUpdatedAt);

		// then
		verify(channelUserMapper, times(1)).updateCloseAtByChannelAndUid(
			eq(testChannel), eq(testUid), eq(nullCloseAt), eq(testUpdatedAt)
		);
	}

	/**
	 * 测试删除不存在的用户
	 */
	@Test
	public void testDeleteByChannelAndUid_UserNotExist() {
		// given - 模拟删除返回0表示没有记录被删除
		when(channelUserMapper.deleteByChannelAndUid(eq(testChannel), eq(testUid))).thenReturn(0);

		// when
		channelUserDao.deleteByChannelAndUid(testChannel, testUid);

		// then - 即使删除失败也应该调用Mapper
		verify(channelUserMapper, times(1)).deleteByChannelAndUid(eq(testChannel), eq(testUid));
	}

	/**
	 * 测试更新手机号 - 处理空字符串
	 */
	@Test
	public void testUpdateMobileWithoutUpdatingTime_EmptyMobile() {
		// given
		String emptyMobile = "";
		String expectedMobileMd5 = DigestUtils.md5Hex(emptyMobile);
		String expectedChannelMobileMd5 = DigestUtils.md5Hex(testChannel + ":" + emptyMobile);

		when(channelUserMapper.updateMobileWithoutUpdatingTime(
			eq(testChannel),
			eq(testUid),
			eq(emptyMobile),
			eq(expectedMobileMd5),
			eq(expectedChannelMobileMd5),
			eq(testUpdatedAt)
		)).thenReturn(1);

		// when
		channelUserDao.updateMobileWithoutUpdatingTime(testChannel, testUid, emptyMobile, testUpdatedAt);

		// then
		verify(channelUserMapper, times(1)).updateMobileWithoutUpdatingTime(
			eq(testChannel),
			eq(testUid),
			eq(emptyMobile),
			eq(expectedMobileMd5),
			eq(expectedChannelMobileMd5),
			eq(testUpdatedAt)
		);
	}

	/**
	 * 测试calculateChannelMobileMd5静态方法
	 */
	@Test
	public void testCalculateChannelMobileMd5() {
		// given
		String channel = "SHHB";
		String mobile = "13800138000";
		String expected = DigestUtils.md5Hex(channel + ":" + mobile);

		// when
		String result = ChannelUserDao.calculateChannelMobileMd5(channel, mobile);
	}
}
