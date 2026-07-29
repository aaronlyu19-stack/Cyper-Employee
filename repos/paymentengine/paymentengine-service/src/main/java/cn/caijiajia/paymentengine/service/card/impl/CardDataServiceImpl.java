package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bankgateway.common.bo.QueryCard;
import cn.caijiajia.bankgateway.common.resp.QueryCardDetailResp;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.bo.CardRelationBo;
import cn.caijiajia.paymentengine.common.bo.RemoveBindRelationBo;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.constant.SwitchConfigConstant;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.UnSupportCode;
import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.BankGateWayFeignClient;
import cn.caijiajia.paymentengine.feign.impl.CustomerCenterFeignClient;
import cn.caijiajia.paymentengine.feign.impl.RaiseCreditFeignClient;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.service.bo.CardInfoBo;
import cn.caijiajia.paymentengine.service.bo.DefaultCardBo;
import cn.caijiajia.paymentengine.service.bo.DefaultCardTransformBo;
import cn.caijiajia.paymentengine.service.card.*;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.FeatureKeyUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.wrapper.card.BankAssetBo;
import cn.caijiajia.paymentengine.wrapper.card.CardInfoWrapper;
import cn.caijiajia.paymentengine.wrapper.card.CardRelationInfoBo;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/08 14:45
 */
@Service
@Slf4j
public class CardDataServiceImpl implements ICardDataService {

    @Setter
    @Autowired
    private ICardTransService cardTransService;

    @Autowired
    private ICardFeatureService cardFeatureService;

    @Autowired
    private IPersonasInfoService personasInfoService;

    @Autowired
    private ICardClient cardClient;

    @Autowired
    private FeatureKeyUtil featureKeyUtil;

    @Autowired
    private RaiseCreditFeignClient raiseCreditFeignClient;

    @Autowired
    private BankGateWayFeignClient bankGateWayFeignClient;

    @Autowired
    private PaymentEngineConfigFunctions paymentEngineConfigFunctions;

    @Autowired
    private ICardInfoService cardInfoService;

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private CustomerCenterFeignClient customerCenterFeignClient;


    @Override
    public PagingResult<CardTransVo> getCardTransList(CardTransReq cardTransReq) {
        return cardTransService.getCardTransList(cardTransReq);
    }

    /**
     * 借款试算查询卡列表
     * 包含预借款试算页
     */
    @Override
    public List<CardInfoBo> getCardInfoList(CardInfoReq cardInfoReq) {
        //获取用户信息，查询的是进件表。无论授信审核与否，都应该能查询到信息
        UserApplyInfoResp userInfo = personasInfoService.getUserApplyInfoByUid(cardInfoReq.getUid());
        if(userInfo == null){
            throw PEExceptionUtils.newServerException(HBCode.USER_INFO_EMPTY_ERROR);
        }

        List<CardInfoBo> queryCardInfoList = queryCardInfoList(cardInfoReq, userInfo);
        //排序
        refreshOrder(queryCardInfoList);
        return queryCardInfoList;
    }



    /**
     * 实时查询资方卡
     * @param cardInfoReq
     * @param userInfo
     * @return
     */
    private List<CardInfoBo> realTimeQueryFundCardInfo(CardInfoReq cardInfoReq,UserApplyInfoResp userInfo) {
        QueryCardDetailResp cardDetailResp = bankGateWayFeignClient.queryBindCard(cardInfoReq.getUid(), cardInfoReq.getAssetBank().name(), cardInfoReq.getAssetId());
        if(cardDetailResp == null
                || StringUtils.isBlank(cardDetailResp.getCertificateNo())
                || CollectionUtils.isEmpty(cardDetailResp.getCardList())
                || !cardDetailResp.getCertificateNo().equals(userInfo.getIdentificationNo())){
            return Lists.newArrayList();
        }
        QueryCard fundCard = cardDetailResp.getCardList().get(0);
        if(fundCard == null || StringUtils.isBlank(fundCard.getBankCardNo())){
            return Lists.newArrayList();
        }

        String cardId = cardInfoService.bindCardWithoutCode(BindCardWithoutCodeBo.builder()
                .bankMobile(fundCard.getBankPhoneNo())
                .certificateNo(cardDetailResp.getCertificateNo())
                .cardNo(fundCard.getBankCardNo())
                .cardType(CardType.valueOf(fundCard.getBankCardType()))
                .userName(fundCard.getCardName())
                .uid(cardInfoReq.getUid())
                .cardChannel(cardInfoReq.getCardChannel())
                .build());

        if(StringUtils.isNotEmpty(cardId)){
            //记录卡特征
            reSetCardFeature(cardId,cardInfoReq);
            //新逻辑，绑卡关系写入客户中心
            if(paymentEngineConfigFunctions.checkCardToCustomercenterGrayUid(CommonConst.BANK_QUERY_RELATION_CARD,cardInfoReq.getUid())){
                //灰度内，绑卡关系写入客户中心
                refreshCardRelation(cardId,cardInfoReq);
            }
            //查询卡返回
            CardWrapper cardWrapper = cardClient.getCard(cardId);
            if(cardWrapper != null && cardWrapper.getCard() != null){
                CardVo cardVo = cardWrapper.getCard();
                return Lists.newArrayList(CardInfoBo.builder()
                        .supported(Boolean.TRUE)
                        .cardType(cardVo.getCardType())
                        .bankName(cardVo.getBankName())
                        .bankMobile(cardVo.getMobile())
                        .cardId(cardVo.getCardId())
                        .cardNo(cardVo.getCardNo())
                        .certificateNo(cardVo.getCertificateNo())
                        .hbDefaultCard(Boolean.FALSE)
                        .bankDefaultCard(Boolean.FALSE)
                        .cardCreateAt(cardVo.getCreatedAt() == null ? cardVo.getUpdatedAt() : cardVo.getCreatedAt())
                        .build());
            }

        }
        return Lists.newArrayList();
    }

    /**
     * 绑卡关系写入客户中心
     * @param cardId 卡ID
     * @param cardInfoReq 查询卡请求对象
     */
    private void refreshCardRelation(String cardId, CardInfoReq cardInfoReq) {
        CardRelationBo cardRelationBo = CardRelationBo.builder()
                .uid(cardInfoReq.getUid())
                .transSerial(IDUtils.genUUID())
                .systemNo(cardInfoReq.getCardChannel())
                .assetBank(cardInfoReq.getAssetBank())
                .assetId(cardInfoReq.getAssetId())
                .cardId(cardId)
                .build();
        customerCenterFeignClient.updateCardRelation(cardRelationBo);
    }

    private void reSetCardFeature(String cardId, CardInfoReq cardInfoReq) {
        String reapyFeatureKey = featureKeyUtil.getReapyFeatureKey(cardInfoReq.getBusiType(), cardInfoReq.getCardChannel(), cardInfoReq.getAssetBank(), cardInfoReq.getAssetId());
        String bankFeatureKey = featureKeyUtil.getBankFeatureKey(cardInfoReq.getBusiType(), cardInfoReq.getCardChannel(), cardInfoReq.getAssetBank(), cardInfoReq.getAssetId());
        List<CardFeature> cardFeatureList = cardFeatureService.getByUidAndFeatureKeyList(cardInfoReq.getUid(),
                Lists.newArrayList(reapyFeatureKey,bankFeatureKey),null);
        //为空时直接新增
        if(CollectionUtils.isEmpty(cardFeatureList)){
            addCardFeature(cardId,cardInfoReq.getUid(),bankFeatureKey);
            return;
        }
        //不为空，全部置为false
        cardFeatureList.stream().filter(item -> BooleanUtils.toBoolean(item.getFeatureValue())).forEach(item -> {
            cardFeatureService.updById(CardFeature.builder().id(item.getId()).featureValue(Boolean.FALSE.toString()).build());
        });

        //不为空，存在当前cardId且featureKey也相同，置为true
        List<CardFeature> cruuCardFeatureList = cardFeatureList.stream().filter(item -> cardId.equals(item.getCardId()) && bankFeatureKey.equals(item.getFeatureKey())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(cruuCardFeatureList)){
            cardFeatureService.updById(CardFeature.builder().id(cruuCardFeatureList.get(0).getId()).featureValue(Boolean.TRUE.toString()).build());
            return;
        }
        //不为空，不存在当前cardId且featureKey也相同，新增
        addCardFeature(cardId,cardInfoReq.getUid(),bankFeatureKey);
    }

    private void addCardFeature(String cardId, String uid, String featureKey) {
        cardFeatureService.insert(CardFeature.builder().cardId(cardId).uid(uid)
                .featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
    }

    /**
     * 查询储蓄卡默认卡列表
     * @param defaultDebitCardReq
     * @return
     */
    @Override
    public List<DefaultCardBo> getDefaultDebitCardList(DefaultDebitCardReq defaultDebitCardReq) {
        defaultDebitCardReq.setCardChannel(TradeUtils.nvl(defaultDebitCardReq.getCardChannel(), Function.BALANCE_TRANSFER));
        defaultDebitCardReq.setBusiTypeList(refreshBusiTypeList(defaultDebitCardReq.getBusiTypeList()));

        //如果资方信息为空，则设置默认值SELE,按照查询还呗默认卡处理。
        if(CollectionUtils.isEmpty(defaultDebitCardReq.getAssetBankList())){
            defaultDebitCardReq.setAssetBankList(Lists.newArrayList(DefaultDebitCardReq.AssetBankComponent.builder().assetBank(BankEnum.SELF).build()));
        }
        //灰度查询客户中心
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_DEFAULT_CARD_LIST_GRAY_CC,defaultDebitCardReq.getUid())){
            return queryDefaultCardList(defaultDebitCardReq);
        }
        //灰度完成后一下代码可删除

        List<DefaultCardBo> defaultCardBoList = Lists.newArrayList();
        defaultDebitCardReq.getBusiTypeList().forEach( businessTypeEnum -> {
            defaultDebitCardReq.getAssetBankList().forEach(assetBankComponent -> {
                //优先查询card_feature表。为空则查询cardengine数据库。
                //开关配置，
                CardVo cardVo = null;
                if(switchContext.getSwitch(SwitchConfigConstant.QUERY_DEFAULT_CARD_GRAY_SWITCH,Boolean.class,false)){
                    cardVo = queryDefaultCardVoGray(defaultDebitCardReq.getUid(),defaultDebitCardReq.getCardChannel(), businessTypeEnum, assetBankComponent);
                } else {
                    cardVo = queryDefaultCardVo(defaultDebitCardReq.getUid(),defaultDebitCardReq.getCardChannel(), businessTypeEnum, assetBankComponent);
                }
                if(cardVo != null){
                    defaultCardBoList.add(DefaultCardBo.builder()
                            .assetBank(assetBankComponent.getAssetBank())
                            .assetId(assetBankComponent.getAssetId())
                            .busiType(businessTypeEnum)
                            .cardChannel(defaultDebitCardReq.getCardChannel())
                            .cardBankName(cardVo.getBankName())
                            .cardId(cardVo.getCardId())
                            .cardNo(cardVo.getCardNo()).build());
                }
            });
        });
        return defaultCardBoList;
    }

    /**
     * 查询客户中心默认卡
     * @param defaultDebitCardReq 请求参数
     * @return 默认卡
     */
    private List<DefaultCardBo> queryDefaultCardList(DefaultDebitCardReq defaultDebitCardReq) {
        List<BankAssetBo> bankAssetBoList = refreshBankInfo(defaultDebitCardReq.getAssetBankList());
        List<CardInfoWrapper> cardInfoWrapperList = customerCenterFeignClient.queryDefaultCard(defaultDebitCardReq.getUid(),
                defaultDebitCardReq.getCardChannel(),
                defaultDebitCardReq.getBusiTypeList(),
                bankAssetBoList);
        if(CollectionUtils.isEmpty(cardInfoWrapperList)){
            return Lists.newArrayList();
        }

        List<DefaultCardBo> defaultCardBoList = Lists.newArrayList();
        defaultDebitCardReq.getBusiTypeList().forEach( businessTypeEnum -> {
            defaultDebitCardReq.getAssetBankList().forEach(assetBankComponent -> {

                DefaultCardBo defaultCardBo = filterDefaultCard(featureKeyUtil.mappingBusinessType(businessTypeEnum),assetBankComponent,cardInfoWrapperList);
                if(defaultCardBo != null){
                    defaultCardBoList.add(defaultCardBo);
                }
            });
        });

        return defaultCardBoList;
    }

    /**
     * 过滤默认卡
     * @param businessTypeEnum 业务类型
     * @param assetBankComponent 资方信息
     * @param cardInfoWrapperList 客户中心返回默认卡
     * @return 默认卡
     */
    private DefaultCardBo filterDefaultCard(BusinessTypeEnum businessTypeEnum, DefaultDebitCardReq.AssetBankComponent assetBankComponent, List<CardInfoWrapper> cardInfoWrapperList) {
        if(BusinessTypeEnum.ENJOY_PAY == businessTypeEnum && BankEnum.SELF != assetBankComponent.getAssetBank()){
            //还享花默认卡只能是SELF资方
            return null;
        }
        //资金配置中心配置默认卡开启
        if(paymentEngineConfigFunctions.assetRepayCardConfigEnabled(assetBankComponent.getAssetBank(),assetBankComponent.getAssetId())){
            List<CardInfoWrapper> infoWrapperList = cardInfoWrapperList.stream().filter(item -> assetBankComponent.getAssetBank().name().equals(item.getAssetBank())
                    && assetBankComponent.getAssetId().equals(item.getAssetId())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(infoWrapperList)){
                CardInfoWrapper cardInfoWrapper = infoWrapperList.get(0);
                return DefaultCardBo.builder()
                        .assetBank(assetBankComponent.getAssetBank())
                        .assetId(assetBankComponent.getAssetId())
                        .busiType(businessTypeEnum)
                        .cardChannel(CommonConst.HB.equals(cardInfoWrapper.getBindChannel()) ? Function.BALANCE_TRANSFER : Function.valueOf(cardInfoWrapper.getBindChannel()))
                        .cardBankName(cardInfoWrapper.getCardBankName())
                        .cardId(cardInfoWrapper.getCardId())
                        .cardNo(cardInfoWrapper.getCardNo())
                        .build();
            }
        }

        List<CardInfoWrapper> cardWrapperList = cardInfoWrapperList.stream().filter(item -> StringUtils.isNotBlank(item.getBusinessType())
                                                    && item.getBusinessType().equals(businessTypeEnum == BusinessTypeEnum.BALANCE_TRANSFER ? CommonConst.BT : businessTypeEnum.name())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(cardWrapperList)){
            return null;
        }
        CardInfoWrapper cardInfoWrapper = cardWrapperList.get(0);
        return DefaultCardBo.builder()
                .assetBank(assetBankComponent.getAssetBank())
                .assetId(assetBankComponent.getAssetId())
                .busiType(businessTypeEnum)
                .cardChannel(CommonConst.HB.equals(cardInfoWrapper.getBindChannel()) ? Function.BALANCE_TRANSFER : Function.valueOf(cardInfoWrapper.getBindChannel()))
                .cardBankName(cardInfoWrapper.getCardBankName())
                .cardId(cardInfoWrapper.getCardId())
                .cardNo(cardInfoWrapper.getCardNo())
                .build();
    }

    /**
     * 业务类型转换
     * @param cardInfo 默认卡对象
     * @return 业务类型
     */
    private BusinessTypeEnum calBusiType(CardInfoWrapper cardInfo) {
        if(StringUtils.isBlank(cardInfo.getBusinessType())){
            if(CommonConst.HB.equals(cardInfo.getBindChannel())){
                return BusinessTypeEnum.BALANCE_TRANSFER;
            }
            return BusinessTypeEnum.API_ASSET;
        }

        if(CommonConst.BT.equals(cardInfo.getBusinessType())){
            return BusinessTypeEnum.BALANCE_TRANSFER;
        }
        return BusinessTypeEnum.valueOf(cardInfo.getBusinessType());
    }

    /**
     * 资方信息转换
     * @param assetBankList 请求资方信息
     * @return 转换后信息
     */
    private List<BankAssetBo> refreshBankInfo(List<DefaultDebitCardReq.AssetBankComponent> assetBankList) {
        if(CollectionUtils.isEmpty(assetBankList)){
            return Lists.newArrayList();
        }
        List<BankAssetBo> respBankList = Lists.newArrayList();
        //如果有哦SELF资方，直接加上
        if(assetBankList.stream().anyMatch(item -> BankEnum.SELF == item.getAssetBank())){
            respBankList.add(BankAssetBo.builder().assetBank(BankEnum.SELF.name()).build());
        }

       //资金配置中心需要默认卡的加上。
        assetBankList.forEach(assetBankComponent -> {
            if(paymentEngineConfigFunctions.assetRepayCardConfigEnabled(assetBankComponent.getAssetBank(),assetBankComponent.getAssetId())){
                respBankList.add(BankAssetBo.builder().assetBank(assetBankComponent.getAssetBank().name()).assetId(assetBankComponent.getAssetId()).build());
            }
        });
        //如果以含SELF直接返回
        if(respBankList.stream().anyMatch(item -> BankEnum.SELF.name().equals(item.getAssetBank()))){
            return respBankList;
        }
        //返回的列表大小 小于 请求的列表大小，说明请求的资方有配置为不需要默认卡的资方，这些资方需要重新业务默认卡。
        //且返回的没有self资方，需要加上self，否则cc不返回业务默认卡，只返回资方默认卡
        if(respBankList.size() < assetBankList.size()){
            respBankList.add(BankAssetBo.builder().assetBank(BankEnum.SELF.name()).build());
        }
        return respBankList;
    }


    /**======================================灰度期间查询start===================================*/

    /**
     * 灰度期间查询方法
     * @param uid
     * @param cardChannel
     * @param businessTypeEnum
     * @param assetBankComponent
     * @return
     */
    private CardVo queryDefaultCardVoGray(String uid, Function cardChannel, BusinessTypeEnum businessTypeEnum, DefaultDebitCardReq.AssetBankComponent assetBankComponent) {
        if(BusinessTypeEnum.ENJOY_PAY == businessTypeEnum && BankEnum.SELF != assetBankComponent.getAssetBank()){
            //还享花默认卡只能是SELF资方
            return null;
        }
        List<DefaultCardTransformBo> defaultCardTransformBoList = Lists.newArrayList();
        DefaultCardTransformBo cardFeatureCardInfo = queryCardFeatureGray(uid,getFeatureKey(businessTypeEnum, cardChannel,
                assetBankComponent.getAssetBank(), assetBankComponent.getAssetId()));
        if(cardFeatureCardInfo != null){
            defaultCardTransformBoList.add(cardFeatureCardInfo);
        }
        //如果资方配置需要默认卡，则查询资方。
        if(paymentEngineConfigFunctions.assetRepayCardConfigEnabled(assetBankComponent.getAssetBank(),assetBankComponent.getAssetId())){
            String cardNo = bankGateWayFeignClient.queryDefaultDebitCard(uid,assetBankComponent.getAssetBank().name(),assetBankComponent.getAssetId());
            if(StringUtils.isNotBlank(cardNo)){
                defaultCardTransformBoList.add(DefaultCardTransformBo.builder().cardNo(cardNo).updDateTime(DateUtil.getNowDate()).build());
            }
            return getAndCheckCardInfoNotBlank(defaultCardTransformBoList,cardChannel);
        }
        return getAndCheckCardInfoNotBlank(defaultCardTransformBoList,cardChannel);
    }

    private String getFeatureKey(BusinessTypeEnum businessTypeEnum, Function cardChannel, BankEnum assetBank, String assetId) {
        if(paymentEngineConfigFunctions.assetRepayCardConfigEnabled(assetBank,assetId)){
            return featureKeyUtil.getReapyFeatureKey(businessTypeEnum, cardChannel,assetBank, assetId);
        }
        return featureKeyUtil.getReapyFeatureKey(businessTypeEnum, cardChannel,null, null);
    }

    private DefaultCardTransformBo queryCardFeatureGray(String uid, String featureKey) {
        List<CardFeature> cardFeatureList = cardFeatureService.getByUidAndFeatureKey(uid, featureKey, Boolean.TRUE);
        if(CollectionUtils.isEmpty(cardFeatureList)){
            return null;
        }
        CardFeature cardFeature = cardFeatureList.get(0);
        return DefaultCardTransformBo.builder().cardId(cardFeature.getCardId()).updDateTime(cardFeature.getUpdatedAt()).build();
    }

    private CardVo getAndCheckCardInfoNotBlank(List<DefaultCardTransformBo> defaultCardTransformBoList,Function cardChannel) {
        if(CollectionUtils.isEmpty(defaultCardTransformBoList)){
            return null;
        }
        DefaultCardTransformBo defaultCardTransformBo = defaultCardTransformBoList.stream().max(Comparator.comparing(DefaultCardTransformBo::getUpdDateTime)).get();
        CardWrapper cardWrapper = null;
        if (StringUtils.isNotBlank(defaultCardTransformBo.getCardId())){
            cardWrapper = cardClient.getCard(defaultCardTransformBo.getCardId());
        } else {
            cardWrapper = cardClient.getCardByCardNo(defaultCardTransformBo.getCardNo());
        }
        if(cardWrapper == null || cardWrapper.getCard() == null || CollectionUtils.isEmpty(cardWrapper.getCard().getFunctions()) ){
            return null;
        }
        CardVo cardVo = cardWrapper.getCard();
        if(cardVo.getFunctions().contains(cardChannel)){
            return cardVo;
        }
        return null;
    }

    /**======================================灰度期间查询end===================================*/






    private CardVo queryDefaultCardVo(String uid, Function cardChannel, BusinessTypeEnum businessTypeEnum, DefaultDebitCardReq.AssetBankComponent assetBankComponent) {
        if(BusinessTypeEnum.ENJOY_PAY == businessTypeEnum && BankEnum.SELF != assetBankComponent.getAssetBank()){
            //还享花默认卡只能是SELF资方
            return null;
        }
        CardVo cardVo = queryCardFeature(uid,getFeatureKey(businessTypeEnum, cardChannel,
                assetBankComponent.getAssetBank(), assetBankComponent.getAssetId()),cardChannel);
        if(cardVo != null){
            return cardVo;
        }
        //如果资方配置需要默认卡，则查询资方。
        if(assetBankComponent.getAssetBank() != BankEnum.SELF && StringUtils.isNotBlank(assetBankComponent.getAssetId())
                && paymentEngineConfigFunctions.assetRepayCardConfigEnabled(assetBankComponent.getAssetBank(),assetBankComponent.getAssetId())){
            String cardNo = bankGateWayFeignClient.queryDefaultDebitCard(uid,assetBankComponent.getAssetBank().name(),assetBankComponent.getAssetId());
            return getAndCheckCardInfoByCardNo(cardNo,cardChannel);
        }
        return null;
    }

    private CardVo queryCardFeature(String uid, String featureKey,Function cardChannel) {
        List<CardFeature> cardFeatureList = cardFeatureService.getByUidAndFeatureKey(uid, featureKey, Boolean.TRUE);
        if(CollectionUtils.isEmpty(cardFeatureList)){
            return null;
        }
        return getAndCheckCardInfo(cardFeatureList.get(0).getCardId(),cardChannel);
    }

    /**
     * 过滤整合业务类型，
     * @param busiTypeList
     * @return
     */
    private List<BusinessTypeEnum> refreshBusiTypeList(List<BusinessTypeEnum> busiTypeList) {
        if(CollectionUtils.isEmpty(busiTypeList)){
            return Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER);
        }
        List<BusinessTypeEnum> businessTypeEnumList = Lists.newArrayList();
        busiTypeList.forEach(item -> {
            BusinessTypeEnum businessTypeEnum = featureKeyUtil.mappingBusinessType(item);
            if(!businessTypeEnumList.contains(businessTypeEnum)){
                businessTypeEnumList.add(businessTypeEnum);
            }
        });
        return businessTypeEnumList;
    }

    private CardVo getAndCheckCardInfo(String cardId,Function cardChannel) {
        if (StringUtils.isBlank(cardId)){
            return null;
        }
        CardWrapper cardWrapper = cardClient.getCard(cardId);
        if(cardWrapper == null || cardWrapper.getCard() == null || CollectionUtils.isEmpty(cardWrapper.getCard().getFunctions()) ){
            return null;
        }
        CardVo cardVo = cardWrapper.getCard();
        if(cardVo.getFunctions().contains(cardChannel)){
            return cardVo;
        }
        return null;
    }

    private CardVo getAndCheckCardInfoByCardNo(String cardNo,Function cardChannel) {
        if (StringUtils.isBlank(cardNo)){
            return null;
        }
        CardWrapper cardWrapper = cardClient.getCardByCardNo(cardNo);
        if(cardWrapper == null || cardWrapper.getCard() == null || CollectionUtils.isEmpty(cardWrapper.getCard().getFunctions()) ){
            return null;
        }
        CardVo cardVo = cardWrapper.getCard();
        if(cardVo.getFunctions().contains(cardChannel)){
            return cardVo;
        }
        return null;
    }

    private void bindFundCardInfo(CardInfoReq cardInfoReq,AuditStatusResp auditStatusResp,UserApplyInfoResp userInfo) {
        if(cardInfoReq.getAssetBank() == null || StringUtils.isBlank(cardInfoReq.getAssetId())){
            return;
        }
        //授信审核未通过不查询资方卡
        if(auditStatusResp == null || AuditStatus.ACCEPTED != auditStatusResp.getAuditStatus()){
            return;
        }
        if(!paymentEngineConfigFunctions.needQueryFundCardInfo(cardInfoReq.getAssetBank(),cardInfoReq.getAssetId())){
            return;
        }
        try {
            QueryCardDetailResp cardDetailResp = bankGateWayFeignClient.queryBindCard(cardInfoReq.getUid(), cardInfoReq.getAssetBank().name(), cardInfoReq.getAssetId());
            if(cardDetailResp == null
                    || StringUtils.isBlank(cardDetailResp.getCertificateNo())
                    || CollectionUtils.isEmpty(cardDetailResp.getCardList())
                    || !cardDetailResp.getCertificateNo().equals(userInfo.getIdentificationNo())){
                return;
            }
            //查询card系统已有卡，资方返回卡如已在card绑定过则无需再次绑定。
            CardBriefsResp cardBriefsResp = cardClient.getCardListByUid(cardInfoReq.getUid());
            if(cardBriefsResp != null && CollectionUtils.isNotEmpty(cardBriefsResp.getCardBriefs())){

                //过滤出card系统不存在的卡信息
                List<String> cardNoList = cardBriefsResp.getCardBriefs().stream().filter(item -> item.getFunctions().contains(cardInfoReq.getCardChannel())).map(CardBriefsResp.CardBrief::getCardNo).collect(Collectors.toList());
                List<QueryCard> fundCardInfoList = cardDetailResp.getCardList().stream().filter(item -> !cardNoList.contains(item.getBankCardNo())).collect(Collectors.toList());

                //通过无码绑卡流程进行绑卡
                fundCardInfoList.forEach(fundCardInfo -> {
                    String cardId = cardInfoService.bindCardWithoutCode(BindCardWithoutCodeBo.builder()
                            .bankMobile(fundCardInfo.getBankPhoneNo())
                            .certificateNo(cardDetailResp.getCertificateNo())
                            .cardNo(fundCardInfo.getBankCardNo())
                            .cardType(CardType.valueOf(fundCardInfo.getBankCardType()))
                            .userName(fundCardInfo.getCardName())
                            .uid(cardInfoReq.getUid())
                            .cardChannel(cardInfoReq.getCardChannel())
                            .build());
                    //记录卡特征
                    if(StringUtils.isNotEmpty(cardId)){
                        addCardFeature(cardId,cardInfoReq.getUid(),cardInfoReq.getCardChannel(),cardInfoReq.getAssetBank(),cardInfoReq.getAssetId());
                    }
                });

                //过滤出card系统已存在的卡id
                List<String> fundCardNoList = cardDetailResp.getCardList().stream().map(QueryCard::getBankCardNo).collect(Collectors.toList());
                List<String> alreadyCardIdList = cardBriefsResp.getCardBriefs().stream().
                        filter(item -> !item.getCardId().startsWith("PRE") && fundCardNoList.contains(item.getCardNo()))
                        .map(CardBriefsResp.CardBrief::getCardId).distinct()
                        .collect(Collectors.toList());
                //资方返回卡已存在card系统，且不是预绑卡（PRE开头），且card_feature表不存在资方绑定卡特征，保存该特征。
                if(CollectionUtils.isNotEmpty(alreadyCardIdList)){
                    String featureKey = featureKeyUtil.getBankFeatureKey(BusinessTypeEnum.BALANCE_TRANSFER,cardInfoReq.getCardChannel(),cardInfoReq.getAssetBank(),cardInfoReq.getAssetId());
                    List<CardFeature> cardFeatureList = cardFeatureService.getByCardIdListAndFeatureKey(alreadyCardIdList, featureKey, Boolean.TRUE);
                    alreadyCardIdList = alreadyCardIdList.stream().filter(item -> cardFeatureList.stream().noneMatch(cardFeature -> cardFeature.getCardId().equals(item))).collect(Collectors.toList());
                    alreadyCardIdList.forEach(cardId -> {
                        addCardFeature(cardId,cardInfoReq.getUid(),cardInfoReq.getCardChannel(),cardInfoReq.getAssetBank(),cardInfoReq.getAssetId());
                    });
                }

            }
        } catch (RuntimeException e){
            log.warn("查询资方卡信息异常,忽略:{}",e.getMessage());
        }
    }

    private void addCardFeature(String cardId,String uid, Function systemNo, BankEnum bankName, String assetId) {
        String featureKey = featureKeyUtil.getBankFeatureKey(BusinessTypeEnum.BALANCE_TRANSFER,systemNo,bankName,assetId);
        CardFeature cardFeature = cardFeatureService.getByCardIdAndFeatureKey(cardId, featureKey,Boolean.TRUE);
        if(cardFeature == null){
            cardFeatureService.insert(CardFeature.builder().cardId(cardId).uid(uid)
                    .featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build());
        }
    }

    private List<CardInfoBo> queryCardAndFilter(CardInfoReq cardInfoReq) {
        CardBriefsResp cardBriefsResp = cardClient.getCardListByUid(cardInfoReq.getUid());
        if(cardBriefsResp == null || CollectionUtils.isEmpty(cardBriefsResp.getCardBriefs())){
            return Lists.newArrayList();
        }
        //按照入参过滤卡
        List<CardInfoBo> cardInfoBoList = filterCard(cardBriefsResp.getCardBriefs(),cardInfoReq.getCardChannel());
        if(CollectionUtils.isEmpty(cardInfoBoList)){
            return Lists.newArrayList();
        }
        return cardInfoBoList;
    }


    /**
     * 按照指定顺序排序
     * @param cardInfoBoList
     */
    private void refreshOrder(List<CardInfoBo> cardInfoBoList) {
        //规则：可用>资方默认卡>还款默认卡>绑卡时间倒序
        cardInfoBoList.sort(Comparator.comparing(CardInfoBo::getSupported)
                .thenComparing(CardInfoBo::getBankDefaultCard)
                .thenComparing(CardInfoBo::getHbDefaultCard)
                .thenComparing(CardInfoBo::getCardCreateAt).reversed());
    }


    /**
     * 设置数禾默认卡
     * @param cardInfoBoList cardInfoBoList
     * @param cardInfoReq cardInfoReq
     */
    private void setHBDefaultCard(List<CardInfoBo> cardInfoBoList, CardInfoReq cardInfoReq) {
        CardFeature cardFeature = getCardFeature(cardInfoBoList,cardInfoReq.getBusiType(),cardInfoReq.getCardChannel(),null,null);
        if(cardFeature != null){
            cardInfoBoList.stream().filter(CardInfoBo::getSupported).forEach(item -> {
                if(item.getCardId().equals(cardFeature.getCardId())){
                    item.setHbDefaultCard(Boolean.TRUE);
                }
            });

        }
        //可扩展cardengine获取逻辑，暂定。
    }

    /**
     * 设置资方默认卡
     * @param cardInfoBoList cardInfoBoList
     * @param cardInfoReq cardInfoReq
     */
    private void setBankDefaultCard(List<CardInfoBo> cardInfoBoList, CardInfoReq cardInfoReq) {
        if(cardInfoReq.getAssetBank() == null || StringUtils.isBlank(cardInfoReq.getAssetId())){
            return;
        }
        CardFeature cardFeature = getCardFeature(cardInfoBoList,cardInfoReq.getBusiType(),cardInfoReq.getCardChannel(),cardInfoReq.getAssetBank(),cardInfoReq.getAssetId());
        if(cardFeature != null){
            //不为空时需要查询资方测的默认卡？
            cardInfoBoList.stream().filter(CardInfoBo::getSupported).forEach(item -> {
                if(item.getCardId().equals(cardFeature.getCardId())){
                    item.setBankDefaultCard(Boolean.TRUE);
                }
            });
        }
    }
    /**
     * 获取最高特征
     * @param cardInfoBoList
     * @param busiType
     * @param cardChannel
     * @param assetBank
     * @param assetId
     * @return
     */
    private CardFeature getCardFeature(List<CardInfoBo> cardInfoBoList, BusinessTypeEnum busiType, Function cardChannel, BankEnum assetBank, String assetId) {
        List<String> cardIdList = cardInfoBoList.stream().map(CardInfoBo::getCardId).distinct().collect(Collectors.toList());
        List<CardFeature> cardFeatureList = cardFeatureService.getByCardIdListAndFeatureKey(cardIdList,
                featureKeyUtil.getReapyFeatureKey(busiType,cardChannel,assetBank,assetId),Boolean.TRUE);
        if(CollectionUtils.isNotEmpty(cardFeatureList)){
            cardFeatureList.sort(Comparator.comparing(CardFeature::getCreatedAt).reversed());
            return cardFeatureList.get(0);
        }
        return null;
    }

    private List<CardInfoBo> checkAndSetSupported(List<CardInfoBo> cardInfoBoList, CardInfoReq cardInfoReq,UserApplyInfoResp userInfo,AuditStatusResp auditStatusResp) {
        //过滤资方已绑定卡
        List<CardInfoBo> bankCardInfoBoList = checkFundSigned(cardInfoBoList, cardInfoReq.getUid(),cardInfoReq.getAssetBank(),cardInfoReq.getAssetId(), cardInfoReq.getBusiType(),cardInfoReq.getCardChannel());
        if(CollectionUtils.isEmpty(bankCardInfoBoList)){
            return bankCardInfoBoList;
        }
        //校验是否本人卡
        Boolean supportedFlag = checkSupported(userInfo.getIdentificationNo(),auditStatusResp);
        bankCardInfoBoList.forEach(cardInfoBo -> {
            cardInfoBo.setSupported(supportedFlag || userInfo.getIdentificationNo().equals(cardInfoBo.getCertificateNo()));
            if(!cardInfoBo.getSupported()){
                cardInfoBo.setUnSupportCode(UnSupportCode.NON_PERSONAL_CARD);
            }
        });
        //设置数禾默认卡
        setHBDefaultCard(bankCardInfoBoList,cardInfoReq);
        //设置资方默认卡
        setBankDefaultCard(bankCardInfoBoList,cardInfoReq);
        return bankCardInfoBoList;
    }

    private List<CardInfoBo> checkFundSigned(List<CardInfoBo> cardInfoBoList,  String uid, BankEnum assetBank, String assetId, BusinessTypeEnum busiType, Function cardChannel) {
        if(assetBank == null || StringUtils.isBlank(assetId)){
            return cardInfoBoList;
        }
        List<CardInfoBo> bankCardInfoBoList = Lists.newArrayList();
        cardInfoBoList.forEach(item -> {
            List<CardFeature> cardFeatureList = cardFeatureService.getByCardIdAndFeatureKeyList(item.getCardId(),
                    Lists.newArrayList(featureKeyUtil.getReapyFeatureKey(busiType, cardChannel, assetBank, assetId)
                                      ,featureKeyUtil.getBankFeatureKey(busiType, cardChannel, assetBank, assetId)),
                    Boolean.TRUE);
            //如果存在特征key，加入返回列表 或者如果不存在特征key，但是调用资金接口返回已绑定，加入返回列表
            if(CollectionUtils.isNotEmpty(cardFeatureList) || BooleanUtils.isTrue(checkFundCard(uid,assetBank,assetId,item.getCardNo(),item.getCardId(),busiType, cardChannel))){
                bankCardInfoBoList.add(item);
            }
        });
        return bankCardInfoBoList;
    }

    private boolean checkFundCard(String uid, BankEnum assetBank,String assetId, String cardNo,String cardId, BusinessTypeEnum busiType, Function cardChannel) {
        Boolean signed = bankGateWayFeignClient.checkFundSigned(uid, assetBank, cardNo);
        if(signed == null || BooleanUtils.isFalse(signed)){
            return false;
        }
        //新逻辑，绑卡关系写入客户中心
        if(paymentEngineConfigFunctions.checkCardToCustomercenterGrayUid(CommonConst.BANK_QUERY_RELATION_CARD,uid)){
            //灰度内，绑卡关系写入客户中心
            refreshCardRelation(cardId,CardInfoReq.builder().uid(uid).assetBank(assetBank).assetId(assetId).busiType(busiType).cardChannel(cardChannel).build());
        }

        String bankFeatureKey = featureKeyUtil.getBankFeatureKey(busiType, cardChannel, assetBank, assetId);
        CardFeature cardFeature = cardFeatureService.getByCardIdAndFeatureKey(cardId, bankFeatureKey, Boolean.FALSE);
        if(cardFeature != null){
            cardFeatureService.updById(CardFeature.builder().id(cardFeature.getId()).featureValue(Boolean.TRUE.toString()).build());
            return true;
        }
        cardFeatureService.insert(CardFeature.builder().cardId(cardId).uid(uid)
                .featureKey(bankFeatureKey).featureValue(Boolean.TRUE.toString()).build());
        return true;
    }


    private List<CardInfoBo> filterCard(List<CardBriefsResp.CardBrief> cardBriefList,Function cardChannel) {
        List<CardInfoBo> cardInfoBoList = Lists.newArrayList();
        for (CardBriefsResp.CardBrief cardBrief : cardBriefList) {
            if ((cardBrief.isPrebound()) || // 预借款绑的卡
                    ((null != cardBrief.getFunctions()) && cardBrief.getFunctions().contains(cardChannel))) {
                cardInfoBoList.add(CardInfoBo.builder()
                        .supported(Boolean.TRUE)
                        .cardType(cardBrief.getCardType())
                        .bankName(cardBrief.getBankName())
                        .bankMobile(cardBrief.getMobile())
                        .cardId(cardBrief.getCardId())
                        .cardNo(cardBrief.getCardNo())
                        .certificateNo(cardBrief.getCertificateNo())
                        .hbDefaultCard(Boolean.FALSE)
                        .bankDefaultCard(Boolean.FALSE)
                        .cardCreateAt(cardBrief.getCreatedAt() == null ? cardBrief.getUpdatedAt() : cardBrief.getCreatedAt())
                        .build());
            }
        }
        return cardInfoBoList;
    }

    private Boolean checkSupported(String identificationNo,AuditStatusResp auditStatusResp) {
        if (StringUtils.isBlank(identificationNo)) {
            return Boolean.TRUE;
        }
        if(auditStatusResp == null || auditStatusResp.getAuditStatus() == null
                || AuditStatus.ACCEPTED == auditStatusResp.getAuditStatus()){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }


    @Override
    public void removeDefaultDebitCard(String uid) {
        List<CardFeature> cardFeatureList = cardFeatureService.getByUidAndFeatureKey(uid, featureKeyUtil.getReapyFeatureKey(BusinessTypeEnum.BALANCE_TRANSFER, Function.BALANCE_TRANSFER, null, null), Boolean.TRUE);
        if(CollectionUtils.isNotEmpty(cardFeatureList)){
            cardFeatureService.updById(CardFeature.builder().id(cardFeatureList.get(0).getId()).featureValue(Boolean.FALSE.toString()).build());
        }
        //新逻辑，绑卡关系写入客户中心
        if(paymentEngineConfigFunctions.checkCardToCustomercenterGrayUid(CommonConst.DEFAULT_RELATION_CARD,uid)){
            //灰度内，绑卡关系写入客户中心
            customerCenterFeignClient.removeBindRelation(RemoveBindRelationBo.builder()
                    .bizSerial(IDUtils.genUUID())
                    .businessType(CommonConst.BT)
                    .cardChannel(CommonConst.HB)
                    .uid(uid)
                    .build());
        }

    }


    private List<CardInfoBo> queryCardInfoList(CardInfoReq cardInfoReq,UserApplyInfoResp userInfo ) {

        //是否需要实时查询资方卡
        if(paymentEngineConfigFunctions.needRealTimeQueryFundCardInfo(cardInfoReq.getAssetBank(),cardInfoReq.getAssetId())){
            return realTimeQueryFundCardInfoV2(cardInfoReq,userInfo);
        }

        //查询客户中心
        List<CardRelationInfoBo> cardRelationInfoBoList = customerCenterFeignClient.queryUserCard(cardInfoReq.getUid(),
                cardInfoReq.getCardChannel(),cardInfoReq.getBusiType(),
                cardInfoReq.getAssetBank(),cardInfoReq.getAssetId());
        if(CollectionUtils.isEmpty(cardRelationInfoBoList)){
            return Lists.newArrayList();
        }
        List<CardInfoBo>  cardInfoBoList = Lists.newArrayList();
        cardRelationInfoBoList.forEach(cardRelationInfoBo -> {
            cardInfoBoList.add(CardInfoBo.builder()
                    .cardType(CardType.valueOf(cardRelationInfoBo.getCardType()))
                    .bankName(cardRelationInfoBo.getBankName())
                    .bankMobile(cardRelationInfoBo.getBankMobile())
                    .cardId(cardRelationInfoBo.getCardId())
                    .cardNo(cardRelationInfoBo.getCardNo())
                    .hbDefaultCard(BooleanUtils.isTrue(cardRelationInfoBo.getHbDefaultCard()))
                    .bankDefaultCard(BooleanUtils.isTrue(cardRelationInfoBo.getBankDefaultCard()))
                    .supported(BooleanUtils.isTrue(cardRelationInfoBo.getCardOwner()) ? Boolean.TRUE : Boolean.FALSE)
                    .unSupportCode(BooleanUtils.isTrue(cardRelationInfoBo.getCardOwner()) ? null : UnSupportCode.NON_PERSONAL_CARD)
                    .cardCreateAt(cardRelationInfoBo.getCreatedAt())
                    .cardUpdateAt(cardRelationInfoBo.getUpdatedAt())
                    .build());
        });
        return cardInfoBoList;
    }



    private List<CardInfoBo> realTimeQueryFundCardInfoV2(CardInfoReq cardInfoReq,UserApplyInfoResp userInfo) {
        QueryCardDetailResp cardDetailResp = bankGateWayFeignClient.queryBindCard(cardInfoReq.getUid(), cardInfoReq.getAssetBank().name(), cardInfoReq.getAssetId());
        if(cardDetailResp == null
                || StringUtils.isBlank(cardDetailResp.getCertificateNo())
                || CollectionUtils.isEmpty(cardDetailResp.getCardList())
                || !cardDetailResp.getCertificateNo().equalsIgnoreCase(userInfo.getIdentificationNo())){
            return Lists.newArrayList();
        }
        QueryCard fundCard = cardDetailResp.getCardList().get(0);
        if(fundCard == null || StringUtils.isBlank(fundCard.getBankCardNo())){
            return Lists.newArrayList();
        }

        String cardId = cardInfoService.bindCardWithoutCode(BindCardWithoutCodeBo.builder()
                .bankMobile(fundCard.getBankPhoneNo())
                .certificateNo(cardDetailResp.getCertificateNo())
                .cardNo(fundCard.getBankCardNo())
                .cardType(CardType.valueOf(fundCard.getBankCardType()))
                .userName(fundCard.getCardName())
                .uid(cardInfoReq.getUid())
                .cardChannel(cardInfoReq.getCardChannel())
                .build());

        if(StringUtils.isNotEmpty(cardId)){
            //记录卡特征,全量读客户中心后可下线该逻辑
            reSetCardFeature(cardId,cardInfoReq);
            //新逻辑，绑卡关系写入客户中心
            refreshCardRelation(cardId,cardInfoReq);

            //查询卡返回
            CardWrapper cardWrapper = cardClient.getCard(cardInfoReq.getUid(),cardId);
            if(cardWrapper != null && cardWrapper.getCard() != null){
                CardVo cardVo = cardWrapper.getCard();
                return Lists.newArrayList(CardInfoBo.builder()
                        .supported(Boolean.TRUE)
                        .cardType(cardVo.getCardType())
                        .bankName(cardVo.getBankName())
                        .bankMobile(cardVo.getMobile())
                        .cardId(cardVo.getCardId())
                        .cardNo(cardVo.getCardNo())
                        .certificateNo(cardVo.getCertificateNo())
                        .hbDefaultCard(Boolean.FALSE)
                        .bankDefaultCard(Boolean.FALSE)
                        .cardCreateAt(cardVo.getCreatedAt() == null ? cardVo.getUpdatedAt() : cardVo.getCreatedAt())
                        .cardUpdateAt(cardVo.getUpdatedAt())
                        .build());
            }

        }
        return Lists.newArrayList();
    }
}
