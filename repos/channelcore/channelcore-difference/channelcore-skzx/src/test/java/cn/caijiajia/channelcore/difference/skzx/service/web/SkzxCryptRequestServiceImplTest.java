package cn.caijiajia.channelcore.difference.skzx.service.web;

import cn.caijiajia.channelcore.difference.skzx.PowerMockBaseTest;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.CompanyInfoSync;
import cn.caijiajia.channelcore.difference.skzx.entity.vo.UserInfoSync;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxCreditSyncService;
import cn.caijiajia.channelcore.entity.webvo.RequestWrapper;
import cn.caijiajia.channelcore.entity.webvo.ResponseWrapper;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2022/12/29.
 */
public class SkzxCryptRequestServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private SkzxCryptRequestServiceImpl service;
    @Mock
    private Map<String, String> systemGroup;
    @Mock
    private String systemPrivateKey;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private SkzxResponseService skzxResponseService;

    @Test
    public void test() throws Exception {

        when(systemGroup,"containsKey",any()).thenReturn(true);

        service.channel();
//        service.decrypt(new RequestWrapper());
//        service.decrypt("");
        service.serviceId();
//        service.encrypt("");
//        service.encrypt(new ResponseWrapper());
        service.setGrouplingValue();
//        service.notificationDecrypt("a","b");
//        service.notificationEncrypt("a",new RequestWrapper());
    }
}