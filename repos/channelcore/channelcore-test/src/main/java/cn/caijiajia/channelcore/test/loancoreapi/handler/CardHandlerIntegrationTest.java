package cn.caijiajia.channelcore.test.loancoreapi.handler;

import cn.caijiajia.channelcore.test.loancoreapi.BaseIntegrationTest;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.*;
import cn.caijiajia.channelcoreapi.api.handler.card.*;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import cn.caijiajia.channelcoreapi.constants.card.DefaultCardType;
import cn.caijiajia.channelcoreapi.integration.customercenter.impl.HbCustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.integration.paymentengine.impl.HbPaymentEngineDelegator;
import cn.caijiajia.channelcoreapi.processor.bindcard.BaseBindCardProcess;
import cn.caijiajia.channelcoreapi.service.card.CardService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.hutool.core.util.IdUtil;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CardHandlerIntegrationTest extends BaseIntegrationTest {
    @Autowired
    private BindCardApiHandlerImpl bindCardApiHandler;
    @Autowired
    private ConfirmCardApiHandlerImpl confirmCardApiHandler;
    @Autowired
    private CheckAndBindCardApiHandlerImpl checkAndBindCardApiHandler;
    @Mock
    private UserService userService;
    @Autowired
    private HbPaymentEngineDelegator hbPaymentEngineDelegator;
    @Autowired
    private HbCustomerCenterDelegator hbCustomerCenterDelegator;
    @Autowired
    private List<BaseBindCardProcess> cardProcesses;
    @Autowired
    private QueryBindCardApiHandlerImpl queryBindCardApiHandler;
    @Autowired
    private CardService cardService;
    @Autowired
    private QuerySupportBankApiHandlerImpl supportCardApiHandler;
    @Autowired
    private SetDefaultCardApiHandlerImpl setDefaultCardApiHandler;
    @Autowired
    private SyncCardAgreementNoApiHandlerImpl syncCardAgreementNoApiHandler;
    @Autowired
    private UnBindCardApiHandlerImpl unBindCardApiHandler;

    private void mockTest() {
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.of(IdUtil.fastSimpleUUID()));
        cardProcesses.forEach(it -> it.setUserService(userService));
        // payemnt绑卡接口
        final BindCardFeignClient bindCardFeignClient = mock(BindCardFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "bindCardFeignClient", bindCardFeignClient);
        final TryBindCardResp bind = super.parseObject("card/base_bind_card_submit_bo.json", TryBindCardResp.class);
        when(bindCardFeignClient.tryBindCard(any())).thenReturn(bind);

        // 无码绑卡
        final ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = super.parseObject("card/confirm_no_code_bind_card_bo.json", ConfirmNoCodeBindCardResp.class);
        when(bindCardFeignClient.confirmNoCodeBindCard(any())).thenReturn(confirmNoCodeBindCardResp);

        // 静默绑卡
        when(bindCardFeignClient.noCodeBindCard(any())).thenReturn(confirmNoCodeBindCardResp);

        // 解绑卡
        final UnBindCardFeignClient unBindCardFeignClient = mock(UnBindCardFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "unBindCardFeignClient", unBindCardFeignClient);
        final cn.caijiajia.paymentengine.common.response.UnBindCardResp unBindCardResp = super.parseObject("card/base_card_bo.json", cn.caijiajia.paymentengine.common.response.UnBindCardResp.class);
        when(unBindCardFeignClient.unBindCard(any())).thenReturn(unBindCardResp);

        // 获取支持的银行列表
        final BankDataFeignClient bankDataFeignClient = mock(BankDataFeignClient.class);
        ReflectionTestUtils.setField(hbPaymentEngineDelegator, "bankDataFeignClient", bankDataFeignClient);
        final List<BankInfoQueryResp> queryResps = super.parseArray("card/base_bank_list.json", BankInfoQueryResp.class);
        when(bankDataFeignClient.getBankList(any())).thenReturn(queryResps);

        // 绑卡确认
        ConfirmBindCardResp confirmBindCardResp = super.parseObject("card/base_bind_card_confirm_bo.json", ConfirmBindCardResp.class);
        when(bindCardFeignClient.confirmBindCard(any())).thenReturn(confirmBindCardResp);

        // 设置默认卡
        final BaseResp defaultCardResp = super.parseObject("card/base_card_bo.json", BaseResp.class);
        when(bindCardFeignClient.bindDefaultCard(any())).thenReturn(defaultCardResp);

        // 获取绑卡列表
        CustomerCardFeignClient customerCardFeignClient = mock(CustomerCardFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerCardFeignClient", customerCardFeignClient);


        List<CardWrapperResp> cardList = super.parseArray("card/base_card_list.json", CardWrapperResp.class);
        ResponseData<List<CardWrapperResp>> listResponseData = new ResponseData<List<CardWrapperResp>>();
        listResponseData.setCode(CodeEnum.SUCCESS.getCode());
        listResponseData.setData(cardList);
        when(customerCardFeignClient.getCardByUid(any(), any(), any(), any(), any())).thenReturn(listResponseData);

    }

    @Test
    public void testQueryCard(){
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.of(IdUtil.fastSimpleUUID()));
        cardService.setUserService(userService);
        mockTest();
        QueryBindCardReq bindCardReq = new QueryBindCardReq();
        bindCardReq.setCuid("CU" + IdUtil.fastUUID());
        bindCardReq.setChannel("hb");
        QueryBindCardResp handle = queryBindCardApiHandler.handle(bindCardReq);
        Assertions.assertNotNull(handle);
        Assertions.assertTrue(!handle.getBankCardList().isEmpty());
    }

    @Test
    public void querySupportCardList(){
        when(userService.getUid(any(), any(), any())).thenReturn(Optional.of(IdUtil.fastSimpleUUID()));
        cardService.setUserService(userService);
        mockTest();
        QuerySupportBankReq bindCardReq = new QuerySupportBankReq();
        bindCardReq.setCuid("CU" + IdUtil.fastUUID());
        bindCardReq.setChannel("hb");
        QuerySupportBankResp handle = supportCardApiHandler.handle(bindCardReq);
        Assertions.assertNotNull(handle);
        Assertions.assertTrue(!handle.getBankList().isEmpty());
    }


    @Test
    public void testBindConfirmSetDefaultCard() {
        when(userService.getUidOrThrow(any(), any(), any())).thenReturn(IdUtil.fastSimpleUUID());
        cardService.setUserService(userService);
        mockTest();
        BindCardReq bindCardReq = new BindCardReq();
//        bindCardReq.setBankCardNo("BC" + IdUtil.getSnowflakeNextIdStr());
        bindCardReq.setBankCardNo("BC1894290172204437500011");
        bindCardReq.setCardType(CardTypeEnum.DEBIT);
        bindCardReq.setBindScene(BindCardScene.BIND_CARD);
        bindCardReq.setChannel("hb");
        bindCardReq.setChannelBindCardSerial("S" + IdUtil.fastSimpleUUID());
        bindCardReq.setChannelCreditSerial("CS" + IdUtil.fastSimpleUUID());
        bindCardReq.setCuid("CU" + IdUtil.fastUUID());
        bindCardReq.setIdentificationNo("I" + IdUtil.getSnowflakeNextIdStr());
        bindCardReq.setChannelLoanId("CL001");
        bindCardReq.setMobile("13611799220");
        bindCardReq.setUserName("testName");
        BindCardResp handle = bindCardApiHandler.handle(bindCardReq);
        Assertions.assertNotNull(handle);

        BindCardConfirmReq confirmReq = new BindCardConfirmReq();
        confirmReq.setCuid(bindCardReq.getCuid());
        confirmReq.setChannel(bindCardReq.getChannel());
        confirmReq.setChannelBindCardSerial(bindCardReq.getChannelBindCardSerial());
        confirmReq.setTransSerial(handle.getTransSerial());
        confirmReq.setVerifyCode("123456");
        confirmReq.setChannelLoanId("CC002");
        confirmReq.setChannelRepaySerial("CR001");
        BindCardConfirmResp confirmResp = confirmCardApiHandler.handle(confirmReq);

        SetDefaultCardReq cardReq = new SetDefaultCardReq();
        cardReq.setCuid(confirmReq.getCuid());
        cardReq.setChannel("hb");
        cardReq.setChangeDefaultCardSerial("D" + IdUtil.fastSimpleUUID());
        cardReq.setBankCardNo(bindCardReq.getBankCardNo());
        cardReq.setDefaultCardType(DefaultCardType.REPAY);

        SetDefaultCardResp defaultCardResp = setDefaultCardApiHandler.handle(cardReq);
        Assertions.assertNotNull(defaultCardResp);
        Assertions.assertNotNull(defaultCardResp.getChangeDefaultCardStatus());

    }

    @Test
    public void testUnBindCard() {
        when(userService.getUidOrThrow(any(), any(), any())).thenReturn(IdUtil.fastSimpleUUID());
        cardService.setUserService(userService);
        mockTest();

        CustomerCardFeignClient customerCardFeignClient = mock(CustomerCardFeignClient.class);
        ReflectionTestUtils.setField(hbCustomerCenterDelegator, "customerCardFeignClient", customerCardFeignClient);
        List<CardWrapperResp> cardList = super.parseArray("card/un_bind_card_list_bo.json", CardWrapperResp.class);
        ResponseData<List<CardWrapperResp>> listResponseData = new ResponseData<List<CardWrapperResp>>();
        listResponseData.setCode(CodeEnum.SUCCESS.getCode());
        listResponseData.setData(cardList);
        when(customerCardFeignClient.getCardByUid(any(), any(), any(), any(), any())).thenReturn(listResponseData);

        BindCardReq bindCardReq = new BindCardReq();
//        bindCardReq.setBankCardNo("BC" + IdUtil.getSnowflakeNextIdStr());
        bindCardReq.setBankCardNo("BC18942901722044375000");
        bindCardReq.setCardType(CardTypeEnum.DEBIT);
        bindCardReq.setBindScene(BindCardScene.BIND_CARD);
        bindCardReq.setChannel("hb");
        bindCardReq.setChannelBindCardSerial("S" + IdUtil.fastSimpleUUID());
        bindCardReq.setChannelCreditSerial("CS" + IdUtil.fastSimpleUUID());
        bindCardReq.setCuid("CU" + IdUtil.fastUUID());
        bindCardReq.setIdentificationNo("I" + IdUtil.getSnowflakeNextIdStr());
        bindCardReq.setChannelLoanId("CL001");
        bindCardReq.setMobile("13611799220");
        bindCardReq.setUserName("testName");
        BindCardResp handle = bindCardApiHandler.handle(bindCardReq);
        Assertions.assertNotNull(handle);

        BindCardConfirmReq confirmReq = new BindCardConfirmReq();
        confirmReq.setCuid(bindCardReq.getCuid());
        confirmReq.setChannel(bindCardReq.getChannel());
        confirmReq.setChannelBindCardSerial(bindCardReq.getChannelBindCardSerial());
        confirmReq.setTransSerial("TS" + IdUtil.fastSimpleUUID());
        confirmReq.setVerifyCode("123456");
        confirmReq.setChannelLoanId("CC002");
        confirmReq.setChannelRepaySerial("CR001");
        BindCardConfirmResp confirmResp = confirmCardApiHandler.handle(confirmReq);

        ChannelUnBindCardReq channelUnBindCardReq = new ChannelUnBindCardReq();
        channelUnBindCardReq.setUnBindCardSerial("UN" + IdUtil.fastSimpleUUID());
        channelUnBindCardReq.setBankCardNo(bindCardReq.getBankCardNo());
        channelUnBindCardReq.setChannel(bindCardReq.getChannel());
        channelUnBindCardReq.setCuid(bindCardReq.getCuid());
        channelUnBindCardReq.setChannelCreditSerial(bindCardReq.getChannelCreditSerial());

        // 解绑卡
        UnBindCardResp unBindCardResp = unBindCardApiHandler.handle(channelUnBindCardReq);
        Assertions.assertNotNull(unBindCardResp);
        Assertions.assertNotNull(unBindCardResp.getUnBindCardStatus());

    }

    @Test
    public void testSyncCardAgreement() {
        when(userService.getUidOrThrow(any(), any(), any())).thenReturn(IdUtil.fastSimpleUUID());
        cardService.setUserService(userService);
        mockTest();

        SyncCardAgreementNoReq syncCardAgreementNoReq = new SyncCardAgreementNoReq();
        syncCardAgreementNoReq.setBankCardNo("BC" + IdUtil.getSnowflakeNextIdStr());
        syncCardAgreementNoReq.setChannel("hb");
        syncCardAgreementNoReq.setChannelBindCardSerial("S" + IdUtil.fastSimpleUUID());
        syncCardAgreementNoReq.setChannelCreditSerial("CS" + IdUtil.fastSimpleUUID());
        syncCardAgreementNoReq.setCuid("CU" + IdUtil.fastUUID());
        syncCardAgreementNoReq.setIdentificationNo("I" + IdUtil.getSnowflakeNextIdStr());
        syncCardAgreementNoReq.setMobile("13611799220");
        syncCardAgreementNoReq.setUserName("testName");
        syncCardAgreementNoReq.setContractNo("A" + IdUtil.getSnowflakeNextIdStr());
        syncCardAgreementNoReq.setCardType(CardTypeEnum.DEBIT);
        syncCardAgreementNoReq.setMerchId("M" + IdUtil.getSnowflakeNextIdStr());
        syncCardAgreementNoReq.setPayChannel(ThirdPartyChannel.ALIPAY.name());

        SyncCardAgreementNoResp syncCardAgreementNoResp =  syncCardAgreementNoApiHandler.handle(syncCardAgreementNoReq);
        Assertions.assertNotNull(syncCardAgreementNoResp);
        Assertions.assertNotNull(syncCardAgreementNoResp.getBindStatus());

    }

    @Test
    public void testCheckAndBindCardApiHandlerImpl() {
        when(userService.getUidOrThrow(any(), any(), any())).thenReturn(IdUtil.fastSimpleUUID());
        cardService.setUserService(userService);
        mockTest();
        CheckBindCardReq checkBindCardReq = new CheckBindCardReq();
//        bindCardReq.setBankCardNo("BC" + IdUtil.getSnowflakeNextIdStr());
        checkBindCardReq.setBankCardNo("BC1894290172204437500011");
        checkBindCardReq.setCardType(CardTypeEnum.DEBIT);
        checkBindCardReq.setBindScene(BindCardScene.LEND);
        checkBindCardReq.setChannel("hb");
        checkBindCardReq.setChannelBindCardSerial("S" + IdUtil.fastSimpleUUID());
        checkBindCardReq.setCuid("CU" + IdUtil.fastUUID());
        BindCardResp handle = checkAndBindCardApiHandler.handle(bindCardReq);
        Assertions.assertNotNull(handle);

        BindCardConfirmReq confirmReq = new BindCardConfirmReq();
        confirmReq.setCuid(bindCardReq.getCuid());
        confirmReq.setChannel(bindCardReq.getChannel());
        confirmReq.setChannelBindCardSerial(bindCardReq.getChannelBindCardSerial());
        confirmReq.setTransSerial(handle.getTransSerial());
        confirmReq.setVerifyCode("123456");
        confirmReq.setChannelLoanId("CC002");
        confirmReq.setChannelRepaySerial("CR001");
        BindCardConfirmResp confirmResp = confirmCardApiHandler.handle(confirmReq);

        SetDefaultCardReq cardReq = new SetDefaultCardReq();
        cardReq.setCuid(confirmReq.getCuid());
        cardReq.setChannel("hb");
        cardReq.setChangeDefaultCardSerial("D" + IdUtil.fastSimpleUUID());
        cardReq.setBankCardNo(bindCardReq.getBankCardNo());
        cardReq.setDefaultCardType(DefaultCardType.REPAY);

        SetDefaultCardResp defaultCardResp = setDefaultCardApiHandler.handle(cardReq);
        Assertions.assertNotNull(defaultCardResp);
        Assertions.assertNotNull(defaultCardResp.getChangeDefaultCardStatus());

    }
}
