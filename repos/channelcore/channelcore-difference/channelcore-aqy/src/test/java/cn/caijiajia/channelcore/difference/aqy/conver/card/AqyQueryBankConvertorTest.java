package cn.caijiajia.channelcore.difference.aqy.conver.card;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryBankResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;


/**
 * <pre>
 * 查询银行参数转换
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
@Ignore
public class AqyQueryBankConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyQueryBankConvertor aqyQueryBankConvertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        aqyQueryBankConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "   \"userId\": \"245132241561415\"\n" +
                "}"));

        QueryBankResponse response = new QueryBankResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        aqyQueryBankConvertor.convertToDto(response);

        //公共异常处理
        aqyQueryBankConvertor.exceptionConvert(new ServiceException());
        aqyQueryBankConvertor.exceptionConvert(new BizException());

    }
}