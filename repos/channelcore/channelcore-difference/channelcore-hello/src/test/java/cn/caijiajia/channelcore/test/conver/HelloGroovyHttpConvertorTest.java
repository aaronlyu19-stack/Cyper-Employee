package cn.caijiajia.channelcore.test.conver;

import cn.caijiajia.channelcore.difference.hello.conver.access.HelloAccessConvert;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class HelloGroovyHttpConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private HelloAccessConvert helloAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        helloAccessConvert.exceptionConvert(new ServiceException());
        helloAccessConvert.exceptionConvert(new BizException());
        helloAccessConvert.exceptionConvert(new TerminationException(HelloOutDTO.builder()
                .code(RespHelloSysCode.ERROR_1.getCode())
                .msg("error")
                .build()));
        //公共异常处理
        helloAccessConvert.exceptionConvert(new ServiceException());
        helloAccessConvert.exceptionConvert(new BizException());
    }


}
