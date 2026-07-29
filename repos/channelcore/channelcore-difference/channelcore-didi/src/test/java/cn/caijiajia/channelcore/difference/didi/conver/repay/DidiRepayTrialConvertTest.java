package cn.caijiajia.channelcore.difference.didi.conver.repay;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.repay.DidiRepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.repay.RepayTrialTotalResp;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiRepayTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiRepayTrialConvert didiRepayTrialConvert;

    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        DidiRepayTrialRequest didiRepayTrialRequest =new DidiRepayTrialRequest();
        didiRepayTrialConvert.convertorToRequest(JSONObject.toJSONString(didiRepayTrialRequest));
    }

    @Test
    public void convertorToRequest01() {
        HttpReqContextLocal.creation();
        DidiRepayTrialRequest didiRepayTrialRequest =new DidiRepayTrialRequest();

        LendOrder lendOrder =new LendOrder();
        try {
            when(lendBasicService,"queryBySerialAndChannel",any(),any()).thenReturn(lendOrder);
        } catch (Exception e) {
            e.printStackTrace();
        }

        didiRepayTrialConvert.convertorToRequest(JSONObject.toJSONString(didiRepayTrialRequest));
    }

    @Test
    public void convertToDto() {
        didiRepayTrialConvert.convertToDto(new Object());
    }

    @Test
    public void convertToDto01() {
        HttpReqContextLocal.creation();
        RepayTrialResponse repayTrialResponse=new RepayTrialResponse();
        repayTrialResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        repayTrialResponse.setAmount(212);
        repayTrialResponse.setPrincipal(212);
        repayTrialResponse.setFee(22);
        repayTrialResponse.setLateFee(22);
        repayTrialResponse.setInterest(212);
        repayTrialResponse.setWarrantyFee(212);
        repayTrialResponse.setPrepaymentFee(2122);

        RepayTrialTotalResp repayTrialTotalResp = new RepayTrialTotalResp();
        List<RepayTrialResp.StageRepayTrial> planRepayTrialList =new ArrayList<>();
        RepayTrialResp.StageRepayTrial plan=new RepayTrialResp.StageRepayTrial();
        plan.setStageNo(2);
        plan.setTotalAmount(212);
        plan.setPrincipal(212);
        plan.setFee(21);
        plan.setLateFee(21);
        plan.setInterest(212);
        plan.setWarrantyFee(212);
        plan.setEarlySettleFee(222);
        planRepayTrialList.add(plan);
        repayTrialTotalResp.setPlanRepayTrialList(planRepayTrialList);
        HttpReqContextLocal.getArgs().put("serviceData",repayTrialTotalResp);

        didiRepayTrialConvert.convertToDto(repayTrialResponse);
    }
}