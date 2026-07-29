package cn.caijiajia.customercenter.card.repository;

import cn.caijiajia.customercenter.card.mapper.CardBackupMapper;
import cn.caijiajia.customercenter.card.po.CardBackup;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * card_close_backup_info 表操作
 *
 * @author 黄昊
 * @date 2024/4/29 2:43 PM
 */
@Repository
public class CardBackupRepo extends BaseRepository<CardBackup, CardBackupMapper> {

    /**
     * 根据卡号、用户ID和客户号查询注销卡信息。
     *
     * @param cardNo     卡号，用于查询的必要条件。
     * @param uid        用户ID，可选查询条件，如果提供将添加到查询条件中。
     * @param customerNo 客户号，可选查询条件，如果提供将添加到查询条件中。
     * @return 如果查询到符合条件注销卡信息，则返回第一项信息；如果没有查询到任何信息，则返回null。
     */
    public List<CardBackup> getCard(String cardNo, String uid, String customerNo) {

        // 创建查询条件，初始条件为卡号匹配
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getCardNo, cardNo);

        // 如果提供了用户ID，则添加用户ID作为查询条件
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(CardBackup::getUid, uid);
        }

        // 如果提供了客户号，则添加客户号作为查询条件
        if (StringUtils.isNotBlank(customerNo)) {
            condition.and().andEqual(CardBackup::getCustomerNo, customerNo);
        }
        Hints<CardBackup> hints = new Hints<>();
        hints.addSort(CardBackup::getClosedAt, Direction.DESC);
        return this.baseMapper.findAllByConditionHints(condition, hints);

    }

    /**
     * 根据卡号获取注销的实名卡信息
     *
     * @param cardNo 卡号
     * @return 注销的实名卡信息
     */
    public List<CardBackup> getCard(String cardNo) {
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getCardNo, cardNo)
                .andIsNotNull(CardBackup::getCustomerNo)
                .andNotEqual(CardBackup::getCustomerNo, "");

        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * cardId+closedAt 查询注销卡列表
     *
     * @param cardId 注销卡的cardID
     * @return 注销卡列表
     */
    public List<CardBackup> getCardWithCardId(String cardId) {
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getCardId, cardId);
        return this.baseMapper.findAllByCondition(condition);
    }

    /**
     * by cardid查询注销卡信息
     *
     * @param cardId 查询的cardid
     * @return 注销卡信息
     */
    public CardBackup findByCardId(String cardId) {
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getCardId, cardId);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据cardid删除注销卡信息
     *
     * @param dataPk cardid
     */
    public void deleteByCardId(String dataPk) {
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getCardId, dataPk);
        this.baseMapper.delete(condition);
    }

    /**
     * 根据uid+cardNo 查询注销实名卡
     *
     * @param uid    用户id
     * @param cardNo 卡号
     * @return 注销实名卡
     */
    public CardBackup getCard(String uid, String cardNo) {
        Condition<CardBackup> condition = new Condition<>(CardBackup.class);
        condition.and().andEqual(CardBackup::getUid, uid).andEqual(CardBackup::getCardNo, cardNo)
                .andIsNotNull(CardBackup::getCustomerNo)
                .andNotEqual(CardBackup::getCustomerNo, "");
        return this.baseMapper.findOne(condition);
    }
}
