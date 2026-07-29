package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.repay.ZhonganRepayQueryConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganRepayQueryConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganRepayQueryConvert zhonganRepayQueryConvert;

    @Mock
    private IRepayBasicService repayBasicService;


    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();

        ZhonganRepayQueryRequest zhonganRepayQueryRequest=new ZhonganRepayQueryRequest();
        zhonganRepayQueryRequest.setLoanOuterNo("1213");
        zhonganRepayQueryRequest.setOuterRepayNo("321");

        zhonganRepayQueryConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepayQueryRequest));
    }

    @Test
    public void convertorToRequest01() throws Exception{
        HttpReqContextLocal.creation();
        ZhonganRepayQueryRequest zhonganRepayQueryRequest=new ZhonganRepayQueryRequest();
        zhonganRepayQueryRequest.setLoanOuterNo("1213");
        zhonganRepayQueryRequest.setOuterRepayNo("321");

        RepayOrder repayOrder = new RepayOrder();
        when(repayBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(repayOrder);
        zhonganRepayQueryConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepayQueryRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        RepayQueryResponse repayQueryResponse =new RepayQueryResponse();
        repayQueryResponse.setResult("F");
       zhonganRepayQueryConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        RepayQueryResponse repayQueryResponse =new RepayQueryResponse();
        repayQueryResponse.setResult("U");
        zhonganRepayQueryConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void convertToDto02() {
        HttpReqContextLocal.creation();
        RepayQueryResponse repayQueryResponse =new RepayQueryResponse();
        repayQueryResponse.setResult("S");


        List<OrderPlanResp> planRespList = new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setStageNo(1);
        orderPlanResp.setRepaidAt(DateUtil.getNewDate());
        orderPlanResp.setRepaymentDate(DateUtil.getNewDate());
        orderPlanResp.setPrincipal(12);
        orderPlanResp.setLeftPrincipal(21);
        orderPlanResp.setFee(21);
        orderPlanResp.setLeftFee(21);
        orderPlanResp.setWarrantyFee(21);
        orderPlanResp.setLeftWarrantyFee(21);
        orderPlanResp.setInterest(21);
        orderPlanResp.setLeftInterest(21);
        orderPlanResp.setLateFee(21);
        orderPlanResp.setLeftLateFee(212);
        orderPlanResp.setPrepaymentFee(21);
        orderPlanResp.setLeftPrepaymentFee(21);

        planRespList.add(orderPlanResp);
        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendTime(DateUtil.getNewDate());


        HttpReqContextLocal.getArgs().put("serviceDataPlan",planRespList);

        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan",orderInfoResp);

        RepayApplyResultResp repayApplyResultResp=new RepayApplyResultResp();
        repayApplyResultResp.setSuccessAmount(12);
        repayApplyResultResp.setFailureAmount(21);
        repayQueryResponse.setRepayApplyResultResp(repayApplyResultResp);

        zhonganRepayQueryConvert.convertToDto(repayQueryResponse);
    }

    @Test
    public void exceptionConvert() {
        zhonganRepayQueryConvert.exceptionConvert(new ServiceException(ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST));
    }

    @Test
    public void exceptionConvert01() {
        zhonganRepayQueryConvert.exceptionConvert(new Exception());
    }
}