package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayTrialResponse;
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
public class AqyRepayTrialConvertTest {

    @InjectMocks
    private AqyRepayTrialConvert convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        RepayTrialRequest repayTrialRequest = (RepayTrialRequest) convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"245132241561415\",\n" +
                "\t\"periodNos\": \"1\"\n" +
                "}"));
        System.out.println(JSON.toJSONString(repayTrialRequest));

        RepayTrialResponse repayTrialResponse = JSON.parseObject("{\"amount\":34501,\"fee\":1772,\"interest\":0,\"lateFee\":0,\"prepaymentFee\":0,\"principal\":32729,\"remark\":\"含本金327.29元，手续费17.72元，罚息&滞纳金0.00元\",\"result\":\"S\",\"serial\":\"14f616b5-02bf-49a8-ad7d-e16c8c1b0562\",\"thirdOrderNo\":\"123456789555666\",\"userId\":\"2211327134266081285555112144\",\"warrantyFee\":0}",RepayTrialResponse.class);
        Response response = convertor.convertToDto(repayTrialResponse);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}