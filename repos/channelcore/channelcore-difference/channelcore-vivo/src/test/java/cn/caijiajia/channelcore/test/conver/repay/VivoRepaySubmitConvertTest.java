package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.conver.repay.VivoRepaySubmitConvert;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoRepaySubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoRepaySubmitConvert vivoRepaySubmitConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ICardBasicService cardBasicService;

    @Test
    public void convertorToRequestTest() throws Exception {
        HttpReqContextLocal.creation();
        vivoRepaySubmitConvert.convertorToRequest(JSONObject.parseObject("{\"repayTotalAmt\":\"89.26\",\"creditRefNo\":\"881058782246093514\",\"openId\":\"1001008660918817995304966\",\"ifSetDefaultBankCard\":\"0\",\"businessTime\":\"20220526 133124\",\"transCode\":\"00\",\"repaymentDetailList\":[{\"debtRepaymentAmt\":\"89.26\",\"installCnt\":3,\"payPrepayFee\":\"0.00\",\"transRefNo\":\"LT5691652957536256\"}],\"repayRefNo\":\"O2022052613312383925240607049677\",\"bankCardId\":\"6228***70\"}"));
    }

    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();

        //1
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        //2
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> orderPlanList=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setLendStatus("LENDING");
        orderPlanResp.setStageNo(2);
        orderPlanList.add(orderPlanResp);

        orderInfoResp.setPlans(orderPlanList);
        when(repayPlanService, "getRepayPlan", any()).thenReturn(orderInfoResp);

        vivoRepaySubmitConvert.convertorToRequest(JSONObject.parseObject("{\"repayTotalAmt\":\"89.26\",\"creditRefNo\":\"881058782246093514\",\"openId\":\"1001008660918817995304966\",\"ifSetDefaultBankCard\":\"0\",\"businessTime\":\"20220526 133124\",\"transCode\":\"00\",\"repaymentDetailList\":[{\"debtRepaymentAmt\":\"89.26\",\"installCnt\":3,\"payPrepayFee\":\"0.00\",\"transRefNo\":\"LT5691652957536256\"}],\"repayRefNo\":\"O2022052613312383925240607049677\",\"bankCardId\":\"6228***70\"}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        vivoRepaySubmitConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void exceptionConvertTest01() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest02() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest03() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.ORDER_NO_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest04() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest05() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest06() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPEAT_REPAY));
        } catch (Exception e) {
        }
    }

    @Test
    public void exceptionConvertTest07() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new BizException());
        } catch (Exception e) {
        }
    }


    @Test
    public void exceptionConvertTest08() {
        try {
            vivoRepaySubmitConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
        }
    }




}
