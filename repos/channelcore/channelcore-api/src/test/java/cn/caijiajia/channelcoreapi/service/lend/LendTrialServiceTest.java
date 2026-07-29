package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.PreLendTrialApplyBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.FeeCalculatorService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 测试类-借款试算
 *
 * @author liuchenglong
 * @date 2025-07-01 10:12
 */
@ExtendWith(MockitoExtension.class)
class LendTrialServiceTest {

    @InjectMocks
    private LendTrialService lendTrialService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private FeeCalculatorService feeCalculatorService;

    @Mock
    private UserService userService;

    @Mock
    private LendTrialRecordService lendTrialRecordService;

    private PreLendTrialApplyBO validApplyBO;
    private LendConfig validLendConfig;
    private UserMapping userMapping;

    @BeforeEach
    void setUp() {
        // 初始化有效请求对象
        validApplyBO = new PreLendTrialApplyBO();
        validApplyBO.setChannel("testChannel");
        validApplyBO.setCuid("testCuid");
        validApplyBO.setChannelCreditSerial("serial123");
        validApplyBO.setAmount(5000);
        validApplyBO.setStage(12);
        validApplyBO.setAnnualFeeRate(new BigDecimal("0.1"));

        // 初始化有效配置
        validLendConfig = new LendConfig();
        validLendConfig.setMinLoanAmount(1000);
        validLendConfig.setMaxLoanAmount(10000);
        validLendConfig.setLoanAmountStep(1000);
        validLendConfig.setLendStageList(Arrays.asList(6, 12, 24));

        // 初始化用户映射
        userMapping = new UserMapping()
                .setUid("testUid")
                .setCuid("testCuid");
    }

    @Test
    void testLendTrialWithoutUidSuccess() {
        // 准备测试数据
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);
        LendTrialResultBO lendTrialResultBO = new LendTrialResultBO();
        lendTrialResultBO.setCode(ResponseEnum.SUCCESS);
        when(feeCalculatorService.loanTrial(any(PreLendTrialApplyBO.class), any(LendConfig.class)))
                .thenReturn(lendTrialResultBO);
        when(userService.getUserMapping("testChannel", "testCuid", "serial123")).thenReturn(userMapping);

        // 执行测试
        LendTrialResultBO result = lendTrialService.lendTrialWithoutUid(validApplyBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals("testUid", validApplyBO.getUid());

        // 验证交互次数
        verify(channelConfigService, times(1)).getLendConfig("testChannel");
        verify(feeCalculatorService, times(1)).loanTrial(any(PreLendTrialApplyBO.class), any(LendConfig.class));
        verify(userService, times(1)).getUserMapping("testChannel", "testCuid", "serial123");
        verify(lendTrialRecordService, times(1)).saveLendTrialRecord(any(LendTrialApplyBO.class), any(LendTrialResultBO.class));
    }


    @Test
    void testLendTrialWithInvalidAmountRange() {
        // 修改金额超出范围
        validApplyBO.setAmount(15000);

        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);

        // 执行并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.lendTrialWithoutUid(validApplyBO));

        assertEquals(ResponseEnum.LEND_AMT_CHECK_ERROR.getCode(), exception.getErrorCode());
    }

    @Test
    void testLendTrialWithInvalidAmountStep() {
        // 修改金额不满足步长要求
        validApplyBO.setAmount(1600);
        validLendConfig.setLoanAmountStep(500);

        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);

        // 执行并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.lendTrialWithoutUid(validApplyBO));

        assertEquals(ResponseEnum.LEND_AMT_CHECK_ERROR.getCode(), exception.getErrorCode());
    }

    @Test
    void testLendTrialWithUnsupportedStage() {
        // 修改为不支持的期数
        validApplyBO.setStage(18);
        validLendConfig.setLendStageList(Arrays.asList(6, 12, 24));

        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);

        // 执行并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.lendTrialWithoutUid(validApplyBO));

        assertEquals(ResponseEnum.LEND_STAGE_CHECK_ERROR.getCode(), exception.getErrorCode());
    }

    @Test
    void testLendTrialWithNullUserMapping() {
        // 用户映射不存在
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);
        LendTrialResultBO lendTrialResultBO = new LendTrialResultBO();
        lendTrialResultBO.setCode(ResponseEnum.SUCCESS);
        when(feeCalculatorService.loanTrial(any(PreLendTrialApplyBO.class), any(LendConfig.class)))
                .thenReturn(lendTrialResultBO);
        when(userService.getUserMapping("testChannel", "testCuid", "serial123")).thenReturn(null);

        // 执行测试
        LendTrialResultBO result = lendTrialService.lendTrialWithoutUid(validApplyBO);

        // 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertNull(validApplyBO.getUid());  // uid不应被设置
    }

    @Test
    void testLendTrialWithFeeCalculatorError() {
        // 模拟试算服务失败
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);
        when(feeCalculatorService.loanTrial(any(PreLendTrialApplyBO.class), any(LendConfig.class)))
                .thenThrow(new ApiBizException(ResponseEnum.LEND_TRIAL_ERROR));

        // 执行并验证异常
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.lendTrialWithoutUid(validApplyBO));

        assertEquals(ResponseEnum.LEND_TRIAL_ERROR.getCode(), exception.getErrorCode());
    }

    @Test
    void testLendTrialWithSaveRecordError() {
        // 模拟保存记录失败
        when(channelConfigService.getLendConfig("testChannel")).thenReturn(validLendConfig);
        LendTrialResultBO lendTrialResultBO = new LendTrialResultBO();
        lendTrialResultBO.setCode(ResponseEnum.SUCCESS);
        when(feeCalculatorService.loanTrial(any(PreLendTrialApplyBO.class), any(LendConfig.class)))
                .thenReturn(lendTrialResultBO);
        when(userService.getUserMapping("testChannel", "testCuid", "serial123")).thenReturn(userMapping);
        doThrow(new ApiBizException(500, "Save failed")).when(lendTrialRecordService)
                .saveLendTrialRecord(any(LendTrialApplyBO.class), any(LendTrialResultBO.class));

        // 执行测试
        ApiBizException exception = assertThrows(ApiBizException.class,
                () -> lendTrialService.lendTrialWithoutUid(validApplyBO));

        assertEquals("Save failed", exception.getMessage());
    }
}
