package cn.caijiajia.repayengineapi.service.deduct.performer;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;


@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class OfflinePayDeductPerformerTest {

    @InjectMocks
    private OfflinePayDeductPerformer offlinePayDeductPerformer;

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
                PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo",
                DeductStatus.INIT, "deductDesc", "assetBank",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                0, DeductBillType.WARRANTY_FEE, "payInstrumentNo",
                deductBillExtend
        );
    }

    @Test
    public void testDoRepay() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

        // Run the test
        DeductQueryResult result = offlinePayDeductPerformer.doRepay(deductBill);

        // Verify the results
    }

    @Test
    public void testDoQuery() {
        // Setup
        DeductBill deductBill = createTestDeductBill();

        // Run the test
        DeductQueryResult result = offlinePayDeductPerformer.doQuery(deductBill);

        // Verify the results
    }
}