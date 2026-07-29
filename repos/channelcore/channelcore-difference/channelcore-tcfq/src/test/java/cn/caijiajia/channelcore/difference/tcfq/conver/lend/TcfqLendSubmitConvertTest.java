package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqLendSubmitConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqLendSubmitConvert convertor;
    @Mock
    private IBindCardService bindCardServiceImpl;
    @Mock
    private IUserService userServiceImpl;

    @Test
    public void lendSubmit() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(userServiceImpl,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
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

        DefaultResponseBody response = new DefaultResponseBody();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}