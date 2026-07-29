package cn.caijiajia.repayengineapi.service.deduct.performer;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.DeductQueryResult;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import cn.caijiajia.repayengineapi.integration.CustomercenterClientService;
import cn.caijiajia.repayengineapi.integration.PaymentClientService;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.PaymentResultRespBo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DebitCardDeductPerformerTest {

    @InjectMocks
    private DebitCardDeductPerformer debitCardDeductPerformer;
    @Mock
    private CustomercenterClientService customercenterClientService;
    @Mock
    private PaymentClientService paymentClientService;


    @Test
    public void testDoRepay() {
        // Setup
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

        DeductBill deductBill = new DeductBill(
                "uid", "repayApplyNo", "repaymentBillNo", "deductBillNo",
                PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo",
                DeductStatus.INIT, "deductDesc", "assetBank",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                0, DeductBillType.WARRANTY_FEE, "payInstrumentNo",
                deductBillExtend
        );

        // Configure CustomercenterClientService.getCardByCardNo(...)
        CardBo cardBo = new CardBo(
                "cardBin", 0, "cardName", "cardType", "bankName", "cardId",
                "cardNo", "customerNo", 0, "creditCardDueDate",
                Arrays.asList("value"), "mobile", "uid", "name", 0, "certificateNo"
        );
        when(customercenterClientService.getCardByCardNo("cardNo")).thenReturn(cardBo);

        // Configure PaymentClientService.userPay(...)
        PaymentResultRespBo paymentResultRespBo = new PaymentResultRespBo(
                0, "message", "deductResult", "merchSerial", "thirdPartyChannel",
                "thirdPartySerial", "merchId",
                new PaymentResultRespBo.ShareInfo(
                        "merchantSubject",
                        Arrays.asList(new PaymentResultRespBo.SubShareInfo(
                                "shareCode", "merchId", "merchantSubject", 0L
                        ))
                )
        );
        when(paymentClientService.userPay(any(DeductBill.class), any(CardBo.class)))
                .thenReturn(paymentResultRespBo);

        // Run the test
        DeductQueryResult result = debitCardDeductPerformer.doRepay(deductBill);

        // Verify the results
    }

    @Test
    public void testDoQuery() {
        // Setup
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

        DeductBill deductBill = new DeductBill(
                "uid", "repayApplyNo", "repaymentBillNo", "deductBillNo",
                PayChannel.DOCKING, PayType.TOUTIAO_PAY, 0, 0, "incomeSerialNo",
                DeductStatus.INIT, "deductDesc", "assetBank",
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                0, DeductBillType.WARRANTY_FEE, "payInstrumentNo",
                deductBillExtend
        );

        // Configure PaymentClientService.queryDeductResult(...)
        PaymentResultRespBo paymentResultRespBo = new PaymentResultRespBo(
                0, "message", "deductResult", "merchSerial", "thirdPartyChannel",
                "thirdPartySerial", "merchId",
                new PaymentResultRespBo.ShareInfo(
                        "merchantSubject",
                        Arrays.asList(new PaymentResultRespBo.SubShareInfo(
                                "shareCode", "merchId", "merchantSubject", 0L
                        ))
                )
        );
        when(paymentClientService.queryDeductResult(any(DeductBill.class)))
                .thenReturn(paymentResultRespBo);

        // Run the test
        DeductQueryResult result = debitCardDeductPerformer.doQuery(deductBill);

        // Verify the results
    }
}