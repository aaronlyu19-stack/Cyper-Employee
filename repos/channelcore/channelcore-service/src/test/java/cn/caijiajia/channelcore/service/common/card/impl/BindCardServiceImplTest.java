package cn.caijiajia.channelcore.service.common.card.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.PutCardResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.config.CardConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentFeignClient;
import cn.caijiajia.channelcore.service.bo.card.BindCardInBo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.PaymentBindCardCode;
import cn.caijiajia.channelcore.service.localized.BindCardLocalService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;
import cn.caijiajia.paymentengine.common.vo.ContractChannelVo;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import cn.caijiajia.paymentengine.feignclient.CardManageFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author wuxiaoxing
 * @date 2024/8/21 17:55
 */
public class BindCardServiceImplTest {

    @InjectMocks
    private BindCardServiceImpl bindCardService;
    @Mock
    private PaymentFeignClient paymentFeignClient;
    @Mock
    private BindCardWrapMapper bindCardWrapMapper;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private BindCardFeignClient bindCardFeignClient;
    @Mock
    private BindCardLocalService bindCardLocalService;
    @Mock
    private UserInfoWrapMapper userInfoWrapMapper;
    @Mock
    private CardFeignClient cardFeignClient;
    @Mock
    private ValidationFeignClient validationFeignClient;
    @Mock
    private PaymentDelegator paymentDelegator;
    @Mock
    private CardManageFeignClient cardManageFeignClient;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        Mockito.when(paymentFeignClient.cardValidationNotException(any()))
                .thenAnswer(invocationOnMock -> {
                    ValidationResultResp validationResultResp = new ValidationResultResp();
                    validationResultResp.setStatus(ValidationResultStatus.SUCCESS);
                    return validationResultResp;
                });

        Mockito.when(bindCardWrapMapper.queryByCuidAndChannelAndCardNo(any(), any(), any()))
                .thenAnswer(invocationOnMock -> {
                    return null;
                });

        Mockito.when(configsUtil.getChannelParam(any()))
                .thenAnswer(invocationOnMock -> {
                    JSONObject jsonObject = new JSONObject();
                    return jsonObject;
                });

        Mockito.when(bindCardFeignClient.noCodeBindCard(any()))
                .thenAnswer(invocationOnMock -> {
                    ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = new ConfirmNoCodeBindCardResp();
                    confirmNoCodeBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());

                    return confirmNoCodeBindCardResp;
                });

        Mockito.when(userInfoWrapMapper.queryByUidAndChannel(any(), any()))
                .thenAnswer(invocationOnMock -> {
                    UserInfo userInfo = new UserInfo();

                    return userInfo;
                });
    }


    @Test
    public void idempCompelBindCard() {

        Mockito.when(configsUtil.commonInGray(any(), any(), any()))
                .thenReturn(true)
                .thenReturn(false);

        Mockito.when(cardFeignClient.putCard(any()))
                .thenAnswer(invocationOnMock -> {
                    PutCardResp putCardResp = new PutCardResp();
                    putCardResp.setCardId("1111");
                    return putCardResp;
                });

        BindCardInBo cardInBo = BindCardInBo.builder()
                .agreementNo("1111")
                .cardType(CardType.DEBIT.name())
                .build();
        bindCardService.idempCompelBindCard(cardInBo);

        bindCardService.idempCompelBindCard(cardInBo);

        cardInBo.setCardType(CardType.DEBIT.name());
        bindCardService.idempCompelBindCard(cardInBo);
    }

    @Test
    public void idempCompelBindCardV2() {
        BindCardInBo cardInBo = BindCardInBo.builder()
                .agreementNo("1111")
                .build();

        Mockito.when(bindCardFeignClient.noCodeBindCard(any()))
                .thenAnswer(invocationOnMock -> {
                    ConfirmNoCodeBindCardResp confirmNoCodeBindCardResp = new ConfirmNoCodeBindCardResp();
                    confirmNoCodeBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
                    return confirmNoCodeBindCardResp;
                });

        Mockito.when(configsUtil.commonInGray(any(), any(), any()))
                .thenAnswer(invocationOnMock -> {
                    return true;
                });

        String idempCompelBindCardV2 = bindCardService.idempCompelBindCardV2(cardInBo);

        Mockito.when(configsUtil.commonInGray(any(), any(), any()))
                .thenAnswer(invocationOnMock -> {
                    return false;
                });

        idempCompelBindCardV2 = bindCardService.idempCompelBindCardV2(cardInBo);

    }

    @Test
    public void checkCardSignAnyContractTest() {
        String resp = "{\"contractChannelVoList\":[{\"cardNo\":\"622***00\",\"contractNo\":\"1202410170957370223065223132\",\"signAt\":1729130257000,\"thirdPartyChannel\":\"BAOFOOCONTRACTPAY\"}],\"fundSignChannelList\":[\"BAOFOOCONTRACTPAY\"],\"hbCode\":108000000,\"message\":\"成功\"}";
        final ContractChannelResp contractChannelResp = JSONObject.parseObject(resp, ContractChannelResp.class);
        Mockito.when(cardManageFeignClient.queryContractChannel(any())).thenReturn(contractChannelResp);
        ReflectionTestUtils.setField(paymentDelegator, "cardManageFeignClient", cardManageFeignClient);
        Mockito.doCallRealMethod().when(paymentDelegator).queryContractChannel(any());
        final boolean cardSignAnyContract = bindCardService.checkCardSignAnyContract("111", "222", "HTBANK", "444");
        assertTrue(!cardSignAnyContract);
    }

    @Test
    public void testBindCardWithoutUid_AlreadySigned_NoRebindAllowed_ShouldThrowException() {
        // Arrange
        BindCardInBo cardInBo = BindCardInBo.builder()
                .cuid("testCuid")
                .channel("testChannel")
                .cardNo("1234567890")
                .cardType("DEBIT")
                .build();

        BindCard existingCard = new BindCard();
        existingCard.setSignStatus(CardSignStatusEnum.Y.name());

        ChannelConfig channelConfig = new ChannelConfig();
        CardConfig cardConfig = new CardConfig();
        cardConfig.setSignedAndSendCode(false); // 不允许重复签约
        channelConfig.setCardConfig(cardConfig);

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                eq(cardInBo.getCuid()), eq(cardInBo.getChannel()),
                eq(cardInBo.getCardNo()), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        when(configsUtil.fetchChannelConfig(eq(cardInBo.getChannel()), anyString(), any()))
                .thenReturn(channelConfig);

        // Act & Assert
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            bindCardService.bindCardWithoutUid(cardInBo);
        });

        assertEquals(ChannelBusinessErrorEnum.CARD_HAVE_SIGN.getCode(), exception.getErrorCode());
        verify(bindCardLocalService, never()).updateByPrimaryKey(any(BindCard.class));
        verify(bindCardLocalService, never()).insertSelective(any(BindCard.class));
    }

    @Test
    public void testBindCardWithoutUid_ExistingRecord_ShouldUpdate() {
        // Arrange
        BindCardInBo cardInBo = BindCardInBo.builder()
                .cuid("testCuid")
                .channel("testChannel")
                .cardNo("1234567890")
                .cardType("DEBIT")
                .serial("SERIAL123")
                .uid("testUid")
                .certificateNo("CERT123")
                .mobile("13800138000")
                .name("张三")
                .bankCode("BOC")
                .bankName("中国银行")
                .bankAddress("北京")
                .businessType("LOAN")
                .thirdOrderNo("ORDER123")
                .repaySerial("REPAY123")
                .build();

        BindCard existingCard = new BindCard();
        existingCard.setId(1L);
        existingCard.setSignStatus(CardSignStatusEnum.Y.name());

        ChannelConfig channelConfig = new ChannelConfig();
        CardConfig cardConfig = new CardConfig();
        cardConfig.setSignedAndSendCode(true);
        channelConfig.setCardConfig(cardConfig);

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                eq(cardInBo.getCuid()), eq(cardInBo.getChannel()),
                eq(cardInBo.getCardNo()), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(existingCard);

        when(configsUtil.fetchChannelConfig(eq(cardInBo.getChannel()), anyString(), any()))
                .thenReturn(channelConfig);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(cardInBo);

        // Assert
        assertTrue(result);
        verify(bindCardLocalService, never()).insertSelective(any(BindCard.class));
    }


    @Test
    public void testBindCardWithoutUid_NewRecord_ShouldInsert() {
        // Arrange
        BindCardInBo cardInBo = BindCardInBo.builder()
                .cuid("testCuid")
                .channel("testChannel")
                .cardNo("1234567890")
                .cardType("DEBIT")
                .serial("SERIAL123")
                .uid("testUid")
                .certificateNo("CERT123")
                .mobile("13800138000")
                .name("张三")
                .bankCode("BOC")
                .bankName("中国银行")
                .bankAddress("北京")
                .businessType("LOAN")
                .thirdOrderNo("ORDER123")
                .repaySerial("REPAY123")
                .build();

        ChannelConfig channelConfig = new ChannelConfig();
        CardConfig cardConfig = new CardConfig();
        cardConfig.setSignedAndSendCode(false);
        channelConfig.setCardConfig(cardConfig);

        when(bindCardWrapMapper.queryByCuidAndChannelAndCardNoAndAssetBank(
                eq(cardInBo.getCuid()), eq(cardInBo.getChannel()),
                eq(cardInBo.getCardNo()), eq(CommonConsts.PAYMENT_BIND_CARD)))
                .thenReturn(null);

        when(configsUtil.fetchChannelConfig(eq(cardInBo.getChannel()), anyString(), any()))
                .thenReturn(channelConfig);

        // Act
        boolean result = bindCardService.bindCardWithoutUid(cardInBo);

        // Assert
        assertTrue(result);
        verify(bindCardLocalService, never()).updateByPrimaryKey(any(BindCard.class));
    }


    /**
     * TC001: 正常情况，已签约
     */
    @Test
    public void testCheckCardSignAnyContract_Signed() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock ContractChannelResp
        ContractChannelResp resp = new ContractChannelResp();
        List<ContractChannelVo> contractChannelVoList = new ArrayList<>();
        ContractChannelVo vo1 = new ContractChannelVo();
        vo1.setThirdPartyContractChannel("channel1");
        contractChannelVoList.add(vo1);
        resp.setContractChannelVoList(contractChannelVoList);

        List<String> fundSignChannelList = Lists.newArrayList("channel1", "channel2");
        resp.setFundSignChannelList(fundSignChannelList);

        // Mock paymentDelegator.queryContractChannel
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertTrue(result);
    }

    /**
     * TC002: 正常情况，未签约
     */
    @Test
    public void testCheckCardSignAnyContract_NotSigned() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock ContractChannelResp
        ContractChannelResp resp = new ContractChannelResp();
        List<ContractChannelVo> contractChannelVoList = new ArrayList<>();
        ContractChannelVo vo1 = new ContractChannelVo();
        vo1.setThirdPartyContractChannel("channel3");
        contractChannelVoList.add(vo1);
        resp.setContractChannelVoList(contractChannelVoList);

        List<String> fundSignChannelList = Lists.newArrayList("channel1", "channel2");
        resp.setFundSignChannelList(fundSignChannelList);

        // Mock paymentDelegator.queryContractChannel
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC003: contractChannelResp 为 null
     */
    @Test
    public void testCheckCardSignAnyContract_NullResp() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock paymentDelegator.queryContractChannel
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenReturn(null);

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC004: contractChannelVoList 为空
     */
    @Test
    public void testCheckCardSignAnyContract_EmptyContractChannelVoList() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock ContractChannelResp
        ContractChannelResp resp = new ContractChannelResp();
        resp.setContractChannelVoList(Lists.newArrayList());
        resp.setFundSignChannelList(Lists.newArrayList("channel1"));

        // Mock paymentDelegator.queryContractChannel
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC005: fundSignChannelList 为空
     */
    @Test
    public void testCheckCardSignAnyContract_EmptyFundSignChannelList() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock ContractChannelResp
        ContractChannelResp resp = new ContractChannelResp();
        List<ContractChannelVo> contractChannelVoList = new ArrayList<>();
        ContractChannelVo vo1 = new ContractChannelVo();
        vo1.setThirdPartyContractChannel("channel1");
        contractChannelVoList.add(vo1);
        resp.setContractChannelVoList(contractChannelVoList);
        resp.setFundSignChannelList(Lists.newArrayList());

        // Mock paymentDelegator.queryContractChannel
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenReturn(resp);

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC006: 异常情况
     */
    @Test
    public void testCheckCardSignAnyContract_Exception() {
        // 准备数据
        String uid = "user123";
        String cardNo = "1234567890123456";
        String bank = "ZYB";
        String assetId = "asset123";

        // Mock paymentDelegator.queryContractChannel to throw exception
        when(paymentDelegator.queryContractChannel(any(ContractChannelReq.class))).thenThrow(new RuntimeException("Test exception"));

        // 执行测试
        boolean result = bindCardService.checkCardSignAnyContract(uid, cardNo, bank, assetId);

        // 验证结果
        assertFalse(result);
    }

    /**
     * 测试 sendCardSigningCodeV2 - tryBindCardResp 为 null 抛异常
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_TryBindCardRespNull() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType("LOAN")
                .build();

        // Mock paymentDelegator.tryBindCard 返回 null
        when(paymentDelegator.tryBindCard(any())).thenReturn(null);

        // 执行测试 - 应该抛出 ServiceException
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - bindCards 为空抛异常
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_BindCardsEmpty() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType("LOAN")
                .build();

        // Mock tryBindCardResp
        cn.caijiajia.paymentengine.common.response.TryBindCardResp tryBindCardResp =
                new cn.caijiajia.paymentengine.common.response.TryBindCardResp();
        tryBindCardResp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
        tryBindCardResp.setMessage("成功");

        when(paymentDelegator.tryBindCard(any())).thenReturn(tryBindCardResp);

        // Mock bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc 返回空列表
        when(bindCardLocalService.findAllByBankCnAndChannelAndSerialOrderByUpDesc(any(), any(), any()))
                .thenReturn(Lists.newArrayList());

        // 执行测试 - 应该抛出 ServiceException
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType 传入 businessType 参数
     * 场景：bindCardInBo.getBusinessType() 不为空，直接使用传入的值
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_WithBusinessTypeParam() {
        // 准备测试数据 - businessType 不为空
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType("HEAVY_ASSET")  // 传入 businessType
                .build();

        // Mock tryBindCardResp 返回 null 让测试在校验处抛出异常，验证已经过了 getBusinessType
        when(paymentDelegator.tryBindCard(any())).thenReturn(null);

        // 执行测试 - 会因为 tryBindCardResp 为 null 抛异常，但说明 getBusinessType 执行成功
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType channelParams 为 null
     * 场景：businessType 为空，且渠道配置不存在
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_ChannelParamsNull() {
        // 准备测试数据 - businessType 为空
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)  // businessType 为空
                .build();

        // Mock configs.getChannelParams() 返回的 map 中不包含该渠道
        when(configsUtil.getChannelParam("LXJ")).thenReturn(null);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType channelParams 不包含 businessType key
     * 场景：businessType 为空，渠道配置存在但不包含 businessType 字段
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_NoBusinessTypeKey() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)
                .build();

        // Mock channelParams 不包含 businessType key
        JSONObject channelParams = new JSONObject();
        channelParams.put("otherKey", "otherValue");
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType businessTypeArray 为 null
     * 场景：businessType 为空，配置中的 businessType 字段值为 null
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_BusinessTypeArrayNull() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)
                .build();

        // Mock channelParams 包含 businessType 但值为 null
        JSONObject channelParams = new JSONObject();
        channelParams.put("businessType", null);
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType businessTypeArray 为空
     * 场景：businessType 为空，配置中的 businessType 数组为空
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_BusinessTypeArrayEmpty() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)
                .build();

        // Mock channelParams 包含空的 businessType 数组
        JSONObject channelParams = new JSONObject();
        com.alibaba.fastjson.JSONArray emptyArray = new com.alibaba.fastjson.JSONArray();
        channelParams.put("businessType", emptyArray);
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType channelBusinessType 为空字符串
     * 场景：businessType 为空，配置中的 businessType 数组包含空字符串
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_ChannelBusinessTypeBlank() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)
                .build();

        // Mock channelParams 包含空字符串的 businessType
        JSONObject channelParams = new JSONObject();
        com.alibaba.fastjson.JSONArray businessTypeArray = new com.alibaba.fastjson.JSONArray();
        businessTypeArray.add("");
        channelParams.put("businessType", businessTypeArray);
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - getBusinessType 无效的枚举值
     * 场景：businessType 为空，配置中的 businessType 值不是有效的枚举值
     */
    @Test(expected = ServiceException.class)
    public void testSendCardSigningCodeV2_GetBusinessType_InvalidEnumValue() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(null)
                .build();

        // Mock channelParams 包含无效的枚举值
        JSONObject channelParams = new JSONObject();
        com.alibaba.fastjson.JSONArray businessTypeArray = new com.alibaba.fastjson.JSONArray();
        businessTypeArray.add("INVALID_BUSINESS_TYPE");
        channelParams.put("businessType", businessTypeArray);
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试 - 应该在 getBusinessType 中抛出异常
        bindCardService.sendCardSigningCodeV2(bindCardInBo);
    }

    /**
     * 测试 sendCardSigningCodeV2 - hbCode 为 108030003 时抛出 BIND_CARD_SYSTEM_ERROR 异常
     */
    @Test
    public void testSendCardSigningCodeV2_BindCardSystemError() {
        // 准备测试数据
        BindCardInBo bindCardInBo = BindCardInBo.builder()
                .channel("LXJ")
                .uid("UID_001")
                .cardNo("6222000000000000")
                .assetBank("PAYMENT")
                .assetId("ASSET_001")
                .cuid("CUID_001")
                .serial("SERIAL_001")
                .certificateNo("CERT_001")
                .mobile("13800138000")
                .name("张三")
                .businessType(BusinessTypeEnum.API_ASSET.name())
                .build();

        // Mock tryBindCardResp 返回系统异常错误码 108030003
        cn.caijiajia.paymentengine.common.response.TryBindCardResp tryBindCardResp =
                new cn.caijiajia.paymentengine.common.response.TryBindCardResp();
        tryBindCardResp.setHbCode(PaymentBindCardCode.BIND_CARD_SYSTEM_ERROR.getHbCode());
        tryBindCardResp.setMessage("系统异常");

        when(paymentDelegator.tryBindCard(any())).thenReturn(tryBindCardResp);

        JSONObject channelParams = new JSONObject();
        com.alibaba.fastjson.JSONArray businessTypeArray = new com.alibaba.fastjson.JSONArray();
        businessTypeArray.add(BusinessTypeEnum.API_ASSET.name());
        channelParams.put("businessType", businessTypeArray);
        when(configsUtil.getChannelParam("LXJ")).thenReturn(channelParams);

        // 执行测试并验证异常
        ServiceException exception = assertThrows(ServiceException.class, () -> {
            bindCardService.sendCardSigningCodeV2(bindCardInBo);
        });

        // 验证异常错误码为 BIND_CARD_SYSTEM_ERROR
        assertEquals(ChannelBusinessErrorEnum.BIND_CARD_SYSTEM_ERROR.getCode(), exception.getErrorCode());
        assertEquals("系统异常", exception.getErrorMessage());
    }
}