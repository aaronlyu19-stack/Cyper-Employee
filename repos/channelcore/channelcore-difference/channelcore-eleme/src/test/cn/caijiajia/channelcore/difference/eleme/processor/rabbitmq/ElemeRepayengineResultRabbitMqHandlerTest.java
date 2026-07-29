package cn.caijiajia.channelcore.difference.eleme.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.eleme.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ElemeRepayengineResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    ElemeRepayengineResultRabbitMqHandler elemeRepayengineResultRabbitMqHandler;
    @Mock
    private Configs configs;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private CommonService commonService;

    @Test
    public void verifyParameter() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        elemeRepayengineResultRabbitMqHandler.verifyParameter(request);
    }

    @Test
    public void handle() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        HttpReqContextLocal.creation();

        List<PlanRepayDetail> repayDetailList =new ArrayList<>();
        PlanRepayDetail planRepayDetail=new PlanRepayDetail();
        planRepayDetail.setOrderNo("0001");
        planRepayDetail.setFee(21);
        planRepayDetail.setLateFee(21);
        planRepayDetail.setInterest(12);
        repayDetailList.add(planRepayDetail);
        request.setRepayDetailList(repayDetailList);


        OrderInfoResp orderInfoResp = new OrderInfoResp();

        try {
            orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
            when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);
            //2
            LendOrder lendOrder = new LendOrder();
            when(lendBasicService, "queryByOrderNoAndChannel", any(),any()).thenReturn(lendOrder);

        } catch (Exception e) {
            e.printStackTrace();
        }

        elemeRepayengineResultRabbitMqHandler.handle(request);
    }

    @Test
    public void convertToDo() {
        RepayApplyResultMsg request=new RepayApplyResultMsg();
        elemeRepayengineResultRabbitMqHandler.convertToDo(request);
    }

    @Test
    public void convertToDto() {
        elemeRepayengineResultRabbitMqHandler.convertToDto(new Object());
    }
}