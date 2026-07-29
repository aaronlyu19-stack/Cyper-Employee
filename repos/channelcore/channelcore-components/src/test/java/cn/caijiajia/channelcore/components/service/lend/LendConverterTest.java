package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.GuaranteeCompanyMapBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.UserLendInfoBO;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.enums.TradeModel;
import cn.caijiajia.channelcore.req.LendApplyRequest;
import cn.caijiajia.channelcore.vo.UserLendInfoVo;
import cn.caijiajia.tradengine.lend.common.req.LendSubmitReq;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * LendConverter 单元测试
 * 测试外部综合费率字段映射
 *
 * @author channel-dev
 * @date 2026-03-05
 */
public class LendConverterTest {

    @InjectMocks
    private LendConverter lendConverter;

    @Mock
    private ConfigIntegrationService configIntegrationService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBuildApplyReq_WithExternalComprehensiveRate() {
        // Given
        LendApplyInfoBo lendApplyInfoBo = createMockLendApplyInfoBo();
        BigDecimal externalComprehensiveRate = new BigDecimal("12.5");
        lendApplyInfoBo.getUserLendInfo().setExternalComprehensiveRate(externalComprehensiveRate);

        // When
        LendSubmitReq lendSubmitReq = lendConverter.buildApplyReq(lendApplyInfoBo);

        // Then
        assertNotNull("LendSubmitReq不应为空", lendSubmitReq);
        assertEquals("外部综合费率映射失败", externalComprehensiveRate, lendSubmitReq.getExternalComprehensiveRate());
    }

    @Test
    public void testBuildApplyReq_WithNullExternalComprehensiveRate() {
        // Given
        LendApplyInfoBo lendApplyInfoBo = createMockLendApplyInfoBo();
        lendApplyInfoBo.getUserLendInfo().setExternalComprehensiveRate(null);

        // When
        LendSubmitReq lendSubmitReq = lendConverter.buildApplyReq(lendApplyInfoBo);

        // Then
        assertNotNull("LendSubmitReq不应为空", lendSubmitReq);
        assertNull("外部综合费率应该为null", lendSubmitReq.getExternalComprehensiveRate());
    }

    @Test
    public void testBuildApplyReq_WithZeroExternalComprehensiveRate() {
        // Given
        LendApplyInfoBo lendApplyInfoBo = createMockLendApplyInfoBo();
        BigDecimal zeroRate = BigDecimal.ZERO;
        lendApplyInfoBo.getUserLendInfo().setExternalComprehensiveRate(zeroRate);

        // When
        LendSubmitReq lendSubmitReq = lendConverter.buildApplyReq(lendApplyInfoBo);

        // Then
        assertNotNull("LendSubmitReq不应为空", lendSubmitReq);
        assertEquals("外部综合费率应该为0", zeroRate, lendSubmitReq.getExternalComprehensiveRate());
    }

    @Test
    public void testBuildApplyReq_ExternalComprehensiveRatePrecision() {
        // Given
        LendApplyInfoBo lendApplyInfoBo = createMockLendApplyInfoBo();
        BigDecimal preciseRate = new BigDecimal("12.34567");
        lendApplyInfoBo.getUserLendInfo().setExternalComprehensiveRate(preciseRate);

        // When
        LendSubmitReq lendSubmitReq = lendConverter.buildApplyReq(lendApplyInfoBo);

        // Then
        assertNotNull("LendSubmitReq不应为空", lendSubmitReq);
        assertEquals("外部综合费率精度保持正确", preciseRate, lendSubmitReq.getExternalComprehensiveRate());
    }

    @Test
    public void testConvertReq_WithExternalComprehensiveRate() {
        // Given
        LendApplyRequest request = new LendApplyRequest();
        request.setLendSerial("TEST_SERIAL_001");
        request.setUid("TEST_UID_001");

        UserLendInfoVo userLendInfoVo = new UserLendInfoVo();
        userLendInfoVo.setTradeModel(TradeModel.NORMAL);
        userLendInfoVo.setLendAmount(100000);
        userLendInfoVo.setStage(12);
        userLendInfoVo.setLendPurpose("test");
        userLendInfoVo.setProductCd("TEST_PRODUCT");
        userLendInfoVo.setLendDate(new Date());
        userLendInfoVo.setLendFeeRate(new BigDecimal("10.5"));
        userLendInfoVo.setExternalComprehensiveRate(new BigDecimal("15.8"));

        request.setUserLendInfo(userLendInfoVo);

        // Mock ConfigIntegrationService
        ChannelConfigBo channelConfigBo = new ChannelConfigBo();
        List<GuaranteeCompanyMapBo> guaranteeCompanyList = new ArrayList<>();
        channelConfigBo.setGuaranteeCompanyList(guaranteeCompanyList);
        when(configIntegrationService.getChannelConfigBo(anyString())).thenReturn(channelConfigBo);

        // When
        LendApplyInfoBo lendApplyInfoBo = lendConverter.convertReq(request, "TEST_CHANNEL");

        // Then
        assertNotNull("LendApplyInfoBo不应为空", lendApplyInfoBo);
        assertEquals("外部综合费率映射失败",
                     userLendInfoVo.getExternalComprehensiveRate(),
                     lendApplyInfoBo.getUserLendInfo().getExternalComprehensiveRate());
    }

    /**
     * 创建模拟的LendApplyInfoBo对象
     */
    private LendApplyInfoBo createMockLendApplyInfoBo() {
        LendApplyInfoBo lendApplyInfoBo = new LendApplyInfoBo();
        lendApplyInfoBo.setLendSerial("TEST_SERIAL_001");
        lendApplyInfoBo.setUid("TEST_UID_001");
        lendApplyInfoBo.setChannel("TEST_CHANNEL");

        UserLendInfoBO userLendInfo = new UserLendInfoBO();
        userLendInfo.setTradeModel(TradeModel.NORMAL);
        userLendInfo.setLendAmount(100000);
        userLendInfo.setStage(12);
        userLendInfo.setLendPurpose("test");
        userLendInfo.setProductCd("TEST_PRODUCT");
        userLendInfo.setLendDate(new Date());
        userLendInfo.setLendFeeRate(new BigDecimal("10.5"));
        userLendInfo.setAssetBank("TEST_BANK");
        userLendInfo.setAssetId("TEST_ASSET_ID");
        userLendInfo.setGuaranteeCompany("TEST_GUARANTEE_COMPANY");

        lendApplyInfoBo.setUserLendInfo(userLendInfo);

        return lendApplyInfoBo;
    }
}