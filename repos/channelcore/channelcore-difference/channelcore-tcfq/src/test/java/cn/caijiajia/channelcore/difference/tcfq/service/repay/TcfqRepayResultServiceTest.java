package cn.caijiajia.channelcore.difference.tcfq.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqRepayResultServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqRepayResultService service;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private IUserService userService;
    @Mock
    private CommonService commonService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private BizFlowExeService bizFlowExeService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private TcfqRepayPlanService tcfqRepayPlanService;

    @Test
    public void test() throws Exception {
        final RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setUpdatedAt(new Date());
        when(repayBasicService,"queryRepayOrdersByOrderNos",any()).thenReturn(Lists.newArrayList(repayOrder));
        when(repayBasicService,"queryRepayOrders",any(),any(),any(),any(),any(),any()).thenReturn(Lists.newArrayList());
        when(userService,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        when(lendBasicService,"queryByOrderNoAndChannel",any(),any()).thenReturn(new LendOrder());
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
        when(repayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);

        service.getCreditChannel();
        service.repayResultNotify(repayOrder);
        final ResultHandleJobParams resultHandleJobParams = new ResultHandleJobParams();
        resultHandleJobParams.setStatus(RepayOrderStatusEnum.CREATED.name());
        service.getAndDealLendResult(resultHandleJobParams);
    }
}