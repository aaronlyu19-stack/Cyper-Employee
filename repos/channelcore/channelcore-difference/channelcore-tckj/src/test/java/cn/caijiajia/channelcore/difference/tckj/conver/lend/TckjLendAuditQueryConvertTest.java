package cn.caijiajia.channelcore.difference.tckj.conver.lend;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendQueryRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 16:26
 */
public class TckjLendAuditQueryConvertTest {

    @InjectMocks
    private TckjLendAuditQueryConvert tckjLendAuditQueryConvert;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.TCKJ.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.TCKJ.getChannel());
    }

    @Test
    public void convertorToRequest() {
        TckjLendQueryRequest tckjLendQueryRequest = TckjLendQueryRequest.builder()
                .orderId(1111L)
                .build();

        Request request = tckjLendAuditQueryConvert.convertorToRequest(JSON.toJSONString(tckjLendQueryRequest));


    }

    @Test
    public void convertToDto() {
    }
}