package cn.caijiajia.channelcore.difference.aqy.conver.access;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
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
public class AqyAccessConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyAccessConvertor aqyAccessConvertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        Request request = aqyAccessConvertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"mobileNo\": \"F77F564DF15C72624DDD3ABFE440893F\",\n" +
                "\t\"userName\": \"任建政\",\n" +
                "\t\"userId\": \"221132713426608128555511212\",\n" +
                "\t\"idNo\": \"34C49ABEF829CDA5D35A5746E5E21304\"\n" +
                "}"));

        Response response = aqyAccessConvertor.convertToDto(DefaultResponseBody.builder().build());

        //公共异常处理
        Response response1 = aqyAccessConvertor.exceptionConvert(new ServiceException());
        Response response2 = aqyAccessConvertor.exceptionConvert(new BizException());

    }
}