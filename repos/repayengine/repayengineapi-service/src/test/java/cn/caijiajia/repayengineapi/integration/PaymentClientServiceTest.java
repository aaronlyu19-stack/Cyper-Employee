package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.resp.*;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.DeductBillExtend;
import cn.caijiajia.repayengineapi.bo.PayContractInfoBo;
import cn.caijiajia.repayengineapi.integration.bo.CardBo;
import cn.caijiajia.repayengineapi.integration.bo.PaymentResultRespBo;
import com.alibaba.fastjson.JSONObject;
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
public class PaymentClientServiceTest {

    @InjectMocks
    private PaymentClientService paymentClientService;
    @Mock
    private PaymentFeignClient paymentFeignClient;

    private DeductBill createTestDeductBill(String payChannel) {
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
                .payContractInfos(Arrays.asList(new PayContractInfoBo("contractNo", payChannel)))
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
    public void testUserPay() {
        // Setup
        DeductBill deductBill = createTestDeductBill("JDPAY");
        CardBo cardBo = new CardBo(
                "cardBin", 0, "cardName", "cardType", "bankName", "cardId",
                "cardNo", "customerNo", 0, "creditCardDueDate",
                Arrays.asList("value"), "mobile", "uid", "name", 0, "certificateNo"
        );

        // Configure PaymentFeignClient.userPayV2(...)
        MerchInfoResp.ShareMerchShare shareMerchShare = new MerchInfoResp.ShareMerchShare();
        shareMerchShare.setMerchId("merchId");
        shareMerchShare.setMerchantSubject("merchantSubject");
        shareMerchShare.setAmount(1L);

        UserPayResultResp userPayResultResp = new UserPayResultResp(
                0, 0, "message", "transResultStatus", 0, "transSerial", "thirdInfo",
                "merchSerial", "transResultCode", Arrays.asList("JDPAY"), "thirdPartySerial",
                "merchId", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                "certificateNo", CertificateType.ID_CARD, "bizSerial",
                new JSONObject(0, false), "merchIdFullParam",
                new MerchInfoResp("merchantSubject", Arrays.asList(shareMerchShare))
        );
        when(paymentFeignClient.userPayV2(any(UserPayFormReq.class))).thenReturn(userPayResultResp);

        // Run the test
        PaymentResultRespBo result = paymentClientService.userPay(deductBill, cardBo);

        // Verify the results
    }

    @Test
    public void testQueryDeductResult() {
        // Setup
        DeductBill deductBill = createTestDeductBill("payChannel");

        // Configure PaymentFeignClient.searchLogV2(...)
        MerchInfoResp.ShareMerchShare shareMerchShare = new MerchInfoResp.ShareMerchShare();
        shareMerchShare.setMerchId("merchId");
        shareMerchShare.setMerchantSubject("merchantSubject");
        shareMerchShare.setAmount(1L);

        TransLogResp transLogResp = new TransLogResp(
                "result", "merchId", "merchSerial", 0, "message", "thirdPartyChannel", 0L,
                new BpmInfoResp(
                        "bpmProcessKey", "bpmOrderNo", "bpmStatus", "submitStatus",
                        new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                        new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                        new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(),
                        new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()
                ),
                new JSONObject(0, false), Arrays.asList("value"), "transSerial", "merchTransSerial",
                new MerchInfoResp("merchantSubject", Arrays.asList(shareMerchShare)),
                "payChannelRespCode", 0, "thirdPartySerial", "transResultCode", "thirdInfo",
                new AppPayTransResp(
                        "uid", "bizSerial", 0, "thirdPartyChannel", "subAppPayChannel",
                        "transSerial", "thirdPartySerial"
                ),
                "specialStatus", "bizSerial", "name", "cardNo", "bankName"
        );
        when(paymentFeignClient.searchLogV2(any(SearchLogForm.class))).thenReturn(transLogResp);

        // Run the test
        PaymentResultRespBo result = paymentClientService.queryDeductResult(deductBill);

        // Verify the results
    }
}