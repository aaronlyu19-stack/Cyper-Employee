package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanRepository;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.Getter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.criteria.Predicate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据相关数据访问层接口-标准实现
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/27
 */
@Component
public class LoanDaoImpl implements ILoanDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    @Getter
    private LoanRepository loanRepository;


    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanDO loan) {
        final ClsLoanEntity clsLoanEntity = LoanMapper.INSTANCE.convertLoan(loan);
        if (clsLoanEntity.getId() != null) {
            loanRepository.updateEntity(em, clsLoanEntity, ClsLoanEntity.class);
        } else {
            loanRepository.save(clsLoanEntity);
        }
    }

    @Override
    public void saveWithNull(LoanDO loan) {
        final ClsLoanEntity clsLoanEntity = LoanMapper.INSTANCE.convertLoan(loan);
        if (clsLoanEntity.getId() != null) {
            loanRepository.updateEntityWithNull(em, clsLoanEntity, ClsLoanEntity.class);
        } else {
            loanRepository.save(clsLoanEntity);
        }
    }

    @Override
    public void saveAll(List<LoanDO> loanList) {
        final List<ClsLoanEntity> clsLoanEntityList = LoanMapper.INSTANCE.convertLoan(loanList);
        // 更新
        final List<ClsLoanEntity> updateLoanEntityList = clsLoanEntityList.stream().filter(clsLoanEntity -> clsLoanEntity.getId() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(updateLoanEntityList)) {
            updateLoanEntityList.stream()
                    .filter(clsLoanEntity -> clsLoanEntity.getId() != null)
                    .forEach(clsLoanEntity -> loanRepository.updateEntity(em, clsLoanEntity, ClsLoanEntity.class));
        }
        // 新增
        final List<ClsLoanEntity> saveLoanEntityList = clsLoanEntityList.stream().filter(clsLoanEntity -> clsLoanEntity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(saveLoanEntityList)) {
            loanRepository.saveAll(saveLoanEntityList);
        }
    }

    @Override
    public List<LoanDO> findLoanList(String uid) {
        final List<ClsLoanEntity> clsLoanEntityList = loanRepository.findByUid(uid);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityList);
    }

    @Override
    public LoanDO findLoan(String uid, String billNo) {
        final ClsLoanEntity clsLoanEntity = loanRepository.findByBillNo(uid, billNo);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntity);
    }

    @Override
    public LoanDO findLoanById(String uid, Long id) {
        final ClsLoanEntity clsLoanEntity = loanRepository.findById(uid,id );
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntity);
    }

    @Override
    public List<LoanDO> findLoanList(String uid, String loanAcctNo, List<LoanStatus> loanStatusList) {
        final List<String> statusList = loanStatusList.stream().map(LoanStatus::name).distinct().collect(Collectors.toList());
        final List<ClsLoanEntity> clsLoanEntityList = loanRepository.findByLoanAcctNoAndStatus(uid, loanAcctNo, statusList);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityList);
    }

    @Override
    public List<LoanDO> findLoanList(String uid, List<String> billNoList) {
        final List<ClsLoanEntity> clsLoanEntityList = loanRepository.findByBillNos(uid, billNoList);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityList);
    }

    @Override
    public List<LoanDO> findAll(String uid, List<String> billNos, List<LoanStatus> statuses, String exBizOrderId) {
        // 构建查询条件
        Specification<ClsLoanEntity> specification = (root, query, criteriaBuilder) -> {
            List<Predicate> predicateList = Lists.newArrayList();
            predicateList.add(criteriaBuilder.equal(root.get("uid"), uid));
            if (CollectionUtils.isNotEmpty(billNos)) {
                predicateList.add(criteriaBuilder.in(root.get("billNo")).value(billNos));
            }
            if (CollectionUtils.isNotEmpty(statuses)) {
                predicateList.add(criteriaBuilder.in(root.get("loanStatus")).value(statuses.stream().map(LoanStatus::name).collect(Collectors.toList())));
            }
            if (StringUtils.isNotBlank(exBizOrderId)) {
                predicateList.add(criteriaBuilder.equal(root.get("extBizOrderId"), exBizOrderId));
            }
            return criteriaBuilder.and(predicateList.toArray(new Predicate[0]));
        };
        // 查询数据
        final List<ClsLoanEntity> clsLoanEntityList = loanRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "id"));
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityList);
    }

    @Override
    public LoanDO findLoanByUidAndExtBizOrderId(String uid, String extBizOrderId) {
        final ClsLoanEntity clsLoanEntity = loanRepository.findLoanByUidAndExtBizOrderId(uid, extBizOrderId);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntity);
    }

    @Override
    public List<LoanDO> findLoanByUidAndLoanAcctNo(String uid, String loanAcctNo) {
        final List<ClsLoanEntity> clsLoanEntityList = loanRepository.findLoanByUidAndLoanAcctNo(uid, loanAcctNo);
        return LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityList);
    }

    @Override
    public PaginationResp<LoanDO> findAllByPage(String uid, Integer currentPage, Integer pageSize) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findAllByPage req.uid empty");
        PaginationResp<LoanDO> resp = new PaginationResp<>();

        Pageable pageable = PageRequest.of(Math.max(currentPage - 1,0), pageSize, Sort.by("createdAt").descending());
        Page<ClsLoanEntity> clsLoanEntityPage = loanRepository.findByUid(uid, pageable);

        resp.setCurrentPage(clsLoanEntityPage.getNumber() + 1);
        resp.setPageSize(clsLoanEntityPage.getSize());
        resp.setPages(clsLoanEntityPage.getTotalPages());
        resp.setTotal(clsLoanEntityPage.getTotalElements());
        resp.setData(LoanMapper.INSTANCE.convertLoanDomain(clsLoanEntityPage.getContent()));
        return resp;
    }
}
