package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayTrialRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepayTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 10:50
 */
public class PPdRepayTrialConvertTest {

    @InjectMocks
    private PPdRepayTrialConvert ppdRepayTrialConvert;

    @Mock
    private UserApplyWrapMapper userApplyWrapMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, PPdSystemConstant.RouteName_Code);
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, PPdSystemConstant.RouteName_Code);

        UserApply userApply = new UserApply();
        userApply.setSerial(String.valueOf(123));
        userApply.setStatus(CreditStatusEnum.ACCEPTED.name());

        Mockito.when(userApplyWrapMapper.getUserApplyBySerial(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(userApply);
    }

    @Test
    public void convertorToRequest() {

        // Create a sample PPdRepayTrialRequest object
        PPdRepayTrialRequest ppdRepayTrialRequest = new PPdRepayTrialRequest();
        ppdRepayTrialRequest.setOrderNo("1111");
        ppdRepayTrialRequest.setLoanNo("1111");
        ppdRepayTrialRequest.setCreditType("1111");
        ppdRepayTrialRequest.setPeriodNos("3");

        // Call the convertRepayTrialRequest method
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) ppdRepayTrialConvert.convertorToRequest(JSON.toJSONString(ppdRepayTrialRequest));

    }

    @Test
    public void convertToDto() {
        RepayTrialResponse repayTrialResponse = JSON.parseObject("{\"amount\":34501,\"fee\":1772,\"interest\":0,\"lateFee\":0,\"prepaymentFee\":0,\"principal\":32729,\"remark\":\"含本金327.29元，手续费17.72元，罚息&滞纳金0.00元\",\"result\":\"S\",\"serial\":\"14f616b5-02bf-49a8-ad7d-e16c8c1b0562\",\"thirdOrderNo\":\"123456789555666\",\"userId\":\"2211327134266081285555112144\",\"warrantyFee\":0}",RepayTrialResponse.class);

        PPdRepayTrialResponse result = (PPdRepayTrialResponse) ppdRepayTrialConvert.convertToDto(repayTrialResponse);
    }
}