package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;

import java.util.List;

/**
 * 日切丢弃记录存储接口
 * @author zfl
 * @date 2024/10/30 18:02
 */
public interface IBatchSkipRecordDao extends IBaseDao{
    void saveAll(List<BatchSkipRecordDO> batchSkipRecordDOS);
}
