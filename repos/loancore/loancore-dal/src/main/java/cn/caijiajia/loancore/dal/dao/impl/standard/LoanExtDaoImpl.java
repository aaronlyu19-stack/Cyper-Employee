package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanExtDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanExtEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanExtRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanExtMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据扩展存储实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/11
 */
@Service
public class LoanExtDaoImpl implements ILoanExtDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanExtRepository loanExtRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanExtDO loanExt) {
        final ClsLoanExtEntity clsLoanExtEntity = LoanExtMapper.INSTANCE.convertLoanExt(loanExt);
        if (clsLoanExtEntity.getId() != null) {
            loanExtRepository.updateEntity(em, clsLoanExtEntity, ClsLoanExtEntity.class);
        } else {
            loanExtRepository.save(clsLoanExtEntity);
        }
    }
    @Override
    public void saveAll(List<LoanExtDO> loanExtList) {
        final List<ClsLoanExtEntity> clsLoanExtEntityList = LoanExtMapper.INSTANCE.convertLoanExt(loanExtList);
        // 更新
        clsLoanExtEntityList.stream()
                .filter(loanExtEntity -> loanExtEntity.getId() != null)
                .forEach(loanExtEntity -> loanExtRepository.updateEntity(em, loanExtEntity, ClsLoanExtEntity.class));
        // 新增
        final List<ClsLoanExtEntity> saveLoanExtEntityList = clsLoanExtEntityList.stream().filter(clsLoanLogEntity -> clsLoanLogEntity.getId() == null).collect(Collectors.toList());
        loanExtRepository.saveAll(saveLoanExtEntityList);
    }

    @Override
    public List<LoanExtDO> findLoanExtList(String uid) {
        final List<ClsLoanExtEntity> clsLoanExtEntityList = loanExtRepository.findByUid(uid);
        return LoanExtMapper.INSTANCE.convertLoanExtDomain(clsLoanExtEntityList);
    }

    @Override
    public LoanExtDO findLoanExt(String uid, String billNo) {
        final ClsLoanExtEntity clsLoanExtEntity = loanExtRepository.findByUidAndBillNo(uid, billNo);
        return LoanExtMapper.INSTANCE.convertLoanExtDomain(clsLoanExtEntity);
    }

    @Override
    public List<LoanExtDO> findAll(String uid, List<String> billNoList) {
        final List<ClsLoanExtEntity> clsLoanExtEntityList = loanExtRepository.findAllByUidAndBillNoIn(uid, billNoList);
        return LoanExtMapper.INSTANCE.convertLoanExtDomain(clsLoanExtEntityList);
    }
}
