package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.ITermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.TermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermLogMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/1.
 */
@Component
public class TermLogDaoImpl implements ITermLogDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private TermLogRepository termLogRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(TermLogDO termLog) {
        final ClsTermLogEntity clsTermLogEntity = TermLogMapper.INSTANCE.convertTermLog(termLog);
        if (clsTermLogEntity.getId() != null) {
            termLogRepository.updateEntity(em, clsTermLogEntity, ClsTermLogEntity.class);
        } else {
            termLogRepository.save(clsTermLogEntity);
        }
    }

    @Override
    public void saveAll(List<TermLogDO> termLogList) {
        final List<ClsTermLogEntity> clsTermLogEntityList = TermLogMapper.INSTANCE.convertTermLog(termLogList);
        // 更新
        clsTermLogEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termLogRepository.updateEntity(em, entity, ClsTermLogEntity.class));
        // 新增
        final List<ClsTermLogEntity> clsTermLogSaveEntityList = clsTermLogEntityList.stream().filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermLogSaveEntityList)) {
            termLogRepository.saveAll(clsTermLogSaveEntityList);
        }
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid) {
        final List<ClsTermLogEntity> clsTermLogEntityList = termLogRepository.findByUid(uid);
        return TermLogMapper.INSTANCE.convertTermLogDomain(clsTermLogEntityList);
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid, String billNo) {
        final List<ClsTermLogEntity> clsTermLogEntityList = termLogRepository.findByBillNo(uid, billNo);
        return TermLogMapper.INSTANCE.convertTermLogDomain(clsTermLogEntityList);
    }

    @Override
    public List<TermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> adjustIdList) {
        final List<ClsTermLogEntity> clsTermLogEntityList = termLogRepository.findTermLogList(uid, loanEventEnum.name(), adjustIdList);
        return TermLogMapper.INSTANCE.convertTermLogDomain(clsTermLogEntityList);
    }

    @Override
    public TermLogDO findTermLog(String uid, String termId) {
        final ClsTermLogEntity clsTermLogEntity = termLogRepository.findByTermId(uid, termId);
        return TermLogMapper.INSTANCE.convertTermLogDomain(clsTermLogEntity);
    }

    @Override
    public List<TermLogDO> findByLoanUnionId(String uid, String loanUnionId) {
        final List<ClsTermLogEntity> clsTermLogEntityList = termLogRepository.findByLoanUnionId(uid, loanUnionId);
        return TermLogMapper.INSTANCE.convertTermLogDomain(clsTermLogEntityList);
    }

    @Override
    public List<TermLogDO> findByAdjustId(String uid, String adjustId) {
        return Collections.emptyList();
    }
}
