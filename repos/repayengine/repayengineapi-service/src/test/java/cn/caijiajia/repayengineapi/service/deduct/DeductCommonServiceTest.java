package cn.caijiajia.repayengineapi.service.deduct;

import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import cn.caijiajia.repayengineapi.integration.bo.PlanComponentInfo;
import cn.caijiajia.repayengineapi.integration.bo.RepayTrialRespBo;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DeductCommonServiceTest {
    @InjectMocks
    private DeductCommonService deductCommonService;
    @Mock
    private DeductBillService deductBillService;
    @Mock
    private GrayApiConfigs grayApiConfigs;

    private DeductBill createTestDeductBill() {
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
                PayChannel.DOCKING, PayType.DEBIT_CARD, 0, 0, "incomeSerialNo",
                DeductStatus.INIT, "deductDesc", "assetBank",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                0, DeductBillType.WARRANTY_FEE, "payInstrumentNo",
                deductBillExtend
        );
    }

    @Test
    public void testDoDeducting() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

        // Run the test
        deductCommonService.doDeducting(deductBill);

        // Verify the results
        verify(deductBillService).updateAmountAndStatus("deductBillNo", 0, DeductStatus.DEDUCTING);
    }

    @Test
    public void testDoQueryDeductResult() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

        // Run the test
        deductCommonService.doQueryDeductResult(deductBill);

    }

    @Test
    public void testSplitAmount() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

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
        when(grayApiConfigs.getXdRepayengineOwnSubAssetIdList()).thenReturn(Arrays.asList("value"));

        // Run the test
        deductCommonService.splitAmount(deductBill, repayTrialRespBoList);

        // Verify the results
        verify(deductBillService).updateByDeductBillNo(any(DeductBill.class));
    }

    @Test
    public void testSplitAmount_GrayApiConfigsReturnsNoItems() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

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
        when(grayApiConfigs.getXdRepayengineOwnSubAssetIdList()).thenReturn(Collections.emptyList());

        // Run the test
        deductCommonService.splitAmount(deductBill, repayTrialRespBoList);

        // Verify the results
        verify(deductBillService).updateByDeductBillNo(any(DeductBill.class));
    }
}