package cn.caijiajia.channelcore.integration.http.feign.card;

import cn.caijiajia.card.common.req.UnbindAndDeleteCardReq;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * <pre>
 * 卡系统接口委托
 * </pre>
 * Created by wangtaotao on 2023/10/17.
 */
@Slf4j
@Component("ChannelCardDelegator")
public class CardNewDelegator {

    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private CardUserFeignClient cardUserFeignClient;

    /**
     * 解绑卡
     * 修数据专用,业务代码禁用
     *
     * @param channel
     * @param cardId
     */
    public void unbindAndDeleteCard(String channel, String cardId) {
        log.info("channel {} cardId {} start unbindAndDeleteCard", channel, cardId);
        UnbindAndDeleteCardReq req = new UnbindAndDeleteCardReq();
        req.setCardId(cardId);
        req.setFunction(channel);
        cardFeignClient.unbindAndDeleteCard(req);
    }

    @FlowNode(nodeId = FlowNodeConstants.ACCESS_CARD_AUTH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public UserCertificateHashResp getUserCertificateHashByMd5(String md5, String type){
        return cardUserFeignClient.getUserCertificateHashByMd5(md5,type);
    }

    /**
     * 获取用户实名信息
     * @param md5 md5
     * @param type type
     * @return UserRealInfo
     */
    public UserRealInfo getUserInfoByCertInfo(String md5, Integer type){
        return cardUserFeignClient.getUserInfoByCertInfo(md5,type);
    }

    /**
     * 获取用户实名信息
     * @param uid uid
     * @return UserRealInfo
     */
    public UserRealInfo getUserInfoByUid(String uid){
        return cardUserFeignClient.getUserInfoByUid(uid);
    }

    /**
     * 查询卡信息
     * @param cardId cardId
     * @return CardWrapper
     */
    public CardWrapper getCard(String cardId){
        return cardFeignClient.getCard(cardId);
    }

    /**
     * 根据卡号查询卡信息
     * @param cardNo cardNo
     * @param uid uid
     * @param withPre withPre
     * @return CardWrapper
     */
    public CardWrapper getCardByCardNo(String cardNo,String uid,Boolean withPre){
        return cardFeignClient.getCardByCardNo(cardNo,uid,withPre);
    }

}
