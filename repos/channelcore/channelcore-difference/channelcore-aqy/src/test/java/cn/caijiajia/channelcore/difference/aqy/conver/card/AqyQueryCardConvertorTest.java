package cn.caijiajia.channelcore.difference.aqy.conver.card;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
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
 * 查询银行卡请求参数转换
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
@Ignore
public class AqyQueryCardConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyQueryCardConvertor convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "   \"userId\": \"245132241561415\"\n" +
                "}"));

        QueryCardResponse response = new QueryCardResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}