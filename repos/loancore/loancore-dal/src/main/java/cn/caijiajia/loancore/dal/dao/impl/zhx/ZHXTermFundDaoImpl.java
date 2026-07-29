package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.common.req.customer.CustomerLoanInfoQueryReq;
import cn.caijiajia.loancore.common.req.fund.FundLoanInfoQueryReq;
import cn.caijiajia.loancore.common.resp.PaginationResp;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.TermStatus;
import cn.caijiajia.loancore.dal.dao.ITermFundDao;
import cn.caijiajia.loancore.dal.dao.domain.TermFundDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermFundConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsTermFundMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 中禾信资金期供存储层实现
 * @author zfl
 * @date 2025/3/19 21:03
 */
@Component
public class ZHXTermFundDaoImpl extends CommonBaseMapper<ZHXClsTermFundMapper, ClsTermFundPo> implements ITermFundDao {

    @Autowired
    private ZHXClsTermFundMapper mapper;

    /**
     * 保存中禾信资金期供
     *
     * @param po 中禾信资金期供
     */
    public void save(ClsTermFundPo po) {
        if (Objects.isNull(po)) {
            return;
        }
        saveOrUpdate(po);
    }

    /**
     * 保存中禾信资金期供
     *
     * @param pos 中禾信资金期供
     */
    public void save(List<ClsTermFundPo> pos) {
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
    public List<ClsTermFundPo> findTermFundPoList(String uid, List<String> billNos) {
        ExceptionUtils.checkNotEmpty(billNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPoList subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPoList uid empty");
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and().andEqual(ClsTermFundPo::getUid, uid)
                .andIn(ClsTermFundPo::getBillNo, billNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param billNo 订单号
     * @return 中禾信订单
     */
    public List<ClsTermFundPo> findTermFundPoList(String uid, String billNo) {
        ExceptionUtils.checkNotEmpty(billNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPoList billNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPoList uid empty");
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and().andEqual(ClsTermFundPo::getUid, uid).andEqual(ClsTermFundPo::getBillNo, billNo);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param req 查询条件
     * @return 中禾信订单
     */
    public PaginationResp<ClsTermFundPo> findTermFundPosWithReportBillNo(FundLoanInfoQueryReq req, List<String> reportBillNos) {
        PaginationResp<ClsTermFundPo> resp = new PaginationResp<>();
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req.uid empty");
        Long num = mapper.countTermFundPos(req.getUid(), req.getRepayFlag(), req.getPayOffFlag(), req.getActualLabel(),reportBillNos);
        PageInfo<Object> pageInfo = PageHelper.startPage(req.getCurrentPage(), req.getPageSize(), false)
                .doSelectPageInfo(() -> {
                    List<ClsTermFundPo> termFundPos = mapper.findTermFundPos(req.getUid(), req.getRepayFlag(), req.getPayOffFlag(), req.getActualLabel(), reportBillNos);
                    if (CollectionUtils.isNotEmpty(termFundPos) && termFundPos.get(0) != null) {
                        resp.setData(termFundPos);
                    }
                });

        resp.setCurrentPage(pageInfo.getPageNum());
        resp.setPages(CollectionUtils.isEmpty(resp.getData()) ? 0 : pageInfo.getPages());
        resp.setPageSize(pageInfo.getPageSize());
        resp.setTotal(num);
        return resp;
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param req 查询条件
     * @return 中禾信订单
     */
    public List<ClsTermFundPo> findTermFundPos(CustomerLoanInfoQueryReq req) {
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req.uid empty");
        List<ClsTermFundPo> termFundPos = mapper.findTermFundPos(req.getUid(), null, null, req.getActualLabel(), req.getBillNoList());
        if (CollectionUtils.isNotEmpty(termFundPos)) {
            return termFundPos.stream().filter(Objects::nonNull).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param req 查询条件
     * @return 中禾信订单
     */
    public List<String> findTermIds(CustomerLoanInfoQueryReq req) {
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPos req.uid empty");
        List<String> termIdList = mapper.findTermId(req.getUid(), null, null, req.getActualLabel(), req.getBillNoList());
        if (CollectionUtils.isNotEmpty(termIdList)) {
            return termIdList.stream().filter(Objects::nonNull).collect(Collectors.toList());
        }
        return null;
    }


    /**
     * 根据billNo查询资方订单
     *
     * @param req     查询条件
     * @param billNos 订单号
     * @return 中禾信订单
     */
    public List<ClsTermFundPo> findTermFundPos(FundLoanInfoQueryReq req, List<String> billNos) {
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        QueryCondition<ClsTermFundPo> and = condition.and();
        and.andEqual(ClsTermFundPo::getUid, req.getUid())
                .andIn(ClsTermFundPo::getBillNo, billNos);
        if (Objects.nonNull(req.getRepayFlag())) {
            if (req.getRepayFlag()) {
                and.andGreaterThan(ClsTermFundPo::getActualAmt, 0);
            } else {
                and.andEqual(ClsTermFundPo::getActualAmt, 0);
            }
        }
        if (Objects.nonNull(req.getPayOffFlag()) && req.getPayOffFlag()) {
            and.andIn(ClsTermFundPo::getTermStatus, Arrays.stream(TermStatus.values()).filter(TermStatus::isEnd).map(TermStatus::name).collect(Collectors.toList()));
        }
        if (CollectionUtils.isNotEmpty(req.getActualLabel())) {
            and.andIn(ClsTermFundPo::getActualLabel, req.getActualLabel());
        }
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param termId 订单号
     * @return 中禾信订单
     */
    public ClsTermFundPo findTermFundPo(String uid, String termId) {
        ExceptionUtils.checkNotEmpty(termId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPo termId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findTermFundPo uid empty");
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and().andEqual(ClsTermFundPo::getUid, uid).andEqual(ClsTermFundPo::getTermId, termId);
        return mapper.findOne(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }


    @Override
    public void saveAll(List<TermFundDO> termFundDOList) {
        final List<ClsTermFundPo> clsTermFundPoList = TermFundConvert.INSTANCE.convertTermFundList(termFundDOList);
        this.save(clsTermFundPoList);
    }

    @Override
    public List<TermFundDO> findTermList(String uid, List<String> billNoList) {
        final List<ClsTermFundPo> termFundPoList = this.findTermFundPoList(uid, billNoList);
        return TermFundConvert.INSTANCE.convertTermFundDomainList(termFundPoList);
    }

    @Override
    public List<TermFundDO> findTermList(String uid, List<String> billNoList, List<String> termIdList) {
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and()
                .andEqual(ClsTermFundPo::getUid, uid)
                .andIn(ClsTermFundPo::getBillNo, billNoList)
                .andIn(ClsTermFundPo::getTermId, termIdList)
        ;
        final List<ClsTermFundPo> clsOrderFundPoList = baseMapper.findAllByCondition(condition);
        return TermFundConvert.INSTANCE.convertTermFundDomainList(clsOrderFundPoList);
    }

    public List<TermFundDO> findByUid(String uid) {
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and().andEqual(ClsTermFundPo::getUid, uid);
        List<ClsTermFundPo> orderFundPos = mapper.findAllByCondition(condition);
        return TermFundConvert.INSTANCE.convertTermFundDomainList(orderFundPos);
    }

    @Override
    public TermFundDO findTerm(String uid, String termId) {
        Condition<ClsTermFundPo> condition = new Condition<>(ClsTermFundPo.class);
        condition.and()
                .andEqual(ClsTermFundPo::getUid, uid)
                .andEqual(ClsTermFundPo::getTermId, termId)
        ;
        final List<ClsTermFundPo> clsTermPoList = baseMapper.findAllByCondition(condition);
        final ClsTermFundPo clsTermPo = super.findFirst(clsTermPoList);
        return TermFundConvert.INSTANCE.convertTermFundDomain(clsTermPo);
    }
}
