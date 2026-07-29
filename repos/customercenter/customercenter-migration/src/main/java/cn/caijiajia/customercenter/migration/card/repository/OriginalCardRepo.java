package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.OriginalCardMapper;
import cn.caijiajia.customercenter.migration.card.po.OriginalCard;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 5:21 PM
 */
@Repository
public class OriginalCardRepo extends BaseRepository<OriginalCard, OriginalCardMapper> {

    /**
     * 根据id区间获取要迁移的卡数据
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return 要迁移的卡数据
     */
    public List<OriginalCard> findMoveData(Long minId, Long maxId) {
        Condition<OriginalCard> condition = new Condition<>(OriginalCard.class);
        condition.and().andBetween(OriginalCard::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 根据卡号和用户ID查找原始卡片信息。
     * <p>
     * 本方法通过构建查询条件，精确匹配卡号和用户ID，从而从数据库中检索对应的原始卡片对象。
     * 这种查询方式确保了数据检索的准确性，避免了不必要的数据检索和处理，提高了系统的查询效率。
     *
     * @param cardNo 卡号，用于唯一标识一张卡片。
     * @param uid    用户ID，用于标识卡片所属的用户。
     * @return 返回匹配的原始卡片对象，如果找不到匹配的卡片，则返回null。
     */
    public OriginalCard findCard(String cardNo, String uid) {
        Condition<OriginalCard> condition = new Condition<>(OriginalCard.class);
        condition.and().andEqual(OriginalCard::getCardNo, cardNo).andEqual(OriginalCard::getUid, uid);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据卡ID查找原始卡牌信息。
     * <p>
     * 本方法通过构建查询条件，指定卡ID等于传入的cardId，来查询数据库中是否存在对应的卡信息。
     * 如果存在，则返回该卡牌的详细信息；如果不存在，则返回null。
     *
     * @param cardId 要查询的卡的唯一标识ID。
     * @return 返回匹配的原始卡牌对象，如果找不到则返回null。
     */
    public OriginalCard findCard(String cardId) {
        Condition<OriginalCard> condition = new Condition<>(OriginalCard.class);
        condition.and().andEqual(OriginalCard::getCardId, cardId);
        return this.baseMapper.findOne(condition);
    }
}
