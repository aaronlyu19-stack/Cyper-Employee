package cn.caijiajia.channelcore.difference.aqy.conver.contract;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.SceneAgreeResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class AqySceneAgreeConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private AqySceneAgreeConvertor convertor;
    @Mock
    private IUserService userService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.AQY.getChannel());
        when(userService,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"thirdOrderNo\": \"dwadwa\",\n" +
                "\t\"scene\": 1,\n" +
                "\t\"userId\": \"dw1111111\"\n" +
                "}"));

        SceneAgreeResponse response = new SceneAgreeResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}