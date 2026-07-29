package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.ISubTermDao;
import cn.caijiajia.loancore.dal.dao.domain.SubTermDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXClsSubTermMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermPo;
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
 * @date 2025/3/19 21:01
 */
@Component
public class ZHXSubTermDaoImpl extends CommonBaseMapper<ZHXClsSubTermMapper, ClsSubTermPo> implements ISubTermDao {

    @Autowired
    private ZHXClsSubTermMapper mapper;

    /**
     * 保存
     *
     * @param po 中禾信订单
     */
    public void save(ClsSubTermPo po) {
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
    public void save(List<ClsSubTermPo> pos) {
        if (CollectionUtils.isEmpty(pos)) {
            return;
        }
        saveOrUpdate(pos);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid        用户id
     * @param subBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermPo> findSubTermPoListBySubBillNo(String uid, List<String> subBillNos) {
        ExceptionUtils.checkNotEmpty(subBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanListByBillNos uid empty");
        Condition<ClsSubTermPo> condition = new Condition<>(ClsSubTermPo.class);
        condition.and().andEqual(ClsSubTermPo::getUid, uid)
                .andIn(ClsSubTermPo::getSubBillNo, subBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid       用户id
     * @param subBillNo 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermPo> findSubTermPoListBySubBillNo(String uid, String subBillNo) {
        ExceptionUtils.checkNotEmpty(subBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo subBillNo empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListBySubBillNo uid empty");
        Condition<ClsSubTermPo> condition = new Condition<>(ClsSubTermPo.class);
        condition.and().andEqual(ClsSubTermPo::getUid, uid).andEqual(ClsSubTermPo::getSubBillNo, subBillNo);
        return mapper.findAllByCondition(condition);
    }


    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid       用户id
     * @param termId 订单号
     * @return 中禾信订单
     */
    public ClsSubTermPo findSubTermPoByTermId(String uid, String termId) {
        ExceptionUtils.checkNotEmpty(termId, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoByTermId termId empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoByTermId uid empty");
        Condition<ClsSubTermPo> condition = new Condition<>(ClsSubTermPo.class);
        condition.and().andEqual(ClsSubTermPo::getUid, uid).andEqual(ClsSubTermPo::getTermId, termId);
        return mapper.findOne(condition);
    }

    /**
     * 根据billNo查询资方订单
     *
     * @param uid         用户id
     * @param mainBillNos 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermPo> findSubTermPoListByMainBillNo(String uid, List<String> mainBillNos) {
        ExceptionUtils.checkNotEmpty(mainBillNos, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanListByBillNos mainBillNos empty");
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findLoanFundPoListByMainBillNo uid empty");
        Condition<ClsSubTermPo> condition = new Condition<>(ClsSubTermPo.class);
        condition.and().andEqual(ClsSubTermPo::getUid, uid)
                .andIn(ClsSubTermPo::getMainBillNo, mainBillNos);
        return mapper.findAllByCondition(condition);
    }

    /**
     * 根据subBillNo查询资方订单
     *
     * @param uid        用户id
     * @param mainBillNo 订单号
     * @return 中禾信订单
     */
    public List<ClsSubTermPo> findSubTermPoListByMainBillNo(String uid, String mainBillNo) {
        ExceptionUtils.checkNotNull(uid, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListByMainBillNo uid empty");
        ExceptionUtils.checkNotEmpty(mainBillNo, ErrorResponseEnum.PARAM_CHECK_FAIL_NULL, "findSubTermPoListByMainBillNo mainBillNo empty");
        Condition<ClsSubTermPo> condition = new Condition<>(ClsSubTermPo.class);
        condition.and().andEqual(ClsSubTermPo::getUid, uid).andEqual(ClsSubTermPo::getMainBillNo, mainBillNo);
        return mapper.findAllByCondition(condition);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }

    @Override
    public void save(SubTermDO subTermDO) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void saveAll(List<SubTermDO> subTermDOS) {

    }

    @Override
    public List<SubTermDO> findSubTermList(String uid) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermDO> findSubTermListByMainBillNo(String uid, String mainBillNo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermDO> findSubTermListBySubBillNo(String uid, String subBillNo) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermDO> findSubTermListByMainBillNos(String uid, List<String> mainBillNoList) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermDO> findSubTermListBySubBillNos(String uid, List<String> subBillNoList) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SubTermDO findSubTermByTermId(String uid, String termId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<SubTermDO> findSubTermByTermIdList(String uid, List<String> termIdList) {
        throw new UnsupportedOperationException();
    }
}