package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.compress.utils.Lists;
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
public class TcfqLendTrialConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqLendTrialConvert convertor;
    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private ICreditQueryService creditQueryService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME,SystemChannel.TCFQ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY,SystemChannel.TCFQ.getChannel());
        when(userInfoLocalService,"getUserByCuidAndChannel",any(),any()).thenReturn(new UserInfo());
        when(creditQueryService,"creditQuery",any(),any()).thenReturn(new QueryCreditResponse());
        convertor.convertorToRequest(JSONObject.parseObject("{\n" +
                "\t\"userId\": \"111123222222\",\n" +
                "\t\"requestNo\": \"123456789\",\n" +
                "\t\"productId\": \"2333232\",\n" +
                "\t\"amount\": 100000,\n" +
                "\t\"stage\": 3,\n" +
                "\t\"termUnit\": 2\n" +
                "}"));

        LendTrialResponse response = new LendTrialResponse();
        response.setResult(RespChannelCoreCode.STATUS_S.getCode());
        response.setRepayPlans(Lists.newArrayList());
        HttpReqContextLocal.get().getArguments().put("serviceData",new LendTrialResp());
        convertor.convertToDto(response);

        //公共异常处理
        convertor.exceptionConvert(new ServiceException());
        convertor.exceptionConvert(new BizException());

    }

}