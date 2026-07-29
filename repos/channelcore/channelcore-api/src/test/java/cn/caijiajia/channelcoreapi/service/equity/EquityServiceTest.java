package cn.caijiajia.channelcoreapi.service.equity;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.equity.*;
import cn.caijiajia.channelcoreapi.domain.lend.RightInfoChangeMessage;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.vip.IVipShipDelegator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EquityServiceTest {

    private EquityService equityService;
    private DelegatorFactory delegatorFactory;
    private IVipShipDelegator vipShipDelegator;

    @BeforeEach
    public void setUp() throws Exception {
        delegatorFactory = mock(DelegatorFactory.class);
        vipShipDelegator = mock(IVipShipDelegator.class);
        equityService = new EquityService();

        // 使用反射注入 private 字段
        Field field = EquityService.class.getDeclaredField("delegatorFactory");
        field.setAccessible(true);
        field.set(equityService, delegatorFactory);
    }

    // ------------------ canUseEquityLend ------------------

    @Test
    public void testCanUseEquityLend_GrayConfigDisabled_ReturnsN() {
        LendConfig lendConfig = new LendConfig();
        Indicator result = equityService.canUseEquityLend("channel", "uid", Indicator.N, lendConfig);
        assertEquals(Indicator.N, result);
    }

    @Test
    public void testCanUseEquityLend_GrayConfigEnabledAndRandomBelowRatio_ReturnsY() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setEquityGrayRatio(BigDecimal.valueOf(100.00));

        EquityService spyService = Mockito.spy(equityService);

        // 直接 when(...) 拦截目标方法，并返回期望值
        when(spyService.judgeEquityPermitByGrayConfig(Indicator.Y, lendConfig, null))
                .thenReturn(Indicator.Y);

        Indicator result = spyService.canUseEquityLend("channel", "uid", Indicator.Y, lendConfig);
        assertEquals(Indicator.Y, result);
    }

    // ------------------ judgeEquityPermitByGrayConfig ------------------

    @Test
    public void testJudgeEquityPermitByGrayConfig_ChannelDisabled_ReturnsN() {
        Indicator result = equityService.judgeEquityPermitByGrayConfig(Indicator.N, null, null);
        assertEquals(Indicator.N, result);
    }

    @Test
    public void testJudgeEquityPermitByGrayConfig_LendConfigNull_ReturnsN() {
        Indicator result = equityService.judgeEquityPermitByGrayConfig(Indicator.Y, null, null);
        assertEquals(Indicator.N, result);
    }

    @Test
    public void testJudgeEquityPermitByGrayConfig_EquityGrayRatioNull_ReturnsN() {
        LendConfig lendConfig = new LendConfig();
        lendConfig.setEquityGrayRatio(null);
        Indicator result = equityService.judgeEquityPermitByGrayConfig(Indicator.Y, lendConfig, null);
        assertEquals(Indicator.N, result);
    }

    // ------------------ getEquityOrderInfo ------------------

    @Test
    public void testGetEquityOrderInfo_Success() {
        when(delegatorFactory.getDelegator(IVipShipDelegator.class)).thenReturn(vipShipDelegator);
        EquityOrderInfoBO mockBO = new EquityOrderInfoBO();
        when(vipShipDelegator.getEquityOrderInfo("order123")).thenReturn(mockBO);

        EquityOrderInfoBO result = equityService.getEquityOrderInfo("order123");
        assertNotNull(result);
    }



    // ------------------ getChannelEquitySubItem ------------------

    @Test
    public void testGetChannelEquitySubItem_EmptyList_ReturnsNull() throws Exception {
        Method method = EquityService.class.getDeclaredMethod("getChannelEquitySubItem", List.class);
        method.setAccessible(true);
        EquitySubItem result = (EquitySubItem) method.invoke(equityService, (Object) null);
        assertNull(result);
    }

    @Test
    public void testGetChannelEquitySubItem_NonEmptyList_ReturnsFirst() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        EquitySubItem item = new EquitySubItem();
        Method method = EquityService.class.getDeclaredMethod("getChannelEquitySubItem", List.class);
        method.setAccessible(true);

        List<EquitySubItem> testList = new java.util.ArrayList<>();
        testList.add(item);

        EquitySubItem result = (EquitySubItem) method.invoke(equityService, testList);
        assertNotNull(result);

    }

    // ------------------ handleRightInfoChangeNotify ------------------

    @Test
    public void testHandleRightInfoChangeNotify_NoException() {
        assertDoesNotThrow(() -> equityService.handleRightInfoChangeNotify(new RightInfoChangeMessage()));
    }

    // ------------------ getEquityContractList ------------------

    @Test
    public void testGetEquityContractList_Success() {
        when(delegatorFactory.getDelegator(IVipShipDelegator.class)).thenReturn(vipShipDelegator);
        when(vipShipDelegator.getEquityContractList("channel", 100, "uid")).thenReturn(Arrays.asList(new ContractInfoBO()));

        ContractListQueryBO queryBO = new ContractListQueryBO();
        queryBO.setChannel("channel");
        queryBO.setAmount(100);
        queryBO.setUid("uid");

        List<ContractInfoBO> result = equityService.getEquityContractList(queryBO);
        assertNotNull(result);
    }

    // ------------------ enhanceEquityUseUrl ------------------

    @Test
    public void testEnhanceEquityUseUrl_Success() {
        when(delegatorFactory.getDelegator(IVipShipDelegator.class)).thenReturn(vipShipDelegator);
        when(vipShipDelegator.getEquityUseUrl(any(EquityUserUrlInfoBO.class))).thenReturn("http://example.com");

        EquityUserUrlInfoBO urlInfoBO = new EquityUserUrlInfoBO();
        equityService.enhanceEquityUseUrl(urlInfoBO);
        assertEquals("http://example.com", urlInfoBO.getEquityUserUrl());
    }
}
