package cn.caijiajia.channelcore.difference.didi.conver.userinfo;

import cn.caijiajia.channelcore.PowerMockBaseTest;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.didi.conver.repay.DidiRepayTrialConvert;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.userinfo.DidiQueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

public class DidiQueryUserInfoConvertTest extends PowerMockBaseTest {

    @InjectMocks
    DidiQueryUserInfoConvert queryUserInfoConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;


    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        DidiQueryUserInfoRequest didiAccessRequest=new DidiQueryUserInfoRequest();
        didiAccessRequest.setApplicationId("21222");
        queryUserInfoConvert.convertorToRequest(JSONObject.toJSONString(didiAccessRequest));
    }

    @Test
    public void convertorToRequest01() {
        HttpReqContextLocal.creation();
        DidiQueryUserInfoRequest didiAccessRequest=new DidiQueryUserInfoRequest();
        didiAccessRequest.setApplicationId("21222");
        UserApply ua = new UserApply();
        try {
            when(userApplyWrapMapper,"getUserApplyBySerial",any(),any()).thenReturn(ua);
        } catch (Exception e) {
            e.printStackTrace();
        }

        queryUserInfoConvert.convertorToRequest(JSONObject.toJSONString(didiAccessRequest));
    }

    @Test
    public void convertToDto() {
        QueryUserInfoResponse queryUserInfoResponse =new QueryUserInfoResponse();

        QueryCreditResponse creditResponse =new QueryCreditResponse();
        creditResponse.setLimit(2122);
        creditResponse.setMaxAmount(22);
        List<Integer> loanTerms = new ArrayList<>(Arrays.asList(1,2,3));
        List<Float> loanRates =  new ArrayList<>(Arrays.asList(1f,2f,3f));
        creditResponse.setLoanTerm(loanTerms);
        creditResponse.setLoanRate(loanRates);
        queryUserInfoResponse.setCreditResponse(creditResponse);
        queryUserInfoConvert.convertToDto(queryUserInfoResponse);
    }
}