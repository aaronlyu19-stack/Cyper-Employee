package cn.caijiajia.accountingoperation.service.impl.querycard;

import cn.caijiajia.accountingoperation.bo.AssetChannelMappingBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.PersonasFeignClientProxy;
import cn.caijiajia.accountingoperation.service.ADFunctions;
import cn.caijiajia.accountingoperation.service.querycard.AoCardQueryHBCardService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 查询还呗卡信息服务实现类
 * <p>
 * 提供查询用户还呗储蓄卡的功能，包括从卡系统获取卡信息、过滤本人卡等
 *
 * @author GengZhuozhuo
 * @since 2019-04-23
 */
@Service
@Slf4j
public class AoCardQueryHBCardServiceImpl implements AoCardQueryHBCardService {

    @Autowired
    private PersonasFeignClientProxy personasFeignClientProxy;

    @Autowired
    private CardProxy cardProxy;

    @Autowired
    private ADFunctions adFunctions;

    /**
     * 获取用户所有还呗借记卡
     * <p>
     * 查询用户在卡系统中绑定的还呗储蓄卡，并过滤出本人的借记卡
     *
     * @param uid 用户ID
     * @param channel 渠道代码
     * @return 用户的还呗借记卡列表，如果uid为空则返回null
     */
    @Override
    public List<QueryCardOut> getAllDebitCards(String uid, String channel) {

        if (StringUtils.isBlank(uid)) {
            log.debug("uid is blank");
            return null;
        }

        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder()
                .uid(uid)
                .build();

        List<UserApplyInfoResp> userApplyInfoResps = personasFeignClientProxy.getUserApplyInfo(userApplyInfoReq);

        if (CollectionUtils.isEmpty(userApplyInfoResps)) {
            throw new CjjClientException(5001, String.format(Constants.Error.Client.INVALID_USER_INFO, uid));
        }

        ArrayList<QueryCardOut> debitCards = Lists.newArrayList();
        UserApplyInfoResp userApplyInfoResp = userApplyInfoResps.get(0);
        // 查询卡系统数据
        List<CardBriefsResp.CardBrief> customerCardsFromCard = getCustomerCardsFromCard(uid, channel);
        log.debug("query card system data, cardCount={}", customerCardsFromCard.size());
        // 过滤用户还呗储蓄卡
        getHBCard(userApplyInfoResp, customerCardsFromCard, debitCards);
        log.debug("filter hb debit cards, resultCount={}", debitCards.size());
        return debitCards;
    }

    /**
     * 从卡系统查询用户已绑定的还呗储蓄卡和信用卡
     * <p>
     * 根据渠道过滤出对应功能的卡片，无卡时返回空列表
     *
     * @param uid 用户ID
     * @param channel 渠道代码
     * @return 用户的还呗卡列表，无卡时返回空列表
     */
    private List<CardBriefsResp.CardBrief> getCustomerCardsFromCard(String uid, String channel) {
        log.debug("query customer cards, uid={}, channel={}", uid, channel);
        CardBriefsResp cardBriefsResp = cardProxy.getCardBriefs(uid);
        if (cardBriefsResp == null) {
            return Collections.emptyList();
        }

        // 过滤只要还呗卡
        return cardBriefsResp.getCardBriefs().stream().filter(cardBrief -> {
            if (!CollectionUtils.isEmpty(cardBrief.getFunctions())) {
                // 特殊处理的渠道
                AssetChannelMappingBo assetChannelMappingBo = adFunctions.convertChannel(channel);
                boolean assetChannelNotNull = !Objects.isNull(assetChannelMappingBo);
                if (assetChannelNotNull) {
                    return cardBrief.getFunctions().contains(Function.valueOf(assetChannelMappingBo.getFunction()));
                } else {
                    return cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER);
                }
            }
            return false;
        }).collect(Collectors.toList());

    }

    /**
     * 过滤用户还呗储蓄卡
     * <p>
     * 从卡列表中筛选出本人的借记卡，并添加到输出列表中
     *
     * @param userApplyInfoResp 用户申请信息
     * @param cardBriefs 卡信息列表
     * @param debitCards 输出的借记卡列表
     */
    private static void getHBCard(UserApplyInfoResp userApplyInfoResp, List<CardBriefsResp.CardBrief> cardBriefs, List<QueryCardOut> debitCards) {
        log.debug("过滤用户自己还呗储蓄-借记卡, userApplyInfoResp = {}, cardBriefs = {}", JSON.toJSONString(userApplyInfoResp), JSON.toJSONString(cardBriefs));
        if (CollectionUtils.isEmpty(cardBriefs)) {
            return;
        }

        for (CardBriefsResp.CardBrief cardBrief : cardBriefs) {
            // 借记卡
            if (CardType.DEBIT == cardBrief.getCardType()) {
                // 本人卡
                if (isAvailable(userApplyInfoResp, cardBrief)) {
                    QueryCardOut cardOut = QueryCardOut.builder()
                            .bankCode(cardBrief.getUnipayBankCode())
                            .bankName(cardBrief.getBankName())
                            .cardId(cardBrief.getCardId())
                            .shortCardNo(cardBrief.getCardNo().substring(cardBrief.getCardNo().length() - 4))
                            .cardNo(cardBrief.getCardNo())
                            .isDefault(false)
                            .build();
                    debitCards.add(cardOut);
                }
            }
        }
    }

    /**
     * 过滤非本人卡
     * <p>
     * 通过比对身份证号判断是否为本人卡
     *
     * @param customerInfo 用户信息
     * @param cardBrief 卡信息
     * @return true-本人卡，false-非本人卡
     */
    private static boolean isAvailable(UserApplyInfoResp customerInfo, CardBriefsResp.CardBrief cardBrief) {

        return customerInfo.getIdentificationNo().equals(cardBrief.getCertificateNo());
    }

}
