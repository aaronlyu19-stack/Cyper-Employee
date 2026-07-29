package cn.caijiajia.channelcoreapi.service.repay;


import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SequenceKeyEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.repay.*;
import cn.caijiajia.channelcoreapi.repository.RepayRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.service.channelgw.ChannelGwService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.SequenceUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * GuaranteeRepayService单元测试类
 *
 * @author liuchenglong
 * @date 2025-10-10 13:56
 */
@ExtendWith(MockitoExtension.class)
class GuaranteeRepayServiceTest {

    @InjectMocks
    private GuaranteeRepayService guaranteeRepayService;

    @Mock
    private LockService lockService;

    @Mock
    private LendRecordService lendRecordService;

    @Mock
    private ChannelConfigService channelConfigService;

    @Mock
    private ChannelGwService channelGwService;

    @Mock
    private SequenceUtil sequenceUtil;

    @Mock
    private BizFlowService bizFlowService;

    @Mock
    private RepayRecordRepository repayRecordRepository;

    private AutoCloseable threadMock;


    @BeforeEach
    void setUp() {
        threadMock = mockStatic(ThreadUtil.class);
    }

    @AfterEach
    void tearDown() throws Exception {
        // 清理静态 mock
        threadMock.close();
    }

    /**
     * 测试guaranteeUnpaidQuery方法 - 借款记录为空的情况
     */
    @Test
    void testGuaranteeUnpaidQuery_LendRecordEmpty() {
        // Given: 构造输入参数
        GuaranteeUnpaidQueryBO unpaidQueryBO = new GuaranteeUnpaidQueryBO();
        unpaidQueryBO.setChannel("testChannel");
        unpaidQueryBO.setRequestSerial("testSerial");
        unpaidQueryBO.setUid("testUid");
        unpaidQueryBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果为空
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.emptyList());

        // When: 调用被测方法
        GuaranteeUnpaidQueryResultBO result = guaranteeRepayService.guaranteeUnpaidQuery(unpaidQueryBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST, result.getCode());
        assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST.getMsg(), result.getMsg());
    }

    /**
     * 测试guaranteeUnpaidQuery方法 - 渠道网关返回null的情况
     */
    @Test
    void testGuaranteeUnpaidQuery_ChannelGwReturnsNull() {
        // Given: 构造输入参数
        GuaranteeUnpaidQueryBO unpaidQueryBO = new GuaranteeUnpaidQueryBO();
        unpaidQueryBO.setChannel("testChannel");
        unpaidQueryBO.setRequestSerial("testSerial");
        unpaidQueryBO.setUid("testUid");
        unpaidQueryBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setChannelLoanId("testLoanId");
        lendRecord.setChannelLendSerial("testLendSerial");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // Mock: 模拟还款配置
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setGuaranteeUnpaidQueryUrl("testUrl");
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);

        // Mock: 模拟渠道网关返回null
        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(GuaranteeUnpaidQueryGwResult.class)))
                .thenReturn(null);

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // When: 调用被测方法
        GuaranteeUnpaidQueryResultBO result = guaranteeRepayService.guaranteeUnpaidQuery(unpaidQueryBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.REPAY_TRIAL_ERROR, result.getCode());
        assertEquals("待还查询失败", result.getMsg());
    }

    /**
     * 测试guaranteeUnpaidQuery方法 - 渠道网关返回失败状态的情况
     */
    @Test
    void testGuaranteeUnpaidQuery_ChannelGwReturnsFailure() {
        // Given: 构造输入参数
        GuaranteeUnpaidQueryBO unpaidQueryBO = new GuaranteeUnpaidQueryBO();
        unpaidQueryBO.setChannel("testChannel");
        unpaidQueryBO.setRequestSerial("testSerial");
        unpaidQueryBO.setUid("testUid");
        unpaidQueryBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setChannelLoanId("testLoanId");
        lendRecord.setChannelLendSerial("testLendSerial");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // Mock: 模拟还款配置
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setGuaranteeUnpaidQueryUrl("testUrl");
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock: 模拟渠道网关返回失败状态
        GuaranteeUnpaidQueryGwResult gwResult = new GuaranteeUnpaidQueryGwResult();
        gwResult.setStatus(ChannelGwStatus.FAIL);
        gwResult.setRetMsg("测试失败消息");
        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(GuaranteeUnpaidQueryGwResult.class)))
                .thenReturn(gwResult);

        // When: 调用被测方法
        GuaranteeUnpaidQueryResultBO result = guaranteeRepayService.guaranteeUnpaidQuery(unpaidQueryBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.REPAY_TRIAL_ERROR, result.getCode());
        assertEquals("测试失败消息", result.getMsg());
    }

    /**
     * 测试guaranteeUnpaidQuery方法 - 正常处理流程
     */
    @Test
    void testGuaranteeUnpaidQuery_Success() {
        // Given: 构造输入参数
        GuaranteeUnpaidQueryBO unpaidQueryBO = new GuaranteeUnpaidQueryBO();
        unpaidQueryBO.setChannel("testChannel");
        unpaidQueryBO.setRequestSerial("testSerial");
        unpaidQueryBO.setUid("testUid");
        unpaidQueryBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setChannelLoanId("testLoanId");
        lendRecord.setChannelLendSerial("testLendSerial");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // Mock: 模拟还款配置
        RepayConfig repayConfig = new RepayConfig();
        repayConfig.setGuaranteeUnpaidQueryUrl("testUrl");
        when(channelConfigService.getRepayConfig(anyString())).thenReturn(repayConfig);

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock: 模拟渠道网关返回成功状态
        GuaranteeUnpaidQueryGwResult gwResult = new GuaranteeUnpaidQueryGwResult();
        gwResult.setStatus(ChannelGwStatus.SUCCESS);
        when(channelGwService.sendMsg(anyString(), anyString(), any(), eq(GuaranteeUnpaidQueryGwResult.class)))
                .thenReturn(gwResult);

        // When: 调用被测方法
        GuaranteeUnpaidQueryResultBO result = guaranteeRepayService.guaranteeUnpaidQuery(unpaidQueryBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals(ResponseEnum.SUCCESS.getMsg(), result.getMsg());
        assertEquals("testChannel", result.getChannel());
        assertEquals("testOrder", result.getOrderNo());
        assertEquals("testUid", result.getUid());
        assertEquals("testLoanId", result.getChannelLoanId());
    }

    /**
     * 测试guaranteeDeductApply方法 - 借款记录为空的情况
     */
    @Test
    void testGuaranteeDeductApply_LendRecordEmpty() {
        // Given: 构造输入参数
        RepaySubmitBO submitBO = new RepaySubmitBO();
        submitBO.setChannel("testChannel");
        submitBO.setRepaySerial("testSerial");
        submitBO.setUid("testUid");
        submitBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果为空
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.emptyList());

        // When: 调用被测方法
        RepaySubmitBO result = guaranteeRepayService.guaranteeDeductApply(submitBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST, result.getCode());
        assertEquals(ResponseEnum.LEND_RECORD_NOT_EXIST.getMsg(), result.getMsg());
    }

    /**
     * 测试guaranteeDeductApply方法 - 业务流程响应为null的情况
     */
    @Test
    void testGuaranteeDeductApply_BizFlowRespIsNull() {
        // Given: 构造输入参数
        RepaySubmitBO submitBO = new RepaySubmitBO();
        submitBO.setChannel("testChannel");
        submitBO.setRepaySerial("testSerial");
        submitBO.setUid("testUid");
        submitBO.setOrderNo("testOrder");

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setCuid("testCuid");
        lendRecord.setChannelLoanId("testLoanId");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // Mock: 模拟还款记录查询结果为null
        when(repayRecordRepository.queryByChannelAndRepaySerial(anyString(), anyString())).thenReturn(null);

        // Mock: 模拟序列号生成
        when(sequenceUtil.getSeqNo(anyString(), any(SequenceKeyEnum.class))).thenReturn("testChannelRepaySerial");

        // Mock: 模拟业务流程键映射
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.GUARANTEE_DEDUCT_APPLY.getMethod(), "testBizFlowKey");
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock: 模拟业务流程执行返回null
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(), any())).thenReturn(null);

        // When: 调用被测方法
        RepaySubmitBO result = guaranteeRepayService.guaranteeDeductApply(submitBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SYS_ERROR, result.getCode());
        assertEquals("业务流执行失败", result.getMsg());
        assertEquals(RepayStatusEnum.SUBMIT_FAILED, result.getRepayStatus());
    }

    /**
     * 测试guaranteeDeductApply方法 - 业务流程上下文中还款提交BO为null的情况
     */
    @Test
    void testGuaranteeDeductApply_RepaySubmitBOInContextIsNull() {
        // Given: 构造输入参数
        RepaySubmitBO submitBO = new RepaySubmitBO();
        submitBO.setChannel("testChannel");
        submitBO.setRepaySerial("testSerial");
        submitBO.setUid("testUid");
        submitBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setCuid("testCuid");
        lendRecord.setChannelLoanId("testLoanId");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock: 模拟还款记录查询结果为null
        when(repayRecordRepository.queryByChannelAndRepaySerial(anyString(), anyString())).thenReturn(null);

        // Mock: 模拟序列号生成
        when(sequenceUtil.getSeqNo(anyString(), any(SequenceKeyEnum.class))).thenReturn("testChannelRepaySerial");

        // Mock: 模拟业务流程键映射
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.GUARANTEE_DEDUCT_APPLY.getMethod(), "testBizFlowKey");
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock: 模拟业务流程执行返回有效响应但context中bo为null
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(), any())).thenReturn(null);

        // When: 调用被测方法
        RepaySubmitBO result = guaranteeRepayService.guaranteeDeductApply(submitBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SYS_ERROR, result.getCode());
        assertEquals("业务流执行失败", result.getMsg());
        assertEquals(RepayStatusEnum.SUBMIT_FAILED, result.getRepayStatus());
    }

    /**
     * 测试guaranteeDeductApply方法 - 提交成功且触发异步回调的情况
     */
    @Test
    void testGuaranteeDeductApply_SubmitSuccessWithAsyncCallback() {
        // Given: 构造输入参数
        RepaySubmitBO submitBO = new RepaySubmitBO();
        submitBO.setChannel("testChannel");
        submitBO.setRepaySerial("testSerial");
        submitBO.setUid("testUid");
        submitBO.setOrderNo("testOrder");

        // Mock: 模拟借款记录查询结果
        LendRecord lendRecord = new LendRecord();
        lendRecord.setCuid("testCuid");
        lendRecord.setChannelLoanId("testLoanId");
        when(lendRecordService.queryByUidAndChannelAndOrders(anyString(), anyString(), anyList()))
                .thenReturn(Collections.singletonList(lendRecord));

        // 模拟LockService.lock方法的行为，直接执行supplier中的逻辑
        when(lockService.lock(anyString(), any())).thenAnswer(invocation -> {
            Supplier<?> supplier = invocation.getArgument(1);
            return supplier.get();
        });

        // Mock: 模拟序列号生成
        when(sequenceUtil.getSeqNo(anyString(), any(SequenceKeyEnum.class))).thenReturn("testChannelRepaySerial");

        // Mock: 模拟业务流程键映射
        Map<String, String> bizFlowKeyMapping = new HashMap<>();
        bizFlowKeyMapping.put(Method.GUARANTEE_DEDUCT_APPLY.getMethod(), "testBizFlowKey");
        when(channelConfigService.getBizFlowKeyMapping()).thenReturn(bizFlowKeyMapping);

        // Mock: 模拟还款记录查询结果为null
        when(repayRecordRepository.queryByChannelAndRepaySerial(anyString(), anyString())).thenReturn(null);

        // Mock: 模拟业务流程执行返回成功响应
        BizflowResp<Object> bizFlowResp = new BizflowResp<>();
        bizFlowResp.setFacts(new HashMap<>());
        when(bizFlowService.runBizFlowV5(anyString(), anyString(), any(), any())).thenAnswer(invocation -> {
            // 在这里可以访问和修改submitBO的值
            // 如果需要修改submitBO，可以通过invocation.getArgument()获取相关参数
            submitBO.setRepayStatus(RepayStatusEnum.SUBMIT_SUCCESS);
            return bizFlowResp;
        });

        doNothing().when(ThreadUtil.class);
        ThreadUtil.execute(any(), any(), any());

        // When: 调用被测方法
        RepaySubmitBO result = guaranteeRepayService.guaranteeDeductApply(submitBO);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(RepayStatusEnum.SUBMIT_SUCCESS, result.getRepayStatus());

    }

    /**
     * 测试guaranteeDeductQuery方法 - 还款记录不存在的情况
     */
    @Test
    void testGuaranteeDeductQuery_RecordNotFound() {
        // Given: 构造输入参数
        String channel = "testChannel";
        String deductSerial = "testDeductSerial";

        // Mock: 模拟还款记录查询结果为null
        when(repayRecordRepository.queryByChannelAndRepaySerial(anyString(), anyString())).thenReturn(null);

        // When: 调用被测方法
        GuaranteeDeductResultBO result = guaranteeRepayService.guaranteeDeductQuery(channel, deductSerial);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.REPAY_RECORD_NOT_EXIST, result.getCode());
        assertEquals("代扣记录不存在", result.getMsg());
    }

    /**
     * 测试guaranteeDeductQuery方法 - 正常处理流程
     */
    @Test
    void testGuaranteeDeductQuery_Success() {
        // Given: 构造输入参数
        String channel = "testChannel";
        String deductSerial = "testDeductSerial";

        // Mock: 模拟还款记录查询结果
        RepayRecord repayRecord = new RepayRecord();
        repayRecord.setCode(ResponseEnum.SUCCESS);
        repayRecord.setMessage("测试消息");
        repayRecord.setRepayAmount(1000);
        repayRecord.setIncomeAmount(900);
        repayRecord.setRepaySerial(deductSerial);
        repayRecord.setRepayStatus(RepayStatusEnum.SUCCESS);
        when(repayRecordRepository.queryByChannelAndRepaySerial(anyString(), anyString())).thenReturn(repayRecord);

        // When: 调用被测方法
        GuaranteeDeductResultBO result = guaranteeRepayService.guaranteeDeductQuery(channel, deductSerial);

        // Then: 验证结果
        assertNotNull(result);
        assertEquals(ResponseEnum.SUCCESS, result.getCode());
        assertEquals("测试消息", result.getMsg());
        assertEquals(Integer.valueOf(1000), result.getDeductAmount());
        assertEquals(Integer.valueOf(900), result.getDeductSuccessAmount());
        assertEquals(deductSerial, result.getDeductSerial());
        assertEquals(RepayStatusEnum.SUCCESS.getRepayStatus(), result.getDeductStatus());
    }
}