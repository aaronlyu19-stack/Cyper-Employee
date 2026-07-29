package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.TrialSchemeCardBuildParamBo;
import cn.caijiajia.hbloandeal.bo.card.CardAsyConfig;
import cn.caijiajia.hbloandeal.bo.card.CardMsgConfig;
import cn.caijiajia.hbloandeal.bo.card.OneKeyBindGuideBo;
import cn.caijiajia.hbloandeal.bo.card.TrialschemeCardListOptimizeConfBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.constant.CardType;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.bo.constant.signcard.VCodeSceneCode;
import cn.caijiajia.hbloandeal.common.bo.CardFilterCacheInfoBo;
import cn.caijiajia.hbloandeal.common.bo.CardFilterHandleContext;
import cn.caijiajia.hbloandeal.common.bo.SupportBankBo;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.common.resp.LendUserCardDataResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.UserCardMsgConfig;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.lend.v2.common.CardListSwitch;
import cn.caijiajia.hbloandeal.lend.v2.common.LendCardDto;
import cn.caijiajia.hbloandeal.lend.v2.common.RepayCardDto;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSubSceneEnum;
import cn.caijiajia.hbloandeal.service.*;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.UserCardService;
import cn.caijiajia.hbloandeal.service.lendApplet.AppletSupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.CardTransferLendEngineCardList;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.PaymentTransferLendEngineCardList;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.henginesdk.api.HEngineInvokeClient;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import cn.caijiajia.lendengine.common.req.LendGetUserCardDataReq;
import cn.caijiajia.lendengine.common.resp.LendGetUserCardDataResp;
import cn.caijiajia.loanproduct.common.constant.card.CardOperateTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

/**
 * LendV2CardService - 借款2.0-卡相关操作；
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 **/
@Service
@Slf4j
public class LendV2CardService {

    private static final List<String> USE_DEBIT_ONLY_BIZ_TYPE_CODES = ImmutableList.of(BizTypeCode.CASH.name(), BizTypeCode.LARGE_LOAN.name(), BizTypeCode.HUGE_LOAN.name(), BizTypeCode.BUSINESS_LOAN.name(), BizTypeCode.HB_IMPREST.name(), BizTypeCode.TRIAL_FUND.name());

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private UserCardService userCardService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private Configs configs;

    @Autowired
    private CardDataFeignClient cardDataFeignClient;

    @Autowired
    private HEngineInvokeClient hEngineInvokeClient;

    @Autowired
    private AppletSupportService appletSupportService;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private BankDataFeignClient bankDataFeignClient;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private LendV2CardRebuildService lendV2CardRebuildService;

    @Autowired
    private DecisionInvokeService decisionInvokeService;

    @Autowired
    private LendV5SupportService lendV5SupportService;
    @Resource
    private CustomerSdkSupportService customerSdk;


    private static final String BANK_ASSET_SEPRATOR = "-";

    private static final String SYMBOL = "&";

    private static final String CARD_AVAILABLE_FILTER = "CARD_AVAILABLE_FILTER";

    private static final ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);

    /**
     * 获取用户的卡列表；
     */

    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRAIL_CARD_LIST, contextSourceType = ContextSourceType.METHOD_PARAM)
    public LendAndRepayCardDto obtainCardInfoResp(@FlowNodeBizData(type = ContextBizDataType.UID) String uid, String assetBank, String assetId, String bizType, String lendCardId, String repayCardId, LendSchemeSceneEnum scene, Integer lendAmt, @FlowNodeBizData(type = ContextBizDataType.NO) String loanLifeToken, String trialSchemeSubScene) {

        TrialSchemeCardBuildParamBo cardBuildParam = TrialSchemeCardBuildParamBo.builder()
                .uid(uid)
                .assetBank(assetBank)
                .assetId(assetId)
                .bizType(bizType)
                .lendAmt(lendAmt)
                .lendCardId(lendCardId)
                .repayCardId(repayCardId)
                .scene(scene)
                .loanLifeToken(loanLifeToken)
                .lendScene(LendTypeEnum.LOAN.name())
                .trialSchemeSubScene(trialSchemeSubScene)
                .build();

        // 根据优化开关判断，如果开关打开且是重资产资方，则走新的获取卡列表逻辑
        if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_TS_CARD_LIST) && StringUtils.isNotBlank(assetBank) && assetBankConfigService.heavyAssetBank(assetBank)) {
            return lendV2CardRebuildService.obtainHeavyLendCardList(cardBuildParam);
        } else {
            return lendV2CardRebuildService.obtainCardInfoResp(cardBuildParam);
        }
    }

    /**
     * 前置表记录可用卡数量
     *
     * @param loanLifeToken       借款生命周期
     * @param lendAndRepayCardDto 卡信息
     */
    public void schemeSupportCardTotalRecord(String loanLifeToken, LendAndRepayCardDto lendAndRepayCardDto) {
        try {
            LendCardDto lendCardDto = lendAndRepayCardDto.getLendCardDto();
            RepayCardDto repayCardDto = lendAndRepayCardDto.getRepayCardDto();
            Integer creditSum = null;
            Integer debitSum = null;
            if (null != lendCardDto && CollectionUtils.isNotEmpty(lendCardDto.getLendCardList())) {
                List<CardInfoResp.CardInfo> lendCardList = lendCardDto.getLendCardList().stream().filter(CardInfoResp.CardInfo::getAvailable).collect(Collectors.toList());
                creditSum = lendCardList.size();
            }
            if (null != repayCardDto && CollectionUtils.isNotEmpty(repayCardDto.getRepayCardList())) {
                List<CardInfoResp.CardInfo> repayCardList = repayCardDto.getRepayCardList().stream().filter(CardInfoResp.CardInfo::getAvailable).collect(Collectors.toList());
                debitSum = repayCardList.size();
            }
            lendPrepositionRecordService.storageSchemeSupportCardTotalRecord(loanLifeToken, creditSum, debitSum);
        } catch (Exception e) {
            log.info("前置表记录可用卡数量异常:loanLifeToken-{}", loanLifeToken, e);
        }
    }

    /**
     * 去paymentEngine获取卡列表
     *
     * @param uid
     * @param assetBank
     * @param assetId
     * @param bizType
     * @return 用户卡列表
     */
    public LendGetUserCardDataResp getUserCardByPaymentEngine(String uid, String assetBank, String assetId, String bizType) {
        LendGetUserCardDataResp cardDataResp = new LendGetUserCardDataResp();
        CardInfoReq cardInfoReq = CardInfoReq.builder()
                .uid(uid)
                .assetBank(BankEnum.valueOf(assetBank))
                .assetId(assetId)
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiType(BusinessTypeEnum.valueOf(bizType))
                .build();
        cn.caijiajia.paymentengine.common.response.CardInfoResp cardInfoList = cardDataFeignClient.getCardInfoList(cardInfoReq);
        List<CardInfoVo> creditCardList = Lists.newArrayList();
        List<CardInfoVo> debitCardList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(cardInfoList.getCardInfoList())) {
            creditCardList = cardInfoList.getCardInfoList().stream().filter(cardInfoVo -> CardType.CREDIT.name().equals(cardInfoVo.getCardType())).collect(Collectors.toList());
            debitCardList = cardInfoList.getCardInfoList().stream().filter(cardInfoVo -> CardType.DEBIT.name().equals(cardInfoVo.getCardType())).collect(Collectors.toList());
        }

        List<UserCardBo> creditCards = new PaymentTransferLendEngineCardList().transfer(creditCardList);
        List<UserCardBo> debitCards = new PaymentTransferLendEngineCardList().transfer(debitCardList);

        // REQ-23792 只用信用飞和小赢从paymentengine获取的银行卡只展示第一张
        if (BankEnum.CREDITFLY.name().equals(assetBank) || BankEnum.XYFUND.name().equals(assetBank)) {
            List<UserCardBo> creditCardFirst = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(creditCards)) {
                creditCardFirst.add(creditCards.get(0));
            }

            List<UserCardBo> debitCardFirst = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(debitCards)) {
                debitCardFirst.add(debitCards.get(0));
            }
            cardDataResp.setCreditCardList(creditCardFirst);
            cardDataResp.setDebitCardList(debitCardFirst);
        } else {
            cardDataResp.setCreditCardList(creditCards);
            cardDataResp.setDebitCardList(debitCards);
        }
        return cardDataResp;
    }


    /**
     * 构建卡列表返回
     *
     * @param lendUserCardDataResp
     * @param lendAndRepayCardIdDto
     * @param bizType
     * @param useDebitOnly
     * @param lightAsset
     * @param scene
     * @param assetBank
     * @param lendAmt
     * @param loanLifeToken
     * @param lendScene
     * @param uid
     * @param assetId
     * @return
     */
    public LendAndRepayCardDto buildCardInfoResp(LendUserCardDataResp lendUserCardDataResp, LendAndRepayCardIdDto lendAndRepayCardIdDto, String bizType, boolean useDebitOnly, boolean lightAsset, LendSchemeSceneEnum scene, String assetBank, Integer lendAmt, String loanLifeToken, String lendScene, String uid, String assetId, String subScene) {
        List<CardInfoResp.CardInfo> lendCardList = Lists.newArrayList();
        List<CardInfoResp.CardInfo> repayCardList = null;
        CardInfoResp.DefaultCardInfo lendDefaultCard;
        CardInfoResp.DefaultCardInfo repayDefaultCard = null;
        LendGetUserCardDataResp cardDataResp = lendUserCardDataResp.getLendGetUserCardDataResp();

        // 需要重新认证的银行卡
        List<CardInfoResp.CardInfo> retryAuthAbleList = Lists.newArrayList();
        boolean cardOptimizeSwitch = needRetryAuthScene(lendUserCardDataResp, assetBank, lendScene, lightAsset);

        // 借款卡和还款卡都是储蓄卡；
        if (useDebitOnly) {
            // 借款流程卡优化  借款场景(不包括预借款场景)
            if (cardOptimizeSwitch) {
                // 去card获取所有卡列表
                lendCardList = getCardInfosByCard(lendAndRepayCardIdDto.getLendCardId(), uid, lendCardList, cardDataResp, retryAuthAbleList, CardType.DEBIT.name(), true);
                // by 资方过滤不支持的银行卡
                userCardService.filterCardByBankAndAssetId(lendCardList, assetBank, assetId);
            } else {
                lendCardList = userCardBoList2CardInfoList(cardDataResp.getDebitCardList(), true, lendAndRepayCardIdDto.getLendCardId());
                //过滤不支持的银行卡
                userCardService.filterUnSupportCard(lendCardList);
            }

            // 特殊条件卡打标（二类户卡 sparkling）
            specialFilterCard(lendCardList, lendAmt, loanLifeToken, lendAndRepayCardIdDto, true, lendScene, assetBank, retryAuthAbleList, assetId);

            // 通过校验之后要将之前存在的银行卡进行重新认证
            findAvailableRetryAuth(lendCardList, retryAuthAbleList, lightAsset);

            if ((null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name()))) {
                defaultSupportCardConvenient(lendCardList, lendAndRepayCardIdDto, true);
            }

            // 设置默认卡
            lendDefaultCard = cardInfo2DefaultCardInfo(loanLifeToken, lendCardList, lendAndRepayCardIdDto.getLendCardId(), true, true, lightAsset, lendScene, subScene);
        }
        // 借款卡为信用卡，还款卡为储蓄卡；
        else {
            lendCardList = userCardBoList2CardInfoList(cardDataResp.getCreditCardList(), false, lendAndRepayCardIdDto.getLendCardId());
            lendDefaultCard = cardInfo2DefaultCardInfo(loanLifeToken, lendCardList, lendAndRepayCardIdDto.getLendCardId(), false, false, lightAsset, lendScene, subScene);
            if (cardOptimizeSwitch) {
                // 去card获取所有卡列表
                repayCardList = getCardInfosByCard(lendAndRepayCardIdDto.getRepayCardId(), uid, lendCardList, cardDataResp, retryAuthAbleList, CardType.DEBIT.name(), false);
                // by 资方过滤不支持的银行卡
                userCardService.filterCardByBankAndAssetId(lendCardList, assetBank, assetId);
            } else {
                repayCardList = userCardBoList2CardInfoList(cardDataResp.getDebitCardList(), false, lendAndRepayCardIdDto.getRepayCardId());
                //过滤不支持的银行卡
                userCardService.filterUnSupportCard(repayCardList);
            }

            // 特殊条件卡打标（二类户卡 sparkling）
            specialFilterCard(repayCardList, lendAmt, loanLifeToken, lendAndRepayCardIdDto, false, lendScene, assetBank, retryAuthAbleList, assetId);

            // 通过校验之后要将之前存在的银行卡进行重新认证
            findAvailableRetryAuth(repayCardList, retryAuthAbleList, lightAsset);

            if ((null != scene && LendSchemeSceneEnum.isConvenientLend(scene.name()))) {
                defaultSupportCardConvenient(repayCardList, lendAndRepayCardIdDto, false);
            }
            repayDefaultCard = cardInfo2DefaultCardInfo(loanLifeToken, repayCardList, lendAndRepayCardIdDto.getRepayCardId(), true, false, lightAsset, lendScene, subScene);
        }

        // 需资方二次绑卡，卡列表打标,隐藏换绑卡弹窗
        markDoubleBindCardByAssetBank(lendUserCardDataResp, lendDefaultCard, assetBank, lendCardList);

        // 卡是否可用对客信息埋点
        logMonitorService.trialSchemeCardListAvailableMsg(lendCardList, repayCardList, loanLifeToken, lendScene);

        // 一键绑卡引导信息
        OneKeyBindGuideBo oneKeyBindGuideBo = oneKeyBindGuideText(lendScene);

        return getLendAndRepayCardDto(lendAndRepayCardIdDto, bizType, useDebitOnly, lendCardList, repayCardList, lendDefaultCard, repayDefaultCard, cardOptimizeSwitch, oneKeyBindGuideBo);
    }

    /**
     * 组装试算卡列表返回
     *
     * @param lendAndRepayCardIdDto
     * @param bizType
     * @param useDebitOnly
     * @param lendCardList
     * @param repayCardList
     * @param lendDefaultCard
     * @param repayDefaultCard
     * @param cardOptimizeSwitch
     * @param oneKeyBindGuideBo
     * @return
     */
    public LendAndRepayCardDto getLendAndRepayCardDto(LendAndRepayCardIdDto lendAndRepayCardIdDto, String bizType, boolean useDebitOnly, List<CardInfoResp.CardInfo> lendCardList, List<CardInfoResp.CardInfo> repayCardList, CardInfoResp.DefaultCardInfo lendDefaultCard, CardInfoResp.DefaultCardInfo repayDefaultCard, boolean cardOptimizeSwitch, OneKeyBindGuideBo oneKeyBindGuideBo) {
        // 切换卡列表不试算灰度
        boolean switchCardNoTrial = lendSchemeConfigs.getCardNoTrailConfig().isExchangeCardNoTrail();

        // 借现金；
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(bizType)).orElse(new LendV2PageBo());

        if (useDebitOnly) {
            LendAndRepayCardDto lendAndRepayCardDto = LendAndRepayCardDto.builder()
                    .lendCardDto(
                            LendCardDto.builder()
                                    .lendCardKey(lendV2PageBo.getUseDebitOnlyKey())
                                    .lendCardNotice(lendV2PageBo.getUseDebitOnlyNotice())
                                    .lendCardInfo(lendDefaultCard)
                                    .lendCardList(lendCardList)
                                    .oneKeyBindGuideText(oneKeyBindGuideBo.getOneKeyBindGuideText())
                                    .useLendCardAsRepayCard(useDebitOnly)
                                    .addCardAutoJump(oneKeyBindGuideBo.getAddCardAutoJump())
                                    .build()
                    )
                    .cardListSwitch(CardListSwitch.builder().newStyleSwitch(cardOptimizeSwitch).switchCardNoTrial(switchCardNoTrial).build())
                    .lendCardId(lendAndRepayCardIdDto.getLendCardId())
                    .repayCardId(lendAndRepayCardIdDto.getRepayCardId())
                    .build();
            if (configs.getLendV2RepayCardEmptySwitch() != null
                    && configs.getLendV2RepayCardEmptySwitch() == 1
                    && BizTypeCode.isBalanceTransfer(bizType)) {
                lendAndRepayCardDto.setRepayCardDto(RepayCardDto.builder().build());
            }
            return lendAndRepayCardDto;
        }
        // 还信用卡；
        return LendAndRepayCardDto.builder()
                .lendCardDto(
                        LendCardDto.builder()
                                .lendCardKey(lendV2PageBo.getLendCardKey())
                                .lendCardNotice(lendV2PageBo.getLendCardNotice())
                                .lendCardInfo(lendDefaultCard)
                                .lendCardList(lendCardList)
                                .useLendCardAsRepayCard(useDebitOnly)
                                .addCardAutoJump(oneKeyBindGuideBo.getAddCardAutoJump())
                                .oneKeyBindGuideText(oneKeyBindGuideBo.getOneKeyBindGuideText())
                                .build()
                )
                .repayCardDto(
                        RepayCardDto.builder()
                                .repayCardKey(lendV2PageBo.getRepayCardTitle())
                                .repayCardNotice(lendV2PageBo.getRepayCardNotice())
                                .repayCardInfo(repayDefaultCard)
                                .repayCardList(repayCardList)
                                .useLendCardAsRepayCard(useDebitOnly)
                                .addCardAutoJump(oneKeyBindGuideBo.getAddCardAutoJump())
                                .oneKeyBindGuideText(oneKeyBindGuideBo.getOneKeyBindGuideText())
                                .build()
                )
                .cardListSwitch(CardListSwitch.builder().newStyleSwitch(cardOptimizeSwitch).switchCardNoTrial(switchCardNoTrial).build())
                .lendCardId(lendAndRepayCardIdDto.getLendCardId())
                .repayCardId(lendAndRepayCardIdDto.getRepayCardId())
                .build();
    }

    /**
     * 获取一键绑卡文案引导
     *
     * @param loanLifeToken
     * @param lendType
     * @return
     */
    public OneKeyBindGuideBo oneKeyBindGuideText(String lendType) {
        try {
            String oneKeyBindGuideText = "";
            TrialschemeCardListOptimizeConfBo cardListOptimizeConfBo = configs.getCardListOptimizeConfBo();
            // 主营借款处理、预借款处理
            if (LendTypeEnum.LOAN.name().equals(lendType) || LendTypeEnum.PRELOAN.name().equals(lendType)) {
                return dealLoanOneKeyBind(cardListOptimizeConfBo);
            }
            log.error("oneKeyBindGuideText异常，未命中任何借款类型:{}", lendType);
            return OneKeyBindGuideBo.builder()
                    .oneKeyBindGuideText(oneKeyBindGuideText)
                    .addCardAutoJump(false)
                    .build();
        } catch (Exception e) {
            log.warn("获取一键绑卡文案引导 error:", e);
            return OneKeyBindGuideBo.builder()
                    .oneKeyBindGuideText("")
                    .addCardAutoJump(false)
                    .build();
        }
    }

    public boolean needRetryAuthScene(LendUserCardDataResp lendUserCardDataResp, String assetBank, String lendScene, boolean lightAsset) {
        if (BankEnum.CREDITFLY.name().equals(assetBank) || BankEnum.XYFUND.name().equals(assetBank)) {
            // 小赢和信用飞只有paymentengine返回空列表才走重新认证
            boolean needRetryAuth = false;
            if (HbLoandealConstants.PAYMENTENGINE.equals(lendUserCardDataResp.getDataSource())) {
                if (CollectionUtils.isEmpty(lendUserCardDataResp.getLendGetUserCardDataResp().getDebitCardList())) {
                    needRetryAuth = true;
                }
            }
            // 当前只有轻资产才需要展示重新认证，详见REQ-29353
            return lightAsset && lendSchemeConfigs.getCardListOptimize().isCardOptimizeSwitch() && LendTypeEnum.LOAN.name().equals(lendScene) && needRetryAuth;
        } else {
            // 跳转到外部绑卡的资方不走重新认证逻辑
            boolean outsideAssetBind = Objects.nonNull(configs.getOutSideBindCardPageBo())
                    && CollectionUtils.isNotEmpty(configs.getOutSideBindCardPageBo().getLendAssetBanks())
                    && configs.getOutSideBindCardPageBo().getLendAssetBanks().contains(assetBank);
            return lightAsset && lendSchemeConfigs.getCardListOptimize().isCardOptimizeSwitch() && LendTypeEnum.LOAN.name().equals(lendScene) && !outsideAssetBind;
        }
    }

    /**
     * 通过校验之后要将之前存在的银行卡进行重新认证
     *
     * @param lendCardList
     * @param retryAuthAbleList
     */
    public void findAvailableRetryAuth(List<CardInfoResp.CardInfo> lendCardList, List<CardInfoResp.CardInfo> retryAuthAbleList, Boolean lightAsset) {
        if (CollectionUtils.isNotEmpty(retryAuthAbleList) && CollectionUtils.isNotEmpty(lendCardList)) {
            List<String> retryAuthAbleCardIdList = retryAuthAbleList.stream().map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList());
            // 找到card系统中能重新认证的cardId
            List<CardInfoResp.CardInfo> retryAuthAbleCardIdResult = lendCardList.stream().filter(item -> item.getAvailable() && retryAuthAbleCardIdList.contains(item.getCardId())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(retryAuthAbleCardIdResult)) {
                List<String> cardIdList = retryAuthAbleCardIdResult.stream().map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList());
                for (CardInfoResp.CardInfo cardInfo : retryAuthAbleCardIdResult) {
                    // 将卡设置成不可用 并可以重新认证
                    cardInfo.setAvailable(false);
                    // 轻资产借款的卡且资方支持才展示重新认证
                    cardInfo.setRetryAuthAble(BooleanUtils.isTrue(lightAsset) && !cardInfo.isUnSupportCardFlag());
                    cardInfo.setCardAvailableTips(configs.getUserCardListConfig().getRetryAuthAbleMsg());
                }
                List<CardInfoResp.CardInfo> lendCardResultList = lendCardList.stream().filter(item -> !cardIdList.contains(item.getCardId())).collect(Collectors.toList());
                lendCardList.clear();
                lendCardList.addAll(lendCardResultList);
                lendCardList.addAll(retryAuthAbleCardIdResult);
            }
        }
    }

    // 从card系统获取卡列表
    private List<CardInfoResp.CardInfo> getCardInfosByCard(String cardId, String uid, List<CardInfoResp.CardInfo> lendCardList, LendGetUserCardDataResp cardDataResp, List<CardInfoResp.CardInfo> retryAuthAbleList, String cardType, boolean useDebitCardOnly) {
        // 客户中心sdk迁移
        CardBriefsResp cardBriefsResp = customerSdk.getCardBriefs(uid);
        List<CardBriefsResp.CardBrief> cardBriefs = cardBriefsResp.getCardBriefs();
        if (CollectionUtils.isNotEmpty(cardBriefs)) {
            // 过滤预绑卡
            List<CardBriefsResp.CardBrief> creditCardList = cardBriefs.stream().filter(cardBrief -> !cardBrief.isPrebound() && CardType.CREDIT.name().equals(cardBrief.getCardType().name()) && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER)).collect(Collectors.toList());
            List<CardBriefsResp.CardBrief> debitCardList = cardBriefs.stream().filter(cardBrief -> !cardBrief.isPrebound() && CardType.DEBIT.name().equals(cardBrief.getCardType().name()) && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER)).collect(Collectors.toList());
            // 给所有的card进行打标  是否有资方绑卡
            List<UserCardBo> creditCardListResp = cardDataResp.getCreditCardList();
            List<UserCardBo> debitCardListResp = cardDataResp.getDebitCardList();

            // 获取card和le or paymentEngine卡列表的差集
            List<String> debitCardIds = CardType.DEBIT.name().equals(cardType) ? debitCardListResp.stream().map(UserCardBo::getCardId).collect(Collectors.toList()) : creditCardListResp.stream().map(UserCardBo::getCardId).collect(Collectors.toList());
            List<CardBriefsResp.CardBrief> diffCardIdList = CardType.DEBIT.name().equals(cardType) ? debitCardList.stream().filter(item -> !debitCardIds.contains(item.getCardId())).collect(Collectors.toList()) : creditCardList.stream().filter(item -> !debitCardIds.contains(item.getCardId())).collect(Collectors.toList());
            List<UserCardBo> cardListResp = CardType.DEBIT.name().equals(cardType) ? debitCardListResp : creditCardListResp;
            if (CollectionUtils.isNotEmpty(diffCardIdList)) {
                List<UserCardBo> diffUserCardBo = new CardTransferLendEngineCardList().transfer(diffCardIdList);
                // 构建返回的银行卡列表
                lendCardList = userCardBoList2CardInfoListV2(cardListResp, diffUserCardBo, retryAuthAbleList, useDebitCardOnly, cardId);
            } else {
                // 如果没有差异的卡
                lendCardList = userCardBoList2CardInfoList(cardListResp, useDebitCardOnly, cardId);
            }
        }
        return lendCardList;
    }

    /**
     * 特殊条件卡打标（二类户卡 sparkling）
     *
     * @param cardList
     */
    public void specialFilterCard(List<CardInfoResp.CardInfo> cardList, Integer lendAmt, String loanlifetoken, LendAndRepayCardIdDto lendAndRepayCardIdDto, boolean isLend, String scene, String assetBank, List<CardInfoResp.CardInfo> retryAuthAbleList, String assetId) {

        // 执行二类户卡打标策略
        cardList = handleFilterCardByHengine(cardList, lendAmt, loanlifetoken, scene, assetBank, assetId);
        if (cardList == null) return;

        // 默认卡切换（如果原默认卡过滤后不可用）
        trsnferDefaultCardId(cardList, lendAndRepayCardIdDto, isLend, retryAuthAbleList);
    }

    /**
     * 执行二类户卡打标策略
     *
     * @param cardList
     * @param lendAmt
     * @param loanlifetoken
     * @param scene
     * @param assetBank
     * @param assetId
     * @return
     */
    @Nullable
    public List<CardInfoResp.CardInfo> handleFilterCardByHengine(List<CardInfoResp.CardInfo> cardList, Integer lendAmt, String loanlifetoken, String scene, String assetBank, String assetId) {
        //获取当前资方bank
        if (CollectionUtils.isEmpty(cardList) || (StringUtils.isNotBlank(assetBank) && configs.getDoubleBindCardList().contains(assetBank))) {
            return null;
        }

        // 卡列表接策略进行筛选
        Future<List<CardInfoResp.CardInfo>> future = futureHandleCardFilter(cardList, lendAmt, loanlifetoken, scene, assetBank, assetId);

        try {
            // 获取结果
            if (Objects.nonNull(future)) {
                List<CardInfoResp.CardInfo> cardInfos = future.get(configs.getCardFilterSprklingTimeOut(), TimeUnit.MILLISECONDS);
                if (CollectionUtils.isNotEmpty(cardInfos)) {
                    cardList = cardInfos;
                }
            }
        } catch (Exception e) {
            log.info("获取卡执行sparkling执行结果异常,{},{}", ParameterThreadLocal.getUid(), JSON.toJSONString(cardList), e);
            if (e instanceof TimeoutException) {
                logMonitorService.logCardFilterSparklingErr(ParameterThreadLocal.getUid(), "获取卡执行sparkling超时", cardList);
            } else {
                logMonitorService.logCardFilterSparklingErr(ParameterThreadLocal.getUid(), "获取卡执行sparkling异常", cardList);
            }
        }
        return cardList;
    }

    /**
     * 默认卡切换（如果原默认卡过滤后不可用）
     *
     * @param cardList
     * @param lendAndRepayCardIdDto
     * @param isLend
     */
    private void trsnferDefaultCardId(List<CardInfoResp.CardInfo> cardList, LendAndRepayCardIdDto lendAndRepayCardIdDto, Boolean isLend, List<CardInfoResp.CardInfo> retryAuthAbleList) {
        try {
            // 如果默认还款卡不可用，则选出最新借还款卡
            boolean defaultLendCardId = false;
            boolean defaultRepayCardId = false;
            if (StringUtils.isNotBlank(lendAndRepayCardIdDto.getLendCardId())) {
                defaultLendCardId = cardList.stream().anyMatch(x -> x.getCardId().equals(lendAndRepayCardIdDto.getLendCardId()) && x.getAvailable());
            }
            if (StringUtils.isNotBlank(lendAndRepayCardIdDto.getRepayCardId())) {
                defaultRepayCardId = cardList.stream().anyMatch(x -> x.getCardId().equals(lendAndRepayCardIdDto.getRepayCardId()) && x.getAvailable());
            }
            List<String> retryAuthCardIds = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(retryAuthAbleList)) {
                retryAuthCardIds = retryAuthAbleList.stream().map(CardInfoResp.CardInfo::getCardId).collect(Collectors.toList());
            }
            for (CardInfoResp.CardInfo cardInfo : cardList) {
                if (BooleanUtils.isTrue(cardInfo.getAvailable()) && !retryAuthCardIds.contains(cardInfo.getCardId())) {
                    cardInfo.setSelected(true);
                    if (BooleanUtils.isTrue(isLend) && !defaultLendCardId) {
                        lendAndRepayCardIdDto.setLendCardId(cardInfo.getCardId());
                    } else if (!defaultRepayCardId) {
                        lendAndRepayCardIdDto.setRepayCardId(cardInfo.getCardId());
                    }
                    break;
                }
            }
        } catch (Exception e) {
            log.warn("默认卡切换（如果原默认卡过滤后不可用）执行异常,{},{}", JSON.toJSONString(cardList), ParameterThreadLocal.getUid(), e);
        }

    }

    /**
     * 异步处理卡过滤
     *
     * @param cardList
     * @return
     */
    private Future<List<CardInfoResp.CardInfo>> futureHandleCardFilter(List<CardInfoResp.CardInfo> cardList, Integer lendAmt, String loanLifeToken, String scene, String assetBank, String assetId) {
        try {
            final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
            return executorService.submit(() -> {
                // 借款卡过滤
                return cardFilterBySparkling(cardList, allParamsMap, lendAmt, loanLifeToken, scene, assetBank, assetId);
            });
        } catch (Exception e) {
            log.warn("执行借还款卡筛选异常，{}", ParameterThreadLocal.getUid(), e);
        }
        return null;
    }

    /**
     * 借助sparkling策略过滤卡
     *
     * @param cardList
     * @param allParamsMap
     */
    private List<CardInfoResp.CardInfo> cardFilterBySparkling(List<CardInfoResp.CardInfo> cardList, Map<String, Object> allParamsMap, Integer lendAmt, String loanLifeToken, String scene, String assetBank, String assetId) {

        if (CollectionUtils.isNotEmpty(cardList)) {
            return cardList.parallelStream().filter(cardInfo -> {
                ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
                if (cardInfo.getAvailable() && cn.caijiajia.card.common.constant.CardType.DEBIT.equals(cardInfo.getCardType())) {
                    // 现从缓存取，如果取不到则走sparkling获取
                    String cardFilterInfoByCache = lendV2CacheService.getFilterCardInfo(cardInfo.getCardId(), lendAmt, loanLifeToken);
                    if (StringUtils.isNotBlank(cardFilterInfoByCache)) {
                        CardFilterCacheInfoBo cardFilterCacheInfoBo = JSON.parseObject(cardFilterInfoByCache, CardFilterCacheInfoBo.class);
                        cardInfo.setAvailable(cardFilterCacheInfoBo.getAvailable());
                        if (!cardInfo.isUnSupportCardFlag()) {
                            cardInfo.setCardAvailableTips(cardFilterCacheInfoBo.getMsg());
                        }
                        if (BooleanUtils.isTrue(cardInfo.getSelected())) {
                            cardInfo.setSelected(false);
                        }
                    } else {
                        // 开启bizflow执行sparkling 进行卡过滤
                        handleCardFilterBySparkling(cardInfo, lendAmt, loanLifeToken, scene, assetBank, assetId);
                    }
                }
                return true;
            }).collect(Collectors.toList());
        } else {
            return null;
        }
    }

    /**
     * 开启bizflow执行sparkling 进行卡过滤
     *
     * @param cardInfo
     */
    private void handleCardFilterBySparkling(CardInfoResp.CardInfo cardInfo, Integer lendAmt, String loanLifeToken, String scene, String assetBank, String assetId) {
        CardFilterCacheInfoBo cardFilterCacheInfoBo;
        if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_CARD_FILTER_STRATEGY)) {
            // 通过jar包直调策略
            cardFilterCacheInfoBo = cardFilterInfoByHengine(cardInfo, lendAmt, loanLifeToken, scene, assetBank, assetId);
        } else {
            // 通过bizflow调用策略
            cardFilterCacheInfoBo = cardFilterInfoByBf(cardInfo, lendAmt, loanLifeToken, scene, assetBank, assetId);
        }

        if (Objects.nonNull(cardFilterCacheInfoBo) && Objects.nonNull((cardFilterCacheInfoBo.getAvailable()))) {
            log.info("sparkling执行卡过滤执行结果:{},{}", JSON.toJSONString(cardFilterCacheInfoBo), JSON.toJSONString(cardInfo));
            cardInfo.setAvailable(cardFilterCacheInfoBo.getAvailable());
            if (!cardInfo.isUnSupportCardFlag()) {
                cardInfo.setCardAvailableTips(cardFilterCacheInfoBo.getMsg());
            }
            if (BooleanUtils.isTrue(cardInfo.getSelected())) {
                cardInfo.setSelected(false);
            }
            // 缓存sparkling执行信息signResume(
            lendV2CacheService.cacheFilterCardInfo(cardFilterCacheInfoBo, cardInfo.getCardId(), lendAmt, loanLifeToken);
        }
    }

    /**
     * 通过jar包直调策略
     *
     * @param cardInfo      卡信息
     * @param lendAmt       借款金额
     * @param loanLifeToken 借款流水号
     * @param scene         场景
     * @param assetBank     资方
     * @param assetId       资金包
     * @return 卡过滤信息
     */
    private CardFilterCacheInfoBo cardFilterInfoByHengine(CardInfoResp.CardInfo cardInfo, Integer lendAmt, String loanLifeToken, String scene, String assetBank, String assetId) {

        try {
            // 组装执行参数，通过jar包调用策略
            Map<String, Object> requestParams = Maps.newHashMap();
            requestParams.put(HbLoandealConstants.CARD_ID, cardInfo.getCardId());
            requestParams.put(HbLoandealConstants.LEND_AMT, lendAmt);
            requestParams.put(HbLoandealConstants.SCENE, scene);
            requestParams.put(HbLoandealConstants.ASSET_BANK, assetBank);
            requestParams.put(HbLoandealConstants.ASSET_ID, assetId);
            requestParams.put(HbLoandealConstants.LOAN_LIFE_TOKEN, loanLifeToken);
            Map cardFilterCacheInfoBoMap = decisionInvokeService.handleDecisionInvoke(requestParams, Map.class, HbLoandealConstants.CARD_FILTER_STRATEGY);
            return Objects.nonNull(cardFilterCacheInfoBoMap.get(HbLoandealConstants.CARD_FILTER_INFO)) ? JSON.parseObject(JSON.toJSONString(cardFilterCacheInfoBoMap.get(HbLoandealConstants.CARD_FILTER_INFO)), CardFilterCacheInfoBo.class) : null;
        } catch (Exception e) {
            log.info("sparkling执行卡过滤异常:{}", JSON.toJSONString(cardInfo), e);
        }
        return null;
    }

    /**
     * 通过bizflow调策略
     *
     * @param cardInfo      卡信息
     * @param lendAmt       借款金额
     * @param loanLifeToken 借款流水号
     * @param scene         场景
     * @param assetBank     资方
     * @param assetId       资金包
     * @return 卡过滤信息
     */

    @Nullable
    private CardFilterCacheInfoBo cardFilterInfoByBf(CardInfoResp.CardInfo cardInfo, Integer lendAmt, String loanLifeToken, String scene, String assetBank, String assetId) {
        CardFilterHandleContext cardFilterHandleContext = CardFilterHandleContext.builder()
                .cardId(cardInfo.getCardId())
                .cardFilterCacheInfoBo(new CardFilterCacheInfoBo())
                .build();
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(HbLoandealConstants.CARD_ID, cardInfo.getCardId());
        facts.put(HbLoandealConstants.LEND_AMT, lendAmt);
        facts.put(HbLoandealConstants.SCENE, scene);
        // 根据loanlifetoken获取当前流程的借款信息
        facts.put(HbLoandealConstants.ASSET_BANK, assetBank);
        facts.put(HbLoandealConstants.ASSET_ID, assetId);
        facts.put(HbLoandealConstants.LOAN_LIFE_TOKEN, loanLifeToken);
        BizFlowReq bizFlowReq = BizFlowReq.builder()
                .bizKey(configs.getLendProcessBizFlow().get(CARD_AVAILABLE_FILTER))
                .bizSerial(UUID.randomUUID().toString())
                .requestParam(cardFilterHandleContext)
                .facts(facts)
                .build();
        CardFilterCacheInfoBo cardFilterCacheInfoBo = null;
        try {
            SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
            systemPlanExecBo.setBizSerial(bizFlowReq.getBizSerial());
            systemPlanExecBo.setBizKey(configs.getLendProcessBizFlowV2().get(CARD_AVAILABLE_FILTER));
            systemPlanExecBo.setFacts(bizFlowReq.getFacts());
            BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> bizFlowReq.getRequestParam());
            BizflowResp<CardFilterHandleContext> bizflowResp = bizSystemBo.getBizflowResp();
            Map output = JSON.parseObject(JSON.toJSONString(bizflowResp.getFacts().get(HbLoandealConstants.OUTPUT)), Map.class);
            cardFilterCacheInfoBo = Objects.nonNull(output) ? JSON.parseObject(JSON.toJSONString(output.get(HbLoandealConstants.CARD_FILTER_INFO)), CardFilterCacheInfoBo.class) : null;
        } catch (Exception e) {
            log.info("sparkling执行卡过滤异常:{}", JSON.toJSONString(cardInfo), e);
        }
        return cardFilterCacheInfoBo;
    }

    /**
     * by 资方bank信息 对二次绑卡资方打标。用于隐藏试算页换绑卡引导弹窗
     *
     * @param lendUserCardDataResp
     * @param lendDefaultCard
     */
    public void markDoubleBindCardByAssetBank(LendUserCardDataResp lendUserCardDataResp, CardInfoResp.DefaultCardInfo lendDefaultCard, String assetBank, List<CardInfoResp.CardInfo> lendCardList) {
        String dataSource = lendUserCardDataResp.getDataSource();
        List<String> needDoubleBindCardList = configs.getDoubleBindCardList();
        boolean mark = HbLoandealConstants.PAYMENTENGINE.equals(dataSource)
                && needDoubleBindCardList.contains(assetBank)
                && CollectionUtils.isNotEmpty(lendCardList)
                && lendCardList.stream().anyMatch(CardInfoResp.CardInfo::getAvailable);
        if (mark) {
            lendDefaultCard.setDoubleBindCard(true);
            lendDefaultCard.setDialogMsg(configs.getCardMsgConfig().getDoubleBindCardNoSupportChange());
        }
        // 是否需要走外部资方页面绑卡
        boolean outsideAssetBind = Objects.nonNull(configs.getOutSideBindCardPageBo())
                && CollectionUtils.isNotEmpty(configs.getOutSideBindCardPageBo().getLendAssetBanks())
                && configs.getOutSideBindCardPageBo().getLendAssetBanks().contains(assetBank);
        lendDefaultCard.setOutsideAssetBind(outsideAssetBind);
        if (outsideAssetBind) {
            lendDefaultCard.setJumpThirdDesc(configs.getOutSideBindCardPageBo().getJumpThirdDesc());
        }
    }

    /**
     * 类型装换：List<UserCardBo> -> List<CardInfoResp.CardInfo>;
     */
    public List<CardInfoResp.CardInfo> userCardBoList2CardInfoList(List<UserCardBo> userCardBoList, boolean useDebitCardOnly, String cardId) {
        UserCardMsgConfig userCardMsgConfig = configs.getUserCardMsgConfig();

        // 类型转换：List<UserCardBo> -> List<CardInfo>；
        return userCardBoList.stream().map(userCardBo -> {
            CardInfoResp.CardInfo cardInfo = new CardInfoResp.CardInfo();
            cardInfo.setAvailable(BankSupportCode.SUPPORT.equals(userCardBo.getBankSupportCode()));
            return useCardBo2CardInfo(useDebitCardOnly, cardId, userCardMsgConfig, userCardBo, cardInfo);
        }).collect(Collectors.toList());
    }


    private List<CardInfoResp.CardInfo> userCardBoList2CardInfoListV2(List<UserCardBo> userCardBoList, List<UserCardBo> diffUserCardBoList, List<CardInfoResp.CardInfo> retryAuthAbleList, boolean useDebitCardOnly, String cardId) {
        UserCardMsgConfig userCardMsgConfig = configs.getUserCardMsgConfig();

        // 类型转换：List<UserCardBo> -> List<CardInfo>；
        List<CardInfoResp.CardInfo> userCardBoListByLe = userCardBoList.stream().map(userCardBo -> {
            CardInfoResp.CardInfo cardInfo = new CardInfoResp.CardInfo();
            cardInfo.setAvailable(BankSupportCode.SUPPORT.equals(userCardBo.getBankSupportCode()));
            return useCardBo2CardInfo(useDebitCardOnly, cardId, userCardMsgConfig, userCardBo, cardInfo);
        }).collect(Collectors.toList());

        List<CardInfoResp.CardInfo> userCardBoListByCard = diffUserCardBoList.stream().map(userCardBo -> {
            CardInfoResp.CardInfo cardInfo = new CardInfoResp.CardInfo();
            cardInfo.setAvailable(true);
            // 不需要设置msg
            buildCardInfo(cardId, userCardBo, cardInfo);
            return cardInfo;
        }).collect(Collectors.toList());
        retryAuthAbleList.addAll(userCardBoListByCard);
        userCardBoListByLe.addAll(userCardBoListByCard);
        return userCardBoListByLe;
    }

    @NotNull
    private CardInfoResp.CardInfo useCardBo2CardInfo(boolean useDebitCardOnly, String cardId, UserCardMsgConfig userCardMsgConfig, UserCardBo userCardBo, CardInfoResp.CardInfo cardInfo) {
        // 构建cardInfo
        buildCardInfo(cardId, userCardBo, cardInfo);


        // 设置msg；
        if (BankSupportCode.isBankGatewayNotSupport(userCardBo.getBankSupportCode())) {
            cardInfo.setCardAvailableTips(userCardMsgConfig.getDebitCardMsg());
        } else if (BankSupportCode.isNonPersonalCard(userCardBo.getBankSupportCode())) {
            cardInfo.setCardAvailableTips(userCardMsgConfig.getNotUsersDebitCardMsg());
        } else if (useDebitCardOnly) {
            cardInfo.setMsg(userCardMsgConfig.queryOnlyUseDebitCardMsg());
        }

        return cardInfo;
    }

    public void buildCardInfo(String cardId, UserCardBo userCardBo, CardInfoResp.CardInfo cardInfo) {
        cardInfo.setBankName(userCardBo.getBankName());
        cardInfo.setCardId(userCardBo.getCardId());
        cardInfo.setShortCardNo(userCardBo.getShortCardNo());
        cardInfo.setSelected(false);
        cardInfo.setCardType(userCardBo.getCardType());
        cardInfo.setCreatedAt(userCardBo.getCreatedAt());
        cardInfo.setUpdatedAt(userCardBo.getUpdatedAt());

        // 设置bankLogo；
        String logoUrl = Optional.of(configs.getBankPictureUrls())
                .map(e -> e.get(userCardBo.getBankName()))
                .map(e -> e.get(userCardBo.getCardType().name()))
                .orElse(String.valueOf(configs.getBankPictureUrls().get("default")));
        cardInfo.setBankLogo(logoUrl);

        // 设置选中标识；
        if (StringUtils.equals(cardId, userCardBo.getCardId())) {
            cardInfo.setSelected(true);
        }
    }

    /**
     * 类型转换：CardInfo -> DefaultCardInfo;
     */
    public CardInfoResp.DefaultCardInfo cardInfo2DefaultCardInfo(String loanLifeToken, List<CardInfoResp.CardInfo> cardList, String cardId, boolean isRepayCard, boolean useDebitCardOnly, boolean lightAsset, String lendScene, String subScene) {
        // 获取默认卡
        CardInfoResp.CardInfo defaultCard = getDefaultCardInfo(cardList, cardId, subScene);

        CardMsgConfig cardMsgConfig = configs.getCardMsgConfig();
        CardInfoResp.DefaultCardInfo result = new CardInfoResp.DefaultCardInfo();
        if (defaultCard == null) {
            result.setOperateType(CardOperateTypeEnum.ADD.name());
            if (switchConfigService.trialSchemeOptimizeMainSwitch(SwitchConfigService.CARD_NO_AVAILABLE_TOAST, lendScene)) {
                result.setAddCardMsg("请添加卡");
                buildLackCardAvailableTips(cardList, isRepayCard, result);
            } else {
                if (BooleanUtils.isTrue(isRepayCard)) {
                    result.setAddCardMsg(cardMsgConfig.getAddOperationDebitCardTips());
                } else {
                    result.setAddCardMsg(cardMsgConfig.getAddOperationCreditCardTips());
                }
            }
            result.setAvailable(false);
        } else {
            result.setOperateType(CardOperateTypeEnum.SET.name());
            if (switchConfigService.trialSchemeOptimizeMainSwitch(SwitchConfigService.CARD_NO_AVAILABLE_TOAST, lendScene)) {
                buildLackCardAvailableTips(cardList, isRepayCard, result);
                result.setSetCardMsg("请添加卡");
            } else {
                if (BooleanUtils.isTrue(isRepayCard)) {
                    result.setSetCardMsg(cardMsgConfig.getOperationSetDebitCardTips());
                } else {
                    result.setAddCardMsg(cardMsgConfig.getOperationSetCreditCardTips());
                }
            }
            if (BooleanUtils.isTrue(defaultCard.getAvailable())) {
                result.setCardId(defaultCard.getCardId());
            }
            result.setBankLogo(defaultCard.getBankLogo());
            result.setBankName(defaultCard.getBankName());
            result.setShortCardNo(defaultCard.getShortCardNo());
            result.setAvailable(defaultCard.getAvailable());
            if (isRepayCard && lightAsset) {
                result.setDialogMsg(configs.getCardMsgConfig().getSetCardMsg());
            }
            if (useDebitCardOnly) {
                result.setMsg(lendV5SupportService.queryOnlyUseDebitCardMsg(loanLifeToken));
            }
        }
        return result;
    }

    /**
     * 筛选默认卡
     *
     * @param cardList 卡列表
     * @param cardId   当前选择的卡id
     * @param subScene 调用当前试算的子场景码
     * @return 默认卡信息
     */
    @Nullable
    public CardInfoResp.CardInfo getDefaultCardInfo(List<CardInfoResp.CardInfo> cardList, String cardId, String subScene) {
        CardInfoResp.CardInfo defaultCard = null;
        try {
            if (StringUtils.isNotBlank(subScene) && LendSchemeSubSceneEnum.BIND_CARD_SUCCESS_AUTO.name().equals(subScene)) {
                // 如果是绑卡成功后返回自动试算，则选最近更新的一张卡（即新绑定的卡）
                defaultCard = cardList.stream().max(Comparator.comparing(CardInfoResp.CardInfo::getUpdatedAt, Comparator.nullsFirst(Comparator.naturalOrder()))).orElse(null);
            } else {
                defaultCard = cardList.stream().filter(e -> StringUtils.equals(cardId, e.getCardId())).findFirst().orElse(null);
            }
        } catch (Exception e) {
            log.error("getDefaultCardInfo error", e);
        }
        return defaultCard;
    }

    /**
     * 构建银行卡不可用（或者卡为空）页面暗引导文案以及点击提交的toast
     *
     * @param cardList
     * @param isRepayCard
     * @param result
     */
    public void buildLackCardAvailableTips(List<CardInfoResp.CardInfo> cardList, boolean isRepayCard, CardInfoResp.DefaultCardInfo result) {

        if (CollectionUtils.isEmpty(cardList)) {
            if (BooleanUtils.isTrue(isRepayCard)) {
                result.setLackCardSubmitToast("请添加储蓄卡");
            } else {
                result.setLackCardSubmitToast("请添加收款信用卡");
            }
        } else {
            if (BooleanUtils.isTrue(isRepayCard)) {
                result.setLackCardSubmitToast("当前储蓄卡不可用，请添加新卡");
            } else {
                result.setLackCardSubmitToast("当前收款信用卡不可用，请添加新卡");
            }
        }
    }

    /**
     * 获取用户的借款卡和还款卡id；
     * 1，当借现金时，借款卡和还款卡是一张卡，同卡进出；
     * 2，其他情况借款卡是信用卡，还款卡时储蓄卡；
     *
     * @param lendCardId   借款卡id；
     * @param repayCardId  还款卡id；
     * @param bizType      业务类型；
     * @param cardDataResp lendEngine返回的卡列表；
     * @return 返回借款和还款卡id；
     */
    public LendAndRepayCardIdDto obtainLendCaidIdAndRepayCardId(boolean useDebitOnly, String lendCardId, String repayCardId, String bizType, LendGetUserCardDataResp cardDataResp) {
        if (useDebitOnly) {
            lendCardId = obtainCardId(cardDataResp.getDebitCardList(), lendCardId);
            return new LendAndRepayCardIdDto(lendCardId, lendCardId);
        } else {
            lendCardId = obtainCardId(cardDataResp.getCreditCardList(), lendCardId);
            repayCardId = obtainCardId(cardDataResp.getDebitCardList(), repayCardId);
            return new LendAndRepayCardIdDto(lendCardId, repayCardId);
        }
    }

    /**
     * 是否只使用储蓄卡；
     */
    public boolean useDebitOnly(String bizType, String bank) {
        if (BizTypeCode.isBalanceTransfer(bizType)) {
            return !assetBankConfigService.supportCreditCard(bank);
        }
        return USE_DEBIT_ONLY_BIZ_TYPE_CODES.contains(bizType);
    }

    /**
     * 获取默认卡id；
     * 1，客户端断传了值过来，检查值得有效性，可用就使用，不可用就当没传；
     * 2，从卡列表中获取第一个isDefault为true的值得cardId；
     * 3，取卡列表的第一个数据的cardId；
     *
     * @param cardList 用户的卡列表；
     * @param cardId   客户端上传的卡id；
     * @return 返回可用的默认卡id；
     */
    private String obtainCardId(List<UserCardBo> cardList, String cardId) {

        // 如果给定的卡id为空，那么从cardList中获取默认卡；
        if (StringUtils.isBlank(cardId)) {

            // 为空返回null；
            if (CollectionUtils.isEmpty(cardList)) {
                return null;
            }

            // 获取第一个isDefault的数据；
            Optional<UserCardBo> first = cardList.stream().filter(UserCardBo::getIsDefault).findFirst();
            if (first.isPresent()) {
                return first.get().getCardId();
            }

            // 卡列表中没有isDefault的数据，那就直接取卡列表的第一条数据；
            return cardList.get(0).getCardId();
        }
        // 如果已经给定了卡id，但是这个卡id不一定可用，不可用时，使用上面的逻辑重新获取（清除给定卡id，防止无限递归）；
        else {
            if (cardList.stream().anyMatch(input -> cardId.equals(input.getCardId()) && BankSupportCode.isSupport(input.getBankSupportCode()))) {
                return cardId;
            } else {
                return obtainCardId(cardList, null);
            }
        }
    }


    /**
     * 请求lendEngine获取卡信息；
     *
     * @param uid       用户id；
     * @param assetBank 资方；
     * @param assetId   产品；
     * @param bizType   业务类型；
     * @return 放回lendEngine返回的LendGetUserCardDataResp；
     */
    public LendGetUserCardDataResp requestLendGetUserCardDataResp(String uid, String assetBank, String assetId, String bizType, String loanLifeToken) {

        LendGetUserCardDataReq userCardReq = new LendGetUserCardDataReq();
        userCardReq.setUid(uid);
        userCardReq.setAssetBank(assetBank);
        userCardReq.setAssetProductId(assetId);
        //小程序
        if (appletSupportService.isHitGray()) {
            userCardReq.setLendSource(ParameterThreadLocal.getRequestChannel().toUpperCase());
        } else {
            userCardReq.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        }
        userCardReq.setBizType(bizType);
        userCardReq.setBizSerial(loanLifeToken);

        return lendEngineFeignClient.getUserCards(userCardReq);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendAndRepayCardIdDto {
        private String lendCardId;
        private String repayCardId;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendAndRepayCardDto {
        private LendCardDto lendCardDto;
        private RepayCardDto repayCardDto;
        private CardListSwitch cardListSwitch;
        private String lendCardId;
        private String repayCardId;
    }


    /**
     * 发动动码是否调用paymentengine接口
     *
     * @return
     */
    public boolean fromPaymentEngine(String assetBank, String assetId, VCodeSceneCode scene) {

        //场景是借款和绑卡走paymentengine
        boolean sceneFlag = scene.equals(VCodeSceneCode.LEND) || scene.equals(VCodeSceneCode.BIND_DEBIT_CARD);

        boolean fromSwitch = useNewBindCardInterface(assetBank, assetId) && sceneFlag;

        //判断是否是需要异步绑卡的资方
        boolean isAsyBank = false;
        CardAsyConfig cardAsyConfig = configs.getAsyCardBankInfo();
        if (null != cardAsyConfig && CollectionUtils.isNotEmpty(cardAsyConfig.getAsyCardBankList())) {
            isAsyBank = cardAsyConfig.getAsyCardBankList().contains(assetBank);
        }
        return fromSwitch || isAsyBank || switchConfigService.offlineCardengineV2Switch();
    }


    /**
     * 轻资产H5绑卡页面进来的 调用paymentengine接口
     *
     * @return
     */
    public boolean fromLightH5Bind(String loanLifeToken, VCodeSceneCode scene) {
        try {
            //场景是绑卡
            boolean sceneFlag = scene.equals(VCodeSceneCode.BIND_DEBIT_CARD);
            if (BooleanUtils.isFalse(sceneFlag)) {
                return false;
            }
            //是轻资产绑卡
            if (StringUtils.isNotEmpty(loanLifeToken)) {
                String accountType = lendV2CacheService.getAccountType(loanLifeToken);
                if (AccountType.ACCOUNT_TYPE_LIGHT.equals(accountType)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            log.info("判断轻资产H5绑卡页面走paymentengine异常");
        }
        return false;
    }


    /**
     * 展示银行卡列表是否调用paymentengine接口
     * 借款试算展示卡列表和还款展示卡列表没有场景
     *
     * @return
     */
    public boolean cardListFromPaymentEngine(String assetBank, String assetId) {

        boolean fromSwitch = useNewBindCardInterface(assetBank, assetId);

        //判断是否是需要异步绑卡的资方
        boolean isAsyBank = false;
        CardAsyConfig cardAsyConfig = configs.getAsyCardBankInfo();
        if (null != cardAsyConfig && CollectionUtils.isNotEmpty(cardAsyConfig.getAsyCardBankList())) {
            isAsyBank = cardAsyConfig.getAsyCardBankList().contains(assetBank);
        }
        return fromSwitch || isAsyBank;
    }

    /**
     * 是否调用paymentengine接口
     *
     * @param seqNo 验证动码入参
     * @return 是否走paymentengine
     */
    public boolean isPaymentEngine(String seqNo) {
        return seqNo.split(SYMBOL).length > 1;
    }

    /**
     * 是否走绑卡新接口paymentEngine
     *
     * @return 是否
     */
    private boolean useNewBindCardInterface(String bank, String assetId) {
        boolean useNewBindCardInterfaceFromLendRule = useNewBindCardInterfaceFromLendRule(bank, assetId);
        List<String> cardInfoFromPeBanks = configs.getCardInfoFromPeBanks();
        boolean useNewBindCardInterfaceFromOwnRule = false;
        if (CollectionUtils.isNotEmpty(cardInfoFromPeBanks) && cardInfoFromPeBanks.contains(bank)) {
            useNewBindCardInterfaceFromOwnRule = true;
        }
        return useNewBindCardInterfaceFromLendRule || useNewBindCardInterfaceFromOwnRule;

    }

    /**
     * 读资金配置中心
     *
     * @param bank
     * @param assetId
     * @return
     */
    private boolean useNewBindCardInterfaceFromLendRule(String bank, String assetId) {
        final String keyPrefix = bank + BANK_ASSET_SEPRATOR + assetId;
        Map<String, LendRule> fundsPartners = configs.getFundsPartnerConfig();
        for (Map.Entry<String, LendRule> entry : fundsPartners.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(keyPrefix) && entry.getValue() != null) {
                log.info("是否走绑卡新接口,key:{},keyPrefix:{},useNewBindCardInterface:{}", key, keyPrefix, entry.getValue().getUseNewBindCardInterface());
                return entry.getValue().getUseNewBindCardInterface() != null && entry.getValue().getUseNewBindCardInterface();
            }
        }
        return false;
    }

    /**
     * p
     * 兜底设置默认卡 - by极速借款
     *
     * @param repayCardList
     */
    public void defaultSupportCardConvenient(List<CardInfoResp.CardInfo> repayCardList, LendAndRepayCardIdDto lendAndRepayCardIdDto, boolean isLend) {
        boolean isRightSource = repayCardList.stream().anyMatch(x -> BooleanUtils.isTrue(x.getSelected()) && BooleanUtils.isTrue(x.getAvailable()));
        //没有默认卡，取第一张可用卡设置为默认卡
        if (!isRightSource) {
            for (CardInfoResp.CardInfo cardInfo : repayCardList) {
                if (BooleanUtils.isTrue(cardInfo.getAvailable())) {
                    cardInfo.setSelected(true);
                    if (BooleanUtils.isTrue(isLend)) {
                        lendAndRepayCardIdDto.setLendCardId(cardInfo.getCardId());
                    } else {
                        lendAndRepayCardIdDto.setRepayCardId(cardInfo.getCardId());
                    }
                    break;
                }

            }
        }
    }

    /**
     * 获取支持资方银行卡列表信息
     *
     * @param bank
     * @return
     */
    public List<SupportBankBo> getSupportBankList(String bank, String assetId) {
        //是重资产
        if (!assetBankConfigService.isLightAssetBank(bank)) {
            return lendSchemeConfigs.getSupportBanks();
        }
        //轻资产
        return getLightSupportBankList(bank, assetId);
    }

    /**
     * 获取轻资产支持资方银行卡列表信息
     *
     * @param bank
     * @param assetId
     * @return
     */
    public List<SupportBankBo> getLightSupportBankList(String bank, String assetId) {
        //轻资产
        BankInfoQueryReq bankInfoQueryReq = BankInfoQueryReq.builder()
                .assetBank(bank)
                .assetId(assetId)
                .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.name())
                .build();
        List<BankInfoQueryResp> bankInfoQueryRespList = bankDataFeignClient.getBankList(bankInfoQueryReq);
        if (CollectionUtils.isEmpty(bankInfoQueryRespList)) {
            return Lists.newArrayList();
        }
        List<SupportBankBo> supportBankBoList = Lists.newArrayList();
        bankInfoQueryRespList.forEach(x ->
                supportBankBoList.add(SupportBankBo.builder()
                        .bankName(x.getBankShortName())
                        .logoUrl(x.getBankIconUrl())
                        .phone(x.getBankPhone())
                        .build())
        );
        return supportBankBoList;
    }

    /**
     * 主营借款一件绑卡引导对客处理
     *
     * @param cardListOptimizeConfBo 配置卡升级信息
     * @return 一键绑卡引导信息
     */
    private OneKeyBindGuideBo dealLoanOneKeyBind(TrialschemeCardListOptimizeConfBo cardListOptimizeConfBo) {
        return OneKeyBindGuideBo.builder()
                .oneKeyBindGuideText(cardListOptimizeConfBo.getOneKeyBindGuideText())
                .addCardAutoJump(switchConfigService.loanTrialSchemeOptimizeSwitch(SwitchConfigService.ADD_CARD_AUTO_JUMP))
                .build();
    }
}

