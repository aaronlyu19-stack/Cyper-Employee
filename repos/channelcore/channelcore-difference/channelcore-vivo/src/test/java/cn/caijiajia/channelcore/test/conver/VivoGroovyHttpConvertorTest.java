package cn.caijiajia.channelcore.test.conver;

import cn.caijiajia.channelcore.difference.vivo.conver.access.VivoAccessConvert;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoOutDTO;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.DateUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

public class VivoGroovyHttpConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private VivoAccessConvert vivoAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        vivoAccessConvert.exceptionConvert(new ServiceException());
        vivoAccessConvert.exceptionConvert(new BizException());
        vivoAccessConvert.exceptionConvert(new TerminationException(VivoOutDTO.builder()
                .respCode(RespVivoSysCode.ERROR_400.getCode())
                .errorMsg("error").respDateTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT))
                .encryptType("AES")
                .build()));
    }


}
