package cn.caijiajia.channelcore.difference.tcfq.conver.repay;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.tcfq.conver.card.TcfqQueryCardConvertor;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

import static org.junit.Assert.*;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqRepaySubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqRepaySubmitConvert convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"2020121233223223\",\n" +
                "\t\"repaymentId\": \"2020121233223223000001\",\n" +
                "\t\"periodNos\": \"1\",\n" +
                "\t\"cardNo\": \"6225885622335526\",\n" +
                "\t\"authCode\": \"dwadwad\"\n" +
                "}"));

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}