
package cn.caijiajia.repayfront.configuration.impl;

import cn.caijiajia.accountingconfig.workshop.AccountBillClient;
import cn.caijiajia.accountingconfig.workshop.req.DimensionConfigInfoReq;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.*;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.constant.SupportTypeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class AccountingConfigGatherImplTest {

    @InjectMocks
    private AccountingConfigGatherImpl accountingConfigGather;

    @Mock
    private AccountBillClient accountBillClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getRepayRuleOnlineTest() {
        // 测试数据
        String assetId = "testAssetId";
        String productCd = "testProductCd";
        String channelGroup = "testChannelGroup";
        RepayWay repayWay = RepayWay.MANUAL_REPAY;

        // 创建预期的返回对象
        RepayRuleOnlineElementObject repayRuleOnlineElementObject = new RepayRuleOnlineElementObject();
        RepayRuleOnlineParamElementObject support = new RepayRuleOnlineParamElementObject();
        support.setOnlineSupportType(SupportTypeEnum.SUPPORT);
        repayRuleOnlineElementObject.setSupportAliRepay(support);
        repayRuleOnlineElementObject.setSupportWeChatRepay(support);
        final ConfigBoElementObject configBoElementObject = new ConfigBoElementObject();
        configBoElementObject.setRepayRuleOnline(repayRuleOnlineElementObject);

        // 配置Mock行为
        when(accountBillClient.queryDimensionConfigInfoNewRes(any(DimensionConfigInfoReq.class))).thenReturn(configBoElementObject);

        // 执行测试方法
        RepayRuleOnlineElementObject actualRepayRuleOnline = accountingConfigGather.getRepayRuleOnline(assetId, productCd, channelGroup, repayWay);

        // 验证结果
        assertNotNull(actualRepayRuleOnline, "返回结果不应为null");
        assertEquals(repayRuleOnlineElementObject.getSupportAliRepay().getOnlineSupportType(), actualRepayRuleOnline.getSupportAliRepay().getOnlineSupportType(), "返回对象的属性值与预期不符");

        // 验证是否调用了Mock对象的方法
        verify(accountBillClient, times(1)).queryDimensionConfigInfoNewRes(any(DimensionConfigInfoReq.class));
    }


    @Test
    void testGetRepayRule() {
        // Arrange
        String assetId = "123";
        String productCd = "ABC";
        String channelGroup = "DEF";
        RepayWay repayWay = RepayWay.AO_OFFLINE;


        ConfigBoElementObject mockResponse = new ConfigBoElementObject();
        RepayRuleElementObject expectedRepayRule = new RepayRuleElementObject();
        RepayRuleParamElementObject support = new RepayRuleParamElementObject();
        support.setOfflineSupportType(SupportTypeEnum.SUPPORT);
        expectedRepayRule.setExpireRepay(support);
        mockResponse.setRepayRule(expectedRepayRule);
        when(accountBillClient.queryDimensionConfigInfoNewRes(any())).thenReturn(mockResponse);

        // Act
        RepayRuleElementObject result = accountingConfigGather.getRepayRule(assetId, productCd, channelGroup, repayWay);

        // 验证结果
        assertNotNull(result, "返回结果不应为null");
        assertEquals(result.getExpireRepay().getOfflineSupportType(), expectedRepayRule.getExpireRepay().getOfflineSupportType(), "返回对象的属性值与预期不符");


        // Assert
        assertNotNull(result);
        assertEquals(expectedRepayRule, result);
        verify(accountBillClient, times(1)).queryDimensionConfigInfoNewRes(any(DimensionConfigInfoReq.class));
    }
}