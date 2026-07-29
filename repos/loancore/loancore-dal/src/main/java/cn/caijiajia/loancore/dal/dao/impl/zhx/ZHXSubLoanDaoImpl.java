package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.loancore.common.req.customer.CustomerSubLoanInfoQueryReq;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ISubLoanDao;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubLoanMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 20:59
 */
@Component
public class ZHXSubLoanDaoImpl extends CommonBaseMapper<ZHXClsSubLoanMapper, ClsSubLoanPo> implements ISubLoanDao {
    @Autowired
    private ZHXClsSubLoanMapper mapper;

    /**
     * 保存
     *
     * @param clsSubLoanPo 中禾信订单
     */
    public void save(ClsSubLoanPo clsSubLoanPo) {
        if (Objects.isNull(clsSubLoanPo)) {
            return;
        }
        saveOrUpdate(clsSubLoanPo);
    }

    /**
     * 保存
     *
     * @param clsSubLoanPo 中禾信订单
     */
    public void save(List<ClsSubLoanPo> clsSubLoanPo) {
        if (CollectionUtils.isEmpty(clsSubLoanPo)) {
            return;
        }
        saveOrUpdate(clsSubLoanPo);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param subBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanPo> findLoanFundPoListBySubBillNos(String uid, List<String> subBillNos) {
        ExceptionUtils.checkNotEmpty(subBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListBySubBillNo subBillNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListBySubBillNo uid empty");
        Condition<ClsSubLoanPo> condition = new Condition<>(ClsSubLoanPo.class);
        condition.and().andEqual(ClsSubLoanPo::getUid, uid)
                .andIn(ClsSubLoanPo::getSubBillNo, subBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param subBillNo 订单号
     * @return 中禾信订单
     */
    public ClsSubLoanPo findSubLoanPoBySubBillNo(String uid, String subBillNo) {
        ExceptionUtils.checkNotEmpty(subBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListBySubBillNo billNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListBySubBillNo uid empty");
        Condition<ClsSubLoanPo> condition = new Condition<>(ClsSubLoanPo.class);
        condition.and().andEqual(ClsSubLoanPo::getUid, uid).andEqual(ClsSubLoanPo::getSubBillNo, subBillNo);
        return mapper.findOne(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid     用户id
     * @param mainBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanPo> findSubLoanPoListByMainBillNo(String uid, List<String> mainBillNos) {
        ExceptionUtils.checkNotEmpty(mainBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListByMainBillNo mainBillNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListByMainBillNo uid empty");
        Condition<ClsSubLoanPo> condition = new Condition<>(ClsSubLoanPo.class);
        condition.and().andEqual(ClsSubLoanPo::getUid, uid)
                .andIn(ClsSubLoanPo::getMainBillNo, mainBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid    用户id
     * @param mainBillNo 订单号
     * @return 中禾信订单
     */
    public List<ClsSubLoanPo> findSubLoanPoListByMainBillNo(String uid, String mainBillNo) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListByMainBillNo uid empty");
        ExceptionUtils.checkNotEmpty(mainBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoListByMainBillNo mainBillNo empty");
        Condition<ClsSubLoanPo> condition = new Condition<>(ClsSubLoanPo.class);
        condition.and().andEqual(ClsSubLoanPo::getUid, uid).andEqual(ClsSubLoanPo::getMainBillNo, mainBillNo);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询订单
     *
     * @param req 订单查询参数
     * @return 中禾信订单
     */
    public List<ClsSubLoanPo> findSubLoanPoList(CustomerSubLoanInfoQueryReq req) {
        ExceptionUtils.checkNotNull(req, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoList req empty");
        ExceptionUtils.checkNotNull(req.getUid(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoList uid empty");
        ExceptionUtils.checkNotNull(req.getMainBillNo(), ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubLoanPoList mainBillNo empty");
        Condition<ClsSubLoanPo> condition = new Condition<>(ClsSubLoanPo.class);
        QueryCondition<ClsSubLoanPo> and = condition.and();
        and.andEqual(ClsSubLoanPo::getUid, req.getUid())
                .andIn(ClsSubLoanPo::getMainBillNo, req.getMainBillNo());
        if(CollectionUtils.isNotEmpty(req.getGuaranteeCompanyCode())){
            and.andIn(ClsSubLoanPo::getGuaranteeCompanyCode, req.getGuaranteeCompanyCode());
        }
        return mapper.findAllByCondition(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(SubLoanDO subLoanDO) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveAll(List<SubLoanDO> subLoanDOS) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubLoanDO> findLoanListByUid(String uid) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubLoanDO> findLoanByMainBillNo(String uid, String mainBillNo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubLoanDO> findLoanByMainBillNos(String uid, List<String> mainBillNos) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SubLoanDO findLoanBySubBillNo(String uid, String subBillNo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubLoanDO> findLoanBySubBillNos(String uid, List<String> subBillNos) {
        throw new UnsupportedOperationException();
    }
}
