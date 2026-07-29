package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.Md5TypeEnum;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:27
 */
public class AccessHandlerServiceImplTest {

    @InjectMocks
    private AccessHandlerServiceImpl accessHandlerService;

    @Mock
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Mock
    private BizFlowExeService bizFlowExeService;

    @Mock
    private FeatureService featureService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Mockito.when(featureService.getFeature(Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenReturn(new JSONObject());

    }

    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, "testChannel");

        // Arrange
        AccessExtendRequest accessExtendRequest = new AccessExtendRequest();
        accessExtendRequest.setExtJsonObject(new JSONObject());
        accessExtendRequest.setChannel("testChannel");

        JSONObject extInfo = new JSONObject();
        extInfo.put("key", "value");
        AccessInBo accessInBo = AccessInBo.builder()
                .channel("testChannel")
                .accessStep(AccessStepEnum.ACCESS)
                .idNo("testIdNo")
                .idNoMd5("testIdNoMd5")
                .md5("testMd5")
                .md5Type(Md5TypeEnum.MD5_TYPE_CERTIFICATENO)
                .mobile("testMobile")
                .mobileMd5("testMobileMd5")
                .name("testName")
                .userId("testUserId")
                .productId("testProductId")
                .extInfo(extInfo).build();
        BizflowResp<BizContext> bizFlowResp = new BizflowResp<>();
        BizContext bizContext = BizContext.builder().accessInBo(accessInBo).build();
        Mockito.when(bizFlowExeService.runBizFlow(Mockito.anyString(), Mockito.anyString(), Mockito.eq(bizContext), Mockito.anyMap())).thenReturn(bizFlowResp);
        Map<String, Object> facts = new HashMap<>();
        facts.put(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        facts.put(BizFact.ACCESS_REFUSE_CODE.getCode(), "testRefusedCode");
        // Act
        DefaultResponseBody response = accessHandlerService.handle(accessExtendRequest);

    }
}