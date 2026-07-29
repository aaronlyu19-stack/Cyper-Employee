package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.ClosedUserBackupInfoMapper;
import cn.caijiajia.customercenter.migration.card.po.ClosedUserBackupInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 5:35 PM
 */
@Repository
public class ClosedUserBackupInfoRepo extends BaseRepository<ClosedUserBackupInfo, ClosedUserBackupInfoMapper> {

    public List<ClosedUserBackupInfo> findMoveData(Long minId, Long maxId) {
        Condition<ClosedUserBackupInfo> condition = new Condition<>(ClosedUserBackupInfo.class);
        condition.and().andBetween(ClosedUserBackupInfo::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }

    public ClosedUserBackupInfo findByCardId(String cardId) {
        Condition<ClosedUserBackupInfo> condition = new Condition<>(ClosedUserBackupInfo.class);
        condition.and().andEqual(ClosedUserBackupInfo::getCardId, cardId);
        return this.baseMapper.findOne(condition);
    }

    public void deleteByCardId(String dataPk) {
        Condition<ClosedUserBackupInfo> condition = new Condition<>(ClosedUserBackupInfo.class);
        condition.and().andEqual(ClosedUserBackupInfo::getCardId, dataPk);
        this.baseMapper.delete(condition);
    }
}
