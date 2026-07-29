package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.vivo.conver.repay.VivoRepayQueryConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class VivoRepayQueryConvertTest  extends PowerMockBaseTest {


    @InjectMocks
    private VivoRepayQueryConvert vivoRepayQueryConvert;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private IUserService userService;
    @Mock
    private ICardBasicService cardBasicService;


    @Test
    public void convertorToRequestTest() throws Exception {
        HttpReqContextLocal.creation();
        vivoRepayQueryConvert.convertorToRequest(JSONObject.parseObject("{\"openId\": \"test1231321312317\", \"transRefNoList\": [\"loanss1231231236\", \"loanss1231231237\"], \"creditRefNo\": \"test234323242347\",\"repayRefNo\": \"test234323242347\"}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        vivoRepayQueryConvert.convertToDto(repayQueryResponse);
    }


    @Test
    public void convertRepayQueryResponseTest() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        repayQueryResponse.setResultTime(1653469992633L);
        repayQueryResponse.setCreateTime(1653469992633L);
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setInterest(12);
        repayQueryResponse.setLateFee(21);

        RepayOrder repayOrder=new RepayOrder();
        VivoRepaySubmitRequest vivoRepaySubmitRequest=new VivoRepaySubmitRequest();
        repayOrder.setExtInfo(JSONObject.toJSONString(vivoRepaySubmitRequest));
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder",repayOrder);


        OrderInfoResp orderInfoResp=new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);

        orderInfoResp.setLendStatus("SOLD");


        orderPlanResp.setLendStatus("SOLD");
        orderPlanResp.setExceedStatus("M0");

        orderPlanResp.setAmount(10000);
        orderPlanResp.setLeftAmount(5000);
        orderPlanResp.setFee(123);
        orderPlanResp.setLeftFee(12);
        orderPlanResp.setLateFee(12);
        orderPlanResp.setLeftLateFee(2);
        orderPlanResp.setPrepaymentFee(2);
        orderPlanResp.setLeftPrepaymentFee(1);
        orderPlanResp.setWarrantyFee(3);
        orderPlanResp.setLeftWarrantyFee(2);
        orderPlanResp.setPrincipal(22);
        orderPlanResp.setLeftPrincipal(11);
        orderPlanResp.setInterest(1);
        orderPlanResp.setLeftInterest(2);

        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan",orderInfoResp);


        List<OrderPlanResp> planRespList =new ArrayList<>();
//        OrderPlanResp orderPlanResp=new OrderPlanResp();
//        orderPlanResp.setRepaidAt(new Date());
        planRespList.add(orderPlanResp);
        HttpReqContextLocal.getArgs().put("serviceDataPlan",planRespList);


        //1
        UserInfo userInfo =new UserInfo();
        when(userService, "queryByCuidAndChannel", any(), any()).thenReturn(userInfo);

        //2
        BindCard bindCard = new BindCard() ;
        when(cardBasicService, "queryByCuidAndChannelAndCardNo", any(), any(),any()).thenReturn(bindCard);

        vivoRepayQueryConvert.convertRepayQueryResponse(repayQueryResponse);
    }


    @Test
    public void convertRepayQueryResponseTest01() throws Exception {
        RepayQueryResponse repayQueryResponse=new RepayQueryResponse();
        repayQueryResponse.setResultTime(1653469992633L);
        repayQueryResponse.setCreateTime(1653469992633L);
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayQueryResponse.setInterest(12);
        repayQueryResponse.setLateFee(21);

        RepayOrder repayOrder=new RepayOrder();
        VivoRepaySubmitRequest vivoRepaySubmitRequest=new VivoRepaySubmitRequest();
        repayOrder.setExtInfo(JSONObject.toJSONString(vivoRepaySubmitRequest));
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder",repayOrder);


        OrderInfoResp orderInfoResp=new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        plans.add(orderPlanResp);
        orderInfoResp.setPlans(plans);

        orderInfoResp.setLendStatus("SOLD");


        orderPlanResp.setLendStatus("SOLD");
        orderPlanResp.setExceedStatus("M0");

        orderPlanResp.setAmount(10000);
        orderPlanResp.setLeftAmount(5000);
        orderPlanResp.setFee(123);
        orderPlanResp.setLeftFee(12);
        orderPlanResp.setLateFee(12);
        orderPlanResp.setLeftLateFee(2);
        orderPlanResp.setPrepaymentFee(2);
        orderPlanResp.setLeftPrepaymentFee(1);
        orderPlanResp.setWarrantyFee(3);
        orderPlanResp.setLeftWarrantyFee(2);
        orderPlanResp.setPrincipal(22);
        orderPlanResp.setLeftPrincipal(11);
        orderPlanResp.setInterest(1);
        orderPlanResp.setLeftInterest(2);

        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan",orderInfoResp);


        List<OrderPlanResp> planRespList =new ArrayList<>();

        orderPlanResp.setRepaidAt(DateUtil.getNewDate());
        orderPlanResp.setRepaymentDate(DateUtil.getDateForMonth(DateUtil.getNewDate(),1) );
        planRespList.add(orderPlanResp);
        HttpReqContextLocal.getArgs().put("serviceDataPlan",planRespList);


        //1
        UserInfo userInfo =new UserInfo();
        when(userService, "queryByCuidAndChannel", any(), any()).thenReturn(userInfo);

        //2
        BindCard bindCard = new BindCard() ;
        when(cardBasicService, "queryByCuidAndChannelAndCardNo", any(), any(),any()).thenReturn(bindCard);

        vivoRepayQueryConvert.convertRepayQueryResponse(repayQueryResponse);
    }


}
