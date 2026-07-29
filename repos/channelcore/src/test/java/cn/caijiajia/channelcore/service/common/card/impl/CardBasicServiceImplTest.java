import cn.caijiajia.channelcore.service.common.card.impl.CardBasicServiceImpl;
import cn.caijiajia.channelcore.service.bo.card.VerifyCardBinSupportBo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * 单元测试类：CardBasicServiceImplTest
 * 目标：验证 verifySupportBankInfo 方法的行为。
 */
public class CardBasicServiceImplTest {
    @InjectMocks
    private CardBasicServiceImpl cardBasicService;

    @Mock
    private BindCardWrapMapper bindCardWrapMapper;

    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private IRepayBasicService repayBasicService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CardOperationLogMapper cardOperationLogMapper;

    @Mock
    private BankDataFeignClient bankDataFeignClient;

    @Mock
    private CardBinFeignClient cardBinFeignClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testVerifySupportBankInfo_UnsupportedBank() {
        // Arrange
        VerifyCardBinSupportBo input = new VerifyCardBinSupportBo();
        input.setCardNo("1234567890123456789"); // 无效卡号或不支持的银行
        input.setAssetBank(BankTypeEnum.ICBC); // 假设资产银行是工商银行
        input.setAssetId(1L);

        when(cardBasicService.getCardBinInfo(input.getCardNo())).thenReturn(null); // 模拟 getCardBinInfo 返回 null

        // Act
        cardBasicService.verifySupportBankInfo(input);

        // Assert
        assertFalse(input.getISuccess());
        assertEquals(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getMsg(), input.getMsg());
    }

    @Test
    void testVerifySupportBankInfo_SupportedBank() {
        // Arrange
        VerifyCardBinSupportBo input = new VerifyCardBinSupportBo();
        input.setCardNo("6222080603000001111"); // 示例卡号，假设属于招商银行
        input.setAssetBank(BankTypeEnum.CMB); // 假设资产银行也是招商银行
        input.setAssetId(1L);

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
        assertTrue(input.getISuccess());
    }

    @Test
    void testVerifySupportBankInfo_UnsupportedBankName() {
        // Arrange
        VerifyCardBinSupportBo input = new VerifyCardBinSupportBo();
        input.setCardNo("6222080603000001111"); // 示例卡号，假设属于招商银行
        input.setAssetBank(BankTypeEnum.ICBC); // 假设资产银行是工商银行
        input.setAssetId(1L);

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
        assertFalse(input.getISuccess());
        assertEquals(ChannelBusinessErrorEnum.NOT_SUPPORT_BANK.getMsg(), input.getMsg());
    }
}