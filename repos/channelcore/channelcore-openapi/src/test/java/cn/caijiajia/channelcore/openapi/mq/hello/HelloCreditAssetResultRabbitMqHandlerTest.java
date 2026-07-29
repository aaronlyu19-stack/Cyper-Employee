package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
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
 * @date 2024/9/2 18:18
 */
public class HelloCreditAssetResultRabbitMqHandlerTest {

    @InjectMocks
    private HelloCreditAssetResultRabbitMqHandler handler;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(configsUtil.fetchChannelConfig(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();

                    channelConfig.setChannel(SystemConstant.HELLO_ROUTENAME);

                    CreditConfig creditConfig = new CreditConfig();
                    channelConfig.setCreditConfig(creditConfig);
                    return channelConfig;
                });
    }

    @Test
    public void handle() {
        String str = "{\"result\":\"ACCEPTED\",\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"lawId\":\"21394751-eabf-40f1-bbef-85e4be23913c\",\"auditResultDetail\":[{\"bankCode\":null,\"assetId\":null,\"price\":null,\"limit\":null,\"assetType\":\"HEAVY_ASSET\",\"status\":\"ACCEPTED\"}],\"limitDetailList\":[{\"customerCreditAcl\":10000000,\"assetsType\":null,\"customerAvailableAcl\":10000000,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":10000000,\"frozen\":false,\"visibleCreditAcl\":10000000,\"riskAvailableAcl\":10000000,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"createdDate\":1724927706000,\"businessTypeName\":\"还呗客户层\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_VIRTUAL\",\"visibleAvailableAcl\":10000000,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"HB_LV0\"},{\"customerCreditAcl\":10000000,\"assetsType\":null,\"customerAvailableAcl\":10000000,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":10000000,\"frozen\":false,\"visibleCreditAcl\":10000000,\"riskAvailableAcl\":10000000,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"createdDate\":1724927706000,\"businessTypeName\":\"API资产接入\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"HB_LV0\",\"visibleAvailableAcl\":10000000,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET_LV1\"},{\"customerCreditAcl\":10000000,\"assetsType\":null,\"customerAvailableAcl\":10000000,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":10000000,\"frozen\":false,\"visibleCreditAcl\":10000000,\"riskAvailableAcl\":10000000,\"limitType\":null,\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"createdDate\":1724927706000,\"businessTypeName\":\"API资产接入\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET_LV1\",\"visibleAvailableAcl\":10000000,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET_LV2\"},{\"customerCreditAcl\":10000000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":10000000,\"lightCreditAcl\":0,\"channel\":null,\"leafAccount\":false,\"riskCreditAcl\":10000000,\"frozen\":false,\"visibleCreditAcl\":10000000,\"riskAvailableAcl\":10000000,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":null,\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"createdDate\":1724927706000,\"businessTypeName\":\"API资产接入-重\",\"usedLimit\":null,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET_LV2\",\"visibleAvailableAcl\":10000000,\"limit\":null,\"tempLimit\":null,\"expireDate\":null,\"businessType\":\"API_ASSET\"},{\"customerCreditAcl\":10000000,\"assetsType\":\"HEAVY\",\"customerAvailableAcl\":10000000,\"lightCreditAcl\":0,\"channel\":\"HELLO\",\"leafAccount\":true,\"riskCreditAcl\":10000000,\"frozen\":false,\"visibleCreditAcl\":10000000,\"riskAvailableAcl\":10000000,\"limitType\":\"CYCLE\",\"accountStatus\":\"ACTIVE\",\"availableLimit\":10000000,\"uid\":\"6d56a230-6d50-4de2-a64e-bb45f02be592\",\"createdDate\":1724927706000,\"businessTypeName\":\"API资产接入-重-哈罗\",\"usedLimit\":0,\"lightAvailableAcl\":0,\"parentBusinessType\":\"API_ASSET\",\"visibleAvailableAcl\":10000000,\"limit\":10000000,\"tempLimit\":null,\"expireDate\":1727452800000,\"businessType\":\"API_ASSET_HELLO\"}],\"_EVENT_TRACK_ID\":\"f36e08ec-1e7f-4cac-af4d-678f7e70ab7a\",\"channel\":\"HELLO\"}";
        handler.handle(JSON.parseObject(str, CreditAssetResultRabbitMqRequest.class));
    }
}