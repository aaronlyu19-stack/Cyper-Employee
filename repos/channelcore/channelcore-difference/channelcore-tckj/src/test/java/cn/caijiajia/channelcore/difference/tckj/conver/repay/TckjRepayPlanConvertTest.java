package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:12
 */
public class TckjRepayPlanConvertTest {

    @InjectMocks
    private TckjRepayPlanConvert tckjRepayPlanConvert;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {
        TckjRepayPlanRequest request = new TckjRepayPlanRequest();
        request.setOrderId(Long.valueOf("123456"));
        request.setOpenId("user123");

        Request result = tckjRepayPlanConvert.convertorToRequest(JSON.toJSONString(request));

    }

    @Test
    public void convertToDto() {
        // Mocking necessary objects and data
        OrderPlanResp planResponse1 = new OrderPlanResp();
        planResponse1.setLendStatus(StagePlanStatus.PAY_OFF.name());
        planResponse1.setAmount(100);
        planResponse1.setPrincipal(50);
        planResponse1.setFee(20);
        planResponse1.setWarrantyFee(5);
        planResponse1.setInterest(5);
        planResponse1.setRepaymentDate(new Date());
        planResponse1.setStageNo(1);
        planResponse1.setLeftAmount(10);
        planResponse1.setLeftWarrantyFee(10);
        planResponse1.setLeftPrepaymentFee(10);
        planResponse1.setLeftInterest(10);
        planResponse1.setLeftPrincipal(10);
        planResponse1.setLeftFee(10);

        OrderPlanResp planResponse2 = new OrderPlanResp();
        planResponse2.setLendStatus(StagePlanStatus.PAY_OFF.name());
        planResponse2.setAmount(80);
        planResponse2.setPrincipal(40);
        planResponse2.setFee(20);
        planResponse2.setWarrantyFee(5);
        planResponse2.setInterest(5);
        planResponse2.setRepaymentDate(new Date());
        planResponse2.setStageNo(2);
        planResponse2.setLeftAmount(10);
        planResponse2.setLeftWarrantyFee(10);
        planResponse2.setLeftPrepaymentFee(10);
        planResponse2.setLeftInterest(10);
        planResponse2.setLeftPrincipal(10);
        planResponse2.setLeftFee(10);

        OrderPlanResp planResponse3 = new OrderPlanResp();
        planResponse3.setLendStatus(StagePlanStatus.LENDING.name());
        planResponse3.setAmount(60);
        planResponse3.setPrincipal(30);
        planResponse3.setFee(20);
        planResponse3.setWarrantyFee(5);
        planResponse3.setInterest(5);
        planResponse3.setRepaymentDate(new Date());
        planResponse3.setStageNo(3);
        planResponse3.setLeftAmount(10);
        planResponse3.setLeftWarrantyFee(10);
        planResponse3.setLeftPrepaymentFee(10);
        planResponse3.setLeftInterest(10);
        planResponse3.setLeftPrincipal(10);
        planResponse3.setLeftFee(10);

        List<OrderPlanResp> plans = Lists.newArrayList();
        plans.add(planResponse1);
        plans.add(planResponse2);
        plans.add(planResponse3);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setPlans(plans);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setUpdatedAt(new Date());

        HttpReqContextLocal.get().getArguments().put("serviceData",orderInfoResp);
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder",lendOrder);


        List<RepayPlanResponse.PlanResponse> repayPlans = Lists.newArrayList();

        RepayPlanResponse.PlanResponse planResponse = new RepayPlanResponse.PlanResponse();
        planResponse.setAmount(100);
        planResponse.setPrincipal(50);
        planResponse.setFee(20);
        planResponse.setWarrantyFee(5);
        planResponse.setInterest(5);
        planResponse.setRemark("11111");
        planResponse.setPeriodNo(1);
        repayPlans.add(planResponse);

        RepayPlanResponse repayPlanResponse = new RepayPlanResponse();
        repayPlanResponse.setCanPrepay(1);
        repayPlanResponse.setRepayPlans(repayPlans);

        // Executing the function to be tested
        TckjRepayPlanResponse response = (TckjRepayPlanResponse) tckjRepayPlanConvert.convertToDto(repayPlanResponse);


    }
}