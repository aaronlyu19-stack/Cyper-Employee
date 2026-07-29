package cn.caijiajia.channelcore.difference.fql.service.web;

import cn.caijiajia.channelcore.difference.fql.PowerMockBaseTest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.defaults.impl.DefaultCryptServiceImpl;
import lombok.SneakyThrows;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PowerMockIgnore;

import java.util.Map;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2023/2/10.
 */
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class FqlCryptRequestServiceImplTest extends PowerMockBaseTest {

    @InjectMocks
    private FqlCryptRequestServiceImpl service;
    @Mock
    private Map<String, String> systemGroup;

    String fqlPublicKey = "046f7e8c60b0473b69814f4885a3b2d2";

    @SneakyThrows
    @Test
    public void decrypt() {
        HttpReqContextLocal.creation();
        service.serviceId();
        String channel = service.channel();
        service.setGrouplingValue();
        when(systemGroup,"containsKey",channel).thenReturn(true);
        when(systemGroup,"get",channel).thenReturn(fqlPublicKey);

        String requestBody = "{\"partner_id\":\"PAI202302270000001\",\"method\":\"contract.query.list\",\"sign\":\"def5ad6c32b83a92cabb32a52ece4348\",\"params\":\"Z2f5On5TdCkPFBgTUs9xojYhjlkpuX7HGVbLKJ6iKpdORoI2qNg4WYOuu7GQoXHDHQdx/AGnfdZKx734QqoeMw==\",\"timestamp\":\"1680591894647\"}";

        String decrypt = service.decrypt(requestBody);
        System.out.println(decrypt);

    }

    @Test
    public void notificationEncrypt() {
    }
}

