package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanLogEntity;
import org.springframework.stereotype.Repository;

/**
 * 子借据日志数据库操作接口
 * @author zfl
 * @date 2025/5/13 18:19
 */
@Repository
public interface SubLoanLogRepository extends BaseRepository<ClsSubLoanLogEntity, Long> {
}
