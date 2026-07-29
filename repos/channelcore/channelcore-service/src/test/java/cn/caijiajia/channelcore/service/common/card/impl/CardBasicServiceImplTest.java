package cn.caijiajia.channelcore.service.common.card.impl;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.service.bo.card.CardBinInfoBo;
import cn.caijiajia.channelcore.service.bo.card.SupportBankInfoBo;
import cn.caijiajia.channelcore.service.bo.card.BindCardInfoBo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

/**
 * 单元测试类：CardBasicServiceImplTest
 * 目标：验证 verifySupportBankInfo 方法的行为。
 */
public class CardBasicServiceImplTest {
    @InjectMocks
    private CardBasicServiceImpl cardBasicService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void testVerifySupportBankInfo_UnsupportedBank() {
        // Arrange
        BindCardInfoBo input = new BindCardInfoBo();
        input.setCardNo("1234567890123456789"); // 无效卡号或不支持的银行

        when(cardBasicService.getCardBinInfo(input.getCardNo())).thenReturn(null); // 模拟 getCardBinInfo 返回 null

        // Act
        cardBasicService.verifySupportBankInfo(input);

        // Assert
        assertFalse(input.isVerifySupport());
        assertEquals(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getMsg(), input.getMsg());
    }

    @Test
    void testVerifySupportBankInfo_SupportedBank() {
        // Arrange
        BindCardInfoBo input = new BindCardInfoBo();
        input.setCardNo("6222080603000001111"); // 示例卡号，假设属于招商银行

        CardBinInfoBo mockCardBinInfo = new CardBinInfoBo();
        mockCardBinInfo.setBankName("招商银行");
        when(cardBasicService.getCardBinInfo(input.getCardNo())).thenReturn(mockCardBinInfo);

        SupportBankInfoBo supportBankInfo = new SupportBankInfoBo();
        supportBankInfo.setBankName("招商银行");
        List<SupportBankInfoBo> bankList = Collections.singletonList(supportBankInfo);
        when(cardBasicService.getSupportBankInfo(input.getAssetBank(), input.getAssetId())).thenReturn(bankList);

        // Act
        cardBasicService.verifySupportBankInfo(input);

        // Assert
        assertTrue(input.isVerifySupport());
    }

    @Test
    void testVerifySupportBankInfo_UnsupportedBankName() {
        // Arrange
        BindCardInfoBo input = new BindCardInfoBo();
        input.setCardNo("6222080603000001111"); // 示例卡号，假设属于招商银行

        CardBinInfoBo mockCardBinInfo = new CardBinInfoBo();
        mockCardBinInfo.setBankName("招商银行");
        when(cardBasicService.getCardBinInfo(input.getCardNo())).thenReturn(mockCardBinInfo);

        SupportBankInfoBo supportBankInfo = new SupportBankInfoBo();
        supportBankInfo.setBankName("工商银行");
        List<SupportBankInfoBo> bankList = Collections.singletonList(supportBankInfo);
        when(cardBasicService.getSupportBankInfo(input.getAssetBank(), input.getAssetId())).thenReturn(bankList);

        // Act
        cardBasicService.verifySupportBankInfo(input);

        // Assert
        assertFalse(input.isVerifySupport());
        assertEquals(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getMsg(), input.getMsg());
    }
}