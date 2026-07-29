package cn.caijiajia.channelcore.test.conver;

import cn.caijiajia.channelcore.difference.liantong.conver.access.LiantongAccessConvert;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class LiantongGroovyHttpConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private LiantongAccessConvert liantongAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        liantongAccessConvert.exceptionConvert(new ServiceException());
        liantongAccessConvert.exceptionConvert(new BizException());
        liantongAccessConvert.exceptionConvert(new TerminationException(LiantongOutDTO.builder()
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg("error")
                .build()));
    }


}
