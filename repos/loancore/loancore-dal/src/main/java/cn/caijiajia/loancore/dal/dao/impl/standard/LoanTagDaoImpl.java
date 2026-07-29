package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.common.req.customer.CustomerLoanTagQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.ClsLoanTagEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanTagRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.specifications.LoanTagSpecifications;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanTagConvert;
import cn.caijiajia.loancore.dal.dao.mapper.LoanTagMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * <pre>
 * 借据标签相关服务实现类
 * </pre>
 * Created by wangtaotao on 2024/8/21.
 */
@Service
public class LoanTagDaoImpl implements ILoanTagDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private LoanTagRepository loanTagRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanTagDO loanTag) {
        final ClsLoanTagEntity clsLoanTagEntity = LoanTagMapper.INSTANCE.convertLoanTag(loanTag);
        if (clsLoanTagEntity.getId() != null) {
            loanTagRepository.updateEntity(em, clsLoanTagEntity, ClsLoanTagEntity.class);
        } else {
            loanTagRepository.save(clsLoanTagEntity);
        }
    }

    @Override
    public List<LoanTagDO> findLoanTagList(String uid) {
        final List<ClsLoanTagEntity> loanTagEntityList = loanTagRepository.findByUid(uid);
        return LoanTagMapper.INSTANCE.convertLoanTagDomain(loanTagEntityList);
    }

    @Override
    public LoanTagDO findLoanTag(String uid, String billNo) {
        final ClsLoanTagEntity clsLoanTagEntity = loanTagRepository.findByUidAndBillNo(uid, billNo);
        return LoanTagMapper.INSTANCE.convertLoanTagDomain(clsLoanTagEntity);
    }

    @Override
    public List<LoanTagDO> findAll(String uid, List<String> billNoList) {
        final List<ClsLoanTagEntity> clsLoanTagEntityList = loanTagRepository.findAllByUidAndBillNoIn(uid, billNoList);
        return LoanTagMapper.INSTANCE.convertLoanTagDomain(clsLoanTagEntityList);
    }

    @Override
    public PaginationResp<LoanTagDO> findLoanTagDos(CustomerLoanTagQueryReq req) {
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanTagDos req.uid empty");

        PaginationResp<LoanTagDO> resp = new PaginationResp<>();
        Pageable pageable = PageRequest.of(Math.max(req.getCurrentPage() - 1,0), req.getPageSize(), Sort.by("createdAt").descending());
        Specification<ClsLoanTagEntity> spec = Specification
                .where(LoanTagSpecifications.uid(req.getUid()));
        if(TagKind.H.name().equals(req.getTagKind())){
            spec = spec.and(LoanTagSpecifications.handleTagType(req.getTagType()));
        }
        if(TagKind.W.name().equals(req.getTagKind())){
            spec = spec.and(LoanTagSpecifications.writeOffTagType(req.getTagType()));
        }
        Page<ClsLoanTagEntity> loanTagEntities = loanTagRepository.findAll(spec, pageable);

        resp.setData(LoanTagConvert.INSTANCE.convertLoanTagDO(loanTagEntities.getContent()));
        resp.setCurrentPage(loanTagEntities.getNumber() + 1);
        resp.setPages(loanTagEntities.getTotalPages());
        resp.setPageSize(loanTagEntities.getSize());
        resp.setTotal(loanTagEntities.getTotalElements());
        return resp;
    }

    @Override
    public LoanTagDO findLoanTag(String uid, String billNo, List<TagType> tagTypes) {
        throw new UnsupportedOperationException();
    }
}
