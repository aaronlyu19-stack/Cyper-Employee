package cn.caijiajia.channelcore.test.service.card;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.entity.config.CardConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

/**
 * 无uid绑卡Test
 *
 * @author liuchenglong
 * @date 2025-07-10 16:16
 */
public class BindCardWithoutUidTest {

    @InjectMocks
    private BindCardServiceImpl bindCardService;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private BindCardLocalService bindCardLocalService;

    private BindCardInBo mockBindCardInBo;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        // 初始化测试数据
        mockBindCardInBo = BindCardInBo.builder()
                .cuid("testCuid")
                .channel("testChannel")
                .cardNo("6228480402564890018")
                .cardType("DEBIT")
                .serial("testSerial")
                .uid("testUid")
                .certificateNo("110101199003072316")
                .mobile("13800138000")
                .name("张三")
                .bankCode("BOC")
                .bankName("中国银行")
                .bankAddress("北京市")
                .businessType("BIND_CARD")
                .thirdOrderNo("order123")
                .repaySerial("repay123")
                .build();
    }

    /**
     * TC001: 已有绑卡记录且已签约，未配置 signedAndSendCode
     */
    @Test
    public void testBindCardWithoutUid_AlreadySigned_NoSignedAndSendCode() {
        // Arrange
        BindCard existingCard = new BindCard();
        existingCard.setSignStatus(CardSignStatusEnum.Y.name());
        existingCard.setCardId(null);
        existingCard.setVerifySerial("verify123");

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                anyString(), anyString(), anyString(), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        CardConfig cardConfig = mock(CardConfig.class);
        when(cardConfig.isSignedAndSendCode()).thenReturn(false);

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(channelConfig.getCardConfig()).thenReturn(cardConfig);

        when(configsUtil.fetchChannelConfig(anyString(), anyString(), eq(CommonGraySwitch.BINDING_CARD_CONFIG)))
                .thenReturn(channelConfig);

        // Act & Assert
        assertThrows(ServiceException.class, () -> bindCardService.bindCardWithoutUid(mockBindCardInBo));

        verify(bindCardLocalService, never()).updateByPrimaryKey(any(BindCard.class));
        verify(bindCardLocalService, never()).insertSelective(any(BindCard.class));
    }

    /**
     * TC002: 已有绑卡记录且已签约，配置 signedAndSendCode
     */
    @Test
    public void testBindCardWithoutUid_AlreadySigned_WithSignedAndSendCode() {
        // Arrange
        BindCard existingCard = new BindCard();
        existingCard.setId(1L);
        existingCard.setSignStatus(CardSignStatusEnum.Y.name());
        existingCard.setCardId(null);
        existingCard.setVerifySerial("verify123");
        existingCard.setCreatedAt(new Date());

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                anyString(), anyString(), anyString(), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        CardConfig cardConfig = mock(CardConfig.class);
        when(cardConfig.isSignedAndSendCode()).thenReturn(true);

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(channelConfig.getCardConfig()).thenReturn(cardConfig);

        when(configsUtil.fetchChannelConfig(anyString(), anyString(), eq(CommonGraySwitch.BINDING_CARD_CONFIG)))
                .thenReturn(channelConfig);

        when(bindCardLocalService.updateByPrimaryKey(any(BindCard.class))).thenReturn(1);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(mockBindCardInBo);

        // Assert
        assertTrue(result);
        verify(bindCardLocalService, times(1)).updateByPrimaryKey(any(BindCard.class));
        verify(bindCardLocalService, never()).insertSelective(any(BindCard.class));
    }

    /**
     * TC003: 已有绑卡记录但未签约
     */
    @Test
    public void testBindCardWithoutUid_NotSigned() {
        // Arrange
        BindCard existingCard = new BindCard();
        existingCard.setId(1L);
        existingCard.setSignStatus(CardSignStatusEnum.N.name());
        existingCard.setCardId(null);
        existingCard.setVerifySerial("verify123");
        existingCard.setCreatedAt(new Date());

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                anyString(), anyString(), anyString(), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        CardConfig cardConfig = mock(CardConfig.class);
        when(cardConfig.isSignedAndSendCode()).thenReturn(false);

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(channelConfig.getCardConfig()).thenReturn(cardConfig);

        when(configsUtil.fetchChannelConfig(anyString(), anyString(), eq(CommonGraySwitch.BINDING_CARD_CONFIG)))
                .thenReturn(channelConfig);

        when(bindCardLocalService.updateByPrimaryKey(any(BindCard.class))).thenReturn(1);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(mockBindCardInBo);

        // Assert
        assertTrue(result);
        verify(bindCardLocalService, times(1)).updateByPrimaryKey(any(BindCard.class));
        verify(bindCardLocalService, never()).insertSelective(any(BindCard.class));
    }

    /**
     * TC004: 无绑卡记录
     */
    @Test
    public void testBindCardWithoutUid_NoExistingRecord() {
        // Arrange
        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                anyString(), anyString(), anyString(), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(null);

        CardConfig cardConfig = mock(CardConfig.class);
        when(cardConfig.isSignedAndSendCode()).thenReturn(false);
        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(channelConfig.getCardConfig()).thenReturn(cardConfig);
        when(configsUtil.fetchChannelConfig(anyString(), anyString(), eq(CommonGraySwitch.BINDING_CARD_CONFIG)))
                .thenReturn(channelConfig);

        when(bindCardLocalService.insertSelective(any(BindCard.class))).thenReturn(1);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(mockBindCardInBo);

        // Assert
        assertTrue(result);
        verify(bindCardLocalService, times(1)).insertSelective(any(BindCard.class));
        verify(bindCardLocalService, never()).updateByPrimaryKey(any(BindCard.class));
    }

    /**
     * TC005: 源绑卡记录无 cardId，需合并验码流水号，且原绑卡未完成签约
     */
    @Test
    public void testBindCardWithoutUid_SourceNoCardId_NotSign() {
        // Arrange
        BindCard existingCard = new BindCard();
        existingCard.setId(1L);
        existingCard.setSignStatus(CardSignStatusEnum.N.name());
        existingCard.setCardId(null);
        existingCard.setVerifySerial("verify123");
        existingCard.setCreatedAt(new Date());

        // 构造 extInfo 包含旧的 noCardIdVerifySerials
        JSONObject extInfoJson = new JSONObject();
        extInfoJson.put("noCardIdVerifySerials", "oldVerify1,oldVerify2");
        existingCard.setExtInfo(extInfoJson.toJSONString());

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                anyString(), anyString(), anyString(), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        CardConfig cardConfig = mock(CardConfig.class);
        when(cardConfig.isSignedAndSendCode()).thenReturn(false);

        ChannelConfig channelConfig = mock(ChannelConfig.class);
        when(channelConfig.getCardConfig()).thenReturn(cardConfig);

        when(configsUtil.fetchChannelConfig(anyString(), anyString(), eq(CommonGraySwitch.BINDING_CARD_CONFIG)))
                .thenReturn(channelConfig);

        when(bindCardLocalService.updateByPrimaryKey(any(BindCard.class))).thenReturn(1);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(mockBindCardInBo);

        // Assert
        assertTrue(result);
        ArgumentCaptor<BindCard> captor = ArgumentCaptor.forClass(BindCard.class);
        // 捕获参数并验证是否为预期值
        verify(bindCardLocalService).updateByPrimaryKey(captor.capture());
        BindCard updatedCard = captor.getValue();
        String extInfo = updatedCard.getExtInfo();
        JSONObject json = JSON.parseObject(extInfo);
        String serials = json.getString("noCardIdVerifySerials");
        assertTrue(!serials.contains("verify123") && serials.contains("oldVerify1") && serials.contains("oldVerify2"));

    }

}
