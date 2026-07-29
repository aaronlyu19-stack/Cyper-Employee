package cn.caijiajia.channelcore.difference.ppd.conver;

import cn.caijiajia.channelcore.difference.ppd.conver.access.PPdAccessConvert;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.ppd.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class PPdGroovyHttpConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private PPdAccessConvert ppdAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        ppdAccessConvert.exceptionConvert(new ServiceException());
        ppdAccessConvert.exceptionConvert(new BizException());
        ppdAccessConvert.exceptionConvert(new TerminationException(PPdOutDTO.builder()
                .code(RespPPdSysCode.ERROR_400.getCode())
                .msg("error")
                .build()));
    }


}
