package cn.caijiajia.hbloandeal.service.sign;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.bo.DefaultDebitCardBo;
import cn.caijiajia.cardengine.common.constant.SignCardResultCode;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.common.resp.PreBindDebitCardResp;
import cn.caijiajia.cardengine.common.resp.ResumeBindDebitCardResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.ContractInfoBo;
import cn.caijiajia.hbloandeal.bo.ResignLocationBaseInfoBo;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.bo.configs.BankSignPageConfig;
import cn.caijiajia.hbloandeal.bo.configs.SignErrorPromptConfig;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.common.bo.LendLocationBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.VCodeScene;
import cn.caijiajia.hbloandeal.common.req.SignPaymentSendReq;
import cn.caijiajia.hbloandeal.common.req.SignPaymentVerifyReq;
import cn.caijiajia.hbloandeal.common.resp.PreSignPaymentResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentSendResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentVerifyResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.contants.SignStatusEnum;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationDto;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationStrategyResp;
import cn.caijiajia.hbloandeal.service.LendH5ApplyService;
import cn.caijiajia.hbloandeal.service.SignPaymentService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.card.signcard.impl.SignCardServiceImpl;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.helper.LendLocationHelper;
import cn.caijiajia.hbloandeal.service.lend.LightPreLoanCacheService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.LendLocationService;
import cn.caijiajia.hbloandeal.service.sign.rpc.RpcServiceWrapper;
import cn.caijiajia.hbloandeal.util.LendTypeUtil;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import cn.caijiajia.paymentengine.common.request.TryBindCardReq;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.feignclient.BindCardFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Auther: zhaoyakun
 * @Date: 2019-05-17
 * @Description: 前置签约支付服务
 */
@Slf4j
@Service
public class SignPaymentServiceImpl implements SignPaymentService {

    /**
     * redis 已签约资方key格式
     */
    private static final String REDIS_SIGNED_BANKS_KEY_FORMAT = "PRE_SIGN_%s_%s";
    /**
     * redis 已签约资方key过期时长（单位：小时）
     */
    private static final int REDIS_SIGNED_BANKS_TIMEOUT = 1;

    /**
     * 默认卡银行名称
     */
    private static final String DEFAULT_CARD_BANK_NAME = "default";

    /**
     * paymentEngine返回108030006码表示渠道方不要发送动码,但是并不是异常
     */
    private static final Integer NOT_SEND_CODE = 108030006;

    @Autowired
    private RpcServiceWrapper rpcServiceWrapper;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private LightPreLoanCacheService lightPreLoanCacheService;

    @Autowired
    private LendH5ApplyService lendH5ApplyService;

    @Autowired
    private SignCardServiceImpl signCardService;

    @Autowired
    private LendLocationService lendLocationService;

    @Autowired
    private LendLocationHelper lendLocationHelper;

    @Autowired
    private Configs config;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private BindCardFeignClient bindCardFeignClient;

    @Override
    public PreSignPaymentResp preSign(String cardId, String scene, String assetBank, String assetId, String reSignScene, String accountType) {
        String uid = ParameterThreadLocal.getUid();
        // 1 判断用户是否绑定默认卡
        DefaultDebitCardResp debitCardResp = rpcServiceWrapper.getDefaultCard(uid);
        if (StringUtils.isNotBlank(cardId)) {
            CardWrapper cardInfo = rpcServiceWrapper.getCardInfo(cardId);
            if (debitCardResp == null) {
                debitCardResp = new DefaultDebitCardResp();
            }
            debitCardResp.setCardId(cardId);
            debitCardResp.setCardBankName(cardInfo.getCard().getBankName());
        }

        if (debitCardResp == null) {
            // 未绑定默认卡
            return PreSignPaymentResp.builder().status(SignStatusEnum.BIND_CARD).build();
        }

        boolean lendSubmit = VCodeSceneCode.LEND_SUBMIT.name().equals(scene)
                && !(switchConfigService.signEntryPreLendResultSwitch(SwitchConfigService.SIGN_ENTRY_HEAVY_LIGHT_LEND_RESULT_SWITCH) || switchConfigService.signEntryPreLendResultSwitch(SwitchConfigService.SIGN_ENTRY_OLD_LEND_RESULT_SWITCH));
        if (lendSubmit) {
            List<BankAssetBo> notSignBanks = signCardService.notResignBankInConfList(uid, debitCardResp.getCardId());
            if (CollectionUtils.isNotEmpty(notSignBanks)) {
                return buildPreSignResponse(debitCardResp, SignStatusEnum.UNSIGN, assetBank, assetId, reSignScene, accountType);
            }
        }

        // 获取Confplus配置推荐签约资方列表
        List<String> recommendSignCapital = configs.getRecommendSignCapital();
        if (CollectionUtils.isEmpty(recommendSignCapital)) {
            return buildPreSignResponse(debitCardResp, SignStatusEnum.SIGNED, assetBank, assetId, reSignScene, accountType);
        }

        // 计算出未签约资方列表
        Sets.SetView<String> notSignBanks = getNotSignBanks(uid, debitCardResp, recommendSignCapital, null);
        if (CollectionUtils.isEmpty(notSignBanks)) {
            return buildPreSignResponse(debitCardResp, SignStatusEnum.SIGNED, assetBank, assetId, reSignScene, accountType);
        }

        return buildPreSignResponse(debitCardResp, SignStatusEnum.UNSIGN, assetBank, assetId, reSignScene, accountType);
    }

    /**
     * 构建协议信息
     *
     * @param assetBank
     * @return
     */
    private ContractInfoBo buildContractInfo(String assetBank) {

        ContractInfoBo contract = new ContractInfoBo();
        try {
            Map<String, ContractInfoBo> contractInfo = config.getContractInfoBo();
            if (MapUtils.isEmpty(contractInfo)) {
                return null;
            }
            if (assetBankConfigService.isLightAssetBank(assetBank)) {
                contract = contractInfo.get(AssetTypeEnum.LIGHT.name());
            }
        } catch (Exception e) {
            log.error("获取协议信息失败:{}", ParameterThreadLocal.getUid());
        }
        return contract;
    }

    /**
     * 构建用户居住地信息(只有资方签约的时候才需要展示)
     * 约定只要传入assetBank 和 assetId
     *
     * @param assetBank
     * @param assetId
     * @return
     */
    private LendLocationDto buildLocationInfo(String assetBank, String assetId, String reSignScene, String accountType) {
        try {
            if (StringUtils.isNotBlank(assetBank) && StringUtils.isNotBlank(assetId)) {

                //构建参数
                Map<String, Object> params = buildLendLocationSparklingParam(assetBank, assetId, reSignScene, accountType);

                //执行策略
                LendLocationStrategyResp strategyResp = lendLocationService.lendLocationRunBizFlow(params, null, null);
                log.info("重签约居住地策略执行结果:{}", JSON.toJSONString(strategyResp));
                // 策略结果解析
                return conversionLendLocationDto(strategyResp, assetBank);
            }
        } catch (Exception e) {
            log.error("重新签约页获取用户地址信息异常:uid:{}", ParameterThreadLocal.getUid(), e);
        }
        return null;
    }

    /**
     * 重签约页面居住地策略结果解析
     *
     * @param strategyResp
     * @param assetBank
     * @return
     */
    private LendLocationDto conversionLendLocationDto(LendLocationStrategyResp strategyResp, String assetBank) {

        // 策略正常返回空|策略返回需要展示，但是居住地列表为空，返回空
        if (null == strategyResp || BooleanUtils.isFalse(strategyResp.isShow()) || CollectionUtils.isEmpty(strategyResp.getLendLocationBoList())) {
            return null;
        }
        Map<String, String> scriptConfig = configs.getLendLocationScriptConfig();
        List<LendLocationBo> lendLocationBoList = buildLendLocationList(strategyResp, scriptConfig, assetBank);

        // 默认选中没有，兜底处理
        if (lendLocationBoList.stream().allMatch(x -> BooleanUtils.isFalse(x.isSelected()))) {
            lendLocationBoList.get(0).setSelected(true);
        }
        ResignLocationBaseInfoBo resignLocationBaseInfoBo = configs.getResignLocationBaseInfo();
        return LendLocationDto.builder()
                .lendLocationBoList(lendLocationBoList)
                .lendLocationDesc(resignLocationBaseInfoBo.getLendLocationDesc())
                .defaultLocationContent(resignLocationBaseInfoBo.getDefaultLocationContent())
                .lendLocationKey(resignLocationBaseInfoBo.getLendLocationKey())
                .lendLocationNotice(resignLocationBaseInfoBo.getLendLocationNotice())
                .build();
    }

    /**
     * 构建居住地信息
     *
     * @param strategyResp
     * @param scriptConfig
     * @param ruleKey
     * @return
     */
    public List<LendLocationBo> buildLendLocationList(LendLocationStrategyResp strategyResp, Map<String, String> scriptConfig, String ruleKey) {
        List<LendLocationBo> lendLocationBoList = Lists.newArrayList();
        int index = 1;
        for (String location : strategyResp.getLendLocationBoList()) {
            LendLocationBo bo = new LendLocationBo();
            //构建selected
            if (location.equals(strategyResp.getSelectedLabel())) {
                bo.setSelected(true);
            } else {
                bo.setSelected(false);
            }
            //构建key
            Map<String, String> locationMap = Maps.newHashMap();
            locationMap.put(ruleKey, String.valueOf(index));
            bo.setKey(locationMap);
            //构建label
            bo.setLabel(location);
            //构建selectedContentDesc
            bo.setSelectedContentDesc(lendLocationHelper.convertLabelContent(location, scriptConfig));
            lendLocationBoList.add(bo);
            index++;
        }
        return lendLocationBoList;
    }

    /**
     * 构建居住地策略调用参数
     *
     * @param assetBank
     * @param assetId
     * @return
     */
    private Map<String, Object> buildLendLocationSparklingParam(String assetBank, String assetId, String reSignScene, String accountType) {
        Map<String, Object> params = Maps.newHashMap();
        try {
            params.put("uid", ParameterThreadLocal.getUid());
            params.put("decision_req_bank", assetBank);
            params.put("decision_req_assetId", assetId);
            params.put("borrowVersion", ParameterThreadLocal.getBorrowVersion());
            params.put("appVersion", ParameterThreadLocal.getIv());
            params.put("os", ParameterThreadLocal.getOs());
            params.put("channel", ParameterThreadLocal.getRequestChannel());
            params.put("scene", reSignScene);
            params.put("accountType", accountType);
        } catch (Exception e) {
            log.info("构建策略参数-借款流程异常", e);
        }
        log.info("构建策略参数-借款流程:{}", JSON.toJSONString(params));
        return params;
    }

    @Override
    public SignPaymentSendResp send(SignPaymentSendReq req) {
        String uid = ParameterThreadLocal.getUid();
        SignPaymentSendResp signedResp = SignPaymentSendResp.builder().signStatus(true).build();
        String cardId = req.getCardId();
        String lendType = req.getLendType();

        // 获取Confplus配置推荐签约资方列表
        // 一键贷二期推荐资方列表是独立的
        List<String> recommendSignCapital = Optional.ofNullable(LendTypeUtil.isLightPreLoan(lendType)
                ? configs.getLightAssetSignPaymentBanks() : configs.getRecommendSignCapital())
                .orElseGet(Lists::newArrayList);
        if (CollectionUtils.isEmpty(recommendSignCapital) && !LendTypeUtil.isPreLoan(lendType)) {
            cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), recommendSignCapital, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
            return signedResp;
        }

        // 获取卡信息 /cards
        CardWrapper cardInfo = rpcServiceWrapper.getCardInfo(cardId);
        if (cardInfo == null || cardInfo.getCard() == null) {
            cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), recommendSignCapital, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
            return signedResp;
        }

        DefaultDebitCardBo debitCardBo = DefaultDebitCardBo.builder()
                .cardId(cardId)
                .cardNo(cardInfo.getCard().getCardNo())
                .cardBankName(cardInfo.getCard().getBankName())
                .build();
        Sets.SetView<String> notSignBanks = getNotSignBanks(uid, debitCardBo, recommendSignCapital, lendType);
        if (CollectionUtils.isEmpty(notSignBanks) && !LendTypeUtil.isPreLoan(lendType)) {
            cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), recommendSignCapital, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
            return signedResp;
        }

        // 如果有未签约资方，则开始发送第一个待签约资方的动码
        String assetBank = CollectionUtils.isEmpty(notSignBanks) ? null : notSignBanks.iterator().next();

        // todo 是否需要考虑前面的流程直接返回的因素
        // 检查动码发送场景
        boolean repayProcedure = (null != req.getVCodeScene() && StringUtils.equals(VCodeScene.REPAYMENT.name(), req.getVCodeScene().name()));
        if (repayProcedure) {
            assetBank = req.getBank();
        }

        // 查询用户信息 /getUserInfo
        UserApplyInfo userResp = userApplyInfoDelegator.getUserApplyInfo(uid);
        if (userResp == null) {
            return null;
        }
        // 动码发送
        String seqNo;
        if (switchConfigService.offlineCardengineV2Switch()) {
            // paymentengine 发送动码
            TryBindCardResp tryBindCardResp = sendVcodeFromPaymentengine(req, uid, lendType, cardInfo, assetBank, userResp);
            if (TransStatus.ABORT.name().equals(tryBindCardResp.getTransStatus()) && !NOT_SEND_CODE.equals(tryBindCardResp.getHbCode())) {
                cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), recommendSignCapital, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
                return signedResp;
            } else {
                seqNo = tryBindCardResp.getTransSerial() + "&" + tryBindCardResp.getVerifySerial();
            }
        } else {
            // cardengine 发送动码 /card/debit/pre_bind
            PreBindDebitCardResp resp = rpcServiceWrapper.sendCode(assetBank, cardInfo, userResp, req.getVCodeScene());
            if (resp == null || resp.getStatus() == SignCardResultCode.FAILED || BooleanUtils.isNotTrue(resp.getNeedVerifyVCode())) {
                cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), recommendSignCapital, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
                return signedResp;
            } else {
                seqNo = resp.getSeqNo();
            }
        }


        return SignPaymentSendResp.builder()
                .seqNo(seqNo)
                .mobile(LoandealUtils.getSafeMobile(cardInfo.getCard().getMobile()))
                .assertBank(assetBank)
                .signStatus(false)
                .build();
    }

    /**
     * paymentengine 动码发送
     *
     * @param req
     * @param uid
     * @param lendType
     * @param cardInfo
     * @param assetBank
     * @param userResp
     * @return
     */
    private TryBindCardResp sendVcodeFromPaymentengine(SignPaymentSendReq req, String uid, String lendType, CardWrapper cardInfo, String assetBank, UserApplyInfo userResp) {
        String bizSerial = UUID.randomUUID().toString();
        Map<String, Object> extend = Maps.newHashMap();
        if (req.getVCodeScene() != null) {
            extend.put("scene", req.getVCodeScene().name());
        }
        TryBindCardReq tryBindCardReq = TryBindCardReq.builder()
                .bizSerial(bizSerial)
                .uid(uid)
                .cardNo(cardInfo.getCard().getCardNo())
                .certificateType(CertificateType.ID_CARD)
                .certificateNo(userResp.getIdentificationNo())
                .bankMobile(cardInfo.getCard().getMobile())
                .verifyType(VerifyTypeEnum.SMS_TEXT)
                .transType(TransTypeEnum.BIND_CARD)
                .subTransType(SignCardTypeEnum.AGREEMENT)
                .subSceneCode(LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType) ? "preloan_L" : "L")
                .sceneCode(SceneCodeEnum.LEND)
                .assetBank(BankEnum.valueOf(assetBank))
                .assetId(req.getAssertId())
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiType(BusinessTypeEnum.BALANCE_TRANSFER)
                .reqExtInfo(extend)
                .requestSource("hbloandeal")
                .userName(userResp.getName())
                .certificateNo(userResp.getIdentificationNo())
                .build();
        return bindCardFeignClient.tryBindCard(tryBindCardReq);
    }

    @Override
    public SignPaymentVerifyResp verify(SignPaymentVerifyReq req) {
        String uid = ParameterThreadLocal.getUid();
        String assertBank = req.getAssertBank();
        String seqNo = req.getSeqNo();
        String vcode = req.getVcode();
        ResumeBindDebitCardResp resumeBindDebitCardResp = rpcServiceWrapper.verifyCode(seqNo, vcode, uid);
        SignPaymentVerifyResp stopVerifyResp = SignPaymentVerifyResp.builder().needSend(false).build();
        if (resumeBindDebitCardResp == null || resumeBindDebitCardResp.getStatus() == SignCardResultCode.FAILED) {
            throw new CjjClientException(ErrorResponseConstants.SIGN_VERIFY_ERR_CODE,
                    SignErrorPromptConfig.getVerifyMsg(configs.getSignErrorPromptConfig()));
        }

        String cardId = resumeBindDebitCardResp.getCardId();
        // 获取Confplus配置推荐签约资方列表
        List<String> recommendSignCapital = configs.getRecommendSignCapital();

        if (!recommendSignCapital.contains(assertBank)) {
            return stopVerifyResp;
        }

        // 获取未签约资方列表
        final List<String> signedBanksCache = cacheService.getAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId));
        signedBanksCache.add(assertBank);
        Sets.SetView<String> notSignedSet = Sets.difference(Sets.newLinkedHashSet(recommendSignCapital), Sets.newLinkedHashSet(signedBanksCache));

        // 更新缓存中已签约资方列表
        cacheService.rightPush(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), assertBank, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
        if (CollectionUtils.isEmpty(notSignedSet)) {
            return stopVerifyResp;
        }

        return SignPaymentVerifyResp.builder().needSend(true).build();
    }

    // 获取未签约资方列表
    private Sets.SetView<String> getNotSignBanks(String uid, DefaultDebitCardBo debitCardBo, List<String> recommendSignCapital, String lendType) {
        // 对比缓存，获取未签约资方列表
        final String cardId = debitCardBo.getCardId();
        final String cardNo = debitCardBo.getCardNo();
        final String cardBankName = debitCardBo.getCardBankName();
        final List<String> signedBanksCache = cacheService.getAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId));
        Set<String> notSignBanks = Sets.difference(Sets.newLinkedHashSet(recommendSignCapital), Sets.newLinkedHashSet(signedBanksCache));

        // 一键贷二期需要从缓存中获取资方列表，取交集
        if (LendTypeUtil.isLightPreLoan(lendType)) {
            List<String> lightBanks = lightPreLoanCacheService.getLightBanks(uid);
            log.info("一键贷资方列表,lightBanks{}:", lightBanks);
            List<String> collect = new ArrayList<>();
            for (String lightBank : lightBanks) {
                boolean channelCredited = lendH5ApplyService.isChannelCreditedV2(uid, lightBank, null);
                if (channelCredited) {
                    collect.add(lightBank);
                }
            }
            log.info("授信渠道方列表,collect:{}", collect);
            notSignBanks = Sets.newLinkedHashSet(collect);
//            Set<String> lightBankSets = Sets.newLinkedHashSet(lightBanks);
//            notSignBanks = Sets.union(Sets.intersection(notSignBanks, lightBankSets), Sets.difference(lightBankSets, notSignBanks));
        }

        // 调用RPC后 确认已签约的资方
        List<String> signedBanks = notSignBanks.stream()
                .filter(bank -> (!rpcServiceWrapper.isSupportSign(cardBankName, cardNo, bank) || rpcServiceWrapper.getSignStatus(uid, bank, cardNo)))
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(signedBanks)) {
            cacheService.rightPushAll(String.format(REDIS_SIGNED_BANKS_KEY_FORMAT, uid, cardId), signedBanks, REDIS_SIGNED_BANKS_TIMEOUT, TimeUnit.HOURS);
        }
        log.info("确认已签约的资方,signedBanks:{}", signedBanks);

        return Sets.difference(notSignBanks, Sets.newLinkedHashSet(signedBanks));
    }

    private PreSignPaymentResp buildPreSignResponse(DefaultDebitCardResp debitCardResp, SignStatusEnum signStatusEnum, String assetBank, String assetId, String reSignScene, String accountType) {
        BankSignPageConfig bankSignPageConfig = configs.getBankSignPageConfig();
        Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
        String cardBankName = debitCardResp.getCardBankName();
        CardView cardView = cardViewSettings.get(cardBankName);
        if (cardView == null) {
            cardView = cardViewSettings.get(DEFAULT_CARD_BANK_NAME);
        }

        // 获取用户的居住地信息
        LendLocationDto lendLocationInfo = buildLocationInfo(assetBank, assetId, reSignScene, accountType);

        // 获取协议信息
        ContractInfoBo contractInfo = buildContractInfo(assetBank);

        PreSignPaymentResp resp = PreSignPaymentResp.builder()
                .status(signStatusEnum)
                .topColor(cardView.getStartColor())
                .bottomColor(cardView.getEndColor())
                .cardLogoUrl(cardView.getLogo())
                .signNotice(BankSignPageConfig.getNotice(bankSignPageConfig))
                .signTip(BankSignPageConfig.getTip(bankSignPageConfig))
                .cardId(debitCardResp.getCardId())
                .bankName(cardBankName)
                .lendLocationDto(lendLocationInfo)
                .contract(contractInfo)
                .build();
        CardWrapper cardInfo = rpcServiceWrapper.getCardInfo(debitCardResp.getCardId());
        if (cardInfo != null) {
            resp.setShortCardNo(LoandealUtils.getCardTailNumber(cardInfo.getCard().getCardNo(), 4));
            resp.setMobile(cardInfo.getCard().getMobile());
        }
        return resp;
    }

}
