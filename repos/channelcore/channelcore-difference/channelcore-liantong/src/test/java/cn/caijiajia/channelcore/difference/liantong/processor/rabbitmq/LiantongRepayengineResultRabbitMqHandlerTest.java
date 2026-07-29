package cn.caijiajia.channelcore.difference.liantong.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.liantong.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class LiantongRepayengineResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    LiantongRepayengineResultRabbitMqHandler liantongRepayengineResultRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private IUserService userService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private CommonService commonService;
    @Mock
    private ICardBasicService cardBasicService;


    @Test
    public void verifyParameter() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        liantongRepayengineResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void convertToDo() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        liantongRepayengineResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        liantongRepayengineResultRabbitMqHandler.convertToDto(new Object());
    }


    @Test
    public void handle() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        HttpReqContextLocal.creation();
        List<PlanRepayDetail> repayDetailList =new ArrayList<>();
        PlanRepayDetail planRepayDetail=new PlanRepayDetail();
        planRepayDetail.setDeductCreatedAt(DateUtil.getNewDate());
        planRepayDetail.setStagePlanNo("1");
        repayDetailList.add(planRepayDetail);

        request.setRepayDetailList(repayDetailList);

        LendOrder lendOrder = new LendOrder();
        try {
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);
            //2
            OrderInfoResp orderInfoResp = new OrderInfoResp();
            List<OrderPlanResp> plans=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStagePlanNo("1");
            plans.add(orderPlanResp);
            orderInfoResp.setPlans(plans);
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);
            orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
        } catch (Exception e) {
            e.printStackTrace();
        }

        liantongRepayengineResultRabbitMqHandler.handle(request);
    }
}