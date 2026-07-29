package cn.caijiajia.channelcore.test.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.processor.rabbitmq.TradeMsgRabbitMqHandler;
import cn.caijiajia.channelcore.entity.mqdto.TradeMsgRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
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

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-11 15:18:11
*/
@Ignore
public class TradeMsgRabbitMqHandlerTest extends PowerMockBaseTest {
@InjectMocks
private TradeMsgRabbitMqHandler tradeMsgRabbitMqHandler;

    @Mock
    private IUserService iUserService;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private IRepayPlanService iRepayPlanService;
    @Mock
    private CommonService commonService;
    @Mock
    private ConfigsUtil configsUtil;
    @Test
    public void handle() throws Exception {
        TradeMsgRabbitMqRequest msgRabbitMqRequest=JSONObject.parseObject("{\"totalAmount\":86620,\"uid\":\"c3eaac9f-f173-44cc-81e5-b54dc6f2a3f0\",\"deductType\":\"MANUAL_REPAY\",\"exceedDay\":0,\"transType\":\"USER_PAY\",\"transLogId\":\"0ac1ec20-d819-4ace-a544-c9d90072d6f5\",\"realTotalRepayAmount\":86620,\"successAmount\":86620,\"incomeSerial\":\"d7647883-1b33-4ea8-a0fa-0bcd14708335\",\"repayDetailList\":[{\"amount\":86620,\"principle\":73390,\"warrantyFee\":11253,\"fee\":1977,\"merchantFee\":0,\"prepaymentFee\":0,\"repayAmount\":86620,\"stagePlanNo\":\"BT****\",\"incomeSerial\":\"d7647883-1b33-4ea8-a0fa-0bcd14708335\",\"totalStage\":12,\"uid\":\"c3eaac9f-f173-44cc-81e5-b54dc6f2a3f0\",\"bank\":\"BQD\",\"realRepayAmount\":86620,\"stage\":9,\"interest\":0,\"orderBusinessType\":\"BALANCE_TRANSFER\",\"repaymentDate\":1615392000000,\"stageOrderNo\":\"BT2020***28\",\"accountNo\":\"014095720301\",\"lateFee\":0,\"leftAmount\":86620,\"repayStatus\":\"SUCCESS\"}]}",TradeMsgRabbitMqRequest.class);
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
        TradeMsgRabbitMqRequest.RepayDetail d=new TradeMsgRabbitMqRequest.RepayDetail();
        d.setStageOrderNo("1");

        when(iRepayPlanService,"getRepayPlan",any()).thenReturn(orderInfoResp);


        LendOrder lo = new LendOrder();
        lo.setLoanStatus("LEND_SUCCESS");
        lo.setUpdatedAt(new Date());
        when(iLendBasicService,"queryByOrderNo",any()).thenReturn(lo);

        when(iUserService,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());

        when(iLendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lo);

        JSONObject channelParam=new JSONObject();
        channelParam.put("canPrepay","1");

        when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);

        tradeMsgRabbitMqHandler.handle(msgRabbitMqRequest);
    }
}

