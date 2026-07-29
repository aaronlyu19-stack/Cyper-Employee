package cn.caijiajia.channelcore.difference.tcfq.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.tcfq.service.repay.TcfqRepayPlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqLendOrderServiceImplTest  extends PowerMockBaseTest {

    @InjectMocks
    private TcfqLendOrderServiceImpl service;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private TcfqRepayPlanService tcfeRepayPlanService;

    @Test
    public void test() throws Exception {
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.EXCEED.name());
        when(repayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);
        service.channel();
        service.serviceId();
        service.notifyExceed(new LendOrder());
    }

}