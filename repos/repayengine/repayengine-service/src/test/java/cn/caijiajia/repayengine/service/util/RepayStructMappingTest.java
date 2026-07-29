package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * RepayStructMapping 单测
 *
 * @author: wuqingwu
 * @create: 2025/12/24
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayStructMappingTest {

    /**
     * 【BS-6488】测试convertRepaymentStagePlanItems方法
     */
    @Test
    public void testConvertRepaymentStagePlanItems() {
        // 准备测试数据
        RepaymentStagePlanItem stagePlanItem1 = RepaymentStagePlanItem.builder()
                .stagePlanNo("STAGE_PLAN_001")
                .stageOrderNo("STAGE_ORDER_001")
                .stageNo((short)1)
                .amount(100000)
                .repaymentBillNo("REPAY_BILL_001")
                .build();

        RepaymentStagePlanItem stagePlanItem2 = RepaymentStagePlanItem.builder()
                .stagePlanNo("STAGE_PLAN_002")
                .stageOrderNo("STAGE_ORDER_002")
                .stageNo((short)2)
                .amount(200000)
                .repaymentBillNo("REPAY_BILL_001")
                .build();

        List<RepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList(stagePlanItem1, stagePlanItem2);

        // 执行转换
        List<EntryNotifyDto.StagePlanItem> result = RepayStructMapping.INSTANCE.convertRepaymentStagePlanItems(stagePlanItemList);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());

        EntryNotifyDto.StagePlanItem resultItem1 = result.get(0);
        Assert.assertEquals("STAGE_PLAN_001", resultItem1.getStagePlanNo());
        Assert.assertEquals("STAGE_ORDER_001", resultItem1.getStageOrderNo());

        EntryNotifyDto.StagePlanItem resultItem2 = result.get(1);
        Assert.assertEquals("STAGE_PLAN_002", resultItem2.getStagePlanNo());
        Assert.assertEquals("STAGE_ORDER_002", resultItem2.getStageOrderNo());
    }

    /**
     * 【BS-6488】测试convertDeductBillReqs方法 - 单扣款单
     */
    @Test
    public void testConvertDeductBillReqs_SingleDeductBill() {
        // 准备测试数据
        DeductBill deductBill = new DeductBill();
        deductBill.setDeductBillNo("DEDUCT_BILL_001");
        deductBill.setUid("test_uid_001");
        deductBill.setRealDeductAmount(100000);
        deductBill.setUpdateAt(new Date());

        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        extInfo.setTransChannelFinalTime(new Date());
        deductBill.setExtInfo(extInfo);

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill);

        // 执行转换
        List<EntryNotifyDto.DeductBillReq> result = RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());

        EntryNotifyDto.DeductBillReq deductBillReq = result.get(0);
        Assert.assertEquals(deductBill.getRealDeductAmount(), deductBillReq.getDeductAmount());
        Assert.assertEquals(extInfo.getMerchId(), deductBillReq.getDeductMerchantNo());
        Assert.assertEquals(extInfo.getRepayChannel(), deductBillReq.getDeductChannel());
        Assert.assertNotNull(deductBillReq.getDeductSuccessTime());
    }

    /**
     * 【BS-6488】测试convertDeductBillReqs方法 - 多扣款单
     */
    @Test
    public void testConvertDeductBillReqs_MultipleDeductBills() {
        // 准备测试数据 - 扣款单1
        DeductBill deductBill1 = new DeductBill();
        deductBill1.setDeductBillNo("DEDUCT_BILL_001");
        deductBill1.setUid("test_uid_001");
        deductBill1.setRealDeductAmount(100000);
        deductBill1.setUpdateAt(new Date());

        DeductBillExtInfo extInfo1 = new DeductBillExtInfo();
        extInfo1.setMerchId("MERCHANT_001");
        extInfo1.setRepayChannel("ALIPAY");
        extInfo1.setTransChannelFinalTime(new Date());
        deductBill1.setExtInfo(extInfo1);

        // 准备测试数据 - 扣款单2
        DeductBill deductBill2 = new DeductBill();
        deductBill2.setDeductBillNo("DEDUCT_BILL_002");
        deductBill2.setUid("test_uid_001");
        deductBill2.setRealDeductAmount(200000);
        deductBill2.setUpdateAt(new Date());

        DeductBillExtInfo extInfo2 = new DeductBillExtInfo();
        extInfo2.setMerchId("MERCHANT_002");
        extInfo2.setRepayChannel("WECHAT");
        extInfo2.setTransChannelFinalTime(new Date());
        deductBill2.setExtInfo(extInfo2);

        List<DeductBill> deductBillList = Lists.newArrayList(deductBill1, deductBill2);

        // 执行转换
        List<EntryNotifyDto.DeductBillReq> result = RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());

        // 验证第一个扣款单
        EntryNotifyDto.DeductBillReq deductBillReq1 = result.get(0);
        Assert.assertEquals(deductBill1.getRealDeductAmount(), deductBillReq1.getDeductAmount());
        Assert.assertEquals(extInfo1.getMerchId(), deductBillReq1.getDeductMerchantNo());
        Assert.assertEquals(extInfo1.getRepayChannel(), deductBillReq1.getDeductChannel());
        Assert.assertNotNull(deductBillReq1.getDeductSuccessTime());

        // 验证第二个扣款单
        EntryNotifyDto.DeductBillReq deductBillReq2 = result.get(1);
        Assert.assertEquals(deductBill2.getRealDeductAmount(), deductBillReq2.getDeductAmount());
        Assert.assertEquals(extInfo2.getMerchId(), deductBillReq2.getDeductMerchantNo());
        Assert.assertEquals(extInfo2.getRepayChannel(), deductBillReq2.getDeductChannel());
        Assert.assertNotNull(deductBillReq2.getDeductSuccessTime());
    }

    /**
     * 【BS-6488】测试convertDeductBillReq方法 - 使用TransChannelFinalTime
     */
    @Test
    public void testConvertDeductBillReq_WithTransChannelFinalTime() {
        // 准备测试数据
        Date transChannelFinalTime = new Date(System.currentTimeMillis() - 10000);
        Date updateAt = new Date();

        DeductBill deductBill = new DeductBill();
        deductBill.setDeductBillNo("DEDUCT_BILL_001");
        deductBill.setUid("test_uid_001");
        deductBill.setRealDeductAmount(100000);
        deductBill.setUpdateAt(updateAt);

        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        extInfo.setTransChannelFinalTime(transChannelFinalTime);
        deductBill.setExtInfo(extInfo);

        // 执行转换
        EntryNotifyDto.DeductBillReq result = RepayStructMapping.INSTANCE.convertDeductBillReq(deductBill);

        // 验证结果 - 应该使用TransChannelFinalTime
        Assert.assertNotNull(result);
        Assert.assertEquals(deductBill.getRealDeductAmount(), result.getDeductAmount());
        Assert.assertEquals(extInfo.getMerchId(), result.getDeductMerchantNo());
        Assert.assertEquals(extInfo.getRepayChannel(), result.getDeductChannel());
        Assert.assertEquals(transChannelFinalTime, result.getDeductSuccessTime());
    }

    /**
     * 【BS-6488】测试convertDeductBillReq方法 - TransChannelFinalTime为空，使用UpdateAt
     */
    @Test
    public void testConvertDeductBillReq_WithoutTransChannelFinalTime() {
        // 准备测试数据
        Date updateAt = new Date();

        DeductBill deductBill = new DeductBill();
        deductBill.setDeductBillNo("DEDUCT_BILL_001");
        deductBill.setUid("test_uid_001");
        deductBill.setRealDeductAmount(100000);
        deductBill.setUpdateAt(updateAt);

        DeductBillExtInfo extInfo = new DeductBillExtInfo();
        extInfo.setMerchId("MERCHANT_001");
        extInfo.setRepayChannel("ALIPAY");
        extInfo.setTransChannelFinalTime(null); // 设置为null
        deductBill.setExtInfo(extInfo);

        // 执行转换
        EntryNotifyDto.DeductBillReq result = RepayStructMapping.INSTANCE.convertDeductBillReq(deductBill);

        // 验证结果 - 应该使用UpdateAt
        Assert.assertNotNull(result);
        Assert.assertEquals(deductBill.getRealDeductAmount(), result.getDeductAmount());
        Assert.assertEquals(extInfo.getMerchId(), result.getDeductMerchantNo());
        Assert.assertEquals(extInfo.getRepayChannel(), result.getDeductChannel());
        Assert.assertEquals(updateAt, result.getDeductSuccessTime());
    }

    /**
     * 【BS-6488】测试convertDeductBillReq方法 - ExtInfo为空的边界情况
     */
    @Test
    public void testConvertDeductBillReq_WithNullExtInfo() {
        // 准备测试数据
        Date updateAt = new Date();

        DeductBill deductBill = new DeductBill();
        deductBill.setDeductBillNo("DEDUCT_BILL_001");
        deductBill.setUid("test_uid_001");
        deductBill.setRealDeductAmount(100000);
        deductBill.setUpdateAt(updateAt);
        deductBill.setExtInfo(null); // 设置为null

        // 执行转换
        EntryNotifyDto.DeductBillReq result = RepayStructMapping.INSTANCE.convertDeductBillReq(deductBill);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(deductBill.getRealDeductAmount(), result.getDeductAmount());
        Assert.assertNull(result.getDeductMerchantNo());
        Assert.assertNull(result.getDeductChannel());
        Assert.assertEquals(updateAt, result.getDeductSuccessTime());
    }

    /**
     * 【BS-6488】测试convertRepaymentStagePlanItems方法 - 空列表
     */
    @Test
    public void testConvertRepaymentStagePlanItems_EmptyList() {
        // 准备测试数据
        List<RepaymentStagePlanItem> stagePlanItemList = Lists.newArrayList();

        // 执行转换
        List<EntryNotifyDto.StagePlanItem> result = RepayStructMapping.INSTANCE.convertRepaymentStagePlanItems(stagePlanItemList);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }

    /**
     * 【BS-6488】测试convertDeductBillReqs方法 - 空列表
     */
    @Test
    public void testConvertDeductBillReqs_EmptyList() {
        // 准备测试数据
        List<DeductBill> deductBillList = Lists.newArrayList();

        // 执行转换
        List<EntryNotifyDto.DeductBillReq> result = RepayStructMapping.INSTANCE.convertDeductBillReqs(deductBillList);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }
}