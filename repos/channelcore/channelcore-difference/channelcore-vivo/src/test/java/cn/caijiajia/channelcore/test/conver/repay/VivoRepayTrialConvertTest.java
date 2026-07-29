package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.conver.repay.VivoRepayTrialOrderInfoConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepayTrialResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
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

public class VivoRepayTrialConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private VivoRepayTrialOrderInfoConvert vivoRepayTrialConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;

    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        vivoRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"transRefNoList\":[\"LT6336183551262720\"],\"repayScene\":\"2\"}"));
    }

    @Test
    public void convertorToRequestTest02() throws Exception {
        HttpReqContextLocal.creation();
        //1
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
        vivoRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"transRefNoList\":[\"LT6336183551262720\"],\"repayScene\":\"2\"}"));
    }

    @Test
    public void convertorToRequestTest03() throws Exception {
        HttpReqContextLocal.creation();
        //1
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        //2
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> orderPlanList = new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setLendStatus("LENDING");
        orderPlanList.add(orderPlanResp);
        orderInfoResp.setPlans(orderPlanList);
        when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);


        vivoRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"transRefNoList\":[\"LT6336183551262720\"],\"repayScene\":\"1\"}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {
//        VivoRepayTrialResp response=new VivoRepayTrialResp();
        HttpReqContextLocal.creation();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setAmount(10000L);
        lendOrder.setCreatedAt(DateUtil.getNewDate());
        HttpReqContextLocal.getArgs().put("serviceDataOrder123",lendOrder);

        OrderInfoResp orderInfoResp =new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setLendStatus("LENDING");
        orderPlanResp.setFee(21212);
        orderPlanResp.setLeftFee(12);
        orderPlanResp.setInterest(21);
        orderPlanResp.setLeftInterest(2);
        orderPlanResp.setAmount(2121);
        orderPlanResp.setLeftAmount(21);
        orderPlanResp.setPrincipal(221);
        orderPlanResp.setLeftPrincipal(21);
        orderPlanResp.setLateFee(2121);
        orderPlanResp.setLeftLateFee(21);
        orderPlanResp.setWarrantyFee(2121);
        orderPlanResp.setLeftWarrantyFee(21);
        orderPlanResp.setPrepaymentFee(21121);
        orderPlanResp.setLeftPrepaymentFee(21);
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());

        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setLendTime(DateUtil.getNewDate());
        orderInfoResp.setAnnualFeeRate(BigDecimal.ONE);
        orderInfoResp.setFeeRate(BigDecimal.ONE);
        orderInfoResp.setLendStatus("SOLD");


        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan123",orderInfoResp);

        VivoRepayTrialResp response=JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"repayTrialResponseInfoList\":[{\"amount\":994528,\"fee\":31355,\"interest\":0,\"lateFee\":0,\"prepaymentFee\":0,\"principal\":827543,\"remark\":\"含本金8275.43元，手续费1669.85元，罚息&滞纳金0.00元\",\"thirdOrderNo\":\"123\",\"userId\":\"1001007919219753323591688\",\"warrantyFee\":135630}],\"repayScene\":\"1\"}",VivoRepayTrialResp.class);

        vivoRepayTrialConvert.convertToDto(response);
    }

    @Test
    public void convertToDtoTest02() throws Exception {
//        VivoRepayTrialResp response=new VivoRepayTrialResp();
        HttpReqContextLocal.creation();
        LendOrder lendOrder = new LendOrder();
        lendOrder.setAmount(10000L);
        lendOrder.setCreatedAt(DateUtil.getNewDate());
        HttpReqContextLocal.getArgs().put("serviceDataOrder123",lendOrder);

        OrderInfoResp orderInfoResp =new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setLendStatus("LENDING");
        orderPlanResp.setFee(21212);
        orderPlanResp.setLeftFee(12);
        orderPlanResp.setInterest(21);
        orderPlanResp.setLeftInterest(2);
        orderPlanResp.setAmount(2121);
        orderPlanResp.setLeftAmount(21);
        orderPlanResp.setPrincipal(221);
        orderPlanResp.setLeftPrincipal(21);
        orderPlanResp.setLateFee(2121);
        orderPlanResp.setLeftLateFee(21);
        orderPlanResp.setWarrantyFee(2121);
        orderPlanResp.setLeftWarrantyFee(21);
        orderPlanResp.setPrepaymentFee(21121);
        orderPlanResp.setLeftPrepaymentFee(21);
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
        orderPlanResp.setRepaidAt(DateUtil.getNewDate());
        orderPlanResp.setRepaymentDate(DateUtil.getDateAddN(DateUtil.getNewDate(),11));

        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setLendTime(DateUtil.getNewDate());
        orderInfoResp.setAnnualFeeRate(BigDecimal.ONE);
        orderInfoResp.setFeeRate(BigDecimal.ONE);
        orderInfoResp.setLendStatus("SOLD");


        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan123",orderInfoResp);

        VivoRepayTrialResp response=JSONObject.parseObject("{\"openId\":\"1001007919219753323591688\",\"repayTrialResponseInfoList\":[{\"amount\":994528,\"fee\":31355,\"interest\":0,\"lateFee\":0,\"prepaymentFee\":0,\"principal\":827543,\"remark\":\"含本金8275.43元，手续费1669.85元，罚息&滞纳金0.00元\",\"thirdOrderNo\":\"123\",\"userId\":\"1001007919219753323591688\",\"warrantyFee\":135630}],\"repayScene\":\"1\"}",VivoRepayTrialResp.class);

        vivoRepayTrialConvert.convertToDto(response);
    }


    @Test
    public void exceptionConvertTest01() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest02() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest03() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest04() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest05() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest06() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest07() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new BizException());
        } catch (Exception e) {
        }
    }


    @Test
    public void exceptionConvertTest08() {
        try {
            vivoRepayTrialConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
        }
    }
}
