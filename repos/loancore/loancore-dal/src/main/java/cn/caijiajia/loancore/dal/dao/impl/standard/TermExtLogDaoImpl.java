package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ITermExtLogDao;
import cn.caijiajia.loancore.dal.dao.domain.TermExtLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermExtLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermExtLogMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 分期扩展日志存储层实现
 * </pre>
 *
 * @author wangzhicheng
 * @date 2026/1/4
 */
@Component
public class TermExtLogDaoImpl implements ITermExtLogDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private TermExtLogRepository termExtLogRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(TermExtLogDO termExtLog) {
        final ClsTermExtLogEntity clsTermExtLogEntity = TermExtLogMapper.INSTANCE.convertTermExtLog(termExtLog);
        if (clsTermExtLogEntity.getId() != null) {
            termExtLogRepository.updateEntity(em, clsTermExtLogEntity, ClsTermExtLogEntity.class);
        } else {
            termExtLogRepository.save(clsTermExtLogEntity);
        }
    }

    @Override
    public void saveAll(List<TermExtLogDO> termExtLogList) {
        final List<ClsTermExtLogEntity> clsTermExtLogEntityList = TermExtLogMapper.INSTANCE.convertTermExtLog(termExtLogList);
        // 更新
        clsTermExtLogEntityList
                .stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termExtLogRepository.updateEntity(em, entity, ClsTermExtLogEntity.class));
        // 新增
        final List<ClsTermExtLogEntity> clsTermExtLogSaveEntityList = clsTermExtLogEntityList
                .stream()
                .filter(entity -> entity.getId() == null)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermExtLogSaveEntityList)) {
            termExtLogRepository.saveAll(clsTermExtLogSaveEntityList);
        }
    }

    @Override
    public List<TermExtLogDO> findTermExtLogList(String uid) {
        final List<ClsTermExtLogEntity> clsTermExtLogEntityList = termExtLogRepository.findByUid(uid);
        return TermExtLogMapper.INSTANCE.convertTermExtLogDomain(clsTermExtLogEntityList);
    }

    @Override
    public List<TermExtLogDO> findTermExtLogList(String uid, String billNo) {
        final List<ClsTermExtLogEntity> clsTermExtLogEntityList = termExtLogRepository.findAllByUidAndBillNo(uid, billNo);
        return TermExtLogMapper.INSTANCE.convertTermExtLogDomain(clsTermExtLogEntityList);
    }

    @Override
    public TermExtLogDO findTermExtLog(String uid, String termId) {
        final ClsTermExtLogEntity clsTermExtLogEntity = termExtLogRepository.findByUidAndTermId(uid, termId);
        return TermExtLogMapper.INSTANCE.convertTermExtLogDomain(clsTermExtLogEntity);
    }
}
