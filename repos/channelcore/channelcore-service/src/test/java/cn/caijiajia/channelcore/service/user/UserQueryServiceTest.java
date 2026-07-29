package cn.caijiajia.channelcore.service.user;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * UserQueryService测试类
 *
 * @author liuchenglong
 * @date 2025-07-01 16:59
 */
public class UserQueryServiceTest {
    @InjectMocks
    private UserQueryService userQueryService;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * TC01: cuid不为空且能查到UserInfo
     * 预期结果：从UserInfo获取uid
     */
    @Test
    public void testGetUid_WithValidCuid() {
        String channel = "test_channel";
        String cuid = "test_cuid";
        String expectedUid = "test_uid";

        UserInfo userInfo = new UserInfo();
        userInfo.setUid(expectedUid);

        when(userInfoWrapMapper.getUserByCuid(channel, cuid)).thenReturn(userInfo);

        Optional<String> result = userQueryService.getUid(channel, cuid, null);

        assertTrue(result.isPresent());
        assertEquals(expectedUid, result.get());
        verify(userInfoWrapMapper, times(1)).getUserByCuid(channel, cuid);
        verifyNoMoreInteractions(userApplyWrapMapper);
    }

    /**
     * TC02: cuid不为空但未查到UserInfo，且applySerial不为空并能查到UserApply
     * 预期结果：从UserApply获取uid
     */
    @Test
    public void testGetUid_WithValidApplySerial() {
        String channel = "test_channel";
        String cuid = "test_cuid";
        String applySerial = "test_serial";
        String expectedUid = "test_uid";

        when(userInfoWrapMapper.getUserByCuid(channel, cuid)).thenReturn(null);

        UserApply userApply = new UserApply();
        userApply.setUid(expectedUid);
        when(userApplyWrapMapper.getUserApplyBySerial(applySerial, channel)).thenReturn(userApply);

        Optional<String> result = userQueryService.getUid(channel, cuid, applySerial);

        assertTrue(result.isPresent());
        assertEquals(expectedUid, result.get());
        verify(userInfoWrapMapper, times(1)).getUserByCuid(channel, cuid);
        verify(userApplyWrapMapper, times(1)).getUserApplyBySerial(applySerial, channel);
    }

    /**
     * TC03: cuid为null，但applySerial不为空并能查到UserApply
     * 预期结果：从UserApply获取uid
     */
    @Test
    public void testGetUid_NullCuidWithValidApplySerial() {
        String channel = "test_channel";
        String applySerial = "test_serial";
        String expectedUid = "test_uid";

        UserApply userApply = new UserApply();
        userApply.setUid(expectedUid);
        when(userApplyWrapMapper.getUserApplyBySerial(applySerial, channel)).thenReturn(userApply);

        Optional<String> result = userQueryService.getUid(channel, null, applySerial);

        assertTrue(result.isPresent());
        assertEquals(expectedUid, result.get());
        verify(userInfoWrapMapper, never()).getUserByCuid(anyString(), anyString());
        verify(userApplyWrapMapper, times(1)).getUserApplyBySerial(applySerial, channel);
    }

    /**
     * TC04: 所有情况都查不到uid
     * 预期结果：返回空Optional
     */
    @Test
    public void testGetUid_NoDataFound() {
        String channel = "test_channel";
        String cuid = "test_cuid";
        String applySerial = "test_serial";

        when(userInfoWrapMapper.getUserByCuid(channel, cuid)).thenReturn(null);
        when(userApplyWrapMapper.getUserApplyBySerial(applySerial, channel)).thenReturn(null);

        Optional<String> result = userQueryService.getUid(channel, cuid, applySerial);

        assertFalse(result.isPresent());
        verify(userInfoWrapMapper, times(1)).getUserByCuid(channel, cuid);
        verify(userApplyWrapMapper, times(1)).getUserApplyBySerial(applySerial, channel);
    }

    /**
     * TC05: cuid和applySerial都为null
     * 预期结果：返回空Optional
     */
    @Test
    public void testGetUid_NullParameters() {
        String channel = "test_channel";

        Optional<String> result = userQueryService.getUid(channel, null, null);

        assertFalse(result.isPresent());
        verify(userInfoWrapMapper, never()).getUserByCuid(anyString(), anyString());
        verify(userApplyWrapMapper, never()).getUserApplyBySerial(anyString(), anyString());
    }
}
