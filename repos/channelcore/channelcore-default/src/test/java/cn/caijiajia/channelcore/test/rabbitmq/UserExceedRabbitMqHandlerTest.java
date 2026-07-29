package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayPlanHandlerService;
import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.UserExceedRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.UserExceedRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;
import java.util.List;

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
public class UserExceedRabbitMqHandlerTest extends PowerMockBaseTest {
@InjectMocks
private UserExceedRabbitMqHandler userExceedRabbitMqHandler;

    @Mock
    private IUserService iUserService;
    @Mock
    private IRepayBasicService iRepayBasicService;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private RepayPlanHandlerService repayPlanHandlerService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private CommonService commonService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Test
    public void handle() throws Exception {
        UserExceedRabbitMqRequest mqRequest=new UserExceedRabbitMqRequest();
        LendOrder o=new LendOrder();
        o.setLoanStatus("LEND_SUCCESS");
        List<LendOrder> orders= Lists.newArrayList();
        LendOrder lendOrder=new LendOrder();
        lendOrder.setLoanStatus("LEND_SUCCESS");
        lendOrder.setSerial("123");
        lendOrder.setCuid("1234");
        lendOrder.setUpdatedAt(new Date());
        orders.add(lendOrder);
        when(iLendBasicService,"queryLendingOrdersByUid",any()).thenReturn(orders);
        when(iUserService,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        OrderPlanResp planResp=new OrderPlanResp();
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
        when(iRepayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);
        when(iLendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);
        JSONObject channelParam=new JSONObject();
        channelParam.put("canPrepay","1");

        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);

        userExceedRabbitMqHandler.handle(mqRequest);
    }
}

