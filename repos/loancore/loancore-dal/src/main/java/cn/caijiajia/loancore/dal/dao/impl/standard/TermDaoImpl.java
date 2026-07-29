package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsTermEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.TermRepository;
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
 * 分期存储层实现
 * </pre>
 * Created by wangtaotao on 2024/9/1.
 */
@Component
public class TermDaoImpl implements ITermDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private TermRepository termRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(TermDO term) {
        final ClsTermEntity clsTermEntity = TermMapper.INSTANCE.convertTerm(term);
        if (clsTermEntity.getId() != null) {
            termRepository.updateEntity(em, clsTermEntity, ClsTermEntity.class);
        } else {
            termRepository.save(clsTermEntity);
        }
    }

    @Override
    public void saveAll(List<TermDO> termList) {
        final List<ClsTermEntity> clsTermEntityList = TermMapper.INSTANCE.convertTerm(termList);
        // 更新
        clsTermEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termRepository.updateEntity(em, entity, ClsTermEntity.class));
        // 新增
        final List<ClsTermEntity> clsTermSaveEntityList = clsTermEntityList.stream().filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermSaveEntityList)) {
            termRepository.saveAll(clsTermSaveEntityList);
        }
    }

    @Override
    public void saveAllWithNull(List<TermDO> termList) {
        final List<ClsTermEntity> clsTermEntityList = TermMapper.INSTANCE.convertTerm(termList);
        // 更新（包含空值字段）
        clsTermEntityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> termRepository.updateEntityWithNull(em, entity, ClsTermEntity.class));
        // 新增
        final List<ClsTermEntity> clsTermSaveEntityList = clsTermEntityList.stream().filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(clsTermSaveEntityList)) {
            termRepository.saveAll(clsTermSaveEntityList);
        }
    }

    @Override
    public List<TermDO> findTermList(String uid) {
        final List<ClsTermEntity> clsTermEntityList = termRepository.findByUid(uid);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntityList);
    }

    @Override
    public List<TermDO> findTermList(String uid, String billNo) {
        final List<ClsTermEntity> clsTermEntityList = termRepository.findAllByBillNo(uid, billNo);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntityList);
    }

    @Override
    public List<TermDO> findTermList(String uid, List<String> billNoList) {
        final List<ClsTermEntity> clsTermEntityList = termRepository.findAllByBillNo(uid, billNoList);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntityList);
    }

    @Override
    public List<TermDO> findTermList(String uid, List<String> billNoList, List<String> termIdList) {
        final List<ClsTermEntity> clsTermEntityList = termRepository.findAllByBillNoAndTermId(uid, billNoList, termIdList);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntityList);
    }


    @Override
    public List<TermDO> findTermListByAcct(String uid, String loanAccountNo){
        final List<ClsTermEntity> clsTermEntityList = termRepository.findTermListByAcct(uid, loanAccountNo);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntityList);
    }

    @Override
    public TermDO findTerm(String uid, String termId) {
        final ClsTermEntity clsTermEntity = termRepository.findByTermId(uid, termId);
        return TermMapper.INSTANCE.convertTermDomain(clsTermEntity);
    }
}
