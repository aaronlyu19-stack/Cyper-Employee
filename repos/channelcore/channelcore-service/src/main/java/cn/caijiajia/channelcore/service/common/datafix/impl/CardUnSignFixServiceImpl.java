package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse.CardResponse;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.card.CardNewDelegator;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 修复api绑卡流程问题导致的绑卡未签约完成但卡系统已绑定问题
 * 1. 从dp读取需要修复的uid和cardId
 * 2. 判断api未签约,并且在卡系统绑定
 * 3. 检查在贷订单数据校验是否可解绑
 * 4. 调用卡系统解绑接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
@Slf4j
@Service
public class CardUnSignFixServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private CardNewDelegator cardNewDelegator;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Override
    public String fixType() {
        return "FIX_CARD_UN_SIGN";
    }

    @Override
    public void fixByJob(String externalData) {
        final String uid = JSON.parseObject(externalData).getString("uid");
        final String cardId = JSON.parseObject(externalData).getString("cardId");
        this.doFix(uid, cardId);
    }

    @Override
    public void fixByDp(String externalData) {
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, dataLineMap -> {
            final String uid = dataLineMap.get("uid");
            final String cardId = dataLineMap.get("card_id");
            this.doFix(uid, cardId);
        }));
    }

    /**
     * 执行绑卡修复
     *
     * @param uid
     * @param cardId
     */
    private void doFix(String uid, String cardId) {
        try {
            log.info("uid {} and cardId {}} start fix card unSign", uid, cardId);
            // 加载指定的用户卡信息
            final QueryCardResponse userCards = cardBasicService.getUserCards(uid);
            if (userCards == null || CollectionUtils.isEmpty(userCards.getBankCardList())) {
                log.warn("uid {} bind_card not found ignore", uid);
                return;
            }
            final List<CardResponse> cardResponseList = userCards.getBankCardList().stream()
                    .filter(cardResponse -> cardResponse.getCardId().equals(cardId)).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(cardResponseList)) {
                log.warn("cardId {} bind_card not found ignore", cardId);
                return;
            }
            // 根据cardId + channel分组,筛选出在api没有任何一条签约成功记录的卡数据
            List<CardResponse> cardUnSigns = Lists.newArrayList();
            final Map<String, List<CardResponse>> cardResponseMap = cardResponseList.stream()
                    .collect(Collectors.groupingBy(cardResponse -> Joiner.on("_").join(cardResponse.getCardId(), cardResponse.getChannel())));
            for (Map.Entry<String, List<CardResponse>> entry : cardResponseMap.entrySet()) {
                final boolean signStatus = entry.getValue().stream().anyMatch(cardResponse -> cardResponse.getSignStatus() > 0);
                if (!Boolean.TRUE.equals(signStatus)) {
                    cardUnSigns.add(entry.getValue().get(0));
                }
            }
            if (CollectionUtils.isEmpty(cardUnSigns)) {
                log.warn("cardId {} bind_card has sign ignore", cardId);
                return;
            }
            // 查询卡系统,检查卡系统是否已绑定
            final CardWrapper cardWrapper = customerCenterGrayService.getCardByCardId(null,uid,cardId);
            if (cardWrapper == null || cardWrapper.getCard() == null) {
                log.warn("uid {} card not found ignore", uid);
                return;
            }
            final List<Function> functions = cardWrapper.getCard().getFunctions();
            if (CollectionUtils.isEmpty(functions)) {
                log.warn("cardId {} card not sign ignore", cardId);
                return;
            }
            // 筛选出api未签约但卡系统已绑定卡
            final List<String> functionNames = functions.stream().map(Function::name).distinct().collect(Collectors.toList());
            final List<CardResponse> needFixCards = cardUnSigns.stream()
                    .filter(cardResponse -> functionNames.contains(cardResponse.getChannel()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(needFixCards)) {
                log.warn("cardId {} channel and card unanimous ignore", cardId);
                return;
            }
            // 检查用户是否还有在贷api订单判断是否支持解绑
            final List<LendOrder> lendOrders = lendOrderWrapMapper.queryLendingOrdersByUid(uid);
            final List<CardResponse> fixCards = needFixCards.stream()
                    .filter(cardResponse -> this.checkUserLending(uid, cardResponse, lendOrders, userCards)).collect(Collectors.toList());
            // 执行解绑操作
            if (!CollectionUtils.isEmpty(fixCards)) {
                fixCards.forEach(cardResponse -> cardNewDelegator.unbindAndDeleteCard(cardResponse.getChannel(), cardResponse.getCardId()));
            }
        } catch (Exception e) {
            log.error(String.format("uid %s and cardId %s doFix error", uid, cardId), e);
        }
    }

    /**
     * 检查用户是否还有在贷api订单判断是否支持解绑
     *
     * @param uid
     * @param cardResponse
     * @param lendOrders
     * @param userCards
     * @return
     */
    private boolean checkUserLending(String uid, CardResponse cardResponse, List<LendOrder> lendOrders, QueryCardResponse userCards) {
        // 没有放款成功订单,可直接解绑
        if (CollectionUtils.isEmpty(lendOrders)) {
            return true;
        }
        // 筛选出渠道对应的未结清订单
        final String channel = cardResponse.getChannel();
        final String cardId = cardResponse.getCardId();
        final List<LendOrder> channelLendUnSettleOrders = lendOrders.stream()
                .filter(lendOrder -> lendOrder.getChannel().equals(channel))
                .filter(lendOrder -> LendOrderStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus()))
                .collect(Collectors.toList());
        // 当前渠道没有放款成功在贷订单,可直接解绑
        if (CollectionUtils.isEmpty(channelLendUnSettleOrders)) {
            return true;
        }
        // 当存在渠道放款成功的在贷订单,但同时该渠道有其他签约成功的卡时也可以解绑
        final boolean existOtherSignCard = userCards.getBankCardList().stream()
                .anyMatch(cardResponse1 -> cardResponse1.getChannel().equals(channel) && cardResponse1.getSignStatus() > 0);
        if (!existOtherSignCard) {
            log.warn("cardId {} card has lending order ignore", cardId);
        }
        return existOtherSignCard;
    }
}
