package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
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
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepayengineResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    DidiRepayengineResultRabbitMqHandler didiRepayengineResultRabbitMqHandler;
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
    private ICardBasicService cardBasicService;

    @Test
    public void verifyParameter() {
        RepayApplyResultMsg request =new RepayApplyResultMsg();
        didiRepayengineResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        HttpReqContextLocal.creation();
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        List<PlanRepayDetail> repayDetailList =new ArrayList<>();
        PlanRepayDetail planRepayDetail=new PlanRepayDetail();
        planRepayDetail.setOrderNo("00001");
        planRepayDetail.setStagePlanNo("1");

        planRepayDetail.setRepayAmount(2112);
        planRepayDetail.setPrinciple(21);
        planRepayDetail.setFee(21);
        planRepayDetail.setLateFee(21);
        planRepayDetail.setInterest(2);
        planRepayDetail.setWarrantyFee(2);
        planRepayDetail.setEarlySettleFee(2);

        repayDetailList.add(planRepayDetail);
        request.setRepayDetailList(repayDetailList);
        request.setFinishedTime(DateUtil.getNewDate());
        LendOrder lendOrder =new LendOrder();
        try {
            //1
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);

            //2
            OrderInfoResp orderInfoResp = new OrderInfoResp();
            orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
            List<OrderPlanResp> plans=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStagePlanNo("1");
            orderPlanResp.setStageNo(1);
            plans.add(orderPlanResp);
            orderInfoResp.setPlans(plans);
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

            //3
            UserInfo userInfo =new UserInfo();
            when(userService, "queryByUid", any()).thenReturn(userInfo);

        } catch (Exception e) {
            e.printStackTrace();
        }

        didiRepayengineResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        didiRepayengineResultRabbitMqHandler.convertToDo(null);
    }

    @Test
    public void convertToDto() {
        didiRepayengineResultRabbitMqHandler.convertToDto(new RepayApplyResultMsg());
    }
}