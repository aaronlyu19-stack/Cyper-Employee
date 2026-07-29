package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lizhenjie
 * @desc card feign 调用
 * @date 2019-10-15 16:17
 */
@Service
public class CardClient {

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CardUserFeignClient cardUserFeignClient;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    /**
     * 根据卡ID获取卡信息
     * @param cardId 卡ID
     * @return CardWrapper 卡信息
     */
    public CardWrapper getCardByCardId(String uid,String cardId) {
        if(checkGrayUid(uid)){
            return customerCardFeignClientProxy.getCardByCardId(uid,cardId);
        }
        return cardFeignClient.getCard(cardId);
    }

    /**
     * 根据uid获取用户信息
     * @param uid 用户ID
     * @return UserRealInfo 用户信息
     */
    public UserRealInfo getUserRealInfo(String uid) {
        if(checkGrayUid(uid)){
            return customerFeignClientProxy.getUserRealInfoByUid(uid);
        }
        return cardUserFeignClient.getUserInfoByUid(uid);
    }

    /**
     * 根据卡ID获取卡信息
     * @param cardNo 卡号
     * @return CardWrapper 卡信息
     */
    public CardWrapper getCardByCardNo(String uid,String cardNo) {
        if(checkGrayUid(uid)){
            return customerCardFeignClientProxy.getCardByCardNo(cardNo,uid,null,null);
        }
        return cardFeignClient.getCardByCardNo(cardNo, null, null);
    }


    /**
     * 根据uid获取卡信息
     */
    public List<CardVo> getCardListByUid(String uid, String channel) {
        CardsWrapper cardsWrapper;
        if(checkGrayUid(uid)){
            cardsWrapper = customerCardFeignClientProxy.getCards(uid,StringUtils.isBlank(channel) ? null : new Function[]{Function.valueOf(channel)}, new CardType[]{CardType.DEBIT},null,null);
        } else {
            cardsWrapper = cardFeignClient.getCards(uid, StringUtils.isBlank(channel) ? null : new Function[]{Function.valueOf(channel)}, new CardType[]{CardType.DEBIT},null,null);
        }
        if(cardsWrapper != null && CollectionUtils.isNotEmpty(cardsWrapper.getCards())){
            return cardsWrapper.getCards().stream().filter(item -> item.getCreatedAt() != null).sorted(Comparator.comparing(CardVo::getCreatedAt,Comparator.reverseOrder())).collect(Collectors.toList());
        }
        return Lists.newArrayList();
    }


    /**
     * 校验是否灰度走客户中心
     * @param uid 用户标识
     * @return 是否走客户中心
     */
    private boolean checkGrayUid(String uid){
        Map<String, List<String>> grayCustomercenterUidConfigMap = grayApiConfigs.getGrayCustomercenterUidConfigMap();
        if(MapUtils.isEmpty(grayCustomercenterUidConfigMap)){
            return false;
        }

        List<String> uidList = grayCustomercenterUidConfigMap.get(CommonConst.CARD);
        if(CollectionUtils.isEmpty(uidList)){
            return false;
        }
        return uidList.stream().anyMatch(uid::startsWith);
    }
}
