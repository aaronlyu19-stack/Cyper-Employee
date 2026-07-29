package cn.caijiajia.channelcore.difference.jingdong.handle;

import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.access.IAccessService;
import cn.caijiajia.channelcore.service.common.access.impl.LocalWhiteListAccessServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.personas.common.resp.UserHashResp;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2024/9/11 16:12
 */
public class JingdongAccessHandlerServiceTest {

    @InjectMocks
    private JingdongAccessHandlerService handlerService;

    @Mock
    private IAccessLogService accessLogService;

    @Spy
    private LocalWhiteListAccessServiceImpl localWhiteListAccessService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private CustomerCenterGrayService customerCenterGrayService;

    @Spy
    private RedisClient redisClientService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        List<IAccessService> accessServices = Lists.newArrayList();
        accessServices.add(localWhiteListAccessService);

        ReflectionTestUtils.setField(handlerService, "accessServices", accessServices);
        ReflectionTestUtils.setField(localWhiteListAccessService, "configsUtil", configsUtil);


        handlerService.afterPropertiesSet();

    }

    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, JingdongSystemConstant.RouteName_Code);

        Mockito.when(accessLogService.judgeRejectAccessRepeat(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        Mockito.when(customerCenterGrayService.getUserHashByMd5(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    UserHashResp userHashResp = new UserHashResp();
                    return userHashResp;
                });

        handlerService.handle(buildRequest());
    }

    private AccessExtendRequest buildRequest() {
        AccessExtendRequest build = new AccessExtendRequest();
        JSONObject extInfo = new JSONObject();
        extInfo.put("key", "value");
        build.setExtJsonObject(extInfo);
        build.setUserId("testUserId");
        build.setProductId("testProductId");
        build.setMd5Type(Md5TypeEnum.MD5_TYPE_MOBILE);
        build.setMd5("md5");
        build.setIdNoMd5("md5");
        build.setProductId("productId");
        build.setMobileMd5("MobileMd5");
        return build;
    }
}