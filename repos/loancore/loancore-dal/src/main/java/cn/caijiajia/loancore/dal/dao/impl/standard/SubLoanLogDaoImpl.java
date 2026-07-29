package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ISubLoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubLoanLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.SubLoanLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanLogMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 子借据log相关数据访问层接口-标准实现
 *
 * @author zfl
 * @date 2025/5/13 19:13
 */
@Service
public class SubLoanLogDaoImpl implements ISubLoanLogDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    @Getter
    private SubLoanLogRepository subLoanLogRepository;

    @Override
    public void save(SubLoanLogDO subLoanLogDO) {
        ClsSubLoanLogEntity clsSubLoanLogEntity = LoanLogMapper.INSTANCE.convertSubLoanLog(subLoanLogDO);
        if (clsSubLoanLogEntity.getId() != null) {
            subLoanLogRepository.updateEntity(em, clsSubLoanLogEntity, ClsSubLoanLogEntity.class);
        } else {
            subLoanLogRepository.save(clsSubLoanLogEntity);
        }
    }

    @Override
    public void saveAll(List<SubLoanLogDO> subLoanLogDOS) {
        final List<ClsSubLoanLogEntity> subLoanLogEntities = LoanLogMapper.INSTANCE.convertSubLoanLogEntity(subLoanLogDOS);
        // 更新
        final List<ClsSubLoanLogEntity> updateLoanLogEntityList = subLoanLogEntities.stream().filter(subLoanLogEntity -> subLoanLogEntity.getId() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateLoanLogEntityList)) {
            updateLoanLogEntityList.stream()
                    .filter(subLoanLogEntity -> subLoanLogEntity.getId() != null)
                    .forEach(subLoanLogEntity -> subLoanLogRepository.updateEntity(em, subLoanLogEntity, ClsSubLoanLogEntity.class));
        }
        // 新增
        final List<ClsSubLoanLogEntity> saveLoanLogEntityList = subLoanLogEntities.stream().filter(subLoanLogEntity -> subLoanLogEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(saveLoanLogEntityList)) {
            subLoanLogRepository.saveAll(saveLoanLogEntityList);
        }
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
