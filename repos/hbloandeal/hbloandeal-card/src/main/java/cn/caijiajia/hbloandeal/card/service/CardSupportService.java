package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.customercenter.base.vo.CardVo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.feignclient.CustomerFeignClient;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.PopupBoxBo;
import cn.caijiajia.hbloandeal.bo.card.CardDetailsConfBo;
import cn.caijiajia.hbloandeal.bo.card.CardMobileResp;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindExceptionBo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.UnbindCardCheckResult;
import cn.caijiajia.hbloandeal.card.config.CardSupportConfig;
import cn.caijiajia.hbloandeal.card.constant.CardErrorConstant;
import cn.caijiajia.hbloandeal.card.constant.CommonConstant;
import cn.caijiajia.hbloandeal.card.req.resp.GetMobileReq;
import cn.caijiajia.hbloandeal.card.vo.BankInfoVo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.common.constants.CommonConstants;
import cn.caijiajia.hbloandeal.common.enums.PopupTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.UnbindCardCheckResultEnums;
import cn.caijiajia.hbloandeal.common.resp.CardDetailsResp;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.contants.GetMobileSceneEnum;
import cn.caijiajia.hbloandeal.contants.IdentifyCardNoEnum;
import cn.caijiajia.hbloandeal.domain.PopupBoxForbiddenLog;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.PopupBoxService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.query.CardV2QueryService;
import cn.caijiajia.hbloandeal.service.card.query.SignCardProcessor;
import cn.caijiajia.hbloandeal.service.card.unbind.UnBindCardV2Service;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.vo.HbCreditCard;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.request.UnBindCardCheckReq;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import cn.caijiajia.paymentengine.feignclient.UnBindCardFeignClient;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 功能描述：卡相关支持接口，适用于（储蓄卡信用卡）
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/29 4:24 下午
 */

@Slf4j
@Service
public class CardSupportService {

    public static final String SEND_VERIFY_CODE_MSG = "SEND_VERIFY_CODE_MSG";
    public static final String BIND_DEBIT_CARD_SOLUTION = "BIND_DEBIT_CARD_SOLUTION";

    @Autowired
    private CardBinFeignClient cardBinFeignClient;

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Autowired
    private DictClient dictClient;

    @Autowired
    private Configs configs;

    @Autowired
    private CardSupportConfig cardSupportConfig;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private PopupBoxService popupBoxService;

    @Autowired
    private SignCardProcessor signCardProcessor;

    @Autowired
    private CustomerSdkSupportService customerSdk;

    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;

    @Autowired
    private CustomerFeignClient customerFeignClient;

    @Autowired
    private UnBindCardFeignClient unBindCardFeignClient;

    @Autowired
    private UnBindCardV2Service unBindCardV2Service;

    /**
     * 获取银行卡信息
     *
     * @param cardNo      银行卡卡号
     * @param bankInfoReq
     * @return 从paymentengine 获取卡bin信息
     */
    public BankInfoVo getCardInfoByCardNo(String cardNo, String cardScene, BankInfoReq bankInfoReq) {
        CardBinResp cardBinResp;

        // 不传场景或者输入全部卡号的场景
        if (StringUtils.isBlank(cardScene) || IdentifyCardNoEnum.ALL_CARD.name().equals(cardScene)) {
            try {
                cardBinResp = cardBinFeignClient.getCardBin(cardNo, null, null);
            } catch (Exception e) {
                burialPointRecordService.cardInfoByCardNo(bankInfoReq, null, e);
                throw new CjjClientException(CardErrorConstant.CARD_INFO_BY_CARD_NO_ERROR_CODE, CardErrorConstant.CARD_INFO_BY_CARD_NO_ERROR_MSG, e);
            }

            if (null == cardBinResp || StringUtils.isEmpty(cardBinResp.getBankName())) {
                burialPointRecordService.cardInfoByCardNo(bankInfoReq, cardBinResp, null);
                throw new CjjClientException(CardErrorConstant.CARD_NAME_BY_CARD_NO_ERROR_CODE, CardErrorConstant.CARD_NAME_BY_CARD_NO_ERROR_MSG);
            }

            BankInfoVo build = getBankInfoVoByCardBinResp(cardBinResp);
            burialPointRecordService.cardInfoByCardNo(bankInfoReq, cardBinResp, null);
            return build;

        }

        // 八位卡号REQ-23792
        if (IdentifyCardNoEnum.EIGHT_CARD.name().equals(cardScene)) {
            try {
                cardBinResp = cardBinFeignClient.getCardBin(cardNo, null, false);
                if (null == cardBinResp || StringUtils.isEmpty(cardBinResp.getBankName())) {
                    return BankInfoVo.builder().build();
                }
                return getBankInfoVoByCardBinResp(cardBinResp);
            } catch (Exception e) {
                return BankInfoVo.builder().build();
            }
        }
        throw new CjjClientException(CardErrorConstant.CARD_INFO_BY_CARD_NO_ERROR_CODE, CardErrorConstant.CARD_INFO_BY_CARD_NO_ERROR_MSG);
    }

    private BankInfoVo getBankInfoVoByCardBinResp(CardBinResp cardBinResp) {
        Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
        BankInfoVo build = BankInfoVo.builder()
                .bankName(cardBinResp.getBankShortName())
                .bankType(cardBinResp.getCardType())
                .bankLogoUrl(cardV2QueryService.getBankLogo(cardBinResp.getBankShortName(), cardViewSettings))
                .build();
        return build;
    }

    /**
     * 根据失败原因获取codemsg
     *
     * @param code 失败code 码
     * @return 失败原因
     */
    public String getBindCardErrorMsgByCode(String code) {
        DictItem dictItem = dictClient.getDictItem(SEND_VERIFY_CODE_MSG, code);
        if (dictItem == null || dictItem.getDictCode() == null) {
            dictItem = dictClient.getDictItem(SEND_VERIFY_CODE_MSG, CommonConstants.DEFAULT);
        }
        return dictItem.getDictItemName();
    }

    /**
     * 根据code获取解决方案地址
     *
     * @param code 失败code 码
     * @return 解决方案图片地址
     */
    public String getBindCardSolutionByCode(String code) {
        DictItem dictItem = dictClient.getDictItem(BIND_DEBIT_CARD_SOLUTION, code);
        if (dictItem == null || dictItem.getDictCode() == null) {
            dictItem = dictClient.getDictItem(BIND_DEBIT_CARD_SOLUTION, CommonConstants.DEFAULT);
        }
        return dictItem.getDictItemName();
    }

    /**
     * 获取灰度url
     *
     * @param cardType 卡类型 ，信用卡/储蓄卡
     * @param bank     银行
     * @param assetId  资产包
     * @return 从配置读取的灰度Url
     */
    public String getGrayUrl(String cardType, String bank, String assetId) {
        boolean inMpass = cardSupportConfig.getCardSupportGrayBank().contains(assetId);

        if (inMpass) {
            return String.format(cardSupportConfig.getCardSupportGrayUrl().get("MPASS" + cardType.toUpperCase()), bank, assetId);
        } else {
            // 获取获取手机号灰度
            if (assetBankConfigService.isLightAssetBank(bank) && lendSchemeConfigs.getCardListOptimize().isCardOptimizeSwitch()) {
                return String.format(cardSupportConfig.getCardSupportGrayUrl().get(cardType.toUpperCase()), bank, assetId) + "&newStyleSwitch=true";
            }
            return String.format(cardSupportConfig.getCardSupportGrayUrl().get(cardType.toUpperCase()), bank, assetId);
        }
    }

    /**
     * 获取账户类型
     *
     * @param bank
     * @return
     */
    public String getAccountType(String bank) {
        //是重资产
        if (!assetBankConfigService.isLightAssetBank(bank)) {
            return CommonConstant.ACCOUNT_TYPE_HEAVY;
        }
        return CommonConstant.ACCOUNT_TYPE_LIGHT;
    }

    /**
     * 获取卡详情
     *
     * @param cardId 卡Id
     * @return UserCardListVo 用户卡列表信息
     */
    public UserCardListVo getCardInfo(String cardId) {
        List<HbCreditCard> creditCardList = Lists.newArrayList();
        List<HbDebitCard> debitCardList = Lists.newArrayList();
        // 客户中心sdk迁移
        CardWrapper cardWrapper = customerSdk.getCard(ParameterThreadLocal.getUid(), cardId);
        if (null == cardWrapper || null == cardWrapper.getCard()) {
            return UserCardListVo.builder()
                    .creditCardList(creditCardList)
                    .debitCardList(debitCardList)
                    .build();
        }

        cn.caijiajia.card.common.resp.CardVo cardVo = cardWrapper.getCard();
        Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
        if (CardType.CREDIT == cardVo.getCardType()) {
            creditCardList.add(HbCreditCard.builder()
                    .bankLogo(cardV2QueryService.getBankLogo(cardVo.getBankName(), cardViewSettings))
                    .bankName(cardVo.getBankName()).cardId(cardVo.getCardId())
                    .startColor(cardV2QueryService.getStartColor(cardVo.getBankName(), cardViewSettings))
                    .endColor(cardV2QueryService.getEndColor(cardVo.getBankName(), cardViewSettings))
                    .shortCardNo(cardVo.getCardNo().substring(cardVo.getCardNo().length() - 4))
                    .cardNo(cardVo.getCardNo())
                    .isDefault(0)
                    .cardNo(cardVo.getCardNo())
                    .repaymentDay(cardVo.getRepaymentDay())
                    .build());

        }
        if (CardType.DEBIT == cardVo.getCardType()) {
            debitCardList.add(HbDebitCard.builder()
                    .bankLogo(cardV2QueryService.getBankLogo(cardVo.getBankName(), cardViewSettings))
                    .bankName(cardVo.getBankName())
                    .cardId(cardVo.getCardId())
                    .startColor(cardV2QueryService.getStartColor(cardVo.getBankName(), cardViewSettings))
                    .endColor(cardV2QueryService.getEndColor(cardVo.getBankName(), cardViewSettings))
                    .shortCardNo(cardVo.getCardNo().substring(cardVo.getCardNo().length() - 4))
                    .cardNo(cardVo.getCardNo())
                    .isDefault(0)
                    .cardNo(cardVo.getCardNo())
                    .mobile(StringUtils.isEmpty(cardVo.getMobile()) ? null : new StringBuffer(cardVo.getMobile()).replace(3, 7, " **** ").toString())
                    .needSignCard(needSignCard(cardVo.getUid(), cardVo.getCardNo()))
                    .build());
        }

        return UserCardListVo.builder()
                .creditCardList(creditCardList)
                .debitCardList(debitCardList)
                .debitUnbindTips(configs.getCardListShowInfoConf().getDebitUnbindTips())
                .newProcess(switchConfigService.cardPageDetailsNewProcessSwitch())
                .build();
    }


    /**
     * 判断当前卡号是否需要重新签约
     * 通过查询卡的协议支付状态来判断是否需要引导用户重新签约
     *
     * @param uid    用户ID
     * @param cardNo 银行卡号
     * @return true-需要重新签约, false-不需要重新签约
     */
    public Boolean needSignCard(String uid, String cardNo) {
        try {
            // 参数校验
            if (StringUtils.isBlank(uid) || StringUtils.isBlank(cardNo)) {
                return false;
            }

            // 查询卡协议支付状态，判断是否需要引导重新签约
            Map<String, Boolean> signCardMap = signCardProcessor.process(uid, Collections.singletonList(cardNo));
            if (MapUtils.isEmpty(signCardMap) || !signCardMap.containsKey(cardNo)) {
                return false;
            }

            return signCardMap.get(cardNo);
        } catch (Exception e) {
            log.warn("判断卡是否需要重新签约异常, uid: {}, cardNo: {}", uid, cardNo, e);
            return false;
        }
    }

    /**
     * 根据UID和CardID获取手机号
     * 支持多种场景：添加储蓄卡时返回还呗注册手机号，重新认证时优先返回卡预留手机号
     *
     * @param getMobileReq 获取手机号请求参数（包含场景标识和cardId）
     * @return 手机号响应对象
     */
    public CardMobileResp getMobileInfoByCardId(GetMobileReq getMobileReq) {
        String uid = ParameterThreadLocal.getUid();

        try {
            // 场景1: 添加储蓄卡 - 返回还呗注册手机号
            if (GetMobileSceneEnum.ADD_DEBIT_CARD.name().equals(getMobileReq.getGetMobileScene())) {
                return getMobileByUid(uid);
            }

            // 场景2: 重新认证 - 优先返回卡预留手机号，查不到则返回还呗注册手机号
            if (GetMobileSceneEnum.RETRY_AUTH.name().equals(getMobileReq.getGetMobileScene())) {
                // 通过客户中心SDK查询卡信息
                CardBriefsResp cardBriefsResp = customerSdk.getCardBriefs(uid);
                if (Objects.nonNull(cardBriefsResp) && CollectionUtils.isNotEmpty(cardBriefsResp.getCardBriefs())) {
                    List<CardBriefsResp.CardBrief> cardBriefs = cardBriefsResp.getCardBriefs();
                    // 根据cardId筛选出目标卡
                    List<CardBriefsResp.CardBrief> getOneCard = cardBriefs.stream()
                            .filter(item -> item.getCardId().equals(getMobileReq.getCardId()))
                            .collect(Collectors.toList());

                    // 如果找到卡信息则返回卡预留手机号，否则返回还呗注册手机号
                    return CollectionUtils.isNotEmpty(getOneCard)
                            ? CardMobileResp.builder().mobile(getOneCard.get(0).getMobile()).build()
                            : getMobileByUid(uid);
                }
                // 未查询到卡信息，返回还呗注册手机号
                return getMobileByUid(uid);
            }
        } catch (Exception e) {
            log.warn("获取手机号异常, uid: {}, scene: {}, cardId: {}",
                    uid, getMobileReq.getGetMobileScene(), getMobileReq.getCardId(), e);
        }

        // 默认返回空对象
        return CardMobileResp.builder().build();
    }

    /**
     * 根据UID获取用户注册手机号
     *
     * @param uid 用户ID
     * @return 手机号响应对象
     */
    private CardMobileResp getMobileByUid(String uid) {
        UserVo userInfo = userFeignClient.getUserInfo(uid);
        return Objects.nonNull(userInfo)
                ? CardMobileResp.builder().mobile(userInfo.getMobile()).build()
                : CardMobileResp.builder().build();
    }

    /**
     * 构建提示绑一类卡弹窗内容
     *
     * @return 绑一类卡弹窗内容
     */
    public PopupBoxBo getPopupBox() {
        try {
            String uid = ParameterThreadLocal.getUid();
            Map<String, PopupBoxBo> popupBoxMap = configs.getPopupBoxBo();
            if (MapUtils.isEmpty(popupBoxMap) || Objects.isNull(popupBoxMap.get(PopupTypeEnum.TWO_ACCOUNT_CARD.name()))) {
                return null;
            }
            PopupBoxBo popupBox = popupBoxMap.get(PopupTypeEnum.TWO_ACCOUNT_CARD.name());
            if (BooleanUtils.isFalse(popupBox.getPopup())) {
                return null;
            }
            // 查询用户最近设置不再提醒记录
            PopupBoxForbiddenLog popupBoxForbiddenLog = popupBoxService.popupBoxForbiddenLogLatest(uid, PopupTypeEnum.TWO_ACCOUNT_CARD.name());
            if (Objects.nonNull(popupBoxForbiddenLog) && DateUtil.getDiffDays(popupBoxForbiddenLog.getCreatedAt(), new Date()) < popupBox.getPopupCycle()) {
                return null;
            }
            return PopupBoxBo.builder()
                    .popup(popupBox.getPopup())
                    .popupTips(popupBox.getPopupTips())
                    .explainText(popupBox.getExplainText())
                    .build();
        } catch (Exception e) {
            log.warn("构建提示绑一类卡弹窗内容异常", e);
        }
        return null;
    }

    /**
     * 获取银行卡详情信息
     * 包括卡基本信息、解绑状态、用户信息一致性校验等
     *
     * @param cardId 银行卡ID
     * @return 银行卡详情响应对象
     * @throws CjjClientException 当查询卡信息或用户信息失败时抛出
     */
    public CardDetailsResp getCardDetails(String cardId) {
        // 1. 查询银行卡基本信息
        CardVo cardVo = queryCardInfo(cardId);

        // 2. 异步查询卡解绑校验结果（优化性能，避免阻塞主流程）
        Future<UnbindCardCheckResult> unbindCardCheckFuture = unbindCardCheck(cardId);

        // 3. 查询用户主信息（用于姓名一致性校验）
        CustomerMainDto customerMainDto = queryCustomerMainInfo();

        // 4. 获取解绑校验结果（带超时控制）
        UnbindCardCheckResult unbindCardCheckResult = getUnbindCheckResult(unbindCardCheckFuture);

        // 5. 组装并返回卡详情响应
        return buildCardDetailsResp(cardVo, customerMainDto, unbindCardCheckResult);
    }

    /**
     * 查询银行卡基本信息
     *
     * @param cardId 银行卡ID
     * @return 银行卡信息对象
     * @throws CjjClientException 当查询失败或卡信息不存在时抛出
     */
    private CardVo queryCardInfo(String cardId) {
        ResponseData<CardWrapperResp> responseData = customerCardFeignClient.getCardByCardId(cardId);
        if (responseData.isFail() || Objects.isNull(responseData.getData()) || Objects.isNull(responseData.getData().getCardVo())) {
            log.error("查询银行卡信息失败, cardId: {}", cardId);
            throw new CjjClientException(ErrorResponseConstants.CARD_DETAILS_QUERY_ERROR_CODE, ErrorResponseConstants.CARD_DETAILS_QUERY_ERROR_MSG);
        }
        return responseData.getData().getCardVo();
    }

    /**
     * 查询用户主信息
     *
     * @return 用户主信息对象
     * @throws CjjClientException 当查询失败或用户信息不存在时抛出
     */
    private CustomerMainDto queryCustomerMainInfo() {
        String uid = ParameterThreadLocal.getUid();
        ResponseData<CustomerMainDto> customerResponseData = customerFeignClient.queryMainInfo(uid);
        if (customerResponseData.isFail() || Objects.isNull(customerResponseData.getData())) {
            log.error("查询用户主信息失败, uid: {}", uid);
            throw new CjjClientException(ErrorResponseConstants.CARD_DETAILS_QUERY_ERROR_CODE, ErrorResponseConstants.CARD_DETAILS_QUERY_ERROR_MSG);
        }
        return customerResponseData.getData();
    }

    /**
     * 获取解绑卡校验结果
     * 带超时控制，避免异步查询影响主流程性能
     *
     * @param unbindCardCheckFuture 解绑校验异步任务
     * @return 解绑校验结果，失败时返回空结果对象
     */
    private UnbindCardCheckResult getUnbindCheckResult(Future<UnbindCardCheckResult> unbindCardCheckFuture) {
        CardDetailsConfBo confBo = configs.getCardDetailsConfBo();
        try {
            return unbindCardCheckFuture.get(confBo.getCheckUnbindTimeOut(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("解绑卡校验获取结果异常", e);
            return new UnbindCardCheckResult();
        }
    }

    /**
     * 构建银行卡详情响应对象
     *
     * @param cardVo                银行卡信息
     * @param customerMainDto       用户主信息
     * @param unbindCardCheckResult 解绑校验结果
     * @return 银行卡详情响应对象
     */
    private CardDetailsResp buildCardDetailsResp(CardVo cardVo, CustomerMainDto customerMainDto, UnbindCardCheckResult unbindCardCheckResult) {
        // 获取卡视图配置（用于显示卡片颜色、logo等）
        Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
        CardDetailsConfBo confBo = configs.getCardDetailsConfBo();

        // 构建卡基本信息（包含脱敏处理）
        CardDetailsResp.CardInfo cardInfo = buildCardInfo(cardVo, cardViewSettings);

        // 构建完整响应对象
        return CardDetailsResp.builder()
                .cardInfo(cardInfo)
                .unbindCheckCode(unbindCardCheckResult.getUnbindCheckCode())
                .unSupportUnbindReason(unbindCardCheckResult.getNotSupportUnbindReason())
                .userNameConsistent(isUserNameConsistent(customerMainDto.getName(), cardVo.getName()))
                .debitUnbindTips(configs.getCardListShowInfoConf().getDebitUnbindTips())
                .pageTopTip(confBo.getPageTopTip())
                .build();
    }

    /**
     * 构建卡基本信息对象
     * 包含银行logo、卡号脱敏、手机号脱敏、姓名脱敏、身份证脱敏等
     *
     * @param cardVo           银行卡信息
     * @param cardViewSettings 卡视图配置
     * @return 卡信息对象
     */
    private CardDetailsResp.CardInfo buildCardInfo(CardVo cardVo, Map<String, CardView> cardViewSettings) {
        String cardNo = cardVo.getCardNo();
        return CardDetailsResp.CardInfo.builder()
                .bankLogo(cardV2QueryService.getBankLogo(cardVo.getBankName(), cardViewSettings))
                .bankName(cardVo.getBankName())
                .cardId(cardVo.getCardId())
                .startColor(cardV2QueryService.getStartColor(cardVo.getBankName(), cardViewSettings))
                .endColor(cardV2QueryService.getEndColor(cardVo.getBankName(), cardViewSettings))
                .shortCardNo(cardNo.substring(cardNo.length() - 4))
                .cardNo(StringUtil.cardHide(cardNo))
                .isDefault(0)
                .mobile(StringUtil.mobileHide(cardVo.getMobile()))
                .needSignCard(needSignCard(cardVo.getUid(), cardNo))
                .userName(StringUtil.nameHide(cardVo.getName()))
                .idNo(StringUtil.identificationNoHide(cardVo.getCertificateNo()))
                .build();
    }

    /**
     * 校验用户姓名是否一致
     * 比较用户中心的姓名与银行卡预留姓名是否一致
     *
     * @param customerName 用户中心姓名
     * @param cardName     银行卡预留姓名
     * @return true-一致, false-不一致
     */
    private boolean isUserNameConsistent(String customerName, String cardName) {
        if (StringUtils.isBlank(customerName) || StringUtils.isBlank(cardName)) {
            return false;
        }
        return customerName.equals(cardName);
    }

    /**
     * 异步校验银行卡是否可解绑
     * 使用异步线程避免阻塞主流程，提升接口响应性能
     *
     * @param cardId 银行卡ID
     * @return 解绑校验结果的Future对象
     */
    private Future<UnbindCardCheckResult> unbindCardCheck(String cardId) {
        // 保存当前线程的请求参数，传递到异步线程中
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();

        return CompletableFuture.supplyAsync(() -> {
            try {
                // 将请求参数应用到异步线程的ThreadLocal中
                commonReqParams.applyToCurrentThread();

                // 获取卡详情配置
                CardDetailsConfBo confBo = configs.getCardDetailsConfBo();

                // 判断是否开启解绑卡校验开关
                if (BooleanUtils.isNotTrue(confBo.isCheckUnbindCard())) {
                    return UnbindCardCheckResult.builder()
                            .unbindCheckCode(UnbindCardCheckResultEnums.UNKNOWN.name())
                            .build();
                }

                // 调用paymentengine接口校验卡是否可解绑
                UnBindCardCheckReq req = new UnBindCardCheckReq();
                req.setUid(ParameterThreadLocal.getUid());
                req.setCardId(cardId);
                req.setCardChannel(Function.BALANCE_TRANSFER);
                req.setBizSerial(UUID.randomUUID().toString());
                req.setRequestSource(HbloandealConstants.SERVICE_NAME);
                req.setTransType(TransTypeEnum.UNBIND_CARD);
                UnBindCardCheckResp resp = unBindCardFeignClient.unBindCardCheck(req);
                // 解析校验结果
                CardUnBindExceptionBo checkResult = unBindCardV2Service.cardUnBindResult(resp);
                if(Objects.isNull(checkResult)){
                    return UnbindCardCheckResult.builder()
                            .unbindCheckCode(UnbindCardCheckResultEnums.SUPPORT.name())
                            .build();
                }else {
                    return UnbindCardCheckResult.builder()
                            .unbindCheckCode(UnbindCardCheckResultEnums.UNSUPPORT.name())
                            .notSupportUnbindReason(checkResult.getMessage())
                            .build();
                }
            } catch (Exception e) {
                log.warn("解绑卡校验异步线程执行异常, cardId: {}", cardId, e);
                return UnbindCardCheckResult.builder()
                        .unbindCheckCode(UnbindCardCheckResultEnums.UNKNOWN.name())
                        .build();
            }
        });
    }


}
