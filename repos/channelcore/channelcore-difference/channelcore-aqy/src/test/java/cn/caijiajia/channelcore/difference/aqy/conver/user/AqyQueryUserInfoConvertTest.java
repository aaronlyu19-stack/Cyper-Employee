package cn.caijiajia.channelcore.difference.aqy.conver.user;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.userinfo.QueryUserInfoResponse;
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
 * 查询用户参数转换
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
@Ignore
public class AqyQueryUserInfoConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private AqyQueryUserInfoConvert convertor;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "    \"userId\": \"221132713426608128555511212\",\n" +
                "    \"applyNo\": \"FF65fd61-b644-BcfE-16BB-6CE8B30e622f\"\n" +
                "}"));

        QueryUserInfoResponse response = new QueryUserInfoResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setCreditResponse(new QueryCreditResponse());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());
    }

}