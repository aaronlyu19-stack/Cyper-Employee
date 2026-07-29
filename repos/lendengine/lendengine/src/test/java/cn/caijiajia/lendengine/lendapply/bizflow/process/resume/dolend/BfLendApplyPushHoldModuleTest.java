package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.client.api.NewBizFlowTask;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.process.api.impl.BizflowProcessContext;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.lend.ILendHoldService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.LendHoldResult;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import org.apache.commons.lang3.tuple.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BfLendApplyPushHoldModuleTest {

    @Mock
    private ILendHoldService lendHoldService;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private LendengineFunctions functions;

    @Mock
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @InjectMocks
    private BfLendApplyPushHoldModule bfLendApplyPushHoldModule;

    private ProcessContext<LendApplyCommitContext> processContext;
    private LendApplyCommitContext context;
    private LendApplyBo lendApplyBo;
    private LendApplyCommitInput input;
    private LendApply lendApply;

    @BeforeEach
    void setUp() {
        NewBizFlowTask bizFlowTask = new NewBizFlowTask();
        processContext = BizflowProcessContext.<LendApplyCommitContext>builder().bizFlowTask(bizFlowTask).build();
        context = new LendApplyCommitContext();
        bizFlowTask.setRequestParam(context);
        lendApplyBo = new LendApplyBo();
        input = new LendApplyCommitInput();
        input.setLendAmount(100000);
        lendApply = new LendApply();

        context.setLendApplyBo(lendApplyBo);
        context.setInput(input);

        // 初始化必要的对象
        lendApplyBo.fetchOrderHoldInfo().setHoldStartTime(new Date());

        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setAccountType("testAccountType");
        lendApplyBo.setAccount(account);

        LendApplyBo.LendRecordDataBo lendRecordDataBo = new LendApplyBo.LendRecordDataBo();
        lendRecordDataBo.setBizSerial("testBizSerial");
        lendRecordDataBo.setAssetId("1L");
        lendApplyBo.setLendRecordDataBo(lendRecordDataBo);

        input.setBizSerial("testBizSerial");
        lendApply.setBizSerial("testBizSerial");
        lendApply.setApplyStatus(LendApplyStatus.lending);
        lendApply.setLendApplyNo("testLendApplyNo");
        lendApply.setOrderNo("testOrderNo");
        lendApply.setAssetProductId("1L");
    }

    @Test
    void testOrderHoldType() {
        OrderHoldTypeEnum result = bfLendApplyPushHoldModule.orderHoldType();
        assertEquals(OrderHoldTypeEnum.PUSH_HOLD, result);
    }

    @Test
    void testGetNeedHoldAndHoldEndTime_WhenPushHoldV2ReturnsHold() {
        // 准备数据
        when(lendHoldService.pushHoldV2(lendApplyBo))
                .thenReturn(Pair.of(LendHoldResult.pushHold, "Test hold reason"));

        // 执行测试
        Pair<Boolean, Long> result = bfLendApplyPushHoldModule.getNeedHoldAndHoldEndTime(processContext);

        // 验证结果
        assertTrue(result.getLeft());
        assertEquals(Long.MAX_VALUE, result.getRight().longValue());
        assertEquals("Test hold reason", lendApplyBo.fetchOrderHoldInfo().getHoldReason());
    }

    @Test
    void testGetNeedHoldAndHoldEndTime_WhenPushHoldV2NotHoldButPushHoldByDecisionHold() {
        // 准备数据
        when(lendHoldService.pushHoldV2(lendApplyBo))
                .thenReturn(Pair.of(LendHoldResult.continueLend, "No hold"));

        when(lendHoldService.pushHoldByDecision(processContext))
                .thenReturn(Pair.of(LendHoldResult.pushHold, "Decision hold reason"));

        // 执行测试
        Pair<Boolean, Long> result = bfLendApplyPushHoldModule.getNeedHoldAndHoldEndTime(processContext);

        // 验证结果
        assertTrue(result.getLeft());
        assertEquals(Long.MAX_VALUE, result.getRight().longValue());
        assertEquals("Decision hold reason", lendApplyBo.fetchOrderHoldInfo().getHoldReason());
    }

    @Test
    void testGetNeedHoldAndHoldEndTime_WhenNoHoldNeeded() {
        // 准备数据
        when(lendHoldService.pushHoldV2(lendApplyBo))
                .thenReturn(Pair.of(LendHoldResult.continueLend, "No hold"));

        when(lendHoldService.pushHoldByDecision(processContext))
                .thenReturn(Pair.of(LendHoldResult.continueLend, "No hold"));

        // 执行测试
        Pair<Boolean, Long> result = bfLendApplyPushHoldModule.getNeedHoldAndHoldEndTime(processContext);

        // 验证结果
        assertFalse(result.getLeft());
        assertNull(result.getRight());
    }

    @Test
    void testOrderHoldProcess() {
        // 准备数据
        lendApplyBo.setExtField(new HashMap<>());
        lendApplyBo.fetchOrderHoldInfo().setHoldReason("Test hold reason");

        when(lendApplyService.getByBizSerial("testBizSerial", false)).thenReturn(lendApply);
        when(lendApplyService.safeUpdateApplyStatus(
                "testBizSerial",
                LendApplyStatus.pushHold,
                LendApplyStatus.lending,
                "Test hold reason",
                null,
                "testLendApplyNo",
                "testBizSerial"))
                .thenReturn(true);

        when(lendHoldService.holdOrderRedis("testOrderNo", "1L")).thenReturn(true);

        // 执行测试
        bfLendApplyPushHoldModule.orderHoldProcess(context);

        // 验证调用
        verify(facadeLendApplySpecialRepository).updateLendApplyExtensionBySerial(
                "testBizSerial",
                lendApplyBo.getExtField()
        );

        verify(lendApplyService).safeUpdateApplyStatus(
                "testBizSerial",
                LendApplyStatus.pushHold,
                LendApplyStatus.lending,
                "Test hold reason",
                null,
                "testLendApplyNo",
                "testBizSerial"
        );

        verify(lendHoldService).holdOrderRedis("testOrderNo", "1L");
        verify(functions).sendDataToMagic(any(), anyString(), any(Date.class), anyLong(), eq(true), any(), anyString());
    }

    @Test
    void testOrderHoldProcess_WhenUpdateApplyStatusFails() {
        // 准备数据
        lendApplyBo.setExtField(new HashMap<>());
        lendApplyBo.fetchOrderHoldInfo().setHoldReason("Test hold reason");

        when(lendApplyService.getByBizSerial("testBizSerial", false)).thenReturn(lendApply);
        when(lendApplyService.safeUpdateApplyStatus(
                "testBizSerial",
                LendApplyStatus.pushHold,
                LendApplyStatus.lending,
                "Test hold reason",
                null,
                "testLendApplyNo",
                "testBizSerial"))
                .thenReturn(false);

        // 执行测试
        bfLendApplyPushHoldModule.orderHoldProcess(context);

        // 验证调用
        verify(facadeLendApplySpecialRepository).updateLendApplyExtensionBySerial(
                "testBizSerial",
                lendApplyBo.getExtField()
        );

        verify(lendApplyService).safeUpdateApplyStatus(
                "testBizSerial",
                LendApplyStatus.pushHold,
                LendApplyStatus.lending,
                "Test hold reason",
                null,
                "testLendApplyNo",
                "testBizSerial"
        );

        verify(lendHoldService).holdOrderRedis(anyString(), anyString());
        verify(functions, never()).sendDataToMagic(anyString(), anyString(), any(Date.class), anyLong(), anyBoolean(), any(), anyString());
    }
}
