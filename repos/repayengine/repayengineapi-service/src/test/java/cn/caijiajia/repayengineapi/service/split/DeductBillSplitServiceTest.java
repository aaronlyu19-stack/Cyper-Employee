package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/17 16:55
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DeductBillSplitServiceTest {

    @InjectMocks
    private DeductBillSplitService deductBillSplitService;



    @Test
    public void testCreateDeductBill() {
        // Setup
        RepayApply repayApply = new RepayApply(
                Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)),
                Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")),
                "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT,
                "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial",
                new HashMap<>(), 0, 0,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()
        );

        DeductInfoBo deductInfoBo = new DeductInfoBo(
                "deductBizSerialNo", "deductMerchantNo", DeductWay.THIRD_PAY_DEDUCT, 0,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0,
                "deductShareSubject", "deductChannel", "bizCode",
                Arrays.asList(new PayContractInfoBo("contractNo", "payChannel"))
        );

        DeductBillExtend deductBillExtend = DeductBillExtend.builder()
                .deductChannel("deductChannel")
                .assetId("assetId")
                .requestSource("requestSource")
                .repayWay(RepayWay.AUTO_DEDUCT)
                .shareAmount(0)
                .deductShareSubject("deductShareSubject")
                .shareBankAmount(0)
                .bankShareSubject("bankShareSubject")
                .deductMerchantNo("deductMerchantNo")
                .deductWayEnum(DeductWay.THIRD_PAY_DEDUCT)
                .deductSuccessTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime())
                .earlySettle(false)
                .message("message")
                .code("code")
                .standardCode("standardCode")
                .repayCardNo("repayCardNo")
                .settlementSerial("settlementSerial")
                .channelSerial("channelSerial")
                .bizCode("bizCode")
                .payContractInfos(Arrays.asList(new PayContractInfoBo("contractNo", "payChannel")))
                .splitProfitsType(SplitProfitsType.THIRD_PARTY)
                .collaborativeEntity("collaborativeEntity")
                .build();

        List<RepaymentBill> repaymentBillList = Arrays.asList(
                new RepaymentBill(
                        "uid", "repayApplyNo", "repaymentBillNo", RepayType.BY_STAGE_PLAN,
                        RepaymentBillType.WARRANT_FEE, 0, 0, RepayStatus.INIT, "statusDesc",
                        "assetBank", "assetId", 0,
                        Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)),
                        deductBillExtend
                )
        );

        // Run the test
        List<DeductBill> result = deductBillSplitService.createDeductBill(
                repayApply, deductInfoBo, repaymentBillList, null
        );

        // Verify the results
    }

    @Test
    public void testCreateDeductBill_NewMethod() {
        // 测试新增的createDeductBill方法，该方法用于无担保场景，同步数禾侧扣款信息
        // Setup
        final RepayApply repayApply = RepayApply.builder()
                .uid("test_uid")
                .repayApplyNo("APPLY_123")
                .requestSource("XD")
                .repayWay(RepayWay.AUTO_DEDUCT)
                .build();

        // 构造原始扣款单列表
        final DeductBillExtend orgExtend = new DeductBillExtend();
        orgExtend.setDeductChannel("XD_CHANNEL");
        orgExtend.setDeductMerchantNo("MERCHANT_001");
        orgExtend.setDeductWayEnum(DeductWay.XD_DEDUCT);
        orgExtend.setDeductSuccessTime(new GregorianCalendar(2025, Calendar.DECEMBER, 17).getTime());

        final DeductBill orgDeductBill = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .payChannel(PayChannel.PAYMENT)
                .deductAmount(10000)
                .payType(PayType.DEBIT_CARD)
                .payInstrumentNo("6222021234567890")
                .deductSeqNo(1)
                .deductBillExtend(orgExtend)
                .build();

        final List<DeductBill> orgDeductBillList = Arrays.asList(orgDeductBill);

        // 构造还款单列表
        final DeductBillExtend repaymentExtend = new DeductBillExtend();
        final RepaymentBill repaymentBill = RepaymentBill.builder()
                .repayApplyNo("APPLY_123")
                .repaymentBillNo("REPAY_BILL_001")
                .assetId("ASSET_XD_001")
                .assetBank("XD_BANK")
                .deductBillExtend(repaymentExtend)
                .build();

        final List<RepaymentBill> repaymentBillList = Arrays.asList(repaymentBill);

        // Run the test
        final List<DeductBill> result = deductBillSplitService.createDeductBill(repayApply, orgDeductBillList, repaymentBillList);

        // Verify the results
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());

        DeductBill resultBill = result.get(0);
        Assert.assertEquals("DEDUCT_001", resultBill.getDeductBillNo());
        Assert.assertEquals("test_uid", resultBill.getUid());
        Assert.assertEquals("APPLY_123", resultBill.getRepayApplyNo());
        Assert.assertEquals("REPAY_BILL_001", resultBill.getRepaymentBillNo());
        Assert.assertEquals(PayChannel.PAYMENT, resultBill.getPayChannel());
        Assert.assertEquals(Integer.valueOf(10000), resultBill.getDeductAmount());
        Assert.assertEquals(PayType.DEBIT_CARD, resultBill.getPayType());
        Assert.assertEquals("6222021234567890", resultBill.getPayInstrumentNo());
        Assert.assertEquals(Integer.valueOf(1), resultBill.getDeductSeqNo());
        Assert.assertEquals(Integer.valueOf(0), resultBill.getRealDeductAmount());
        Assert.assertEquals(DeductStatus.DEDUCT_SUCCESS, resultBill.getDeductStatus());
        Assert.assertEquals(DeductBillType.NORMAL, resultBill.getDeductBillType());
        Assert.assertEquals("XD_BANK", resultBill.getAssetBank());
        Assert.assertEquals("DEDUCT_001", resultBill.getIncomeSerialNo());

        // 验证扩展信息
        DeductBillExtend resultExtend = resultBill.fetchExtInfo();
        Assert.assertEquals("ASSET_XD_001", resultExtend.getAssetId());
        Assert.assertEquals("XD", resultExtend.getRequestSource());
        Assert.assertEquals(RepayWay.AUTO_DEDUCT, resultExtend.getRepayWay());
        Assert.assertEquals("XD_CHANNEL", resultExtend.getDeductChannel());
        Assert.assertEquals("MERCHANT_001", resultExtend.getDeductMerchantNo());
        Assert.assertEquals(DeductWay.XD_DEDUCT, resultExtend.getDeductWayEnum());
        Assert.assertNotNull(resultExtend.getDeductSuccessTime());
    }

    @Test(expected = Exception.class)
    public void testCreateDeductBill_NewMethod_MultipleRepaymentBills() {
        // 测试还款单数量大于1的异常场景
        final RepayApply repayApply = RepayApply.builder()
                .uid("test_uid")
                .repayApplyNo("APPLY_123")
                .build();

        final DeductBill orgDeductBill = DeductBill.builder()
                .deductBillNo("DEDUCT_001")
                .deductBillExtend(new DeductBillExtend())
                .build();

        final List<DeductBill> orgDeductBillList = Arrays.asList(orgDeductBill);

        // 构造多个还款单
        final RepaymentBill repaymentBill1 = RepaymentBill.builder()
                .repaymentBillNo("REPAY_BILL_001")
                .deductBillExtend(new DeductBillExtend())
                .build();

        final RepaymentBill repaymentBill2 = RepaymentBill.builder()
                .repaymentBillNo("REPAY_BILL_002")
                .deductBillExtend(new DeductBillExtend())
                .build();

        final List<RepaymentBill> repaymentBillList = Arrays.asList(repaymentBill1, repaymentBill2);

        // 应该抛出异常
        deductBillSplitService.createDeductBill(repayApply, orgDeductBillList, repaymentBillList);
    }
}
