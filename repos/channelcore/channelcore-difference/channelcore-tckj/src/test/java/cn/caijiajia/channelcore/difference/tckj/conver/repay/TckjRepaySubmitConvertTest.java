package cn.caijiajia.channelcore.difference.tckj.conver.repay;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay.TckjRepaySubmitRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 17:12
 */
public class TckjRepaySubmitConvertTest {

    @InjectMocks
    private TckjRepaySubmitConvert tckjRepaySubmitConvert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {

        TckjRepaySubmitRequest mockRequest = new TckjRepaySubmitRequest();
        mockRequest.setType(2);
        mockRequest.setOrderId(1111L);
        mockRequest.setRepayNo(1111L);
        mockRequest.setAmount(10000);
        mockRequest.setBankCard("111111");
        mockRequest.setTerm(-1);

        // Invoke the method under test
        Request result = tckjRepaySubmitConvert.convertorToRequest(JSON.toJSONString(mockRequest));

    }

    @Test
    public void convertToDto() {
    }

    @Test
    public void exceptionConvert() {
        ServiceException se = new ServiceException("error message", "errorCode");
        Response response = tckjRepaySubmitConvert.exceptionConvert(se);
    }
}