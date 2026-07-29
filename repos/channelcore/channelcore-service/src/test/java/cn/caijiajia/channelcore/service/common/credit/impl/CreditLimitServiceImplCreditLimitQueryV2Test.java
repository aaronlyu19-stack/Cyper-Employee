package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.pricing.FeeRateInfo;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * CreditLimitServiceImpl#creditLimitQueryV2 方法单元测试
 *
 * @author liuchenglong
 * @date 2025/11/04
 */
public class CreditLimitServiceImplCreditLimitQueryV2Test {

    @InjectMocks
    private CreditLimitServiceImpl creditLimitService;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Mock
    private CreditQueryService creditQueryService;

    private static final String TEST_UID = "test_uid_001";
    private static final String TEST_CHANNEL = "test_channel";
    private static final String TEST_CUID = "test_cuid_001";
    private static final String TEST_SERIAL = "test_serial_001";
    private static final String TEST_LAWID = "test_lawid_001";

    private UserApply userApply;
    private CreditLimitBO creditLimitBO;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 准备 UserApply 数据
        userApply = new UserApply();
        userApply.setUid(TEST_UID);
        userApply.setChannel(TEST_CHANNEL);
        userApply.setCuid(TEST_CUID);
        userApply.setSerial(TEST_SERIAL);
        userApply.setLawid(TEST_LAWID);
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        // 准备 CreditLimitBO 数据
        creditLimitBO = new CreditLimitBO();
        creditLimitBO.setCreditLimit(100000);
        creditLimitBO.setUsedAmount(20000);
        creditLimitBO.setAvailableLimit(80000);
        creditLimitBO.setMinLoanAmount(50000);
        creditLimitBO.setAccountOpenTime(LocalDateTime.now().minusDays(30));
        creditLimitBO.setExpireDate(LocalDateTime.now().plusYears(1));
        creditLimitBO.setAccountStatus(AccountStatus.ACTIVE);
        creditLimitBO.setSupportPeriods(Arrays.asList(3, 6, 12));
        creditLimitBO.setUserStatus(null);

        // 默认 mock 行为
        when(userApplyWrapMapper.getUserApply(TEST_UID, TEST_CHANNEL)).thenReturn(userApply);
        when(creditQueryService.queryCreditLimit(TEST_CHANNEL, TEST_UID)).thenReturn(creditLimitBO);
    }

    /**
     * 测试场景1：用户不存在授信记录
     * 预期：抛出 ServiceException 异常
     */
    @Test(expected = ServiceException.class)
    public void testCreditLimitQueryV2_WhenUserApplyNotFound_ShouldThrowException() {
        // Given
        when(userApplyWrapMapper.getUserApply(TEST_UID, TEST_CHANNEL)).thenReturn(null);

        // When
        creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then - 期望抛出异常
    }

    /**
     * 测试场景2：最新授信记录未通过
     * 预期：抛出 BizException 异常
     */
    @Test(expected = BizException.class)
    public void testCreditLimitQueryV2_WhenCreditNotAccepted_ShouldThrowException() {
        // Given
        userApply.setStatus(CreditStatusEnum.DENIED.name());

        // When
        creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then - 期望抛出异常
    }

    /**
     * 测试场景3：正常场景 - CreditLimitBO 为 null
     * 预期：返回只包含基本用户信息的响应
     */
    @Test
    public void testCreditLimitQueryV2_WhenCreditLimitBOIsNull_ShouldReturnBasicResponse() {
        // Given
        when(creditQueryService.queryCreditLimit(TEST_CHANNEL, TEST_UID)).thenReturn(null);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertEquals(TEST_CUID, result.getUserId());
        assertEquals(TEST_SERIAL, result.getApplyNo());
        assertEquals(TEST_LAWID, result.getLawId());
        assertNull(result.getCreditAmount());
        assertNull(result.getUsedAmount());
    }

    /**
     * 测试场景4：正常场景 - 有完整额度信息
     * 预期：返回包含完整信息的响应
     */
    @Test
    public void testCreditLimitQueryV2_WhenCreditLimitBOExists_ShouldReturnCompleteResponse() {
        // Given
        // setUp 中已配置

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertEquals(TEST_CUID, result.getUserId());
        assertEquals(TEST_SERIAL, result.getApplyNo());
        assertEquals(TEST_LAWID, result.getLawId());
        assertEquals(TEST_UID, result.getUid());

        // 验证额度信息（分转元）
        assertEquals(new BigDecimal("1000.00"), result.getCreditAmount());
        assertEquals(new BigDecimal("200.00"), result.getUsedAmount());
        assertEquals(new BigDecimal("800.00"), result.getAvailableAmount());
        assertEquals(new BigDecimal("500.00"), result.getStartLoanAmount());

        // 验证账户状态
        assertEquals(Integer.valueOf(1), result.getStatus());
        assertEquals(AccountStatus.ACTIVE.name(), result.getAccountStatus());

        // 验证期数
        assertEquals(Arrays.asList(3, 6, 12), result.getSupportPeriods());
        assertEquals(Integer.valueOf(12), result.getMaxLoanPeriods());

        // 验证日期字段
        assertNotNull(result.getEffectiveDate());
        assertNotNull(result.getExpireDate());
        assertNotNull(result.getAccoCreatedDate());
        assertNotNull(result.getAccoExpireDate());
    }

    /**
     * 测试场景5：账户状态为非活跃状态
     * 预期：status 字段为 0
     */
    @Test
    public void testCreditLimitQueryV2_WhenAccountStatusIsNotActive_ShouldReturnStatusZero() {
        // Given
        creditLimitBO.setAccountStatus(AccountStatus.INACTIVE);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertEquals(Integer.valueOf(0), result.getStatus());
        assertEquals(AccountStatus.INACTIVE.name(), result.getAccountStatus());
    }

    /**
     * 测试场景6：支持期数列表为空
     * 预期：maxLoanPeriods 为 null
     */
    @Test
    public void testCreditLimitQueryV2_WhenSupportPeriodsIsEmpty_ShouldNotSetMaxLoanPeriods() {
        // Given
        creditLimitBO.setSupportPeriods(null);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertNull(result.getSupportPeriods());
        assertNull(result.getMaxLoanPeriods());
    }

    /**
     * 测试场景7：有费率信息
     * 预期：返回转换后的费率列表
     */
    @Test
    public void testCreditLimitQueryV2_WhenFeeRateInfoExists_ShouldReturnConvertedFeeRates() {
        // Given
        FeeRateInfo feeRateInfo1 = new FeeRateInfo();
        feeRateInfo1.setStage(3);
        feeRateInfo1.setFeeRate(new BigDecimal("5.0000"));
        feeRateInfo1.setAnnualFeeRate(new BigDecimal("18.0000"));

        FeeRateInfo feeRateInfo2 = new FeeRateInfo();
        feeRateInfo2.setStage(6);
        feeRateInfo2.setFeeRate(new BigDecimal("4.5000"));
        feeRateInfo2.setAnnualFeeRate(new BigDecimal("16.0000"));

        List<FeeRateInfo> feeRateInfoList = Arrays.asList(feeRateInfo1, feeRateInfo2);
        creditLimitBO.setFeeRateInfoList(feeRateInfoList);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertNotNull(result.getFeeRateInfoList());
        assertEquals(2, result.getFeeRateInfoList().size());

        CreditLimitResponse.FeeRateResp feeRate1 = result.getFeeRateInfoList().get(0);
        assertEquals(Integer.valueOf(3), feeRate1.getStage());
        // 费率从百分比转为小数（除以100）
        assertEquals(0.05F, feeRate1.getFeeRate(), 0.0001);
        assertEquals(0.18F, feeRate1.getAnnualFeeRate(), 0.0001);
    }

    /**
     * 测试场景8：费率信息包含 null 值
     * 预期：null 值被转换为 0
     */
    @Test
    public void testCreditLimitQueryV2_WhenFeeRateContainsNull_ShouldConvertToZero() {
        // Given
        FeeRateInfo feeRateInfo = new FeeRateInfo();
        feeRateInfo.setStage(3);
        feeRateInfo.setFeeRate(null);
        feeRateInfo.setAnnualFeeRate(null);

        creditLimitBO.setFeeRateInfoList(Collections.singletonList(feeRateInfo));

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertNotNull(result.getFeeRateInfoList());
        assertEquals(1, result.getFeeRateInfoList().size());

        CreditLimitResponse.FeeRateResp feeRate = result.getFeeRateInfoList().get(0);
        assertEquals(0.0F, feeRate.getFeeRate(), 0.0001);
        assertEquals(0.0F, feeRate.getAnnualFeeRate(), 0.0001);
    }

    /**
     * 测试场景9：用户已注销
     * 预期：closed 字段设置为 Y
     */
    @Test
    public void testCreditLimitQueryV2_WhenUserIsCancelled_ShouldSetClosedFlag() {
        // Given
        creditLimitBO.setUserStatus(UserStatus.CLOSED);
        when(creditQueryService.isUserCancelled(UserStatus.CLOSED, null)).thenReturn(true);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertEquals(Indicator.Y.name(), result.getClosed());
        verify(creditQueryService).isUserCancelled(UserStatus.CLOSED, null);
    }

    /**
     * 测试场景10：用户未注销
     * 预期：closed 字段为 null
     */
    @Test
    public void testCreditLimitQueryV2_WhenUserIsNotCancelled_ShouldNotSetClosedFlag() {
        // Given
        creditLimitBO.setUserStatus(null);
        when(creditQueryService.isUserCancelled(any(), any())).thenReturn(false);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertNull(result.getClosed());
        verify(creditQueryService).isUserCancelled(any(), any());
    }

    /**
     * 测试场景11：账户被管制
     * 预期：blocked 字段被设置
     */
    @Test
    public void testCreditLimitQueryV2_WhenAccountIsBlocked_ShouldSetBlockedFlag() {
        // Given
        creditLimitBO.setBlocked(cn.caijiajia.channelcoreapi.constants.Indicator.Y);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertEquals(cn.caijiajia.channelcoreapi.constants.Indicator.Y.name(), result.getBlocked());
    }

    /**
     * 测试场景12：账户未被管制
     * 预期：blocked 字段为 null
     */
    @Test
    public void testCreditLimitQueryV2_WhenAccountIsNotBlocked_ShouldNotSetBlockedFlag() {
        // Given
        creditLimitBO.setBlocked(null);

        // When
        CreditLimitResponse result = creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        assertNotNull(result);
        assertNull(result.getBlocked());
    }

    /**
     * 测试场景13：验证所有依赖调用
     * 预期：正确调用 mapper 和 service
     */
    @Test
    public void testCreditLimitQueryV2_ShouldCallDependenciesCorrectly() {
        // When
        creditLimitService.creditLimitQueryV2(TEST_UID, TEST_CHANNEL);

        // Then
        verify(userApplyWrapMapper).getUserApply(TEST_UID, TEST_CHANNEL);
        verify(creditQueryService).queryCreditLimit(TEST_CHANNEL, TEST_UID);
        verify(creditQueryService).isUserCancelled(any(UserStatus.class), any());
    }
}