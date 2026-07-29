package cn.caijiajia.channelcore.test.service.user;

import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.track.action.TrackActionUploadService;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.user.common.resp.UserVo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:28
 */
public class UserServiceTest extends PowerMockBaseTest {
    @InjectMocks
    private UserServiceImpl userServiceImpl;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private UserInfoMapper userInfoMapper;
    @Mock
    private UserFeignClient userFeignClient;
    @Mock
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private TrackActionUploadService trackActionUploadService;
    @Mock
    private UserInfoClosedWrapMapper userInfoClosedWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
    }

    @Test
    public void queryByUidAndChannel() throws Exception {
        userServiceImpl.queryByUidAndChannel("", "");
    }

    @Test
    public void queryByCuidAndChannel() throws Exception {
        userServiceImpl.queryByCuidAndChannel("", "");
    }

    @Test
    public void queryByCuid() throws Exception {
        userServiceImpl.queryByCuid("");
    }

    @Test
    public void queryByUid() throws Exception {
        userServiceImpl.queryByUid("");
    }

    @Test
    public void updateDefaultCard() throws Exception {
        LendGetUserLendDataResp userLendData = new LendGetUserLendDataResp();
        when(iLendBasicService, "getUserLendData", any(), any()).thenReturn(userLendData);
        when(configsUtil, "getChannelBusinessType", any()).thenReturn("CASH");
        userServiceImpl.updateDefaultCard("", "", new BindCard(), "", "");
    }

    @Test
    public void registerUser() throws Exception {
        UserVo userVo = new UserVo();
        userVo.setUid("1234567890");
        userVo.setMobile("1234567890");
        when(userFeignClient, "openLogin", any()).thenReturn(userVo);
        userServiceImpl.registerUser("test", "123", "1234567890", "");
    }

    @Test
    public void queryNormalAndColseByCuidAndChannel() {
        Mockito.when(userInfoWrapMapper.queryByCuidAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    return new UserInfo();
                }).thenAnswer(invocationOnMock -> {
                    return null;
                });
        Mockito.when(userInfoClosedWrapMapper.queryByCuidAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    return new UserInfoClosed();
                }).thenAnswer(invocationOnMock -> {
                    return null;
                });

        userServiceImpl.queryNormalAndColseByCuidAndChannel("", "");

        userServiceImpl.queryNormalAndColseByCuidAndChannel("", "");

        userServiceImpl.queryNormalAndColseByCuidAndChannel("", "");
    }

}

