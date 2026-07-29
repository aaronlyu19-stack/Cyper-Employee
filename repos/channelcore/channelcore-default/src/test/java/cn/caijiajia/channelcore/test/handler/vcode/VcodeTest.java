package cn.caijiajia.channelcore.test.handler.vcode;

import cn.caijiajia.channelcore.difference.defaults.handle.vcode.VcodeHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.VcodeRequest;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:39
 */
@Ignore
public class VcodeTest extends PowerMockBaseTest {
    @InjectMocks
    private VcodeHandlerService vcodeHandlerService;

    @Mock
    private IVcodeService iVcodeService;
    @Test
    public void handle() throws Exception {
        when(iVcodeService, "sendCode" ,any(),any(),any()).thenReturn(new String());
        when(iVcodeService, "verifyCode" ,any(),any(),any()).thenReturn(true);
        vcodeHandlerService.handle(VcodeRequest.builder().type("BIND_DEBIT").build());
    }
}

