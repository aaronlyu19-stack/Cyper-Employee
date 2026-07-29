package cn.caijiajia.hbloandeal.service.lendv2.trialscheme;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.customercenter.base.bo.CardBindRelationBo;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.base.req.card.CardBindRelationQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.hbloandeal.bo.TrialSchemeCardBuildParamBo;
import cn.caijiajia.hbloandeal.bo.card.CardMsgConfig;
import cn.caijiajia.hbloandeal.bo.card.OneKeyBindGuideBo;
import cn.caijiajia.hbloandeal.bo.configs.LendV2PageBo;
import cn.caijiajia.hbloandeal.bo.constant.CardType;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.resp.LendUserCardDataResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.UserCardMsgConfig;
import cn.caijiajia.hbloandeal.lend.resp.CardInfoResp;
import cn.caijiajia.hbloandeal.lend.v2.common.CardListSwitch;
import cn.caijiajia.hbloandeal.lend.v2.common.LendCardDto;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.FundConfigService;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.QuerySupportCardList;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lend.trialscheme.UserCardService;
import cn.caijiajia.hbloandeal.service.lendv2.component.transfer.CardTransferLendEngineCardList;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.resp.LendGetUserCardDataResp;
import cn.caijiajia.loanproduct.common.constant.card.CardOperateTypeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.paymentengine.common.enums.BankTypeEnum;
import cn.caijiajia.paymentengine.common.request.BankInfoQueryReq;
import cn.caijiajia.paymentengine.common.response.BankInfoQueryResp;
import cn.caijiajia.paymentengine.feignclient.BankDataFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.service.lendv2.trialscheme
 * @BelongsProject: hbloandeal
 * @Description：借款试算卡列表获取
 * @date 9/7/23 10:41 AM
 * @Version 1.0
 */
@Service
@Slf4j
public class LendV2CardRebuildService {

    @Autowired
    private LendV2CardService lendV2CardService;

    @Autowired
    private UserCardService userCardService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Resource
    private Configs configs;

    @Resource
    private BankDataFeignClient bankDataFeignClient;

    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;

    @Autowired
    private LendSchemeConfigs lendSchemeConfigs;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private QuerySupportCardList querySupportCard;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private FundConfigService fundConfigService;

    private static final String ADD_CARD_TEXT = "请添加卡";

    /**
     * 获取用户的卡列表 重构逻辑
     *
     * @param trialSchemeCardBuildParamBo
     * @return
     */
    public LendV2CardService.LendAndRepayCardDto obtainCardInfoResp(TrialSchemeCardBuildParamBo trialSchemeCardBuildParamBo) {

        String uid = trialSchemeCardBuildParamBo.getUid();
        String assetBank = trialSchemeCardBuildParamBo.getAssetBank();
        String assetId = trialSchemeCardBuildParamBo.getAssetId();
        String bizType = trialSchemeCardBuildParamBo.getBizType();
        String lendScene = trialSchemeCardBuildParamBo.getLendScene();
        Integer lendAmt = trialSchemeCardBuildParamBo.getLendAmt();
        String loanLifeToken = trialSchemeCardBuildParamBo.getLoanLifeToken();
        String lendCardId = trialSchemeCardBuildParamBo.getLendCardId();
        String repayCardId = trialSchemeCardBuildParamBo.getRepayCardId();
        String trialSchemeSubScene = trialSchemeCardBuildParamBo.getTrialSchemeSubScene();

        // 获取待处理卡列表
        String dataSource;
        LendGetUserCardDataResp cardDataResp;
        if (lendV2CardService.cardListFromPaymentEngine(assetBank, assetId)) {
            //从paymentengine获取用户卡列表(信用飞和小赢从paymentengine获取的银行卡只展示第一张)
            cardDataResp = lendV2CardService.getUserCardByPaymentEngine(uid, assetBank, assetId, bizType);
            dataSource = HbLoandealConstants.PAYMENTENGINE;
        } else {
            // 去lendEngine获取卡列表；
            cardDataResp = lendV2CardService.requestLendGetUserCardDataResp(uid, assetBank, assetId, bizType, loanLifeToken);
            dataSource = HbLoandealConstants.LENDENGINE;
        }

        // 获取当前流程属性
        LendUserCardDataResp lendUserCardDataResp = LendUserCardDataResp.builder()
                .dataSource(dataSource)
                .lendGetUserCardDataResp(cardDataResp)
                .build();
        boolean useDebitOnly = lendV2CardService.useDebitOnly(bizType, assetBank);
        boolean lightAsset = assetBankConfigService.isLightAssetBank(assetBank);
        boolean cardOptimizeSwitch = lendV2CardService.needRetryAuthScene(lendUserCardDataResp, assetBank, lendScene, lightAsset);

        // 初步获取借款卡id和还款卡id；
        LendV2CardService.LendAndRepayCardIdDto lendAndRepayCardIdDto = lendV2CardService.obtainLendCaidIdAndRepayCardId(useDebitOnly, lendCardId, repayCardId, bizType, cardDataResp);

        // 获取借款卡 useDebitOnly ->true 借/还款卡皆为储蓄卡，false 借款卡为信用卡还款卡为储蓄卡，这里取出储蓄卡
        List<UserCardBo> userCardBoList = cardDataResp.getDebitCardList();
        List<CardInfoResp.CardInfo> debitCardList = lendV2CardService.userCardBoList2CardInfoList(userCardBoList, useDebitOnly, lendCardId);

        // 筛选需要重新认证的卡列表（重新认证的卡为card系统返回的卡且不在本地paymentengine返回的卡列表中）
        List<CardInfoResp.CardInfo> retryAuthAbleList = retryAuthAbleList(uid, cardDataResp, assetBank, assetId);

        // 储蓄卡+重新认证卡合并（都需要走过滤逻辑）
        List<CardInfoResp.CardInfo> cardInfoList = Stream.concat(debitCardList.stream(), retryAuthAbleList.stream()).collect(Collectors.toList());

        //过滤不支持的银行卡
        userCardService.filterUnSupportCard(cardInfoList);

        // 特殊条件卡打标（二类户卡 sparkling）
        lendV2CardService.specialFilterCard(cardInfoList, lendAmt, loanLifeToken, lendAndRepayCardIdDto, useDebitOnly, lendScene, assetBank, retryAuthAbleList, assetId);

        // 通过校验之后要将之前存在的银行卡进行重新认证打标
        lendV2CardService.findAvailableRetryAuth(cardInfoList, retryAuthAbleList, lightAsset);

        // 获取借/还款卡列表 借款卡:（useDebitOnly ->true 储蓄卡，false信用卡），还款卡列表必定为储蓄卡(repayCardList = cardInfoList)
        List<CardInfoResp.CardInfo> lendCardList;
        if (useDebitOnly) {
            // 借款卡为储蓄卡
            lendCardList = cardInfoList;
        } else {
            // 借款卡为信用卡（信用卡不存在重新认证）
            lendCardList = lendV2CardService.userCardBoList2CardInfoList(cardDataResp.getCreditCardList(), false, lendAndRepayCardIdDto.getLendCardId());

            //过滤不支持的卡
            userCardService.filterUnSupportCard(lendCardList);
        }

        // 极速借款特殊处理逻辑
        if ((null != trialSchemeCardBuildParamBo.getScene() && LendSchemeSceneEnum.isConvenientLend(trialSchemeCardBuildParamBo.getScene().name()))) {
            lendV2CardService.defaultSupportCardConvenient(lendCardList, lendAndRepayCardIdDto, true);
        }

        // 设置借&还默认卡
        CardInfoResp.DefaultCardInfo lendDefaultCard = lendV2CardService.cardInfo2DefaultCardInfo(loanLifeToken, lendCardList, lendAndRepayCardIdDto.getLendCardId(), true, true, lightAsset, lendScene, trialSchemeSubScene);
        CardInfoResp.DefaultCardInfo repayDefaultCard = lendV2CardService.cardInfo2DefaultCardInfo(loanLifeToken, cardInfoList, lendAndRepayCardIdDto.getRepayCardId(), true, false, lightAsset, lendScene, trialSchemeSubScene);

        // 需资方二次绑卡，卡列表打标,隐藏换绑卡弹窗
        lendV2CardService.markDoubleBindCardByAssetBank(lendUserCardDataResp, lendDefaultCard, assetBank, lendCardList);

        // 卡是否可用对客信息埋点
        logMonitorService.trialSchemeCardListAvailableMsg(lendCardList, cardInfoList, loanLifeToken, lendScene);

        // 一键绑卡引导信息
        OneKeyBindGuideBo oneKeyBindGuideBo = lendV2CardService.oneKeyBindGuideText(lendScene);

        // 无可用卡且存在重新签约卡，卡栏位展示重新签约卡处理REQ-29353
        dealRetryAuthCard(cardOptimizeSwitch, lendCardList, lendDefaultCard);

        // 组装试算卡列表返回
        return lendV2CardService.getLendAndRepayCardDto(lendAndRepayCardIdDto, bizType, useDebitOnly, lendCardList, cardInfoList, lendDefaultCard, repayDefaultCard, cardOptimizeSwitch, oneKeyBindGuideBo);
    }

    /**
     * 无可用卡且存在重新签约卡，卡栏位展示重新签约卡处理REQ-29353
     *
     * @param cardOptimizeSwitch 卡是否需要重新认证开关
     * @param lendCardList       卡信息列表
     * @param lendDefaultCard    返回的借款卡栏位卡信息
     */
    private void dealRetryAuthCard(boolean cardOptimizeSwitch, List<CardInfoResp.CardInfo> lendCardList, CardInfoResp.DefaultCardInfo lendDefaultCard) {
        try {
            boolean baseJudge = !cardOptimizeSwitch
                    || CollectionUtils.isEmpty(lendCardList)
                    || (lendDefaultCard.getAvailable() && StringUtils.isNotBlank(lendDefaultCard.getCardId()));
            if (baseJudge) {
                return;
            }

            // 判断当前卡列表是否全是不可用的卡,如果存在可用卡则返回
            boolean notHaveAvailableCard = lendCardList.stream().allMatch(cardInfo -> BooleanUtils.isFalse(cardInfo.getAvailable()));
            if (!notHaveAvailableCard) {
                return;
            }

            // 获取列表中需要重新认证的卡
            List<CardInfoResp.CardInfo> needRetryAuthCardList = lendCardList.stream().filter(cardInfo -> BooleanUtils.isTrue(cardInfo.getRetryAuthAble())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(needRetryAuthCardList)) {
                return;
            }
            CardMsgConfig cardMsgConf = configs.getCardMsgConfig();
            lendDefaultCard.setShowRetryAuthCard(true);
            lendDefaultCard.setRetryAuthCardShowMsg(cardMsgConf.getRetryAuthCardShowMsg());
            lendDefaultCard.setShowRetryAuthCardId(needRetryAuthCardList.get(0).getCardId());
        } catch (Exception e) {
            log.warn("无可用卡且存在重新签约卡，卡栏位展示重新签约卡处理异常", e);
        }
    }


    /**
     * 获取需要重新认证的卡列表信息
     *
     * @return
     */
    public List<CardInfoResp.CardInfo> retryAuthAbleList(String uid, LendGetUserCardDataResp cardDataResp, String assetBank, String assetId) {
        // 获取用户在还呗绑定的卡
        CardBriefsResp cardBriefsResp = customerSdk.getCardBriefs(uid);
        List<CardBriefsResp.CardBrief> cardBriefs = cardBriefsResp.getCardBriefs();
        if (CollectionUtils.isNotEmpty(cardBriefs)) {
            List<UserCardBo> debitCardListByPe = cardDataResp.getDebitCardList();
            List<String> cardIds = debitCardListByPe.stream().map(UserCardBo::getCardId).collect(Collectors.toList());

            // 获取需要重新认证的卡列表
            List<CardBriefsResp.CardBrief> retryAuthDebitCardList = getRetryAuthDebitCardList(cardBriefs, cardIds, assetBank, assetId);

            // 对象转换
            if (CollectionUtils.isNotEmpty(retryAuthDebitCardList)) {
                List<UserCardBo> diffUserCardBo = new CardTransferLendEngineCardList().transfer(retryAuthDebitCardList);

                // 构建重新认证返回的银行卡列表
                return diffUserCardBo.stream().map(userCardBo -> {
                    CardInfoResp.CardInfo cardInfo = new CardInfoResp.CardInfo();
                    cardInfo.setAvailable(true);
                    // 不需要设置msg
                    lendV2CardService.buildCardInfo(null, userCardBo, cardInfo);
                    return cardInfo;
                }).collect(Collectors.toList());
            }
        }
        return Lists.newArrayList();
    }

    /**
     * 获取需要重新认证的卡列表信息
     *
     * @param cardBriefs 用户卡信息
     * @param cardIds    paymentengine返回的已和资方绑定的cardId列表
     * @return 需要重新认证的卡列表信息
     */
    @NotNull
    private List<CardBriefsResp.CardBrief> getRetryAuthDebitCardList(List<CardBriefsResp.CardBrief> cardBriefs, List<String> cardIds, String assetBank, String assetId) {

        List<CardBriefsResp.CardBrief> retryAuthDebitCardList = Lists.newArrayList();
        try {
            // 获取资方支持的银行卡列表
            Future<List<BankInfoQueryResp>> bankInfoQueryRespList = CompletableFuture.supplyAsync(() -> bankDataFeignClient.getBankList(BankInfoQueryReq.builder()
                    .assetBank(assetBank)
                    .assetId(assetId)
                    .bankType(BankTypeEnum.FundOrShuHeBindCardSupportedBank.name())
                    .build()));
            List<BankInfoQueryResp> bankList = bankInfoQueryRespList.get(configs.getQuerySupportBankTimeOut(), TimeUnit.MILLISECONDS);
            if (CollectionUtils.isEmpty(bankList)) {
                // 如果没有取到资方支持的卡列表，则不展示重新认证的卡
                return retryAuthDebitCardList;
            }

            // 过滤预绑卡&信用卡&未和还呗绑定的卡&未和资方绑过的卡（paymentengine返回的卡）&& 资方支持该卡
            retryAuthDebitCardList = cardBriefs.stream().filter(cardBrief -> allowRetryAuth(cardIds, cardBrief, bankList)).collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("获取需要重新认证的卡列表信息异常", e);
        }
        return retryAuthDebitCardList;
    }

    /**
     * 判断当前卡是否支持重新认证
     *
     * @param cardIds   paymentengine返回的已和资方绑定的cardId列表
     * @param cardBrief 当前判断的卡信息
     * @return 当前卡是否支持重新认证
     */
    private boolean allowRetryAuth(List<String> cardIds, CardBriefsResp.CardBrief cardBrief, List<BankInfoQueryResp> bankList) {
        List<String> supportBankNames = bankList.stream().map(BankInfoQueryResp::getBankName).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(supportBankNames)) {
            return false;
        }
        // 判断获取的支持银行卡是否包含当前银行卡（模糊匹配）
        boolean contains = supportBankNames.stream().anyMatch(supportBankName -> supportBankName.contains(cardBrief.getBankName()));
        return !cardBrief.isPrebound()
                && CardType.DEBIT.name().equals(cardBrief.getCardType().name())
                && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER)
                && !cardIds.contains(cardBrief.getCardId())
                && contains;
    }

    /**
     * 获取重资产资方的借款卡列表（优化后的逻辑）
     * <p>
     * 适用场景：当开关 TB_TS_CARD_LIST 打开且资方为重资产时调用
     * <p>
     * 核心逻辑：
     * 1. 从客户中心（customercenter）获取用户绑定的银行卡列表
     * 2. 如果卡列表为空，构造空卡提示信息并返回
     * 3. 将客户中心的卡对象转换为 hbloandeal 内部的卡对象
     * 4. 调用资方网关获取资方支持的银行列表
     * 5. 获取还呗系统支持的卡列表
     * 6. 对二类户卡进行过滤和打标
     * 7. 对银行卡列表进行排序
     * 8. 组装最终返回结果
     *
     * @param cardBuildParam 卡列表构建参数，包含 uid、资方信息、业务类型等
     * @return 借款和还款卡信息的封装对象，包含卡列表、默认卡、引导文案等
     */
    public LendV2CardService.LendAndRepayCardDto obtainHeavyLendCardList(TrialSchemeCardBuildParamBo cardBuildParam) {

        // 1.从客户中心获取银行卡列表
        List<CardBindRelationBo> cardList = queryCardList(cardBuildParam);

        // 2.银行卡列表获取为空处理，为空则返回
        if (CollectionUtils.isEmpty(cardList)) {
            return dealCardEmpty(cardBuildParam);
        }

        // 3.卡对象转换 客户中心返回卡对象转为hbloandeal的卡对象
        List<CardInfoResp.CardInfo> cardInfoList = convertCardDto(cardList);

        // 4.资方支持卡获取
        Map<String, Boolean> assetSupportBankMap = getAssetSupportBankMap(cardBuildParam, cardInfoList);

        // 5.还呗支持卡列表获取
        List<String> supportCardList = querySupportCard.get(new QuerySupportCardList.Req());

        // 6.二类户卡过滤打标
        lendV2CardService.handleFilterCardByHengine(cardInfoList, cardBuildParam.getLendAmt(), cardBuildParam.getLoanLifeToken(), cardBuildParam.getLendScene(), cardBuildParam.getAssetBank(), cardBuildParam.getAssetId());

        // 7.银行卡列表数据过滤（不可用打标）
        cardInfoListFilter(cardInfoList, assetSupportBankMap, supportCardList);

        // 8.排序组装结果返回
        return buildCardListResp(cardInfoList, cardBuildParam);
    }

    /**
     * 排序&组装结果返回
     *
     * @param cardInfoList   银行卡列表
     * @param cardBuildParam 卡列表构建参数
     * @return 借款和还款卡信息
     */
    private LendV2CardService.LendAndRepayCardDto buildCardListResp(List<CardInfoResp.CardInfo> cardInfoList, TrialSchemeCardBuildParamBo cardBuildParam) {

        // 筛选默认借还款卡id（借还款使用同一张卡）
        String defaultCardId = filterDefaultCardId(cardInfoList, cardBuildParam);

        // 默认卡选中标记
        cardInfoList.forEach(cardInfo -> {
            if (BooleanUtils.isTrue(cardInfo.getAvailable())) {
                cardInfo.setSelected(cardInfo.getCardId().equals(defaultCardId));
            }
        });

        // 卡列表排序
        List<CardInfoResp.CardInfo> sortedCardList = sortCardList(cardInfoList);

        // 卡列表返回组装
        return buildCardList(sortedCardList, defaultCardId, cardBuildParam);
    }

    /**
     * 构建卡列表响应对象
     * <p>
     * 将排序后的卡列表和默认卡信息组装成前端所需的响应结构。
     * 该方法是卡列表数据的最终组装步骤，整合了以下信息：
     * 1. 默认卡展示信息（卡片区域展示）
     * 2. 完整卡列表（供切换选择）
     * 3. 页面配置信息（文案、提示等）
     * 4. 灰度开关配置（换卡是否需要试算等）
     * 5. 一键绑卡引导信息
     * <p>
     * 业务规则：
     * - 借款卡和还款卡使用同一张卡（lendCardId = repayCardId）
     * - useLendCardAsRepayCard 固定为 true
     *
     * @param sortedCardList 排序后的银行卡列表
     * @param defaultCardId  默认卡ID（可能为 null）
     * @param cardBuildParam 卡列表构建参数，包含业务类型、场景等信息
     * @return 借款和还款卡信息的完整响应对象
     */
    private LendV2CardService.LendAndRepayCardDto buildCardList(List<CardInfoResp.CardInfo> sortedCardList,
                                                                String defaultCardId,
                                                                TrialSchemeCardBuildParamBo cardBuildParam) {
        // 1. 获取各类配置信息
        CardListConfig config = getCardListConfig(cardBuildParam);

        // 2. 获取默认卡展示信息
        CardInfoResp.DefaultCardInfo defaultCardInfo = getDefaultCardInfo(sortedCardList, defaultCardId, cardBuildParam);

        // 3. 构建借款卡信息对象
        LendCardDto lendCardDto = buildLendCardDto(sortedCardList, defaultCardInfo, config);

        // 4. 构建完整响应对象
        return LendV2CardService.LendAndRepayCardDto.builder()
                .lendCardDto(lendCardDto)
                .cardListSwitch(CardListSwitch.builder()
                        .switchCardNoTrial(config.switchCardNoTrial)
                        .build())
                .lendCardId(defaultCardId)
                .repayCardId(defaultCardId)  // 借还款使用同一张卡
                .build();
    }

    /**
     * 获取卡列表相关配置信息
     * <p>
     * 聚合卡列表构建所需的所有配置，避免在主方法中多次配置查询。
     * 配置包括：
     * - 灰度开关：换卡是否需要重新试算
     * - 页面配置：页面文案、提示信息
     * - 引导信息：一键绑卡引导文案和跳转配置
     *
     * @param cardBuildParam 卡列表构建参数
     * @return 聚合的配置信息对象
     */
    private CardListConfig getCardListConfig(TrialSchemeCardBuildParamBo cardBuildParam) {
        CardListConfig config = new CardListConfig();

        // 切换卡列表不试算灰度开关
        config.switchCardNoTrial = lendSchemeConfigs.getCardNoTrailConfig().isExchangeCardNoTrail();

        // 页面配置信息（根据业务类型获取）
        config.pageConfig = Optional.ofNullable(configs.getLendV2PageConfig())
                .map(e -> e.get(cardBuildParam.getBizType()))
                .orElse(new LendV2PageBo());

        // 一键绑卡引导信息
        config.oneKeyBindGuide = lendV2CardService.oneKeyBindGuideText(cardBuildParam.getLendScene());

        return config;
    }

    /**
     * 构建借款卡信息对象
     * <p>
     * 组装前端借款卡展示所需的完整信息，包括：
     * - 默认卡信息（卡片区域展示）
     * - 完整卡列表（供切换选择）
     * - 页面配置文案（提示、说明等）
     * - 一键绑卡引导信息
     * - 业务规则标识（借还款是否使用同一张卡）
     *
     * @param sortedCardList  排序后的银行卡列表
     * @param defaultCardInfo 默认卡展示信息
     * @param config          卡列表配置信息
     * @return 借款卡信息对象
     */
    private LendCardDto buildLendCardDto(List<CardInfoResp.CardInfo> sortedCardList,
                                         CardInfoResp.DefaultCardInfo defaultCardInfo,
                                         CardListConfig config) {
        // 移除卡列表中的 cardNo，不能返回给客户端
        if (CollectionUtils.isNotEmpty(sortedCardList)) {
            sortedCardList.forEach(cardInfo -> cardInfo.setCardNo(null));
        }
        return LendCardDto.builder()
                .lendCardKey(config.pageConfig.getUseDebitOnlyKey())
                .lendCardNotice(config.pageConfig.getUseDebitOnlyNotice())
                .lendCardInfo(defaultCardInfo)
                .lendCardList(sortedCardList)
                .oneKeyBindGuideText(config.oneKeyBindGuide.getOneKeyBindGuideText())
                .useLendCardAsRepayCard(true)  // 借还款使用同一张卡
                .addCardAutoJump(config.oneKeyBindGuide.getAddCardAutoJump())
                .build();
    }


    private static class CardListConfig {
        /**
         * 切换卡列表不试算灰度开关
         */
        boolean switchCardNoTrial;
        /**
         * 页面配置信息
         */
        LendV2PageBo pageConfig;
        /**
         * 一键绑卡引导信息
         */
        OneKeyBindGuideBo oneKeyBindGuide;
    }


    /**
     * 获取默认卡展示信息
     * <p>
     * 根据排序后的卡列表和默认卡ID，构建页面展示的默认卡信息对象。
     * 该方法处理两种场景：
     * 1. 无默认卡场景：引导用户添加银行卡
     * 2. 有默认卡场景：展示默认卡信息，支持换卡操作
     * <p>
     * 核心逻辑：
     * - 从卡列表中获取默认卡详情（由 lendV2CardService.getDefaultCardInfo 实现）
     * - 根据默认卡是否存在，分别构建"添加卡"或"设置卡"的页面展示信息
     * - 根据灰度开关决定提示文案和缺卡提示的展示策略
     *
     * @param sortedCardList 排序后的银行卡列表
     * @param defaultCardId  默认卡ID（可能为 null）
     * @param cardBuildParam 卡列表构建参数，包含场景信息
     * @return 默认卡展示信息对象（永不为 null）
     */
    @NotNull
    private CardInfoResp.DefaultCardInfo getDefaultCardInfo(List<CardInfoResp.CardInfo> sortedCardList,
                                                            String defaultCardId,
                                                            TrialSchemeCardBuildParamBo cardBuildParam) {
        // 1. 从卡列表中获取默认卡详情
        CardInfoResp.CardInfo defaultCard = lendV2CardService.getDefaultCardInfo(
                sortedCardList, defaultCardId, cardBuildParam.getTrialSchemeSubScene());

        // 2. 获取配置
        CardMsgConfig cardMsgConfig = configs.getCardMsgConfig();
        boolean isOptimizeSwitchOn = switchConfigService.trialSchemeOptimizeMainSwitch(
                SwitchConfigService.CARD_NO_AVAILABLE_TOAST, cardBuildParam.getLendScene());

        // 3. 根据是否有默认卡，构建不同的展示信息
        if (defaultCard == null) {
            // 场景1：无默认卡 - 引导添加银行卡
            return buildAddCardInfo(sortedCardList, cardMsgConfig, isOptimizeSwitchOn);
        } else {
            // 场景2：有默认卡 - 展示卡信息并支持换卡
            return buildSetCardInfo(defaultCard, sortedCardList, cardMsgConfig, isOptimizeSwitchOn);
        }
    }

    /**
     * 构建"添加卡"场景的展示信息
     * <p>
     * 当用户没有可用的默认卡时，引导用户添加银行卡。
     * 根据灰度开关决定提示文案：
     * - 开关开启：显示优化后的文案，并构建缺卡提示
     * - 开关关闭：显示默认文案
     *
     * @param sortedCardList     排序后的银行卡列表（用于构建缺卡提示）
     * @param cardMsgConfig      卡片提示文案配置
     * @param isOptimizeSwitchOn 优化开关是否开启
     * @return 添加卡场景的展示信息
     */
    private CardInfoResp.DefaultCardInfo buildAddCardInfo(List<CardInfoResp.CardInfo> sortedCardList,
                                                          CardMsgConfig cardMsgConfig,
                                                          boolean isOptimizeSwitchOn) {
        CardInfoResp.DefaultCardInfo result = new CardInfoResp.DefaultCardInfo();

        // 设置操作类型为"添加"
        result.setOperateType(CardOperateTypeEnum.ADD.name());
        result.setAvailable(false);

        // 根据灰度开关设置不同的提示文案
        if (isOptimizeSwitchOn) {
            // 优化版本：更友好的添加卡提示 + 缺卡详细提示
            result.setAddCardMsg(cardMsgConfig.getNoCardAddCardMsg());
            lendV2CardService.buildLackCardAvailableTips(sortedCardList, true, result);
        } else {
            // 默认版本：标准添加卡提示
            result.setAddCardMsg(cardMsgConfig.getAddOperationDebitCardTips());
        }

        return result;
    }

    /**
     * 构建"设置卡"场景的展示信息
     * <p>
     * 当用户有默认卡时，展示默认卡的详细信息，并支持换卡操作。
     * 根据灰度开关决定提示文案：
     * - 开关开启：显示优化后的换卡文案，并构建缺卡提示
     * - 开关关闭：显示默认换卡文案
     * <p>
     * 注意：只有当默认卡可用时，才设置 cardId
     *
     * @param defaultCard        默认卡详情
     * @param sortedCardList     排序后的银行卡列表（用于构建缺卡提示）
     * @param cardMsgConfig      卡片提示文案配置
     * @param isOptimizeSwitchOn 优化开关是否开启
     * @return 设置卡场景的展示信息
     */
    private CardInfoResp.DefaultCardInfo buildSetCardInfo(CardInfoResp.CardInfo defaultCard,
                                                          List<CardInfoResp.CardInfo> sortedCardList,
                                                          CardMsgConfig cardMsgConfig,
                                                          boolean isOptimizeSwitchOn) {
        CardInfoResp.DefaultCardInfo result = new CardInfoResp.DefaultCardInfo();

        // 设置操作类型为"设置/换卡"
        result.setOperateType(CardOperateTypeEnum.SET.name());

        // 根据灰度开关设置不同的提示文案
        if (isOptimizeSwitchOn) {
            // 优化版本：更友好的换卡提示 + 缺卡详细提示
            lendV2CardService.buildLackCardAvailableTips(sortedCardList, true, result);
            result.setSetCardMsg(cardMsgConfig.getHaveCardAddCardMsg());
        } else {
            // 默认版本：标准换卡提示
            result.setSetCardMsg(cardMsgConfig.getOperationSetDebitCardTips());
        }

        // 复制默认卡的基本信息到展示对象
        result.setBankLogo(defaultCard.getBankLogo());
        result.setBankName(defaultCard.getBankName());
        result.setShortCardNo(defaultCard.getShortCardNo());
        result.setAvailable(defaultCard.getAvailable());
        result.setMsg(defaultCard.getMsg());

        // 只有当默认卡可用时，才设置 cardId（避免不可用卡被选中）
        if (BooleanUtils.isTrue(defaultCard.getAvailable())) {
            result.setCardId(defaultCard.getCardId());
        }

        return result;
    }

    /**
     * 对卡列表进行排序
     * <p>
     * 排序策略：
     * 1. 将卡列表分成三部分：默认卡、可用卡、不可用卡
     * 2. 分别对可用卡和不可用卡按更新时间倒序排序（最近更新的在前）
     * 3. 按顺序重新组装：默认卡 → 可用卡 → 不可用卡
     *
     * @param cardInfoList 银行卡列表
     * @return 排序后的银行卡列表
     */
    private List<CardInfoResp.CardInfo> sortCardList(List<CardInfoResp.CardInfo> cardInfoList) {
        if (CollectionUtils.isEmpty(cardInfoList)) {
            return cardInfoList;
        }

        // 1. 分离可用卡、不可用卡
        List<CardInfoResp.CardInfo> availableCardList = new ArrayList<>();
        List<CardInfoResp.CardInfo> unavailableCardList = new ArrayList<>();
        for (CardInfoResp.CardInfo card : cardInfoList) {
            if (BooleanUtils.isTrue(card.getAvailable())) {
                availableCardList.add(card);
            } else {
                unavailableCardList.add(card);
            }
        }

        // 2. 按更新时间倒序排序（null 排在后面）
        Comparator<CardInfoResp.CardInfo> timeComparator =
                Comparator.comparing(CardInfoResp.CardInfo::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder()));
        availableCardList.sort(timeComparator);
        unavailableCardList.sort(timeComparator);

        // 3. 重新构建排序后的卡列表：默认卡 -> 可用卡 -> 不可用卡
        List<CardInfoResp.CardInfo> sortedList = new ArrayList<>();
        sortedList.addAll(availableCardList);
        sortedList.addAll(unavailableCardList);

        return sortedList;
    }

    /**
     * 筛选默认借还款卡ID
     * <p>
     * 按照以下优先级顺序选择默认卡：
     * 1. 如果调用方传入了 cardId，判断该卡在卡列表中是否可用，可用则选择该卡
     * 2. 查看卡列表中是否存在资方默认卡（assetDefault=true），如果存在且可用，选择资方默认卡
     * 3. 查看卡列表中是否存在还呗默认卡（hbDefaultCard=true），如果存在且可用，选择还呗默认卡
     * 4. 如果以上都不符合，选取卡列表中可用的、更新时间最近的卡作为默认卡
     * <p>
     * 注意：当前场景下借款卡和还款卡是同一张卡，所以只需要找出一个默认卡ID即可
     *
     * @param cardInfoList   银行卡列表（已包含 hbDefaultCard 和 assetDefault 标识）
     * @param cardBuildParam 卡列表构建参数，包含 lendCardId 和 repayCardId
     * @return 选中的默认卡ID，如果没有合适的卡返回 null
     */
    private String filterDefaultCardId(List<CardInfoResp.CardInfo> cardInfoList, TrialSchemeCardBuildParamBo cardBuildParam) {
        try {
            if (CollectionUtils.isEmpty(cardInfoList)) {
                return null;
            }

            String cardId = cardBuildParam.getLendCardId();
            // 1. 优先使用外部传入的 cardId（优先使用 lendCardId，如果为空则使用 repayCardId）
            if (StringUtils.isNotBlank(cardId)) {
                Optional<CardInfoResp.CardInfo> inputCard = cardInfoList.stream()
                        .filter(card -> cardId.equals(card.getCardId()) && BooleanUtils.isTrue(card.getAvailable()))
                        .findFirst();
                if (inputCard.isPresent()) {
                    return cardId;
                }
            }

            // 2. 查找资方默认卡（assetDefault=true）
            Optional<CardInfoResp.CardInfo> assetDefaultCard = cardInfoList.stream()
                    .filter(card -> BooleanUtils.isTrue(card.getAssetDefault()) && BooleanUtils.isTrue(card.getAvailable()))
                    .findFirst();
            if (assetDefaultCard.isPresent()) {
                return assetDefaultCard.get().getCardId();
            }

            // 3. 查找还呗默认卡（hbDefaultCard=true）
            Optional<CardInfoResp.CardInfo> hbDefaultCard = cardInfoList.stream()
                    .filter(card -> BooleanUtils.isTrue(card.getHbDefaultCard()) && BooleanUtils.isTrue(card.getAvailable()))
                    .findFirst();
            if (hbDefaultCard.isPresent()) {
                return hbDefaultCard.get().getCardId();
            }

            // 4. 选择可用卡中更新时间最近的卡
            Optional<CardInfoResp.CardInfo> latestAvailableCard = cardInfoList.stream()
                    .filter(card -> BooleanUtils.isTrue(card.getAvailable()))
                    .filter(card -> Objects.nonNull(card.getUpdatedAt()))
                    .max(Comparator.comparing(CardInfoResp.CardInfo::getUpdatedAt));
            if (latestAvailableCard.isPresent()) {
                return latestAvailableCard.get().getCardId();
            }

            // 5.兼容老逻辑，如果不存在可用卡，即4条件未命中，则选最近的卡即可
            Optional<CardInfoResp.CardInfo> latestCard = cardInfoList.stream()
                    .filter(card -> Objects.nonNull(card.getUpdatedAt()))
                    .max(Comparator.comparing(CardInfoResp.CardInfo::getUpdatedAt));
            return latestCard.map(CardInfoResp.CardInfo::getCardId).orElse(null);

        } catch (Exception e) {
            log.error("筛选默认借还款卡ID异常, uid={}", cardBuildParam.getUid(), e);
            return null;
        }
    }

    /**
     * 银行卡列表过滤与不可用标记
     * <p>
     * 对卡列表进行二次过滤，将不符合条件的卡标记为不可用，并设置相应的提示信息。
     * 该方法会原地修改 cardInfoList 中卡的可用状态。
     * <p>
     * 过滤规则（按优先级依次判断）：
     * 1. 资方支持性检查：如果卡所属银行不在资方支持列表中，标记为不可用
     * - 检查依据：assetSupportBankMap 中该卡号对应的值为 false 或不存在
     * - 设置提示：userCardMsgConfig.getDebitCardMsg()
     * 2. 平台支持性检查：如果卡所属银行不在还呗支持列表中，标记为不可用
     * - 检查依据：supportCardList 中不包含该银行名称
     * - 设置提示：configs.getUserCardListConfig().getUnSupportDebitCardMsg()
     * - 额外标记：unSupportCardFlag = true
     * <p>
     * 注意：
     * - 只对 available=true 的卡进行过滤（已标记为不可用的卡不再处理）
     * - 过滤后的卡会保留在列表中，但 available 字段会被设置为 false
     * - 后续排序时，不可用卡会被排在列表末尾
     *
     * @param cardInfoList        用户的银行卡信息列表（会被原地修改）
     * @param assetSupportBankMap 资方支持的银行卡映射表，key=卡号，value=是否支持
     * @param supportCardList     还呗平台支持的银行名称列表
     */
    private void cardInfoListFilter(List<CardInfoResp.CardInfo> cardInfoList, Map<String, Boolean> assetSupportBankMap, List<String> supportCardList) {
        UserCardMsgConfig userCardMsgConfig = configs.getUserCardMsgConfig();

        cardInfoList.forEach(cardInfo -> {
            // 仅对当前可用的卡进行过滤检查
            if (BooleanUtils.isTrue(cardInfo.getAvailable())) {
                // 1. 检查资方是否支持该卡
                if (BooleanUtils.isNotTrue(assetSupportBankMap.get(cardInfo.getCardNo()))) {
                    // 资方不支持：标记为不可用并设置提示信息
                    cardInfo.setAvailable(false);
                    cardInfo.setCardAvailableTips(userCardMsgConfig.getDebitCardMsg());
                    cardInfo.setUnSupportCardFlag(true);
                }
                // 2. 检查还呗平台是否支持该银行
                else if (CollectionUtils.isNotEmpty(supportCardList) && !supportCardList.contains(cardInfo.getBankName())) {
                    // 还呗平台不支持：标记为不可用并设置提示信息
                    cardInfo.setAvailable(false);
                    cardInfo.setCardAvailableTips(configs.getUserCardListConfig().getUnSupportDebitCardMsg());
                    cardInfo.setUnSupportCardFlag(true);
                }
            }
        });
    }

    /**
     * 获取资方支持的银行卡映射表
     * <p>
     * 调用资方网关（bankGatewayProxyService）查询指定资方支持的银行列表，
     * 并生成银行名称到是否支持的映射关系。
     * <p>
     * 处理逻辑：
     * 1. 将 CardInfo 列表转换为 CardBo 列表（提取卡号、卡类型、银行名称）
     * 2. 构造查询请求，包含卡信息和资方枚举
     * 3. 调用 bankGatewayProxyService.querySupportBank 查询
     * 4. 将查询结果转换为 Map<cardNo, isSupport>
     * 5. 异常时返回空 Map，不中断流程
     *
     * @param cardBuildParam 卡列表构建参数，包含资方信息（assetBank）
     * @param cardInfoList   用户的银行卡信息列表
     * @return 银行名称到是否支持的映射，key=银行名称，value=是否支持（true/false）
     */
    private Map<String, Boolean> getAssetSupportBankMap(TrialSchemeCardBuildParamBo cardBuildParam, List<CardInfoResp.CardInfo> cardInfoList) {
        Map<String, Boolean> assetSupportBankMap = new HashMap<>();
        try {

            if (!fundConfigService.supportCardsQueryAsset(cardBuildParam.getAssetBank(), cardBuildParam.getAssetId())) {
                // 不需要从资金获取，默认当作支持
                cardInfoList.forEach(cardInfo -> assetSupportBankMap.put(cardInfo.getCardNo(), true));
            } else {
                // 需要从资金获取支持的银行列表
                List<CardBo> cardBos = cardInfoList.stream().map(cardInfo -> CardBo.builder()
                        .cardNo(cardInfo.getCardNo())
                        .cardType(cardInfo.getCardType())
                        .bankName(cardInfo.getBankName())
                        .build()).collect(Collectors.toList());
                QuerySupportBankReq querySupportBankReq = QuerySupportBankReq.builder()
                        .cardBos(cardBos)
                        .bankEnum(BankEnum.valueOf(cardBuildParam.getAssetBank()))
                        .build();
                QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBank(querySupportBankReq);
                if (Objects.isNull(querySupportBankResp) || CollectionUtils.isEmpty(querySupportBankResp.getSupportBanks())) {
                    return assetSupportBankMap;
                }
                querySupportBankResp.getSupportBanks().forEach(supportBank -> assetSupportBankMap.put(supportBank.getCardNo(), BooleanUtils.isTrue(supportBank.getIsSupport())));
            }
        } catch (Exception e) {
            log.error("借款试算获取资方支持的银行列表异常", e);
            throw new CjjClientException(ErrorResponseConstants.SYSTEM_ERROR_CODE, ErrorResponseConstants.SYSTEM_ERROR_MSG);

        }
        return assetSupportBankMap;

    }

    /**
     * 卡对象转换：客户中心卡对象 -> hbloandeal 内部卡对象
     * <p>
     * 将客户中心（customercenter）返回的 CardBindRelationBo 列表
     * 批量转换为 hbloandeal 系统使用的 CardInfo 对象列表。
     *
     * @param cardList 客户中心返回的绑卡关系列表
     * @return hbloandeal 内部使用的卡信息列表
     */
    private List<CardInfoResp.CardInfo> convertCardDto(List<CardBindRelationBo> cardList) {

        // 类型转换：List<CardBindRelationBo -> List<CardInfo>；
        return cardList.stream().map(this::cardBindRelation2CardInfo).collect(Collectors.toList());
    }

    /**
     * 单个卡对象转换：CardBindRelationBo -> CardInfo
     * <p>
     * 字段映射逻辑：
     * 1. 基础字段：bankName、cardId、cardNo、cardType、createdAt、updatedAt
     * 2. shortCardNo：截取卡号后4位
     * 3. selected：默认设置为 false
     * 4. bankLogo：从配置中根据银行名称和卡类型获取 Logo URL，找不到则使用默认值
     *
     * @param userCardBo 客户中心的卡绑定关系对象
     * @return hbloandeal 内部的卡信息对象
     */
    private CardInfoResp.CardInfo cardBindRelation2CardInfo(CardBindRelationBo userCardBo) {
        UserCardMsgConfig userCardMsgConfig = configs.getUserCardMsgConfig();
        CardInfoResp.CardInfo cardInfo = new CardInfoResp.CardInfo();
        cardInfo.setBankName(userCardBo.getBankName());
        cardInfo.setCardId(userCardBo.getCardId());
        cardInfo.setShortCardNo(userCardBo.getCardNo().substring(userCardBo.getCardNo().length() - 4));
        cardInfo.setSelected(false);
        cardInfo.setCardType(cn.caijiajia.card.common.constant.CardType.valueOf(userCardBo.getCardType()));
        cardInfo.setCardNo(userCardBo.getCardNo());
        cardInfo.setCreatedAt(userCardBo.getCreatedAt());
        cardInfo.setUpdatedAt(userCardBo.getUpdatedAt());
        cardInfo.setMsg(userCardMsgConfig.queryOnlyUseDebitCardMsg());
        cardInfo.setAvailable(true);
        if (BooleanUtils.isTrue(userCardBo.getHbDefaultCard())) {
            cardInfo.setHbDefaultCard(true);
        }
        if (BooleanUtils.isTrue(userCardBo.getBankDefaultCard())) {
            cardInfo.setAssetDefault(true);
        }

        // 设置bankLogo；
        String logoUrl = Optional.of(configs.getBankPictureUrls())
                .map(e -> e.get(userCardBo.getBankName()))
                .map(e -> e.get(userCardBo.getCardType()))
                .orElse(String.valueOf(configs.getBankPictureUrls().get("default")));
        cardInfo.setBankLogo(logoUrl);
        return cardInfo;
    }

    /**
     * 处理卡列表为空的情况
     * <p>
     * 当从客户中心获取的卡列表为空时，构造一个包含引导信息的空返回对象，
     * 提示用户添加银行卡。
     * <p>
     * 返回信息包括：
     * 1. 默认卡信息：operateType=ADD，available=false，addCardMsg="请添加卡"
     * 2. 缺卡提交提示：lackCardSubmitToast="请添加储蓄卡"
     * 3. 一键绑卡引导信息：oneKeyBindGuideText、addCardAutoJump
     * 4. 切换卡不试算开关配置
     * 5. 业务类型相关的页面配置信息
     *
     * @param cardBuildParam 卡列表构建参数，包含业务类型、场景等信息
     * @return 如果卡列表不为空返回 null；如果为空返回包含引导信息的空卡对象
     */
    private LendV2CardService.LendAndRepayCardDto dealCardEmpty(TrialSchemeCardBuildParamBo cardBuildParam) {

        // 如果银行卡列表为空，组装为空的对客返回信息
        CardInfoResp.DefaultCardInfo result = new CardInfoResp.DefaultCardInfo();
        result.setOperateType(CardOperateTypeEnum.ADD.name());
        result.setAddCardMsg(ADD_CARD_TEXT);
        lendV2CardService.buildLackCardAvailableTips(null, true, result);
        result.setAvailable(false);

        // 一键绑卡引导信息
        OneKeyBindGuideBo oneKeyBindGuideBo = lendV2CardService.oneKeyBindGuideText(cardBuildParam.getLendScene());

        // 切换卡列表不试算灰度
        boolean switchCardNoTrial = lendSchemeConfigs.getCardNoTrailConfig().isExchangeCardNoTrail();

        // 借现金页面配置信息
        LendV2PageBo lendV2PageBo = Optional.ofNullable(configs.getLendV2PageConfig()).map(e -> e.get(cardBuildParam.getBizType())).orElse(new LendV2PageBo());

        return LendV2CardService.LendAndRepayCardDto.builder()
                .lendCardDto(
                        LendCardDto.builder()
                                .lendCardKey(lendV2PageBo.getUseDebitOnlyKey())
                                .lendCardNotice(lendV2PageBo.getUseDebitOnlyNotice())
                                .lendCardInfo(result)
                                .lendCardList(null)
                                .oneKeyBindGuideText(oneKeyBindGuideBo.getOneKeyBindGuideText())
                                .useLendCardAsRepayCard(true)
                                .addCardAutoJump(oneKeyBindGuideBo.getAddCardAutoJump())
                                .build()
                )
                .cardListSwitch(CardListSwitch.builder()
                        .switchCardNoTrial(switchCardNoTrial).build())
                .build();
    }

    /**
     * 从客户中心获取用户的银行卡绑定关系列表
     * <p>
     * 调用客户中心（customercenter）的 queryCardBindRelation 接口，
     * 查询指定用户在指定资方下通过还呗渠道绑定的银行卡列表。
     * <p>
     * 查询条件：
     * - uid：用户ID
     * - assetBank：资方银行
     * - assetId：资方ID
     * - bindChannel：绑卡渠道，固定为 HB（还呗）
     * <p>
     * 异常处理：如果调用失败，返回空列表，不中断流程
     *
     * @param cardBuildParam 银行卡列表获取参数，包含 uid、assetBank、assetId
     * @return 银行卡绑定关系列表；失败时返回空列表
     */
    private List<CardBindRelationBo> queryCardList(TrialSchemeCardBuildParamBo cardBuildParam) {
        // 查询绑定卡列表
        CardBindRelationQueryReq req = CardBindRelationQueryReq.builder()
                .uid(cardBuildParam.getUid())
                .assetBank(cardBuildParam.getAssetBank())
                .assetId(cardBuildParam.getAssetId())
                .bindChannel(AllCardChannelEnums.HB.name())
                .notFilterByAsset(true)
                .build();
        ResponseData<List<CardBindRelationBo>> responseData = customerCardFeignClient.queryCardBindRelation(req);

        // 结果解析
        if (responseData.isFail()) {
            return new ArrayList<>();
        }
        List<CardBindRelationBo> cardBindRelationBoList = responseData.getData();
        if (CollectionUtils.isNotEmpty(cardBindRelationBoList)) {
            return cardBindRelationBoList.stream().filter(cardBindRelationBo -> CardType.DEBIT.name().equals(cardBindRelationBo.getCardType())).collect(Collectors.toList());
        }
        return cardBindRelationBoList;
    }
}
