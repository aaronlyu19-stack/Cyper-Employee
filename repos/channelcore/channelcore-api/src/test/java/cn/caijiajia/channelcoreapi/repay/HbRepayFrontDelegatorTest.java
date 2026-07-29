package cn.caijiajia.channelcoreapi.repay;

import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.loan.StagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.integration.repayfront.impl.HbRepayFrontDelegator;
import cn.caijiajia.repayfront.common.req.RepaymentCheckReq;
import cn.caijiajia.repayfront.common.resp.RepaymentCheckResp;
import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.repayfront.feignclient.RepayFrontFeignClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * HbRepayFrontDelegator 单元测试
 *
 * @author liuchenglong
 * @date 2025-05-26 14:30
 */
@ExtendWith(MockitoExtension.class)
class HbRepayFrontDelegatorTest {

    @InjectMocks
    private HbRepayFrontDelegator delegator;
    @Mock
    private RepayFrontFeignClient repayFrontFeignClient;


    /**
     * 测试 TC02: repaymentCheckResp.isResult() == true
     */
    @Test
    void testWhenResultIsTrueReturnPassResult() {
        String bizSerial = "SERIAL_001";
        StageOrderBO stageOrderBO = new StageOrderBO();
        stageOrderBO.setOrderNo("ORDER_001");
        stageOrderBO.setUid("UID_001");
        stageOrderBO.setAssetId("ASSET_001");
        stageOrderBO.setAssetBank("BANK_001");

        // 构造 stagePlanBos 数据
        List<StagePlanBO> stagePlanBos = Collections.singletonList(new StagePlanBO().setStageNo(1).setStagePlanNo("PLAN_001").setUnpaidAmount(100));
        stageOrderBO.setStagePlanBos(stagePlanBos);

        List<Integer> stages = Collections.singletonList(1);

        // 构造 Feign 响应
        RepaymentCheckResp resp = new RepaymentCheckResp();
        resp.setResult(true);
        Mockito.when(repayFrontFeignClient.repayCheck(any())).thenReturn(resp);

        RepayCheckResultBO result = delegator.repayCheck(bizSerial, stageOrderBO, stages);

        assertNotNull(result);
        assertTrue(result.getCheckResult());
        assertNull(result.getMsg());
    }

    /**
     * 测试 TC03: repaymentCheckResp.isResult() == false 且 refusedRepayPlanVos 不为空
     */
    @Test
    void testWhenResultIsFalseAndRefusedPlansExistSetErrorMsg() {
        String bizSerial = "SERIAL_001";
        StageOrderBO stageOrderBO = mock(StageOrderBO.class);
        when(stageOrderBO.getOrderNo()).thenReturn("ORDER_001");
        when(stageOrderBO.getUid()).thenReturn("UID_001");
        when(stageOrderBO.getAssetId()).thenReturn("ASSET_001");
        when(stageOrderBO.getAssetBank()).thenReturn("BANK_001");

        List<StagePlanBO> stagePlanBos = Collections.singletonList(new StagePlanBO().setStageNo(1).setStagePlanNo("PLAN_001").setUnpaidAmount(100));
        when(stageOrderBO.getStagePlanBos()).thenReturn(stagePlanBos);

        List<Integer> stages = Collections.singletonList(1);

        // 构造 Feign 响应
        RepaymentCheckResp resp = new RepaymentCheckResp();
        resp.setResult(false);
        RefusedRepayPlanVo refusedPlan = new RefusedRepayPlanVo();
        refusedPlan.setMsg("还款失败：账户冻结");
        resp.setRefusedRepayPlanVos(Collections.singletonList(refusedPlan));

        Mockito.when(repayFrontFeignClient.repayCheck(any(RepaymentCheckReq.class))).thenReturn(resp);

        RepayCheckResultBO result = delegator.repayCheck(bizSerial, stageOrderBO, stages);

        assertNotNull(result);
        assertFalse(result.getCheckResult());
        assertEquals("还款失败：账户冻结", result.getMsg());
    }

    /**
     * 测试 TC04: repaymentCheckResp.isResult() == false 但 refusedRepayPlanVos 为空
     */
    @Test
    void testRepayCheck_whenResultIsFalseAndRefusedPlansEmpty_msgIsNull() {
        String bizSerial = "SERIAL_001";
        StageOrderBO stageOrderBO = mock(StageOrderBO.class);
        when(stageOrderBO.getOrderNo()).thenReturn("ORDER_001");
        when(stageOrderBO.getUid()).thenReturn("UID_001");
        when(stageOrderBO.getAssetId()).thenReturn("ASSET_001");
        when(stageOrderBO.getAssetBank()).thenReturn("BANK_001");

        List<StagePlanBO> stagePlanBos = Collections.singletonList(new StagePlanBO().setStageNo(1).setStagePlanNo("PLAN_001").setUnpaidAmount(100));
        when(stageOrderBO.getStagePlanBos()).thenReturn(stagePlanBos);

        List<Integer> stages = Collections.singletonList(1);

        // 构造 Feign 响应
        RepaymentCheckResp resp = new RepaymentCheckResp();
        resp.setResult(false);
        resp.setRefusedRepayPlanVos(Collections.emptyList());

        when(repayFrontFeignClient.repayCheck(any(RepaymentCheckReq.class))).thenReturn(resp);

        RepayCheckResultBO result = delegator.repayCheck(bizSerial, stageOrderBO, stages);

        assertNotNull(result);
        assertFalse(result.getCheckResult());
        assertNull(result.getMsg());
    }

}
