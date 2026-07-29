package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.RepayResultRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-11 15:18:12
 */
@Ignore
public class RepayResultRabbitMqHandlerTest extends PowerMockBaseTest {
    @InjectMocks
    private RepayResultRabbitMqHandler repayResultRabbitMqHandler;

    @Mock
    private IUserService iUserService;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private ILendBasicService iLendBasicService;

    @Test
    public void handle() throws Exception {
        RepayResultRabbitMqRequest mqRequest = new RepayResultRabbitMqRequest();
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStages("[1,3,6,9]");
        repayOrder.setUpdatedAt(new Date());


        when(iRepayBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(repayOrder);

        when(iUserService, "queryByCuidAndChannel", any(), any()).thenReturn(new UserInfo());

        when(iRepayBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(repayOrder);
        LendOrder lendOrder = new LendOrder();

        when(iLendBasicService, "queryByOrderNoAndChannel", any(), any()).thenReturn(lendOrder);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        OrderPlanResp planResp = new OrderPlanResp();
        planResp.setStageNo(1);
        planResp.setLendStatus("PAY_OFF");
        planResp.setRepaymentDate(new Date());
        planResp.setAmount(100000);
        planResp.setLeftAmount(80000);
        planResp.setPrincipal(1000);
        planResp.setLeftPrincipal(80000);
        planResp.setLeftFee(800);
        planResp.setFee(800);
        planResp.setLeftInterest(800);
        planResp.setInterest(800);
        planResp.setLeftPrepaymentFee(800);
        planResp.setPrepaymentFee(800);
        planResp.setWarrantyFee(800);
        planResp.setLeftWarrantyFee(800);
        planResp.setLateFee(800);
        planResp.setLeftLateFee(800);
        planResp.setExceedStatus("M0");
        orderInfoResp.setPlans(Lists.newArrayList(planResp));
        orderInfoResp.setLendStatus("LENDING");

        when(iRepayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);
        HttpReqContextLocal.creation();
        repayResultRabbitMqHandler.handle(mqRequest);
    }
}

