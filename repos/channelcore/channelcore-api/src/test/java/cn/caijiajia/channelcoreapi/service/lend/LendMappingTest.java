package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendConfirmBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendExtendInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * LendMappingTest
 *
 * @author liuchenglong
 * @date 2025-07-22 19:51
 */
class LendMappingTest {
    private LendMapping lendMapping;

    @BeforeEach
    void setUp() {
        lendMapping = Mappers.getMapper(LendMapping.class);
    }

    /**
     * Test case: channel is not null and does not start with "API_"
     * Expected: "API_"+channel
     */
    @Test
    void testConvertToLeLendConfirmBO_ChannelWithoutAPI() {
        LendSubmitBO submitBO = new LendSubmitBO();
        submitBO.setChannel("CHANNEL1");
        submitBO.setBusinessType("BIZ_TYPE");
        submitBO.setLendSerial("SERIAL123");
        submitBO.setCardId("CARD123");
        submitBO.setBank("BANK_ABC");
        submitBO.setAssetId("ASSET_001");
        submitBO.setAmount(1000);
        submitBO.setPurpose("LOAN_PURPOSE");
        submitBO.setUsableCouponId("COUPON_001");
        submitBO.setProductCode("PROD_001");
        submitBO.setExtendInfo(new LendExtendInfo().setKsLoanMode("NORMAL"));

        LeLendConfirmBO confirmBO = lendMapping.convertToLeLendConfirmBO(submitBO);

        assertEquals("API_CHANNEL1", confirmBO.getLendSource());
        assertEquals("BIZ_TYPE", confirmBO.getBizType());
        assertEquals("SERIAL123", confirmBO.getBizSerial());
        assertEquals("CARD123", confirmBO.getLendCardId());
        assertEquals("CARD123", confirmBO.getRepayCardId());
        assertEquals("BANK_ABC", confirmBO.getAssetBank());
        assertEquals("ASSET_001", confirmBO.getAssetProductId());
        assertEquals(1000, confirmBO.getLendAmount());
        assertTrue(confirmBO.getSkipVcode());
        assertEquals("LOAN_PURPOSE", confirmBO.getLendPurpose());
        assertEquals("COUPON_001", confirmBO.getCouponId());
        assertEquals("PROD_001", confirmBO.getProduct());
        assertEquals("PROD_001", confirmBO.getProductCd());
        assertTrue(confirmBO.getExtField() != null && confirmBO.getExtField().containsKey("ksLoanMode"));
        assertEquals("NORMAL", confirmBO.getExtField().get("ksLoanMode"));
    }

    /**
     * Test case: channel starts with "API_"
     * Expected: channel remains unchanged
     */
    @Test
    void testConvertToLeLendConfirmBO_ChannelWithAPI() {
        LendSubmitBO submitBO = new LendSubmitBO();
        submitBO.setChannel("API_CHANNEL2");

        LeLendConfirmBO confirmBO = lendMapping.convertToLeLendConfirmBO(submitBO);
        assertEquals("API_CHANNEL2", confirmBO.getLendSource());
    }

    /**
     * Test case: channel is null
     * Expected: channel remains null
     */
    @Test
    void testConvertToLeLendConfirmBO_ChannelIsNull() {
        LendSubmitBO submitBO = new LendSubmitBO();
        submitBO.setChannel(null);

        LeLendConfirmBO confirmBO = lendMapping.convertToLeLendConfirmBO(submitBO);
        assertNull(confirmBO.getLendSource());
    }

    /**
     * Test case: channel is empty string
     * Expected: channel remains empty
     */
    @Test
    void testConvertToLeLendConfirmBO_ChannelIsEmpty() {
        LendSubmitBO submitBO = new LendSubmitBO();
        submitBO.setChannel("");

        LeLendConfirmBO confirmBO = lendMapping.convertToLeLendConfirmBO(submitBO);
        assertEquals("", confirmBO.getLendSource());
    }
}
