package cn.caijiajia.channelcore.difference.aqy.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay.AqyRepaySubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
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
 * @date 2023/2/9 15:45
 */
@RunWith(PowerMockRunner.class)
public class AqyRepaySubmitConvertTest {

    @InjectMocks
    private AqyRepaySubmitConvert convertor;
    @Mock
    private ICardBasicService cardBasicService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());
        Mockito.when(cardBasicService.queryByCuidAndChannelAndCardNoAndAssetBank(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(new BindCard());

        AqyRepaySubmitRequest aqyRepaySubmitRequest = JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"thirdOrderNo\": \"2020121233223223\",\n" +
                "\t\"repaymentId\": \"2020121233223223000001\",\n" +
                "\t\"periodNos\": \"1\",\n" +
                "\t\"cardNo\": \"6225885622335526\",\n" +
                "\t\"authCode\": \"dwadwad\"\n" +
                "}",AqyRepaySubmitRequest.class);
        aqyRepaySubmitRequest.setUserMobile("11111");
        aqyRepaySubmitRequest.setUserName("11111");
        aqyRepaySubmitRequest.setIdNumber("11111");

        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) convertor.convertorToRequest(JSON.toJSONString(aqyRepaySubmitRequest));
        System.out.println(JSON.toJSONString(repaySubmitRequest));

        DefaultResponseBody defaultResponseBody = new DefaultResponseBody();
        defaultResponseBody.setResult(RespChannelCoreCode.STATUS_S.getCode());
        Response response = convertor.convertToDto(defaultResponseBody);
        System.out.println(JSON.toJSONString(response));

        //公共异常处理
        response = convertor.exceptionConvert(new ServiceException());
        System.out.println(JSON.toJSONString(response));

        response = convertor.exceptionConvert(new BizException());
        System.out.println(JSON.toJSONString(response));

    }
}