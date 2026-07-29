package cn.caijiajia.channelcoreapi.service.card;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.domain.card.CheckBindCardBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckBindCardServiceTest {

    @InjectMocks
    private CheckBindCardService checkBindCardService;

    @Mock
    private UserService userService;

    @Mock
    private UserLabelService userLabelService;

    @Mock
    private LendRecordService lendRecordService;

    @Spy
    private CheckBindCardService spyCheckBindCardService;

    private CheckBindCardBO checkBindCardBO;

    @BeforeEach
    void setUp() {
        checkBindCardBO = new CheckBindCardBO();
        checkBindCardBO.setChannel("test_channel");
        checkBindCardBO.setCuid("test_cuid");
        checkBindCardBO.setChannelCreditSerial("test_serial");
        checkBindCardBO.setBankCardNo("6228480402564890018");
    }

    /**
     * TC01: bindScene 为 null，默认绑卡
     */
    @Test
    void test_checkBindCard_bindSceneIsNull_returnY() {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());

        // Act
        Indicator result = checkBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * TC02: 绑卡场景为 LEND，匹配资方失败
     */
    @Test
    void test_checkBindCard_matchAssetBankFailed_throwException() {
        // Arrange
        checkBindCardBO.setBindScene(BindCardScene.LEND);

        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());
        doReturn(null).when(spyCheckBindCardService).matchBindCardAssetBank(
                any(), any(), any(), any(), any(), any());

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () ->
                spyCheckBindCardService.checkBindCard(checkBindCardBO));
        assertEquals(ResponseEnum.BIND_CARD_SMS_SEND_ERROR.getCode(), exception.getCode());
    }

    /**
     * TC03: 用户标签为 API_LIGHT
     */
    @Test
    void test_checkBindCard_userIsApiLight_returnY() {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_LIGHT).when(userLabelService).getUserLabel(anyString(), anyString());

        // Act
        Indicator result = checkBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * TC04: needReBindCardByBindCardTimes 返回 true
     */
    @Test
    void test_checkBindCard_needReBindCardByTimes_returnY() throws Exception {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());
        doReturn(true).when(spyCheckBindCardService).needReBindCardByBindCardTimes(
                anyString(), anyString(), anyString(), any());

        // Act
        Indicator result = spyCheckBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * TC05: needReBindCardByPayChannel 返回 false
     */
    @Test
    void test_checkBindCard_needReBindCardByPayChannel_returnN() throws Exception {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());
        doReturn(false).when(spyCheckBindCardService).needReBindCardByPayChannel(
                anyString(), anyString(), anyString(), any());

        // Act
        Indicator result = spyCheckBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * TC06: 查询到已有绑卡记录
     */
    @Test
    void test_checkBindCard_hasBindCard_returnN() throws Exception {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());
        doReturn(null).when(spyCheckBindCardService).needReBindCardByBindCardTimes(any(), any(), any(), any());
        doReturn(null).when(spyCheckBindCardService).needReBindCardByPayChannel(any(), any(), any(), any());
        doReturn(new Pair<>("bank", "assetId")).when(spyCheckBindCardService).matchBindCardAssetBank(
                any(), any(), any(), any(), any(), any());
        doReturn(Collections.singletonList(new BindCardTransBO())).when(spyCheckBindCardService).queryBindCardSuccessTrans(
                anyString(), anyString(), anyString(), anyString(), anyString());

        // Act
        Indicator result = spyCheckBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * TC07: 查询无绑卡记录
     */
    @Test
    void test_checkBindCard_noBindCard_returnY() throws Exception {
        // Arrange
        final UserMapping userMapping = new UserMapping();
        userMapping.setUid("test_uid");
        when(userService.getUserMappingOrThrow(anyString(), anyString(), anyString())).thenReturn(userMapping);
        doReturn(ApiBusinessTypeEnum.API_ASSET).when(userLabelService).getUserLabel(anyString(), anyString());
        doReturn(null).when(spyCheckBindCardService).needReBindCardByBindCardTimes(any(), any(), any(), any());
        doReturn(null).when(spyCheckBindCardService).needReBindCardByPayChannel(any(), any(), any(), any());
        doReturn(new Pair<>("bank", "assetId")).when(spyCheckBindCardService).matchBindCardAssetBank(
                any(), any(), any(), any(), any(), any());
        doReturn(Collections.emptyList()).when(spyCheckBindCardService).queryBindCardSuccessTrans(
                anyString(), anyString(), anyString(), anyString(), anyString());

        // Act
        Indicator result = spyCheckBindCardService.checkBindCard(checkBindCardBO);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * TC08: cuid 和 channelCreditSerial 同时为空
     */
    @Test
    void test_checkBindCard_cuidAndChannelCreditSerialEmpty_throwParamError() {
        // Arrange
        checkBindCardBO.setCuid(null);
        checkBindCardBO.setChannelCreditSerial(null);

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () ->
                checkBindCardService.checkBindCard(checkBindCardBO));
        assertEquals(ResponseEnum.PARAM_ERROR.getCode(), exception.getCode());
    }
}
