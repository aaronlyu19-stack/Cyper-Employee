package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.service.bo.common.CommonGrayConfig;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.personas.common.req.ContactSaveForm;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/8/8 14:29
 */
@Ignore
public class RepushAcessMobileJobTest {

    @InjectMocks
    private RepushAcessMobileJob repushAcessMobileJob;
    @Spy
    private ConfigsUtil configsUtil;
    @Mock
    private Configs configs;
    @Mock
    private PersonasFeignClient personasFeignClient;
    @Mock
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    @Before
    public void init(){
        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(configsUtil,"configs",configs);

        Mockito.when(configs.getCommonGrayConfig())
                .thenAnswer(invocationOnMock -> {
                    List<CommonGrayConfig> commonGrayConfigList = Lists.newArrayList();
                    CommonGrayConfig commonGrayConfig = new CommonGrayConfig();
                    commonGrayConfig.setGrayConfigLog(true);
                    commonGrayConfig.setGraySwitch(true);
                    commonGrayConfig.setGrayConfigName(CommonGraySwitch.CONTACT_SAVE_BATCH_V2.name().toLowerCase());
                    commonGrayConfigList.add(commonGrayConfig);
                    return  commonGrayConfigList;
                }).thenAnswer(invocationOnMock -> {
                    List<CommonGrayConfig> commonGrayConfigList = Lists.newArrayList();
                    CommonGrayConfig commonGrayConfig = new CommonGrayConfig();
                    commonGrayConfig.setGrayConfigLog(true);
                    commonGrayConfig.setGraySwitch(false);
                    commonGrayConfig.setGrayConfigName(CommonGraySwitch.CONTACT_SAVE_BATCH_V2.name().toLowerCase());
                    commonGrayConfigList.add(commonGrayConfig);
                    return  commonGrayConfigList;
                });
    }

    @Test
    public void contactSaveBatch() {
        List<ContactSaveForm> contactSaveForms = JSON.parseArray("[{\"list\":[{\"createdAt\":1723028519000,\"extendInfo\":\"{\\\"channel\\\":\\\"SKZX\\\"}\",\"phone\":\"137***79\",\"phoneType\":\"PHONE_TYPE_COMPARE_PHONE\",\"userRelation\":\"USER_RELATION_SELF\"}],\"sourceScene\":\"SOURCE_SCENE_14\",\"sourceSystem\":\"channelcore\",\"uid\":\"3a58c88e-de07-45fc-93fb-8690192b8efb\"},{\"list\":[{\"createdAt\":1723028519000,\"extendInfo\":\"{\\\"channel\\\":\\\"SKZX\\\"}\",\"phone\":\"150***73\",\"phoneType\":\"PHONE_TYPE_COMPARE_PHONE\",\"userRelation\":\"USER_RELATION_SELF\"}],\"sourceScene\":\"SOURCE_SCENE_14\",\"sourceSystem\":\"channelcore\",\"uid\":\"202c621b-d695-4480-9ad8-ba0b9b8d32a7\"}]",ContactSaveForm.class);
        repushAcessMobileJob.contactSaveBatch(contactSaveForms);

        repushAcessMobileJob.contactSaveBatch(contactSaveForms);
    }
}