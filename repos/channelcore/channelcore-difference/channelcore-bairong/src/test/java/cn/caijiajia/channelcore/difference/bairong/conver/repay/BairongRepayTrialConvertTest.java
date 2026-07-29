package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class BairongRepayTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongRepayTrialConvert vivoRepayTrialConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;

    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        vivoRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"periods\":\"1\",\"loanId\":2010714053,\"repayType\":2} "));
    }

    @Test
    public void convertorToRequestTest02() throws Exception {
        HttpReqContextLocal.creation();
        //1
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
        vivoRepayTrialConvert.convertorToRequest(JSONObject.parseObject("{\"periods\":\"1\",\"loanId\":2010714053,\"repayType\":2} "));
    }

    @Test
    public void convertToDto01() throws Exception {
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

        RepayTrialResponse repayTrialResponse=new RepayTrialResponse();
        repayTrialResponse.setInterest(21);
        repayTrialResponse.setLateFee(21);
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());

        vivoRepayTrialConvert.convertToDto(repayTrialResponse);
    }

    @Test
    public void convertToDto02() throws Exception {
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

        RepayTrialResponse repayTrialResponse=new RepayTrialResponse();
        repayTrialResponse.setInterest(21);
        repayTrialResponse.setLateFee(21);
//        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());

        vivoRepayTrialConvert.convertToDto(repayTrialResponse);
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
            vivoRepayTrialConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
        }
    }
}
