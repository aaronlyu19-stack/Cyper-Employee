package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.card.mapper.CardBusinessMapper;
import cn.caijiajia.customercenter.card.po.CardBusiness;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/12 10:01 AM
 */
@Repository
public class CardBusinessRepo extends BaseRepository<CardBusiness, CardBusinessMapper> {

    /**
     * 根据用户ID、绑定渠道和业务类型 获取业务（借现金/还享花）默认卡列表
     *
     * @param uid          用户唯一标识。用于限定查询结果所属的用户。
     * @param bindChannel  绑定渠道标识。用于限定查询结果所属的绑定渠道。
     * @param busiTypeList 业务类型列表。用于限定查询结果所属的业务类型，查询结果将包含列表中的所有业务类型。
     * @return 返回符合条件的卡业务信息列表。列表中的每个元素代表一个满足条件的卡业务。
     */
    public List<CardBusiness> getCardBusinessList(String uid, String bindChannel, List<String> busiTypeList) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andIn(CardBusiness::getBusinessType, busiTypeList);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据用户ID、绑定渠道和业务类型 获取业务（借现金/还享花）默认卡 defaultCard=true
     *
     * @param uid         用户唯一标识
     * @param bindChannel 绑定渠道
     * @param busiType    业务类型列表
     * @return 返回符合条件的卡业务信息
     */
    public CardBusiness getCardBusiness(String uid, String bindChannel, String busiType) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andEqual(CardBusiness::getBusinessType, busiType);
        condition.and().andEqual(CardBusiness::getDefaultCard, true);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据用户ID、绑定渠道和业务类型 获取业务（借现金/还享花）绑定卡列表
     *
     * @param uid         用户唯一标识
     * @param bindChannel 绑定渠道
     * @param busiType    业务类型列表
     * @return 返回符合条件的卡业务信息列表
     */
    public List<CardBusiness> getCardBusinessList(String uid, String bindChannel, String busiType) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andEqual(CardBusiness::getBusinessType, busiType);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据用户ID、绑定渠道和业务类型 获取业务（借现金/还享花）默认卡 defaultCard=true
     *
     * @param uid         用户唯一标识
     * @param bindChannel 绑定渠道
     * @param busiType    业务类型列表
     * @param cardId      cardId
     * @return 返回符合条件的卡业务信息
     */
    public CardBusiness getCardBusiness(String uid, String cardId, String busiType, String bindChannel) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andEqual(CardBusiness::getCardId, cardId);
        if (StringUtils.isNotBlank(busiType)) {
            condition.and().andEqual(CardBusiness::getBusinessType, busiType);
        }
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据用户ID、绑定渠道和业务类型 获取业务（借现金/还享花）默认卡 defaultCard=true
     *
     * @param uid         用户唯一标识
     * @param bindChannel 绑定渠道
     * @param busiType    业务类型列表
     * @param cardId      cardId
     * @return 返回符合条件的卡业务信息
     */
    public CardBusiness getCardBusinessWithAll(String uid, String cardId, String busiType, String bindChannel) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andEqual(CardBusiness::getCardId, cardId)
                .andEqual(CardBusiness::getBusinessType, busiType);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据uid查询所有业务绑定关系
     *
     * @param uid 用户id
     * @return uid对应所有业务绑定关系
     */
    public List<CardBusiness> getCardBusinessList(String uid) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid);
        return this.findAllByCondition(condition);
    }


    /**
     * 根据uid，channel，businessType 查询所有业务绑定关系，channel可为null
     *
     * @param uid          用户id
     * @param channel      绑定渠道
     * @param businessType 业务类型
     * @return 业务绑定关系列表
     */
    public List<CardBusiness> getCardBusinessListWithNull(String uid, String channel, String businessType) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid).andEqual(CardBusiness::getBusinessType, businessType);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CardBusiness::getBindChannel, channel);
        }
        return this.findAllByCondition(condition);
    }

    /**
     * 根据cardId，channel，businessType 查询所有业务绑定关系
     *
     * @param cardId       卡id
     * @param channel      渠道
     * @param businessType 业务类型
     * @return 业务绑定关系列表
     */
    public List<CardBusiness> getCardBusinessListCardId(String cardId, String channel, String businessType) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getCardId, cardId).andEqual(CardBusiness::getBindChannel, channel).andEqual(CardBusiness::getBusinessType, businessType);
        return this.findAllByCondition(condition);
    }

    /**
     * 获取处于预绑卡cardid的业务绑定关系
     *
     * @param uid 用户id
     * @return 业务绑定关系
     */
    public List<CardBusiness> getPreCardBusinessByUid(String uid) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid).andLike(CardBusiness::getCardId, "PRE-%");
        return this.findAllByCondition(condition);
    }

    /**
     * 删除卡绑定业务关系
     *
     * @param uid          用户id
     * @param cardId       卡id
     * @param businessType 业务类型
     * @param channel      渠道
     */
    public void deleteCardBusiness(String uid, String cardId, String businessType, String channel) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getCardId, cardId)
                .andEqual(CardBusiness::getBusinessType, businessType)
                .andEqual(CardBusiness::getBindChannel, channel);
        this.baseMapper.delete(condition);
    }

    /**
     * 获取业务绑定默认卡
     *
     * @param uid              用户id
     * @param bindChannel      绑定渠道
     * @param availableCardIds 需要查询的cardids
     * @param busiTypeList     业务类型列表
     * @return 业务绑定默认卡
     */
    public List<CardBusiness> getCardBusinessList(String uid, String bindChannel, List<String> availableCardIds, List<String> busiTypeList) {
        Condition<CardBusiness> condition = new Condition<>(CardBusiness.class);
        condition.and().andEqual(CardBusiness::getUid, uid)
                .andEqual(CardBusiness::getBindChannel, bindChannel)
                .andIn(CardBusiness::getBusinessType, busiTypeList)
                .andEqual(CardBusiness::getDefaultCard, true)
                .andIn(CardBusiness::getCardId, availableCardIds);
        return this.baseMapper.findAllByCondition(condition);
    }
}
