package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.PlanComponentInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.service.repo.RepaymentBillService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepayIncomeServiceTest {

    @InjectMocks
    private RepayIncomeService repayIncomeService;
    @Mock
    private DeductBillService deductBillService;
    @Mock
    private RepayApplyService repayApplyService;
    @Mock
    private RepaymentBillService repaymentBillService;
    @Mock
    private LoanCoreClientService loanCoreClientService;

    private DeductBill createTestDeductBill(DeductStatus deductStatus) {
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

        return new DeductBill(
                "uid", "repayApplyNo", "repaymentBillNo", "deductBillNo",
                PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo",
                deductStatus, "deductDesc", "assetBank",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                0, DeductBillType.WARRANTY_FEE, "payInstrumentNo",
                deductBillExtend
        );
    }

    private RepaymentBill createTestRepaymentBill() {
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

        return new RepaymentBill(
                "uid", "repayApplyNo", "repaymentBillNo", RepayType.BY_STAGE_PLAN,
                RepaymentBillType.WARRANT_FEE, 0, 0, RepayStatus.INIT, "statusDesc",
                "assetBank", "assetId", 0,
                Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)),
                deductBillExtend
        );
    }

    private RepayApply createTestRepayApply() {
        return new RepayApply(
                Arrays.asList(new RepayApplyStagePlanItem("stagePlanNo", 0, "stageOrderNo", 0)),
                Arrays.asList(new RepayApplyPayItem(PayType.TOUTIAO_PAY, "payInstrumentNo", 0, "extInfo")),
                "bizSerial", "repayApplyNo", "uid", 0, RepayCategory.STAGE, RepayStatus.INIT,
                "statusDesc", "requestSource", RepayWay.AUTO_DEDUCT, "repayLockSerial",
                new HashMap<>(), 0, 0,
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()
        );
    }

    @Test
    public void testDealRepayStatusAfterIncome() {
        // Setup
        List<DeductBill> deductBills = Arrays.asList(createTestDeductBill(DeductStatus.RECORD_SUCCESS));
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(deductBills);

        RepayApply repayApply = createTestRepayApply();
        when(repayApplyService.getByBizSerial(Mockito.any(), Mockito.any())).thenReturn(repayApply);

        List<RepaymentBill> repaymentBills = Arrays.asList(createTestRepaymentBill());
        when(repaymentBillService.getByRepayApplyNo("repayApplyNo", false)).thenReturn(repaymentBills);

        // Run the test
        RepayStatus result = repayIncomeService.dealRepayStatusAfterIncome("repayApplyNo");

        // Verify the results
        assertEquals(RepayStatus.SUCCESS, result);
    }

    @Test
    public void testDealRepayStatusAfterIncome_DeductBillServiceReturnsNoItems() {
        // Setup
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(Collections.emptyList());

        RepayApply repayApply = createTestRepayApply();
        when(repayApplyService.getByBizSerial(Mockito.any(), Mockito.any())).thenReturn(repayApply);

        List<RepaymentBill> repaymentBills = Arrays.asList(createTestRepaymentBill());
        when(repaymentBillService.getByRepayApplyNo("repayApplyNo", false)).thenReturn(repaymentBills);

        // Run the test
        RepayStatus result = repayIncomeService.dealRepayStatusAfterIncome("repayApplyNo");

        // Verify the results
        assertEquals(RepayStatus.SUCCESS, result);
    }

    @Test
    public void testDealRepayStatusAfterIncome_RepaymentBillServiceGetByRepayApplyNoReturnsNoItems() {
        // Setup
        List<DeductBill> deductBills = Arrays.asList(createTestDeductBill(DeductStatus.RECORD_SUCCESS));
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(deductBills);

        RepayApply repayApply = createTestRepayApply();
        when(repayApplyService.getByBizSerial(Mockito.any(), Mockito.any())).thenReturn(repayApply);

        when(repaymentBillService.getByRepayApplyNo("repayApplyNo", false)).thenReturn(Collections.emptyList());

        // Run the test
        RepayStatus result = repayIncomeService.dealRepayStatusAfterIncome("repayApplyNo");

        // Verify the results
        assertEquals(RepayStatus.SUCCESS, result);
    }

    @Test
    public void testDeductIncome() {
        // Setup
        RepayApply repayApply = createTestRepayApply();

        List<DeductBill> deductBills = Arrays.asList(createTestDeductBill(DeductStatus.INIT));
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(deductBills);

        // Run the test
        repayIncomeService.deductIncome(repayApply);

        // Verify the results
    }

    @Test
    public void testDeductIncome_DeductBillServiceReturnsNoItems() {
        // Setup
        RepayApply repayApply = createTestRepayApply();
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(Collections.emptyList());

        // Run the test
        repayIncomeService.deductIncome(repayApply);

        // Verify the results
    }

    @Test
    public void testRepayIncome() {
        // Setup
        RepayApply repayApply = createTestRepayApply();
        List<RepayTrialRespBo> repayTrialRespBoList = Arrays.asList(
                new RepayTrialRespBo(
                        "stageOrderNo", "jointLoan", 0,
                        Arrays.asList(new RepayTrialRespBo.StagePlanTrialResult(
                                "stageOrderNo", "stagePlanNo", 0, 0,
                                Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)),
                                "repayScene", "rechargeType"
                        )),
                        Arrays.asList(new RepayTrialRespBo.SubOrderResult(
                                "subOrderNo", "subAssetId", 0, 0, 0, 0, 0, 0
                        ))
                )
        );

        List<DeductBill> deductBills = Arrays.asList(createTestDeductBill(DeductStatus.INIT));
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(deductBills);

        // Run the test
        repayIncomeService.repayIncome(repayApply, repayTrialRespBoList);

        // Verify the results
    }

    @Test
    public void testRepayIncome_DeductBillServiceGetByRepayApplyNoReturnsNoItems() {
        // Setup
        RepayApply repayApply = createTestRepayApply();
        List<RepayTrialRespBo> repayTrialRespBoList = Arrays.asList(
                new RepayTrialRespBo(
                        "stageOrderNo", "jointLoan", 0,
                        Arrays.asList(new RepayTrialRespBo.StagePlanTrialResult(
                                "stageOrderNo", "stagePlanNo", 0, 0,
                                Arrays.asList(new PlanComponentInfo(TermComponentType.PRINCIPAL, 0, 0)),
                                "repayScene", "rechargeType"
                        )),
                        Arrays.asList(new RepayTrialRespBo.SubOrderResult(
                                "subOrderNo", "subAssetId", 0, 0, 0, 0, 0, 0
                        ))
                )
        );
        when(deductBillService.getByRepayApplyNo("repayApplyNo")).thenReturn(Collections.emptyList());

        // Run the test
        repayIncomeService.repayIncome(repayApply, repayTrialRespBoList);

        // Verify the results
    }
}