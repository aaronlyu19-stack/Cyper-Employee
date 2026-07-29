package cn.caijiajia.lendengine.rpcservice.fundconfig;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.fundconfig.common.base.ResponseWrapper;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundconfig.common.workshop.vo.req.QueryFundConfigReqVO;
import cn.caijiajia.fundconfig.common.workshop.vo.resp.QueryBasicConfigRespVO;
import cn.caijiajia.fundconfig.feignclient.FundConfigFeignClient;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;

import static org.mockito.Mockito.*;

/**
 * 功能:
 *
 * @author 刘豪
 * @date 2025/7/14
 */
public class FundConfigServiceTest {
    @Mock
    FundConfigFeignClient fundConfigFeignClient;
    @Mock
    Configs configs;
    @Mock
    FundWorkshopConfigClient fundWorkshopConfigClient;


    @InjectMocks
    FundConfigService fundConfigService;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAfterPropertiesSet() throws Exception {
        when(fundConfigFeignClient.getLendConfig(anyString(), anyString())).thenReturn(new ResponseWrapper<FundConfigLendConfig>(0, "message", new FundConfigLendConfig()));
        when(fundWorkshopConfigClient.getBasicConfig(anyString(), anyString())).thenReturn(new FundConfigBasicConfig());
        when(fundWorkshopConfigClient.getLendConfig(anyString(), anyString())).thenReturn(new FundConfigLendConfig());

        fundConfigService.afterPropertiesSet();
    }

    @Test
    public void testBuildDefaultFundLendMode() throws Exception {
        when(fundConfigFeignClient.queryBasicConfig(any(QueryFundConfigReqVO.class))).thenReturn(new QueryBasicConfigRespVO());
        when(configs.getFunGraySwitchNew()).thenReturn(new FunSwitchSmartGrayConfig());
        when(fundWorkshopConfigClient.getBasicConfig(anyString(), anyString())).thenReturn(new FundConfigBasicConfig());

        String result = fundConfigService.buildDefaultFundLendMode("assetBank", "assetId");
        Assert.assertEquals("replaceMeWithExpectedResult", result);
    }

    @Test
    public void testGetPartnerBasicConfigModule() throws Exception {
        when(fundWorkshopConfigClient.getBasicConfig(anyString(), anyString())).thenReturn(new FundConfigBasicConfig());

        PartnerBasicConfigModule result = fundConfigService.getPartnerBasicConfigModule("bank", "aseetId");
        Assert.assertEquals(new PartnerBasicConfigModule(), result);
    }

    @Test
    public void testGetLendConfig() throws Exception {
        when(fundConfigFeignClient.getLendConfig(anyString(), anyString())).thenReturn(new ResponseWrapper<FundConfigLendConfig>(0, "message", new FundConfigLendConfig()));

        FundConfigLendConfig result = fundConfigService.getLendConfig("bank", "assetId");
        Assert.assertEquals(new FundConfigLendConfig(), result);
    }

    @Test
    public void testGetLendConfig2() throws Exception {
        when(fundConfigFeignClient.getLendConfig(anyString(), anyString())).thenReturn(new ResponseWrapper<FundConfigLendConfig>(0, "message", new FundConfigLendConfig()));

        FundConfigLendConfig result = fundConfigService.getLendConfig("bankAssetId");
        Assert.assertEquals(new FundConfigLendConfig(), result);
    }

    @Test
    public void testGetBasicConfig() throws Exception {
        when(fundWorkshopConfigClient.getBasicConfig(anyString(), anyString())).thenReturn(new FundConfigBasicConfig());

        FundConfigBasicConfig result = fundConfigService.getBasicConfig("bank", "assetId");
        Assert.assertEquals(new FundConfigBasicConfig(), result);
    }

    @Test
    public void testGetBasicConfig2() throws Exception {
        when(fundWorkshopConfigClient.getBasicConfig(anyString(), anyString())).thenReturn(new FundConfigBasicConfig());

        FundConfigBasicConfig result = fundConfigService.getBasicConfig("bankAssetId");
        Assert.assertEquals(new FundConfigBasicConfig(), result);
    }
}

//Generated with love by TestMe :) Please raise issues & feature requests at: https://weirddev.com/forum#!/testme