package cn.caijiajia.channelcore.service.common.equity;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.equity.EquityStatusEnum;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityUserUrlInfoBO;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.doCallRealMethod;

/**
 * 单元测试：EquityServiceProxy.canUseEquityLend()
 */
class EquityServiceProxyTest {

    private EquityService equityService;
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    private EquityServiceProxy equityServiceProxy;
    private ConfigsUtil configsUtil;


    @BeforeEach
    void setUp() throws Exception {
        equityService = mock(EquityService.class);
        lendOrderExtWrapMapper = mock(LendOrderExtWrapMapper.class);

        equityServiceProxy = new EquityServiceProxy();
        configsUtil = mock(ConfigsUtil.class);


        // 使用反射注入依赖
        setField(equityServiceProxy, "equityService", equityService);
        setField(equityServiceProxy, "lendOrderExtWrapMapper", lendOrderExtWrapMapper);
        setField(equityServiceProxy, "configsUtil", configsUtil);

        // 使用反射注入 equityService
        Field equityServiceField = EquityServiceProxy.class.getDeclaredField("equityService");
        equityServiceField.setAccessible(true);
        equityServiceField.set(equityServiceProxy, equityService);

        // 使用反射注入 lendOrderExtWrapMapper
        Field mapperField = EquityServiceProxy.class.getDeclaredField("lendOrderExtWrapMapper");
        mapperField.setAccessible(true);
        mapperField.set(equityServiceProxy, lendOrderExtWrapMapper);
    }


    /**
     * 测试用例：允许借款，无失败记录
     * 预期结果：返回 Y
     */
    @Test
    void testCanUseEquityLend_AllowAndNoFailedRecord() {
        // Arrange
        cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = mock(cn.caijiajia.channelcoreapi.config.LendConfig.class);
        when(equityService.judgeEquityPermitByGrayConfig(cn.caijiajia.channelcoreapi.constants.Indicator.Y, lendConfig, any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid("channel", "uid", LendOrderExtStatusEnum.FAIL.name())).thenReturn(null);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend("channel", "uid", Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * 测试用例：允许借款，有失败记录，但冷却期为0
     * 预期结果：返回 Y
     */
    @Test
    void testCanUseEquityLend_AllowButCoolTimeZero() {
        // Arrange
        cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = mock(cn.caijiajia.channelcoreapi.config.LendConfig.class);
        when(equityService.judgeEquityPermitByGrayConfig(cn.caijiajia.channelcoreapi.constants.Indicator.Y, lendConfig,any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendConfig.getEquityCoolTime()).thenReturn(0);

        LendOrderExt failedRecord = new LendOrderExt();
        failedRecord.setUpdatedAt(new Date());
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid("channel", "uid", LendOrderExtStatusEnum.FAIL.name())).thenReturn(failedRecord);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend("channel", "uid", Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * 测试用例：允许借款，有失败记录，且在冷却期内
     * 预期结果：返回 N
     */
    @Test
    void testCanUseEquityLend_AllowButInCoolTime() {
        // Arrange
        cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = mock(cn.caijiajia.channelcoreapi.config.LendConfig.class);
        when(equityService.judgeEquityPermitByGrayConfig(cn.caijiajia.channelcoreapi.constants.Indicator.Y, lendConfig, any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendConfig.getEquityCoolTime()).thenReturn(7);

        // 模拟失败记录的更新时间为当前时间前1天
        Date updatedAt = new Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000L);
        LendOrderExt failedRecord = new LendOrderExt();
        failedRecord.setUpdatedAt(updatedAt);
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid("channel", "uid", LendOrderExtStatusEnum.FAIL.name())).thenReturn(failedRecord);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend("channel", "uid", Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试用例：允许借款，有失败记录，但已过冷却期
     * 预期结果：返回 Y
     */
    @Test
    void testCanUseEquityLend_AllowButCoolTimeExpired() {
        // Arrange
        cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = mock(cn.caijiajia.channelcoreapi.config.LendConfig.class);
        when(equityService.judgeEquityPermitByGrayConfig(cn.caijiajia.channelcoreapi.constants.Indicator.Y, lendConfig, any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendConfig.getEquityCoolTime()).thenReturn(1);

        // 模拟失败记录的更新时间为当前时间前2天
        Date updatedAt = new Date(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000L);
        LendOrderExt failedRecord = new LendOrderExt();
        failedRecord.setUpdatedAt(updatedAt);
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid("channel", "uid", LendOrderExtStatusEnum.FAIL.name())).thenReturn(failedRecord);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend("channel", "uid", Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.Y, result);
    }


    /**
     * 测试用例：TC01 - lendOrderExt 为 null
     * 预期结果：返回 null
     */
    @Test
    void testQueryEquityOrderInfo_NullLendOrderExt_ReturnsNull() {
        EquityOrderInfoVO result = equityServiceProxy.queryEquityOrderInfo(null, new LendOrder());
        assertNull(result);
    }

    /**
     * 测试用例：TC02 - channelEquityOrderNo 为 null
     * 预期结果：返回 null
     */
    @Test
    void testQueryEquityOrderInfo_ChannelEquityOrderNoIsNull_ReturnsNull() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setChannelEquityOrderNo(null);
        EquityOrderInfoVO result = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, new LendOrder());
        assertNull(result);
    }

    /**
     * 测试用例：TC04 - equityOrderNo 为空，loanStatus 为 SUBMIT_FAIL
     * 预期结果：返回 EquityOrderInfoVO，equityStatus=CLOSED
     */
    @Test
    void testQueryEquityOrderInfo_EquityOrderNoNull_SubmitFail_ReturnsClosed() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setChannelEquityOrderNo("CH456");

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.SUBMIT_FAIL.name());

        EquityOrderInfoVO result = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);

        assertNotNull(result);
        assertEquals("CH456", result.getEquityOrderNo());
        assertEquals("CH456", result.getChannelEquityOrderNo());
        assertEquals(EquityStatusEnum.CLOSED.name(), result.getEquityStatus());
    }

    /**
     * 测试用例：TC05 - equityOrderNo 为空，loanStatus 为 LEND_FAIL
     * 预期结果：返回 EquityOrderInfoVO，equityStatus=CLOSED
     */
    @Test
    void testQueryEquityOrderInfo_EquityOrderNoNull_LendFail_ReturnsClosed() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setChannelEquityOrderNo("CH456");

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_FAIL.name());

        EquityOrderInfoVO result = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);

        assertNotNull(result);
        assertEquals("CH456", result.getEquityOrderNo());
        assertEquals("CH456", result.getChannelEquityOrderNo());
        assertEquals(EquityStatusEnum.CLOSED.name(), result.getEquityStatus());
    }

    /**
     * 测试用例：TC06 - equityOrderNo 为空，loanStatus 为其他值
     * 预期结果：返回 EquityOrderInfoVO，equityStatus=INIT
     */
    @Test
    void testQueryEquityOrderInfo_EquityOrderNoNull_OtherStatus_ReturnsInit() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        lendOrderExt.setChannelEquityOrderNo("CH456");

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());

        EquityOrderInfoVO result = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);

        assertNotNull(result);
        assertEquals("CH456", result.getEquityOrderNo());
        assertEquals("CH456", result.getChannelEquityOrderNo());
        assertEquals(EquityStatusEnum.INIT.name(), result.getEquityStatus());
    }

    /**
     * 反射工具方法：设置私有字段
     */
    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * 测试用例1：白名单通过
     * 条件：channelSupportEquityLend=Y，inEquityWhiteList=Y
     * 预期结果：返回 Y
     */
    @Test
    void testCanUseEquityLend_WhiteListPass() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";
        LendConfig lendConfig = mock(LendConfig.class);

        when(configsUtil.inEquityWhiteList(uid)).thenReturn(Indicator.Y);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.Y, result);
        verify(configsUtil).inEquityWhiteList(uid);
        verifyNoMoreInteractions(equityService); // 不应调用灰度判断
    }

    /**
     * 测试用例2：channelSupportEquityLend 为 null
     * 预期结果：返回 N
     */
    @Test
    void testCanUseEquityLend_ChannelSupportNull() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";
        LendConfig lendConfig = mock(LendConfig.class);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, null, lendConfig);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试用例3：lendConfig 为 null
     * 预期结果：返回 N
     */
    @Test
    void testCanUseEquityLend_LendConfigNull() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, Indicator.Y, null);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试用例4：灰度配置不允许借款
     * 预期结果：返回 N
     */
    @Test
    void testCanUseEquityLend_GrayConfigNotPermit() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";
        LendConfig lendConfig = mock(LendConfig.class);

        when(configsUtil.inEquityWhiteList(uid)).thenReturn(Indicator.N);
        when(equityService.judgeEquityPermitByGrayConfig(any(), any(), any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.N);

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.N, result);
        verify(equityService).judgeEquityPermitByGrayConfig(any(), any(), any());
    }

    /**
     * 测试用例5：冷却期内
     * 预期结果：返回 N
     */
    @Test
    void testCanUseEquityLend_InCoolDownPeriod() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";
        LendConfig lendConfig = mock(LendConfig.class);
        LendOrderExt failedRecord = new LendOrderExt();
        failedRecord.setUpdatedAt(new Date(System.currentTimeMillis() - 1000)); // 1秒前失败

        when(configsUtil.inEquityWhiteList(uid)).thenReturn(Indicator.N);
        when(equityService.judgeEquityPermitByGrayConfig(any(), any(), any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid(channel, uid, LendOrderExtStatusEnum.FAIL.name())).thenReturn(failedRecord);
        when(lendConfig.getEquityCoolTime()).thenReturn(1); // 冷却期1天

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试用例6：所有条件满足
     * 预期结果：返回 Y
     */
    @Test
    void testCanUseEquityLend_AllConditionsSatisfied() {
        // Arrange
        String channel = "testChannel";
        String uid = "testUid";
        LendConfig lendConfig = mock(LendConfig.class);
        LendOrderExt failedRecord = new LendOrderExt();
        failedRecord.setUpdatedAt(new Date(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000L)); // 两天前失败

        when(configsUtil.inEquityWhiteList(uid)).thenReturn(Indicator.N);
        when(equityService.judgeEquityPermitByGrayConfig(any(), any(), any())).thenReturn(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
        when(lendOrderExtWrapMapper.queryEquityLendOrdersByChannelAndUid(channel, uid, LendOrderExtStatusEnum.FAIL.name())).thenReturn(failedRecord);
        when(lendConfig.getEquityCoolTime()).thenReturn(1); // 冷却期1天

        // Act
        Indicator result = equityServiceProxy.canUseEquityLend(channel, uid, Indicator.Y, lendConfig);

        // Assert
        assertEquals(Indicator.Y, result);
    }
}
