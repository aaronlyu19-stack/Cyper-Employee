package cn.caijiajia.channelcore.difference.aqy.processor.rabbitmq;

import cn.caijiajia.channelcore.difference.aqy.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;

/**
 * <pre>
 * 授信结果推送处理器
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class AqyCreditResultRabbitMqHandlerTest {

    @InjectMocks
    private AqyCreditResultRabbitMqHandler handler;

    @Test
    public void test() throws Exception {
        CreditResultRabbitMqRequest request = JSONObject.parseObject("{\"result\":\"DD\",\"uid\":\"695036d7-6bb4-41b7-a392-d1f3a001c763\",\"lawId\":\"ab0e9fba-0b69-4f88-bfda-79b301ab4b97\",\"openAccountCash\":\"FAIL\",\"serial\":\"89db3a4b-0696-426b-b4b4-b01582a24694\",\"fromApp\":\"TCKJ\",\"channel\":\"TCKJ\"}",
                CreditResultRabbitMqRequest.class);
        final ChannelConfig channelConfig = new ChannelConfig();
        channelConfig.setChannel("TCKJ");
        handler.verifyParameter(request);
        handler.handle(request);
        handler.convertToDo(request);
        handler.convertToDto(request);
    }
}