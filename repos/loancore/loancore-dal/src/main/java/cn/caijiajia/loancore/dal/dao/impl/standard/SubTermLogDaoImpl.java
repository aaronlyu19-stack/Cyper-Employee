package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.dal.dao.ISubTermLogDao;
import cn.caijiajia.loancore.dal.dao.domain.SubTermLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.SubTermLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermLogMapper;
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
 * 子期供日志相关数据访问层接口-标准实现
 *
 * @author zfl
 * @date 2025/5/13 19:13
 */
@Service
public class SubTermLogDaoImpl implements ISubTermLogDao {
    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    @Getter
    private SubTermLogRepository subTermLogRepository;

    @Override
    public void save(SubTermLogDO subTermLogDO) {
        ClsSubTermLogEntity clsSubTermLogEntity = TermLogMapper.INSTANCE.convertSubTermLog(subTermLogDO);
        if (clsSubTermLogEntity.getId() != null) {
            subTermLogRepository.updateEntity(em, clsSubTermLogEntity, ClsSubTermLogEntity.class);
        } else {
            subTermLogRepository.save(clsSubTermLogEntity);
        }
    }

    @Override
    public void saveAll(List<SubTermLogDO> subTermLogDOS) {
        final List<ClsSubTermLogEntity> subTermLogEntities = TermLogMapper.INSTANCE.convertSubTermLogEntity(subTermLogDOS);
        // 更新
        final List<ClsSubTermLogEntity> updateTermLogEntityList = subTermLogEntities.stream().filter(subTermLogEntity -> subTermLogEntity.getId() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateTermLogEntityList)) {
            updateTermLogEntityList.stream()
                    .filter(subTermLogEntity -> subTermLogEntity.getId() != null)
                    .forEach(subTermLogEntity -> subTermLogRepository.updateEntity(em, subTermLogEntity, ClsSubTermLogEntity.class));
        }
        // 新增
        final List<ClsSubTermLogEntity> saveTermLogEntityList = subTermLogEntities.stream().filter(subTermLogEntity -> subTermLogEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(saveTermLogEntityList)) {
            subTermLogRepository.saveAll(saveTermLogEntityList);
        }
    }

    @Override
    public List<SubTermLogDO> findByLoanSubLogUnionId(String uid, String logUnionId) {
        List<ClsSubTermLogEntity> subTermLogEntities = subTermLogRepository.findByLogUnionId(uid, logUnionId);
        return TermLogMapper.INSTANCE.convertSubTermLogDO(subTermLogEntities);
    }

    @Override
    public List<SubTermLogDO> findTermLogList(String uid, LoanEventEnum loanEventEnum, List<String> extBizOrderIdList) {
        final List<ClsSubTermLogEntity> clsTermLogEntityList = subTermLogRepository.findSubTermLogList(uid, loanEventEnum.name(), extBizOrderIdList);
        return TermLogMapper.INSTANCE.convertSubTermLogDO(clsTermLogEntityList);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
