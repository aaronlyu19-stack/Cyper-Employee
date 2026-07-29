package cn.caijiajia.repayfront.service.impl;

import brave.Tracing;
import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.ConfigBoElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundDeductNormalRepayCheckModule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.repayrule.RepayRuleDetail;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchAccountingConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchFundNewConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchGrayConfig;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.factory.RepayRuleQueryFactory;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import cn.caijiajia.repayfront.service.impl.repayrulequery.OfflineRepayRuleQueryImpl;
import cn.caijiajia.repayfront.service.impl.repayrulequery.OnlineLightRepayRuleQueryImpl;
import cn.caijiajia.repayfront.util.FiledUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class RepayRuleConfigServiceImplTest {

    @InjectMocks
    private RepayRuleConfigServiceImpl repayRuleConfigService;

    @Mock
    private Configs configs;
    @Mock
    private IFundConfigGather fundConfigGather;
    @Mock
    private AccountBillClient accountBillClient;
    @Mock
    private ThreadPoolTaskExecutor taskExecutor;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private RepayRuleConfigGray repayRuleConfigGray;
    @Mock
    private RepayRuleQueryFactory repayRuleQueryFactory;
    @Mock
    private IAccountingConfigGather accountingConfigGather;
    @Mock
    private OfflineRepayRuleQueryImpl offlineRepayRuleQuery;
    @Mock
    private OnlineLightRepayRuleQueryImpl onlineLightRepayRuleQuery;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetOfflineRepayRuleFromAccountingConfig() {
        // Arrange
        String assetBank = "testBank";
        String assetId = "testAssetId";
        RepayWay repayWay = RepayWay.AO_OFFLINE;
        String productCd = "testProductCd";
        String channelGroup = "testChannelGroup";
        String assetsAttribute = "testAssetsAttribute";

        RepayRuleBo expectedRepayRuleBo = RepayRuleBo.builder()
                .expireRepay(false)
                .build();

        RepayRuleElementObject repayRule = new RepayRuleElementObject();
        RepayRuleParamElementObject expireRepay = new RepayRuleParamElementObject();
        expireRepay.setOfflineSupportType(SupportTypeEnum.SUPPORT);
        repayRule.setExpireRepay(expireRepay);
        when(accountingConfigGather.getRepayRule(any(),any(),any(),any())).thenReturn(repayRule);
        // mock 灰度满足
        FiledUtil.setField("accountingConfigGather", offlineRepayRuleQuery, accountingConfigGather);
        when(repayRuleQueryFactory.getRepayRuleQueryService(any(), any())).thenReturn(Optional.of(offlineRepayRuleQuery));
        when(offlineRepayRuleQuery.getRepayRule(any(), any(), any(), any(), any())).thenReturn(expectedRepayRuleBo);
        when(repayRuleConfigGray.getRepayRuleFromAccountingConfigGray(any(), any(), any(), any())).thenReturn(true);

        // Act
        RepayRuleBo actualRepayRuleBo = repayRuleConfigService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute, null);

        // Assert
        assertNotNull(actualRepayRuleBo);
        assertEquals(expectedRepayRuleBo.getExpireRepay(), actualRepayRuleBo.getExpireRepay());
    }

    @Test
    void testGetOfflineRepayRuleFromAccountingConfigCheck() {
        // Arrange
        String assetBank = "testBank";
        String assetId = "testAssetId";
        RepayWay repayWay = RepayWay.AO_OFFLINE;
        String productCd = "testProductCd";
        String channelGroup = "testChannelGroup";
        String assetsAttribute = "testAssetsAttribute";

        RepayRuleBo expectedRepayRuleBo = RepayRuleBo.builder()
                .expireRepay(false)
                .build();

        RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConfig = new RepayRuleSwitchAccountingConfig();
        RepayRuleSwitchGrayConfig repayRuleSwitchAccountingConfigGray = new RepayRuleSwitchGrayConfig();
        repayRuleSwitchAccountingConfigGray.setRepayWay(repayWay.name());
        repayRuleSwitchAccountingConfigGray.setEnabled(true);
        repayRuleSwitchAccountingConfigGray.setProbability(100);
        repayRuleSwitchAccountingConfigGray.setWeight(100);
        repayRuleSwitchAccountingConfigGray.setAsyncCheck(true);
        repayRuleSwitchAccountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(repayRuleSwitchAccountingConfigGray));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(repayRuleSwitchAccountingConfig);
        when(repayRuleConfigGray.fundRepayRuleSwitchNew(any())).thenReturn(true);
        ConfigBoElementObject configBoElementObject = new ConfigBoElementObject();
        RepayRuleElementObject repayRule = new RepayRuleElementObject();
        RepayRuleParamElementObject expireRepay = new RepayRuleParamElementObject();
        expireRepay.setOfflineSupportType(SupportTypeEnum.SUPPORT);
        repayRule.setExpireRepay(expireRepay);
        configBoElementObject.setRepayRule(repayRule);
        when(accountBillClient.queryDimensionConfigInfoNewRes(any())).thenReturn(configBoElementObject);

        Map<String, RepayRule> repayRuleMap = new HashMap<>();
        RepayRule repayRule1 = new RepayRule();
        RepayRuleDetail repayRuleDetail = new RepayRuleDetail();
        repayRuleDetail.setExpireRepay(false);
        Map<String, RepayRuleDetail> repayRuleDetails = new HashMap<>();
        repayRuleDetails.put("OFFLINE", repayRuleDetail);
        repayRule1.setRepayRuleDetails(repayRuleDetails);
        repayRuleMap.put(assetBank + "-" + assetId, repayRule1);
        when(configs.getRepayRuleMap()).thenReturn(repayRuleMap);

        Tracing.newBuilder().build();
        when(modelMapper.map(any(), any())).thenReturn(expectedRepayRuleBo);

        // Act
        RepayRuleBo actualRepayRuleBo = repayRuleConfigService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute, null);

        // Assert
        assertNotNull(actualRepayRuleBo);
        assertEquals(expectedRepayRuleBo.getExpireRepay(), actualRepayRuleBo.getExpireRepay());
    }

    @Test
    void testGetLightRepayRuleFromfundNewConfig() {
        // Arrange
        String assetBank = "testBank";
        String assetId = "testAssetId";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String productCd = "testProductCd";
        String channelGroup = "testChannelGroup";
        String assetsAttribute = "lightAsset";

        RepayRuleBo expectedRepayRuleBo = RepayRuleBo.builder()
                .expireRepay(false)
                .build();

        RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = new RepayRuleSwitchFundNewConfig();
        repayRuleSwitchFundNewConf.setLightAssetSwitchFundNewConf(true);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(repayRuleSwitchFundNewConf);
        when(repayRuleConfigGray.fundRepayRuleSwitchNew(any())).thenReturn(true);
        FundConfigFundRepayRule fundConfigFundRepayRule = new FundConfigFundRepayRule();
        FundDeductNormalRepayCheckModule fundDeductNormalRepayCheckModule = new FundDeductNormalRepayCheckModule();
        fundDeductNormalRepayCheckModule.setSupportRepayOnBillingDate(true);
        fundConfigFundRepayRule.setFundDeductNormalRepayCheckModule(fundDeductNormalRepayCheckModule);
        when(fundConfigGather.queryFundConfigFundRepayRule(any(), any())).thenReturn(fundConfigFundRepayRule);

        when(repayRuleQueryFactory.getRepayRuleQueryService(any(), any())).thenReturn(Optional.of(onlineLightRepayRuleQuery));
        when(onlineLightRepayRuleQuery.getRepayRule(any(), any(), any(), any(), any())).thenReturn(expectedRepayRuleBo);
        when(repayRuleConfigGray.getRepayRuleFromFundConfigNewGray(any(), any(), any())).thenReturn(true);

        // Act
        RepayRuleBo actualRepayRuleBo = repayRuleConfigService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute, null);

        // Assert
        assertNotNull(actualRepayRuleBo);
        assertEquals(expectedRepayRuleBo.getExpireRepay(), actualRepayRuleBo.getExpireRepay());
    }

    @Test
    void testGetLightRepayRuleFromNeFundNewCheck() {
        // Arrange
        String assetBank = "testBank";
        String assetId = "testAssetId";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;
        String productCd = "testProductCd";
        String channelGroup = "testChannelGroup";
        String assetsAttribute = "lightAsset";

        RepayRuleBo expectedRepayRuleBo = RepayRuleBo.builder()
                .expireRepay(false)
                .build();

        RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = new RepayRuleSwitchFundNewConfig();
        repayRuleSwitchFundNewConf.setAsyncCheckLightAsset(true);
        repayRuleSwitchFundNewConf.setAsyncCheckLightAssetProbability(100);
        repayRuleSwitchFundNewConf.setAsyncCheckLightAssetWeight(100);
        when(configs.getRepayRuleSwitchFundNewConf()).thenReturn(repayRuleSwitchFundNewConf);
        when(repayRuleConfigGray.fundRepayRuleSwitchNew(any())).thenReturn(true);
        FundConfigFundRepayRule fundConfigFundRepayRule = new FundConfigFundRepayRule();
        FundDeductNormalRepayCheckModule fundDeductNormalRepayCheckModule = new FundDeductNormalRepayCheckModule();
        fundDeductNormalRepayCheckModule.setSupportRepayOnBillingDate(true);
        fundConfigFundRepayRule.setFundDeductNormalRepayCheckModule(fundDeductNormalRepayCheckModule);
        when(fundConfigGather.queryFundConfigFundRepayRule(any(), any())).thenReturn(fundConfigFundRepayRule);

        Map<String, RepayRule> repayRuleMap = new HashMap<>();
        RepayRule repayRule1 = new RepayRule();
        repayRule1.setExpireRepay(false);
        repayRuleMap.put(assetBank + "-" + assetId, repayRule1);
        when(configs.getRepayRuleMap()).thenReturn(repayRuleMap);

        Tracing.newBuilder().build();
        when(modelMapper.map(any(), any())).thenReturn(expectedRepayRuleBo);

        // Act
        RepayRuleBo actualRepayRuleBo = repayRuleConfigService.getRepayRuleByAssetKeyAndRepayWay(assetBank, assetId, repayWay, productCd, channelGroup, assetsAttribute, null);

        // Assert
        assertNotNull(actualRepayRuleBo);
        assertEquals(expectedRepayRuleBo.getExpireRepay(), actualRepayRuleBo.getExpireRepay());
    }

    private void mockFundRepayRuleSwitchNew() {
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put(Constants.FUND_ALL_BANK_GRAY, Lists.newArrayList());
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));
    }
}
