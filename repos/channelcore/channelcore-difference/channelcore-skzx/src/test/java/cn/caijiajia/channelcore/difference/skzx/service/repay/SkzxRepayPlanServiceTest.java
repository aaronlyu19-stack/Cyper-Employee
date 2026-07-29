package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.constants.repay.CompensateType;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.PlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.LoanInfoSync;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

/**
 * SkzxRepayPlanService测试类
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
public class SkzxRepayPlanServiceTest extends PowerMockBaseTest {

    @Mock
    private ILendBasicService lendBasicService;

    @InjectMocks
    private SkzxRepayPlanService skzxRepayPlanService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBuildLoanInfoSync_noCompensate() {
        // 测试未出让的订单,应该设置为未代偿
        LendOrder lendOrder = buildTestLendOrder();
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        orderInfoResp.setSoldTo(null); // 未出让
        orderInfoResp.setExceedDay(0);
        orderInfoResp.setLendStatus(StageOrderStatus.LENDING.name());

        mockLendBasicService();

        LoanInfoSync result = skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp);

        assertNotNull(result);
        assertEquals(CompensateType.NCP.getCode(), result.getCompensateType());
        assertNull(result.getCompensateDate());
    }

    @Test
    public void testBuildLoanInfoSync_overdueCompensate() {
        // 测试逾期代偿的订单
        LendOrder lendOrder = buildTestLendOrder();
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        orderInfoResp.setSoldTo("AMC_COMPANY_001");
        orderInfoResp.setSoldTime(new Date());
        orderInfoResp.setExceedDay(10); // 逾期10天
        orderInfoResp.setLendStatus(StageOrderStatus.SOLD.name());

        mockLendBasicService();

        LoanInfoSync result = skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp);

        assertNotNull(result);
        assertEquals(CompensateType.OCP.getCode(), result.getCompensateType());
        assertNotNull(result.getCompensateDate());
    }

    @Test
    public void testBuildLoanInfoSync_onTimeCompensate() {
        // 测试按期代偿的订单
        LendOrder lendOrder = buildTestLendOrder();
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        orderInfoResp.setSoldTo("AMC_COMPANY_001");
        orderInfoResp.setSoldTime(new Date());
        orderInfoResp.setExceedDay(0); // 无逾期
        orderInfoResp.setLendStatus(StageOrderStatus.SOLD.name());

        mockLendBasicService();

        LoanInfoSync result = skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp);

        assertNotNull(result);
        assertEquals(CompensateType.TCP.getCode(), result.getCompensateType());
        assertNotNull(result.getCompensateDate());
    }

    @Test
    public void testBuildLoanInfoSync_soldWithoutSoldTime() {
        // 测试已出让但没有出让时间的情况
        LendOrder lendOrder = buildTestLendOrder();
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        orderInfoResp.setSoldTo("AMC_COMPANY_001");
        orderInfoResp.setSoldTime(null); // 缺少出让时间
        orderInfoResp.setExceedDay(5);
        orderInfoResp.setLendStatus(StageOrderStatus.SOLD.name());

        mockLendBasicService();

        LoanInfoSync result = skzxRepayPlanService.buildLoanInfoSync(lendOrder, orderInfoResp);

        assertNotNull(result);
        assertEquals(CompensateType.OCP.getCode(), result.getCompensateType());
        assertNull(result.getCompensateDate()); // 没有出让时间,compensateDate应为null
    }

    @Test
    public void testBuildPlanInfoList_withAmcFee() {
        // 测试还款计划包含AMC费用的情况
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        OrderPlanResp planResp = new OrderPlanResp();
        planResp.setStageNo(1);
        planResp.setStagePlanNo("PLAN001");
        planResp.setRepaymentDate(new Date());
        planResp.setPrincipal(100000);
        planResp.setLeftPrincipal(100000);
        planResp.setFee(1000);
        planResp.setLeftFee(1000);
        planResp.setInterest(500);
        planResp.setLeftInterest(500);
        planResp.setPrepaymentFee(0);
        planResp.setLeftPrepaymentFee(0);
        planResp.setLateFee(0);
        planResp.setLeftLateFee(0);
        planResp.setAmcFee(200); // AMC费用
        planResp.setPaidAmcFee(0); // 已还AMC费用
        planResp.setWarrantyFee(300);
        planResp.setLeftWarrantyFee(300);
        planResp.setLendStatus(StageOrderStatus.LENDING.name());

        List<OrderPlanResp> plans = new ArrayList<>();
        plans.add(planResp);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setFirstInterestDate(new Date());

        final List<PlanInfo> planInfos = skzxRepayPlanService.buildPlanInfoList(orderInfoResp);

        assertNotNull(planInfos);
        assertEquals(1, planInfos.size());
        assertEquals("2.00", planInfos.get(0).getOtherAmt()); // AMC费用应转换为元
        assertEquals("0.00", planInfos.get(0).getActOtherAmt()); // 已还AMC费用
    }

    @Test
    public void testBuildPlanInfoList_withNullAmcFee() {
        // 测试AMC费用为null的情况(NumberUtil应处理为0.00)
        OrderInfoResp orderInfoResp = buildTestOrderInfo();
        OrderPlanResp planResp = new OrderPlanResp();
        planResp.setStageNo(1);
        planResp.setStagePlanNo("PLAN001");
        planResp.setRepaymentDate(new Date());
        planResp.setPrincipal(100000);
        planResp.setLeftPrincipal(100000);
        planResp.setFee(1000);
        planResp.setLeftFee(1000);
        planResp.setInterest(500);
        planResp.setLeftInterest(500);
        planResp.setPrepaymentFee(0);
        planResp.setLeftPrepaymentFee(0);
        planResp.setLateFee(0);
        planResp.setLeftLateFee(0);
        planResp.setAmcFee(null); // AMC费用为null
        planResp.setPaidAmcFee(null); // 已还AMC费用为null
        planResp.setWarrantyFee(300);
        planResp.setLeftWarrantyFee(300);
        planResp.setLendStatus(StageOrderStatus.LENDING.name());

        List<OrderPlanResp> plans = new ArrayList<>();
        plans.add(planResp);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setFirstInterestDate(new Date());

        final List<PlanInfo> planInfos = skzxRepayPlanService.buildPlanInfoList(orderInfoResp);

        assertNotNull(planInfos);
        assertEquals(1, planInfos.size());
        // NumberUtil.fen2Yuan(null)应返回"0.00"
        assertEquals("0.00", planInfos.get(0).getOtherAmt());
        assertEquals("0.00", planInfos.get(0).getActOtherAmt());
    }

    private LendOrder buildTestLendOrder() {
        LendOrder lendOrder = new LendOrder();
        lendOrder.setCuid("TEST_USER_001");
        lendOrder.setSerial("SERIAL_001");
        lendOrder.setChannel("SKZX");
        lendOrder.setUpdatedAt(new Date());
        return lendOrder;
    }

    private OrderInfoResp buildTestOrderInfo() {
        OrderInfoResp orderInfo = new OrderInfoResp();
        orderInfo.setExceedDay(0);
        orderInfo.setLendStatus(StageOrderStatus.LENDING.name());
        orderInfo.setPlans(new ArrayList<>());
        return orderInfo;
    }

    private void mockLendBasicService() {
        LendOrderExt lendOrderExt = new LendOrderExt();
        SkzxLendSubmitRequest request = new SkzxLendSubmitRequest();
        request.setProductCode("PRODUCT_001");
        lendOrderExt.setExtInfo(JSON.toJSONString(request));

        when(lendBasicService.queryExtBySerialAndChannel(anyString(), anyString()))
                .thenReturn(lendOrderExt);
    }
}