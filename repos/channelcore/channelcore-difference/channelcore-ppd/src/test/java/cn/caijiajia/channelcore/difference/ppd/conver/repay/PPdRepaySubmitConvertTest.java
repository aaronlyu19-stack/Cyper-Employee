package cn.caijiajia.channelcore.difference.ppd.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay.PPdRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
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
 * @date 2023/12/11 10:49
 */
public class PPdRepaySubmitConvertTest {

    @InjectMocks
    private PPdRepaySubmitConvert convert;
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
        PPdRepaySubmitRequest ppdRepaySubmitRequest = new PPdRepaySubmitRequest();
        ppdRepaySubmitRequest.setOrderNo("1111");
        ppdRepaySubmitRequest.setLoanNo("1111");
        ppdRepaySubmitRequest.setCreditType("1111");
        ppdRepaySubmitRequest.setPeriodNos("3");
        ppdRepaySubmitRequest.setBankCard("11111111");
        ppdRepaySubmitRequest.setRepayReturnUrl("3333333");


        RepaySubmitRequest result = (RepaySubmitRequest) convert.convertorToRequest(JSON.toJSONString(ppdRepaySubmitRequest));

    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        // 异常为ServiceException，错误码为ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode()
        ServiceException se1 = new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_BIND.getCode(), "not bind");
        Response response1 = convert.exceptionConvert(se1);

        // 异常为ServiceException，错误码为ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode()
        ServiceException se2 = new ServiceException(ChannelBusinessErrorEnum.CARD_NOT_SIGN.getCode(), "not signed");
        Response response2 = convert.exceptionConvert(se2);

        // 异常为ServiceException，错误码为ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode()
        ServiceException se3 = new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(), "no can repay plan");
        Response response3 = convert.exceptionConvert(se3);

        // 异常为ServiceException，错误码为ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode()
        ServiceException se4 = new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(), "overdure repay off error");
        Response response4 = convert.exceptionConvert(se4);

        // 异常为其他异常
        Throwable throwable = new Throwable("test");
        Response response5 = convert.exceptionConvert(throwable);
    }
}