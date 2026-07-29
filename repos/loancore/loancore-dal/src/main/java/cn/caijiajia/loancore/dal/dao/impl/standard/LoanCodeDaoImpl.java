package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanCodeDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeConfigEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanCodeEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanCodeConfigRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanCodeRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanCodeMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 账务码存储层服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/26
 */
@Component
public class LoanCodeDaoImpl implements ILoanCodeDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanCodeConfigRepository loanCodeConfigRepository;
    @Autowired
    private LoanCodeRepository loanCodeRepository;

    @Override
    public List<LoanCodeConfigDO> queryLoanCodeConfig(int bizVersion) {
        return LoanCodeMapper.INSTANCE.convertLoanCodeConfigDomain(loanCodeConfigRepository.findByBizVersion(bizVersion));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(List<LoanCodeConfigDO> loanCodeConfigList) {
        final List<LoanCodeConfigEntity> accountingCodeConfigEntityList = loanCodeConfigList.stream()
                .map(LoanCodeMapper.INSTANCE::convertLoanCodeConfig).collect(Collectors.toList());
        // 更新
        accountingCodeConfigEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> em.merge(entity));
        // 新增
        final List<LoanCodeConfigEntity> loanCodeSaveEntityList = accountingCodeConfigEntityList.stream().filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(loanCodeSaveEntityList)) {
            loanCodeConfigRepository.saveAll(loanCodeSaveEntityList);
        }
    }

    @Override
    public void saveLoanCode(List<LoanCodeDO> loanCodeList) {
        final List<LoanCodeEntity> loanCodeEntityList = LoanCodeMapper.INSTANCE.convertLoanCode(loanCodeList);
        // 更新
        loanCodeEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> loanCodeRepository.updateEntity(em, entity, LoanCodeEntity.class));
        // 新增
        final List<LoanCodeEntity> loanCodeSaveEntityList = loanCodeEntityList.stream().filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(loanCodeSaveEntityList)) {
            loanCodeRepository.saveAll(loanCodeSaveEntityList);
        }
    }

    @Override
    public List<LoanCodeDO> findByUid(String uid) {
        List<LoanCodeEntity> loanCodeEntityList = loanCodeRepository.findByUid(uid);
        return LoanCodeMapper.INSTANCE.convertLoanCodeDO(loanCodeEntityList);
    }

    @Override
    public List<LoanCodeDO> findByUidBizSerial(String uid, String bizSerial) {
        List<LoanCodeEntity> loanCodeEntityList = loanCodeRepository.findAllByUidAndBizSerial(uid,bizSerial);
        return LoanCodeMapper.INSTANCE.convertLoanCodeDO(loanCodeEntityList);
    }

    @Override
    public List<LoanCodeDO> findByUidAndBizSerialAndLoanCode(String uid, String bizSerial, String loanCode) {
        List<LoanCodeEntity> loanCodeEntityList = loanCodeRepository.findAllByUidAndBizSerialAndLoanCode(uid, bizSerial, loanCode);
        return LoanCodeMapper.INSTANCE.convertLoanCodeDO(loanCodeEntityList);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
