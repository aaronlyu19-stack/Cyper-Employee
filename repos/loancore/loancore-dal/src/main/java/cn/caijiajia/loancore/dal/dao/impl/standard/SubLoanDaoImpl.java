package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ISubLoanDao;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.SubLoanRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 子借据相关数据访问层接口-标准实现
 * @author zfl
 * @date 2025/5/13 17:30
 */
@Service
public class SubLoanDaoImpl implements ISubLoanDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    @Getter
    private SubLoanRepository subLoanRepository;

    @Override
    public void save(SubLoanDO subLoanDO) {
        ClsSubLoanEntity clsSubLoanEntity = LoanMapper.INSTANCE.convertSubLoan(subLoanDO);
        if (clsSubLoanEntity.getId() != null) {
            subLoanRepository.updateEntity(em, clsSubLoanEntity, ClsSubLoanEntity.class);
        } else {
            subLoanRepository.save(clsSubLoanEntity);
        }
    }

    @Override
    public void saveAll(List<SubLoanDO> subLoanDOS) {
        final List<ClsSubLoanEntity> subLoanEntities = LoanMapper.INSTANCE.convertSubLoanEntity(subLoanDOS);
        // 更新
        final List<ClsSubLoanEntity> updateLoanEntityList = subLoanEntities.stream().filter(clsLoanEntity -> clsLoanEntity.getId() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateLoanEntityList)) {
            updateLoanEntityList.stream()
                    .filter(clsLoanEntity -> clsLoanEntity.getId() != null)
                    .forEach(clsLoanEntity -> subLoanRepository.updateEntity(em, clsLoanEntity, ClsSubLoanEntity.class));
        }
        // 新增
        final List<ClsSubLoanEntity> saveLoanEntityList = subLoanEntities.stream().filter(clsLoanEntity -> clsLoanEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(saveLoanEntityList)) {
            subLoanRepository.saveAll(saveLoanEntityList);
        }
    }

    @Override
    public List<SubLoanDO> findLoanListByUid(String uid) {
        List<ClsSubLoanEntity> subLoanEntities = subLoanRepository.findByUid(uid);
        return LoanMapper.INSTANCE.convertSubLoanDo(subLoanEntities);
    }

    @Override
    public List<SubLoanDO> findLoanByMainBillNo(String uid, String mainBillNo) {
        List<ClsSubLoanEntity> subLoanEntities = subLoanRepository.findByMainBillNo(uid,mainBillNo);
        return LoanMapper.INSTANCE.convertSubLoanDo(subLoanEntities);
    }

    @Override
    public List<SubLoanDO> findLoanByMainBillNos(String uid, List<String> mainBillNos) {
        List<ClsSubLoanEntity> subLoanEntities =subLoanRepository.findByMainBillNos(uid, mainBillNos);
        return LoanMapper.INSTANCE.convertSubLoanDo(subLoanEntities);
    }

    @Override
    public SubLoanDO findLoanBySubBillNo(String uid, String subBillNo) {
        ClsSubLoanEntity bySubBillNo = subLoanRepository.findBySubBillNo(uid, subBillNo);
        return LoanMapper.INSTANCE.convertSubLoan(bySubBillNo);
    }

    @Override
    public List<SubLoanDO> findLoanBySubBillNos(String uid, List<String> subBillNos) {
        List<ClsSubLoanEntity> bySubBillNos = subLoanRepository.findBySubBillNos(uid, subBillNos);
        return LoanMapper.INSTANCE.convertSubLoan(bySubBillNos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
