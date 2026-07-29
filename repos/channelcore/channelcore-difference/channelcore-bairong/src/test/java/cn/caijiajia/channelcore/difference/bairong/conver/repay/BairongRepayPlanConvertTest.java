package cn.caijiajia.channelcore.difference.bairong.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayPlanResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;


public class BairongRepayPlanConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongRepayPlanConvert bairongRepayPlanConvert;
    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void convertorToRequestTest() throws Exception {
        HttpReqContextLocal.creation();
        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);
        bairongRepayPlanConvert.convertorToRequest(JSONObject.parseObject("{\"loanId\":2012415317}"));
    }

    @Test
    public void convertorToRequestTest02() throws Exception {
        HttpReqContextLocal.creation();

        LendOrder lendOrder = new LendOrder();
        when(lendBasicService, "queryBySerialAndChannel", any(),any()).thenReturn(lendOrder);

        bairongRepayPlanConvert.convertorToRequest(JSONObject.parseObject("{\"loanId\":2012415317}"));
    }


    @Test
    public void convertToDtoTest01() throws Exception {

        //1
        RepayPlanResponse response=new RepayPlanResponse();
        List<RepayPlanResponse> repayPlanResponses=new ArrayList<>();
        RepayPlanResponse repayPlanResponse=new RepayPlanResponse();

        repayPlanResponse.setThirdOrderNo("123");


        List<RepayPlanResponse.PlanResponse> repayPlans=new ArrayList();
        RepayPlanResponse.PlanResponse planResponse= RepayPlanResponse.PlanResponse.builder().build();
        planResponse.setPayOffTime(1653469992666L);
        planResponse.setDueTime(1653469992633L);
        planResponse.setBillStatus(2);
        planResponse.setPayType("OUTER_OFFLINE");
        repayPlans.add(planResponse);

        repayPlanResponse.setRepayPlans(repayPlans);

        repayPlanResponses.add(repayPlanResponse);


        //2
        LendOrder lendOrder=new LendOrder();
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put("serviceDataOrder123",lendOrder);

        response.setRepayPlans(repayPlans);


        bairongRepayPlanConvert.convertToDto(response);

    }


}
