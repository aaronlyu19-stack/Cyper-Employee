package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.entity.mqdto.AccountExpireRabbitMqRequest;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2024/10/23 14:34
 */
public class YqgAccountExpireNotifyServiceImplTest {

    @InjectMocks
    private YqgAccountExpireNotifyServiceImpl accountExpireNotifyService;
    @Mock
    private ConfigsUtil configsUtil;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.commonInGray(Mockito.any(),Mockito.any(),Mockito.any()))
                .thenReturn(true);
    }

    @Test
    public void testNotify() {
        String request = "{\"uid\":\"1245da39-e514-4fd4-9e4d-00ed0e1faf54\",\"channel\":\"YQG\",\"expireDate\":1729612800000,\"businessType\":\"API_ASSET_YQG\",\"activatedStatus\":\"INACTIVE\",\"mq_request_id\":\"df27aae6-6d9c-4d9b-a241-8dc3b23e0ed3\"}";
        accountExpireNotifyService.notify(JSON.parseObject(request, AccountExpireRabbitMqRequest.class));
    }
}