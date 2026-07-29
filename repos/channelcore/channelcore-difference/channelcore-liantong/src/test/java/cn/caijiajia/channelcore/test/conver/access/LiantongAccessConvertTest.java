package cn.caijiajia.channelcore.test.conver.access;

import cn.caijiajia.channelcore.difference.liantong.conver.access.LiantongAccessConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class LiantongAccessConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongAccessConvert liantongAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(LiantongInDTO.builder().build());
        liantongAccessConvert.convertorToRequest(JSONObject.parseObject("{\"certNo\":\"4412***16\",\"crtId\":\"35\",\"mobile\":\"1318***10\",\"name\":\"谢润昌\",\"type\":\"0\"} "));
        liantongAccessConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isAllowed\\\":1,\\\"reason\\\":\\\"成功\\\"},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 134412\"}"
                , DefaultResponseBody.class));

    }


}
