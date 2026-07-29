package cn.caijiajia.channelcore.test.service.access;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.SensitiveCusMobWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutorServiceImpl;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

@Ignore
public class AccessExecutorServiceImplTest  extends PowerMockBaseTest {

    @InjectMocks
    private AccessExecutorServiceImpl accessExecutorService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private RedisClient redisClientService;
    @Mock
    @Resource(name = "threadPoolTaskExecutorForApply")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Mock
    private DefaultStringRedisTemplate redisTemp=new DefaultStringRedisTemplate() ;
    @Mock
    private ValueOperations valueOperations=null;
    @Mock
    private Configs configs;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Mock
    private SensitiveCusMobWrapMapper sensitiveCusMobWrapMapper;

    @Before
    public void init(){

        JSONObject channelParam=new JSONObject();
        String accessType="MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));

        try {
            when(configsUtil,"getChannelParam",any()).thenReturn(channelParam);

            when(redisClientService,"getRedisOps").thenReturn(redisTemp);

//            when(redisTemp,"opsForValue").thenReturn(valueOperations);
//            when(valueOperations,"get",any()).thenReturn("121");
        } catch (Exception e) {
            e.printStackTrace();
        }

        Mockito.when(configsUtil.fetchChannelConfigGray(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();

                    channelConfig.setChannel("111");

                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);

                    AccessConfig accessConfig = new AccessConfig();
                    List<String> accessTypeList = Lists.newArrayList();
                    accessTypeList.add("AUDIT_CORE");
                    accessConfig.setAccessTypeList(accessTypeList);
                    channelConfig.setAccessConfig(accessConfig);
                    return channelConfig;
                });

        Mockito.when(configs.getChannelcoreChannelLightAccess())
                .thenAnswer(invocationOnMock -> {
                    Map<String, List<String>> channelcoreChannelLightAccess = new HashMap<>();
                    return channelcoreChannelLightAccess;
                });
    }

    @Test
    public void accessRoute() {
        AccessInBo accessInBo= AccessInBo.builder()
                .channel("PPD")
                .idNoMd5("1234567890abcdef1234567890abcdef")
                .build();

        accessExecutorService.accessRoute(accessInBo);
    }

    @Test
    public void accessRouteSensitiveCusMob() {

        Mockito.when(configsUtil.checkSensitive()).thenReturn(true);

        Mockito.when(sensitiveCusMobWrapMapper.queryByMobMd5(Mockito.any()))
                .thenReturn(new SensitiveCusMob());

        AccessInBo accessInBo= AccessInBo.builder()
                .channel("PPD")
                .idNoMd5("1234567890abcdef1234567890abcdef")
                .mobileMd5("123456")
                .build();

        accessExecutorService.accessRoute(accessInBo);
    }

    @Test
    public void afterPropertiesSet() {
    }
}