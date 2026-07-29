package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.DeductInfoBo;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 16:07
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayCheckServiceTest {

    @InjectMocks
    private RepayCheckService repayCheckService;


    @Test
    public void repayAmountCheck(){
        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(10).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(0).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(0).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }


        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(10).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(1).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }

        try {
            ArrayList<RepayApplyStagePlanItem> stagePlanItems = Lists.newArrayList(RepayApplyStagePlanItem.builder().amount(1).stageNo(1).stageOrderNo("orderNo").stagePlanNo("planNo").build());
            ArrayList<RepayApplyPayItem> payItems = Lists.newArrayList(RepayApplyPayItem.builder().payAmount(10).payInstrumentNo("pa").payType(PayType.DEBIT_CARD).build());
            repayCheckService.repayAmountCheck(RepayApply.builder().stagePlanItemList(stagePlanItems).payItemList(payItems).repayAmount(1).build());
        } catch (Exception e){

        }
    }


    @Test
    public void testSynRepayAmountCheck_Success() {
        // 正常场景：总金额匹配
        SynRepaySubmitReq.StagePlanItem item1 = new SynRepaySubmitReq.StagePlanItem();
        item1.setStageOrderNo("order001");
        item1.setProductCd("P001");
        item1.setAmount(500);

        SynRepaySubmitReq.StagePlanItem item2 = new SynRepaySubmitReq.StagePlanItem();
        item2.setStageOrderNo("order002");
        item2.setProductCd("P002");
        item2.setAmount(300);

        SynRepaySubmitReq req = SynRepaySubmitReq.builder()
                .repayAmount(800)
                .recoverLimit(true)
                .stagePlanItemList(Arrays.asList(item1, item2))
                .build();

        // 不应抛出异常
        repayCheckService.synRepayAmountCheck(req);
        Assert.assertTrue(true);
    }

    @Test
    public void testSynRepayAmountCheck_AmountMismatch() {
        // 异常场景：总金额不匹配
        SynRepaySubmitReq.StagePlanItem item = new SynRepaySubmitReq.StagePlanItem();
        item.setStageOrderNo("order001");
        item.setProductCd("P001");
        item.setAmount(500);

        SynRepaySubmitReq req = SynRepaySubmitReq.builder()
                .repayAmount(1000)  // 金额不匹配
                .recoverLimit(true)
                .stagePlanItemList(Arrays.asList(item))
                .build();

        try {
            repayCheckService.synRepayAmountCheck(req);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_NullDeductInfo() {
        // 测试deductInfoBo为null的场景，不应该抛出异常
        repayCheckService.repayDeductInfoCheck(null);
        // 如果没有异常，测试通过
        Assert.assertTrue(true);
    }

    @Test
    public void testRepayDeductInfoCheck_ThirdPayDeduct_Success() {
        // 测试第三方支付扣款，正常场景
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);
        deductInfoBo.setDeductBizSerialNo("SERIAL_123");
        deductInfoBo.setDeductChannel("ALIPAY");

        // 不应该抛出异常
        repayCheckService.repayDeductInfoCheck(deductInfoBo);
        Assert.assertTrue(true);
    }

    @Test
    public void testRepayDeductInfoCheck_ThirdPayDeduct_MissingSerial() {
        // 测试第三方支付扣款，缺少扣款流水号
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);
        deductInfoBo.setDeductChannel("ALIPAY");
        // 缺少deductBizSerialNo

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_ThirdPayDeduct_MissingChannel() {
        // 测试第三方支付扣款，缺少扣款渠道
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.THIRD_PAY_DEDUCT);
        deductInfoBo.setDeductBizSerialNo("SERIAL_123");
        // 缺少deductChannel

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_XdDeduct_Success() {
        // 测试小贷扣款，正常场景
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.XD_DEDUCT);
        deductInfoBo.setBizCode("BIZ_CODE_001");
        ArrayList<PayContractInfoBo> payContractInfos = Lists.newArrayList(
                new PayContractInfoBo("CONTRACT_001", "PAY_CHANNEL_001")
        );
        deductInfoBo.setPayContractInfos(payContractInfos);

        // 不应该抛出异常
        repayCheckService.repayDeductInfoCheck(deductInfoBo);
        Assert.assertTrue(true);
    }

    @Test
    public void testRepayDeductInfoCheck_XdDeduct_MissingBizCode() {
        // 测试小贷扣款，缺少bizCode
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.XD_DEDUCT);
        ArrayList<PayContractInfoBo> payContractInfos = Lists.newArrayList(
                new PayContractInfoBo("CONTRACT_001", "PAY_CHANNEL_001")
        );
        deductInfoBo.setPayContractInfos(payContractInfos);
        // 缺少bizCode

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_XdDeduct_EmptyPayContractInfos() {
        // 测试小贷扣款，支付合同信息为空
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.XD_DEDUCT);
        deductInfoBo.setBizCode("BIZ_CODE_001");
        deductInfoBo.setPayContractInfos(new ArrayList<>());

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_XdDeduct_InvalidPayContractInfo() {
        // 测试小贷扣款，支付合同信息不完整
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.XD_DEDUCT);
        deductInfoBo.setBizCode("BIZ_CODE_001");
        ArrayList<PayContractInfoBo> payContractInfos = Lists.newArrayList(
                new PayContractInfoBo("CONTRACT_001", null)  // 缺少payChannel
        );
        deductInfoBo.setPayContractInfos(payContractInfos);

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_OfflinePay_Success() {
        // 测试线下还款，正常场景
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.OFFLINE_PAY);
        deductInfoBo.setDeductBizSerialNo("OFFLINE_SERIAL_123");
        deductInfoBo.setDeductChannel("OFFLINE_CHANNEL");

        // 不应该抛出异常
        repayCheckService.repayDeductInfoCheck(deductInfoBo);
        Assert.assertTrue(true);
    }

    @Test
    public void testRepayDeductInfoCheck_OfflinePay_MissingSerial() {
        // 测试线下还款，缺少扣款流水号
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.OFFLINE_PAY);
        deductInfoBo.setDeductChannel("OFFLINE_CHANNEL");
        // 缺少deductBizSerialNo

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_OfflinePay_MissingChannel() {
        // 测试线下还款，缺少扣款渠道
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.OFFLINE_PAY);
        deductInfoBo.setDeductBizSerialNo("OFFLINE_SERIAL_123");
        // 缺少deductChannel

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

    @Test
    public void testRepayDeductInfoCheck_OfflinePay_MissingBoth() {
        // 测试线下还款，缺少扣款流水号和扣款渠道
        DeductInfoBo deductInfoBo = new DeductInfoBo();
        deductInfoBo.setDeductWayEnum(DeductWay.OFFLINE_PAY);
        // 缺少deductBizSerialNo和deductChannel

        try {
            repayCheckService.repayDeductInfoCheck(deductInfoBo);
            Assert.fail("应该抛出异常");
        } catch (Exception e) {
            // 预期抛出异常
        }
    }

}