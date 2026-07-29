package cn.caijiajia.paymentengine.service.sign;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.resp.BizFlowStackTrace;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.common.resp.PageNodeResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.sign.impl.SignContractServiceImpl;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;
import java.util.function.Supplier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 单测
 *
 * @author: wuqingwu
 * @create: 2025/04/15 15:39
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class SignContractServiceImplTest {

    @InjectMocks
    private SignContractServiceImpl signContractService;
    @Mock
    private ICardTransService cardTransService;
    @Mock
    private PaymentEngineConfigFunctions configFunctions;
    @Mock
    private PaymentBindCardPerformerImpl paymentBindCardPerformer;
    @Mock
    private BizSystemTriggerService bizSystemTriggerService;

    @Test
    public void testTrySignContract() {
        // Setup
        final TrySignContractReq trySignContractReq = new TrySignContractReq("bizSerial", "cardNo", CertificateType.ID_CARD, "certificateNo", "userName", "bankMobile", SceneCodeEnum.HB_OPEN, "MSXJ", BusinessTypeEnum.CREDIT_TRANSACTION, "requestSource", new HashMap<>());

        Mockito.when(cardTransService.insert(any())).thenReturn(true);
        Mockito.when(paymentBindCardPerformer.tryBindCard(any())).thenReturn(BindCardResult.builder().result(ChannelBindCardResult.SUCCESS).build());

        final TrySignContractResp result = signContractService.trySignContract(trySignContractReq);
        Assert.assertEquals("PROCESSING",result.getTransStatus());
    }

    @Test
    public void testComfirmSignContract() {
        // Setup
        final ComfirmSignContractReq comfirmSignContract = new ComfirmSignContractReq("bizSerial", "verifyValue");
        //不存在场景
        Mockito.when(cardTransService.getByBizSerial(any())).thenReturn(null);
        signContractService.comfirmSignContract(comfirmSignContract);

        //验证成功
        Mockito.when(cardTransService.getByBizSerial(any())).thenReturn(CardTrans.builder().build());
        Mockito.when(paymentBindCardPerformer.confirmBindCard(any())).thenReturn(BindCardResult.builder().result(ChannelBindCardResult.SUCCESS).build());

        // Run the test
        final ComfirmSignContractResp result = signContractService.comfirmSignContract(comfirmSignContract);
        Assert.assertEquals("VERIFIED_SUCCESS",result.getVerifyStatus());
    }

    @Test
    public void testRefreshSignCard() {
        // Setup
        final RefreshSignCardReq refreshSignCardReq = new RefreshSignCardReq("uid", Arrays.asList("value"));

        //
        final List<CardTrans> cardTrans = Arrays.asList(new CardTrans("uid", "bizSerial", "transSerial", SceneCodeEnum.HB_OPEN, "subSceneCode", "bankCode", "cardNo", CardTypeEnum.CREDIT, "userName", CertificateType.ID_CARD, "certificateNo", "bankMobile", BankEnum.BOSC, "assetId", TransTypeEnum.BIND_CARD, SignCardTypeEnum.ORDINARY, TransChannelEnum.PAYMENT, PayChannelEnum.ALLINPAY, Function.BALANCE_TRANSFER, BusinessTypeEnum.CREDIT_TRANSACTION, TransStatus.PROCESSING, "statusDesc", TransTagEnum.SIGN_SUCCESS, "cardId", "bindSerial", "bankName", "outerOrderNo", "requestSource", 0, new HashMap<>(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime()));
        when(cardTransService.getByBizSerialList(Arrays.asList("value"))).thenReturn(cardTrans);

        //
        BizSystemBo bizSystemBo = new BizSystemBo();
        BizflowResp<RefreshSignCardContext> bizflowResp = new BizflowResp<>();
        bizflowResp.setResult(BizFlowStatus.SUCCESS);
        bizSystemBo.setBizflowResp(bizflowResp);
        when(bizSystemTriggerService.dealSystemPlanV2(any(), any())).thenReturn(bizSystemBo);
        try {
            signContractService.refreshSignCard(refreshSignCardReq);
        }catch (Exception e){

        }

    }
}
