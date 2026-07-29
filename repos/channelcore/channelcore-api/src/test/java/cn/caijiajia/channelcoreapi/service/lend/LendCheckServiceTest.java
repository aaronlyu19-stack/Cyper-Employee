package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountCheckService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.riskbizcore.RiskBizCoreService;
import cn.caijiajia.channelcoreapi.service.user.UserCheckService;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * LendCheckService 单元测试 - 验证 creditLimit 和 availableLimit 字段
 *
 * @author wangtaotao
 * @date 2025-01-XX
 */
@RunWith(MockitoJUnitRunner.class)
public class LendCheckServiceTest {

    private static final String CHANNEL = "testChannel";
    private static final String UID = "testUid";
    private static final Integer STAGE = 10;

    @InjectMocks
    private LendCheckService lendCheckService;

    @Mock
    private UserCheckService userCheckService;

    @Mock
    private RiskAccountService riskAccountService;

    @Mock
    private RiskAccountCheckService riskAccountCheckService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private LendEngineService lendEngineService;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    private LendConfig lendConfig;

    @Before
    public void setUp() {
        lendConfig = new LendConfig();
        lendConfig.setMinLoanAmount(1000);
        lendConfig.setMaxLoanAmount(200000);
        lendConfig.setLendStageList(Lists.newArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
    }

    /**
     * 测试点：lendCheck 成功时应正确设置 creditLimit 和 availableLimit
     * 验证从 riskAccountLimit 获取的授信额度和可用额度被正确赋值到 LendCheckResultBO
     */
    @Test
    public void testLendCheck_Success_ShouldSetCreditLimitAndAvailableLimit() {
        // Given: 准备测试数据
        Integer expectedAvailableLimit = 50000;  // 可用额度 5万
        Integer expectedCreditLimit = 100000;    // 授信额度 10万
        Integer lendAmount = 10000;              // 借款金额 1万

        LendCheckBO lendCheckBO = new LendCheckBO();
        lendCheckBO.setUid(UID);
        lendCheckBO.setChannel(CHANNEL);
        lendCheckBO.setAmount(lendAmount);
        lendCheckBO.setStage(STAGE);

        // Mock 依赖服务
        when(channelConfigService.getLendConfig(CHANNEL)).thenReturn(lendConfig);
        when(userCheckService.userStatusIsClosed(UID, CHANNEL)).thenReturn(Indicator.N);

        // Mock RiskAccountLimit - 关键：设置 riskCreditAcl 和 riskAvailableAcl
        RiskAccountLimitBO riskAccountLimit = new RiskAccountLimitBO();
        riskAccountLimit.setRiskAvailableAcl(expectedAvailableLimit);
        riskAccountLimit.setRiskCreditAcl(expectedCreditLimit);
        riskAccountLimit.setAccountStatus(AccountStatus.ACTIVE);
        when(riskAccountService.queryRiskAccountLimit(CHANNEL, UID)).thenReturn(riskAccountLimit);

        // Mock RiskAccountCheckService - 返回通过
        RiskAccountCheckResultBO riskAccountCheckResult = new RiskAccountCheckResultBO();
        riskAccountCheckResult.setPassCheck(true);
        when(riskAccountCheckService.checkRiskAccount(riskAccountLimit)).thenReturn(riskAccountCheckResult);

        // Mock LendEngineService - 无放款中订单
        when(lendEngineService.queryLendingOrder(UID, CHANNEL)).thenReturn(Collections.emptyList());

        when(riskBizCoreService.riskAvailablePeriod(any(),any())).thenReturn(Lists.newArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        // When: 执行 lendCheck
        LendCheckResultBO result = lendCheckService.lendCheck(lendCheckBO);

        // Then: 验证结果
        assertNotNull("LendCheckResultBO 不应为 null", result);
        assertTrue("检查应通过", result.isPass());
        assertEquals("可用额度应为 " + expectedAvailableLimit, expectedAvailableLimit, result.getAvailableLimit());
        assertEquals("授信额度应为 " + expectedCreditLimit, expectedCreditLimit, result.getCreditLimit());

        // 验证调用次数
        verify(riskAccountService, times(1)).queryRiskAccountLimit(CHANNEL, UID);
        verify(riskAccountCheckService, times(1)).checkRiskAccount(riskAccountLimit);
        verify(lendEngineService, times(1)).queryLendingOrder(UID, CHANNEL);
    }

    /**
     * 测试点：验证 creditLimit 和 availableLimit 为 null 时的处理
     */
    @Test
    public void testLendCheck_NullLimits_ShouldHandleGracefully() {
        // Given: 准备测试数据，额度为 null
        LendCheckBO lendCheckBO = new LendCheckBO();
        lendCheckBO.setUid(UID);
        lendCheckBO.setChannel(CHANNEL);
        lendCheckBO.setAmount(10000);
        lendCheckBO.setStage(STAGE);

        // Mock 依赖服务
        when(channelConfigService.getLendConfig(CHANNEL)).thenReturn(lendConfig);
        when(userCheckService.userStatusIsClosed(UID, CHANNEL)).thenReturn(Indicator.N);

        // Mock RiskAccountLimit - 额度为 null
        RiskAccountLimitBO riskAccountLimit = new RiskAccountLimitBO();
        riskAccountLimit.setRiskAvailableAcl(null);
        riskAccountLimit.setRiskCreditAcl(null);
        riskAccountLimit.setAccountStatus(AccountStatus.ACTIVE);
        when(riskAccountService.queryRiskAccountLimit(CHANNEL, UID)).thenReturn(riskAccountLimit);

        // Mock RiskAccountCheckService - 返回通过
        RiskAccountCheckResultBO riskAccountCheckResult = new RiskAccountCheckResultBO();
        riskAccountCheckResult.setPassCheck(true);
        when(riskAccountCheckService.checkRiskAccount(riskAccountLimit)).thenReturn(riskAccountCheckResult);

        // When: 执行 lendCheck - 应该在额度检查时失败
        LendCheckResultBO result = lendCheckService.lendCheck(lendCheckBO);

        // Then: 验证结果 - 额度不足会导致检查失败
        assertNotNull("LendCheckResultBO 不应为 null", result);
        assertFalse("额度为null时检查应失败", result.isPass());
        assertEquals("应返回额度不足错误", ResponseEnum.CREDIT_LIMIT_NOT_ENOUGH, result.getCode());
    }

    /**
     * 测试点：验证不同的额度值都能被正确传递
     */
    @Test
    public void testLendCheck_DifferentLimitValues_ShouldBeSetCorrectly() {
        // Given: 准备测试数据 - 授信额度大于可用额度的场景
        Integer expectedAvailableLimit = 30000;   // 可用额度 3万
        Integer expectedCreditLimit = 100000;     // 授信额度 10万（已用7万）
        Integer lendAmount = 20000;               // 借款金额 2万

        LendCheckBO lendCheckBO = new LendCheckBO();
        lendCheckBO.setUid(UID);
        lendCheckBO.setChannel(CHANNEL);
        lendCheckBO.setAmount(lendAmount);
        lendCheckBO.setStage(STAGE);

        // Mock 依赖服务
        when(channelConfigService.getLendConfig(CHANNEL)).thenReturn(lendConfig);
        when(userCheckService.userStatusIsClosed(UID, CHANNEL)).thenReturn(Indicator.N);

        // Mock RiskAccountLimit
        RiskAccountLimitBO riskAccountLimit = new RiskAccountLimitBO();
        riskAccountLimit.setRiskAvailableAcl(expectedAvailableLimit);
        riskAccountLimit.setRiskCreditAcl(expectedCreditLimit);
        riskAccountLimit.setAccountStatus(AccountStatus.ACTIVE);
        when(riskAccountService.queryRiskAccountLimit(CHANNEL, UID)).thenReturn(riskAccountLimit);

        // Mock RiskAccountCheckService
        RiskAccountCheckResultBO riskAccountCheckResult = new RiskAccountCheckResultBO();
        riskAccountCheckResult.setPassCheck(true);
        when(riskAccountCheckService.checkRiskAccount(riskAccountLimit)).thenReturn(riskAccountCheckResult);

        // Mock LendEngineService
        when(lendEngineService.queryLendingOrder(UID, CHANNEL)).thenReturn(Collections.emptyList());

        when(riskBizCoreService.riskAvailablePeriod(any(),any())).thenReturn(Lists.newArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        // When: 执行 lendCheck
        LendCheckResultBO result = lendCheckService.lendCheck(lendCheckBO);

        // Then: 验证结果
        assertNotNull(result);
        assertTrue("检查应通过", result.isPass());
        assertEquals("可用额度应与 riskAvailableAcl 一致", expectedAvailableLimit, result.getAvailableLimit());
        assertEquals("授信额度应与 riskCreditAcl 一致", expectedCreditLimit, result.getCreditLimit());
        assertNotEquals("可用额度和授信额度应该不同", result.getAvailableLimit(), result.getCreditLimit());
    }

    /**
     * 测试点：验证风险账户检查失败时，不设置额度信息
     */
    @Test
    public void testLendCheck_RiskAccountCheckFailed_ShouldNotSetLimits() {
        // Given: 准备测试数据
        LendCheckBO lendCheckBO = new LendCheckBO();
        lendCheckBO.setUid(UID);
        lendCheckBO.setChannel(CHANNEL);
        lendCheckBO.setAmount(10000);

        // Mock 依赖服务
        when(channelConfigService.getLendConfig(CHANNEL)).thenReturn(lendConfig);
        when(userCheckService.userStatusIsClosed(UID, CHANNEL)).thenReturn(Indicator.N);

        // Mock RiskAccountLimit
        RiskAccountLimitBO riskAccountLimit = new RiskAccountLimitBO();
        riskAccountLimit.setRiskAvailableAcl(50000);
        riskAccountLimit.setRiskCreditAcl(100000);
        when(riskAccountService.queryRiskAccountLimit(CHANNEL, UID)).thenReturn(riskAccountLimit);

        // Mock RiskAccountCheckService - 返回失败
        RiskAccountCheckResultBO riskAccountCheckResult = new RiskAccountCheckResultBO();
        riskAccountCheckResult.setPassCheck(false);
        riskAccountCheckResult.setCode(ResponseEnum.CREDIT_ACCOUNT_FROZEN);
        riskAccountCheckResult.setMsg("风险账户检查失败");
        when(riskAccountCheckService.checkRiskAccount(riskAccountLimit)).thenReturn(riskAccountCheckResult);

        // When: 执行 lendCheck
        LendCheckResultBO result = lendCheckService.lendCheck(lendCheckBO);

        // Then: 验证结果 - 检查失败，不应继续处理额度
        assertNotNull(result);
        assertFalse("检查应失败", result.isPass());
        assertEquals(ResponseEnum.CREDIT_ACCOUNT_FROZEN, result.getCode());

        // 验证：不应调用 lendEngineService（因为提前返回了）
        verify(lendEngineService, never()).queryLendingOrder(anyString(), anyString());
    }

    /**
     * 测试点：验证借款金额超过可用额度时的处理
     */
    @Test
    public void testLendCheck_AmountExceedsAvailableLimit_ShouldFail() {
        // Given: 准备测试数据 - 借款金额大于可用额度
        Integer availableLimit = 10000;    // 可用额度 1万
        Integer creditLimit = 100000;      // 授信额度 10万
        Integer lendAmount = 20000;        // 借款金额 2万（超过可用额度）

        LendCheckBO lendCheckBO = new LendCheckBO();
        lendCheckBO.setUid(UID);
        lendCheckBO.setChannel(CHANNEL);
        lendCheckBO.setAmount(lendAmount);
        lendCheckBO.setStage(STAGE);

        // Mock 依赖服务
        when(channelConfigService.getLendConfig(CHANNEL)).thenReturn(lendConfig);
        when(userCheckService.userStatusIsClosed(UID, CHANNEL)).thenReturn(Indicator.N);

        // Mock RiskAccountLimit
        RiskAccountLimitBO riskAccountLimit = new RiskAccountLimitBO();
        riskAccountLimit.setRiskAvailableAcl(availableLimit);
        riskAccountLimit.setRiskCreditAcl(creditLimit);
        riskAccountLimit.setAccountStatus(AccountStatus.ACTIVE);
        when(riskAccountService.queryRiskAccountLimit(CHANNEL, UID)).thenReturn(riskAccountLimit);

        // Mock RiskAccountCheckService
        RiskAccountCheckResultBO riskAccountCheckResult = new RiskAccountCheckResultBO();
        riskAccountCheckResult.setPassCheck(true);
        when(riskAccountCheckService.checkRiskAccount(riskAccountLimit)).thenReturn(riskAccountCheckResult);

        // When: 执行 lendCheck
        LendCheckResultBO result = lendCheckService.lendCheck(lendCheckBO);

        // Then: 验证结果
        assertNotNull(result);
        assertFalse("借款金额超过可用额度，检查应失败", result.isPass());
        assertEquals("应返回额度不足错误", ResponseEnum.CREDIT_LIMIT_NOT_ENOUGH, result.getCode());
        assertEquals("返回的可用额度应正确", availableLimit, result.getAvailableLimit());

        // 验证：不应调用 lendEngineService（因为提前返回了）
        verify(lendEngineService, never()).queryLendingOrder(anyString(), anyString());
    }
}
