package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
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

public class BairongRepaySubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongRepaySubmitConvert bairongRepaySubmitConvert;

    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ICardBasicService cardBasicService;

    @Test
    public void convertorToRequestTest() throws Exception {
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
        bairongRepaySubmitConvert.convertorToRequest(JSONObject.parseObject("{\"captcha\":\"\",\"phone\":\"1392***21\",\"bankCardNum\":\"6222***29\",\"name\":\"文玉婷\",\"periods\":\"3\",\"loanId\":2007841673,\"repayType\":2,\"cid\":\"4303***84\"}"));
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

        bairongRepaySubmitConvert.convertorToRequest(JSONObject.parseObject("{\"captcha\":\"\",\"phone\":\"1392***21\",\"bankCardNum\":\"6222***29\",\"name\":\"文玉婷\",\"periods\":\"3\",\"loanId\":2007841673,\"repayType\":2,\"cid\":\"4303***84\"}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        bairongRepaySubmitConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void convertToDtoTest02() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
//        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        bairongRepaySubmitConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void exceptionConvertTest01() {
        try {
            bairongRepaySubmitConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST));
        } catch (Exception e) {
        }
    }


    @Test
    public void exceptionConvertTest02() {
        try {
            bairongRepaySubmitConvert.exceptionConvert(new Exception());
        } catch (Exception e) {
        }
    }




}
