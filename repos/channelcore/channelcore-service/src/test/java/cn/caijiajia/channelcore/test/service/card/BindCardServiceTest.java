package cn.caijiajia.channelcore.test.service.card;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.VcodeWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.Vcode;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentFeignClient;
import cn.caijiajia.channelcore.integration.http.feign.vcode.VcodeDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.bo.card.CardSigningInBo;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.vcode.IVcodeService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.PaymentBindCardCode;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.*;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 12:05:28
 */
@Ignore
public class BindCardServiceTest extends PowerMockBaseTest {
    @InjectMocks
    private BindCardServiceImpl bindCardServiceImpl;

    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private UserInfoLocalService userInfoLocalService;
    @Mock
    private CardFeignClient cardFeignClient;
    @Mock
    private PaymentFeignClient paymentFeignClient;
    @Mock
    private BindCardLocalService bindCardLocalService;
    @Mock
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Mock
    private Configs configs;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private IVcodeService vcodeService;
    @Mock
    private PaymentDelegator paymentDelegator;
    @Mock
    private VcodeDelegator vcodeDelegator;
    @Mock
    private VcodeWrapMapper vcodeWrapMapper;
    @Mock
    private BindCardServiceImpl bindCardService;
    @Mock
    private BizFlowExeService bizFlowExeService;

    @Before
    public void init() {
        JSONObject channelParam = new JSONObject();
        String accessType = "MOBILE";
        channelParam.put("accessTypeList", Lists.newArrayList(accessType));
        channelParam.put("businessType", "API_ASSET");

        BindCard bindCard = new BindCard();
        List<BindCard> bindCards = new ArrayList<>();
        bindCards.add(bindCard);
        try {
            when(configsUtil, "getChannelParam", any()).thenReturn(channelParam);

            when(configsUtil, "getChannelBusinessType", any()).thenReturn("API_ASSET");

            when(bindCardLocalService, "findAllByBankCnAndChannelDESC", any(), any()).thenReturn(bindCards);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void bindCard() throws Exception {
        BindCardInBo cardInBo = new BindCardInBo();
        cardInBo.setCardType("DEBIT");
        bindCardServiceImpl.bindCard(cardInBo);
    }

    @Test
    public void bindCard1() throws Exception {
        BindCardInBo cardInBo = new BindCardInBo();
        cardInBo.setCardType("DEBIT");
        PutCardResp cardResp = new PutCardResp();
        cardResp.setCardId("321");
        when(cardFeignClient, "putCard", any()).thenReturn(cardResp);
        bindCardServiceImpl.bindCard(cardInBo);
    }

    @Test
    public void startBindCardBizFlow() throws Exception {
        JSONObject channelParam = new JSONObject();
        channelParam.put("accessTypeList", Lists.newArrayList());
        channelParam.put("bindCardBizFlowNo", "1111");
        channelParam.put("test", channelParam);

        when(configs, "getChannelParams").thenReturn(channelParam);
        bindCardServiceImpl.startBindCardBizFlow("test", Maps.newHashMap(), new BizContext());
    }

    @Test
    public void setDefaultCard() throws Exception {
        when(userInfoWrapMapper, "queryByCuidAndChannel", any(), any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "updateByPrimaryKeySelective", any()).thenReturn(1);

        bindCardServiceImpl.setDefaultCard("", "", "");
    }

    @Test
    public void verifyCard() throws Exception {
        bindCardServiceImpl.verifyCard(new BindCardInBo());
    }

    @Test
    public void verifyCreditCard() throws Exception {

        when(paymentFeignClient, "bankName", any(), any()).thenReturn(ImmutableMap.of("bankName", "111"));

        bindCardServiceImpl.verifyCreditCard("");
    }

    @Test
    public void sendCardSigningCode() throws Exception {
        List<LendOrder> lendOrderSuccess = new ArrayList<>();
        when(iLendBasicService, "findAllByLendingOrderASC", any(), any()).thenReturn(lendOrderSuccess);
        PreBindDebitCardResp preBindDebitCardResp = new PreBindDebitCardResp();
        preBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient, "preBindDebitCard", any()).thenReturn(preBindDebitCardResp);

        when(bindCardLocalService, "findAllByBankCnAndChannelAndSerialOrderByUpDesc", any(), any(), any()).thenReturn(Lists.newArrayList(new BindCard()));
        BindCardInBo bindCardInBo = new BindCardInBo();
        bindCardInBo.setChannel("PPD");
        bindCardServiceImpl.sendCardSigningCode(new BindCardInBo());
    }

    @Test
    public void sendCardSigningCodeV2() throws Exception {
        List<LendOrder> lendOrderSuccess = new ArrayList<>();
        when(iLendBasicService, "findAllByLendingOrderASC", any(), any()).thenReturn(lendOrderSuccess);
        PreBindDebitCardResp preBindDebitCardResp = new PreBindDebitCardResp();
        preBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient, "preBindDebitCard", any()).thenReturn(preBindDebitCardResp);
        when(bindCardLocalService, "findAllByBankCnAndChannelAndSerialOrderByUpDesc", any(), any(), any()).thenReturn(Lists.newArrayList(new BindCard()));
        TryBindCardResp tryBindCardResp = new TryBindCardResp();
        tryBindCardResp.setHbCode(PaymentBindCardCode.BIND_CARD_TRY_BOUND.getHbCode());
        when(paymentDelegator, "tryBindCard", any()).thenReturn(tryBindCardResp);
        Map<String, Object> result = new HashMap<>();
        result.put("seqNo", UUID.randomUUID().toString());
        when(vcodeDelegator, "sendVCode", any()).thenReturn(result);
        BindCardInBo bindCardInBo = new BindCardInBo();
        bindCardInBo.setChannel("PPD");
        bindCardInBo.setAssetBank(BankEnum.JDJR.name());
        bindCardInBo.setBusinessType(BusinessTypeEnum.API_ASSET.name());
        bindCardInBo.setAssetId("1111");
        bindCardServiceImpl.sendCardSigningCodeV2(bindCardInBo);
    }

    @Test
    public void cardSigning() throws Exception {
        when(bindCardWrapMapper, "queryByCuidAndChannelAndCardNo", any(), any(), any()).thenReturn(new BindCard());

        ResumeBindDebitCardResp resumeBindDebitCardResp = new ResumeBindDebitCardResp();
        resumeBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient, "resumeBindDebitCard", any()).thenReturn(resumeBindDebitCardResp);
        when(userInfoWrapMapper, "queryByCuidAndChannel", any(), any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "updateByPrimaryKeySelective", any()).thenReturn(1);
        when(vcodeService, "getLastVcode", any(), any(), any()).thenReturn(new Vcode());

        BindCard bindCard = new BindCard();
        bindCard.setSignNum(1);
        when(bindCardWrapMapper, "findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc", any(), any(), any())
                .thenReturn(bindCard);
        HttpReqContextLocal.creation();
        bindCardServiceImpl.cardSigning(new CardSigningInBo());
    }

    @Test
    public void cardSigningV2() throws Exception {
        when(bindCardWrapMapper, "queryByCuidAndChannelAndCardNo", any(), any(), any()).thenReturn(new BindCard());
        ResumeBindDebitCardResp resumeBindDebitCardResp = new ResumeBindDebitCardResp();
        resumeBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient, "resumeBindDebitCard", any()).thenReturn(resumeBindDebitCardResp);
        when(userInfoWrapMapper, "queryByCuidAndChannel", any(), any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "updateByPrimaryKeySelective", any()).thenReturn(1);
        when(vcodeService, "getLastVcode", any(), any(), any())
                .thenAnswer(invocationOnMock -> {
                    Vcode vcode = new Vcode();
                    vcode.setSeqNo("PAYMENT_11111");
                    return vcode;
                });
        when(bindCardWrapMapper, "findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc", any(), any(), any())
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setSignNum(1);
                    return bindCard;
                });
        Mockito.when(paymentDelegator.confirmBindCard(any()))
                        .thenAnswer(invocationOnMock -> {
                            ConfirmBindCardResp confirmBindCardResp = new ConfirmBindCardResp();
                            confirmBindCardResp.setCardId("1111");
                            confirmBindCardResp.setTransStatus(TransStatus.SUCCESS.name());
                            return confirmBindCardResp;
                        });
        HttpReqContextLocal.creation();
        bindCardServiceImpl.cardSigningV2(new CardSigningInBo());
    }

    @Test
    public void cardSigningV2Vcode() throws Exception {

        when(bindCardWrapMapper, "queryByCuidAndChannelAndCardNo", any(), any(), any()).thenReturn(new BindCard());
        ResumeBindDebitCardResp resumeBindDebitCardResp = new ResumeBindDebitCardResp();
        resumeBindDebitCardResp.setStatus(SignCardResultCode.SUCCESS);
        when(signDebitCardFeignClient, "resumeBindDebitCard", any()).thenReturn(resumeBindDebitCardResp);
        when(userInfoWrapMapper, "queryByCuidAndChannel", any(), any()).thenReturn(new UserInfo());
        when(userInfoLocalService, "updateByPrimaryKeySelective", any()).thenReturn(1);
        when(vcodeService, "getLastVcode", any(), any(), any()).thenAnswer(invocationOnMock -> {
            Vcode vcode = new Vcode();
            vcode.setSeqNo("VCODE_11111");
            return vcode;
        });
        when(bindCardWrapMapper, "findOneByChanAndCidAndBankCnIsNotSignOrderByUpDesc", any(), any(), any())
                .thenAnswer(invocationOnMock -> {
                    BindCard bindCard = new BindCard();
                    bindCard.setSignNum(1);
                    return bindCard;
                });
        Mockito.when(vcodeService.verifyCodeV2(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> true);
        Mockito.when(paymentDelegator.confirmNoCodeBindCard(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = new ConfirmNoCodeBindCardResp();
                    confirmNoCodeBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
                    confirmNoCodeBindCardResp.setCardId("111");
                    return confirmNoCodeBindCardResp;
                });
        HttpReqContextLocal.creation();
        bindCardServiceImpl.cardSigningV2(new CardSigningInBo());
    }
}

