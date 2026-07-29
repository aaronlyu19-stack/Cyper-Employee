package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.ContractLogMapper;
import cn.caijiajia.customercenter.migration.card.po.ContractLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/24 5:35 PM
 */
@Repository
public class ContractLogRepo extends BaseRepository<ContractLog, ContractLogMapper> {

    public List<ContractLog> findMoveData(Long minId, Long maxId) {
        Condition<ContractLog> condition = new Condition<>(ContractLog.class);
        condition.and().andBetween(ContractLog::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }
}
