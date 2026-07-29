package cn.caijiajia.channelcore.test.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.vivo.conver.repay.VivoRepayPlanConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay.VivoPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;


public class VivoRepayPlanConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private VivoRepayPlanConvert vivoRepayPlanConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void convertorToRequestTest() throws Exception {
        HttpReqContextLocal.creation();
        vivoRepayPlanConvert.convertorToRequest(JSONObject.parseObject("{\"openId\": \"test1231321312317\", \"transRefNoList\": [\"loanss1231231236\", \"loanss1231231237\"], \"creditRefNo\": \"test234323242347\"}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {

        //1
        VivoPlanResponse response=new VivoPlanResponse();
        List<RepayPlanResponse> repayPlanResponses=new ArrayList<>();
        RepayPlanResponse repayPlanResponse=new RepayPlanResponse();

        repayPlanResponse.setThirdOrderNo("123");


        List<RepayPlanResponse.PlanResponse> repayPlans=new ArrayList();
        RepayPlanResponse.PlanResponse planResponse= RepayPlanResponse.PlanResponse.builder().build();
        planResponse.setPayOffTime(1653469992666L);
        planResponse.setDueTime(1653469992633L);
        planResponse.setBillStatus(2);
        repayPlans.add(planResponse);

        repayPlanResponse.setRepayPlans(repayPlans);

        repayPlanResponses.add(repayPlanResponse);

        response.setRepayPlanResponses(repayPlanResponses);

        //2
        LendOrder lendOrder=new LendOrder();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceDataOrder123",lendOrder);

        vivoRepayPlanConvert.convertToDto(response);

    }


    @Test
    public void convertToDtoTest02() throws Exception {

        //1
        VivoPlanResponse response=new VivoPlanResponse();
        List<RepayPlanResponse> repayPlanResponses=new ArrayList<>();
        RepayPlanResponse repayPlanResponse=new RepayPlanResponse();

        repayPlanResponse.setThirdOrderNo("123");


        List<RepayPlanResponse.PlanResponse> repayPlans=new ArrayList();
        RepayPlanResponse.PlanResponse planResponse= RepayPlanResponse.PlanResponse.builder().build();
        planResponse.setPayOffTime(1653469992666L);
        planResponse.setDueTime(1653469992677L);
        planResponse.setBillStatus(2);
        repayPlans.add(planResponse);

        repayPlanResponse.setRepayPlans(repayPlans);

        repayPlanResponses.add(repayPlanResponse);

        response.setRepayPlanResponses(repayPlanResponses);

        //2
        LendOrder lendOrder=new LendOrder();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceDataOrder123",lendOrder);

        vivoRepayPlanConvert.convertToDto(response);

    }


}
