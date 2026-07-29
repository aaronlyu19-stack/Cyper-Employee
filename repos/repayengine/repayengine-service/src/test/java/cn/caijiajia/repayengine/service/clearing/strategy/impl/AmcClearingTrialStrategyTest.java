package cn.caijiajia.repayengine.service.clearing.strategy.impl;

import cn.caijiajia.repayengine.client.feign.FundWallClient;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.SplitBizType;
import cn.caijiajia.repayengine.common.enums.SplitProfitsType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialResultComponent;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Map;

/**
 * AMC清分试算策略单元测试
 *
 * @author wuqingwu
 * @date 2026-01-28
 */
@RunWith(MockitoJUnitRunner.class)
public class AmcClearingTrialStrategyTest {

    @InjectMocks
    private AmcClearingTrialStrategy amcClearingTrialStrategy;

    @Mock
    private FundWallClient fundWallClient;

    private DeductBill deductBill;
    private RepayTrialBill repayTrialBill;
    private String stageOrderNo = "CH20260128000001";

    @Before
    public void setUp() {
        // 构建扣款单
        DeductBillExtInfo extInfo = DeductBillExtInfo.builder()
                .partnerCode("AMC001")
                .build();

        deductBill = DeductBill.builder()
                .deductAmount(10000) // 100元
                .extInfo(extInfo)
                .build();

        // 构建试算单
        RepayTrialV3Resp.StagePlanRepayComponent stagePlanComponent =
            RepayTrialV3Resp.StagePlanRepayComponent.builder()
                .stageOrderNo(stageOrderNo)
                .stagePlanNo("P001")
                .planRepayAmount(10000)
                .build();

        RepayTrialV3Resp.StageOrderRepayComponent stageOrderComponent =
            RepayTrialV3Resp.StageOrderRepayComponent.builder()
                .stageOrderNo(stageOrderNo)
                .stagePlanRepayComponentList(Lists.newArrayList(stagePlanComponent))
                .build();

        RepayTrialResultComponent trialResultComponent =
            RepayTrialResultComponent.builder()
                .stageOrderRepayComponentList(Lists.newArrayList(stageOrderComponent))
                .build();

        repayTrialBill = RepayTrialBill.builder()
                .trialResultComponent(trialResultComponent)
                .build();
    }

    /**
     * 测试三方分账场景
     * 只有profitSharingRatio1有值
     */
    @Test
    public void testCalculateClearing_ThirdParty() {
        // Mock AMC费率: 只有费率1
        AmcCompanyWrapper amcCompany = AmcCompanyWrapper.builder()
                .amcCode("AMC001")
                .amcCompany("测试AMC公司")
                .unifiedSocialCreditCode("91110000000000000X")
                .profitSharingRatio1(new BigDecimal("0.10")) // 10%费率
                .profitSharingRatio2(null) // 没有费率2
                .splitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY)
                .build();
        Mockito.when(fundWallClient.getAmcCompanyInfo("AMC001")).thenReturn(amcCompany);

        // 执行清分计算
        ClearingBill clearingBill = amcClearingTrialStrategy.calculateClearing(
                deductBill, repayTrialBill, stageOrderNo);

        // 验证结果
        Assert.assertNotNull(clearingBill);
        Assert.assertEquals(SplitProfitsType.THIRD_PARTY, clearingBill.getSplitProfitsType());
        Assert.assertEquals(SplitBizType.AMC, clearingBill.getSplitBizType());

        // 验证分账金额: BANK = 10000 * (1 - 0.10) = 9000
        Map<String, Integer> clearingAmount = clearingBill.getClearingAmountResult();
        Assert.assertNotNull(clearingAmount);
        Assert.assertEquals(Integer.valueOf(9000), clearingAmount.get("BANK"));
        Assert.assertNull(clearingAmount.get("THIRD_PARTY")); // 三方分账不计算第三方金额
    }

    /**
     * 测试四方分账场景
     * profitSharingRatio1和profitSharingRatio2都有值
     */
    @Test
    public void testCalculateClearing_FourParty() {
        // Mock AMC费率: 费率1和费率2都有
        AmcCompanyWrapper amcCompany = AmcCompanyWrapper.builder()
                .amcCode("AMC001")
                .amcCompany("测试AMC公司")
                .unifiedSocialCreditCode("91110000000000000X")
                .profitSharingRatio1(new BigDecimal("0.10")) // 10%费率1
                .profitSharingRatio2(new BigDecimal("0.05")) // 5%费率2
                .splitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_FOUR_PARTY)
                .build();
        Mockito.when(fundWallClient.getAmcCompanyInfo("AMC001")).thenReturn(amcCompany);

        // 执行清分计算
        ClearingBill clearingBill = amcClearingTrialStrategy.calculateClearing(
                deductBill, repayTrialBill, stageOrderNo);

        // 验证结果
        Assert.assertNotNull(clearingBill);
        Assert.assertEquals(SplitProfitsType.THIRD_PARTY, clearingBill.getSplitProfitsType());
        Assert.assertEquals(SplitBizType.AMC, clearingBill.getSplitBizType());

        // 验证分账金额
        // THIRD_PARTY = 10000 * 0.05 = 500
        // BANK = 10000 * (1 - 0.10 - 0.05) = 8500
        Map<String, Integer> clearingAmount = clearingBill.getClearingAmountResult();
        Assert.assertNotNull(clearingAmount);
        Assert.assertEquals(Integer.valueOf(8500), clearingAmount.get("BANK"));
        Assert.assertEquals(Integer.valueOf(500), clearingAmount.get("THIRD_PARTY"));
    }

    /**
     * 测试费率为0的异常场景
     */
    @Test(expected = RuntimeException.class)
    public void testCalculateClearing_InvalidRate() {
        // Mock AMC费率: 费率1为0
        AmcCompanyWrapper amcCompany = AmcCompanyWrapper.builder()
                .amcCode("AMC001")
                .amcCompany("测试AMC公司")
                .unifiedSocialCreditCode("91110000000000000X")
                .profitSharingRatio1(BigDecimal.ZERO) // 费率为0
                .profitSharingRatio2(null)
                .splitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY)
                .build();
        Mockito.when(fundWallClient.getAmcCompanyInfo("AMC001")).thenReturn(amcCompany);

        // 执行清分计算,应该抛出异常
        amcClearingTrialStrategy.calculateClearing(deductBill, repayTrialBill, stageOrderNo);
    }

    /**
     * 测试费率为null的异常场景
     */
    @Test(expected = RuntimeException.class)
    public void testCalculateClearing_NullRate() {
        // Mock AMC费率: 费率1为null
        AmcCompanyWrapper amcCompany = AmcCompanyWrapper.builder()
                .amcCode("AMC001")
                .amcCompany("测试AMC公司")
                .unifiedSocialCreditCode("91110000000000000X")
                .profitSharingRatio1(null) // 费率为null
                .profitSharingRatio2(null)
                .splitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY)
                .build();
        Mockito.when(fundWallClient.getAmcCompanyInfo("AMC001")).thenReturn(amcCompany);

        // 执行清分计算,应该抛出异常
        amcClearingTrialStrategy.calculateClearing(deductBill, repayTrialBill, stageOrderNo);
    }

    /**
     * 测试获取分账业务类型
     */
    @Test
    public void testGetSplitBizType() {
        SplitBizType type = amcClearingTrialStrategy.getSplitBizType();
        Assert.assertEquals(SplitBizType.AMC, type);
    }
}
