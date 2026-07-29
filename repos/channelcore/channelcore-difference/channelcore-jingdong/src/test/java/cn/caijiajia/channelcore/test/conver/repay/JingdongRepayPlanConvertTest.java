package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.jingdong.conver.repay.JingdongRepayPlanConvert;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongOutDTO;
import cn.caijiajia.channelcore.difference.jingdong.service.JingdongStagePlanService;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class JingdongRepayPlanConvertTest {

    @InjectMocks
    private JingdongRepayPlanConvert jingdongRepayPlanConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private ICreditQueryService creditQueryService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Spy
    private JingdongStagePlanService jingdongStagePlanService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        when(lendBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(new LendOrder());
        when(lendBasicService, "queryByOrderNoAndChannel", any(), any()).thenReturn(new LendOrder());
        RepayOrder repayOrder=new RepayOrder();
        repayOrder.setUpdatedAt(new Date());
        repayOrder.setStages("[1]");
        when(repayBasicService, "queryBySerialAndChannel", any(), any()).thenReturn(repayOrder);
        when(creditQueryService, "creditQuery", any(),any()).thenReturn(new QueryCreditResponse() {
        });
        OrderInfoResp orderInfoResp =new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setStagePlanNo("1");
        orderPlanResp.setStageNo(1);
        orderPlanResp.setLendStatus("THIRD_PAYING");
        orderPlanResp.setExceedStatus("M0");
        orderPlanResp.setAmount(1212);
        orderPlanResp.setPrincipal(121);
        orderPlanResp.setFee(21212);
        orderPlanResp.setInterest(221);
        orderPlanResp.setPrepaymentFee(22121);
        orderPlanResp.setWarrantyFee(212);
        orderPlanResp.setLateFee(0);
        orderPlanResp.setLeftLateFee(0);
        orderPlanResp.setLeftAmount(212);
        orderPlanResp.setLeftPrincipal(212);
        orderPlanResp.setLeftFee(212);
        orderPlanResp.setLeftInterest(21);
        orderPlanResp.setLeftPrepaymentFee(2);
        orderPlanResp.setInterest(0);
        orderPlanResp.setLeftInterest(0);
        orderPlanResp.setLeftWarrantyFee(2);
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
        orderPlanResp.setDeductType("MANUAL_REPAY");
        orderPlanResp.setPaidAmount(0);
        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);
        orderInfoResp.setLendTime(new Date());
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());
        HttpReqContextLocal.get().getArguments().put("serviceData",orderInfoResp);
        when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);
        jingdongRepayPlanConvert.convertorToRequest(JSONObject.parseObject("{\"paymentNo\":\"21220720473214245\",\"repaymentMethod\":\"EQUAL_PRINCIPAL_INTEREST\",\"productId\":\"1917980058\",\"applyNo\":\"1220720471748012\",\"paymentAmount\":\"500000\",\"userId\":\"6cc88af646f14933a662c85b055cfb47\",\"loanPeriod\":\"12\"} "));

        jingdongRepayPlanConvert.convertToDto(new RepayPlanResponse());

        //公共异常处理
        ServiceException serviceException = new ServiceException();
        serviceException.setErrorCode("aaa");
        jingdongRepayPlanConvert.exceptionConvert(serviceException);
        jingdongRepayPlanConvert.exceptionConvert(new BizException());
        jingdongRepayPlanConvert.exceptionConvert(new TerminationException(JingdongOutDTO.builder()
                .build()));

    }


}
