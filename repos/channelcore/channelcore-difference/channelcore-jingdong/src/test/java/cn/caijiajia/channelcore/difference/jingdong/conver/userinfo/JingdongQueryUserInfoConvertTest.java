package cn.caijiajia.channelcore.difference.jingdong.conver.userinfo;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.userinfo.JingdongQueryUserInfoRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/12 16:01
 */
public class JingdongQueryUserInfoConvertTest {

    @InjectMocks
    private JingdongQueryUserInfoConvert jingdongQueryUserInfoConvert;
    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, JingdongSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, JingdongSystemConstant.RouteName_Code);

    }

    @Test
    public void convertorToRequest() {
        UserApply userApply = new UserApply();
        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);

        // 构造测试数据
        JingdongQueryUserInfoRequest jingdongAccessRequest = JingdongQueryUserInfoRequest.builder()
                .applyNo("1111")
                .certNo("2222")
                .userTel("3333")
                .build();
        // 调用被测试方法
        Request result = jingdongQueryUserInfoConvert.convertorToRequest(JSON.toJSONString(jingdongAccessRequest));

    }

    @Test
    public void convertToDto() {
        // Prepare test data
        QueryUserInfoResponse queryUserInfoResponse = new QueryUserInfoResponse();
        QueryCreditResponse creditResponse = new QueryCreditResponse();
        List<Integer> loanTerms = new ArrayList<>();
        loanTerms.add(1);
        creditResponse.setLoanTerm(loanTerms);

        List<Float> loanRate = Lists.newArrayList();
        loanRate.add((float) 0.3599);
        creditResponse.setLoanRate(loanRate);
        creditResponse.setLimit(100000);
        creditResponse.setMaxAmount(200000);
        creditResponse.setExpiryTime(new Date());
        queryUserInfoResponse.setCreditResponse(creditResponse);
        queryUserInfoResponse.setAccountStatus(AccountStatusEnum.NORMAL);

        // Execute the method to be tested
        JingdongQueryUserInfoConvert jingdongQueryUserInfoConvert = new JingdongQueryUserInfoConvert();
        Response response = jingdongQueryUserInfoConvert.convertToDto(queryUserInfoResponse);

    }
}