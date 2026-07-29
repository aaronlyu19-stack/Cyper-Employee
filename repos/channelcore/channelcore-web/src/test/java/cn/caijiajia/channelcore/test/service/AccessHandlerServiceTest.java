package cn.caijiajia.channelcore.test.service;

import cn.caijiajia.channelcore.difference.defaults.handle.access.AccessHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.access.impl.AccessExecutorServiceImpl;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;


public class AccessHandlerServiceTest {
    @InjectMocks
    private AccessHandlerService accessHandlerService;

    @Mock
    private FeatureService featureService;

    @Mock
    private IAccessLogService accessLogService;

    @Mock
    private AccessExecutorServiceImpl accessExecutorServiceImpl;

    @Mock
    private FlowTraceProxyUtil proxyUtil;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(featureService.getFeature(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return new JSONObject();
                });
    }

    @Test
    public void judgeRejectAccessRepeat(){
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        Mockito.when(accessLogService.judgeRejectAccessRepeat(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        Mockito.when(accessExecutorServiceImpl.accessRoute(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                });

        accessHandlerService.access(buildRequest());
    }

    @Test
    public void access() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        Mockito.when(accessLogService.judgeRejectAccessRepeat(Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                });

        Mockito.when(accessExecutorServiceImpl.accessRoute(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        accessHandlerService.access(buildRequest());
    }


//    @Test
//    public void testHandle() {
//        HttpReqContextLocal.creation();
//        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");
//        accessHandlerService.handle(buildRequest());
//    }

    private AccessExtendRequest buildRequest() {
        AccessExtendRequest build = new AccessExtendRequest();
        JSONObject extInfo = new JSONObject();
        extInfo.put("key", "value");
        build.setExtJsonObject(extInfo);
        build.setUserId("testUserId");
        build.setProductId("testProductId");
        build.setMd5Type(Md5TypeEnum.MD5_TYPE_MOBILE);
        build.setMd5("md5");
        build.setProductId("productId");
        build.setMobileMd5("MobileMd5");
        return build;
    }

}
