package cn.caijiajia.channelcore.difference.didi.conver.lend;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendDetailQueryRequest;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.lend.DidiLendTrialRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DidiLendTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiLendTrialConvert didiLendTrialConvert;
    @Mock
    private Configs configs;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        DidiLendTrialRequest didiLendTrialRequest =new DidiLendTrialRequest();
        didiLendTrialRequest.setLoanOrderId("ddedu3hew0001010e");
        didiLendTrialRequest.setApplicationId("hdwaudhwqueh2i");
        didiLendTrialRequest.setInterestType(21);
        didiLendTrialRequest.setLoanAmount(2222);
        didiLendTrialRequest.setLoanRating(21);
        didiLendTrialRequest.setPenaltyInterestRate(2);
        didiLendTrialRequest.setTotalInstallment(3);
        didiLendTrialConvert.convertorToRequest(JSONObject.toJSONString(didiLendTrialRequest));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        LendTrialResp trialResp=new LendTrialResp();
        trialResp.setTotalLendAmount(32323232);

        LendTrialResp.PlanResp planResp=new LendTrialResp.PlanResp();
        planResp.setPrincipal(12);
        planResp.setPeriod(1);
        planResp.setAmount(21212);
        planResp.setFee(21);
        planResp.setWarrantyFee(2121);

        List<LendTrialResp.PlanResp> plans =new ArrayList<>();
        plans.add(planResp);


        HttpReqContextLocal.getArgs().put("serviceData",trialResp);

        didiLendTrialConvert.convertToDto(null);
    }

    @Test
    public void exceptionConvert() {
        didiLendTrialConvert.exceptionConvert(new Exception());
    }
}