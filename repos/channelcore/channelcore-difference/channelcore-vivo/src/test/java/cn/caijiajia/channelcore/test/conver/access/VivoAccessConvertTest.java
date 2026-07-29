package cn.caijiajia.channelcore.test.conver.access;

import cn.caijiajia.channelcore.difference.vivo.conver.access.VivoAccessConvert;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class VivoAccessConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoAccessConvert vivoAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        vivoAccessConvert.convertorToRequest(JSONObject.parseObject("{\"openId\":\"1001009781362141777469447\",\"mobile\":\"114c95dd8f32210b6a08138c1d0fb51a\",\"idNo\":\"6c56bb0c5e2c1b3d690dbe250567c196\"} "));
        vivoAccessConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isAllowed\\\":1,\\\"reason\\\":\\\"成功\\\"},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 134412\"}"
                , DefaultResponseBody.class));

    }


}
