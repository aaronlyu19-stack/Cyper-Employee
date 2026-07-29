package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanSyncSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanSyncSeqEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanSyncSeqRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanSyncSeqMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * <pre>
 * 借据同步序列 DAO 标准实现
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/20
 */
@Component
public class LoanSyncSeqDaoImpl implements ILoanSyncSeqDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private LoanSyncSeqRepository loanSyncSeqRepository;

    @Override
    public void save(LoanSyncSeqDO loanSyncSeq) {
        final LoanSyncSeqEntity loanSyncSeqEntity = LoanSyncSeqMapper.INSTANCE.convertLoanSyncSeq(loanSyncSeq);
        if (loanSyncSeqEntity.getId() != null) {
            loanSyncSeqRepository.updateEntity(em, loanSyncSeqEntity, LoanSyncSeqEntity.class);
        } else {
            loanSyncSeqRepository.save(loanSyncSeqEntity);
        }
    }

    @Override
    public LoanSyncSeqDO findLoanSyncSeq(String uid, String billNo) {
        final LoanSyncSeqEntity loanSyncSeqEntity = loanSyncSeqRepository.findByUidAndBillNo(uid, billNo);
        return LoanSyncSeqMapper.INSTANCE.convertLoanSyncSeqDomain(loanSyncSeqEntity);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
