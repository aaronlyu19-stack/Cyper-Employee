package cn.caijiajia.channelcore.test.conver.access;

import cn.caijiajia.channelcore.difference.zhongan.conver.access.ZhonganAccessConvert;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.access.ZhonganAccessRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class ZhonganAccessConvertTest  extends PowerMockBaseTest {

    @InjectMocks
    private ZhonganAccessConvert zhonganAccessConvert;

    @Mock
    private ILendBasicService lendBasicService;

    @Test
    public void convertorToRequest() {
        HttpReqContextLocal.creation();
        zhonganAccessConvert.convertorToRequest(JSONObject.parseObject("{\"apiName\":\"queryWhetherAllowCredit\",\"channelNo\":\"DL-ZAXD001\",\"reqDate\":\"2022-05-26 16:43:30\",\"phone\":\"c458ca2aeb62e5945d7550bb7d971b3f\",\"name\":\"李建容\",\"reqNo\":\"3b8e1f9d-9661-490e-8adc-7f1d6418c3fa\",\"certiNo\":\"2027faa3fe9c61cb68a0fdf2c9b497cb\",\"thirdUserNo\":\"DLJD_DL-ZAXD001_210765098\"}"));
    }

    @Test
    public void convertToDto() {
        HttpReqContextLocal.creation();
        ZhonganAccessRequest zhonganAccessRequest = new ZhonganAccessRequest();
        HttpReqContextLocal.getArgs().put("zhonganAccessRequest",zhonganAccessRequest);
        DefaultResponseBody defaultResponseBody=new DefaultResponseBody();
        zhonganAccessConvert.convertToDto(defaultResponseBody);
    }

    @Test
    public void exceptionConvert() {
        zhonganAccessConvert.exceptionConvert(new Exception());
    }
}