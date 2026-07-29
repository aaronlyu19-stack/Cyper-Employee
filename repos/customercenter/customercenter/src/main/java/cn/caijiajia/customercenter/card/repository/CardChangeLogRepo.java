package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.card.mapper.CardChangeLogMapper;
import cn.caijiajia.customercenter.card.po.CardChangeLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

/**
 * crd_change_log表数据操作
 *
 * @author 黄昊
 * @date 2024/4/29 2:42 PM
 */
@Repository
public class CardChangeLogRepo extends BaseRepository<CardChangeLog, CardChangeLogMapper> {

    /**
     * 插入卡变更日志
     *
     * @param cardChangeLog 卡变更日志实体对象
     */
    public void insertCardChangeLog(CardChangeLog cardChangeLog) {
        this.baseMapper.save(cardChangeLog);
    }

    /**
     * 根据用户ID和指定的操作类型查询操作成功的记录。
     *
     * @param uid                   用户的唯一标识符。
     * @param cardBindOrUnbindTypes 卡绑定或解绑类型的列表，用于查询对应的操作记录。
     * @return 返回一个卡操作记录列表
     */
    public List<CardChangeLog> getChangeLogByUidAndTypes(String uid, List<String> cardBindOrUnbindTypes) {
        Condition<CardChangeLog> condition = new Condition<>(CardChangeLog.class);
        condition.and().andEqual(CardChangeLog::getUid, uid)
                .andIn(CardChangeLog::getChangeType, cardBindOrUnbindTypes);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * cardNo+createdAt+changeType 查询操作记录
     *
     * @param cardNo        卡号
     * @param createdAt     操作时间
     * @param ccChangeTypes 操作类型
     * @return 操作记录
     */
    public List<CardChangeLog> getCardChangeLogs(String uid, String cardNo, Date createdAt, List<String> ccChangeTypes, List<String> changeChannels) {
        Condition<CardChangeLog> condition = new Condition<>(CardChangeLog.class);
        condition.and().andEqual(CardChangeLog::getCardNo, cardNo)
                .andEqual(CardChangeLog::getCreatedAt, createdAt)
                .andEqual(CardChangeLog::getUid, uid);
        if (CollectionUtils.isNotEmpty(ccChangeTypes)) {
            condition.and().andIn(CardChangeLog::getChangeType, ccChangeTypes);
        }
        if (CollectionUtils.isNotEmpty(changeChannels)) {
            condition.and().andIn(CardChangeLog::getChangeChannel, changeChannels);
        }
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * by uid 删除卡变更日志
     *
     * @param uid 需要删除操作记录的uid
     */
    public void deleteCardChangeLog(String uid) {
        Condition<CardChangeLog> condition = new Condition<>(CardChangeLog.class);
        condition.and().andEqual(CardChangeLog::getUid, uid);
        this.baseMapper.delete(condition);
    }
}
