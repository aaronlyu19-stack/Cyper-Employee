package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zfl
 * @date 2025/3/19 21:05
 */
@Component
public class ZHXTermDaoImpl extends CommonBaseMapper<ZHXClsTermMapper, ClsTermPo> implements ITermDao {

    @Autowired
    private ZHXClsTermMapper mapper;
    @Autowired
    private ZHXLoanDaoImpl zhxLoanDao;

    @Override
    public void save(TermDO term) {
        final ClsTermPo clsTermPo = TermConvert.INSTANCE.convertTerm(term);
        super.saveOrUpdate(clsTermPo);
    }

    @Override
    public void saveAll(List<TermDO> termList) {
        final List<ClsTermPo> clsTermPoList = TermConvert.INSTANCE.convertTermList(termList);
        super.saveOrUpdate(clsTermPoList);
    }

    @Override
    public void saveAllWithNull(List<TermDO> termList) {
        final List<ClsTermPo> clsTermPoList = TermConvert.INSTANCE.convertTermList(termList);
        super.saveOrUpdateWithNull(clsTermPoList);
    }

    @Override
    public List<TermDO> findTermList(String uid) {
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermPo::getUid, uid)
        ;
        final List<ClsTermPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermConvert.INSTANCE.convertTermDomainList(clsTermPoList);
    }

    @Override
    public List<TermDO> findTermList(String uid, String billNo) {
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermPo::getUid, uid)
                .andEqual(ClsTermPo::getBillNo, billNo)
        ;
        final List<ClsTermPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermConvert.INSTANCE.convertTermDomainList(clsTermPoList);
    }

    @Override
    public List<TermDO> findTermList(String uid, List<String> billNoList) {
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermPo::getUid, uid)
                .andIn(ClsTermPo::getBillNo, billNoList)
        ;

        final List<ClsTermPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermConvert.INSTANCE.convertTermDomainList(clsTermPoList);
    }

    @Override
    public List<TermDO> findTermList(String uid, List<String> billNoList, List<String> termIdList) {
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermPo::getUid, uid)
                .andIn(ClsTermPo::getBillNo, billNoList)
                .andIn(ClsTermPo::getTermId, termIdList)
        ;
        final List<ClsTermPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        return TermConvert.INSTANCE.convertTermDomainList(clsTermPoList);
    }

    @Override
    public List<TermDO> findTermListByAcct(String uid, String loanAccountNo) {
        final List<LoanDO> loanDOList = zhxLoanDao.findLoanByUidAndLoanAcctNo(uid, loanAccountNo);
        if (CollectionUtils.isNotEmpty(loanDOList)) {
            final List<String> billNoList = loanDOList.stream().map(LoanDO::getBillNo).distinct().collect(Collectors.toList());
            return this.findTermList(uid, billNoList);
        }
        return Lists.newArrayList();
    }

    @Override
    public TermDO findTerm(String uid, String termId) {
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and()
                .andEqual(ClsTermPo::getUid, uid)
                .andEqual(ClsTermPo::getTermId, termId)
        ;
        final List<ClsTermPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        final ClsTermPo clsTermPo = super.findFirst(clsTermPoList);
        return TermConvert.INSTANCE.convertTermDomain(clsTermPo);
    }


    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsTermPo po) {
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    /**
     * 保存
     *
     * @param pos 中禾信订单
     */
    public void save(List<ClsTermPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsTermPo> findTermPoList(String uid, List<String> billNos, CustomerLoanInfoQueryReq req) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList uid empty");
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        QueryCondition<ClsTermPo> and = condition.and();
        and.andEqual(ClsTermPo::getUid, req.getUid())
                .andIn(ClsTermPo::getBillNo, billNos);
        if (Objects.nonNull(req.getRepayFlag())) {
            if (req.getRepayFlag()) {
                and.andGreaterThan(ClsTermPo::getPaidAmt, 0);
            } else {
                and.andEqual(ClsTermPo::getPaidAmt, 0);
            }
        }
        if (Objects.nonNull(req.getPayOffFlag()) && req.getPayOffFlag()) {
            and.andIn(ClsTermPo::getTermStatus, Arrays.stream(TermStatus.values()).filter(TermStatus::isEnd).map(TermStatus::name).collect(Collectors.toList()));
        }
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsTermPo> findTermPoList(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList uid empty");
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and().andEqual(ClsTermPo::getUid, uid)
                .andIn(ClsTermPo::getBillNo, billNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public List<ClsTermPo> findTermPoList(String uid, String billNo) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPoList uid empty");
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and().andEqual(ClsTermPo::getUid, uid).andEqual(ClsTermPo::getBillNo, billNo);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据termId查询资方订单
     *
     * @param uid    用户id
     * @param termId 分期号
     * @return 中禾信订单
     */
    public ClsTermPo findTermPo(String uid, String termId) {
        ExceptionUtils.checkNotEmpty(termId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPo termId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPo uid empty");
        Condition<ClsTermPo> condition = new Condition<>(ClsTermPo.class);
        condition.and().andEqual(ClsTermPo::getUid, uid).andEqual(ClsTermPo::getTermId, termId);
        return mapper.findOne(condition);
    }

    /**
     * 根据billNo查询订单
     *
     * @param req 查询条件
     * @return 中禾信订单
     */
    public PaginationResp<ClsTermPo> findTermPos(CustomerLoanInfoQueryReq req, List<String> termIds) {
        PaginationResp<ClsTermPo> resp = new PaginationResp<>();
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPos req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermPos req.uid empty");
        PageInfo<Object> pageInfo = PageHelper.startPage(req.getCurrentPage(), req.getPageSize(), false)
                .doSelectPageInfo(() -> {
                    List<ClsTermPo> termPos = mapper.findTermPos(req.getUid(), req.getRepayFlag(), req.getPayOffFlag(), termIds);
                    if (CollectionUtils.isNotEmpty(termPos) && termPos.get(0) != null) {
                        resp.setData(termPos);
                    }
                });
        Long num = mapper.countTermPos(req.getUid(), req.getRepayFlag(), req.getPayOffFlag(), termIds);
        resp.setCurrentPage(pageInfo.getPageNum());
        resp.setPages(CollectionUtils.isEmpty(resp.getData()) ? 0 : pageInfo.getPages());
        resp.setPageSize(pageInfo.getPageSize());
        resp.setTotal(num);
        return resp;
    }


    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }


}