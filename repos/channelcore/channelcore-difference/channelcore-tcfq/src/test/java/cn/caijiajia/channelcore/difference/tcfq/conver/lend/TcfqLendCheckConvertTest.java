package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendCheckResponse;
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

public class TcfqLendCheckConvertTest extends PowerMockBaseTest {
    @InjectMocks
    private TcfqLendCheckConvert tcfqLendCheckConvert;

    @Mock
    private IUserService userServiceImpl;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(userServiceImpl,"queryByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        tcfqLendCheckConvert.convertorToRequest(JSONObject.parseObject("{\"userId\":\"22051116302234888779\"}"));
        LendCheckResponse response = new LendCheckResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        tcfqLendCheckConvert.convertToDto(response);
        //公共异常处理
        tcfqLendCheckConvert.exceptionConvert(new ServiceException());
        tcfqLendCheckConvert.exceptionConvert(new BizException());

    }


}
