package cn.caijiajia.channelcore.difference.aqy.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @author wuxiaoxing
 * @date 2023/2/9 15:44
 */
@RunWith(PowerMockRunner.class)
public class AqyLendCheckConvertTest {

    @InjectMocks
    private AqyLendCheckConvert aqyLendCheckConvert;

    @Mock
    private IUserService userServiceImpl;

    @Test
    public void test() {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.AQY.getChannel());
        Mockito.when(userServiceImpl.queryByCuidAndChannel(Mockito.anyString(),Mockito.anyString())).thenAnswer(invocationOnMock -> {
            String result="{\"channel\":\"AQY\",\"createdAt\":1676445585000,\"cuid\":\"2211327134266081285555112144\",\"id\":4699,\"md5\":\"0ba11474e42deefd98a8501707831a5a\",\"mobile\":\"15879595017\",\"name\":\"廉佳毅\",\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updatedAt\":1676445585000}";
            return JSON.parseObject(result,UserInfo.class);
        });
        Request request = aqyLendCheckConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"22051116302234888779\"}"));
        System.out.println(JSON.toJSONString(request));

        LendCheckResponse lendCheckResponse = JSON.parseObject("{\"availableAmount\":10000000,\"canLendLimit\":5000000,\"canLoan\":true,\"maxAmount\":5000000,\"minAmount\":50000,\"periods\":[3,6,12],\"reasonCode\":\"200\",\"reasonMsg\":\"成功\",\"result\":\"S\",\"totalAmount\":10000000}",LendCheckResponse.class);
        Response response = aqyLendCheckConvert.convertToDto(lendCheckResponse);
        System.out.println(JSON.toJSONString(response));

        response = aqyLendCheckConvert.exceptionConvert(new Throwable());
        System.out.println(JSON.toJSONString(response));

    }
}