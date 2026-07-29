package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.constants.enums.PlanStatusEnum;
import cn.caijiajia.channelcore.constants.enums.RepayTypeEnum;
import cn.caijiajia.channelcore.constants.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.difference.yzf.conver.repay.YzfRepayPlanConvert;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay.YzfRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.apache.commons.collections4.CollectionUtils;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@PrepareForTest({BeanUtils.class, CollectionUtils.class})
public class YzfRepayPlanConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private YzfRepayPlanConvert yzfRepayPlanConvert;
    private RepayPlanResponse mockRepayPlanResponse;
    private List<RepayPlanResponse.PlanResponse> mockPlanResponses;

    @BeforeEach
    public void setUp() {
        mockRepayPlanResponse = mock(RepayPlanResponse.class);
        mockPlanResponses = new ArrayList<>();
    }

    /**
     * 测试用例：TC01 - 非成功状态
     * 分支覆盖：B1
     */
    @Test
    public void testConvertRepayPlanResponse_NonSuccessResult() throws Exception {
        // Arrange
        when(mockRepayPlanResponse.getResult()).thenReturn(RespChannelCoreCode.STATUS_F.getCode());

        // Act
        YzfRepayPlanResponse result = (YzfRepayPlanResponse) yzfRepayPlanConvert.convertToDto(mockRepayPlanResponse);

        // Assert
        assertNotNull(result);
        assertTrue(CollectionUtils.isEmpty(result.getRepayPlans()));
    }

    /**
     * 测试用例：TC02 - 成功状态但无还款计划
     * 分支覆盖：B2, B3
     */
    @Test
    public void testConvertRepayPlanResponse_SuccessButNoPlans() throws Exception {
        // Arrange
        when(mockRepayPlanResponse.getResult()).thenReturn(RespChannelCoreCode.STATUS_S.getCode());

        // Act
        YzfRepayPlanResponse result = (YzfRepayPlanResponse) yzfRepayPlanConvert.convertToDto(mockRepayPlanResponse);

        // Assert
        assertNotNull(result);
        assertTrue(CollectionUtils.isEmpty(result.getRepayPlans()));
    }

    /**
     * 测试用例：TC03 - 成功状态且有还款计划，未结清
     * 分支覆盖：B2, B4, B6
     */
    @Test
    public void testConvertRepayPlanResponse_SuccessWithPlans_NotSoldPayoff() throws Exception {
        // Arrange
        setupMockResponse(false);

        // Act
        YzfRepayPlanResponse result = (YzfRepayPlanResponse) yzfRepayPlanConvert.convertToDto(mockRepayPlanResponse);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getRepayPlans());
        assertEquals(1, result.getRepayPlans().size());

        YzfRepayPlanResponse.PlanResponse plan = result.getRepayPlans().get(0);
        assertEquals(1503, plan.getFee()); // 1000 + 500
        assertEquals(307, plan.getInterest()); // 200 + 100
        assertEquals(100, plan.getActFee()); // 80 + 20
        assertEquals(30, plan.getActInterest()); // 20 + 10
        assertEquals(15, plan.getReduceAmount());
        assertEquals(315, plan.getAmount()); // 300 + 10
        assertEquals(45, plan.getWarrantyFee()); // 40 + 5
        assertEquals(1503, plan.getFee());
        assertEquals(307, plan.getInterest());
    }

    /**
     * 测试用例：TC04 - 成功状态且有还款计划，已结清
     * 分支覆盖：B2, B4, B5
     */
    @Test
    public void testConvertRepayPlanResponse_SuccessWithPlans_SoldPayoff() throws Exception {
        // Arrange
        setupMockResponse(true);

        // Act
        YzfRepayPlanResponse result = (YzfRepayPlanResponse) yzfRepayPlanConvert.convertToDto(mockRepayPlanResponse);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getRepayPlans());
        assertEquals(1, result.getRepayPlans().size());

        YzfRepayPlanResponse.PlanResponse plan = result.getRepayPlans().get(0);
        assertEquals(RepayTypeEnum.OFFLINE_REPAY.name(), plan.getPayType());
        assertEquals(PlanStatusEnum.PAY_OFF.getCode(), plan.getBillStatus());
        assertNotNull(plan.getRemark());
        assertTrue(plan.getRemark().contains("已还款"));
        assertNotNull(plan.getPayOffTime());
        assertEquals(plan.getPrincipal(), plan.getActPrincipal());
        assertEquals(plan.getInterest(), plan.getActInterest());
        assertEquals(plan.getWarrantyFee(), plan.getActWarrantyFee());
        assertEquals(plan.getFee(), plan.getActFee());
        assertEquals(plan.getAmount(), plan.getActAmount());
    }

    /**
     * 测试用例：TC05 - 包含各种调减金额的情况
     * 分支覆盖：B2, B4
     */
    @Test
    public void testConvertRepayPlanResponse_WithAllReduceAmounts() throws Exception {
        // Arrange
        when(mockRepayPlanResponse.getResult()).thenReturn(RespChannelCoreCode.STATUS_S.getCode());

        RepayPlanResponse.PlanResponse plan = new RepayPlanResponse.PlanResponse();
        plan.setWorkOrderFeeDownAmount(10);
        plan.setWorkOrderWarrantyFeeDownAmount(20);
        plan.setWorkOrderInterestDownAmount(30);
        plan.setWorkOrderLateFeeDownAmount(40);
        plan.setFee(100);
        plan.setPrepaymentFee(50);
        plan.setWarrantyFee(200);
        plan.setInterest(150);
        plan.setLateFee(50);
        plan.setPrincipal(500);
        plan.setAmount(900);
        plan.setSoldPayoff(Indicator.N.name());

        mockPlanResponses.add(plan);
        when(mockRepayPlanResponse.getRepayPlans()).thenReturn(mockPlanResponses);

        // Act
        YzfRepayPlanResponse result = (YzfRepayPlanResponse) yzfRepayPlanConvert.convertToDto(mockRepayPlanResponse);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getRepayPlans());
        assertEquals(1, result.getRepayPlans().size());

        YzfRepayPlanResponse.PlanResponse convertedPlan = result.getRepayPlans().get(0);
        assertEquals(10 + 20 + 30 + 40, convertedPlan.getReduceAmount());
        assertEquals(900 + 100, convertedPlan.getAmount()); // 900 + 100(reduce)
        assertEquals(100 + 50 + 10, convertedPlan.getFee()); // 100 + 50 + 10(workOrderFeeDownAmount)
        assertEquals(200 + 20, convertedPlan.getWarrantyFee()); // 200 + 20
        assertEquals(150 + 50 + 30 + 40, convertedPlan.getInterest()); // 150 + 50 + 30 + 40
    }

    /**
     * 辅助方法：设置模拟数据
     */
    private void setupMockResponse(boolean soldPayoff) throws Exception {
        when(mockRepayPlanResponse.getResult()).thenReturn(RespChannelCoreCode.STATUS_S.getCode());

        RepayPlanResponse.PlanResponse plan = new RepayPlanResponse.PlanResponse();
        plan.setFee(1000);
        plan.setPrepaymentFee(500);
        plan.setInterest(200);
        plan.setLateFee(100);
        plan.setActFee(80);
        plan.setActPrepaymentFee(20);
        plan.setActInterest(20);
        plan.setActLateFee(10);
        plan.setWarrantyFee(40);
        plan.setWorkOrderWarrantyFeeDownAmount(5);
        plan.setWorkOrderFeeDownAmount(3);
        plan.setWorkOrderInterestDownAmount(5);
        plan.setWorkOrderLateFeeDownAmount(2);
        plan.setPrincipal(300);
        plan.setAmount(300);
        plan.setSoldPayoff(soldPayoff ? Indicator.Y.name() : Indicator.N.name());
        plan.setSoldPayoffTime(new Date());

        mockPlanResponses.add(plan);
        when(mockRepayPlanResponse.getRepayPlans()).thenReturn(mockPlanResponses);

    }

}
