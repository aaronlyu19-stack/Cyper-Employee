package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.response.CardInfoResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.common.vo.DefaultCardVo;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 卡类的操作service
 * 卡信息相关的接口操作后续都统一到这里
 * @author: moruihai
 * @create: 2021-08-05 19:02
 **/
@Service
@Slf4j
public class CardCommonService {

    private static final Cache<String, DefaultDebitCardResp> debitCardUidCache;

    static {
        debitCardUidCache = CacheBuilder.newBuilder()
                .maximumSize(32)
                .expireAfterWrite(600,TimeUnit.SECONDS)
                .expireAfterAccess(600, TimeUnit.SECONDS)
                .initialCapacity(16).build();
    }

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private ADFunctions adFunctions;

    @Autowired
    private DelegatorBuildService delegatorBuildService;

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private CardProxy cardProxy;
    @Autowired
    private CardDataFeignClient cardDataFeignClient;


    /**
     * 查询cardengine默认卡
     * @param uid
     * @param businessType
     * @param bank
     * @param channel
     * @return
     */
    public DefaultDebitCardResp getDefaultDebitCard(String uid, String businessType, String bank, String channel) {
        try {
            DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();

            if (StringUtils.startsWithIgnoreCase(uid, Constants.BIZ_TYPE_JXD)) {
                req.setSystemNo(SystemNoCode.LANSHAN);
                req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.JXD);
            } else {
                convertSystemNoAndBizType(channel, req);
            }

            req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(businessType));
            req.setRequestSource(Constants.REQUEST_SOURCE);
            req.setUid(uid);
            req.setAssetBank(BankEnum.valueOf(bank));
            return signDebitCardFeignClient.fetchDefaultDebitCard(TradeUtils.toMap(JSON.toJSONString(req)));
        }catch (Exception ex){
            log.warn("fetchDefaultDebitCard error",ex);
            return null;
        }
    }

    /**
     * 获取默认卡-paymentengine
     * @param uid
     * @param businessType
     * @param channel
     * @return
     */
    public DefaultDebitCardBo getDefaultDebitCardV2(String uid, String businessType, String bank, String channel){
        DefaultDebitCardReq req = new DefaultDebitCardReq();
        req.setUid(uid);
        if (StringUtils.isNotBlank(channel)) {
            Set<String> channelSet = Arrays.stream(Function.values()).map(Enum::name).collect(Collectors.toSet());
            Function cardChannel = channelSet.contains(channel) ? Function.valueOf(channel) : Function.BALANCE_TRANSFER;
            req.setCardChannel(cardChannel);
        }
        if (StringUtils.isNotBlank(businessType)) {
            req.setBusiTypeList(Collections.singletonList(BusinessTypeEnum.valueOf(businessType)));
        }else if (!Objects.isNull(adFunctions.convertChannel(channel))){
            req.setBusiTypeList(Collections.singletonList(BusinessTypeEnum.valueOf(adFunctions.convertChannel(channel).getBizType())));
        }
        if (StringUtils.isNotBlank(bank)){
            DefaultDebitCardReq.AssetBankComponent assetBankComponent = new DefaultDebitCardReq.AssetBankComponent();
            assetBankComponent.setAssetBank(BankEnum.valueOf(bank));
            req.setAssetBankList(Collections.singletonList(assetBankComponent));
        }

        log.info("getDefaultDebitCardV2 req:{}", JSON.toJSONString(req));
        cn.caijiajia.paymentengine.common.response.DefaultDebitCardResp defaultDebitCardList = cardDataFeignClient.getDefaultDebitCardList(req);
        if (defaultDebitCardList == null || CollectionUtils.isEmpty(defaultDebitCardList.getDefaultCardVoList())){
            log.info("defaultDebitCardList is null");
            return null;
        }
        Checker.checkArgument(defaultDebitCardList.getDefaultCardVoList().size() == 1, "获取到默认还款卡数量大于1");
        return convertDefaultDebitCardBo(defaultDebitCardList.getDefaultCardVoList().get(0));
    }

    private DefaultDebitCardBo convertDefaultDebitCardBo(DefaultCardVo defaultCardVo){
        DefaultDebitCardBo cardBo = new DefaultDebitCardBo();
        cardBo.setChannel(defaultCardVo.getCardChannel().name());
        cardBo.setBusinessType(defaultCardVo.getBusiType().name());
        cardBo.setBank(defaultCardVo.getAssetBank().name());
        cardBo.setAssetId(defaultCardVo.getAssetId());
        cardBo.setBankName(defaultCardVo.getCardBankName());
        cardBo.setCardNo(defaultCardVo.getCardNo());
        cardBo.setCardId(defaultCardVo.getCardId());
        return cardBo;
    }

    /**
     * 获取还呗默认卡-paymentengine
     * @param uid
     * @param channel
     * @param businessType
     * @return
     */
    public CardInfoVo getDefaultCardByChannel(String uid, String channel, String businessType){
        log.info("uid = {}, channel = {}, businessType = {}", uid, channel, businessType);
        CardInfoResp cardInfoResp = getCardInfoList(uid, channel, businessType);
        if(cardInfoResp == null || CollectionUtils.isEmpty(cardInfoResp.getCardInfoList())){
            log.info("cardInfoList is null");
            return null;
        }

        List<CardInfoVo> list = cardInfoResp.getCardInfoList();
        List<CardInfoVo> collect = list.stream()
                .filter(CardInfoVo::getHbDefaultCard)
                .filter(CardInfoVo::getSupported)
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(collect)){
            log.info("没有可用还呗默认卡");
            return null;
        }
        return collect.get(0);
    }

    /**
     * 调用paymentengine查询默认卡列表
     * @param uid
     * @param channel
     * @param businessType
     * @return
     */
    public CardInfoResp getCardInfoList(String uid, String channel, String businessType){
        try {
            CardInfoReq cardInfoReq = new CardInfoReq();
            cardInfoReq.setUid(uid);
            cardInfoReq.setCardChannel(Function.valueOf(channel));
            cardInfoReq.setBusiType(BusinessTypeEnum.valueOf(businessType));
            // 2个资方参数默认不传，如果传值，paymentengine会去查询资方默认卡，且过滤后，只会返回资方都已经绑定的卡
//        cardInfoReq.setAssetBank(BankEnum.BOSC);
//        cardInfoReq.setAssetId("");
            return cardDataFeignClient.getCardInfoList(cardInfoReq);
        } catch (IllegalArgumentException e) {
            log.warn("getDefaultCard error", e);
            return null;
        }
    }



    public static void main(String[] args) {
        Function function = Function.valueOf(null);
        System.out.println();
    }


    public void convertSystemNoAndBizType(String channel, DefaultDebitCardQueryReq debitCardQueryReq){
        if(!Objects.isNull(adFunctions.convertChannel(channel))){
            debitCardQueryReq.setSystemNo(SystemNoCode.valueOf(adFunctions.convertChannel(channel).getSystemNo()));
            debitCardQueryReq.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(adFunctions.convertChannel(channel).getBizType()));

        } else {
            debitCardQueryReq.setSystemNo(SystemNoCode.HB);
            debitCardQueryReq.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.BALANCE_TRANSFER);
        }

    }

    /**
     * 查询人的默认卡
     * @param uid
     * @param channel
     * @return
     */
    public DefaultDebitCardResp getDebitCardResp(String uid, String channel) {

        if (StringUtils.isBlank(uid)) {
            return null;
        }

        // ~ Read from local cache
        DefaultDebitCardResp debitCardResp = debitCardUidCache.getIfPresent(uid);

        if (debitCardResp != null) {
            return debitCardResp;
        }

        // ~ Call the "cardengine" to get the user's default debit card
        DefaultDebitCardQueryReq debitCardQueryReq = new DefaultDebitCardQueryReq();
        debitCardQueryReq.setUid(uid);
        debitCardQueryReq.setRequestSource(Constants.REQUEST_SOURCE);

        if (StringUtils.startsWithIgnoreCase(uid, Constants.BIZ_TYPE_JXD)) {
            debitCardQueryReq.setSystemNo(SystemNoCode.LANSHAN);
            debitCardQueryReq.setBizType(BizTypeCode.JXD);
        } else {
            convertSystemNoAndBizType(channel, debitCardQueryReq);
        }

        try {
            debitCardResp = delegatorBuildService.fetchDefaultDebitCard(debitCardQueryReq);
        } catch (Exception exception) {
            log.warn("[SignDebitCardRpc call failed]: Cannot get the debit card by uid: {}", uid);
            debitCardResp = null;
        }

        if (debitCardResp != null) {
            debitCardUidCache.put(uid, debitCardResp);
        }

        return debitCardResp;
    }

    public List<CardBo> canDeductCardList(String uid, String bank, String channel, String businessType){
        List<QueryCardOut> allDebitCardResp = manualDeductionRpcService.getAllDebitCardResp(uid, bank, channel, businessType);
        return manualDeductionRpcService.wrapperAllDebitCards(allDebitCardResp);
    }

    /**
     * 获取卡信息
     *
     * @return
     */
    public CardVo getCard(String cardId){
        log.info("cardId = {}", cardId);
        if(StringUtils.isBlank(cardId)){
            return new CardVo();
        }
        try {
            // 卡信息
            CardWrapper cardWrapper = cardProxy.getCard(cardId);
            log.info("获取卡信息= {}", JSON.toJSONString(cardWrapper));
            if(cardWrapper != null && cardWrapper.getCard() != null){
                return cardWrapper.getCard();
            }
        } catch (Exception e) {
            log.warn("获取卡信息异常cardId[{}]", cardId, e);
            return new CardVo();
        }
        return new CardVo();
    }

    /**
     * 转化卡id
     *
     * @param cardNo
     */
    public String convertCardId(String cardNo) {
        if (StringUtils.isNotBlank(cardNo)) {
            CardVo cardVo = this.manualDeductionRpcService.getCardVoByCardNo(cardNo);
            if (cardVo != null) {
                return cardVo.getCardId();
            }
        }
        return null;
    }

    /**
     * 查询用户卡列表
     * @param uid 用户id
     * @return 卡列表
     */
    public List<CardBriefsResp.CardBrief> getUserCardByUid(String uid){
        CardBriefsResp resp = cardProxy.getCardBriefs(uid);
        if (Objects.nonNull(resp) && CollectionUtils.isNotEmpty(resp.getCardBriefs())){
            List<CardBriefsResp.CardBrief> cardBriefs = resp.getCardBriefs();
            cardBriefs = cardBriefs.stream().filter(it->CardType.DEBIT.equals(it.getCardType())).collect(Collectors.toList());
            log.info("uid cardBriefs:{}", JSON.toJSONString(cardBriefs));
            return cardBriefs;
        }
        return Collections.emptyList();
    }


}
