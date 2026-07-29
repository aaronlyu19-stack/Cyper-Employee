package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ISubTermDao;
import cn.caijiajia.loancore.dal.dao.domain.SubTermDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsSubTermEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.SubTermRepository;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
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
 *子期供相关数据访问层接口-标准实现
 * @author zfl
 * @date 2025/5/13 19:13
 */
@Service
public class SubTermDaoImpl implements ISubTermDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    @Getter
    private SubTermRepository subTermRepository;

    @Override
    public void save(SubTermDO subTermDO) {
        ClsSubTermEntity clsSubTermEntity = TermMapper.INSTANCE.convertSubTermEntity(subTermDO);
        if (clsSubTermEntity.getId() != null) {
            subTermRepository.updateEntity(em, clsSubTermEntity, ClsSubTermEntity.class);
        } else {
            subTermRepository.save(clsSubTermEntity);
        }
    }

    @Override
    public void saveAll(List<SubTermDO> subTermDOS) {
        final List<ClsSubTermEntity> subTermEntities = TermMapper.INSTANCE.convertSubTermEntity(subTermDOS);
        // 更新
        final List<ClsSubTermEntity> updateTermEntities = subTermEntities.stream().filter(termEntity -> termEntity.getId() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateTermEntities)) {
            updateTermEntities.stream()
                    .filter(termEntity -> termEntity.getId() != null)
                    .forEach(termEntity -> subTermRepository.updateEntity(em, termEntity, ClsSubTermEntity.class));
        }
        // 新增
        final List<ClsSubTermEntity> saveTermEntities = subTermEntities.stream().filter(termEntity -> termEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(saveTermEntities)) {
            subTermRepository.saveAll(saveTermEntities);
        }
    }

    @Override
    public List<SubTermDO> findSubTermList(String uid) {
        List<ClsSubTermEntity> clsSubTermEntities = subTermRepository.findByUid(uid);
        return TermMapper.INSTANCE.convertSubTermDo(clsSubTermEntities);
    }

    @Override
    public List<SubTermDO> findSubTermListByMainBillNo(String uid, String mainBillNo) {
        List<ClsSubTermEntity> clsSubTermEntities = subTermRepository.findSubTermListByMainBillNo(uid, mainBillNo);
        return TermMapper.INSTANCE.convertSubTermDo(clsSubTermEntities);
    }

    @Override
    public List<SubTermDO> findSubTermListBySubBillNo(String uid, String subBillNo) {
        List<ClsSubTermEntity> clsSubTermEntities = subTermRepository.findSubTermListByMainBillNo(uid, subBillNo);
        return TermMapper.INSTANCE.convertSubTermDo(clsSubTermEntities);
    }

    @Override
    public List<SubTermDO> findSubTermListByMainBillNos(String uid, List<String> mainBillNoList) {
        List<ClsSubTermEntity> clsSubTermEntities = subTermRepository.findSubTermListByMainBillNos(uid, mainBillNoList);
        return TermMapper.INSTANCE.convertSubTermDo(clsSubTermEntities);
    }

    @Override
    public List<SubTermDO> findSubTermListBySubBillNos(String uid, List<String> subBillNoList) {
        List<ClsSubTermEntity> subTermListBySubBillNos = subTermRepository.findSubTermListBySubBillNos(uid, subBillNoList);
        return TermMapper.INSTANCE.convertSubTermDo(subTermListBySubBillNos);
    }

    @Override
    public SubTermDO findSubTermByTermId(String uid, String termId) {
        return TermMapper.INSTANCE.convertSubTermEntity(subTermRepository.findSubTermListByTermId(uid, termId));
    }

    @Override
    public List<SubTermDO> findSubTermByTermIdList(String uid, List<String> termIdList) {
        List<ClsSubTermEntity> clsSubTermEntities = subTermRepository.findSubTermListByTermIdList(uid, termIdList);
        return TermMapper.INSTANCE.convertSubTermDo(clsSubTermEntities);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
