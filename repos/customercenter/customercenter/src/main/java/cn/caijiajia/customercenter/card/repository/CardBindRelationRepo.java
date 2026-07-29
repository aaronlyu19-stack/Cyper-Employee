package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.base.req.card.DefaultCardQueryReq;
import cn.caijiajia.customercenter.card.mapper.CardBindRelationMapper;
import cn.caijiajia.customercenter.card.po.CardBindRelation;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * card_bind_relation相关操作
 *
 * @author 黄昊
 * @date 2024/5/9 9:46 AM
 */
@Repository
public class CardBindRelationRepo extends BaseRepository<CardBindRelation, CardBindRelationMapper> {


    /**
     * 查询用户在资方绑定的默认卡uid+assetBank+assetId+channel & defaultCard=true
     *
     * @param uid       用户id
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     * @return 资方默认卡
     */
    public CardBindRelation getAssetDefaultCard(String uid, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getAssetBank, assetBank)
                .andEqual(CardBindRelation::getAssetId, assetId)
                .andEqual(CardBindRelation::getBindChannel, channel)
                .andEqual(CardBindRelation::getDefaultCard, true);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 查询用户在资方绑定的卡uid+assetBank+assetId+channel
     *
     * @param uid       用户id
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     * @return 资方默认卡
     */
    public List<CardBindRelation> getCardBindRelations(String uid, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getAssetBank, assetBank)
                .andEqual(CardBindRelation::getAssetId, assetId)
                .andEqual(CardBindRelation::getBindChannel, channel);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 查询用户在资方绑定的卡 uid+cardId+assetBank+assetId+channel
     *
     * @param uid       用户id
     * @param cardId    cardId
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     * @return 资方默认卡
     */
    public CardBindRelation getCardBindRelation(String uid, String cardId, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getCardId, cardId)
                .andEqual(CardBindRelation::getAssetBank, assetBank)
                .andEqual(CardBindRelation::getAssetId, assetId)
                .andEqual(CardBindRelation::getBindChannel, channel);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 查询用户在资方绑定的卡关系列表 uid+cardId+assetBank+assetId+channel
     *
     * @param uid       用户id
     * @param cardId    cardId
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     * @return 资方默认卡
     */
    public List<CardBindRelation> getCardBindRelations(String uid, String cardId, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getCardId, cardId)
                .andEqual(CardBindRelation::getAssetBank, assetBank)
                .andEqual(CardBindRelation::getAssetId, assetId)
                .andEqual(CardBindRelation::getBindChannel, channel);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据请求参数获取默认卡卡绑定关系列表。
     * <p>
     * 本方法通过构建查询条件，根据用户ID（uid）以及可选的绑定渠道（bindChannel）、银行列表（assetBankList）
     * 查询结果包含满足所有条件的卡绑定关系列表。
     *
     * @param req 查询请求对象，包含必要的查询参数。
     * @return 卡绑定关系的列表。
     */
    public List<CardBindRelation> getCardBindRelations(DefaultCardQueryReq req) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, req.getUid())
                .andEqual(CardBindRelation::getBindChannel, req.getBindChannel());
        List<CardBindRelation> cardBindRelations = this.baseMapper.findAllByCondition(condition);

        // 根据资方过滤 assetBank与assetId存在关联关系，不能放在sql查询条件，需代码过滤
        if (CollectionUtils.isNotEmpty(req.getAssetBankList())) {
            return cardBindRelations.stream().filter(cardBindRelation -> assetBankFilter(req.getAssetBankList(), cardBindRelation)
            ).collect(Collectors.toList());
        }
        return cardBindRelations;
    }

    /**
     * 过滤资方绑定关系。
     * <p>
     * 此方法用于判断传入的资方绑定关系是否匹配请求中绑定关系
     *
     * @param assetBankList    需要过滤的资方信息
     * @param cardBindRelation 卡绑定关系，需要判断是否与请求中的资方信息匹配
     * @return true/false
     */
    private boolean assetBankFilter(List<DefaultCardQueryReq.AssetBank> assetBankList, CardBindRelation cardBindRelation) {
        return assetBankList.stream().anyMatch(assetBank ->
                (StringUtils.isNotBlank(assetBank.getAssetBank()) && StringUtils.isNotBlank(assetBank.getAssetId()) && assetBank.getAssetBank().equals(cardBindRelation.getAssetBank()) && assetBank.getAssetId().equals(cardBindRelation.getAssetId())) ||
                        (StringUtils.isNotBlank(assetBank.getAssetBank()) && StringUtils.isBlank(assetBank.getAssetId()) && assetBank.getAssetBank().equals(cardBindRelation.getAssetBank())));
    }

    /**
     * 根据uid查询资方绑定关系数据
     *
     * @param uid 用户id
     * @return 资方绑定关系列表
     */
    public List<CardBindRelation> getCardBindRelations(String uid) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据uid，assetBank，assetId，channel获取资方绑定关系数据
     *
     * @param uid       用户id
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     * @return 资方绑定关系列表
     */
    public List<CardBindRelation> getCardBindRelationsWithNull(String uid, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid).andEqual(CardBindRelation::getAssetBank, assetBank);
        if (StringUtils.isNotBlank(assetId)) {
            condition.and().andEqual(CardBindRelation::getAssetId, assetId);
        }
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CardBindRelation::getBindChannel, channel);
        }
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 获取预绑卡的绑定关系
     *
     * @param uid 用户id
     * @return 绑定关系
     */
    public List<CardBindRelation> getPreBindRelationsByUid(String uid) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid).andLike(CardBindRelation::getCardId, "PRE-%");
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 删除卡绑定关系
     *
     * @param uid       用户id
     * @param cardId    卡id
     * @param assetBank 资方bank
     * @param assetId   资方id
     * @param channel   渠道
     */
    public void deleteCardBindRelation(String uid, String cardId, String assetBank, String assetId, String channel) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getCardId, cardId)
                .andEqual(CardBindRelation::getAssetBank, assetBank)
                .andEqual(CardBindRelation::getAssetId, assetId)
                .andEqual(CardBindRelation::getBindChannel, channel);
        this.baseMapper.delete(condition);
    }

    /**
     * 查询资方默认卡绑定关系
     *
     * @param uid              用户id
     * @param bindChannel      绑定渠道
     * @param assetBankList    资方信息
     * @param availableCardIds 卡id列表
     * @return 资方默认卡绑定关系
     */
    public List<CardBindRelation> getCardBindRelations(String uid, String bindChannel, List<DefaultCardQueryReq.AssetBank> assetBankList, List<String> availableCardIds) {
        if (CollectionUtils.isEmpty(assetBankList)) {
            return new ArrayList<>();
        }
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getBindChannel, bindChannel)
                .andIn(CardBindRelation::getCardId, availableCardIds)
                .andEqual(CardBindRelation::getDefaultCard, true);
        List<CardBindRelation> cardBindRelations = this.baseMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(cardBindRelations)) {
            return new ArrayList<>();
        }

        // 根据资方过滤 assetBank与assetId存在关联关系，不能放在sql查询条件，需代码过滤
        return cardBindRelations.stream().filter(cardBindRelation -> assetBankFilter(assetBankList, cardBindRelation)).collect(Collectors.toList());
    }

    /**
     * 根据条件查询资方绑定关系
     *
     * @param uid              用户id
     * @param bindChannel      绑定渠道
     * @param assetBank        资方bank
     * @param assetId          资方id
     * @param availableCardIds 需要查询的cardid
     * @return 资方绑定关系
     */
    public List<CardBindRelation> getCardBindRelations(String uid, String bindChannel, String assetBank, String assetId, List<String> availableCardIds) {
        Condition<CardBindRelation> condition = new Condition<>(CardBindRelation.class);
        condition.and().andEqual(CardBindRelation::getUid, uid)
                .andEqual(CardBindRelation::getBindChannel, bindChannel)
                .andIn(CardBindRelation::getCardId, availableCardIds);
        if (StringUtils.isNotBlank(assetBank)) {
            condition.and().andEqual(CardBindRelation::getAssetBank, assetBank);
        }
        if (StringUtils.isNotBlank(assetId)) {
            condition.and().andEqual(CardBindRelation::getAssetId, assetId);
        }
        return this.baseMapper.findAllByCondition(condition);
    }
}
