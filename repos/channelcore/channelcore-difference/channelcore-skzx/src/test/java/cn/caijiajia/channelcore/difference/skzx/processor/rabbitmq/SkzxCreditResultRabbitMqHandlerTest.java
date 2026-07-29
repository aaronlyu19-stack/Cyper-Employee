package cn.caijiajia.channelcore.difference.skzx.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCreditResultRabbitMqHandlerTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCreditResultRabbitMqHandler handler;

    @Test
    public void test() throws Exception {
        CreditResultRabbitMqRequest request = JSONObject.parseObject("{\"result\":\"DENIED\",\"uid\":\"b47103f2-ebfb-4e80-b230-43c17be7ba95\",\"lawId\":\"a4ece498-a95e-421c-ad74-b83c4ce15fd5\",\"auditResultDetail\":[{\"limit\":0,\"assetType\":\"HEAVY_ASSET\",\"status\":\"DENIED\"}],\"channel\":\"SKZX\",\"mq_request_id\":\"96cd9a49-3a4c-42ef-a8b3-c7f8405743cd\"}",
                CreditResultRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("SKZX");
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }

}