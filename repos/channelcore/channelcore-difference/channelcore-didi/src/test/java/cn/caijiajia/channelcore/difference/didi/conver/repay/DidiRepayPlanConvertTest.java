package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiPlanResponse;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayPlanRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepayPlanConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiRepayPlanConvert didiRepayPlanConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private ILendBasicService lendBasicService;


    @Test
    public void convertorToRequest() throws Exception{
        HttpReqContextLocal.creation();
        DidiRepayPlanRequest didiRepayPlanRequest=new DidiRepayPlanRequest();
        didiRepayPlanRequest.setApplicationId("21211221");


        UserApply ua = new UserApply();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(ua);

        List<LendOrder> lendOrderSuccess = new ArrayList<>();
        LendOrder lendOrder=new LendOrder();
        lendOrder.setCuid("2121");
        lendOrder.setSerial("212212");
        lendOrderSuccess.add(lendOrder);
        when(lendBasicService, "findAllByLendingOrderASC", any(), any()).thenReturn(lendOrderSuccess);
        didiRepayPlanConvert.convertorToRequest(JSONObject.toJSONString(didiRepayPlanRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        DidiPlanResponse didiPlanResponse= new DidiPlanResponse();
        List<RepayPlanResponse> repayPlanResponses =new ArrayList<>();
        RepayPlanResponse repayPlanResponse=new RepayPlanResponse();
        repayPlanResponse.setThirdOrderNo("123");
        repayPlanResponses.add(repayPlanResponse);
        didiPlanResponse.setRepayPlanResponses(repayPlanResponses);

        LendOrder lendOrder =new LendOrder();
        lendOrder.setSerial("001");
        lendOrder.setCreatedAt(DateUtil.getNewDate());

        HttpReqContextLocal.get().getArguments().put("serviceDataOrder123",lendOrder);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendTime(DateUtil.getNewDate());
        orderInfoResp.setAnnualFeeRate(BigDecimal.ONE);
        orderInfoResp.setInterestRate(BigDecimal.ONE);

        List<OrderPlanResp> plans =new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
        orderPlanResp.setLeftAmount(123);
        orderPlanResp.setLeftPrincipal(321);
        orderPlanResp.setLeftFee(321);
        orderPlanResp.setLeftLateFee(111);
        orderPlanResp.setLeftInterest(345);
        orderPlanResp.setLeftWarrantyFee(21);
        orderPlanResp.setLeftPrepaymentFee(213);
        orderPlanResp.setPrincipal(1212);
        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);

       HttpReqContextLocal.get().getArguments().put("serviceData001",orderInfoResp);

        didiRepayPlanConvert.convertToDto(didiPlanResponse);
    }
}