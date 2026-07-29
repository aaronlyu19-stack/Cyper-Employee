package cn.caijiajia.channelcore.difference.bairong.conver.userInfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.bairong.conver.userinfo.BairongQueryUserInfoConvert;
import cn.caijiajia.channelcore.difference.bairong.service.BairongCreditQueryService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
public class BairongQueryUserInfoConvertTest {

    @InjectMocks
    private BairongQueryUserInfoConvert bairongQueryUserInfoConvert;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;
    @Mock
    private BairongCreditQueryService bairongCreditQueryService;

    @Test
    public void convertorToRequestTest01() throws Exception {
        HttpReqContextLocal.creation();
        UserApply ua = new UserApply();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(ua);
        bairongQueryUserInfoConvert.convertorToRequest(JSONObject.parseObject("{\"applyId\":2011415476}"));
    }


    @Test
    public void convertorToRequestTest02() throws Exception {
        HttpReqContextLocal.creation();
        //1
        LendOrder lendOrder = new LendOrder();
        UserApply ua = new UserApply();
        when(userApplyWrapMapper, "getUserApplyBySerial", any(), any()).thenReturn(ua);

        bairongQueryUserInfoConvert.convertorToRequest(JSONObject.parseObject("{\"applyId\":2011415476}"));
    }

    @Test
    public void convertToDtoTest01() throws Exception {
        HttpReqContextLocal.creation();

        Mockito.when(bairongCreditQueryService.blockExpireDate(Mockito.anyString()))
                .thenReturn(new Date().getTime());

        QueryUserInfoResponse queryUserInfoResponse = new QueryUserInfoResponse();
        queryUserInfoResponse.setAccountStatus(AccountStatusEnum.BLOCKED);
        QueryCreditResponse creditResponse = new QueryCreditResponse();
        creditResponse.setLimit(21);
        List<Float> loanRate = new ArrayList<>();
        loanRate.add(0.36f);
        creditResponse.setLoanRate(loanRate);
        creditResponse.setMaxAmount(100000);
        creditResponse.setMinAmount(500);
        queryUserInfoResponse.setCreditResponse(creditResponse);

        bairongQueryUserInfoConvert.convertToDto(queryUserInfoResponse);
    }


    @Test
    public void convertToDtoTest2() throws Exception {

        Mockito.when(bairongCreditQueryService.blockExpireDate(Mockito.anyString()))
                .thenReturn(new Date().getTime());

        HttpReqContextLocal.creation();
        QueryUserInfoResponse queryUserInfoResponse = new QueryUserInfoResponse();
        queryUserInfoResponse.setAccountStatus(AccountStatusEnum.NORMAL);
        QueryCreditResponse creditResponse = new QueryCreditResponse();
        creditResponse.setLimit(21);
        List<Float> loanRate = new ArrayList<>();
        loanRate.add(0.36f);
        creditResponse.setLoanRate(loanRate);
        creditResponse.setMaxAmount(100000);
        creditResponse.setMinAmount(500);
        queryUserInfoResponse.setCreditResponse(creditResponse);

        JSONObject channelParam = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(1);
        jsonArray.add(2);
        channelParam.put("stageList", jsonArray);

        when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);
        bairongQueryUserInfoConvert.convertToDto(queryUserInfoResponse);
    }

}
