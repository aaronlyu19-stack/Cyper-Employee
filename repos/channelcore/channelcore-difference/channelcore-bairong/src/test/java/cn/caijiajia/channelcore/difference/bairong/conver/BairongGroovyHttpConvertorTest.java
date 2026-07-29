package cn.caijiajia.channelcore.difference.bairong.conver;

import cn.caijiajia.channelcore.difference.bairong.conver.access.BairongAccessConvert;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongOutDTO;
import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.difference.bairong.PowerMockBaseTest;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

public class BairongGroovyHttpConvertorTest extends PowerMockBaseTest {

    @InjectMocks
    private BairongAccessConvert bairongAccessConvert;
    @Mock
    private ConfigsUtil configsUtil;


    @Test
    public void test() throws Exception {
        HttpReqContextLocal.creation();
        bairongAccessConvert.exceptionConvert(new ServiceException());
        bairongAccessConvert.exceptionConvert(new BizException());
        bairongAccessConvert.exceptionConvert(new TerminationException(BairongOutDTO.builder()
                .code(RespBairongSysCode.ERROR_API.getCode())
                .msg("error")
                .build()));
    }


}
