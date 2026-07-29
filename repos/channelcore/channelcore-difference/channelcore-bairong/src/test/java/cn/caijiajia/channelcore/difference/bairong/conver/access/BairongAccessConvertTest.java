package cn.caijiajia.channelcore.difference.bairong.conver.access;

import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class BairongAccessConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongAccessConvert bairongAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(BairongInDTO.builder().build());
        bairongAccessConvert.convertorToRequest(JSONObject.parseObject("{\"phoneMD5\":\"ef82a8aae60b533207c9c48d317331b5\",\"cidMD5\":\"4495ff0432c7f20a1b774af4178cfbc5\"} "));
        bairongAccessConvert.convertToDto(JSONObject.parseObject(
                "{\"bizContent\":\"{\\\"data\\\":{\\\"isAllowed\\\":1,\\\"reason\\\":\\\"成功\\\"},\\\"errorMsg\\\":\\\"成功\\\",\\\"resultCode\\\":\\\"000000\\\"}\",\"encryptType\":\"AES\",\"errorMsg\":\"提交成功\",\"respCode\":\"0000\",\"respDateTime\":\"20220322 134412\"}"
                , DefaultResponseBody.class));

    }


}
