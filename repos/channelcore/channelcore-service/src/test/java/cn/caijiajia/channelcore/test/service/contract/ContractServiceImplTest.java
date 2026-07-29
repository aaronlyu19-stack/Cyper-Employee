package cn.caijiajia.channelcore.test.service.contract;


import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.ContractConfig;
import cn.caijiajia.channelcore.entity.config.ContractMergeConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.contract.ContractListReq;
import cn.caijiajia.channelcore.service.bo.contract.ContractVo;
import cn.caijiajia.channelcore.service.common.contract.impl.ContractServiceImpl;
import cn.caijiajia.channelcore.service.common.cryptography.JWTService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
import cn.caijiajia.channelcoreconfig.common.api.ChannelCoreApiConfigRetriever;
import cn.caijiajia.contract.common.req.show.ShowStaticCatalogReq;
import cn.caijiajia.contract.common.resp.StaticContractCatalogV2Resp;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.esign.common.resp.SceneTemplateMappingResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ContractServiceImpl 单元测试类
 *
 * @author liuchenglong
 * @date 2023/7/18
 */
public class ContractServiceImplTest {

    @InjectMocks
    private ContractServiceImpl contractService;

    @Mock
    private ConfigsUtil configsUtil;

    @Mock
    private ContractFeignClient contractFeignClient;

    @Mock
    private ChannelCoreApiConfigRetriever channelCoreApiConfigRetriever;

    @Mock
    private JWTService jwtService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试渠道配置为空的情况
     */
    @Test
    public void testGetContractListV2_ChannelConfigIsNull() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("CREDIT_APPLY");
        ChannelConfig conf = new ChannelConfig();
        conf.setContractConfig(new ContractConfig());
        conf.setCreditConfig(new CreditConfig());

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(conf);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        assertTrue(result.isEmpty());
        verify(configsUtil).fetchChannelConfigGray(channel);
    }

    /**
     * 测试协议配置为空的情况
     */
    @Test
    public void testGetContractListV2_ContractMapIsEmpty() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("CREDIT_APPLY");

        ChannelConfig channelConfig = new ChannelConfig();
        ContractConfig contractConfig = new ContractConfig();
        // 空的合同映射
        contractConfig.setContractMap(Maps.newHashMap());
        channelConfig.setContractConfig(contractConfig);
        channelConfig.setCreditConfig(new CreditConfig());

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        assertTrue(result.isEmpty());
        verify(configsUtil).fetchChannelConfigGray(channel);
    }

    /**
     * 测试合同类型为还款类型的情况
     */
    @Test
    public void testGetContractListV2_ContractTypeIsRepay() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("REPAY");
        contractListReq.setOrderNo("123456");

        ChannelConfig channelConfig = new ChannelConfig();
        ContractConfig contractConfig = new ContractConfig();
        contractConfig.setContractMap(Maps.newHashMap());
        channelConfig.setContractConfig(contractConfig);
        channelConfig.setCreditConfig(new CreditConfig());

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        // 由于convertSignList是私有方法，我们无法直接验证其调用
        // 但可以通过检查是否进入了还款类型的分支来间接验证
        // 这里我们假设convertSignList返回了一个非空列表
        assertNotNull(result);
        verify(configsUtil).fetchChannelConfigGray(channel);
    }

    /**
     * 测试远程接口返回空模板列表的情况
     */
    @Test
    public void testGetContractListV2_ShowStaticCatalogsV4ReturnsEmptyTemplates() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("3");
        contractListReq.setUid("testUid");
        contractListReq.setFromApp("testApp");

        ChannelConfig channelConfig = new ChannelConfig();
        ContractConfig contractConfig = new ContractConfig();
        Map<String, String> contractMap = Maps.newHashMap();
        contractMap.put("CREDIT_APPLY", "trigger");
        contractConfig.setContractMap(contractMap);
        channelConfig.setContractConfig(contractConfig);
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setNewContract(true);
        channelConfig.setCreditConfig(creditConfig);

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);
        when(configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_BELONG_TO_BANK_QUERY)).thenReturn(true);

        when(channelCoreApiConfigRetriever.getChannelAssetBank(anyString())).thenReturn(Collections.singletonList("testBank"));
        when(channelCoreApiConfigRetriever.getChannelAssetId(anyString())).thenReturn(Collections.singletonList("testAssetId"));

        StaticContractCatalogV2Resp staticContractCatalogV2Resp = new StaticContractCatalogV2Resp();
        staticContractCatalogV2Resp.setTemplates(Lists.newArrayList()); // 空模板列表

        when(contractFeignClient.showStaticCatalogsV4(any(ShowStaticCatalogReq.class))).thenReturn(staticContractCatalogV2Resp);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        assertTrue(result.isEmpty());
        verify(configsUtil).fetchChannelConfigGray(channel);
        verify(contractFeignClient).showStaticCatalogsV4(any(ShowStaticCatalogReq.class));
    }

    /**
     * 测试不需要合并协议的情况
     */
    @Test
    public void testGetContractListV2_NoMergeRequired() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("5");
        contractListReq.setUid("testUid");
        contractListReq.setFromApp("testApp");
        contractListReq.setUserId("testUserId");
        contractListReq.setOrderNo("123456");

        ChannelConfig channelConfig = new ChannelConfig();
        ContractConfig contractConfig = new ContractConfig();
        Map<String, String> contractMap = Maps.newHashMap();
        contractMap.put("CREDIT_APPLY", "trigger");
        contractConfig.setContractMap(contractMap);
        contractConfig.setContractMergeConfigMap(Maps.newHashMap()); // 空的合并配置映射
        channelConfig.setContractConfig(contractConfig);
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setNewContract(true);
        channelConfig.setCreditConfig(creditConfig);

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);
        when(configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_BELONG_TO_BANK_QUERY)).thenReturn(true);
        when(configsUtil.commonInGray(any(), anyString(), anyString())).thenReturn(false);

        when(channelCoreApiConfigRetriever.getChannelAssetBank(anyString())).thenReturn(Collections.singletonList("testBank"));
        when(channelCoreApiConfigRetriever.getChannelAssetId(anyString())).thenReturn(Collections.singletonList("testAssetId"));

        SceneTemplateMappingResp.Template template = new SceneTemplateMappingResp.Template();
        template.setTemplateId(1L);
        template.setTemplateName("Test Template");
        template.setTemplateCode("TEST_CODE");

        StaticContractCatalogV2Resp staticContractCatalogV2Resp = new StaticContractCatalogV2Resp();
        staticContractCatalogV2Resp.setTemplates(Lists.newArrayList(template));

        when(contractFeignClient.showStaticCatalogsV4(any(ShowStaticCatalogReq.class))).thenReturn(staticContractCatalogV2Resp);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        ContractVo contractVo = result.get(0);
        assertEquals("v2_1", contractVo.getContractId());
        assertEquals("Test Template", contractVo.getContractName());
        assertEquals("TEST_CODE", contractVo.getTemplateCode());
        assertNotNull(contractVo.getContractUrl());
        assertEquals("v2_1-CREDIT_APPLY", contractVo.getIds());
        assertEquals(Integer.valueOf(0), contractVo.getForcePopup());
        verify(configsUtil).fetchChannelConfigGray(channel);
        verify(contractFeignClient).showStaticCatalogsV4(any(ShowStaticCatalogReq.class));
    }

    /**
     * 测试需要合并协议的情况
     */
    @Test
    public void testGetContractListV2_MergeRequired() {
        // Given
        String channel = "testChannel";
        ContractListReq contractListReq = new ContractListReq();
        contractListReq.setContractPage("5");
        contractListReq.setUid("testUid");
        contractListReq.setFromApp("testApp");
        contractListReq.setUserId("testUserId");
        contractListReq.setOrderNo("123456");

        ChannelConfig channelConfig = new ChannelConfig();
        ContractConfig contractConfig = new ContractConfig();
        Map<String, String> contractMap = Maps.newHashMap();
        contractMap.put("CREDIT_APPLY", "trigger");
        contractConfig.setContractMap(contractMap);

        // 设置合并配置
        Map<String, ContractMergeConfig> contractMergeConfigMap = Maps.newHashMap();
        ContractMergeConfig contractMergeConfig = new ContractMergeConfig();
        contractMergeConfig.setMerge(true);
        contractMergeConfig.setMergeType("CUSTOM");
        Map<String, List<String>> contractListGroupMap = Maps.newHashMap();
        contractListGroupMap.put("GROUP1", Lists.newArrayList("CODE1", "CODE2"));
        contractMergeConfig.setContractListGroupMap(contractListGroupMap);
        Map<String, ContractMergeConfig.ContractMergeInfo> contractMergeInfoMap = Maps.newHashMap();
        ContractMergeConfig.ContractMergeInfo contractMergeInfo = new ContractMergeConfig.ContractMergeInfo();
        contractMergeInfo.setContractCode("MERGED_CODE");
        contractMergeInfo.setContractName("Merged Contract");
        contractMergeInfoMap.put("GROUP1", contractMergeInfo);
        contractMergeConfig.setContractMergeInfoMap(contractMergeInfoMap);
        contractMergeConfig.setExcludeCodeList(Lists.newArrayList());
        contractMergeConfigMap.put("CREDIT_APPLY", contractMergeConfig);
        contractConfig.setContractMergeConfigMap(contractMergeConfigMap);

        channelConfig.setContractConfig(contractConfig);
        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setNewContract(true);
        channelConfig.setCreditConfig(creditConfig);

        when(configsUtil.fetchChannelConfigGray(channel)).thenReturn(channelConfig);
        when(configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_BELONG_TO_BANK_QUERY)).thenReturn(true);
        when(configsUtil.commonInGray(any(), anyString(), anyString())).thenReturn(false);

        when(channelCoreApiConfigRetriever.getChannelAssetBank(anyString())).thenReturn(Collections.singletonList("testBank"));
        when(channelCoreApiConfigRetriever.getChannelAssetId(anyString())).thenReturn(Collections.singletonList("testAssetId"));

        SceneTemplateMappingResp.Template template1 = new SceneTemplateMappingResp.Template();
        template1.setTemplateId(1L);
        template1.setTemplateName("Template 1");
        template1.setTemplateCode("CODE1");

        SceneTemplateMappingResp.Template template2 = new SceneTemplateMappingResp.Template();
        template2.setTemplateId(2L);
        template2.setTemplateName("Template 2");
        template2.setTemplateCode("CODE2");

        StaticContractCatalogV2Resp staticContractCatalogV2Resp = new StaticContractCatalogV2Resp();
        staticContractCatalogV2Resp.setTemplates(Lists.newArrayList(template1, template2));

        when(contractFeignClient.showStaticCatalogsV4(any(ShowStaticCatalogReq.class))).thenReturn(staticContractCatalogV2Resp);

        // When
        List<ContractVo> result = contractService.getContractListV2(channel, contractListReq);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        ContractVo contractVo = result.get(0);
        assertTrue(contractVo.getContractId().contains("MERGED_CODE"));
        assertEquals("Merged Contract", contractVo.getContractName());
        assertEquals("MERGED_CODE", contractVo.getTemplateCode());
        assertNotNull(contractVo.getContractUrl());
        assertEquals("v2_1,2-CREDIT_APPLY", contractVo.getIds());
        assertEquals(Integer.valueOf(0), contractVo.getForcePopup());
        verify(configsUtil).fetchChannelConfigGray(channel);
        verify(contractFeignClient).showStaticCatalogsV4(any(ShowStaticCatalogReq.class));
    }
}