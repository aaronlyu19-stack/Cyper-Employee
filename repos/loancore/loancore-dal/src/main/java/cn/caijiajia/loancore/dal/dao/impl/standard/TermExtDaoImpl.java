package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ITermExtDao;
import cn.caijiajia.loancore.dal.dao.domain.TermExtDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermExtEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermExtRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermExtMapper;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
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
 * 分期扩展存储层实现
 * </pre>
 * Created by wangtaotao on 2024/9/19.
 */
@Component
public class TermExtDaoImpl implements ITermExtDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private TermExtRepository termExtRepository;


    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(TermExtDO termExt) {
        final ClsTermExtEntity clsTermExtEntity = TermExtMapper.INSTANCE.convertTermExt(termExt);
        if (clsTermExtEntity.getId() != null) {
            termExtRepository.updateEntity(em, clsTermExtEntity, ClsTermExtEntity.class);
        } else {
            termExtRepository.save(clsTermExtEntity);
        }
    }

    @Override
    public void saveAll(List<TermExtDO> termExtDOList) {
        final List<ClsTermExtEntity> clsTermExtEntityList = TermExtMapper.INSTANCE.convertTermExt(termExtDOList);
        // 更新
        clsTermExtEntityList
                .stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termExtRepository.updateEntity(em, entity, ClsTermExtEntity.class));
        // 新增
        final List<ClsTermExtEntity> clsTermExtSaveEntityList = clsTermExtEntityList
                .stream()
                .filter(entity -> entity.getId() == null)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermExtSaveEntityList)) {
            termExtRepository.saveAll(clsTermExtSaveEntityList);
        }
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid) {
        final List<ClsTermExtEntity> clsTermExtEntityList = termExtRepository.findByUid(uid);
        return TermExtMapper.INSTANCE.convertTermExtDomain(clsTermExtEntityList);
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid, String billNo) {
        final List<ClsTermExtEntity> clsTermExtEntityList = termExtRepository.findAllByUidAndBillNo(uid, billNo);
        return TermExtMapper.INSTANCE.convertTermExtDomain(clsTermExtEntityList);
    }

    @Override
    public List<TermExtDO> findTermExtList(String uid, List<String> billNoList) {
        final List<ClsTermExtEntity> clsTermExtEntityList = termExtRepository.findAllByUidAndBillNoIn(uid, billNoList);
        return TermExtMapper.INSTANCE.convertTermExtDomain(clsTermExtEntityList);
    }

    @Override
    public TermExtDO findTermExt(String uid, String termId) {
        final ClsTermExtEntity clsTermExtEntity = termExtRepository.findByUidAndTermId(uid, termId);
        return TermExtMapper.INSTANCE.convertTermExtDomain(clsTermExtEntity);
    }
}
