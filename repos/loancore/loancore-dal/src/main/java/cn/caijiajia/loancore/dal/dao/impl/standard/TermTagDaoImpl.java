package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ITermTagDao;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermTagEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermTagRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermTagMapper;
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
 * 分期标签存储层实现类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/19
 */
@Component
public class TermTagDaoImpl implements ITermTagDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private TermTagRepository termTagRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(TermTagDO termTag) {
        final ClsTermTagEntity clsTermTagEntity = TermTagMapper.INSTANCE.convertTermTag(termTag);
        if (clsTermTagEntity.getId() != null) {
            termTagRepository.updateEntity(em, clsTermTagEntity, ClsTermTagEntity.class);
        } else {
            termTagRepository.save(clsTermTagEntity);
        }
    }

    @Override
    public void save(List<TermTagDO> termTags) {
        final List<ClsTermTagEntity> clsTermTagEntityList = TermTagMapper.INSTANCE.convertTermTag(termTags);
        // 更新
        clsTermTagEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termTagRepository.updateEntity(em, entity, ClsTermTagEntity.class));
        // 新增
        final List<ClsTermTagEntity> clsTermLogSaveEntityList = clsTermTagEntityList
                .stream()
                .filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermLogSaveEntityList)) {
            termTagRepository.saveAll(clsTermLogSaveEntityList);
        }
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid) {
        final List<ClsTermTagEntity> clsTermTagEntityList = termTagRepository.findByUid(uid);
        return TermTagMapper.INSTANCE.convertTermTagDomain(clsTermTagEntityList);
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid, String billNo) {
        final List<ClsTermTagEntity> clsTermTagEntityList = termTagRepository.findAllByUidAndBillNo(uid, billNo);
        return TermTagMapper.INSTANCE.convertTermTagDomain(clsTermTagEntityList);
    }

    @Override
    public List<TermTagDO> findTermTagList(String uid, List<String> billNoList) {
        final List<ClsTermTagEntity> clsTermTagEntityList = termTagRepository.findAllByUidAndBillNoIn(uid, billNoList);
        return TermTagMapper.INSTANCE.convertTermTagDomain(clsTermTagEntityList);
    }

    @Override
    public TermTagDO findTermTag(String uid, String termId) {
        final ClsTermTagEntity clsTermTagEntity = termTagRepository.findByUidAndTermId(uid, termId);
        return TermTagMapper.INSTANCE.convertTermTagDomain(clsTermTagEntity);
    }

    @Override
    public List<TermTagDO> findTermTagByTermIds(String uid, List<String> termId) {
        List<ClsTermTagEntity> entities = termTagRepository.findByUidAndTermIds(uid, termId);
        return TermTagMapper.INSTANCE.convertTermTagDomain(entities);
    }
}
