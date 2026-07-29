package cn.caijiajia.user.channeluser;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.channeluser.service.ChannelUserService;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.channeluser.req.ChannelChangeMobileReq;
import cn.caijiajia.user.common.channeluser.req.ChannelCloseReq;
import cn.caijiajia.user.common.channeluser.req.ChannelUserRegistryReq;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.channeluser.dao.ChannelUserDao;
import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.service.UserRegistryService;
import cn.caijiajia.user.service.UserStatusSwitchService;
import org.junit.Assert;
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
 * ChannelUserService单元测试
 * @author : claude
 * @date : 2025/10/29
 */
@RunWith(MockitoJUnitRunner.class)
public class ChannelUserServiceTest extends BaseTest {

    @InjectMocks
    private ChannelUserService channelUserService;

    @Mock
    private ChannelUserDao channelUserDao;

    @Mock
    private UserRegistryService userRegistryService;

    @Mock
    private SwitchConfig switchConfig;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private UserStatusSwitchService userStatusSwitchService;

    @Mock
    private Configs configs;

    private String testChannel = "test_channel";
    private String testMobile;
    private String testUid;

    @Before
    public void setUp() {
        testMobile = mobile();
        testUid = uid();
    }

    /**
     * 测试用户注册 - 走老逻辑
     */
    @Test
    public void testUserRegistry_OldLogic() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);

        UserRegistryResp oldResp = new UserRegistryResp();
        oldResp.setUid(testUid);
        oldResp.setMobile(testMobile);
        oldResp.setMobileMd5("test_md5");
        oldResp.setStatus(Meta.Status.CREATED.name());
        oldResp.setCreatedAt(new Date());
        oldResp.setUpdatedAt(new Date());

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(0);
        when(userRegistryService.userRegistryForXD(eq(testMobile), isNull(), any(Date.class))).thenReturn(oldResp);

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        Assert.assertEquals(testChannel, result.getChannel());
        Assert.assertEquals(testMobile, result.getMobile());
        verify(userRegistryService, times(1)).userRegistryForXD(eq(testMobile), isNull(), any(Date.class));
        verify(channelUserDao, never()).save(any());
    }

    /**
     * 测试用户注册 - 走新逻辑 - 用户不存在,创建新用户
     */
    @Test
    public void testUserRegistry_NewLogic_CreateNew() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(null);
        when(userStatusSwitchService.writeNormalStateSwitch(anyString())).thenReturn(true);
        when(configs.getXdUserAutoCreatedAtDisabled()).thenReturn(0);
        doNothing().when(channelUserDao).save(any(ChannelUser.class));

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testChannel, result.getChannel());
        Assert.assertEquals(testMobile, result.getMobile());
        Assert.assertNotNull(result.getUid());
        verify(channelUserDao, times(1)).save(any(ChannelUser.class));
        verify(userRegistryService, never()).userRegistryForXD(anyString(), anyString(), any(Date.class));
    }

    /**
     * 测试用户注册 - 走新逻辑 - 根据手机号找到用户,uid匹配
     */
    @Test
    public void testUserRegistry_NewLogic_FoundByMobile_UidMatch() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);
        req.setUid(testUid);

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);
        existUser.setStatus(Meta.Status.CREATED.name());

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(existUser);

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        verify(channelUserDao, never()).save(any(ChannelUser.class));
    }

    /**
     * 测试用户注册 - 走新逻辑 - 根据手机号找到用户,但uid不匹配
     */
    @Test(expected = CjjServerException.class)
    public void testUserRegistry_NewLogic_FoundByMobile_UidNotMatch() {
        // 准备数据
        String anotherUid = uid();
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);
        req.setUid(testUid);

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(anotherUid); // 不同的uid
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(existUser);

        // 执行 - 应该抛异常
        channelUserService.userRegistry(req);
    }

    /**
     * 测试用户注册 - 走新逻辑 - 根据uid找到用户,但手机号不匹配
     */
    @Test(expected = CjjServerException.class)
    public void testUserRegistry_NewLogic_FoundByUid_MobileNotMatch() {
        // 准备数据
        String anotherMobile = mobile();
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);
        req.setUid(testUid);

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(anotherMobile); // 不同的手机号

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(null);
        when(channelUserDao.getOneByChannelAndUid(testChannel, testUid)).thenReturn(existUser);

        // 执行 - 应该抛异常
        channelUserService.userRegistry(req);
    }

    /**
     * 测试用户注册 - 走新逻辑 - 根据手机号找到用户,传入uid为空(修正老逻辑bug)
     */
    @Test
    public void testUserRegistry_NewLogic_FoundByMobile_UidIsNull() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);
        req.setUid(null); // uid为空

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);
        existUser.setStatus(Meta.Status.CREATED.name());

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(existUser);

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证 - 应该返回已存在的用户,而不是抛异常
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        Assert.assertEquals(testMobile, result.getMobile());
        verify(channelUserDao, never()).save(any(ChannelUser.class));
    }

    /**
     * 测试用户注册 - 走新逻辑 - 根据手机号找到用户,传入uid为空字符串(修正老逻辑bug)
     */
    @Test
    public void testUserRegistry_NewLogic_FoundByMobile_UidIsBlank() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);
        req.setUid(""); // uid为空字符串

        ChannelUser existUser = new ChannelUser();
        existUser.setUid(testUid);
        existUser.setChannel(testChannel);
        existUser.setMobile(testMobile);
        existUser.setStatus(Meta.Status.CREATED.name());

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(existUser);

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证 - 应该返回已存在的用户,而不是抛异常
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        Assert.assertEquals(testMobile, result.getMobile());
        verify(channelUserDao, never()).save(any(ChannelUser.class));
    }

    /**
     * 测试用户注册 - 双写逻辑
     */
    @Test
    public void testUserRegistry_DoubleWrite() {
        // 准备数据
        ChannelUserRegistryReq req = new ChannelUserRegistryReq();
        req.setChannel(testChannel);
        req.setMobile(testMobile);

        UserRegistryResp oldResp = new UserRegistryResp();
        oldResp.setUid(testUid);
        oldResp.setMobile(testMobile);
        oldResp.setMobileMd5("test_md5");
        oldResp.setStatus(Meta.Status.CREATED.name());
        oldResp.setCreatedAt(new Date());
        oldResp.setUpdatedAt(new Date());

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(2);
        when(userRegistryService.userRegistryForXD(eq(testMobile), isNull(), any(Date.class))).thenReturn(oldResp);
        when(distributedLock.tryLock(anyString())).thenReturn(true);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(null);
        when(configs.getXdUserAutoCreatedAtDisabled()).thenReturn(0);
        when(userStatusSwitchService.writeNormalStateSwitch(anyString())).thenReturn(true);
        doNothing().when(channelUserDao).save(any(ChannelUser.class));

        // 执行
        ChannelUserResp result = channelUserService.userRegistry(req);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        Assert.assertEquals(testChannel, result.getChannel());
        verify(userRegistryService, times(1)).userRegistryForXD(eq(testMobile), isNull(), any(Date.class));
        verify(channelUserDao, times(1)).save(any(ChannelUser.class));
    }

    /**
     * 测试根据UID和渠道查询 - 走老逻辑
     */
    @Test
    public void testGetUserByUidAndChannel_OldLogic() {
        // 准备数据
        UserRegistryResp oldResp = new UserRegistryResp();
        oldResp.setUid(testUid);
        oldResp.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterQuery()).thenReturn(0);
        when(userRegistryService.getUserRegistry(testUid)).thenReturn(oldResp);

        // 执行
        ChannelUserResp result = channelUserService.getUserByUidAndChannel(testUid, testChannel);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        verify(userRegistryService, times(1)).getUserRegistry(testUid);
        verify(channelUserDao, never()).getOneByChannelAndUid(anyString(), anyString());
    }

    /**
     * 测试根据UID和渠道查询 - 走新逻辑
     */
    @Test
    public void testGetUserByUidAndChannel_NewLogic() {
        // 准备数据
        ChannelUser channelUser = new ChannelUser();
        channelUser.setUid(testUid);
        channelUser.setChannel(testChannel);
        channelUser.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterQuery()).thenReturn(1);
        when(channelUserDao.getOneByChannelAndUid(testChannel, testUid)).thenReturn(channelUser);

        // 执行
        ChannelUserResp result = channelUserService.getUserByUidAndChannel(testUid, testChannel);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testUid, result.getUid());
        Assert.assertEquals(testChannel, result.getChannel());
        verify(channelUserDao, times(1)).getOneByChannelAndUid(testChannel, testUid);
        verify(userRegistryService, never()).getUserRegistry(anyString());
    }

    /**
     * 测试根据手机号和渠道查询 - 走老逻辑
     */
    @Test
    public void testGetUserByMobileAndChannel_OldLogic() {
        // 准备数据
        UserRegistryResp oldResp = new UserRegistryResp();
        oldResp.setUid(testUid);
        oldResp.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterQuery()).thenReturn(0);
        when(userRegistryService.getUserRegistryByMobile(testMobile)).thenReturn(oldResp);

        // 执行
        ChannelUserResp result = channelUserService.getUserByMobileAndChannel(testMobile, testChannel);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testMobile, result.getMobile());
        verify(userRegistryService, times(1)).getUserRegistryByMobile(testMobile);
        verify(channelUserDao, never()).getOneNormalByChannelAndMobile(anyString(), anyString());
    }

    /**
     * 测试根据手机号和渠道查询 - 走新逻辑
     */
    @Test
    public void testGetUserByMobileAndChannel_NewLogic() {
        // 准备数据
        ChannelUser channelUser = new ChannelUser();
        channelUser.setUid(testUid);
        channelUser.setChannel(testChannel);
        channelUser.setMobile(testMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterQuery()).thenReturn(1);
        when(channelUserDao.getOneNormalByChannelAndMobile(testChannel, testMobile)).thenReturn(channelUser);

        // 执行
        ChannelUserResp result = channelUserService.getUserByMobileAndChannel(testMobile, testChannel);

        // 验证
        Assert.assertNotNull(result);
        Assert.assertEquals(testMobile, result.getMobile());
        Assert.assertEquals(testChannel, result.getChannel());
        verify(channelUserDao, times(1)).getOneNormalByChannelAndMobile(testChannel, testMobile);
        verify(userRegistryService, never()).getUserRegistryByMobile(anyString());
    }

    /**
     * 测试修改手机号 - 走老逻辑
     */
    @Test
    public void testChangeMobile_OldLogic() {
        // 准备数据
        String newMobile = mobile();
        ChannelChangeMobileReq req = new ChannelChangeMobileReq();
        req.setChannel(testChannel);
        req.setUid(testUid);
        req.setNewMobile(newMobile);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(0);
        doNothing().when(userRegistryService).changeMobileForXd(testUid, newMobile);

        // 执行
        channelUserService.changeMobile(req);

        // 验证
        verify(userRegistryService, times(1)).changeMobileForXd(testUid, newMobile);
        verify(channelUserDao, never()).updateMobileByChannelAndUid(anyString(), anyString(), anyString());
    }

    /**
     * 测试修改手机号 - 走新逻辑 - 成功
     */
    @Test
    public void testChangeMobile_NewLogic_Success() {
        // 准备数据
        String newMobile = mobile();
        ChannelChangeMobileReq req = new ChannelChangeMobileReq();
        req.setChannel(testChannel);
        req.setUid(testUid);
        req.setNewMobile(newMobile);

        List<ChannelUser> existUsers = new ArrayList<>();

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(channelUserDao.getNormalByChannelAndMobile(testChannel, newMobile)).thenReturn(existUsers);
        doNothing().when(channelUserDao).updateMobileByChannelAndUid(testChannel, testUid, newMobile);

        // 执行
        channelUserService.changeMobile(req);

        // 验证
        verify(channelUserDao, times(1)).updateMobileByChannelAndUid(testChannel, testUid, newMobile);
        verify(userRegistryService, never()).changeMobileForXd(anyString(), anyString());
    }

    /**
     * 测试修改手机号 - 走新逻辑 - 新手机号已被占用
     */
    @Test(expected = CjjServerException.class)
    public void testChangeMobile_NewLogic_MobileOccupied() {
        // 准备数据
        String newMobile = mobile();
        String anotherUid = uid();
        ChannelChangeMobileReq req = new ChannelChangeMobileReq();
        req.setChannel(testChannel);
        req.setUid(testUid);
        req.setNewMobile(newMobile);

        List<ChannelUser> existUsers = new ArrayList<>();
        ChannelUser existUser = new ChannelUser();
        existUser.setUid(anotherUid); // 不同的uid
        existUsers.add(existUser);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        when(channelUserDao.getNormalByChannelAndMobile(testChannel, newMobile)).thenReturn(existUsers);

        // 执行 - 应该抛异常
        channelUserService.changeMobile(req);
    }

    /**
     * 测试修改手机号 - 双写逻辑
     */
    @Test
    public void testChangeMobile_DoubleWrite() {
        // 准备数据
        String newMobile = mobile();
        ChannelChangeMobileReq req = new ChannelChangeMobileReq();
        req.setChannel(testChannel);
        req.setUid(testUid);
        req.setNewMobile(newMobile);

        List<ChannelUser> existUsers = new ArrayList<>();

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(2);
        doNothing().when(userRegistryService).changeMobileForXd(testUid, newMobile);
        when(channelUserDao.getNormalByChannelAndMobile(testChannel, newMobile)).thenReturn(existUsers);
        doNothing().when(channelUserDao).updateMobileByChannelAndUid(testChannel, testUid, newMobile);

        // 执行
        channelUserService.changeMobile(req);

        // 验证
        verify(userRegistryService, times(1)).changeMobileForXd(testUid, newMobile);
        verify(channelUserDao, times(1)).updateMobileByChannelAndUid(testChannel, testUid, newMobile);
    }

    /**
     * 测试注销 - 走老逻辑
     */
    @Test
    public void testClose_OldLogic() {
        // 准备数据
        ChannelCloseReq req = new ChannelCloseReq();
        req.setChannel(testChannel);
        req.setUid(testUid);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(0);
        doNothing().when(userRegistryService).closeUserByUids(testUid);

        // 执行
        channelUserService.close(req);

        // 验证
        verify(userRegistryService, times(1)).closeUserByUids(testUid);
        verify(channelUserDao, never()).updateStatusByChannelAndUid(anyString(), anyString(), anyString());
    }

    /**
     * 测试注销 - 走新逻辑
     */
    @Test
    public void testClose_NewLogic() {
        // 准备数据
        ChannelCloseReq req = new ChannelCloseReq();
        req.setChannel(testChannel);
        req.setUid(testUid);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(1);
        doNothing().when(channelUserDao).updateStatusByChannelAndUid(testChannel, testUid, "CLOSED");

        // 执行
        channelUserService.close(req);

        // 验证
        verify(channelUserDao, times(1)).updateStatusByChannelAndUid(testChannel, testUid, "CLOSED");
        verify(userRegistryService, never()).closeUserByUids(anyString());
    }

    /**
     * 测试注销 - 双写逻辑
     */
    @Test
    public void testClose_DoubleWrite() {
        // 准备数据
        ChannelCloseReq req = new ChannelCloseReq();
        req.setChannel(testChannel);
        req.setUid(testUid);

        // Mock行为
        when(switchConfig.getZhxuserUserRegisterDoubleWriter()).thenReturn(2);
        doNothing().when(userRegistryService).closeUserByUids(testUid);
        doNothing().when(channelUserDao).updateStatusByChannelAndUid(testChannel, testUid, "CLOSED");

        // 执行
        channelUserService.close(req);

        // 验证
        verify(userRegistryService, times(1)).closeUserByUids(testUid);
        verify(channelUserDao, times(1)).updateStatusByChannelAndUid(testChannel, testUid, "CLOSED");
    }
}
