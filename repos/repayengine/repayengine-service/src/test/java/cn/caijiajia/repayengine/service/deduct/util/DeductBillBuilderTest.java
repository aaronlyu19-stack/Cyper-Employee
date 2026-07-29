package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayTotalComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.Map;

/**
 * 扣款单构建器单元测试
 *
 * @author wuqingwu
 * @date 2026-01-28
 */
public class DeductBillBuilderTest {

    /**
     * 测试buildDeductBill方法 - 使用DeductBillComposeStorage
     */
    @Test
    public void testBuildDeductBill_WithComposeStorage() {
        // 准备测试数据
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setRepayChannel("PAYMENT");
        definition.setBizCode("BIZ001");
        definition.setThreeSplitAccount(true);
        definition.setPaymentDeductForFailed(false);
        definition.setSplitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY);
        definition.setSplitBizType(SplitBizType.AMC);
        definition.setSplitAmountForPaymentLimit(true);
        definition.setBottomSplitAmountForPaymentLimit(false);
        definition.setDeductSeqNo(1);
        definition.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.PRINCIPAL));
        definition.setNeedFundCheckDeduct(false);
        definition.setDdkBizCode("DDK001");
        definition.setDeductBillType(DeductBillType.NORMAL);

        DeductBillExtInfo repaymentExtInfo = DeductBillExtInfo.builder()
                .assetId("ASSET001")
                .build();

        BaseRepaymentBill repaymentBill = BaseRepaymentBill.builder()
                .uid("U001")
                .repayApplyNo("RA001")
                .repaymentBillNo("RB001")
                .assetBank(BankEnum.SELF)
                .deductBillExtInfo(repaymentExtInfo)
                .build();

        PayToolItem payToolItem = PayToolItem.builder()
                .payType(PayType.DEBIT_CARD)
                .payNo("CARD001")
                .build();

        Map<String, StagePlanRepayTotalComponent> stagePlanMap = Maps.newHashMap();
        StagePlanRepayTotalComponent component = StagePlanRepayTotalComponent.builder()
                .stagePlanNo("PLAN001")
                .build();
        stagePlanMap.put("PLAN001", component);

        DeductBillComposeStorage composeStorage = DeductBillComposeStorage.builder()
                .deductBillDefinition(definition)
                .stagePlanRepayComponentMap(stagePlanMap)
                .build();

        // 执行构建
        DeductBill deductBill = DeductBillBuilder.buildDeductBill(
                composeStorage, repaymentBill, payToolItem);

        // 验证结果
        Assert.assertNotNull(deductBill);
        Assert.assertEquals("U001", deductBill.getUid());
        Assert.assertEquals(DeductStatus.INIT, deductBill.getDeductStatus());
        Assert.assertEquals(PayType.DEBIT_CARD, deductBill.getPayType());
        Assert.assertEquals(Integer.valueOf(1), deductBill.getDeductSeqNo());

        // 验证扩展信息
        DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
        Assert.assertNotNull(extInfo);
        Assert.assertEquals("PAYMENT", extInfo.getRepayChannel());
        Assert.assertEquals("BIZ001", extInfo.getBizCode());
        Assert.assertEquals(Boolean.TRUE, extInfo.getMultiShare());
        Assert.assertEquals(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY, extInfo.getSplitProfitsType());
        Assert.assertEquals(SplitBizType.AMC, extInfo.getSplitBizType());
        Assert.assertEquals(Boolean.TRUE, extInfo.getCanSplit());
        Assert.assertEquals(Boolean.FALSE, extInfo.getBottomCanSplit());
    }

    /**
     * 测试buildDeductBill方法 - 使用DeductStrategyOutputBo
     */
    @Test
    public void testBuildDeductBill_WithStrategyOutput() {
        // 准备测试数据
        DeductStrategyOutputBo strategyOutput = DeductStrategyOutputBo.builder()
                .deductBizCode("BIZ002")
                .isThreeSplitAccount(true)
                .isPaymentDeductForFailed(false)
                .splitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_FOUR_PARTY)
                .splitBizType(SplitBizType.AMC)
                .canSplit(true)
                .deductAmtType("FULL")
                .needFundCheckDeduct(false)
                .ddkBizCode("DDK002")
                .deductChannel("PAYMENT")
                .deductSeqNo(1)
                .deductAmount(10000)
                .build();

        DeductBillExtInfo repaymentExtInfo = DeductBillExtInfo.builder()
                .assetId("ASSET002")
                .build();

        BaseRepaymentBill repaymentBill = BaseRepaymentBill.builder()
                .uid("U002")
                .repayApplyNo("RA002")
                .repaymentBillNo("RB002")
                .assetBank(BankEnum.SELF)
                .deductBillExtInfo(repaymentExtInfo)
                .build();

        PayToolItem payToolItem = PayToolItem.builder()
                .payType(PayType.ALIPAY_API)
                .payNo("ALIPAY001")
                .build();

        List<StagePlanRepayComponent> stagePlanList = Lists.newArrayList();

        // 执行构建
        DeductBill deductBill = DeductBillBuilder.buildDeductBill(
                strategyOutput, repaymentBill, payToolItem, stagePlanList);

        // 验证结果
        Assert.assertNotNull(deductBill);
        Assert.assertEquals("U002", deductBill.getUid());
        Assert.assertEquals(DeductStatus.INIT, deductBill.getDeductStatus());
        Assert.assertEquals(PayType.ALIPAY_API, deductBill.getPayType());
        Assert.assertEquals(Integer.valueOf(10000), deductBill.getDeductAmount());

        // 验证扩展信息
        DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
        Assert.assertNotNull(extInfo);
        Assert.assertEquals("BIZ002", extInfo.getBizCode());
        Assert.assertEquals(Boolean.TRUE, extInfo.getMultiShare());
        Assert.assertEquals(CommonConst.SPLIT_PROFITS_TYPE_FOUR_PARTY, extInfo.getSplitProfitsType());
        Assert.assertEquals(SplitBizType.AMC, extInfo.getSplitBizType());
        Assert.assertEquals("FULL", extInfo.getDeductAmtType());
        Assert.assertEquals("PAYMENT", extInfo.getRepayChannel());
    }

    /**
     * 测试assembleDcpDeductBillComposeStorage方法
     */
    @Test
    public void testAssembleDcpDeductBillComposeStorage() {
        // 准备测试数据
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setRepayChannel("BANK");
        definition.setBizCode("BIZ003");
        definition.setDdkBizCode("DDK003");
        definition.setThreeSplitAccount(false);
        definition.setSplitProfitsType(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY);
        definition.setSplitBizType(SplitBizType.DEFAULT);
        definition.setPaymentDeductForFailed(true);
        definition.setSplitAmountForPaymentLimit(false);
        definition.setBottomSplitAmountForPaymentLimit(true);
        definition.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.INTEREST));

        Map<String, StagePlanRepayTotalComponent> stagePlanMap = Maps.newHashMap();

        DeductBillComposeStorage composeStorage = DeductBillComposeStorage.builder()
                .deductBillDefinition(definition)
                .stagePlanRepayComponentMap(stagePlanMap)
                .build();

        DeductBillExtInfo extInfo = DeductBillExtInfo.builder().build();
        DeductBill baseDeductBill = DeductBill.builder()
                .payType(PayType.DEBIT_CARD)
                .extInfo(extInfo)
                .build();

        // 执行组装
        DeductBill result = (DeductBill) DeductBillBuilder.assembleDcpDeductBillComposeStorage(
                composeStorage, baseDeductBill);

        // 验证结果
        Assert.assertNotNull(result);
        DeductBillExtInfo resultExtInfo = result.fetchExtInfo();
        Assert.assertEquals("BANK", resultExtInfo.getRepayChannel());
        Assert.assertEquals("BIZ003", resultExtInfo.getBizCode());
        Assert.assertEquals("DDK003", resultExtInfo.getDdkBizCode());
        Assert.assertEquals(Boolean.FALSE, resultExtInfo.getMultiShare());
        Assert.assertEquals(CommonConst.SPLIT_PROFITS_TYPE_THIRD_PARTY, resultExtInfo.getSplitProfitsType());
        Assert.assertEquals(SplitBizType.DEFAULT, resultExtInfo.getSplitBizType());
        Assert.assertEquals(Boolean.TRUE, resultExtInfo.getPaymentDeductForFailed());
        Assert.assertEquals(Boolean.FALSE, resultExtInfo.getCanSplit());
        Assert.assertEquals(Boolean.TRUE, resultExtInfo.getBottomCanSplit());
    }

    /**
     * 测试支付宝支付类型时canSplit被强制设为false
     */
    @Test
    public void testAssembleDcpDeductBillComposeStorage_AlipayCannotSplit() {
        DeductBillDefinition definition = new DeductBillDefinition();
        definition.setRepayChannel("PAYMENT");
        definition.setBizCode("BIZ004");
        definition.setThreeSplitAccount(true);
        definition.setSplitAmountForPaymentLimit(true); // 策略输出可拆单

        Map<String, StagePlanRepayTotalComponent> stagePlanMap = Maps.newHashMap();

        DeductBillComposeStorage composeStorage = DeductBillComposeStorage.builder()
                .deductBillDefinition(definition)
                .stagePlanRepayComponentMap(stagePlanMap)
                .build();

        DeductBillExtInfo extInfo = DeductBillExtInfo.builder().build();
        DeductBill baseDeductBill = DeductBill.builder()
                .payType(PayType.ALIPAY_API) // 支付宝支付
                .extInfo(extInfo)
                .build();

        // 执行组装
        DeductBill result = (DeductBill) DeductBillBuilder.assembleDcpDeductBillComposeStorage(
                composeStorage, baseDeductBill);

        // 验证支付宝支付时canSplit被强制设为false
        Assert.assertEquals(Boolean.FALSE, result.fetchExtInfo().getCanSplit());
    }
}