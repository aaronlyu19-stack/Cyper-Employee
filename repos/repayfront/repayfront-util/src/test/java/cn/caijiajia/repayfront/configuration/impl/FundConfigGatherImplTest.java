package cn.caijiajia.repayfront.configuration.impl;

import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.RepayRuleOnlineParamElementObject;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.IAccountingConfigGather;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchAccountingConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchGrayConfig;
import cn.caijiajia.repayfront.gray.RepayRuleConfigGray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class FundConfigGatherImplTest {

    @InjectMocks
    private FundConfigGatherImpl fundConfigGather;
    @Mock
    private Configs configs;
    @Mock
    private IAccountingConfigGather accountingConfigGather;
    @Mock
    private RepayRuleConfigGray repayRuleConfigGray;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void weChatPay_withNewConfigSwitchOn_shouldReturnConfig() {
        // Arrange
        String bank = "testBank";
        String assetId = "testAssetId";
        boolean fundSettle = true;

        mockRepayToolSwitchOn();
        mockSupport();

        // Act
        Optional<PayToolFundConfig> result = fundConfigGather.weChatPay(bank, assetId, fundSettle);

        // Assert
        assertTrue(result.isPresent());
        PayToolFundConfig config = result.get();
        assertEquals(PayType.WECHAT_PAY.name(), config.getPayType());
        assertEquals(bank, config.getAssetBank());
        assertEquals(assetId, config.getAssetId());
        assertEquals(true, config.getSupported());
    }

    @Test
    void aliPaySdk_withNewConfigSwitchOn_shouldReturnConfig() {
        // Arrange
        String bank = "testBank";
        String assetId = "testAssetId";
        boolean fundSettle = true;

        mockRepayToolSwitchOn();
        mockSupport();

        // Act
        Optional<PayToolFundConfig> result = fundConfigGather.aliPaySdk(bank, assetId, fundSettle);

        // Assert
        assertTrue(result.isPresent());
        PayToolFundConfig config = result.get();
        assertEquals(PayType.ALIPAY_SDK.name(), config.getPayType());
        assertEquals(bank, config.getAssetBank());
        assertEquals(assetId, config.getAssetId());
        assertEquals(true, config.getSupported());
    }

    @Test
    void aliPayApi_withNewConfigSwitchOn_shouldReturnConfig() {
        // Arrange
        String bank = "testBank";
        String assetId = "testAssetId";
        boolean fundSettle = true;

        mockRepayToolSwitchOn();
        mockSupport();

        // Act
        Optional<PayToolFundConfig> result = fundConfigGather.aliPayApi(bank, assetId, fundSettle);

        // Assert
        assertTrue(result.isPresent());
        PayToolFundConfig config = result.get();
        assertEquals(PayType.ALIPAY_API.name(), config.getPayType());
        assertEquals(bank, config.getAssetBank());
        assertEquals(assetId, config.getAssetId());
        assertEquals(true, config.getSupported());
    }

    private void mockSupport() {
        RepayRuleOnlineElementObject repayRuleOnlineElementObject = new RepayRuleOnlineElementObject();
        RepayRuleOnlineParamElementObject support = new RepayRuleOnlineParamElementObject();
        support.setOnlineSupportType(SupportTypeEnum.SUPPORT);
        repayRuleOnlineElementObject.setSupportAliRepay(support);
        repayRuleOnlineElementObject.setSupportWeChatRepay(support);
        when(accountingConfigGather.getRepayRuleOnline(any(), any(), any(), any())).thenReturn(repayRuleOnlineElementObject);
    }

    private void mockRepayToolSwitchOn() {
        RepayRuleSwitchAccountingConfig accountingConfig = new RepayRuleSwitchAccountingConfig();
        accountingConfig.setRepayToolSwitchConf(true);
        RepayRuleSwitchGrayConfig grayConfig = new RepayRuleSwitchGrayConfig();
        grayConfig.setRepayWay(RepayWay.MANUAL_REPAY.name());
        grayConfig.setEnabled(true);
        grayConfig.setCompleted(true);
        accountingConfig.setRepayRuleSwitchGrayConfigs(Lists.newArrayList(grayConfig));
        when(configs.getRepayRuleSwitchAccountingConf()).thenReturn(accountingConfig);
        Map<String, Map<String, List<String>>> fundStandardBusinessGray = new HashMap<>();
        Map<String, List<String>> assetGray = new HashMap<>();
        assetGray.put(Constants.FUND_ALL_BANK_GRAY, Lists.newArrayList());
        fundStandardBusinessGray.put(Constants.FUND_REPAY_CHECK_GRAY, assetGray);
        when(configs.getFundStandardBusinessGray()).thenReturn(JSONObject.parseObject(JSONObject.toJSONString(fundStandardBusinessGray)));

        when(repayRuleConfigGray.repayToolSwitchAccountingConfigConf(any(), any())).thenReturn(true);
    }
}
