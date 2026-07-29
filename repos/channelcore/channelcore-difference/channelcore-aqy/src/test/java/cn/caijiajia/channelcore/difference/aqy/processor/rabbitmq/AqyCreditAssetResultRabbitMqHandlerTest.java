package cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

/**
 * <pre>
 * 授信资方审核结果通知
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class AqyCreditAssetResultRabbitMqHandlerTest {

    @InjectMocks
    private AqyCreditAssetResultRabbitMqHandler handler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.AQY.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.AQY.getChannel());

        CreditAssetResultRabbitMqRequest request = JSONObject.parseObject("{\"result\":\"DENIED\",\"uid\":\"b71b9dd5-a5d3-4861-a0f6-d957f9e21288\",\"lawId\":\"b286c5b4-0fed-4052-b82d-2b2c2aebf872\",\"auditResultDetail\":[{\"limit\":0,\"assetType\":\"HEAVY_ASSET\",\"status\":\"DENIED\"}],\"channel\":\"AQY\",\"mq_request_id\":\"bdb2adbd-a3f1-44da-8139-81118b7408dd\"}",
                CreditAssetResultRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();

        Mockito.when(configsUtil.fetchChannelConfig(Mockito.anyString(),Mockito.anyString(),Mockito.any()))
                .thenReturn(channelConfig);

        channelConfig.setChannel("AQY");
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}