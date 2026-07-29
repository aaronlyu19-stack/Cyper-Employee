package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.type.LoanAction;
import cn.caijiajia.loancore.dal.dao.ILoanRegDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanRegEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanRegRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanRegMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.Predicate;
import java.util.List;

/**
 * <pre>
 * 借据注册相关数据访问层接口-标准实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/4
 */
@Service
public class LoanRegDaoImpl implements ILoanRegDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanRegRepository loanRegRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanRegDO loanRegDO) {
        final ClsLoanRegEntity loanRegEntity = LoanRegMapper.INSTANCE.convertLoanReg(loanRegDO);
        if (loanRegEntity.getId() != null) {
            loanRegRepository.updateEntity(em, loanRegEntity, ClsLoanRegEntity.class);
        } else {
            loanRegRepository.save(loanRegEntity);
        }
    }

    @Override
    public List<LoanRegDO> findLoanRegList(String uid) {
        final List<ClsLoanRegEntity> clsLoanRegEntities = loanRegRepository.findByUid(uid);
        return LoanRegMapper.INSTANCE.convertLoanRegDomain(clsLoanRegEntities);
    }

    @Override
    public LoanRegDO findByExtBizOrderId(String uid, String extBizOrderId) {
        final ClsLoanRegEntity clsLoanRegEntity = loanRegRepository.findByUidAndExBizOrderId(uid, extBizOrderId);
        return LoanRegMapper.INSTANCE.convertLoanRegDomain(clsLoanRegEntity);
    }

    @Override
    public void remove(LoanRegDO loanRegDO) {
        loanRegRepository.delete(LoanRegMapper.INSTANCE.convertLoanReg(loanRegDO));
    }

    @Override
    public LoanRegDO findAddByBillNo(String uid, String billNo) {
        final ClsLoanRegEntity clsLoanRegEntity = loanRegRepository.findByUidAndBillNoAndLoanAction(uid, billNo, LoanAction.A.name());
        return LoanRegMapper.INSTANCE.convertLoanRegDomain(clsLoanRegEntity);
    }

    @Override
    public Page<ClsLoanRegEntity> findAll(String uid, List<String> billNos, List<String> statuses, String exBizOrderId, int page, int pageSize) {
        // 构建查询条件
        Specification<ClsLoanRegEntity> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicateList = Lists.newArrayList();
            predicateList.add(criteriaBuilder.equal(root.get("uid"), uid));
            if (CollectionUtils.isNotEmpty(billNos)) {
                predicateList.add(criteriaBuilder.in(root.get("billNo")).value(billNos));
            }
            if (CollectionUtils.isNotEmpty(statuses)) {
                predicateList.add(criteriaBuilder.in(root.get("loanRegStatus")).value(statuses));
            }
            if (StringUtils.isNotBlank(exBizOrderId)) {
                predicateList.add(criteriaBuilder.equal(root.get("extBizOrderId"), exBizOrderId));
            }
            return criteriaBuilder.and(predicateList.toArray(new Predicate[0]));
        };
        // 构建分页条件
        final PageRequest pageRequest = PageRequest.of((page - 1), pageSize, Sort.Direction.DESC, "id");
        return loanRegRepository.findAll(specification, pageRequest);
    }

    @Override
    public List<LoanRegDO> findAll(String uid, List<String> billNoList, List<String> exBizOrderIdList) {
        final List<ClsLoanRegEntity> clsLoanRegEntityList = loanRegRepository.findAllByUidAndBillNoInAndExBizOrderIdInOrderByIdDesc(uid, billNoList, exBizOrderIdList);
        return LoanRegMapper.INSTANCE.convertLoanRegDomain(clsLoanRegEntityList);
    }


}
