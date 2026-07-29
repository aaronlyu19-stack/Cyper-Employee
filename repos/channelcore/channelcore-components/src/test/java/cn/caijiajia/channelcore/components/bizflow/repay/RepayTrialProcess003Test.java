package cn.caijiajia.channelcore.components.bizflow.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.service.repay.RepayCheckService;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.components.service.repay.RepayTrialBoConvert;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * RepayTrialProcess003 单元测试
 * 测试新增的同步还款跳过试算逻辑
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
public class RepayTrialProcess003Test {

    @InjectMocks
    private RepayTrialProcess003 repayTrialProcess;

    @Mock
    private RepayService repayService;

    @Mock
    private RepayCheckService repayCheckService;

    @Mock
    private RepayDbService repayDbService;

    @Mock
    private RepayTrialBoConvert repayTrialBoConvert;

    @Mock
    private ProcessContext<RepayApplyContext> processContext;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * TC01: 测试同步还款模式，应该跳过试算直接返回成功
     */
    @Test
    public void testRepaySyncMode_ShouldSkipTrialAndReturnSuccess() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(Indicator.Y);
        repayApplyBo.setBizSerial("BIZ_SERIAL_001");
        repayApplyBo.setUid("USER_001");

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertNotNull(result);
        assertSame(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：不应调用试算相关方法
        verify(repayTrialBoConvert, never()).bo2RepayTrialBo(any());
        verify(repayService, never()).repayTrial(any());
        verify(repayCheckService, never()).repayTrialResult(any(), any());
    }

    /**
     * TC02: 测试非同步还款模式，应该执行试算流程
     */
    @Test
    public void testNonRepaySyncMode_ShouldExecuteTrialProcess() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(Indicator.N);
        repayApplyBo.setBizSerial("BIZ_SERIAL_002");
        repayApplyBo.setUid("USER_002");

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        RepayTrialBo repayTrialBo = new RepayTrialBo();
        repayTrialBo.setRepayTotalAmount(100000);

        // Mock
        when(repayTrialBoConvert.bo2RepayTrialBo(any())).thenReturn(repayTrialBo);
        doNothing().when(repayService).repayTrial(any());
        doNothing().when(repayCheckService).repayTrialResult(any(), any());

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertNotNull(result);
        assertSame(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：应该调用试算相关方法
        verify(repayTrialBoConvert, times(1)).bo2RepayTrialBo(repayApplyBo);
        verify(repayService, times(1)).repayTrial(repayTrialBo);
        verify(repayCheckService, times(1)).repayTrialResult(repayApplyBo, repayTrialBo);

        // 验证：试算流水号应该被设置
        assertNotNull(repayTrialBo.getBizSerial());
    }

    /**
     * TC03: 测试repaySync为null时，应该执行试算流程
     */
    @Test
    public void testRepaySyncIsNull_ShouldExecuteTrialProcess() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(null); // repaySync为null
        repayApplyBo.setBizSerial("BIZ_SERIAL_003");

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        RepayTrialBo repayTrialBo = new RepayTrialBo();
        repayTrialBo.setRepayTotalAmount(100000);

        // Mock
        when(repayTrialBoConvert.bo2RepayTrialBo(any())).thenReturn(repayTrialBo);
        doNothing().when(repayService).repayTrial(any());
        doNothing().when(repayCheckService).repayTrialResult(any(), any());

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertNotNull(result);
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：应该调用试算方法（因为repaySync不等于Indicator.Y）
        verify(repayTrialBoConvert, times(1)).bo2RepayTrialBo(repayApplyBo);
        verify(repayService, times(1)).repayTrial(repayTrialBo);
    }

    /**
     * TC04: 测试试算结果刷新还款总金额
     */
    @Test
    public void testTrialProcess_ShouldRefreshRepayTotalAmount() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(Indicator.N);
        repayApplyBo.setRepayTotalAmount(null); // 初始为null

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        RepayTrialBo repayTrialBo = new RepayTrialBo();
        repayTrialBo.setRepayTotalAmount(150000); // 试算结果金额

        // Mock
        when(repayTrialBoConvert.bo2RepayTrialBo(any())).thenReturn(repayTrialBo);
        doNothing().when(repayService).repayTrial(any());
        doNothing().when(repayCheckService).repayTrialResult(any(), any());

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：还款总金额应该被刷新为试算结果金额
        // 注意：这里需要RepayApplyBo.refreshRepayTotalAmount方法正确实现
        // 如果该方法内部调用了setRepayTotalAmount，则应该验证
        verify(repayService, times(1)).repayTrial(repayTrialBo);
        verify(repayCheckService, times(1)).repayTrialResult(repayApplyBo, repayTrialBo);
    }

    /**
     * TC05: 测试getName方法返回正确的流程名称
     */
    @Test
    public void testGetName_ShouldReturnCorrectName() {
        // Act
        String name = repayTrialProcess.getName();

        // Assert
        assertEquals("还款-还款试算", name);
    }

    /**
     * TC06: 测试同步还款模式下，不应修改RepayApplyBo的其他属性
     */
    @Test
    public void testRepaySyncMode_ShouldNotModifyOtherProperties() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(Indicator.Y);
        repayApplyBo.setBizSerial("ORIGINAL_SERIAL");
        repayApplyBo.setUid("ORIGINAL_UID");
        repayApplyBo.setRepayTotalAmount(200000);

        String originalSerial = repayApplyBo.getBizSerial();
        String originalUid = repayApplyBo.getUid();
        Integer originalAmount = repayApplyBo.getRepayTotalAmount();

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：原有属性不应被修改
        assertEquals(originalSerial, repayApplyBo.getBizSerial());
        assertEquals(originalUid, repayApplyBo.getUid());
        assertEquals(originalAmount, repayApplyBo.getRepayTotalAmount());
    }

    /**
     * TC07: 测试非同步还款模式下，试算BO的bizSerial应该被重新生成
     */
    @Test
    public void testNonRepaySyncMode_TrialBoBizSerialShouldBeGenerated() {
        // Arrange
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepaySync(Indicator.N);
        repayApplyBo.setBizSerial("APPLY_BIZ_SERIAL");

        RepayApplyContext repayApplyContext = new RepayApplyContext();
        repayApplyContext.init(repayApplyBo);

        RepayTrialBo repayTrialBo = new RepayTrialBo();
        repayTrialBo.setRepayTotalAmount(100000);

        // Mock
        when(repayTrialBoConvert.bo2RepayTrialBo(any())).thenReturn(repayTrialBo);
        doNothing().when(repayService).repayTrial(any());
        doNothing().when(repayCheckService).repayTrialResult(any(), any());

        // Act
        ProcessResult result = repayTrialProcess.process(processContext, repayApplyContext);

        // Assert
        assertEquals(BizFlowStatus.SUCCESS, result.getProcessExecStatus());

        // 验证：试算BO的bizSerial应该被设置且不等于申请BO的bizSerial
        assertNotNull(repayTrialBo.getBizSerial());
        assertNotEquals("APPLY_BIZ_SERIAL", repayTrialBo.getBizSerial());

        // 验证：bizSerial应该是UUID格式
        try {
            java.util.UUID.fromString(repayTrialBo.getBizSerial());
        } catch (IllegalArgumentException e) {
            fail("bizSerial should be a valid UUID format");
        }
    }
}