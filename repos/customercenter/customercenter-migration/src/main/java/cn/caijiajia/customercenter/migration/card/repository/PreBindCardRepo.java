package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.PreBindCardMapper;
import cn.caijiajia.customercenter.migration.card.po.PreBindCard;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 5:36 PM
 */
@Repository
public class PreBindCardRepo extends BaseRepository<PreBindCard, PreBindCardMapper> {

    public List<PreBindCard> findMoveData(Long minId, Long maxId) {
        Condition<PreBindCard> condition = new Condition<>(PreBindCard.class);
        condition.and().andBetween(PreBindCard::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * by cardId查询卡信息
     *
     * @param cardId cardid
     * @return 预绑卡信息
     */
    public PreBindCard findCard(String cardId) {
        Condition<PreBindCard> condition = new Condition<>(PreBindCard.class);
        condition.and().andEqual(PreBindCard::getCardId, cardId);
        return this.baseMapper.findOne(condition);
    }
}
