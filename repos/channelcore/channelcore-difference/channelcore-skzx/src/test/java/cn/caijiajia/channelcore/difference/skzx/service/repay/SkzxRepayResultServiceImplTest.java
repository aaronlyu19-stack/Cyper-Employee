package cn.caijiajia.channelcore.difference.skzx.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.repay.SkzxRepayResultNotify;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Date;

import static org.mockito.Mockito.*;

/**
 * SkzxRepayResultServiceImpl 单元测试
 *
 * @author liuchenglong
 * @date 2025-08-18 16:45
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NumberUtil.class})
public class SkzxRepayResultServiceImplTest {

    @InjectMocks
    private SkzxRepayResultServiceImpl skzxRepayResultService;

    @Mock
    private IRepayPlanService repayPlanService;

    @Mock
    private ILendBasicService lendBasicService;

    @Mock
    private CommonService commonService;

    @Mock
    private SkzxRepayPlanService skzxRepayPlanService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(JSON.class);
        PowerMockito.mockStatic(DateUtil.class);
        PowerMockito.mockStatic(NumberUtil.class);
    }

    /**
     * 测试正常流程
     */
    @Test
    public void testRepayResultNotify_NormalFlow() {
        // 准备数据
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setChannel("testChannel");
        repayOrder.setOrderNo("testOrderNo");
        repayOrder.setSerial("testSerial");
        repayOrder.setRepayType("testRepayType");
        repayOrder.setExtInfo("{}");
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setUpdatedAt(new Date());
        repayOrder.setMessage("testMessage");

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());

        LendOrder lendOrder = new LendOrder();
        lendOrder.setCuid("testCuid");
        lendOrder.setSerial("testSerial");
        lendOrder.setLoanStatus(LendOrderStatusEnum.CREATED.name());

        // Mock 方法
        when(repayPlanService.getRepayPlan(any(RepayPlanReq.class))).thenReturn(orderInfoResp);
        when(lendBasicService.queryByOrderNoAndChannel(anyString(), anyString())).thenReturn(lendOrder);
        doNothing().when(lendBasicService).payOffByOrderNo(anyString(), any(Date.class));
        when(skzxRepayPlanService.converRepayType(anyString())).thenReturn("convertedRepayType");
        when(skzxRepayPlanService.buildLoanInfoSync(any(LendOrder.class), any(OrderInfoResp.class))).thenReturn(null);
        when(skzxRepayPlanService.buildPlanInfoList(any(OrderInfoResp.class))).thenReturn(null);

        // 执行方法
        skzxRepayResultService.repayResultNotify(repayOrder);

        // 验证
        verify(repayPlanService).getRepayPlan(any(RepayPlanReq.class));
        verify(lendBasicService).queryByOrderNoAndChannel(anyString(), anyString());
        verify(lendBasicService).payOffByOrderNo(anyString(), any(Date.class));
        verify(skzxRepayPlanService).converRepayType(anyString());
        verify(skzxRepayPlanService).buildLoanInfoSync(any(LendOrder.class), any(OrderInfoResp.class));
        verify(skzxRepayPlanService).buildPlanInfoList(any(OrderInfoResp.class));
        verify(commonService).egressPost(anyString(), anyString(), any(SkzxRepayResultNotify.class), any(), any());
    }
}
