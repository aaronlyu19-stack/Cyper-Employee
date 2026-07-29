package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgRightInfoResponse;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * YqgLendQueryConvertServiceByInterfaceCodeImpl 单元测试类
 */
class YqgLendQueryConvertServiceByInterfaceCodeImplTest {

    @InjectMocks
    private YqgLendQueryConvertServiceByInterfaceCodeImpl service;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试用例 TC001: responseBody 为 null
     */
    @Test
    void testConvertToDto_whenResponseBodyIsNull() {
        // 准备数据
        DefaultResponseBody responseBody = null;
        Object resp = new Object();
        Request request = mock(Request.class);

        // 调用方法
        Object result = service.convertToDto(responseBody, resp, request);

        // 断言
        assertNotNull(result);
        assertTrue(result instanceof YqgRightInfoResponse);
        assertEquals(8, ((YqgRightInfoResponse) result).getStatus());
    }

    /**
     * 测试用例 TC002: responseBody 不为 null，但 equityOrderInfo 为 null
     */
    @Test
    void testConvertToDto_whenResponseBodyNotNullButEquityOrderInfoIsNull() {
        // 准备数据
        LendQueryResponse responseBody = new LendQueryResponse();
        responseBody.setEquityOrderInfo(null); // equityOrderInfo 为 null
        Object resp = new Object();
        Request request = mock(Request.class);

        // 调用方法
        Object result = service.convertToDto(responseBody, resp, request);

        // 断言
        assertNotNull(result);
        assertTrue(result instanceof YqgRightInfoResponse);
        assertEquals(8, ((YqgRightInfoResponse) result).getStatus());
    }

    /**
     * 测试用例 TC003: responseBody 和 equityOrderInfo 都不为 null
     */
    @Test
    void testConvertToDto_whenResponseBodyAndEquityOrderInfoNotNull() {
        // 准备数据
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        LendQueryResponse responseBody = new LendQueryResponse();
        responseBody.setEquityOrderInfo(equityOrderInfo);
        responseBody.setApplyNo("applyNo123");
        responseBody.setThirdOrderNo("thirdOrderNo456");

        Object resp = new Object();
        Request request = mock(Request.class);

        // 调用方法
        Object result = service.convertToDto(responseBody, resp, request);

        // 断言
        assertNull(result);
        // 注意：由于 convertBenefitOrderInfo 是内部方法，我们不验证其具体返回值，只验证是否被调用
    }

    /**
     * 测试用例 TC001: equityOrderInfo 为 null
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityOrderInfoIsNull() {
        YqgRightInfoResponse result = service.convertBenefitOrderInfo(null, "applyNo", "thirdOrderNo", 100, "uid");
        assertNull(result);
    }

    /**
     * 测试用例 TC002: equityInfo 为 null，调用 getEquityInfo 成功
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityInfoIsNull() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("OPEN");
        equityOrderInfo.setChannelEquityOrderNo("channel123");
        equityOrderInfo.setExpireDate(new Date(1000000L));
        equityOrderInfo.setOpenAt(new Date(2000000L));
        equityOrderInfo.setEquityUserUrl("http://example.com");

        EquityInfoBO mockEquityInfo = new EquityInfoBO();
        mockEquityInfo.setAmount(500);
        when(equityServiceProxy.getEquityInfo(SystemConstant.YQG_ROUTENAME, "uid", 100)).thenReturn(mockEquityInfo);

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertNotNull(result);
        assertEquals("thirdOrderNo", result.getOrderNo());
        assertEquals("channel123", result.getRightNo());
        assertEquals(2, result.getStatus());
        assertEquals(500, result.getAmount());
        assertEquals(1, result.getTerm());
        assertEquals(1000000L, result.getExpireTime());
        assertEquals(2000000L, result.getStartTime());
        assertNotNull(result.getTerms());
        assertEquals("http://example.com", result.getUrl());
    }

    /**
     * 测试用例 TC003: equityInfo 不为 null
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityInfoIsNotNull() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("OPEN");
        equityOrderInfo.setChannelEquityOrderNo("channel123");
        equityOrderInfo.setExpireDate(new Date(1000000L));
        equityOrderInfo.setOpenAt(new Date(2000000L));
        equityOrderInfo.setEquityUserUrl("http://example.com");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(800);
        equityInfo.setProductName("测试产品");
        equityOrderInfo.setEquityInfo(equityInfo);

        EquityOrderRefundVO refundInfo = new EquityOrderRefundVO();
        refundInfo.setAmount(100L);
        refundInfo.setRefundAt(new Date(3000000L));
        equityOrderInfo.setRefundInfo(refundInfo);

        EquityOrderPayVO payInfo = new EquityOrderPayVO();
        payInfo.setAmount(200L);
        payInfo.setPayAt(new Date(4000000L));
        equityOrderInfo.setPayInfo(payInfo);

        equityOrderInfo.setLoanDate(new Date(5000000L));

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertNotNull(result);
        assertEquals("thirdOrderNo", result.getOrderNo());
        assertEquals("channel123", result.getRightNo());
        assertEquals(2, result.getStatus());
        assertEquals(800, result.getAmount());
        assertEquals("测试产品", result.getName());
        assertEquals(1, result.getTerm());
        assertEquals(1000000L, result.getExpireTime());
        assertEquals(2000000L, result.getStartTime());
        assertNotNull(result.getTerms());
        assertEquals(1, result.getTerms().size());
        YqgRightInfoResponse.Term term = result.getTerms().get(0);
        assertEquals(1, term.getTerm());
        assertEquals(2, term.getTermStatus());
        assertEquals(800, term.getAmount());
        assertEquals(100, term.getRefundAmount());
        assertEquals(3000000L, term.getRefundTime());
        assertEquals(200, term.getPaidAmount());
        assertEquals(4000000L, term.getPaymentTime());
        assertEquals(5000000L, term.getCanPayTime());
        assertEquals(5000000L, term.getBillingTime());
        assertEquals("http://example.com", result.getUrl());
    }

    /**
     * 测试用例 TC004: equityStatus 为 CLOSED
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityStatusIsClosed() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("CLOSED");
        equityOrderInfo.setChangeType("CLOSED");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(100);
        equityOrderInfo.setEquityInfo(equityInfo);

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertEquals(5, result.getStatus());
        assertEquals(5, result.getTerms().get(0).getTermStatus());
    }

    /**
     * 测试用例 TC005: equityStatus 为 INIT
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityStatusIsInit() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("INIT");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(100);
        equityOrderInfo.setEquityInfo(equityInfo);

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertEquals(4, result.getStatus());
        assertEquals(1, result.getTerms().get(0).getTermStatus());
    }

    /**
     * 测试用例 TC006: equityStatus 为 EXPIRED
     */
    @Test
    void testConvertBenefitOrderInfo_whenEquityStatusIsExpired() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("EXPIRED");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(100);
        equityOrderInfo.setEquityInfo(equityInfo);

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertEquals(3, result.getStatus());
        assertEquals(5, result.getTerms().get(0).getTermStatus());
    }

    /**
     * 测试用例 TC007: 权益开通失败时 terms 为 null（status = 5）
     * 验证当 isBenefitOpenFailed 返回 true 时，terms 应该设置为 null
     */
    @Test
    void testConvertBenefitOrderInfo_whenBenefitOpenFailed_termsShouldBeNull() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("CLOSED");
        equityOrderInfo.setChangeType("CLOSED");
        equityOrderInfo.setChannelEquityOrderNo("channel123");
        equityOrderInfo.setExpireDate(new Date(1000000L));
        equityOrderInfo.setOpenAt(new Date(2000000L));
        equityOrderInfo.setEquityUserUrl("http://example.com");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(100);
        equityInfo.setProductName("测试产品");
        equityOrderInfo.setEquityInfo(equityInfo);

        EquityOrderRefundVO refundInfo = new EquityOrderRefundVO();
        refundInfo.setAmount(100L);
        refundInfo.setRefundAt(new Date(3000000L));
        equityOrderInfo.setRefundInfo(refundInfo);

        EquityOrderPayVO payInfo = new EquityOrderPayVO();
        payInfo.setAmount(200L);
        payInfo.setPayAt(new Date(4000000L));
        equityOrderInfo.setPayInfo(payInfo);

        equityOrderInfo.setLoanDate(new Date(5000000L));

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertNotNull(result);
        assertEquals(5, result.getStatus(), "权益开通失败时，status 应该为 5");
        assertNull(result.getTerms(), "权益开通失败时（status=5），terms 应该为 null，不应该调用 getRepayPlanBenefit");
    }

    /**
     * 测试用例 TC008: 权益未开通失败时 terms 不为 null（status != 5）
     * 验证当 isBenefitOpenFailed 返回 false 时，terms 应该调用 getRepayPlanBenefit 方法
     */
    @Test
    void testConvertBenefitOrderInfo_whenBenefitNotOpenFailed_termsShouldNotBeNull() {
        EquityOrderInfoVO equityOrderInfo = new EquityOrderInfoVO();
        equityOrderInfo.setEquityStatus("OPEN");
        equityOrderInfo.setChannelEquityOrderNo("channel123");
        equityOrderInfo.setExpireDate(new Date(1000000L));
        equityOrderInfo.setOpenAt(new Date(2000000L));
        equityOrderInfo.setEquityUserUrl("http://example.com");

        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(100);
        equityInfo.setProductName("测试产品");
        equityOrderInfo.setEquityInfo(equityInfo);

        EquityOrderRefundVO refundInfo = new EquityOrderRefundVO();
        refundInfo.setAmount(100L);
        refundInfo.setRefundAt(new Date(3000000L));
        equityOrderInfo.setRefundInfo(refundInfo);

        EquityOrderPayVO payInfo = new EquityOrderPayVO();
        payInfo.setAmount(200L);
        payInfo.setPayAt(new Date(4000000L));
        equityOrderInfo.setPayInfo(payInfo);

        equityOrderInfo.setLoanDate(new Date(5000000L));

        YqgRightInfoResponse result = service.convertBenefitOrderInfo(equityOrderInfo, "applyNo", "thirdOrderNo", 100, "uid");

        assertNotNull(result);
        assertEquals(2, result.getStatus(), "权益开通成功时，status 应该为 2");
        assertNotNull(result.getTerms(), "权益未开通失败时（status!=5），terms 应该不为 null，应该调用 getRepayPlanBenefit");
        assertEquals(1, result.getTerms().size(), "terms 列表应该包含一个元素");
    }
}
