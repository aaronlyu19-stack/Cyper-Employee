package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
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
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditAssetResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditAssetResultRabbitMqHandler handler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Test
    public void test() throws Exception {
        CreditAssetResultRabbitMqRequest request = JSONObject.parseObject("{\"result\":\"DENIED\",\"uid\":\"b47103f2-ebfb-4e80-b230-43c17be7ba95\",\"lawId\":\"a4ece498-a95e-421c-ad74-b83c4ce15fd5\",\"auditResultDetail\":[{\"limit\":0,\"assetType\":\"HEAVY_ASSET\",\"status\":\"DENIED\"}],\"channel\":\"SKZX\",\"mq_request_id\":\"96cd9a49-3a4c-42ef-a8b3-c7f8405743cd\"}",
                CreditAssetResultRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("SKZX");
        when(configsUtil, "fetchChannelConfig", any()).thenReturn(channelConfig);
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}