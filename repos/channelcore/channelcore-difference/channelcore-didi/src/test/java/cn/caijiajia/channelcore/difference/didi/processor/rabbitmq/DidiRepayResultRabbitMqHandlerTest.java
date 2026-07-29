package cn.caijiajia.channelcore.difference.didi.processor.rabbitmq;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.handle.repay.RepayQueryHandlerService;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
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
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepayResultRabbitMqHandlerTest  extends PowerMockBaseTest {

    @InjectMocks
    DidiRepayResultRabbitMqHandler didiRepayResultRabbitMqHandler;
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
    @Mock
    private RepayQueryHandlerService repayQueryHandlerService;

    @Test
    public void verifyParameter() {
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        didiRepayResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        try {
            //1
            RepayOrder repayOrder =new RepayOrder();
            repayOrder.setStages("[1,2,3]");
            repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
            repayOrder.setCreatedAt(DateUtil.getNewDate());
            repayOrder.setUpdatedAt(DateUtil.getNewDate());
            when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);

            //2
            LendOrder lendOrder =new LendOrder();
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);
            //3
            OrderInfoResp orderInfoResp = new OrderInfoResp();
            List<OrderPlanResp> planRespList=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStageNo(1);
            orderPlanResp.setStagePlanNo("1");
            planRespList.add(orderPlanResp);
            orderInfoResp.setPlans(planRespList);
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

            //4
            UserInfo userInfo =new UserInfo();
            when(userService, "queryByUid", any()).thenReturn(userInfo);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        request.setPeriodNos(new ArrayList<>(Arrays.asList(1,2,3)));

        List<StagePlanVo> repayDetailList=new ArrayList<>();
        StagePlanVo stagePlanVo=new StagePlanVo();
        stagePlanVo.setRepayAmount(2122);
        stagePlanVo.setPrinciple(212);
        stagePlanVo.setFee(21);
        stagePlanVo.setLateFee(12);
        stagePlanVo.setInterest(212);
        stagePlanVo.setWarrantyFee(212);
        stagePlanVo.setEarlySettleFee(21);
        stagePlanVo.setStagePlanNo("1");
        repayDetailList.add(stagePlanVo);
        RepayApplyResultResp repayApplyResultResp=new RepayApplyResultResp();
        repayApplyResultResp.setRepayDetailList(repayDetailList);
        request.setRepayApplyResultResp(repayApplyResultResp);

        didiRepayResultRabbitMqHandler.handle(request);
    }

    @Test
    public void handle01() {
        try {
            //1
            RepayOrder repayOrder =new RepayOrder();
            repayOrder.setStages("[1,2,3]");
            repayOrder.setStatus(RepayOrderStatusEnum.PROCESSING.name());
            repayOrder.setCreatedAt(DateUtil.getNewDate());
            repayOrder.setUpdatedAt(DateUtil.getNewDate());
            when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);

            //2
            LendOrder lendOrder =new LendOrder();
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);
            //3
            OrderInfoResp orderInfoResp = new OrderInfoResp();
            List<OrderPlanResp> planRespList=new ArrayList<>();
            OrderPlanResp orderPlanResp=new OrderPlanResp();
            orderPlanResp.setStageNo(1);
            orderPlanResp.setStagePlanNo("1");
            planRespList.add(orderPlanResp);
            orderInfoResp.setPlans(planRespList);
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

            //4
            UserInfo userInfo =new UserInfo();
            when(userService, "queryByUid", any()).thenReturn(userInfo);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RepayResultRabbitMqRequest request=new RepayResultRabbitMqRequest();
        request.setPeriodNos(new ArrayList<>(Arrays.asList(1,2,3)));

        List<StagePlanVo> repayDetailList=new ArrayList<>();
        StagePlanVo stagePlanVo=new StagePlanVo();
        stagePlanVo.setRepayAmount(2122);
        stagePlanVo.setPrinciple(212);
        stagePlanVo.setFee(21);
        stagePlanVo.setLateFee(12);
        stagePlanVo.setInterest(212);
        stagePlanVo.setWarrantyFee(212);
        stagePlanVo.setEarlySettleFee(21);
        stagePlanVo.setStagePlanNo("1");
        repayDetailList.add(stagePlanVo);
        RepayApplyResultResp repayApplyResultResp=new RepayApplyResultResp();
        repayApplyResultResp.setRepayDetailList(repayDetailList);
        request.setRepayApplyResultResp(repayApplyResultResp);

        didiRepayResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        didiRepayResultRabbitMqHandler.convertToDo(null);
    }

    @Test
    public void convertToDto() {
        didiRepayResultRabbitMqHandler.convertToDto(new RepayResultRabbitMqRequest());
    }
}