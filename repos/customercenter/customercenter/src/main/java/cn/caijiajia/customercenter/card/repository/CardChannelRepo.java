package cn.caijiajia.customercenter.card.repository;


import cn.caijiajia.customercenter.card.mapper.CardChannelMapper;
import cn.caijiajia.customercenter.card.po.CardChannel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/12 10:01 AM
 */
@Repository
public class CardChannelRepo extends BaseRepository<CardChannel, CardChannelMapper> {

    /**
     * 根据卡ID和绑定渠道查询绑定信息（可能包含解绑）
     * <p>
     * 本方法通过构建查询条件，精确匹配卡ID和绑定渠道ID，从而从数据库中检索对应的卡渠道信息。
     * 这种查询方式确保了返回结果的准确性，避免了不必要的数据检索和处理。
     *
     * @param cardId      卡的唯一标识ID，用于匹配卡渠道信息中的卡ID。
     * @param bindChannel 绑定渠道
     * @return 渠道绑定信息
     */
    public CardChannel getCardChannel(String cardId, String bindChannel) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andEqual(CardChannel::getBindChannel, bindChannel);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据卡号+channel获取渠道列表
     *
     * @param cardId      cardid
     * @param bindChannel 绑定渠道
     * @return 渠道列表
     */
    public List<CardChannel> getCardChannelsByCardId(String cardId, String bindChannel) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andEqual(CardChannel::getBindChannel, bindChannel);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡ID和绑定渠道查询未解绑的渠道信息
     * <p>
     * 本方法通过构建查询条件，精确匹配卡ID和绑定渠道ID，从而从数据库中检索对应的卡渠道信息。
     * 这种查询方式确保了返回结果的准确性，避免了不必要的数据检索和处理。
     *
     * @param cardId      卡的唯一标识ID，用于匹配卡渠道信息中的卡ID。
     * @param bindChannel 绑定渠道
     * @return 渠道绑定信息
     */
    public CardChannel getCardChannelWithValid(String cardId, String bindChannel) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andEqual(CardChannel::getBindChannel, bindChannel)
                .andEqual(CardChannel::getValid, true);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据用户ID和绑定渠道获取有效的卡渠道信息列表。
     *
     * @param uid         用户唯一标识
     * @param bindChannel 绑定渠道
     * @return 卡渠道信息列表
     */
    public List<CardChannel> getCardChannels(String uid, String bindChannel) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getUid, uid)
                .andEqual(CardChannel::getBindChannel, bindChannel)
                .andEqual(CardChannel::getValid, true);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡片ID获取有效的绑定关系列表。
     *
     * @param cardId 卡片的唯一标识符，用于查询与其绑定的关系。
     * @return 返回一个包含所有符合条件的绑定关系的列表
     */
    public List<CardChannel> getCardChannels(String cardId) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andEqual(CardChannel::getValid, true);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡片ID+绑定渠道获取有效的绑定关系列表。
     *
     * @param cardId       卡片的唯一标识符，用于查询与其绑定的关系
     * @param bindChannels 绑定渠道
     * @return 返回一个包含所有符合条件的绑定关系的列表
     */
    public List<CardChannel> getCardChannelsWithChannelList(String cardId, List<String> bindChannels) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andIn(CardChannel::getBindChannel, bindChannels)
                .andEqual(CardChannel::getValid, true);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡片ID获取有效的绑定关系列表。
     *
     * @param cardId 卡片的唯一标识符，用于查询与其绑定的关系。
     * @return 返回一个包含所有符合条件的绑定关系的列表
     */
    public List<CardChannel> getCardChannelsWithAllStatus(String cardId) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId);
        return this.baseMapper.findAllByCondition(condition);
    }


    /**
     * 根据卡ID,uid,绑定渠道 查询绑定信息。
     * <p>
     * 本方法通过构建查询条件，精确匹配卡ID和绑定渠道ID，从而从数据库中检索对应的卡渠道信息。
     * 这种查询方式确保了返回结果的准确性，避免了不必要的数据检索和处理。
     *
     * @param cardId      卡的唯一标识ID，用于匹配卡渠道信息中的卡ID。
     * @param bindChannel 绑定渠道
     * @param uid         用户id
     * @return 渠道绑定信息
     */
    public List<CardChannel> getCardChannels(String bindChannel, String cardId, String uid) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId)
                .andEqual(CardChannel::getBindChannel, bindChannel)
                .andEqual(CardChannel::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * by cardId删除绑定渠道关系
     *
     * @param cardId 需要删除的卡的cardid
     */
    public void deleteByCardId(String cardId) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId);
        this.baseMapper.delete(condition);
    }


    /**
     * 根据uid,channel查询绑定渠道信息
     *
     * @param uid     用户id
     * @param channel 绑定渠道
     */
    public List<CardChannel> getCards(String uid, String channel) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getUid, uid).andEqual(CardChannel::getBindChannel, channel);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据uid查询绑定渠道信息
     *
     * @param uid 用户id
     */
    public List<CardChannel> getCards(String uid) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据cardId删除绑定渠道关系
     *
     * @param cardId 需要删除的卡的cardid
     */
    public void deleteByCardid(String cardId) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getCardId, cardId);
        this.baseMapper.delete(condition);
    }

    /**
     * 根据uid获取预绑卡渠道
     *
     * @param uid 用户id
     * @return 渠道信息
     */
    public List<CardChannel> getPreCardChannels(String uid) {
        Condition<CardChannel> condition = new Condition<>(CardChannel.class);
        condition.and().andEqual(CardChannel::getUid, uid).andLike(CardChannel::getCardId, "PRE-%");
        return this.baseMapper.findAllByCondition(condition);
    }
}

