package cn.caijiajia.channelcore.difference.skzx.service.equity;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

/**
 * @author liuchenglong
 * @date 2025-08-01 11:26
 */
public class SkzxEquityServiceTest {
    @InjectMocks
    private SkzxEquityService skzxEquityService;

    @Mock
    private EquityServiceProxy equityServiceProxy;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试 buildMemBenefits 方法
     */
    @Test
    public void testBuildMemBenefits() {
        // 准备数据
        LendOrderExt lendOrderExt = new LendOrderExt();
        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setAmount(10000);
        equityInfo.setProductName("测试权益");
        equityInfo.setEquityProvider("测试提供商");
        equityInfo.setEquityProviderContact("123456789");
        equityOrderInfoVO.setEquityInfo(equityInfo);

        // 调用方法
        MemBenefits result = skzxEquityService.buildMemBenefits(lendOrderExt, equityOrderInfoVO);

        // 断言
        assertNotNull(result);
        assertEquals("100.00", result.getBenefitValue());
        assertEquals("测试权益", result.getBenefitName());
        assertEquals("测试提供商", result.getProviderName());
        assertEquals("123456789", result.getProviderPhoneNo());
    }

    /**
     * 测试 getBenefitsLink 方法
     */
    @Test
    public void testGetBenefitsLink() {
        // 准备数据
        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        EquityInfoVO equityInfo = new EquityInfoVO();
        equityInfo.setEquityUrlList(Collections.singletonList("http://example.com"));
        equityOrderInfoVO.setEquityInfo(equityInfo);
        equityOrderInfoVO.setEquityStatus("OPEN");

        LendOrderExt lendOrderExt = new LendOrderExt();

        EquityUserUrlInfoBO equityUserUrlInfoBO = new EquityUserUrlInfoBO();
        equityUserUrlInfoBO.setEquityUserUrl("http://user.example.com");

        when(equityServiceProxy.getEquityUserUrlInfoBO(any())).thenReturn(equityUserUrlInfoBO);

        // 调用方法
        String result = skzxEquityService.getBenefitsLink(equityOrderInfoVO, lendOrderExt);

        // 断言
        assertEquals("http://user.example.com", result);
    }

    /**
     * 测试 getExpirationTime 方法
     */
    @Test
    public void testGetExpirationTime() {
        // 准备数据
        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setExpireDate(new Date());
        EquityOrderRefundVO refundInfo = new EquityOrderRefundVO();
        refundInfo.setRefundAt(new Date(System.currentTimeMillis() - 100000)); // 早于 expireDate
        equityOrderInfoVO.setRefundInfo(refundInfo);

        // 调用方法
        String result = skzxEquityService.getExpirationTime(equityOrderInfoVO);

        // 断言
        assertNotNull(result);
        assertEquals(DateUtil.convert2Str(refundInfo.getRefundAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE), result);
    }

    /**
     * 测试 buildServiceFeePlanInfoList 方法
     */
    @Test
    public void testBuildServiceFeePlanInfoList() {
        // 准备数据
        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("123456");
        lendOrder.setCreatedAt(new Date());
        lendOrder.setLentTime(new Date());

        EquityOrderInfoVO equityOrderInfoVO = new EquityOrderInfoVO();
        equityOrderInfoVO.setEquityStatus("OPEN");
        equityOrderInfoVO.setOpenAt(new Date());

        EquityOrderPayVO payInfo = new EquityOrderPayVO();
        payInfo.setAmount(5000L);
        equityOrderInfoVO.setPayInfo(payInfo);

        // 调用方法
        List<ServiceFeePlanInfo> result = skzxEquityService.buildServiceFeePlanInfoList(lendOrder, equityOrderInfoVO);

        // 断言
        assertNotNull(result);
        assertEquals(1, result.size());
        ServiceFeePlanInfo info = result.get(0);
        assertEquals("123456", info.getPlanNo());
        assertEquals("0", info.getServiceFeeAmt());
        assertEquals("50.00", info.getActServiceFeeAmt());
    }
}
