package cn.caijiajia.channelcore.difference.didi.conver.access;

import cn.caijiajia.channelcore.difference.didi.entity.webvo.access.DidiAccessRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.Configs;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import cn.caijiajia.channelcore.PowerMockBaseTest;

import javax.json.JsonObject;

public class DidiAccessConvertTest extends PowerMockBaseTest {
    @InjectMocks
    DidiAccessConvert didiAccessConvert;
    @Mock
    private Configs configs;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        JSONObject jsonObject=new JSONObject();
        jsonObject.put("123",123);
        didiAccessConvert.convertorToRequest(jsonObject);
    }

    @Test
    public void convertToDto() {
        Object defaultResponseBody=new DefaultResponseBody();
        didiAccessConvert.convertToDto(defaultResponseBody);
    }
}