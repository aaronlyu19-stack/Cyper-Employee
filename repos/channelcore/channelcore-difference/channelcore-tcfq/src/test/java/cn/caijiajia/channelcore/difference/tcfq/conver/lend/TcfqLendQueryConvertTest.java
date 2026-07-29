package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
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
public class TcfqLendQueryConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqLendQueryConvert convertor;
    @Mock
    private ILendBasicService lendBasicServiceImpl;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(lendBasicServiceImpl,"queryExtBySerialAndChannel",any(),any()).thenReturn(new LendOrderExt());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "   \"userId\": \"111123222222\",\n" +
                "   \"thirdOrderNo\": \"2020121233223223\"\n" +
                "\n" +
                "}"));

        LendQueryResponse response = new LendQueryResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        HttpReqContextLocal.get().getArguments().put("serviceData",new OrdersInfo());
        HttpReqContextLocal.get().getArguments().put("serviceDataOrder",new LendOrder());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }
}