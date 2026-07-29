package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.card.common.constant.Action;
import cn.caijiajia.card.common.constant.CardTransType;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.req.CardInfoForm;
import cn.caijiajia.card.common.req.PreBindCardForm;
import cn.caijiajia.card.common.req.UpdateCardMobileReq;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.base.constant.CustomerConstant;
import cn.caijiajia.customercenter.base.enums.CardChangeTypeEnum;
import cn.caijiajia.customercenter.base.enums.datamove.AllCardChannelEnums;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.req.card.DefaultCardSetReq;
import cn.caijiajia.customercenter.base.req.card.RemoveBindRelationReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.card.CardPutResp;
import cn.caijiajia.customercenter.base.resp.card.CardWrapperResp;
import cn.caijiajia.customercenter.base.vo.CardBindLogBo;
import cn.caijiajia.customercenter.feignclient.CustomerCardFeignClient;
import cn.caijiajia.customercenter.sdk.config.CustomerFeignClientConfig;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.CodeEnum.CUSTOMER_NOT_EXIST;

/**
 * 客户中心卡相关接口代理
 *
 * @author 付晓飞
 * @date 2024/7/18 下午5:29
 */
@Component
@Slf4j
public class CustomerCardFeignClientProxy {

    @Autowired
    private CustomerCardFeignClient customerCardFeignClient;

    @Autowired
    CustomerFeignClientConfig customerFeignClientConfig;

    /**
     * 绑卡、更新或开通功能
     *
     * @param cardPutReq 卡信息
     * @return 创建卡生成的cardid
     */
    public ResponseData<CardPutResp> create(CardPutReq cardPutReq) {
        return customerCardFeignClient.create(cardPutReq);
    }

    /**
     * by cardid绑定/解绑卡
     *
     * @param cardId     需要操作绑定解绑的卡id
     * @param cardPutReq 需要设置的卡信息
     * @return 设置成功/失败
     */
    public ResponseData<String> updateCard(String cardId, CardPutReq cardPutReq) {
        return customerCardFeignClient.updateCard(cardId, cardPutReq);
    }

    /**
     * 修改卡绑定手机号
     *
     * @param cardMobileUpdateReq 需要修改的手机号信息
     * @return 修改结果 SUCCESS 成功
     */
    public ResponseData<String> updateCardMobile(CardMobileUpdateReq cardMobileUpdateReq) {
        return customerCardFeignClient.updateCardMobile(cardMobileUpdateReq);
    }

    /**
     * 删除用户信息
     * 代替接口：{@link CardFeignClient#deleteAllInfoByUid(String)}
     * @param uid 用户ID
     * @return 删除结果
     */
    public Boolean delTestUserInfo(String uid) {
        ResponseData<String> responseData = customerCardFeignClient.deleteAllCardInfoByUid(uid);
        if (responseData.isSuccess() || responseData.getCode() == CUSTOMER_NOT_EXIST.getCode()) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 移除绑定关系
     *
     * @param req 移除绑定关系req
     * @return 操作结果 SUCCESS 成功
     */
    public ResponseData<String> removeBindRelation(RemoveBindRelationReq req) {
        return customerCardFeignClient.removeBindRelation(req);
    }

    /**
     * 默认卡设置
     *
     * @param req 默认卡设置req
     * @return 操作结果 SUCCESS 成功
     */
    public ResponseData<String> defaultCard(DefaultCardSetReq req) {
        return customerCardFeignClient.defaultCard(req);
    }

    /**
     * 根据卡号获取卡bin信息
     *
     * @param cardNo         卡号
     * @param cardType       卡类型
     * @param validateLength 是否校验长度
     * @return cardbin信息
     */
    public CardBinVo getCardBin(String cardNo, CardType cardType, Boolean validateLength) {
        return ccGetCardBin(cardNo, cardType, validateLength);
    }

    /**
     * 根据cardId获取卡信息
     *
     * @param uid    用户uid
     * @param cardId 卡对应的cardId
     * @return 卡信息
     */
    public CardWrapper getCardByCardId(String uid, String cardId) {
        return ccGetCardByCardId(cardId);
    }


    /**
     * 根据cardId列表获取卡信息
     *
     * @param uid     用户uid
     * @param cardIds 卡对应的cardId列表
     * @return 卡信息
     */
    public CardsWrapper getCardByCardIds(String uid, List<String> cardIds) {
        return ccGetCardByCardIds(cardIds);
    }

    /**
     * 根据 cardNo等信息获取卡信息
     *
     * @param cardNo         卡号
     * @param uid            用户id
     * @param withPre        是否查询预绑卡
     * @param withClosedUser 是否查询注销用户
     * @return 卡信息
     */
    public CardWrapper getCardByCardNo(String cardNo, String uid, Boolean withPre, Boolean withClosedUser) {
        return ccGetCardByCardNo(cardNo, uid, withPre, withClosedUser);
    }


    /**
     * 根据 uid 等参数获取卡片详情
     *
     * @param uid       用户uid
     * @param functions 查询绑定渠道
     * @param cardTypes 卡类型
     * @param allStatus 是否查询所有状态
     * @param withPre   是否只查询预绑卡
     * @return 卡信息
     */
    public CardsWrapper getCards(String uid, Function[] functions, CardType[] cardTypes, Boolean allStatus, Boolean withPre) {
        return ccGetCards(uid, functions, cardTypes, allStatus, withPre);
    }

    /**
     * 获取用户所有关联的卡，包括未实名时绑的卡
     *
     * @param uid 用户uid
     * @return 卡列表信息
     */
    public CardBriefsResp getCardBriefs(String uid) {
        return ccGetCardBriefs(uid);
    }

    /**
     * 获取用户所有关联的卡，包括未实名时绑的卡
     *
     * @param uid 用户uid
     * @return 卡列表信息
     */
    public CardBriefsResp getCardBriefsV2(String uid, Boolean onlyPre) {
        return ccGetCardBriefsV2(uid, onlyPre);
    }

    /**
     * 使用中的上游系统有：customersystem 客服系统，riskoperation 风险
     * 摩卡客服查询绑卡用 : 获取用户所有绑定的卡，包括未实名时绑的卡（拿铁卡、p2p卡不返回），已解绑卡
     *
     * @param uid 用户id
     * @return 用户对应的卡列表
     */
    public CardBriefsResp getCardBinds(String uid) {
        return ccGetCardBinds(uid);
    }

    /**
     * 根据uid获取卡信息 v2 getCardBinds的升级（card系统迁移）
     *
     * @param uid 用户id
     * @return 用户对应的卡列表
     */
    public CardBriefsResp getCardBindsV2(String uid) {
        return ccGetCardBindsV2(uid);
    }

    /**
     * 获取绑卡解绑卡时间接口 ，调用方riskoperation
     *
     * @param uid 用户id
     * @return 绑卡解绑卡时间列表
     */
    public List<CardBindRecordResp> getBindOrUnbindInfo(String uid) {
        return ccGetBindOrUnbindInfo(uid);
    }

    /**
     * 据uid获取所有卡信息的接口。
     * 包括绑卡和预绑卡（根据prebound来区分，true：预绑卡，false：正式绑卡，相同的卡号可能既在预绑卡也在正式绑卡）
     * functions用来区分绑卡渠道（BALANCE_TRANSFER：表示还呗）
     *
     * @param uid 用户uid
     * @return 所有卡信息
     */
    public AllCardResp getAllCardByUid(String uid) {
        return ccGetAllCardByUid(uid);
    }

    /**
     * 分页查询cardBin的全量数据
     *
     * @param page     页码
     * @param pageSize 页面大小
     * @return cardbin信息
     */
    public List<CardBinVo> getCardBinPaged(int page, int pageSize) {
        return ccGetCardBinPaged(page, pageSize);
    }

    /**
     * 从客户中心获取cardbin数据
     *
     * @param page     页码
     * @param pageSize 页面大小
     * @return cardbin信息
     */
    private List<CardBinVo> ccGetCardBinPaged(int page, int pageSize) {
        ResponseData<List<cn.caijiajia.customercenter.base.vo.CardBinVo>> resp = customerCardFeignClient.getCardBinPage(page, pageSize);
        List<cn.caijiajia.customercenter.base.vo.CardBinVo> data = ProxyHelper.analysisCcResp(resp);
        return convertCardBinVo(data);
    }

    /**
     * 将客户中心的CardBinVo转card CardBinVo
     *
     * @param data 客户中心查得cardbin数据
     * @return card的CardBinVo
     */
    private List<CardBinVo> convertCardBinVo(List<cn.caijiajia.customercenter.base.vo.CardBinVo> data) {
        List<CardBinVo> cardBinVoList = Lists.newArrayList();
        data.forEach(cardBin -> {
            CardBinVo cardBinVo = new CardBinVo();
            BeanUtils.copyProperties(cardBin, cardBinVo);
            cardBinVo.setCardType(CardType.valueOf(cardBin.getCardType()));
            cardBinVoList.add(cardBinVo);
        });
        return cardBinVoList;
    }

    /**
     * 据uid获取所有卡信息-调用客户中心
     *
     * @param uid 用户uid
     * @return 卡信息列表
     */
    private AllCardResp ccGetAllCardByUid(String uid) {
        ResponseData<List<CardWrapperResp>> resp = customerCardFeignClient.getCardByUid(uid, null, null, null, true);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(resp);
        if (CollectionUtils.isEmpty(data)) {
            return AllCardResp.builder().build();
        }
        List<AllCardResp.CardInfo> cardInfoList = convertCardInfo(data);
        return AllCardResp.builder()
                .list(cardInfoList)
                .build();
    }

    /**
     * 将客户中心返回的卡对象转换为card的卡对象信息
     *
     * @param data 客户中心的卡信息
     * @return card的卡对象信息
     */
    private List<AllCardResp.CardInfo> convertCardInfo(List<CardWrapperResp> data) {
        return data.stream().map(card -> {
                    cn.caijiajia.customercenter.base.vo.CardVo cardVo = card.getCardVo();
                    List<Function> functions = channelConvertFunctions(cardVo.getBindChannels());
                    return AllCardResp.CardInfo.builder()
                            .mobile(cardVo.getMobile())
                            .cardId(cardVo.getCardId())
                            .cardType(StringUtils.isNotBlank(cardVo.getCardType()) ? CardType.valueOf(cardVo.getCardType()) : null)
                            .cardNo(cardVo.getCardNo())
                            .bankName(cardVo.getBankName())
                            .unipayBankCode(cardVo.getUnipayBankCode())
                            .prebound(card.getPreBind())
                            .functions(functions)
                            .certificateNo(cardVo.getCertificateNo())
                            .fromAppName(cardVo.getDataSource())
                            .createdAt(cardVo.getCreatedAt())
                            .updatedAt(cardVo.getUpdatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 调用客户中心获取绑卡解绑卡时间接口
     *
     * @param uid 用户id
     * @return 绑卡解绑卡时间列表
     */
    private List<CardBindRecordResp> ccGetBindOrUnbindInfo(String uid) {

        ResponseData<List<CardBindLogBo>> resp = customerCardFeignClient.getBindOrUnbindInfo(uid);
        List<CardBindLogBo> data = ProxyHelper.analysisCcResp(resp);
        if (CollectionUtils.isEmpty(data)) {
            return Lists.newArrayList();
        }
        return convertCardBindRecords(data);
    }

    /**
     * 将cc的绑卡记录列表转换为card的
     *
     * @param data cc的绑卡记录列表
     * @return card 绑卡解绑卡时间列表
     */
    private List<CardBindRecordResp> convertCardBindRecords(List<CardBindLogBo> data) {
        return data.stream().map(cardBindLog -> {
                    CardTransType cardTransType = convertCardTransType(cardBindLog.getChangeType());
                    return CardBindRecordResp.builder()
                            .uid(cardBindLog.getUid())
                            .transType(cardTransType)
                            .transDetails(cardBindLog.getChangeChannel())
                            .cardNo(cardBindLog.getCardNo())
                            .createdAt(cardBindLog.getCreatedAt())
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * 将cc的变更类型转换为card的
     *
     * @param changeType 变更类型
     * @return card的变更类型
     */
    private CardTransType convertCardTransType(String changeType) {
        switch (changeType) {
            case "ADD_BIND_CHANNEL":
                return CardTransType.ADD_FUNCTION;
            case "REMOVE_BIND_CHANNEL":
                return CardTransType.REMOVE_FUNCTION;
            default:
                return CardTransType.valueOf(changeType);
        }
    }

    /**
     * 调用客户中心的接口，获取用户所有绑定的卡
     *
     * @param uid 用户id
     * @return 用户对应的卡列表
     */
    private CardBriefsResp ccGetCardBindsV2(String uid) {
        ResponseData<List<CardWrapperResp>> resp = customerCardFeignClient.getCardByUid(uid, null, null, null, true);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(resp);
        if (CollectionUtils.isEmpty(data)) {
            return CardBriefsResp.builder().cardBriefs(Lists.newArrayList()).build();
        }
        List<CardBriefsResp.CardBrief> cardBriefs = Lists.newArrayList();
        data.forEach(card -> convertCardBrief(card, cardBriefs));
        if (CollectionUtils.isNotEmpty(cardBriefs)) {
            cardBriefs.sort(Comparator.comparing(CardBriefsResp.CardBrief::getUpdatedAt).reversed());
        }
        return CardBriefsResp.builder()
                .cardBriefs(cardBriefs)
                .build();

    }


    /**
     * 调用客户中心的接口，获取用户所有绑定的卡
     *
     * @param uid 用户id
     * @return 用户对应的卡列表
     */
    private CardBriefsResp ccGetCardBinds(String uid) {

        ResponseData<List<CardWrapperResp>> resp = customerCardFeignClient.getCardByUid(uid, null, null, null, true);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(resp);
        if (CollectionUtils.isEmpty(data)) {
            return CardBriefsResp.builder().build();
        }
        List<CardBriefsResp.CardBrief> cardBriefs = Lists.newArrayList();
        List<CardBriefsResp.CardBrief> finalCardBriefs = cardBriefs;
        data.forEach(card -> convertCardBrief(card, finalCardBriefs));
        if (CollectionUtils.isNotEmpty(cardBriefs)) {
            cardBriefs.sort(Comparator.comparing(CardBriefsResp.CardBrief::getUpdatedAt).reversed());
            cardBriefs = cardBriefs.stream().filter(this::cardFilter).collect(Collectors
                    .toList());
        }
        return CardBriefsResp.builder()
                .cardBriefs(cardBriefs)
                .build();

    }

    /**
     * 卡过滤（复刻原card逻辑）
     *
     * @param card 卡数据
     * @return 是否符合条件
     */
    private boolean cardFilter(CardBriefsResp.CardBrief card) {
        return card.getCardId().toLowerCase().startsWith("pre-")
                // functions=0,代表已解绑，需返回出去。functions=BALANCE_TRANSFER 代表还呗卡
                || (card.getFunctions() == null || card.getFunctions().size() == 0 || card.getFunctions()
                .contains(Function.BALANCE_TRANSFER));
    }

    /**
     * 从客户中心获取用户所有关联的卡
     *
     * @param uid 用户uid
     * @return 卡列表信息
     */
    private CardBriefsResp ccGetCardBriefsV2(String uid, Boolean onlyPre) {
        // onlyPre日志调用传的都是true,查看老应用接口逻辑，等价于 ccGetCardBriefs 方法
        return ccGetCardBriefs(uid);
    }


    /**
     * 从customercenter获取用户所有关联的卡，包括未实名时绑的卡
     *
     * @param uid 用户uid
     * @return 卡列表信息
     */
    private CardBriefsResp ccGetCardBriefs(String uid) {

        ResponseData<List<CardWrapperResp>> resp = customerCardFeignClient.getCardByUid(uid, null, null, null, true);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(resp);
        if (CollectionUtils.isEmpty(data)) {
            return CardBriefsResp.builder().build();
        }
        List<CardBriefsResp.CardBrief> cardBriefs = Lists.newArrayList();
        // 如果包含实名卡，则过滤掉返回中的预绑卡
        boolean containsRealNameCard = data.stream().anyMatch(card -> BooleanUtils.isFalse(card.getPreBind()));
        if (containsRealNameCard) {
            data = data.stream().filter(card -> BooleanUtils.isFalse(card.getPreBind())).collect(Collectors.toList());
        }
        data.forEach(card -> convertCardBrief(card, cardBriefs));
        return CardBriefsResp.builder()
                .cardBriefs(cardBriefs)
                .build();
    }

    /**
     * 将客户中心返回的卡对象转换为card系统的返回对象
     *
     * @param card       客户中心的card对象
     * @param cardBriefs 最终返回的card系统对象的列表
     */
    private void convertCardBrief(CardWrapperResp card, List<CardBriefsResp.CardBrief> cardBriefs) {

        cn.caijiajia.customercenter.base.vo.CardVo cardVo = card.getCardVo();
        if (Objects.isNull(cardVo)) {
            return;
        }
        String bindStatus = "已解绑";
        List<Function> functions = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(cardVo.getBindChannels())) {
            functions = channelConvertFunctions(cardVo.getBindChannels());
            if (cardVo.getBindChannels().contains(AllCardChannelEnums.HB.name())) {
                bindStatus = "已绑定";
            }
        }
        CardBriefsResp.CardBrief cardBrief = CardBriefsResp.CardBrief.builder()
                .mobile(cardVo.getMobile())
                .cardId(cardVo.getCardId())
                .cardNo(cardVo.getCardNo())
                .cardType(StringUtils.isNotBlank(cardVo.getCardType()) ? CardType.valueOf(cardVo.getCardType()) : null)
                .bankName(cardVo.getBankName())
                .unipayBankCode(cardVo.getUnipayBankCode())
                .prebound(card.getPreBind())
                .functions(functions)
                .certificateNo(cardVo.getCertificateNo())
                .bindStatus(bindStatus)
                .fromAppName(cardVo.getDataSource())
                .createdAt(cardVo.getCreatedAt())
                .updatedAt(cardVo.getUpdatedAt())
                .build();
        cardBriefs.add(cardBrief);
    }

    /**
     * 调用客户中心系统获取cardbin
     *
     * @param cardNo         卡号
     * @param cardType       卡类型
     * @param validateLength 是否校验长度
     * @return cardbin信息
     */
    private CardBinVo ccGetCardBin(String cardNo, CardType cardType, Boolean validateLength) {
        String cardTypeStr = Objects.nonNull(cardType) ? cardType.name() : null;
        ResponseData<cn.caijiajia.customercenter.base.vo.CardBinVo> resp = customerCardFeignClient.getCardBinByCardNo(cardNo, cardTypeStr, validateLength);
        cn.caijiajia.customercenter.base.vo.CardBinVo data = ProxyHelper.analysisCcResp(resp);
        CardBinVo cardBinVo = new CardBinVo();
        BeanUtils.copyProperties(data, cardBinVo);
        cardBinVo.setCardType(CardType.valueOf(data.getCardType()));
        return cardBinVo;
    }

    /**
     * 调用客户中心根据 uid 等参数获取卡片详情
     *
     * @param uid       用户uid
     * @param functions 查询绑定渠道
     * @param cardTypes 卡类型
     * @param allStatus 是否查询所有状态
     * @param withPre   是否只查询预绑卡
     * @return 卡信息
     */
    private CardsWrapper ccGetCards(String uid, Function[] functions, CardType[] cardTypes, Boolean allStatus, Boolean withPre) {

        // 转换渠道信息
        List<String> bindChannelList = Lists.newArrayList();
        if (functions != null && functions.length > 0) {
            bindChannelList = Arrays.stream(functions).map(function -> {
                if (Function.BALANCE_TRANSFER.equals(function)) {
                    return AllCardChannelEnums.HB.name();
                } else {
                    return function.name();
                }
            }).collect(Collectors.toList());
        }
        // 转换查询卡类型
        List<String> cardTypeList = Lists.newArrayList();
        if (cardTypes != null && cardTypes.length > 0) {
            cardTypeList = Arrays.stream(cardTypes).map(CardType::name).collect(Collectors.toList());
        }
        ResponseData<List<CardWrapperResp>> resp = customerCardFeignClient.getCardByUid(uid, null, bindChannelList, cardTypeList, withPre);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(resp);
        List<CardVo> cards = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(data)) {
            data.forEach(card -> cards.add(convertCardVo(card)));
        }
        return CardsWrapper.builder()
                .cards(cards)
                .build();
    }

    /**
     * 调用客户中心根据cardNo等信息获取卡信息
     *
     * @param cardNo         卡号
     * @param uid            用户id
     * @param withPre        是否查询预绑卡
     * @param withClosedUser 是否查询注销用户
     * @return 卡信息
     */
    public CardWrapper ccGetCardByCardNo(String cardNo, String uid, Boolean withPre, Boolean withClosedUser) {
        ResponseData<CardWrapperResp> resp = customerCardFeignClient.getCardByCardNo(cardNo, uid, null, withPre, withClosedUser);
        CardWrapperResp data = ProxyHelper.analysisCcResp(resp);
        if (Objects.isNull(data) || Objects.isNull(data.getCardVo())) {
            return CardWrapper.builder().build();
        }
        CardVo cardVo = convertCardVo(data);
        return CardWrapper.builder()
                .card(cardVo)
                .build();
    }

    /**
     * 调用客户中心根据cardId列表获取卡信息
     *
     * @param cardIds 卡对应的cardId列表
     * @return 卡信息
     */
    private CardsWrapper ccGetCardByCardIds(List<String> cardIds) {
        List<CardVo> cards = Lists.newArrayList();
        if (CollectionUtils.isEmpty(cardIds)) {
            return CardsWrapper.builder()
                    .cards(cards)
                    .build();
        }
        cardIds = cardIds.stream().map(cardid -> {
            if (Objects.nonNull(cardid) && cardid.startsWith(CustomerConstant.PRE_SUF)) {
                return cardid.replace(CustomerConstant.PRE_SUF, "");
            } else {
                return cardid;
            }
        }).collect(Collectors.toList());
        ResponseData<List<CardWrapperResp>> responseData = customerCardFeignClient.getCardByCardIds(cardIds);
        List<CardWrapperResp> data = ProxyHelper.analysisCcResp(responseData);
        if (CollectionUtils.isEmpty(data)) {
            return CardsWrapper.builder().cards(Lists.newArrayList()).build();
        }
        data.forEach(card -> cards.add(convertCardVo(card)));
        return CardsWrapper.builder()
                .cards(cards)
                .build();
    }

    /**
     * 调用客户中心根据cardId获取卡信息
     *
     * @param cardId 卡对应的cardId
     * @return 卡信息
     */
    public CardWrapper ccGetCardByCardId(String cardId) {
        if (cardId.startsWith(CustomerConstant.PRE_SUF)) {
            cardId = cardId.replace(CustomerConstant.PRE_SUF, "");
        }
        ResponseData<CardWrapperResp> responseData = customerCardFeignClient.getCardByCardId(cardId);
        CardWrapperResp cardWrapperResp = ProxyHelper.analysisCcResp(responseData);
        if (Objects.isNull(cardWrapperResp) || Objects.isNull(cardWrapperResp.getCardVo())) {
            return CardWrapper.builder().build();
        }
        CardVo cardVo = convertCardVo(cardWrapperResp);
        return CardWrapper.builder()
                .card(cardVo)
                .build();
    }


    /**
     * 将客户中心返回对象转换成card返回对象
     *
     * @param resp 客户中心查询卡返回对象
     * @return card返回对象
     */
    private CardVo convertCardVo(CardWrapperResp resp) {
        CardVo cardVo = new CardVo();
        cn.caijiajia.customercenter.base.vo.CardVo card = resp.getCardVo();
        List<Function> functions = channelConvertFunctions(card.getBindChannels());
        cardVo.setCardId(card.getCardId());
        cardVo.setCardNo(card.getCardNo());
        cardVo.setCreditLimit(card.getCreditCardLimit());
        cardVo.setCreditDueDate(card.getCreditCardDueDate());
        cardVo.setFunctions(functions);
        cardVo.setMobile(card.getMobile());
        cardVo.setRepaymentDay(card.getCreditCardDueDate());
        cardVo.setUid(card.getUid());
        cardVo.setUname(card.getName());
        cardVo.setCertificateType(card.getCertificateType());
        cardVo.setCertificateNo(card.getCertificateNo());
        cardVo.setCreatedAt(card.getCreatedAt());
        cardVo.setUpdatedAt(card.getUpdatedAt());
        cardVo.setFromAppName(card.getDataSource());
        cardVo.setBankName(card.getBankName());
        cardVo.setCardBin(card.getCardBin());
        cardVo.setCardName(card.getCardName());
        cardVo.setCardType(CardType.valueOf(card.getCardType()));
        cardVo.setLength(card.getLength());
        cardVo.setUnipayBankCode(card.getUnipayBankCode());
        cardVo.setSupernetBankNo(card.getSupernetBankNo());
        cardVo.setSupernetBankCode(card.getSupernetBankCode());
        cardVo.setBaofuBankCode(card.getBaofuBankCode());
        Integer bindStatus = CollectionUtils.isNotEmpty(card.getBindChannels()) && card.getBindChannels().contains(AllCardChannelEnums.HB.name()) ? 1 : 0;
        cardVo.setBindStatus(bindStatus);
        cardVo.setPrebound(Objects.nonNull(resp.getPreBind()) ? BooleanUtils.isTrue(resp.getPreBind()) : null);
        return cardVo;
    }

    /**
     * 客户中心中落存的绑定渠道转card中渠道
     *
     * @param bindChannels 客户中心渠道信息
     * @return card中渠道信息
     */
    private List<Function> channelConvertFunctions(List<String> bindChannels) {
        List<Function> functions = Lists.newArrayList();
        if (CollectionUtils.isEmpty(bindChannels)) {
            return functions;
        }
        bindChannels.forEach(channel -> {
            if (AllCardChannelEnums.HB.name().equals(channel)) {
                functions.add(Function.BALANCE_TRANSFER);
            } else {
                try {
                    functions.add(Function.valueOf(channel));
                } catch (Exception e) {
                    log.warn("channelConvertFunctions 转换枚举异常:{}，如有需要，请重新构建", channel, e);
                }
            }
        });
        return functions;
    }

    /**
     * 转换card修改卡绑定手机号req
     *
     * @param cardMobileUpdateReq CardMobileUpdateReq-> UpdateCardMobileReq
     * @return UpdateCardMobileReq
     */
    private UpdateCardMobileReq convertUpdateCardMobileReq(CardMobileUpdateReq cardMobileUpdateReq) {
        UpdateCardMobileReq updateCardMobileReq = new UpdateCardMobileReq();
        updateCardMobileReq.setCardId(cardMobileUpdateReq.getCardId());
        updateCardMobileReq.setMobile(cardMobileUpdateReq.getMobile());
        return updateCardMobileReq;
    }


    /**
     * 将customercenter中的cardPutReq转换为card中的CardPutReq
     *
     * @param cardPutReq cc中设置卡信息的req
     * @return card系统中设置卡信息的req
     */
    private CardInfoForm convertCardInfoForm(CardPutReq cardPutReq) {
        CardInfoForm cardInfoForm = new CardInfoForm();
        cardInfoForm.setCreditLimit(cardPutReq.getCreditLimit());
        Action functionsAction = null;
        if (CardChangeTypeEnum.ADD_BIND_CHANNEL.equals(cardPutReq.getOperationType())) {
            functionsAction = Action.ADD;
        } else if (CardChangeTypeEnum.REMOVE_BIND_CHANNEL.equals(cardPutReq.getOperationType())) {
            functionsAction = Action.REMOVE;
        }
        cardInfoForm.setFunctionsAction(functionsAction);
        cardInfoForm.setRepaymentDay(cardPutReq.getRepaymentDay());
        cardInfoForm.setUid(cardPutReq.getUid());
        cardInfoForm.setPeCreateContract(true);
        List<Function> functions = convertFunctions(cardPutReq);
        cardInfoForm.setFunctions(functions);
        return cardInfoForm;
    }


    /**
     * 转换调用预绑卡中card系统feignclient的参数
     *
     * @param cardPutReq 客户中心绑卡参数参数
     * @return 调用card系统的绑卡参数
     */
    private PreBindCardForm convertPreBindCardParams(CardPutReq cardPutReq) {
        List<String> functions = Lists.newArrayList();
        if (cardPutReq.getBindChannel() != null) {
            if (AllCardChannelEnums.HB.name().equals(cardPutReq.getBindChannel())) {
                functions.add(AllCardChannelEnums.BALANCE_TRANSFER.name());
            } else {
                functions.add(cardPutReq.getBindChannel());
            }
        }
        return PreBindCardForm.builder()
                .uid(cardPutReq.getUid())
                .bind(true)
                .creditLimit(cardPutReq.getCreditLimit())
                .repaymentDay(cardPutReq.getRepaymentDay())
                .certificateType(1)
                .fromAppName(ParameterThreadLocal.getRequestChannel())
                .uname(cardPutReq.getName())
                .cardNo(cardPutReq.getCardNo())
                .mobile(cardPutReq.getMobile())
                .certificateNo(cardPutReq.getCertificateNo())
                .cardType(CardType.valueOf(cardPutReq.getCardType().name()))
                .functions(functions)
                .peCreateContract(true)
                .build();
    }

    /**
     * 转换调用正式绑卡card系统feignclient的参数
     *
     * @param cardPutReq 客户中心绑卡参数参数
     * @return 调用card系统的绑卡参数
     */
    private CardForm convertPutCardParams(CardPutReq cardPutReq) {
        List<Function> functions = convertFunctions(cardPutReq);
        CardForm cardForm = new CardForm();
        cardForm.setCertificateType(1);
        cardForm.setUid(cardPutReq.getUid());
        cardForm.setUname(cardPutReq.getName());
        cardForm.setCardNo(cardPutReq.getCardNo());
        cardForm.setMobile(cardPutReq.getMobile());
        cardForm.setCertificateNo(cardPutReq.getCertificateNo());
        cardForm.setFromAppName(ParameterThreadLocal.getRequestChannel());
        cardForm.setCardType(CardType.valueOf(cardPutReq.getCardType().name()));
        cardForm.setFunctions(functions);
        cardForm.setFunctionsAction(Action.ADD);
        cardForm.setRepaymentDay(cardPutReq.getRepaymentDay());
        cardForm.setCreditLimit(cardPutReq.getCreditLimit());
        cardForm.setPeCreateContract(true);
        return cardForm;
    }

    /**
     * 转换渠道信息
     *
     * @param cardPutReq cc中修改卡的req
     * @return card中的渠道
     */
    private List<Function> convertFunctions(CardPutReq cardPutReq) {
        List<Function> functions = Lists.newArrayList();
        if (cardPutReq.getBindChannel() != null) {
            if (AllCardChannelEnums.HB.name().equals(cardPutReq.getBindChannel())) {
                functions.add(Function.BALANCE_TRANSFER);
            } else {
                functions.add(Function.valueOf(cardPutReq.getBindChannel()));
            }
        }
        return functions;
    }


}
