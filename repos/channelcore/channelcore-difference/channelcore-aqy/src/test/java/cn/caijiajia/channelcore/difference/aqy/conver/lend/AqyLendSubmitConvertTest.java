package cn.caijiajia.channelcore.difference.aqy.conver.lend;


import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.dict.ApiLendPurposeDictService;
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
public class AqyLendSubmitConvertTest {
    @InjectMocks
    private AqyLendSubmitConvert convertor;
    @Mock
    private IUserService userServiceImpl;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ICardBasicService cardBasicService;
    @Mock
    private ApiLendPurposeDictService apiLendPurposeDictService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        Mockito.when(userServiceImpl.queryByCuidAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(new UserInfo());

        Mockito.when(configsUtil.getChannelParam(Mockito.anyString())).thenAnswer(invocationOnMock -> {
            new JSONObject().put("productId", "1111");
            return new JSONObject();
        });

        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(new BindCard());

        Mockito.when(apiLendPurposeDictService.apiLendPurpose(Mockito.anyString(),Mockito.anyString(),Mockito.anyString()))
                .thenReturn("1");

        LendSubmitRequest lendSubmitRequest = (LendSubmitRequest) convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"2020121233223223\",\n" +
                "\t\"productId\": \"2333232\",\n" +
                "\t\"amount\": 100000,\n" +
                "\t\"stage\": 3,\n" +
                "\t\"termUnit\": 2,\n" +
                "\t\"bankCard\": \"6225887832563325\",\n" +
                "\t\"idNumber\": \"1302883225887832563325\",\n" +
                "\t\"userName\": \"张山\",\n" +
                "\t\"userMobile\": \"15099887266\",\n" +
                "\t\"verifyCode\": \"123456\",\n" +
                "\t\"loanPurpose\": 1\n" +
                "\n" +
                "}"));
        System.out.println(JSON.toJSONString(lendSubmitRequest));

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_P.getCode());

        Response response = convertor.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}