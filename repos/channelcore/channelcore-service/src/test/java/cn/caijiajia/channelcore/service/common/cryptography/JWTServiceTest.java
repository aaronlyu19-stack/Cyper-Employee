package cn.caijiajia.channelcore.service.common.cryptography;

import cn.caijiajia.channelcore.entity.config.ContractAuthConfig;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.channelcore.utils.AESUtil;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * JWTService Tester.
 *
 * @author <Authors name>
 * @version 1.0
 * @since <pre>9月 24, 2024</pre>
 */
@Ignore
public class JWTServiceTest extends PowerMockBaseTest {

    @InjectMocks
    private JWTService jwtService;
    @Mock
    private Configs configs;

    @Test
    public void testGenerateToken() throws Exception {
        String channel = "aqy";
        Map<String, ContractAuthConfig> contractAuthConfigMap = new HashMap<>();
        final ContractAuthConfig contractAuthConfig = new ContractAuthConfig();
        contractAuthConfig.setSecret(AESUtil.generateAesKey(16));
        contractAuthConfig.setExpireInterval(5);
        contractAuthConfigMap.put(channel, contractAuthConfig);
        Mockito.when(configs.getContractAuthConfig()).thenReturn(contractAuthConfigMap);

        String uid = "ww12111111";
        String bucketName = "bucketName/sit/wwww";
        String filePath = "dwadwadwa/dwadwada.pdf";
        Map<String, Object> bizData = Maps.newHashMap();
        bizData.put("uid", uid);
        bizData.put("bucketName", bucketName);
        bizData.put("filePath", filePath);
        final String token = jwtService.generateToken(channel, bizData);

        final Map<String, Object> data = jwtService.verifyToken(channel, token);

        for (Map.Entry<String, Object> entry : bizData.entrySet()) {
            final String key = entry.getKey();
            Assert.assertEquals(data.get(key), entry.getValue());
        }

    }

} 
