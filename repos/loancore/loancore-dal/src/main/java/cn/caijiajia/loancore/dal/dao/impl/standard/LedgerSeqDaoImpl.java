package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLedgerSeqEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LedgerSeqRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LedgerMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 台账序列相关服务实现类
 * </pre>
 * Created by wangtaotao on 2024/8/21.
 */
@Service
public class LedgerSeqDaoImpl implements ILedgerSeqDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LedgerSeqRepository ledgerSeqRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LedgerSeqDO ledgerSeq) {
        final ClsLedgerSeqEntity clsLedgerSeqEntity = LedgerMapper.INSTANCE.convertClsLedgerSeq(ledgerSeq);
        if (clsLedgerSeqEntity.getId() != null) {
            ledgerSeqRepository.updateEntity(em, clsLedgerSeqEntity, ClsLedgerSeqEntity.class);
        } else {
            ledgerSeqRepository.save(clsLedgerSeqEntity);
        }
    }

    @Override
    public List<LedgerSeqDO> findLedgerSeqList(String uid) {
        final List<ClsLedgerSeqEntity> clsLedgerSeqEntityList = ledgerSeqRepository.findByUid(uid);
        return LedgerMapper.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqEntityList);
    }

    @Override
    public LedgerSeqDO findLedgerSeq(String uid, String billNo) {
        final ClsLedgerSeqEntity clsLedgerSeqEntity = ledgerSeqRepository.findByUidAndBillNo(uid, billNo);
        return LedgerMapper.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqEntity);
    }

    @Override
    public List<LedgerSeqDO> findLedgerSeq(String uid, List<String> billNos) {
        final List<ClsLedgerSeqEntity> clsLedgerSeqEntity = ledgerSeqRepository.findByUidAndBillNos(uid, billNos);
        return LedgerMapper.INSTANCE.convertClsLedgerSeqDomain(clsLedgerSeqEntity);
    }
}
