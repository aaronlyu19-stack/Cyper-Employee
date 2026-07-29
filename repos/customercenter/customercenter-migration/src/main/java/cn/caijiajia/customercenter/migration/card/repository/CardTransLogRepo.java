package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.CardTransLogMapper;
import cn.caijiajia.customercenter.migration.card.po.CardTransLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 5:35 PM
 */
@Repository
public class CardTransLogRepo extends BaseRepository<CardTransLog, CardTransLogMapper> {

    public CardTransLog getCardTransLog(String cardNo, String uid, String channel, String type) {
        Condition<CardTransLog> condition = new Condition<>(CardTransLog.class);
        condition.and().andEqual(CardTransLog::getCardNo, cardNo)
                .andEqual(CardTransLog::getUid, uid)
                .andEqual(CardTransLog::getTransDetails, channel)
                .andEqual(CardTransLog::getTransType, type);
        Hints<CardTransLog> hints = new Hints<CardTransLog>().addSort("created_at", Direction.DESC);
        List<CardTransLog> cardTransLogs = this.baseMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(cardTransLogs)) {
            return null;
        }
        return cardTransLogs.get(0);
    }

    public List<CardTransLog> findMoveData(Long minId, Long maxId) {
        Condition<CardTransLog> condition = new Condition<>(CardTransLog.class);
        condition.and().andBetween(CardTransLog::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * 查询原card系统卡操作记录by uid
     *
     * @param uid 用户id
     * @return 卡操作记录
     */
    public List<CardTransLog> getCardTransLogsWithUid(String uid) {
        Condition<CardTransLog> condition = new Condition<>(CardTransLog.class);
        condition.and().andEqual(CardTransLog::getUid, uid);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * @param uid       用户id
     * @param cardNo    卡号
     * @param createdAt 创建时间
     * @param transType 操作类型
     * @return 操作记录
     */
    public List<CardTransLog> getCardTransLogs(String uid, String cardNo, Date createdAt, String transType,String transDetails) {
        Condition<CardTransLog> condition = new Condition<>(CardTransLog.class);
        condition.and().andEqual(CardTransLog::getUid, uid).andEqual(CardTransLog::getCardNo, cardNo).andEqual(CardTransLog::getTransType, transType).andEqual(CardTransLog::getCreatedAt, createdAt);
        if(StringUtils.isNotBlank(transDetails)){
            condition.and().andEqual(CardTransLog::getTransDetails, transDetails);
        }
        return this.baseMapper.findAllByCondition(condition);
    }
}
