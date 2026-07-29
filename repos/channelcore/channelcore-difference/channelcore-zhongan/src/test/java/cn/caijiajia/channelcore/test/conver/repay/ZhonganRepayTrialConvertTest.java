package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.zhongan.conver.repay.ZhonganRepayTrialConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay.ZhonganRepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class ZhonganRepayTrialConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganRepayTrialConvert zhonganRepayTrialConvert;

    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        ZhonganRepayTrialRequest zhonganRepayTrialRequest =new ZhonganRepayTrialRequest();
        zhonganRepayTrialRequest.setLoanOuterNo("21");
        zhonganRepayTrialRequest.setRepayTrialDate("2022-05-21");
        zhonganRepayTrialRequest.setInstallmentNos(Arrays.asList(1,2));
        zhonganRepayTrialConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepayTrialRequest));
    }

    @Test
    public void convertorToRequest01() throws Exception{
        HttpReqContextLocal.creation();
        ZhonganRepayTrialRequest zhonganRepayTrialRequest =new ZhonganRepayTrialRequest();
        zhonganRepayTrialRequest.setLoanOuterNo("21");
        zhonganRepayTrialRequest.setRepayTrialDate("2022-05-21");
        zhonganRepayTrialRequest.setInstallmentNos(Arrays.asList(1,2));
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
        zhonganRepayTrialConvert.convertorToRequest(JSONObject.toJSONString(zhonganRepayTrialRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();

        RepayTrialResp repayTrialResp = new RepayTrialResp();
        HttpReqContextLocal.getArgs().put("repayTrialData",repayTrialResp);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        List<OrderPlanResp> plans=new ArrayList<>();
        orderInfoResp.setPlans(plans);

        HttpReqContextLocal.getArgs().put("serviceDataOrderPlan",orderInfoResp);

        RepayTrialResponse repayTrialResponse=new RepayTrialResponse();
        repayTrialResponse.setAmount(212);
        repayTrialResponse.setPrincipal(212);
        repayTrialResponse.setFee(2121);
        repayTrialResponse.setWarrantyFee(212);
        repayTrialResponse.setInterest(21);
        repayTrialResponse.setLateFee(212);

        List<RepayTrialResp.StageRepayTrial> planRepayTrialList=new ArrayList<>();
        RepayTrialResp.StageRepayTrial stageRepayTrial=new RepayTrialResp.StageRepayTrial();
        stageRepayTrial.setPrincipal(21);
        stageRepayTrial.setOriginPrincipal(3);
        stageRepayTrial.setWarrantyFee(21);
        stageRepayTrial.setOriginWarrantyFee(21);
        stageRepayTrial.setFee(21);
        stageRepayTrial.setOriginFee(2);
        stageRepayTrial.setInterest(21);
        stageRepayTrial.setLateFee(2);
        stageRepayTrial.setOriginInterest(2);
        stageRepayTrial.setOriginLateFee(2);
        stageRepayTrial.setEarlySettleFee(22);
        stageRepayTrial.setStageNo(21);

        planRepayTrialList.add(stageRepayTrial);

        repayTrialResp.setPlanRepayTrialList(planRepayTrialList);

        zhonganRepayTrialConvert.convertToDto(repayTrialResponse);
    }
}