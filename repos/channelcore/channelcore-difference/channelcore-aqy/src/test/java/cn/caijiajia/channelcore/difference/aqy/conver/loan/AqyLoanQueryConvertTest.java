package cn.caijiajia.channelcore.difference.aqy.conver.loan;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan.AqyLoanQueryRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan.AqyLoanQueryResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2023/2/9 15:45
 */
@RunWith(PowerMockRunner.class)
public class AqyLoanQueryConvertTest {

    @InjectMocks
    private AqyLoanQueryConvert convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        AqyLoanQueryRequest aqyLoanQueryRequest = (AqyLoanQueryRequest) convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"2020121233223223\"\n" +
                "}"));
        System.out.println(JSON.toJSONString(aqyLoanQueryRequest));


        AqyLoanQueryResponse aqyLoanQueryResponse = new AqyLoanQueryResponse();
        Response response = convertor.convertToDto(aqyLoanQueryResponse);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}