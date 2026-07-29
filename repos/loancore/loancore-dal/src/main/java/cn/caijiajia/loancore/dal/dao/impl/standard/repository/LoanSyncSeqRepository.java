package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanSyncSeqEntity;
import org.springframework.stereotype.Repository;

/**
 * <pre>
 * 借据同步序列 Repository
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/20
 */
@Repository
public interface LoanSyncSeqRepository extends BaseRepository<LoanSyncSeqEntity, Long> {

    /**
     * 根据用户ID和账单号查询借据同步序列
     *
     * @param uid    用户ID
     * @param billNo 账单号
     * @return 借据同步序列实体
     */
    LoanSyncSeqEntity findByUidAndBillNo(String uid, String billNo);
}
