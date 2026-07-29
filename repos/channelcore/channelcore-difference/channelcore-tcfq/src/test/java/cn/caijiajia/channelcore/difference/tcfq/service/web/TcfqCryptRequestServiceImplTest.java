package cn.caijiajia.channelcore.difference.tcfq.service.web;

import cn.caijiajia.channelcore.difference.tcfq.PowerMockBaseTest;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.service.defaults.ICryptService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/1.
 */
public class TcfqCryptRequestServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private TcfqCryptRequestServiceImpl service;
    @Mock
    private ICryptService cryptService;

    @Test
    public void test() throws Exception {
        when(cryptService,"decrypt",any(),any()).thenReturn(new RequestWrapper());
        when(cryptService,"notificationEncrypt",any(),any()).thenReturn(new RequestWrapper());
        when(cryptService,"encrypt",any(),any()).thenReturn(new ResponseWrapper());
        when(cryptService,"notificationDecrypt",any(),any()).thenReturn("nnn");

        service.channel();
        service.decrypt(new RequestWrapper());
        service.decrypt("");
        service.serviceId();
        service.encrypt("");
        service.encrypt(new ResponseWrapper());
        service.setGrouplingValue();
        service.notificationDecrypt("a","b");
        service.notificationEncrypt("a",new RequestWrapper());
    }
}