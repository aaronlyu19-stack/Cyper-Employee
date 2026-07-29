package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepayQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiRepayQueryConvert didiRepayQueryConvert;

    @Mock
    private IRepayBasicService repayBasicService;


    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        DidiRepayQueryRequest didiRepayQueryRequest =new DidiRepayQueryRequest();
        didiRepayQueryRequest.setLoanOrderId("00001");
        didiRepayQueryRequest.setRepayOrderId("000002");
        didiRepayQueryConvert.convertorToRequest(JSONObject.toJSONString(didiRepayQueryRequest));
    }

    @Test
    public void convertorToRequest01() {
        HttpReqContextLocal.creation();
        DidiRepayQueryRequest didiRepayQueryRequest =new DidiRepayQueryRequest();
        didiRepayQueryRequest.setLoanOrderId("00001");
        didiRepayQueryRequest.setRepayOrderId("000002");

        RepayOrder repayOrder = new RepayOrder();

        try {
            when(repayBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(repayOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }

        didiRepayQueryConvert.convertorToRequest(JSONObject.toJSONString(didiRepayQueryRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        RepayQueryResponse repayQueryResponse =new RepayQueryResponse();
        DidiRepayQueryRequest didiRepayQueryRequest =new DidiRepayQueryRequest();
        didiRepayQueryRequest.setRepayOrderId("00001");
        didiRepayQueryRequest.setLoanOrderId("00001");
        HttpReqContextLocal.getArgs().put("didiRepayQueryRequest",didiRepayQueryRequest);

        UserInfo userInfo = new UserInfo();
        userInfo.setDefaultLendCard("000002");
        userInfo.setDefaultRepayCard("00002");
        HttpReqContextLocal.getArgs().put("serviceDataUserInfo",userInfo);

        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setStages("[1,2,3]");
        repayOrder.setCreatedAt(DateUtil.getNewDate());
        repayOrder.setUpdatedAt(DateUtil.getNewDate());
        repayOrder.setSerial("000012121");
        HttpReqContextLocal.getArgs().put("serviceDataRepayOrder",repayOrder);
        repayQueryResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());


        List<OrderPlanResp> planRespList = new ArrayList<>();
        OrderPlanResp orderPlanResp=new OrderPlanResp();
        orderPlanResp.setStageNo(2);
        orderPlanResp.setInterest(212);
        orderPlanResp.setLateFee(2121);
        orderPlanResp.setStagePlanNo("00001");

        planRespList.add(orderPlanResp);
        HttpReqContextLocal.getArgs().put("serviceDataPlan",planRespList);


        RepayApplyResultResp repayApplyResultResp =new RepayApplyResultResp();
        List<StagePlanVo> repayDetailList=new ArrayList<>();
        StagePlanVo stagePlanVo=new StagePlanVo();
        stagePlanVo.setStagePlanNo("00001");
        stagePlanVo.setRepayAmount(12121);
        stagePlanVo.setPrinciple(212);
        stagePlanVo.setFee(212);
        stagePlanVo.setLateFee(212);
        stagePlanVo.setInterest(21212);
        stagePlanVo.setLateFee(212);
        stagePlanVo.setInterest(212);
        stagePlanVo.setWarrantyFee(2121);
        stagePlanVo.setEarlySettleFee(21);
        repayDetailList.add(stagePlanVo);
        repayApplyResultResp.setRepayDetailList(repayDetailList);

        repayQueryResponse.setRepayApplyResultResp(repayApplyResultResp);

       didiRepayQueryConvert.convertToDto(repayQueryResponse);
    }
}