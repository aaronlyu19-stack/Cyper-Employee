package cn.caijiajia.channelcore.components.service.user;

import cn.caijiajia.channelcore.components.base.BaseMockTest;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.UserCloseBo;
import cn.caijiajia.channelcore.components.domain.credit.UserCloseCheckInfoBo;
import cn.caijiajia.channelcore.components.integration.customer.CustomerProxy;
import cn.caijiajia.channelcore.components.integration.user.UserFeignClientProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.enums.CloseStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.UserCloseRecord;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserIntegrationServiceTest extends BaseMockTest {

    @InjectMocks
    private UserIntegrationService userIntegrationService;

    @Mock
    private UserFeignClientProxy userFeignClientProxy;

    @Mock
    private CustomerProxy customerProxy;

    @Mock
    private UserRepo userRepo;

    @Mock
    private UserDbService userDbService;

    @Mock
    private ConfigIntegrationService configIntegrationService;

    private UserCloseBo userCloseBo;
    private UserInfo userInfo;
    private ChannelConfigBo channelConfigBo;
    private UserCloseRecord userCloseRecord;

    @BeforeEach
    void setUp() {

        super.init();
        userCloseBo = new UserCloseBo();
        userCloseBo.setChannel("testChannel");
        userCloseBo.setUid("testUid");
        userCloseBo.setRequestSerial("testSerial");

        userInfo = new UserInfo();
        userInfo.setCuid("testOpenId");

        channelConfigBo = new ChannelConfigBo();
        channelConfigBo.setCheckCloseStatus(Indicator.Y);

        userCloseRecord = new UserCloseRecord();
    }

    @Test
    void testCloseRegister_UserNotExist() {
        when(userRepo.findOneByUid(anyString(), anyString())).thenReturn(null);
        CjjServerException exception = assertThrows(CjjServerException.class, () -> {
            userIntegrationService.closeRegister(userCloseBo);
        });
        assertEquals(ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg(), exception.getMessage());
    }

    @Test
    void testCloseRegister_AlreadySuccess() {
        when(userRepo.findOneByUid(anyString(), anyString())).thenReturn(userInfo);
        userCloseRecord.setStatus(CloseStatusEnum.SUCCESS.name());
        when(userDbService.findOneBySerialAndChannel(anyString(), anyString())).thenReturn(userCloseRecord);

        UserCloseBo result = userIntegrationService.closeRegister(userCloseBo);
        assertEquals(CloseStatusEnum.SUCCESS, result.getStatus());
    }

    @Test
    void testCloseRegister_CheckCloseFail() {
        when(userRepo.findOneByUid(anyString(), anyString())).thenReturn(userInfo);
        when(userDbService.findOneBySerialAndChannel(anyString(), anyString())).thenReturn(null);
        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);

        UserCloseCheckInfoBo checkInfoBo = new UserCloseCheckInfoBo();
        checkInfoBo.setCheckResult(Indicator.N);
        checkInfoBo.setMsg("校验失败");
        when(customerProxy.checkCloseUser(anyString())).thenReturn(checkInfoBo);

        UserCloseBo result = userIntegrationService.closeRegister(userCloseBo);
        assertEquals(CloseStatusEnum.FAIL, result.getStatus());
        assertEquals(ChannelBusinessErrorEnum.ACCOUNT_CLOSE_CHECK_FAIL, result.getErrorEnum());
    }

    @Test
    void testCloseRegister_CloseSuccess() throws Exception {
        when(userRepo.findOneByUid(anyString(), anyString())).thenReturn(userInfo);
        when(userDbService.findOneBySerialAndChannel(anyString(), anyString())).thenReturn(null);
        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);

        UserCloseCheckInfoBo checkInfoBo = new UserCloseCheckInfoBo();
        checkInfoBo.setCheckResult(Indicator.Y);
        when(customerProxy.checkCloseUser(anyString())).thenReturn(checkInfoBo);

        doNothing().when(userFeignClientProxy).closeUser(anyString());
        doNothing().when(customerProxy).closeUser(anyString());

        UserCloseBo result = userIntegrationService.closeRegister(userCloseBo);
        assertEquals(CloseStatusEnum.SUCCESS, result.getStatus());
    }

    @Test
    void testCloseRegister_CloseFail() throws Exception {
        when(userRepo.findOneByUid(anyString(), anyString())).thenReturn(userInfo);
        when(userDbService.findOneBySerialAndChannel(anyString(), anyString())).thenReturn(null);
        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);

        UserCloseCheckInfoBo checkInfoBo = new UserCloseCheckInfoBo();
        checkInfoBo.setCheckResult(Indicator.Y);
        when(customerProxy.checkCloseUser(anyString())).thenReturn(checkInfoBo);

        doThrow(new RuntimeException("远程调用失败")).when(userFeignClientProxy).closeUser(anyString());

        UserCloseBo result = userIntegrationService.closeRegister(userCloseBo);
        assertEquals(CloseStatusEnum.FAIL, result.getStatus());
        assertEquals(ChannelBusinessErrorEnum.ACCOUNT_CLOSE_ERROR, result.getErrorEnum());
    }
}
