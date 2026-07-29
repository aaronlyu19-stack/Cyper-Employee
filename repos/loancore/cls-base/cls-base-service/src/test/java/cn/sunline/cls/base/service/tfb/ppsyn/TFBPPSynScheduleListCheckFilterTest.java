package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.config.WithdrawConfig;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.enums.Indicator;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/9/2 10:50 AM
 */
@RunWith(MockitoJUnitRunner.class)
public class TFBPPSynScheduleListCheckFilterTest {

    @InjectMocks
    private TFBPPSynScheduleListCheckFilter filter;

    @Mock
    private LogMonitorUtils logMonitorUtils;

    @Mock
    private LoanCoreAppConfig loanCoreAppConfig;

    private ClsTxnContext<PushReq, PushResp> context;
    private PushReq req;
    private PushResp resp;

    @Before
    public void setUp() {
        req = new PushReq();
        resp = new PushResp();
        context = new ClsTxnContext<>();
        context.setReqInfo(req);
        context.setRespInfo(resp);
    }

    @Test
    public void testProcess_WhenRespCodeIsBlank_ShouldContinue() {
        // Arrange
        req.setRespCode(null);

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, result);
    }

    @Test
    public void testProcess_WhenRespCodeNotSuccess_ShouldContinue() {
        // Arrange
        req.setRespCode("9999");

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, result);
    }

    @Test
    public void testProcess_WhenScheduleListIsEmpty_ShouldStopWithException() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        req.setScheduleList(new ArrayList<>());

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("还款计划不能为空", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    @Test
    public void testProcess_WhenCoupAmtIsNegative_ShouldStopWithException() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleReq.setCoupPrin(new BigDecimal("-1"));
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("优惠金额不能小于0", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    @Test
    public void testProcess_WhenNegativeCheckSwitchOff_ShouldContinue() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleReq.setOrigSchdPrin(new BigDecimal("-1")); // 这个会在negative check中检查
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        WithdrawConfig withdrawConfig = new WithdrawConfig();
        when(loanCoreAppConfig.getWithdrawConfig()).thenReturn(withdrawConfig);
        withdrawConfig.setCheckNegativeSwitch(false); // 关闭开关

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, result);
    }

    @Test
    public void testProcess_WhenAMCFlagMismatch_ShouldStopWithException() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        req.setWhetherAmc(Indicator.Y);

        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(false); // 不匹配
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("AMC标识异常", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    @Test
    public void testProcess_WhenFundCostIntRateGreaterThanOne_ShouldStopWithException() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        req.setFundCostIntRate(new BigDecimal("1.5")); // 大于1

        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // 设置AMC标识以避免AMC校验异常
        req.setWhetherAmc(Indicator.Y);
        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(true);
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertTrue(resp.getRespDesc().contains("保费切线字段异常"));
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    @Test
    public void testProcess_WhenAllCheckPassed_ShouldContinue() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        req.setWhetherAmc(Indicator.Y);
        req.setFundCostIntRate(new BigDecimal("0.8")); // 小于1

        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(true);
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleReq.setCoupPrin(BigDecimal.ZERO);
        scheduleReq.setOrigSchdPrin(BigDecimal.ZERO);
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        WithdrawConfig withdrawConfig = new WithdrawConfig();
        when(loanCoreAppConfig.getWithdrawConfig()).thenReturn(withdrawConfig);
        withdrawConfig.setCheckNegativeSwitch(false);

        // Act
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, result);
    }

    /**
     * 测试AMC标识校验：whenAmc为Y，但lendConfigs的amcFeeMode为false，应该抛出异常
     */
    @Test
    public void testAMCCheck_WhenAmcY_But_AmcFeeModeFalse_ShouldThrowException() {
        // Arrange
        req.setRespCode(RespCode.S_000.name());
        // 准备测试数据
        req.setWhetherAmc(Indicator.Y);
        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(false); // AMC费用模式为false
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // 执行测试并验证异常
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);

        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("AMC标识异常", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    /**
     * 测试AMC标识校验：whenAmc为Y，lendConfigs的amcFeeMode为true，应该通过校验
     */
    @Test
    public void testAMCCheck_WhenAmcY_And_AmcFeeModeTrue_ShouldPass() {
        // 准备测试数据
        req.setWhetherAmc(Indicator.Y);
        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(true); // AMC费用模式为true
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        // 添加必需的scheduleList避免其他校验干扰
        req.setScheduleList(new java.util.ArrayList<>());

        // 执行测试
        TFBPPSynScheduleListCheckFilter.ExecuteStatus status = filter.process(context);

        // 验证结果
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, status);
    }

    /**
     * 测试AMC标识校验：whenAmc为N，但lendConfigs的amcFeeMode为true，应该抛出异常
     */
    @Test
    public void testAMCCheck_WhenAmcN_But_AmcFeeModeTrue_ShouldThrowException() {
        // 设置成功响应码
        req.setRespCode(RespCode.S_000.name());
        // 准备测试数据
        req.setWhetherAmc(Indicator.N);
        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(true); // AMC费用模式为true
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        // 添加必需的scheduleList避免其他校验干扰
        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // 执行测试并验证异常
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);
        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("AMC标识异常", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());
    }

    /**
     * 测试AMC标识校验：whenAmc为N，lendConfigs的amcFeeMode为false，应该通过校验
     */
    @Test
    public void testAMCCheck_WhenAmcN_And_AmcFeeModeFalse_ShouldPass() {
        // 准备测试数据
        req.setWhetherAmc(Indicator.N);
        LoanConfigs loanConfigs = new LoanConfigs();
        LendConfigs lendConfigs = new LendConfigs();
        lendConfigs.setAmcFeeMode(false); // AMC费用模式为false
        loanConfigs.setLendConfigs(lendConfigs);
        req.setLoanConfigs(loanConfigs);

        // 添加必需的scheduleList避免其他校验干扰
        req.setScheduleList(new java.util.ArrayList<>());

        // 执行测试
        TFBPPSynScheduleListCheckFilter.ExecuteStatus status = filter.process(context);

        // 验证结果
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, status);
    }

    /**
     * 测试保费切线字段校验：fundCostIntRate大于1，应该抛出异常
     */
    @Test
    public void testFundCostIntRateCheck_WhenGreaterThanOne_ShouldThrowException() {
        // 设置成功响应码
        req.setRespCode(RespCode.S_000.name());
        // 准备测试数据
        req.setFundCostIntRate(new BigDecimal("1.5")); // 大于1的值

        // 添加必需的scheduleList避免其他校验干扰

        // 添加必需的scheduleList避免其他校验干扰
        List<ScheduleReq> scheduleList = new ArrayList<>();
        ScheduleReq scheduleReq = new ScheduleReq();
        scheduleList.add(scheduleReq);
        req.setScheduleList(scheduleList);

        // 执行测试并验证异常
        TFBPPSynScheduleListCheckFilter.ExecuteStatus result = filter.process(context);
        // Assert
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.STOP, result);
        assertEquals(RespCode.E_001.name(), resp.getRespCode());
        assertEquals("保费切线字段异常，1.5", resp.getRespDesc());
        assertEquals(SuccessType.N, resp.getSuccessInd());

    }

    /**
     * 测试保费切线字段校验：fundCostIntRate等于1，应该通过校验
     */
    @Test
    public void testFundCostIntRateCheck_WhenEqualToOne_ShouldPass() {
        // 准备测试数据
        req.setFundCostIntRate(BigDecimal.ONE); // 等于1

        // 添加必需的scheduleList避免其他校验干扰
        req.setScheduleList(new java.util.ArrayList<>());

        // 执行测试
        TFBPPSynScheduleListCheckFilter.ExecuteStatus status = filter.process(context);

        // 验证结果
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, status);
    }

    /**
     * 测试保费切线字段校验：fundCostIntRate小于1，应该通过校验
     */
    @Test
    public void testFundCostIntRateCheck_WhenLessThanOne_ShouldPass() {
        // 准备测试数据
        req.setFundCostIntRate(new BigDecimal("0.8")); // 小于1的值

        // 添加必需的scheduleList避免其他校验干扰
        req.setScheduleList(new java.util.ArrayList<>());

        // 执行测试
        TFBPPSynScheduleListCheckFilter.ExecuteStatus status = filter.process(context);

        // 验证结果
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, status);
    }

    /**
     * 测试保费切线字段校验：fundCostIntRate为null，应该通过校验
     */
    @Test
    public void testFundCostIntRateCheck_WhenNull_ShouldPass() {
        // 准备测试数据
        req.setFundCostIntRate(null); // null值

        // 添加必需的scheduleList避免其他校验干扰
        req.setScheduleList(new java.util.ArrayList<>());

        // 执行测试
        TFBPPSynScheduleListCheckFilter.ExecuteStatus status = filter.process(context);

        // 验证结果
        assertEquals(TFBPPSynScheduleListCheckFilter.ExecuteStatus.CONTINUE, status);
    }
}
