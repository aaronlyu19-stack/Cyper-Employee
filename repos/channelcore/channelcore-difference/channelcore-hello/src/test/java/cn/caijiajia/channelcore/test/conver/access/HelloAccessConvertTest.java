package cn.caijiajia.channelcore.test.conver.access;

import cn.caijiajia.channelcore.difference.hello.conver.access.HelloAccessConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloInDTO;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class HelloAccessConvertTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloAccessConvert helloAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshRequest(HelloInDTO.builder().build());
        helloAccessConvert.convertorToRequest(JSONObject.parseObject("{\"mobileNo\": \"D41D8CD98F00B204E9800998ECF8427E\", \"name\": \"\\u9c81\\u96c5\\u6657\", \"openId\": \"60019\"}  "));
        //公共异常处理
        helloAccessConvert.exceptionConvert(new ServiceException());
        helloAccessConvert.exceptionConvert(new BizException());
    }


}
