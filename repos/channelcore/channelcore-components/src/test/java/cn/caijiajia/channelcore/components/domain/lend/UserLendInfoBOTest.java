package cn.caijiajia.channelcore.components.domain.lend;

import cn.caijiajia.channelcore.constants.enums.TradeModel;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.Assert.*;

/**
 * UserLendInfoBO 单元测试
 * 测试外部综合费率字段
 *
 * @author channel-dev
 * @date 2026-03-05
 */
public class UserLendInfoBOTest {

    private UserLendInfoBO userLendInfoBO;

    @Before
    public void setUp() {
        userLendInfoBO = new UserLendInfoBO();
    }

    @Test
    public void testSetExternalComprehensiveRate() {
        // Given
        BigDecimal expectedRate = new BigDecimal("12.5");

        // When
        userLendInfoBO.setExternalComprehensiveRate(expectedRate);

        // Then
        assertEquals("外部综合费率设置失败", expectedRate, userLendInfoBO.getExternalComprehensiveRate());
    }

    @Test
    public void testSetExternalComprehensiveRateWithNull() {
        // When
        userLendInfoBO.setExternalComprehensiveRate(null);

        // Then
        assertNull("外部综合费率应该可以为null", userLendInfoBO.getExternalComprehensiveRate());
    }

    @Test
    public void testExternalComprehensiveRateWithCompleteObject() {
        // Given
        BigDecimal externalComprehensiveRate = new BigDecimal("15.8");

        // When
        userLendInfoBO.setTradeModel(TradeModel.NORMAL);
        userLendInfoBO.setLendAmount(100000);
        userLendInfoBO.setStage(12);
        userLendInfoBO.setLendPurpose("test");
        userLendInfoBO.setProductCd("TEST_PRODUCT");
        userLendInfoBO.setLendDate(new Date());
        userLendInfoBO.setLendFeeRate(new BigDecimal("10.5"));
        userLendInfoBO.setExternalComprehensiveRate(externalComprehensiveRate);

        // Then
        assertNotNull("借款信息不应为空", userLendInfoBO);
        assertEquals("外部综合费率设置正确", externalComprehensiveRate, userLendInfoBO.getExternalComprehensiveRate());
        assertEquals("借款金额设置正确", Integer.valueOf(100000), userLendInfoBO.getLendAmount());
        assertEquals("交易模型设置正确", TradeModel.NORMAL, userLendInfoBO.getTradeModel());
    }
}