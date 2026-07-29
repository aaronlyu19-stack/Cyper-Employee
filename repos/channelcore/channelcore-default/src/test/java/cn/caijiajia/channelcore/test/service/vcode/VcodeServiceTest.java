package cn.caijiajia.channelcore.test.service.vcode;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.VcodeWrapMapper;
import cn.caijiajia.channelcore.integration.http.feign.vcode.VcodeDelegator;
import cn.caijiajia.channelcore.service.common.vcode.impl.VcodeServiceImpl;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

/**
* <p>
* </p>
*
* @author xun.wang
* @since 2020-11-06 12:05:28
*/
@Ignore
public class VcodeServiceTest extends PowerMockBaseTest {
@InjectMocks
private VcodeServiceImpl vcodeServiceImpl;

    @Mock
    private VcodeDelegator vcodeDelegator;
    @Mock
    private VcodeWrapMapper vcodeWrapMapper;
    @Test
    public void sendCode() throws Exception {
//    vcodeServiceImpl.sendCode("",new VcodeTemplateEnum(),"");
    }
    @Test
    public void verifyCode() throws Exception {
    vcodeServiceImpl.verifyCode("","","");
    }
}

