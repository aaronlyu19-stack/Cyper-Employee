package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.liantong.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.liantong.entity.mqdto.LiantongNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongRepayResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    LiantongRepayResultRabbitMqHandler liantongRepayResultRabbitMqHandler;
    @Mock
    private Configs configs;

    @Mock
    private IUserService userService;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private CommonService commonService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Test
    public void verifyParameter() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        liantongRepayResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        HttpReqContextLocal.creation();

        RepayOrder repayOrder =new RepayOrder();
        try {
            //1
            when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);

            //2
            LendOrder lendOrder =new LendOrder();
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);

            //3
            OrderInfoResp orderInfoResp =new OrderInfoResp();
            List<OrderPlanResp> planRespList =new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStageNo(1);
            planRespList.add(orderPlanResp);
            orderInfoResp.setPlans(planRespList);
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);
            //4
            LiantongNotifOutDTO notifOut = new LiantongNotifOutDTO();
            when(commonService, "egressPost", any(),any(),any(),any()).thenReturn(notifOut);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RepayApplyResultResp repayApplyResultResp=new RepayApplyResultResp();
        repayApplyResultResp.setUpdateAt(DateUtil.getNewDate());
        request.setRepayApplyResultResp(repayApplyResultResp);
        request.setPeriodNos(new ArrayList<>(Arrays.asList(1,2,3)));
        request.setSceneCode("scene001");
        request.setAmount(321);
        request.setActualAmount(123);

        request.setRepayApplyResultResp(repayApplyResultResp);
        liantongRepayResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        liantongRepayResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        liantongRepayResultRabbitMqHandler.convertToDto(new Object());
    }
}