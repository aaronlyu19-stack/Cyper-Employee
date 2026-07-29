package cn.caijiajia.channelcore.difference.tcfq.conver.card;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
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


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqQueryBankConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqQueryBankConvertor tcfqQueryBankConvertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        tcfqQueryBankConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "   \"userId\": \"245132241561415\"\n" +
                "}"));

        QueryBankResponse response = new QueryBankResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        tcfqQueryBankConvertor.convertToDto(response);

        //公共异常处理
        tcfqQueryBankConvertor.exceptionConvert(new ServiceException());
        tcfqQueryBankConvertor.exceptionConvert(new BizException());

    }
}