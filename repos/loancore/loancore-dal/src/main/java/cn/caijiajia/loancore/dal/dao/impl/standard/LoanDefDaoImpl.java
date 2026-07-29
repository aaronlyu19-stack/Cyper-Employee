package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanDefDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDefDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanDefEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanDefRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanDefMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 借据定义相关数据访问实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/1
 */
@Component
public class LoanDefDaoImpl implements ILoanDefDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanDefRepository loanDefRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanDefDO loanDef) {
        final ClsLoanDefEntity clsLoanDefEntity = LoanDefMapper.INSTANCE.convertLoanDef(loanDef);
        if (clsLoanDefEntity.getId() != null) {
            loanDefRepository.updateEntity(em, clsLoanDefEntity, ClsLoanDefEntity.class);
        } else {
            loanDefRepository.save(clsLoanDefEntity);
        }
    }

    @Override
    public List<LoanDefDO> findLoanDefList(String uid) {
        final List<ClsLoanDefEntity> clsLoanDefEntityList = loanDefRepository.findByUid(uid);
        return LoanDefMapper.INSTANCE.convertLoanDefDomain(clsLoanDefEntityList);
    }

    @Override
    public LoanDefDO findLoanDef(String uid, String loanRegId) {
        final ClsLoanDefEntity clsLoanDefEntity = loanDefRepository.findByLoanRegId(uid, loanRegId);
        return LoanDefMapper.INSTANCE.convertLoanDefDomain(clsLoanDefEntity);
    }

    @Override
    public List<LoanDefDO> findAll(String uid, List<String> billNoList, List<String> loanRegIdList) {
        final List<ClsLoanDefEntity> clsLoanDefEntityList = loanDefRepository.findAllByUidAndBillNoInAndLoanRegIdIn(uid, billNoList, loanRegIdList);
        return LoanDefMapper.INSTANCE.convertLoanDefDomain(clsLoanDefEntityList);
    }
}
