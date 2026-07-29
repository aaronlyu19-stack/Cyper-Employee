package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.dao.impl.standard.entity.BatchSkipRecordEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.KbSystemStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author zfl
 * @date 2024/10/30 18:16
 */
@Repository
public interface BatchSkipRecordRepository extends JpaRepository<BatchSkipRecordEntity, Long> {
}
